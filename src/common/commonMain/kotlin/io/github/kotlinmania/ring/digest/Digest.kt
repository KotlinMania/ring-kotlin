// port-lint: source digest.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.digest

import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.bits.toBeBytes
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.debug.writeHexBytes
import io.github.kotlinmania.ring.digest.dynstate.DynState
import io.github.kotlinmania.ring.digest.dynstate.sha1BlockDataOrder
import io.github.kotlinmania.ring.digest.dynstate.sha256BlockDataOrder
import io.github.kotlinmania.ring.digest.dynstate.sha512BlockDataOrder
import io.github.kotlinmania.ring.digest.sha1.BLOCK_LEN
import io.github.kotlinmania.ring.digest.sha1.CHAINING_LEN
import io.github.kotlinmania.ring.digest.sha1.OUTPUT_LEN
import io.github.kotlinmania.ring.digest.sha2.sha232.SHA256_BLOCK_LEN
import io.github.kotlinmania.ring.digest.sha2.sha264.SHA512_BLOCK_LEN
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.polyfill.slice.splitAtChecked
import io.github.kotlinmania.ring.polyfill.sliceutil.overwriteAtStart
import io.github.kotlinmania.ring.polyfill.u64FromUsize
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.chunksMut
import io.github.kotlinmania.rustlang.core.mem.splitAtMut
import io.github.kotlinmania.rustlang.core.num.checkedAdd
import io.github.kotlinmania.rustlang.core.num.checkedSub
import io.github.kotlinmania.rustlang.core.num.saturatingAdd
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.copyFromSlice
import io.github.kotlinmania.rustlang.core.slice.getMut
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

// SHA-2 and the legacy SHA-1 digest algorithm.
//
// If all the data is available in a single contiguous slice then the `digest`
// function should be used. Otherwise, the digest can be calculated in
// multiple steps using `Context`.

public fun interface FnCallback {
    public operator fun invoke(state: DynState, data: List<UByte>, cpuFeatures: Features): Pair<Int, List<UByte>>
}

public open class BlockContext(
    public var state: DynState,
    // Note that SHA-512 has a 128-bit input bit counter, but this
    // implementation only supports up to 2^64-1 input bits for all algorithms,
    // so a 64-bit counter is more than sufficient.
    public var completedBytes: ULong,
    /**
     * The context's algorithm.
     */
    public var algorithm: Algorithm,
) {
    public open fun clone(): BlockContext = BlockContext(state, completedBytes, algorithm)

    /**
     * Processes all the full blocks in `input`, returning the partial block
     * at the end, which may be empty.
     */
    public open fun update(input: List<UByte>, cpuFeatures: Features): List<UByte> {
        val (completedBytes, leftover) = this.blockDataOrder(input, cpuFeatures)
        // Using saturated addition here allows `update` to be infallible and
        // panic-free. If we were to reach the maximum value here then `finish`
        // will detect that we processed too much data when it converts this to
        // a bit length.
        this.completedBytes = this.completedBytes.saturatingAdd(u64FromUsize(completedBytes))
        return leftover
    }

    // On input, `block[.. numPending]` is the (possibly-empty) last *partial*
    // chunk of input. It *must* be partial; that is, it is required that
    // `numPending<self.algorithm.blockLen`.
    //
    // `block` may be arbitrarily overwritten.
    public open fun tryFinish(block: UByteArray, numPending: Int, cpuFeatures: Features): Result<Digest, FinishError> {
        val completedBits =
            when (
                val tryResult =
                    (
                        this.completedBytes.checkedAdd(u64FromUsize(numPending))?.let { Result.Ok<ULong, InputTooLongError>(it) } ?: Result.Err<ULong, InputTooLongError>(
                            run {
                                // Choosing self.completedBytes here is lossy & somewhat arbitrary.
                                InputTooLongError.new(this.completedBytes)
                            },
                        )
                    ).andThen(BitLength::fromByteLen)
                        .mapErr(FinishError::inputTooLong)
            ) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Digest, FinishError>(tryResult.errValue())
            }
        val blockLen = this.algorithm.blockLen()
        val block1 = ((block).sliceArray(0 until blockLen))
        val padding1 =
            run {
                val matchVal = block1.getMut(numPending until Int.MAX_VALUE)
                when {
                    matchVal != null && matchVal.size >= 1 -> {
                        var separator = matchVal[0]
                        val padding = matchVal.subList(1, matchVal.size)
                        separator = 0x80u.toUByte()
                        padding
                    }
                    // Precondition violated.
                    else -> {
                        val unreachable = matchVal
                        return Result.Err<Digest, FinishError>(FinishError.pendingNotAPartialBlock(unreachable.asDeref()))
                    }
                }
            }
        val padding2 =
            when (padding1.len().checkedSub(this.algorithm.blockLen.lenLen())) {
                null -> {
                    padding1.fill(0)
                    val (completedBytes, leftover) = this.blockDataOrder(block1.asList(), cpuFeatures)
                    check(Pair(completedBytes, leftover.size) == Pair(blockLen, 0))
                    // We don't increase |self.completedBytes| because the padding
                    // isn't data, and so it isn't included in the data length.
                    block1
                }
                else -> padding1
            }
        val (toZero, len) = padding2.splitAtMut(padding2.size - 8)
        toZero.fill(0)
        run {
            val dstTmp0 = len
            val srcTmp0 = completedBits.toBeBytes()
            for (idxTmp0 in srcTmp0.indices) dstTmp0[idxTmp0] = srcTmp0[idxTmp0]
        }
        val (completedBytes1, leftover1) = this.blockDataOrder(block1.asList(), cpuFeatures)
        check(Pair(completedBytes1, leftover1.size) == Pair(blockLen, 0))
        return Result.Ok<Digest, FinishError>(Digest(algorithm = this.algorithm, value = this.state.formatOutput()))
    }

    public open fun blockDataOrder(data: List<UByte>, cpuFeatures: Features): Pair<Int, List<UByte>> = (this.algorithm.blockDataOrder)(this.state, data, cpuFeatures)

    public companion object {
        public fun new(algorithm: Algorithm): BlockContext = BlockContext(state = algorithm.initialState.clone(), completedBytes = 0uL, algorithm = algorithm)
    }
}

public typealias InputTooLongError = io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError<ULong>

public fun FinishError.Companion.pendingNotAPartialBlock(padding: List<UByte>?): FinishError =
    when (padding) {
        null -> FinishError.pendingNotAPartialBlockInner(0)
        else -> {
            val padding1 = padding
            FinishError.pendingNotAPartialBlockInner(padding1.size)
        }
    }

/**
 * A context for multi-step (Init-Update-Finish) digest calculations.
 *
 * # Examples
 *
 * ```kotlin
 * import ring.digest.Context
 * import ring.digest.SHA384
 * import ring.digest.digest
 *
 * val oneShot = digest(SHA384, "hello, world".encodeToByteArray())
 * var ctx = Context.new(SHA384)
 * ctx.update("hello".encodeToByteArray())
 * ctx.update(", ".encodeToByteArray())
 * ctx.update("world".encodeToByteArray())
 * val multiPart = ctx.finish()
 * check(oneShot.asRef() == multiPart.asRef())
 * ```
 */
public open class Context(
    public var block: BlockContext,
    // Note: More explicitly force 64-bit alignment for |pending|.
    public var pending: UByteArray,
    // Invariant: `self.numPending<self.block.algorithm.blockLen`.
    public var numPending: Int,
) {
    public open fun clone(): Context = Context(block, pending, numPending)

    /**
     * Updates the digest with all the data in `data`.
     */
    public open fun update(data: List<UByte>) {
        val cpuFeatures = features()
        val blockLen = this.block.algorithm.blockLen()
        val buffer = ((this.pending).sliceArray(0 until blockLen))
        val toDigest1 =
            if (this.numPending == 0) {
                data
            } else {
                val bufferToFill1 =
                    when (val matchVal = buffer.getMut(this.numPending until Int.MAX_VALUE)) {
                        null -> {
                            // Impossible because of the invariant.
                            error("unreachable")
                        }
                        else -> {
                            val bufferToFill = matchVal
                            bufferToFill
                        }
                    }
                overwriteAtStart(bufferToFill1, data)
                when (val matchVal1 = splitAtChecked(data, bufferToFill1.size)) {
                    null -> {
                        this.numPending += data.size
                        // If `data` isn't enough to complete a block, buffer it and stop.
                        check(this.numPending < blockLen)
                        return
                    }
                    else -> {
                        val justCopied = matchVal1.first
                        val toDigest = matchVal1.second
                        check(bufferToFill1.size == justCopied.size)
                        check(this.numPending + justCopied.size == blockLen)
                        val leftover = this.block.update(buffer.asList(), cpuFeatures)
                        check(leftover.size == 0)
                        this.numPending = 0
                        toDigest
                    }
                }
            }
        val leftover1 = this.block.update(toDigest1, cpuFeatures)
        overwriteAtStart(buffer, leftover1)
        this.numPending = leftover1.size
        check(this.numPending < blockLen)
    }

    /**
     * Finalizes the digest calculation and returns the digest value.
     *
     * `finish` consumes the context so it cannot be (mis-)used after `finish`
     * has been called.
     */
    public open fun finish(): Digest {
        val cpu = features()
        return this.tryFinish(cpu).mapErr({ erase<InputTooLongError<Int>>(it) }).unwrap()
    }

    public open fun tryFinish(cpuFeatures: Features): Result<Digest, InputTooLongError<Int>> {
        val selfMut = this.clone()
        return selfMut.block.tryFinish(selfMut.pending, selfMut.numPending, cpuFeatures).mapErr({ err ->
            when (err) {
                is FinishError.InputTooLong -> {
                    val (i) = err
                    i
                }
                is FinishError.PendingNotAPartialBlock -> {
                    // Due to invariant.
                    error("unreachable")
                }
            }
        })
    }

    /**
     * The algorithm that this context is using.
     */
    public open fun algorithm(): Algorithm = this.block.algorithm

    public companion object {
        /**
         * Constructs a new context.
         */
        public fun new(algorithm: Algorithm): Context = Context(block = BlockContext.new(algorithm), pending = UByteArray(MAX_BLOCK_LEN) { 0u.toUByte() }, numPending = 0)

        public fun cloneFrom(block: BlockContext): Context = Context(block = block.clone(), pending = UByteArray(MAX_BLOCK_LEN) { 0u.toUByte() }, numPending = 0)
    }
}

/**
 * Returns the digest of `data` using the given digest algorithm.
 */
public fun digest(algorithm: Algorithm, data: List<UByte>): Digest {
    val cpu = features()
    return Digest.computeFrom(algorithm, data, cpu).mapErr({ erase<InputTooLongError<Int>>(it) }).unwrap()
}

/**
 * A calculated digest value.
 *
 * Use [Self.asRef] to get the value as a `[UByte]`.
 */
public open class Digest(
    public var value: Output,
    internal var algorithm: Algorithm,
) : AsRef<List<UByte>> {
    public open fun clone(): Digest = Digest(value, algorithm)

    /**
     * The algorithm that was used to calculate the digest value.
     */
    public open fun algorithm(): Algorithm = this.algorithm

    public override fun asRef(): List<UByte> = ((this.value.value).sliceArray(0 until this.algorithm.outputLen())).asList()

    public open fun fmt(fmt: StringBuilder): Result<Unit, Error> {
        fmt.append("${this.algorithm}:")
        return writeHexBytes(fmt, this.asRef())
    }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public fun computeFrom(algorithm: Algorithm, data: List<UByte>, cpu: Features): Result<Digest, InputTooLongError<Int>> {
            val ctx = Context.new(algorithm)
            ctx.update(data)
            return ctx.tryFinish(cpu)
        }
    }
}

/**
 * A digest algorithm.
 */
public open class Algorithm(
    internal var outputLen: OutputLen,
    internal var chainingLen: Int,
    internal var blockLen: BlockLen,
    /**
     * `blockDataOrder` processes all the full blocks of data in `data`. It
     * returns the number of bytes processed and the unprocessed data, which
     * is guaranteed to be less than `blockLen` bytes long.
     */
    public var blockDataOrder: FnCallback,
    public var initialState: DynState,
    public var id: AlgorithmID,
) {
    public open fun eq(other: Algorithm): Boolean = this.id == other.id

    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            f.append((this.id).toString())
            Result.Ok<Unit, Error>(Unit)
        }

    /**
     * The internal block length.
     */
    public open fun blockLen(): Int = this.blockLen.into()

    /**
     * The size of the chaining value of the digest function, in bytes.
     *
     * For non-truncated algorithms (SHA-1, SHA-256, SHA-512), this is equal
     * to [Self.outputLen]. For truncated algorithms (e.g. SHA-384,
     * SHA-512/256), this is equal to the length before truncation. This is
     * mostly helpful for determining the size of an HMAC key that is
     * appropriate for the digest algorithm.
     */
    public open fun chainingLen(): Int = this.chainingLen

    /**
     * The length of a finalized digest.
     */
    public open fun outputLen(): Int = this.outputLen.into()

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    override fun equals(other: Any?): Boolean =
        when (other) {
            is Algorithm -> this.eq(other)
            else -> false
        }

    public companion object
}

public sealed class AlgorithmID {
    public data object Sha1 : AlgorithmID()
    public data object Sha256 : AlgorithmID()
    public data object Sha384 : AlgorithmID()
    public data object Sha512 : AlgorithmID()
    public data object Sha512256 : AlgorithmID()

    public fun rustEquals(other: AlgorithmID): Boolean = this == other

    private fun kmDiscriminant(): Int =
        when (this) {
            Sha1 -> 0
            Sha256 -> 1
            Sha384 -> 2
            Sha512 -> 3
            Sha512256 -> 4
        }

    public fun toByte(): Byte = kmDiscriminant().toByte()

    public fun toUByte(): UByte = kmDiscriminant().toUByte()

    public fun toShort(): Short = kmDiscriminant().toShort()

    public fun toUShort(): UShort = kmDiscriminant().toUShort()

    public fun toInt(): Int = kmDiscriminant()

    public fun toUInt(): UInt = kmDiscriminant().toUInt()

    public fun toLong(): Long = kmDiscriminant().toLong()

    public fun toULong(): ULong = kmDiscriminant().toULong()
}

/**
 * SHA-1 as specified in [FIPS 180-4]. Deprecated.
 *
 * [FIPS 180-4]: http://nvlpubs.nist.gov/nistpubs/FIPS/NIST.FIPS.180-4.pdf
 */
public val SHA1_FOR_LEGACY_USE_ONLY: Algorithm = Algorithm(outputLen = OUTPUT_LEN, chainingLen = CHAINING_LEN, blockLen = BLOCK_LEN, blockDataOrder = ::sha1BlockDataOrder, initialState = DynState.new32(listOf(Wrapping(0x67452301u), Wrapping(0xefcdab89u), Wrapping(0x98badcfeu), Wrapping(0x10325476u), Wrapping(0xc3d2e1f0u), Wrapping(0), Wrapping(0), Wrapping(0))), id = AlgorithmID.Sha1)

/**
 * SHA-256 as specified in [FIPS 180-4].
 *
 * [FIPS 180-4]: http://nvlpubs.nist.gov/nistpubs/FIPS/NIST.FIPS.180-4.pdf
 */
public val SHA256: Algorithm =
    Algorithm(
        outputLen = OutputLen.T256,
        chainingLen = SHA256_OUTPUT_LEN,
        blockLen = SHA256_BLOCK_LEN,
        blockDataOrder = ::sha256BlockDataOrder,
        initialState =
            DynState.new32(
                listOf(
                    Wrapping(0x6a09e667u),
                    Wrapping(0xbb67ae85u),
                    Wrapping(0x3c6ef372u),
                    Wrapping(0xa54ff53au),
                    Wrapping(0x510e527fu),
                    Wrapping(0x9b05688cu),
                    Wrapping(0x1f83d9abu),
                    Wrapping(0x5be0cd19u),
                ),
            ),
        id = AlgorithmID.Sha256,
    )

/**
 * SHA-384 as specified in [FIPS 180-4].
 *
 * [FIPS 180-4]: http://nvlpubs.nist.gov/nistpubs/FIPS/NIST.FIPS.180-4.pdf
 */
public val SHA384: Algorithm =
    Algorithm(
        outputLen = OutputLen.T384,
        chainingLen = SHA512_OUTPUT_LEN,
        blockLen = SHA512_BLOCK_LEN,
        blockDataOrder = ::sha512BlockDataOrder,
        initialState =
            DynState.new64(
                listOf(
                    Wrapping(0xcbbb9d5dc1059ed8uL),
                    Wrapping(0x629a292a367cd507),
                    Wrapping(0x9159015a3070dd17uL),
                    Wrapping(0x152fecd8f70e5939),
                    Wrapping(0x67332667ffc00b31),
                    Wrapping(0x8eb44a8768581511uL),
                    Wrapping(0xdb0c2e0d64f98fa7uL),
                    Wrapping(0x47b5481dbefa4fa4),
                ),
            ),
        id = AlgorithmID.Sha384,
    )

/**
 * SHA-512 as specified in [FIPS 180-4].
 *
 * [FIPS 180-4]: http://nvlpubs.nist.gov/nistpubs/FIPS/NIST.FIPS.180-4.pdf
 */
public val SHA512: Algorithm =
    Algorithm(
        outputLen = OutputLen.T512,
        chainingLen = SHA512_OUTPUT_LEN,
        blockLen = SHA512_BLOCK_LEN,
        blockDataOrder = ::sha512BlockDataOrder,
        initialState =
            DynState.new64(
                listOf(
                    Wrapping(0x6a09e667f3bcc908),
                    Wrapping(0xbb67ae8584caa73buL),
                    Wrapping(0x3c6ef372fe94f82b),
                    Wrapping(0xa54ff53a5f1d36f1uL),
                    Wrapping(0x510e527fade682d1),
                    Wrapping(0x9b05688c2b3e6c1fuL),
                    Wrapping(0x1f83d9abfb41bd6b),
                    Wrapping(0x5be0cd19137e2179),
                ),
            ),
        id = AlgorithmID.Sha512,
    )

/**
 * SHA-512/256 as specified in [FIPS 180-4].
 *
 * This is *not* the same as just truncating the output of SHA-512, as
 * SHA-512/256 has its own initial state distinct from SHA-512's initial
 * state.
 *
 * [FIPS 180-4]: http://nvlpubs.nist.gov/nistpubs/FIPS/NIST.FIPS.180-4.pdf
 */
public val SHA512_256: Algorithm =
    Algorithm(
        outputLen = OutputLen.T256,
        chainingLen = SHA512_OUTPUT_LEN,
        blockLen = SHA512_BLOCK_LEN,
        blockDataOrder = ::sha512BlockDataOrder,
        initialState =
            DynState.new64(
                listOf(
                    Wrapping(0x22312194fc2bf72c),
                    Wrapping(0x9f555fa3c84c64c2uL),
                    Wrapping(0x2393b86b6f53b151),
                    Wrapping(0x963877195940eabduL),
                    Wrapping(0x96283ee2a88effe3uL),
                    Wrapping(0xbe5e1e2553863992uL),
                    Wrapping(0x2b0199fc2c85b8aa),
                    Wrapping(0x0eb72ddc81c52ca2),
                ),
            ),
        id = AlgorithmID.Sha512256,
    )

public open class Output(
    public var value: UByteArray,
) {
    public var field0: UByteArray
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Output = Output(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Output> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Output",
                    fields =
                        listOf(
                            FieldSpec("value", ((MAX_OUTPUT_LEN).toLong() * (PrimitiveLayouts.U8).strideBytes), 1L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Output(
                        (PrimitiveArrayLayouts.uByteArray(MAX_OUTPUT_LEN)).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uByteArray(MAX_OUTPUT_LEN)).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Output> = TYPE_LAYOUT
    }
}

/**
 * The maximum output length ([Algorithm.outputLen]) of all the
 * algorithms in this module.
 */
public val MAX_OUTPUT_LEN: Int = OutputLen.MAX.into()

/**
 * The maximum chaining length ([Algorithm.chainingLen]) of all the
 * algorithms in this module.
 */
public val MAX_CHAINING_LEN: Int = MAX_OUTPUT_LEN

/**
 * The maximum block length ([Algorithm.blockLen]) of all the algorithms
 * in this module.
 */
public val MAX_BLOCK_LEN: Int = BlockLen.MAX.into()

internal fun <T> formatOutput(input: List<Wrapping<T>>, f: (T) -> UByteArray, n: Int): Output {
    val output = Output(UByteArray(MAX_OUTPUT_LEN) { 0u.toUByte() })
    (output.value.chunksMut(n).zip(ArrayDeque((ArrayDeque(input)).map({ param0 -> f(w) })))).forEach({ (o, i) ->
        o.copyFromSlice(i)
    })
    return output
}

/**
 * The length of the output of SHA-1, in bytes.
 */
public val SHA1_OUTPUT_LEN: Int = OUTPUT_LEN.into()

/**
 * The length of the output of SHA-256, in bytes.
 */
public val SHA256_OUTPUT_LEN: Int = OutputLen.T256.into()

/**
 * The length of the output of SHA-384, in bytes.
 */
public val SHA384_OUTPUT_LEN: Int = OutputLen.T384.into()

/**
 * The length of the output of SHA-512, in bytes.
 */
public val SHA512_OUTPUT_LEN: Int = OutputLen.T512.into()

/**
 * The length of the output of SHA-512/256, in bytes.
 */
public val SHA512_256_OUTPUT_LEN: Int = OutputLen.T256.into()

public sealed class BlockLen(
    public val value: Int,
) {
    public data object T512 : BlockLen(512 / 8)
    public data object T1024 : BlockLen(1024 / 8)

    public fun toByte(): Byte = value.toByte()

    public fun toUByte(): UByte = value.toUByte()

    public fun toShort(): Short = value.toShort()

    public fun toUShort(): UShort = value.toUShort()

    public fun toInt(): Int = value

    public fun toUInt(): UInt = value.toUInt()

    public fun toLong(): Long = value.toLong()

    public fun toULong(): ULong = value.toULong()

    public open fun into(): Int = this.toInt()

    public open fun lenLen(): Int {
        val lenLen =
            when (this) {
                BlockLen.T512 -> LenLen.T64
                BlockLen.T1024 -> LenLen.T128
            }
        return lenLen.toInt()
    }

    public companion object {
        public val MAX: BlockLen = BlockLen.T1024
    }
}

public sealed class LenLen(
    public val value: Int,
) {
    public data object T64 : LenLen(64 / 8)
    public data object T128 : LenLen(128 / 8)

    public fun toByte(): Byte = value.toByte()

    public fun toUByte(): UByte = value.toUByte()

    public fun toShort(): Short = value.toShort()

    public fun toUShort(): UShort = value.toUShort()

    public fun toInt(): Int = value

    public fun toUInt(): UInt = value.toUInt()

    public fun toLong(): Long = value.toLong()

    public fun toULong(): ULong = value.toULong()
}

public sealed class OutputLen(
    public val value: Int,
) {
    public data object T160 : OutputLen(160 / 8)
    public data object T256 : OutputLen(256 / 8)
    public data object T384 : OutputLen(384 / 8)
    public data object T512 : OutputLen(512 / 8)

    public fun toByte(): Byte = value.toByte()

    public fun toUByte(): UByte = value.toUByte()

    public fun toShort(): Short = value.toShort()

    public fun toUShort(): UShort = value.toUShort()

    public fun toInt(): Int = value

    public fun toUInt(): UInt = value.toUInt()

    public fun toLong(): Long = value.toLong()

    public fun toULong(): ULong = value.toULong()

    public open fun into(): Int = this.toInt()

    public companion object {
        public val MAX: OutputLen = OutputLen.T512
    }
}

// port-lint: source digest.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.digest

import io.github.kotlinmania.ring.bits.fromByteLenBitLengthULong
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
import io.github.kotlinmania.rustlang.core.Isize
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.num.checkedAdd
import io.github.kotlinmania.rustlang.core.num.checkedSub
import io.github.kotlinmania.rustlang.core.num.saturatingAdd
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.slice.chunksMut
import io.github.kotlinmania.rustlang.core.slice.splitAtMut
import io.github.kotlinmania.rustlang.core.toIsize
import io.github.kotlinmania.rustlang.core.toUsize

// SHA-2 and the legacy SHA-1 digest algorithm.
//
// If all the data is available in a single contiguous slice then the `digest`
// function should be used. Otherwise, the digest can be calculated in
// multiple steps using `Context`.

public fun interface FnCallback {
    public operator fun invoke(state: DynState, data: List<UByte>, cpuFeatures: Features): Pair<Usize, List<UByte>>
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
    public open fun clone(): BlockContext = BlockContext(state.clone(), completedBytes, algorithm)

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
    public open fun tryFinish(block: UByteArray, numPending: Usize, cpuFeatures: Features): Result<Digest, FinishError> {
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
                    ).andThen(::fromByteLenBitLengthULong)
                        .mapErr(FinishError::inputTooLong)
            ) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Digest, FinishError>(tryResult.errValue())
            }
        val blockLen = this.algorithm.blockLen()
        val block1 = block.chunksExactMut((block.size + 1).toUsize()).intoRemainder().subList(0, blockLen.toIndex())
        val padding1 =
            run {
                val matchVal =
                    run {
                        val rRecv = block1
                        val rStart = numPending
                        val rEnd = rRecv.size.toUsize()
                        if (rStart <= rEnd && rEnd <= rRecv.size.toUsize()) rRecv.subList(rStart.toIndex(), rEnd.toIndex()) else null
                    }
                when {
                    matchVal != null && matchVal.size >= 1 -> {
                        var separator = matchVal[0]
                        val padding = matchVal.subList(1, matchVal.size)
                        try {
                            separator = 0x80u.toUByte()
                            padding
                        } finally {
                            matchVal[0] = separator
                        }
                    }
                    // Precondition violated.
                    else -> {
                        val unreachable = matchVal
                        return Result.Err<Digest, FinishError>(FinishError.pendingNotAPartialBlock(unreachable))
                    }
                }
            }
        val padding2 =
            when (padding1.size.toUsize().checkedSub(this.algorithm.blockLen.lenLen())) {
                null -> {
                    padding1.fill(0u.toUByte())
                    val (completedBytes, leftover) = this.blockDataOrder(block1, cpuFeatures)
                    check(Pair(completedBytes, leftover.size.toUsize()) == Pair(blockLen, 0u.toUsize()))
                    // We don't increase |self.completedBytes| because the padding
                    // isn't data, and so it isn't included in the data length.
                    block1
                }
                else -> padding1
            }
        val (toZero, len) = padding2.splitAtMut(padding2.size.toUsize() - 8u)
        toZero.fill(0u.toUByte())
        run {
            val srcTmp0 = completedBits.toBeBytes()
            check(srcTmp0.size == len.size) { "source slice length (${srcTmp0.size}) does not match destination slice length (${len.size})" }
            for (idxTmp0 in srcTmp0.indices) len[idxTmp0] = srcTmp0[idxTmp0]
        }
        val (completedBytes1, leftover1) = this.blockDataOrder(block1, cpuFeatures)
        check(Pair(completedBytes1, leftover1.size.toUsize()) == Pair(blockLen, 0u.toUsize()))
        return Result.Ok<Digest, FinishError>(Digest(algorithm = this.algorithm, value = this.state.formatOutput()))
    }

    public open fun blockDataOrder(data: List<UByte>, cpuFeatures: Features): Pair<Usize, List<UByte>> = (this.algorithm.blockDataOrder)(this.state, data, cpuFeatures)

    public companion object {
        public fun new(algorithm: Algorithm): BlockContext = BlockContext(state = algorithm.initialState.clone(), completedBytes = 0uL, algorithm = algorithm)
    }
}

public typealias InputTooLongError = io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError<ULong>

public sealed class FinishError {
    public class InputTooLong internal constructor(
        valueCtorArg: InputTooLongError,
    ) : FinishError() {
        public var value: InputTooLongError = valueCtorArg
            internal set

        public operator fun component1(): InputTooLongError = this.value

        public fun copy(value: InputTooLongError = this.value): InputTooLong = InputTooLong(valueCtorArg = value)

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is InputTooLong) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        public companion object {
            public operator fun invoke(
                value: InputTooLongError,
            ): InputTooLong =
                InputTooLong(
                    valueCtorArg = value,
                )
        }
    }
    public data class PendingNotAPartialBlock(
        public var value: Usize,
    ) : FinishError()

    public companion object {
        public fun inputTooLong(value: InputTooLongError): FinishError = FinishError.InputTooLong(value)

        public fun pendingNotAPartialBlockInner(value: Usize): FinishError = FinishError.PendingNotAPartialBlock(value)

        public fun pendingNotAPartialBlock(padding: List<UByte>?): FinishError =
            when (padding) {
                null -> FinishError.pendingNotAPartialBlockInner(0u.toUsize())
                else -> {
                    val padding1 = padding
                    FinishError.pendingNotAPartialBlockInner(padding1.size.toUsize())
                }
            }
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
    public var numPending: Usize,
) {
    public open fun clone(): Context = Context(block.clone(), pending.copyOf(), numPending)

    /**
     * Updates the digest with all the data in `data`.
     */
    public open fun update(data: List<UByte>) {
        val cpuFeatures = features()
        val blockLen = this.block.algorithm.blockLen()
        val buffer =
            this.pending
                .chunksExactMut((this.pending.size + 1).toUsize())
                .intoRemainder()
                .subList(0, blockLen.toIndex())
        val toDigest1 =
            if (this.numPending == 0u.toUsize()) {
                data
            } else {
                val bufferToFill1 =
                    when (
                        val matchVal =
                            run {
                                val rRecv = buffer
                                val rStart = this.numPending
                                val rEnd = rRecv.size.toUsize()
                                if (rStart <= rEnd && rEnd <= rRecv.size.toUsize()) rRecv.subList(rStart.toIndex(), rEnd.toIndex()) else null
                            }
                    ) {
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
                when (val matchVal1 = splitAtChecked(data, bufferToFill1.size.toUsize())) {
                    null -> {
                        this.numPending += data.size.toUsize()
                        // If `data` isn't enough to complete a block, buffer it and stop.
                        check(this.numPending < blockLen)
                        return
                    }
                    else -> {
                        val justCopied = matchVal1.first
                        val toDigest = matchVal1.second
                        check(bufferToFill1.size.toUsize() == justCopied.size.toUsize())
                        check(this.numPending + justCopied.size.toUsize() == blockLen)
                        val leftover = this.block.update(buffer, cpuFeatures)
                        check(leftover.size.toUsize() == 0u.toUsize())
                        this.numPending = 0u.toUsize()
                        toDigest
                    }
                }
            }
        val leftover1 = this.block.update(toDigest1, cpuFeatures)
        overwriteAtStart(buffer, leftover1)
        this.numPending = leftover1.size.toUsize()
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
        return this.tryFinish(cpu).mapErr({ erase<InputTooLongError>(it) }).unwrap()
    }

    public open fun tryFinish(cpuFeatures: Features): Result<Digest, InputTooLongError> {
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
        public fun new(algorithm: Algorithm): Context = Context(block = BlockContext.new(algorithm), pending = UByteArray(MAX_BLOCK_LEN.toIndex()) { 0u.toUByte() }, numPending = 0u.toUsize())

        public fun cloneFrom(block: BlockContext): Context = Context(block = block.clone(), pending = UByteArray(MAX_BLOCK_LEN.toIndex()) { 0u.toUByte() }, numPending = 0u.toUsize())
    }
}

/**
 * Returns the digest of `data` using the given digest algorithm.
 */
public fun digest(algorithm: Algorithm, data: List<UByte>): Digest {
    val cpu = features()
    return Digest.computeFrom(algorithm, data, cpu).mapErr({ erase<InputTooLongError>(it) }).unwrap()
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
    public open fun clone(): Digest = Digest(value.clone(), algorithm)

    /**
     * The algorithm that was used to calculate the digest value.
     */
    public open fun algorithm(): Algorithm = this.algorithm

    public override fun asRef(): List<UByte> = ((this.value.value).sliceArray(0 until this.algorithm.outputLen().toIndex())).asList()

    public open fun fmt(fmt: StringBuilder): Result<Unit, Error> {
        fmt.append("${this.algorithm}:")
        return writeHexBytes(fmt, this.asRef())
    }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public fun computeFrom(algorithm: Algorithm, data: List<UByte>, cpu: Features): Result<Digest, InputTooLongError> {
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
    internal var chainingLen: Usize,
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
    public open fun blockLen(): Usize = this.blockLen.into()

    /**
     * The size of the chaining value of the digest function, in bytes.
     *
     * For non-truncated algorithms (SHA-1, SHA-256, SHA-512), this is equal
     * to [Self.outputLen]. For truncated algorithms (e.g. SHA-384,
     * SHA-512/256), this is equal to the length before truncation. This is
     * mostly helpful for determining the size of an HMAC key that is
     * appropriate for the digest algorithm.
     */
    public open fun chainingLen(): Usize = this.chainingLen

    /**
     * The length of a finalized digest.
     */
    public open fun outputLen(): Usize = this.outputLen.into()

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

    public fun toIsize(): Isize = kmDiscriminant().toIsize()

    public fun toUsize(): Usize = kmDiscriminant().toUsize()

    final override fun toString(): String =
        when (this) {
            Sha1 -> "SHA1"
            Sha256 -> "SHA256"
            Sha384 -> "SHA384"
            Sha512 -> "SHA512"
            Sha512256 -> "SHA512_256"
        }
}

/**
 * The maximum output length ([Algorithm.outputLen]) of all the
 * algorithms in this module.
 */
public val MAX_OUTPUT_LEN: Usize by lazy {
    OutputLen.MAX.into()
}

/**
 * The maximum chaining length ([Algorithm.chainingLen]) of all the
 * algorithms in this module.
 */
public val MAX_CHAINING_LEN: Usize by lazy {
    MAX_OUTPUT_LEN
}

/**
 * SHA-1 as specified in [FIPS 180-4]. Deprecated.
 *
 * [FIPS 180-4]: http://nvlpubs.nist.gov/nistpubs/FIPS/NIST.FIPS.180-4.pdf
 */
public val SHA1_FOR_LEGACY_USE_ONLY: Algorithm by lazy {
    Algorithm(outputLen = OUTPUT_LEN, chainingLen = CHAINING_LEN, blockLen = BLOCK_LEN, blockDataOrder = ::sha1BlockDataOrder, initialState = DynState.new32(mutableListOf(Wrapping(0x67452301u), Wrapping(0xefcdab89u), Wrapping(0x98badcfeu), Wrapping(0x10325476u), Wrapping(0xc3d2e1f0u), Wrapping(0u), Wrapping(0u), Wrapping(0u))), id = AlgorithmID.Sha1)
}

/**
 * The length of the output of SHA-256, in bytes.
 */
public val SHA256_OUTPUT_LEN: Usize by lazy {
    OutputLen.T256.into()
}

/**
 * SHA-256 as specified in [FIPS 180-4].
 *
 * [FIPS 180-4]: http://nvlpubs.nist.gov/nistpubs/FIPS/NIST.FIPS.180-4.pdf
 */
public val SHA256: Algorithm by lazy {
    Algorithm(
        outputLen = OutputLen.T256,
        chainingLen = SHA256_OUTPUT_LEN,
        blockLen = SHA256_BLOCK_LEN,
        blockDataOrder = ::sha256BlockDataOrder,
        initialState =
            DynState.new32(
                mutableListOf(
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
}

public open class Output(
    public var value: UByteArray,
) {
    public var field0: UByteArray
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Output = Output(value.copyOf())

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
                        (PrimitiveArrayLayouts.uByteArray(MAX_OUTPUT_LEN.toIndex())).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uByteArray(MAX_OUTPUT_LEN.toIndex())).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Output> = TYPE_LAYOUT
    }
}

/**
 * The length of the output of SHA-512, in bytes.
 */
public val SHA512_OUTPUT_LEN: Usize by lazy {
    OutputLen.T512.into()
}

/**
 * SHA-384 as specified in [FIPS 180-4].
 *
 * [FIPS 180-4]: http://nvlpubs.nist.gov/nistpubs/FIPS/NIST.FIPS.180-4.pdf
 */
public val SHA384: Algorithm by lazy {
    Algorithm(
        outputLen = OutputLen.T384,
        chainingLen = SHA512_OUTPUT_LEN,
        blockLen = SHA512_BLOCK_LEN,
        blockDataOrder = ::sha512BlockDataOrder,
        initialState =
            DynState.new64(
                mutableListOf(
                    Wrapping(0xcbbb9d5dc1059ed8uL),
                    Wrapping(0x629a292a367cd507uL),
                    Wrapping(0x9159015a3070dd17uL),
                    Wrapping(0x152fecd8f70e5939uL),
                    Wrapping(0x67332667ffc00b31uL),
                    Wrapping(0x8eb44a8768581511uL),
                    Wrapping(0xdb0c2e0d64f98fa7uL),
                    Wrapping(0x47b5481dbefa4fa4uL),
                ),
            ),
        id = AlgorithmID.Sha384,
    )
}

/**
 * SHA-512 as specified in [FIPS 180-4].
 *
 * [FIPS 180-4]: http://nvlpubs.nist.gov/nistpubs/FIPS/NIST.FIPS.180-4.pdf
 */
public val SHA512: Algorithm by lazy {
    Algorithm(
        outputLen = OutputLen.T512,
        chainingLen = SHA512_OUTPUT_LEN,
        blockLen = SHA512_BLOCK_LEN,
        blockDataOrder = ::sha512BlockDataOrder,
        initialState =
            DynState.new64(
                mutableListOf(
                    Wrapping(0x6a09e667f3bcc908uL),
                    Wrapping(0xbb67ae8584caa73buL),
                    Wrapping(0x3c6ef372fe94f82buL),
                    Wrapping(0xa54ff53a5f1d36f1uL),
                    Wrapping(0x510e527fade682d1uL),
                    Wrapping(0x9b05688c2b3e6c1fuL),
                    Wrapping(0x1f83d9abfb41bd6buL),
                    Wrapping(0x5be0cd19137e2179uL),
                ),
            ),
        id = AlgorithmID.Sha512,
    )
}

internal fun <T> formatOutput(input: MutableList<Wrapping<T>>, f: (T) -> UByteArray, n: Usize): Output {
    val output = Output(UByteArray(MAX_OUTPUT_LEN.toIndex()) { 0u.toUByte() })
    (
        output.value.chunksMut(n).zip(
            ArrayDeque(
                (ArrayDeque(input)).map({ param0 ->
                    val w = param0.value
                    f(w)
                }),
            ),
        )
    ).forEach({ (o, i) ->
        run {
            val srcTmp1 = i
            check(srcTmp1.size == o.size) { "source slice length (${srcTmp1.size}) does not match destination slice length (${o.size})" }
            for (idxTmp1 in srcTmp1.indices) o[idxTmp1] = srcTmp1[idxTmp1]
        }
    })
    return output
}

/**
 * SHA-512/256 as specified in [FIPS 180-4].
 *
 * This is *not* the same as just truncating the output of SHA-512, as
 * SHA-512/256 has its own initial state distinct from SHA-512's initial
 * state.
 *
 * [FIPS 180-4]: http://nvlpubs.nist.gov/nistpubs/FIPS/NIST.FIPS.180-4.pdf
 */
public val SHA512_256: Algorithm by lazy {
    Algorithm(
        outputLen = OutputLen.T256,
        chainingLen = SHA512_OUTPUT_LEN,
        blockLen = SHA512_BLOCK_LEN,
        blockDataOrder = ::sha512BlockDataOrder,
        initialState =
            DynState.new64(
                mutableListOf(
                    Wrapping(0x22312194fc2bf72cuL),
                    Wrapping(0x9f555fa3c84c64c2uL),
                    Wrapping(0x2393b86b6f53b151uL),
                    Wrapping(0x963877195940eabduL),
                    Wrapping(0x96283ee2a88effe3uL),
                    Wrapping(0xbe5e1e2553863992uL),
                    Wrapping(0x2b0199fc2c85b8aauL),
                    Wrapping(0x0eb72ddc81c52ca2uL),
                ),
            ),
        id = AlgorithmID.Sha512256,
    )
}

/**
 * The maximum block length ([Algorithm.blockLen]) of all the algorithms
 * in this module.
 */
public val MAX_BLOCK_LEN: Usize by lazy {
    BlockLen.MAX.into()
}

/**
 * The length of the output of SHA-1, in bytes.
 */
public val SHA1_OUTPUT_LEN: Usize by lazy {
    OUTPUT_LEN.into()
}

/**
 * The length of the output of SHA-384, in bytes.
 */
public val SHA384_OUTPUT_LEN: Usize by lazy {
    OutputLen.T384.into()
}

/**
 * The length of the output of SHA-512/256, in bytes.
 */
public val SHA512_256_OUTPUT_LEN: Usize by lazy {
    OutputLen.T256.into()
}

public sealed class BlockLen(
    public val value: Int,
) {
    public data object T512 : BlockLen((512u.toUsize() / 8u.toUsize()).toIndex())
    public data object T1024 : BlockLen((1024u.toUsize() / 8u.toUsize()).toIndex())

    public fun toByte(): Byte = value.toByte()

    public fun toUByte(): UByte = value.toUByte()

    public fun toShort(): Short = value.toShort()

    public fun toUShort(): UShort = value.toUShort()

    public fun toInt(): Int = value

    public fun toUInt(): UInt = value.toUInt()

    public fun toLong(): Long = value.toLong()

    public fun toULong(): ULong = value.toULong()

    public fun toIsize(): Isize = value.toIsize()

    public fun toUsize(): Usize = value.toUsize()

    public open fun into(): Usize = this.toUsize()

    public open fun lenLen(): Usize {
        val lenLen =
            when (this) {
                BlockLen.T512 -> LenLen.T64
                BlockLen.T1024 -> LenLen.T128
            }
        return lenLen.toUsize()
    }

    public companion object {
        public val MAX: BlockLen = BlockLen.T1024
    }
}

public sealed class LenLen(
    public val value: Int,
) {
    public data object T64 : LenLen((64u.toUsize() / 8u.toUsize()).toIndex())
    public data object T128 : LenLen((128u.toUsize() / 8u.toUsize()).toIndex())

    public fun toByte(): Byte = value.toByte()

    public fun toUByte(): UByte = value.toUByte()

    public fun toShort(): Short = value.toShort()

    public fun toUShort(): UShort = value.toUShort()

    public fun toInt(): Int = value

    public fun toUInt(): UInt = value.toUInt()

    public fun toLong(): Long = value.toLong()

    public fun toULong(): ULong = value.toULong()

    public fun toIsize(): Isize = value.toIsize()

    public fun toUsize(): Usize = value.toUsize()
}

public sealed class OutputLen(
    public val value: Int,
) {
    public data object T160 : OutputLen((160u.toUsize() / 8u.toUsize()).toIndex())
    public data object T256 : OutputLen((256u.toUsize() / 8u.toUsize()).toIndex())
    public data object T384 : OutputLen((384u.toUsize() / 8u.toUsize()).toIndex())
    public data object T512 : OutputLen((512u.toUsize() / 8u.toUsize()).toIndex())

    public fun toByte(): Byte = value.toByte()

    public fun toUByte(): UByte = value.toUByte()

    public fun toShort(): Short = value.toShort()

    public fun toUShort(): UShort = value.toUShort()

    public fun toInt(): Int = value

    public fun toUInt(): UInt = value.toUInt()

    public fun toLong(): Long = value.toLong()

    public fun toULong(): ULong = value.toULong()

    public fun toIsize(): Isize = value.toIsize()

    public fun toUsize(): Usize = value.toUsize()

    public open fun into(): Usize = this.toUsize()

    public companion object {
        public val MAX: OutputLen = OutputLen.T512
    }
}

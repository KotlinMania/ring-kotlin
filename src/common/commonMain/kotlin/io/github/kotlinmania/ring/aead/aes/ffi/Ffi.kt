// port-lint: source aead/aes/ffi.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.aes.ffi

import io.github.kotlinmania.ring.aead.aes.BLOCK_LEN
import io.github.kotlinmania.ring.aead.aes.Block
import io.github.kotlinmania.ring.aead.aes.KeyBytes
import io.github.kotlinmania.ring.aead.aes.Overlapping
import io.github.kotlinmania.ring.aead.aes.incrementByLessSafe
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.convert.num.tryFrom
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUint
import io.github.kotlinmania.rustlang.core.ffi.primitives.toCInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.toCUint
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.allocateNativeCell
import io.github.kotlinmania.rustlang.core.mem.maybeuninit.MaybeUninit
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU32
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.num.nonzero.tryFromNonZeroUInt
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.cast
import io.github.kotlinmania.rustlang.core.ptr.mutptr.cast
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.toUsize

// SAFETY:
//   * The caller must ensure that `$ key` was initialized with the
//     `setEncryptKey` invocation that `$ name` requires.
//   * The caller must ensure that fhe function `$ name` satisfies the conditions
//     for the `f` parameter to `ctr32EncryptBlocks`.

public fun interface NewFCallback {
    public operator fun invoke(arg0: ConstPtr, arg1: BitLength<CInt>, arg2: MutPtr): CInt
}

public fun interface EncryptBlockFCallback {
    public operator fun invoke(arg0: Block, arg1: MutPtr, arg2: AesKey)
}

public fun interface Ctr32EncryptBlocksFCallback {
    public operator fun invoke(input: ConstPtr, output: MutPtr, blocks: NonZeroSizeT, key: AesKey, ivec: Counter)
}

/**
 * nonce || big-endian counter.
 */
public open class Counter internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(BLOCK_LEN.toIndex()),
) {
    public var field0: UByteArray
        get() = value
        set(v) {
            value = v
        }

    public var value: UByteArray
        get() = fieldLayout.readNative(fieldStorage.rawAddress)
        set(value) {
            fieldLayout.writeNative(fieldStorage.rawAddress, value)
        }

    internal constructor(value: UByteArray, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(BLOCK_LEN.toIndex())) : this(allocateNativeCell(value, fieldLayout), fieldLayout)

    public fun pointerLayout(): TypeLayout<Counter> = TransparentTypeLayout(fieldLayout, { ptr, layout -> Counter(ptr, layout) }, { it.value })

    public companion object {
        public operator fun invoke(value: UByteArray, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(BLOCK_LEN.toIndex())): Counter = Counter(value, fieldLayout)

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(BLOCK_LEN.toIndex())): Counter = Counter(fieldStorage, fieldLayout)

        public fun typeLayout(): TypeLayout<Counter> = TransparentTypeLayout(PrimitiveArrayLayouts.uByteArray(BLOCK_LEN.toIndex()), { ptr, layout -> Counter(ptr, layout) }, { it.value })
    }
}

// Keep this in sync with AES_KEY in aes.h.
public open class AesKey(
    public var rdKey: UIntArray,
    public var rounds: CUint,
) {
    public open fun clone(): AesKey = AesKey(rdKey.copyOf(), rounds)

    public open fun encryptBlock(f: EncryptBlockFCallback, a: Block): Block {
        val result = MaybeUninit.uninit(PrimitiveArrayLayouts.uByteArray(BLOCK_LEN.toIndex()))
        return run {
            f(a, result.asMutPtr(), this)
            result.assumeInit()
        }
    }

    /**
     * SAFETY:
     *   * `f` must not read more than `blocks` blocks from `input`.
     *   * `f` must write exactly `block` blocks to `output`.
     *   * In particular, `f` must handle blocks == 0 without reading from `input`
     *     or writing to `output`.
     *   * `f` must support the input overlapping with the output exactly or
     *     with any nonnegative offset `n` (i.e. `input == output.add(n)`);
     *     `f` does NOT need to support the cases where input < output.
     *   * `key` must have been initialized with the `setEncryptKey` invocation
     *      that corresponds to `f`.
     *   * `f` may inspect CPU features.
     */
    public open fun ctr32EncryptBlocks(f: Ctr32EncryptBlocksFCallback, inOut: Overlapping, ctr: Counter) {
        inOut.withInputOutputLen(
            closure@{ input: ConstPtr, output: MutPtr, len: Usize ->
                check(len % BLOCK_LEN == 0u.toUsize())
                val blocks1 =
                    when (val matchVal = NonZeroUsize.new(len / BLOCK_LEN)) {
                        null -> {
                            return@closure
                        }
                        else -> {
                            val blocks = matchVal
                            blocks
                        }
                    }
                val input1: ConstPtr = input.cast()
                val output1: MutPtr = output.cast()
                val blocksU32: NonZeroU32 =
                    UInt
                        .tryFrom(blocks1.get())
                        .andThen(::tryFromNonZeroUInt)
                        .map { NonZeroU32.newUnchecked(it.get()) }
                        .unwrap()
                // SAFETY:
                // * `input` points to `blocks` blocks.
                // * `output` points to space for `blocks` blocks to be written.
                // * input == output.add(n), where n == src.start, and the caller is
                // responsible for ensuing this sufficient for `f` to work correctly.
                // * `blocks` is non-zero so `f` doesn't have to work for empty slices.
                // * The caller is responsible for ensuring `key` was initialized by the
                // `setEncryptKey` invocation required by `f`.
                run {
                    f(input1, output1, blocks1, this, ctr)
                }
                ctr.incrementByLessSafe(blocksU32)
            },
        )
    }

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<AesKey> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "AesKey",
                    fields =
                        listOf(
                            FieldSpec("rdKey", ((4u.toUsize() * (MAX_ROUNDS + 1u)).toLong() * (PrimitiveLayouts.U32).strideBytes), 4L),
                            FieldSpec("rounds", 4L, 4L),
                        ),
                    repr = ReprKind.C,
                ),
                { addr ->
                    AesKey(
                        (PrimitiveArrayLayouts.uIntArray((4u.toUsize() * (MAX_ROUNDS + 1u)).toIndex())).readNative(addr),
                        (PrimitiveLayouts.C_UINT).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("rounds")),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uIntArray((4u.toUsize() * (MAX_ROUNDS + 1u)).toIndex())).writeNative(addr, value.rdKey)
                    (PrimitiveLayouts.C_UINT).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("rounds"), value.rounds)
                },
            )

        public fun typeLayout(): StructTypeLayout<AesKey> = TYPE_LAYOUT

        public fun new(f: NewFCallback, bytes: KeyBytes): Result<AesKey, Unspecified> =
            withStackFrame { stackFrame ->
                val localStorageL43C8 = stackFrame.alloc(AesKey.TYPE_LAYOUT, AesKey(rdKey = UIntArray((4u.toUsize() * (MAX_ROUNDS + 1u)).toIndex()) { 0u }, rounds = 0u.toCUint()))
                val (bytes3, keyBits) =
                    when (bytes) {
                        is KeyBytes.Aes128 -> {
                            val (bytes1) = bytes
                            Pair(bytes1.asList(), BitLength.fromBits(128.toCInt()))
                        }
                        is KeyBytes.Aes256 -> {
                            val (bytes2) = bytes
                            Pair(bytes2.asList(), BitLength.fromBits(256.toCInt()))
                        }
                    }
                // Unusually, in this case zero means success and non-zero means failure.
                if (0.toCInt() == f(bytes3.asPtr(), keyBits, localStorageL43C8.asMutPtr())) {
                    check(localStorageL43C8.read().rounds != 0u.toCUint())
                    // Sanity check initialization.
                    Result.Ok<AesKey, Unspecified>(localStorageL43C8.read())
                } else {
                    Result.Err<AesKey, Unspecified>(Unspecified())
                }
            }
    }
}

// Keep this in sync with `AES_MAXNR` in aes.h.
public val MAX_ROUNDS: Usize = 14u.toUsize()

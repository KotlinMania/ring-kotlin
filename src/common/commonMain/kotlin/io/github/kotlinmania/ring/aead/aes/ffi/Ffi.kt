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
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUint
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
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
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.MutRef
import io.github.kotlinmania.rustlang.core.ptr.constptr.cast
import io.github.kotlinmania.rustlang.core.ptr.constptr.read
import io.github.kotlinmania.rustlang.core.ptr.mutptr.cast
import io.github.kotlinmania.rustlang.core.ptr.mutptr.read
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr

// SAFETY:
//   * The caller must ensure that `$ key` was initialized with the
//     `setEncryptKey` invocation that `$ name` requires.
//   * The caller must ensure that fhe function `$ name` satisfies the conditions
//     for the `f` parameter to `ctr32EncryptBlocks`.

public fun interface NewFCallback {
    public operator fun invoke(arg0: ConstPtr, arg1: BitLength<CInt>, arg2: MutPtr): CInt
}

public fun interface EncryptBlockFCallback {
    public operator fun invoke(arg0: ConstPtr, arg1: MutPtr, arg2: ConstPtr)
}

public fun interface Ctr32EncryptBlocksFCallback {
    public operator fun invoke(input: ConstPtr, output: MutPtr, blocks: NonZeroSizeT, key: ConstPtr, ivec: ConstPtr)
}

/**
 * nonce || big-endian counter.
 */
public open class Counter internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout(),
) {
    public var field0: UByteArray
        get() = value
        set(v) {
            value = v
        }

    public var value: UByteArray
        get() = fieldLayout.readNative(fieldStorage.rawAddress)
        set(value) { fieldLayout.writeNative(fieldStorage.rawAddress, value) }

    internal constructor(value: UByteArray, fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout()) : this(allocateNativeCell(value, fieldLayout), fieldLayout)

    public fun pointerLayout(): TypeLayout<Counter> = TransparentTypeLayout(fieldLayout, { ptr, layout -> Counter(ptr, layout) }, { it.value })

    public companion object {
        public operator fun invoke(value: UByteArray, fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout()): Counter = Counter(value, fieldLayout)

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout()): Counter = Counter(fieldStorage, fieldLayout)

        public fun typeLayout(): TypeLayout<Counter> = TransparentTypeLayout(PrimitiveArrayLayouts.uByteArray(BLOCK_LEN), { ptr, layout -> Counter(ptr, layout) }, { it.value })
    }
}

// Keep this in sync with AES_KEY in aes.h.
public open class AesKey(
    public var rdKey: UIntArray,
    public var rounds: CUint,
) {
    public open fun clone(): AesKey = AesKey(rdKey, rounds)

    public open fun encryptBlock(f: EncryptBlockFCallback, a: Block): Block {
        val result = MaybeUninit.uninit(NativeHandleTypeLayout<Block>())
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
    public open fun ctr32EncryptBlocks(f: Ctr32EncryptBlocksFCallback, inOut: Overlapping, ctr: MutRef<Counter>) {
        inOut.withInputOutputLen(
            closure@{ input, output, len ->
                check(len % BLOCK_LEN == 0)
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
                val blocksU32: NonZeroU32 = blocks1.tryInto().unwrap()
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
                (ctr).read().incrementByLessSafe(blocksU32)
            },
        )
    }

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<AesKey> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "AesKey",
                    fields = listOf(
                        FieldSpec("rdKey", ((4 * (MAX_ROUNDS + 1)).toLong() * (PrimitiveLayouts.U32).strideBytes), 4L),
                        FieldSpec("rounds", 4L, 4L),
                    ),
                    repr = ReprKind.C,
                ),
                { addr ->
                    AesKey(
                        (PrimitiveArrayLayouts.uIntArray(4 * (MAX_ROUNDS + 1))).readNative(addr),
                        (PrimitiveLayouts.U32).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("rounds")),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uIntArray(4 * (MAX_ROUNDS + 1))).writeNative(addr, value.rdKey)
                    (PrimitiveLayouts.U32).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("rounds"), value.rounds)
                },
            )

        public fun typeLayout(): StructTypeLayout<AesKey> = TYPE_LAYOUT

        public fun new(f: NewFCallback, bytes: KeyBytes): Result<AesKey, Unspecified> {
            return withStackFrame { stackFrame ->
                val localStorageL43C8 = stackFrame.alloc(NativeHandleTypeLayout<AesKey>(), AesKey(rdKey = UIntArray(4 * (MAX_ROUNDS + 1)) { 0u }, rounds = 0u))
                val (bytes3, keyBits) =
                    when (bytes) {
                        is KeyBytes.Aes128 -> {
                            val (bytes1) = bytes
                            Pair(bytes1, BitLength.fromBits(128))
                        }
                        is KeyBytes.Aes256 -> {
                            val (bytes2) = bytes
                            Pair(bytes2, BitLength.fromBits(256))
                        }
                    }
                // Unusually, in this case zero means success and non-zero means failure.
                return if (0 == f(bytes3.asPtr(), keyBits, localStorageL43C8.asMutPtr())) {
                    check(localStorageL43C8.read().rounds != 0u)
                    // Sanity check initialization.
                    Result.Ok<AesKey, Unspecified>(localStorageL43C8.read())
                } else {
                    Result.Err<AesKey, Unspecified>(Unspecified())
                }
            }
        }
    }
}

// Keep this in sync with `AES_MAXNR` in aes.h.
public val MAX_ROUNDS: Int = 14

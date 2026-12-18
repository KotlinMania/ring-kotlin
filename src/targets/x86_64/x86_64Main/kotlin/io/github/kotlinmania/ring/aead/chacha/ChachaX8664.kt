// port-lint: source aead/chacha.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha

import io.github.kotlinmania.ring.aead.chacha.ffi.chacha20Ctr32Ffi
import io.github.kotlinmania.ring.aead.nonce.NONCE_LEN
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.aead.quic.Sample
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.cpu.intel.Avx2
import io.github.kotlinmania.ring.cpu.intel.Ssse3
import io.github.kotlinmania.ring.cpu.intel.getFeatureAvx2
import io.github.kotlinmania.ring.cpu.intel.getFeatureSsse3
import io.github.kotlinmania.ring.polyfill.arraysplitmap.arraySplitMapU8x32ToU32x8
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.slice.splitAt
import io.github.kotlinmania.rustlang.core.toUsize

public fun interface FnCallback {
    public operator fun invoke(arg0: MutPtr, arg1: ConstPtr, arg2: SizeT, arg3: UIntArray, arg4: Counter)
}

public actual open class Key actual constructor(
    public actual var words: UIntArray,
) {
    public actual open fun clone(): Key = Key(words.copyOf())

    // Encrypts `inOut` with the counter 0 and returns counter 1,
    // where the counter is derived from the nonce `nonce`.
    public actual open fun encryptSingleBlockWithCtr0(nonce: Nonce, inOut: UByteArray, cpu: Features, n: Usize): Counter {
        check(n <= BLOCK_LEN)
        val (zero, one) = Counter.zeroOneLessSafe(nonce, fieldLayout = PrimitiveArrayLayouts.uIntArray(4))
        this.encrypt(zero, Overlapping.from(inOut.chunksExactMut((inOut.size + 1).toUsize()).intoRemainder()), cpu)
        return one
    }

    public actual open fun newMask(sample: Sample): UByteArray {
        val cpu = features()
        // Note: Remove this.
        val (ctr, nonce) = sample.chunksExactMut((sample.size + 1).toUsize()).intoRemainder().splitAt(4u.toUsize())
        val ctr1 =
            run {
                val bytesTmp0 = ctr
                ((bytesTmp0[3].toUInt() shl 24) or (bytesTmp0[2].toUInt() shl 16) or (bytesTmp0[1].toUInt() shl 8) or bytesTmp0[0].toUInt())
            }
        val nonce1 =
            Nonce.assumeUniqueForKey(
                run {
                    val slice = nonce
                    check(slice.size == NONCE_LEN.toIndex())
                    slice.toUByteArray()
                },
            )
        val ctr2 = Counter.fromNonceAndCtr(nonce1, ctr1, fieldLayout = PrimitiveArrayLayouts.uIntArray(4))
        val out: UByteArray = UByteArray(5) { 0u.toUByte() }
        this.encrypt(ctr2, Overlapping.from(out.chunksExactMut((out.size + 1).toUsize()).intoRemainder()), cpu)
        return out
    }

    public actual open fun encrypt(counter: Counter, inOut: Overlapping, cpu: Features) {
        val SSE_MIN_LEN: Usize = 128u.toUsize() + 1u.toUsize()
        // Also AVX2, SSSE3_4X, SSSE3
        if (inOut.len() >= SSE_MIN_LEN) {
            val values = cpu.values()
            when (val matchVal = values.getFeatureAvx2()) {
                null -> {}
                else -> {
                    val cpu1 = matchVal
                    return run {
                        fun chaCha20Ctr32Avx2(out: MutPtr, input: ConstPtr, inLen: SizeT, key: UIntArray, counter1: Counter) = encryptExternChaCha20Ctr32Avx2(out, input, inLen, key, counter1)
                        chacha20Ctr32Ffi<Avx2>(this, counter, inOut, cpu1, ::chaCha20Ctr32Avx2, SSE_MIN_LEN)
                    }
                }
            }
            when (val matchVal1 = values.getFeatureSsse3()) {
                null -> {}
                else -> {
                    val cpu2 = matchVal1
                    return run {
                        fun chaCha20Ctr32Ssse34x(out: MutPtr, input: ConstPtr, inLen: SizeT, key: UIntArray, counter1: Counter) = encryptExternChaCha20Ctr32Ssse34x(out, input, inLen, key, counter1)
                        chacha20Ctr32Ffi<Ssse3>(this, counter, inOut, cpu2, ::chaCha20Ctr32Ssse34x, SSE_MIN_LEN)
                    }
                }
            }
        }
        if (inOut.len() >= 1u) {
            run {
                fun chaCha20Ctr32Nohw(out: MutPtr, input: ConstPtr, inLen: SizeT, key: UIntArray, counter1: Counter) = encryptExternChaCha20Ctr32Nohw(out, input, inLen, key, counter1)
                chacha20Ctr32Ffi<Unit>(this, counter, inOut, Unit, ::chaCha20Ctr32Nohw, 1u.toUsize())
            }
        }
    }

    public actual open fun wordsLessSafe(): UIntArray = this.words

    public actual companion object {
        public actual val TYPE_LAYOUT: StructTypeLayout<Key> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Key",
                    fields =
                        listOf(
                            FieldSpec("words", ((KEY_LEN / 4u).toLong() * (PrimitiveLayouts.U32).strideBytes), 4L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Key(
                        (PrimitiveArrayLayouts.uIntArray((KEY_LEN / 4u).toIndex())).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uIntArray((KEY_LEN / 4u).toIndex())).writeNative(addr, value.words)
                },
            )

        public actual fun typeLayout(): StructTypeLayout<Key> = TYPE_LAYOUT

        public actual fun new(value: UByteArray): Key = Key(words = arraySplitMapU8x32ToU32x8(value, { bytes: UByteArray -> ((bytes[3].toUInt() shl 24) or (bytes[2].toUInt() shl 16) or (bytes[1].toUInt() shl 8) or bytes[0].toUInt()) }))
    }
}

internal expect fun encryptExternChaCha20Ctr32Avx2(out: MutPtr, input: ConstPtr, inLen: SizeT, key: UIntArray, counter1: Counter)

internal expect fun encryptExternChaCha20Ctr32Ssse34x(out: MutPtr, input: ConstPtr, inLen: SizeT, key: UIntArray, counter1: Counter)

internal expect fun encryptExternChaCha20Ctr32Nohw(out: MutPtr, input: ConstPtr, inLen: SizeT, key: UIntArray, counter1: Counter)

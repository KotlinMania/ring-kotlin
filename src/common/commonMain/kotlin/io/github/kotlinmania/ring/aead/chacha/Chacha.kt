// port-lint: source aead/chacha.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha

import io.github.kotlinmania.cfgif.cfgif.cfgIf
import io.github.kotlinmania.ring.aead.chacha.ffi.chacha20Ctr32Ffi
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.aead.quic.Sample
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.GetFeature
import io.github.kotlinmania.ring.cpu.arm.Neon
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.cpu.getFeature
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.slice.splitAt
import io.github.kotlinmania.rustlang.core.str.len

public typealias Overlapping = io.github.kotlinmania.ring.aead.overlapping.base.Overlapping<UByte>

public open class Key(
    public var words: UIntArray,
) {
    public open fun clone(): Key = Key(words)

    // Encrypts `inOut` with the counter 0 and returns counter 1,
    // where the counter is derived from the nonce `nonce`.
    public open fun encryptSingleBlockWithCtr0(nonce: Nonce, inOut: UByteArray, cpu: Features, n: Int = inOut.size): Counter {
        check(n <= BLOCK_LEN)
        val (zero, one) = Counter.zeroOneLessSafe(nonce)
        this.encrypt(zero, inOut.asMut().into(), cpu)
        return one
    }

    public open fun newMask(sample: Sample): UByteArray {
        val cpu = features()
        // Note: Remove this.
        val (ctr, nonce) = sample.splitAt(4)
        val ctr1 =
            run {
                val bytesTmp0 = ctr
                ((bytesTmp0[3].toUInt() shl 24) or (bytesTmp0[2].toUInt() shl 16) or (bytesTmp0[1].toUInt() shl 8) or bytesTmp0[0].toUInt())
            }
        val nonce1 = Nonce.assumeUniqueForKey(nonce.toUByteArray())
        val ctr2 = Counter.fromNonceAndCtr(nonce1, ctr1)
        val out: UByteArray = UByteArray(5) { 0u.toUByte() }
        this.encrypt(ctr2, out.asMut().into(), cpu)
        return out
    }

    public open fun encrypt(counter: Counter, inOut: Overlapping, cpu: Features) {
        val NEON_MIN_LEN: Int = 192 + 1
        if (inOut.len() >= NEON_MIN_LEN) {
            when (val matchVal = cpu.getFeature()) {
                null -> {}
                else -> {
                    val cpu1 = matchVal
                    return chacha20Ctr32Ffi(NEON_MIN_LEN, Neon, Overlapping, ChaCha20Ctr32Neon, this, counter, inOut, cpu1)
                }
            }
        }
        if (inOut.len() >= 1) {
            chacha20Ctr32Ffi(1, Overlapping, ChaCha20Ctr32Nohw, this, counter, inOut, Unit)
        }
    }

    public open fun wordsLessSafe(): UIntArray = this.words

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Key> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Key",
                    fields =
                        listOf(
                            FieldSpec("words", ((KEY_LEN / 4).toLong() * (PrimitiveLayouts.U32).strideBytes), 4L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Key(
                        (PrimitiveArrayLayouts.uIntArray(KEY_LEN / 4)).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uIntArray(KEY_LEN / 4)).writeNative(addr, value.words)
                },
            )

        public fun typeLayout(): StructTypeLayout<Key> = TYPE_LAYOUT

        public fun new(value: UByteArray): Key = Key(words = value.arraySplitMap(UInt::fromLeBytes))
    }
}

/**
 * Counter || Nonce, all native endian.
 */
public open class Counter(
    public var value: UIntArray,
) {
    public var field0: UIntArray
        get() = value
        set(v) {
            value = v
        }

    /**
     * This is "less safe" because it hands off management of the counter to
     * the caller.
     */
    public open fun intoWordsLessSafe(): UIntArray = this.value

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Counter> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Counter",
                    fields =
                        listOf(
                            FieldSpec("value", 16L, 4L),
                        ),
                    repr = ReprKind.TRANSPARENT,
                ),
                { addr ->
                    Counter(
                        (PrimitiveArrayLayouts.uIntArray(4)).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uIntArray(4)).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Counter> = TYPE_LAYOUT

        // Nonce-reuse: the caller must only use the first counter (0) for at most
        // a single block.
        public fun zeroOneLessSafe(nonce: Nonce): Pair<Counter, Counter> {
            val ctr0 = Counter.fromNonceAndCtr(nonce, 0u)
            val ctr1 = Counter(uintArrayOf(1u, n0, n1, n2))
            return Pair(ctr0, ctr1)
        }

        public fun fromNonceAndCtr(nonce: Nonce, ctr: UInt): Counter {
            val (n0, n1, n2) = nonce.asRef().arraySplitMap(UInt::fromLeBytes)
            return Counter(uintArrayOf(ctr, n0, n1, n2))
        }
    }
}

public val KEY_LEN: Int = 32

public val BLOCK_LEN: Int = 64

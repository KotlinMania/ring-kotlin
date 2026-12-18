// port-lint: source digest/sha1.rs
package io.github.kotlinmania.ring.digest.sha1

import io.github.kotlinmania.ring.digest.BlockLen
import io.github.kotlinmania.ring.digest.OutputLen
import io.github.kotlinmania.ring.digest.sha2.fallback.WORD_ZERO_WRAPPING_U32
import io.github.kotlinmania.ring.digest.sha2.fallback.chWrappingU32
import io.github.kotlinmania.ring.digest.sha2.fallback.majWrappingU32
import io.github.kotlinmania.ring.digest.sha2.fallback.wordFromBeBytesWrappingU32
import io.github.kotlinmania.ring.digest.sha2.sha232.State32
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.ring.polyfill.slice.aschunks.asChunks
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.num.rotateLeft
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping
import io.github.kotlinmania.rustlang.core.slice.get
import io.github.kotlinmania.rustlang.core.slice.set
import io.github.kotlinmania.rustlang.core.toUsize

public val BLOCK_LEN: BlockLen = BlockLen.T512

public val CHAINING_LEN: Usize = 160u.toUsize() / 8u.toUsize()

public val OUTPUT_LEN: OutputLen = OutputLen.T160

public val CHAINING_WORDS: Usize = CHAINING_LEN / 4u

public typealias W32 = Wrapping<UInt>

// FIPS 180-4 4.1.1
internal fun parity(x: W32, y: W32, z: W32): W32 = Wrapping((x.value xor y.value) xor z.value)

public typealias State = List<W32>

public val ROUNDS: Usize = 80u.toUsize()

public fun sha1BlockDataOrder(state: State32, data: AsChunks<UByte>) {
    val state1 = state
    // The unwrap won't fail because `CHAINING_WORDS` is smaller than the
    // length.
    val state2: MutableList<W32> = (state1.subList(0, CHAINING_WORDS.toIndex()))
    // SAFETY: The caller guarantees that this is called with data pointing to `num`
    // `BLOCK_LEN`-long blocks.
    run {
        val newValue = blockDataOrder(state2, data)
        for (i in newValue.indices) state2[i] = newValue[i]
    }
}

internal fun blockDataOrder(h: List<W32>, m: AsChunks<UByte>): List<W32> {
    val h1 = h.toMutableList()
    for (m1 in m.intoIter()) {
        val (m2: AsChunks<UByte>, remainder: List<UByte>) = asChunks(m1, sizeOf<UInt>(typeLayoutT = PrimitiveLayouts.U32))
        check(remainder.isEmpty())
        // FIPS 180-4 6.1.2 Step 1
        val w: MutableList<W32> = MutableList(ROUNDS.toIndex()) { WORD_ZERO_WRAPPING_U32 }
        run {
            val zipIter1 = m2.iterator()
            for (i in w.indices) {
                if (!zipIter1.hasNext()) break
                val mt = zipIter1.next()
                w[i] = wordFromBeBytesWrappingU32(mt.toUByteArray())
            }
        }
        for (t in 16u.toUsize() until ROUNDS) {
            val wt = Wrapping(((w[t - 3u].value xor w[t - 8u].value) xor w[t - 14u].value) xor w[t - 16u].value)
            w[t] = rotl(wt, 1u)
        }
        // FIPS 180-4 6.1.2 Step 2
        val a = h1[0]
        val b = h1[1]
        val c = h1[2]
        val d = h1[3]
        val e = h1[4]
        // FIPS 180-4 6.1.2 Step 3 with constants and functions from FIPS 180-4 (4.1.1, 4.2.1)
        val tupleVal = step3(a, b, c, d, e, w, 0u.toUsize(), Wrapping(0x5a827999u), ::chWrappingU32)

        @Suppress("UNCHECKED_CAST")
        val a1 = tupleVal[0] as W32

        @Suppress("UNCHECKED_CAST")
        val b1 = tupleVal[1] as W32

        @Suppress("UNCHECKED_CAST")
        val c1 = tupleVal[2] as W32

        @Suppress("UNCHECKED_CAST")
        val d1 = tupleVal[3] as W32

        @Suppress("UNCHECKED_CAST")
        val e1 = tupleVal[4] as W32
        val tupleVal1 = step3(a1, b1, c1, d1, e1, w, 20u.toUsize(), Wrapping(0x6ed9eba1u), ::parity)

        @Suppress("UNCHECKED_CAST")
        val a2 = tupleVal1[0] as W32

        @Suppress("UNCHECKED_CAST")
        val b2 = tupleVal1[1] as W32

        @Suppress("UNCHECKED_CAST")
        val c2 = tupleVal1[2] as W32

        @Suppress("UNCHECKED_CAST")
        val d2 = tupleVal1[3] as W32

        @Suppress("UNCHECKED_CAST")
        val e2 = tupleVal1[4] as W32
        val tupleVal2 = step3(a2, b2, c2, d2, e2, w, 40u.toUsize(), Wrapping(0x8f1bbcdcu), ::majWrappingU32)

        @Suppress("UNCHECKED_CAST")
        val a3 = tupleVal2[0] as W32

        @Suppress("UNCHECKED_CAST")
        val b3 = tupleVal2[1] as W32

        @Suppress("UNCHECKED_CAST")
        val c3 = tupleVal2[2] as W32

        @Suppress("UNCHECKED_CAST")
        val d3 = tupleVal2[3] as W32

        @Suppress("UNCHECKED_CAST")
        val e3 = tupleVal2[4] as W32
        val tupleVal3 = step3(a3, b3, c3, d3, e3, w, 60u.toUsize(), Wrapping(0xca62c1d6u), ::parity)

        @Suppress("UNCHECKED_CAST")
        val a4 = tupleVal3[0] as W32

        @Suppress("UNCHECKED_CAST")
        val b4 = tupleVal3[1] as W32

        @Suppress("UNCHECKED_CAST")
        val c4 = tupleVal3[2] as W32

        @Suppress("UNCHECKED_CAST")
        val d4 = tupleVal3[3] as W32

        @Suppress("UNCHECKED_CAST")
        val e4 = tupleVal3[4] as W32
        // FIPS 180-4 6.1.2 Step 4
        h1[0] = Wrapping(h1[0].value + a4.value)
        h1[1] = Wrapping(h1[1].value + b4.value)
        h1[2] = Wrapping(h1[2].value + c4.value)
        h1[3] = Wrapping(h1[3].value + d4.value)
        h1[4] = Wrapping(h1[4].value + e4.value)
    }
    return h1
}

internal fun step3(a: W32, b: W32, c: W32, d: W32, e: W32, w: List<W32>, t: Usize, k: W32, f: (W32, W32, W32) -> W32): List<Any?> {
    var a1 = a
    var b1 = b
    var c1 = c
    var d1 = d
    var e1 = e
    val w1 = ((w).subList(t.toIndex(), (t + 20u).toIndex()))
    for (wT in ArrayDeque(w1)) {
        val upperT = Wrapping((((rotl(a1, 5u).value + f(b1, c1, d1).value) + e1.value) + k.value) + wT.value)
        e1 = d1
        d1 = c1
        c1 = rotl(b1, 30u)
        b1 = a1
        a1 = upperT
    }
    return listOf(a1, b1, c1, d1, e1)
}

internal fun rotl(x: W32, n: UInt): W32 = Wrapping(x.value.rotateLeft(n))

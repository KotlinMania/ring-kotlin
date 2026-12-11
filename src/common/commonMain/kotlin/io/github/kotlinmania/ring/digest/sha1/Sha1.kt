// port-lint: source digest/sha1.rs
package io.github.kotlinmania.ring.digest.sha1

import io.github.kotlinmania.ring.digest.BlockLen
import io.github.kotlinmania.ring.digest.OutputLen
import io.github.kotlinmania.ring.digest.sha2.fallback.ZERO
import io.github.kotlinmania.ring.digest.sha2.fallback.ch
import io.github.kotlinmania.ring.digest.sha2.fallback.maj
import io.github.kotlinmania.ring.digest.sha2.sha232.State32
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.ring.polyfill.slice.aschunks.asChunks
import io.github.kotlinmania.rustlang.core.mem.get
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping
import io.github.kotlinmania.rustlang.core.slice.rotateLeft

public val BLOCK_LEN: BlockLen = BlockLen.T512

public val CHAINING_LEN: Int = 160 / 8

public val OUTPUT_LEN: OutputLen = OutputLen.T160

public val CHAINING_WORDS: Int = CHAINING_LEN / 4

public typealias W32 = Wrapping<UInt>

// FIPS 180-4 4.1.1
internal fun parity(x: W32, y: W32, z: W32): W32 = x xor y xor z

public typealias State = List<W32>

public val ROUNDS: Int = 80

public fun sha1BlockDataOrder(state: State32, data: AsChunks<UByte>) {
    val state1 = state
    // The unwrap won't fail because `CHAINING_WORDS` is smaller than the
    // length.
    var state2: State = (state1[0 until CHAINING_WORDS]).tryInto().unwrap()
    // SAFETY: The caller guarantees that this is called with data pointing to `num`
    // `BLOCK_LEN`-long blocks.
    state2 = blockDataOrder(state2, data)
}

internal fun blockDataOrder(h: List<W32>, m: AsChunks<UByte>): List<W32> {
    for (M in m.intoIter()) {
        val (m: AsChunks<UByte>, remainder: List<UByte>) = asChunks(m)
        check(remainder.isEmpty())
        // FIPS 180-4 6.1.2 Step 1
        val w: List<W32> = List(ROUNDS) { Wrapping.ZERO }
        (w.zip(m)).forEach({ (wt, mt) ->
            wt = Wrapping.fromBeBytes(mt)
        })
        for (t in 16 until ROUNDS) {
            val wt = w[t - 3] xor w[t - 8] xor w[t - 14] xor w[t - 16]
            w[t] = rotl(wt, 1u)
        }
        // FIPS 180-4 6.1.2 Step 2
        val a = h[0]
        val b = h[1]
        val c = h[2]
        val d = h[3]
        val e = h[4]
        // FIPS 180-4 6.1.2 Step 3 with constants and functions from FIPS 180-4 (4.1.1, 4.2.1)
        val tupleVal = step3(a, b, c, d, e, w, 0, Wrapping(0x5a827999), ch)
        val a1 = tupleVal[0]
        val b1 = tupleVal[1]
        val c1 = tupleVal[2]
        val d1 = tupleVal[3]
        val e1 = tupleVal[4]
        val tupleVal1 = step3(a1, b1, c1, d1, e1, w, 20, Wrapping(0x6ed9eba1), ::parity)
        val a2 = tupleVal1[0]
        val b2 = tupleVal1[1]
        val c2 = tupleVal1[2]
        val d2 = tupleVal1[3]
        val e2 = tupleVal1[4]
        val tupleVal2 = step3(a2, b2, c2, d2, e2, w, 40, Wrapping(0x8f1bbcdc), maj)
        val a3 = tupleVal2[0]
        val b3 = tupleVal2[1]
        val c3 = tupleVal2[2]
        val d3 = tupleVal2[3]
        val e3 = tupleVal2[4]
        val tupleVal3 = step3(a3, b3, c3, d3, e3, w, 60, Wrapping(0xca62c1d6), ::parity)
        val a4 = tupleVal3[0]
        val b4 = tupleVal3[1]
        val c4 = tupleVal3[2]
        val d4 = tupleVal3[3]
        val e4 = tupleVal3[4]
        // FIPS 180-4 6.1.2 Step 4
        h[0] += a4
        h[1] += b4
        h[2] += c4
        h[3] += d4
        h[4] += e4
    }
    return h
}

internal fun step3(a: W32, b: W32, c: W32, d: W32, e: W32, w: List<W32>, t: Int, k: W32, f: (W32, W32, W32) -> W32): List<Any?> {
    var a1 = a
    var b1 = b
    var c1 = c
    var d1 = d
    var e1 = e
    val w1 = ((w).subList(t, (t + 20)))
    for (WT in ArrayDeque(w1)) {
        rotl(a1, 5u) + f(b1, c1, d1) + e1 + k + WT
        e1 = d1
        d1 = c1
        c1 = rotl(b1, 30u)
        b1 = a1
        a1 = T()
    }
    return listOf(a1, b1, c1, d1, e1)
}

internal fun rotl(x: W32, n: UInt): W32 = Wrapping(x.value.rotateLeft(n))

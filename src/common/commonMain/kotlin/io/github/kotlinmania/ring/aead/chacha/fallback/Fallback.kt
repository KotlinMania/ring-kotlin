// port-lint: source aead/chacha/fallback.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha.fallback

import io.github.kotlinmania.ring.aead.chacha.BLOCK_LEN
import io.github.kotlinmania.ring.aead.chacha.BlockLen
import io.github.kotlinmania.ring.aead.chacha.Counter
import io.github.kotlinmania.ring.aead.chacha.Key
import io.github.kotlinmania.ring.aead.chacha.Overlapping
import io.github.kotlinmania.ring.aead.overlapping.base.IndexError
import io.github.kotlinmania.ring.bb.xorAssignAtStart
import io.github.kotlinmania.ring.polyfill.sliceutil.overwriteAtStart
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.chunksExactMut
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.num.rotateLeft
import io.github.kotlinmania.rustlang.core.num.wrappingAdd
import io.github.kotlinmania.rustlang.core.slice.copyFromSlice
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.slice.splitFirstChunk
import io.github.kotlinmania.rustlang.core.str.len

public fun chaCha20Ctr32(key: Key, counter: Counter, inOut: Overlapping) {
    var inOut1 = inOut
    val SIGMA: UIntArray =
        uintArrayOf(
            run {
                val bytesTmp0 = "expa".encodeToByteArray().toUByteArray()
                ((bytesTmp0[3].toUInt() shl 24) or (bytesTmp0[2].toUInt() shl 16) or (bytesTmp0[1].toUInt() shl 8) or bytesTmp0[0].toUInt())
            },
            run {
                val bytesTmp1 = "nd 3".encodeToByteArray().toUByteArray()
                ((bytesTmp1[3].toUInt() shl 24) or (bytesTmp1[2].toUInt() shl 16) or (bytesTmp1[1].toUInt() shl 8) or bytesTmp1[0].toUInt())
            },
            run {
                val bytesTmp2 = "2-by".encodeToByteArray().toUByteArray()
                ((bytesTmp2[3].toUInt() shl 24) or (bytesTmp2[2].toUInt() shl 16) or (bytesTmp2[1].toUInt() shl 8) or bytesTmp2[0].toUInt())
            },
            run {
                val bytesTmp3 = "te k".encodeToByteArray().toUByteArray()
                ((bytesTmp3[3].toUInt() shl 24) or (bytesTmp3[2].toUInt() shl 16) or (bytesTmp3[1].toUInt() shl 8) or bytesTmp3[0].toUInt())
            },
        )
    val key1 = key.wordsLessSafe()
    val counter1 = counter.intoWordsLessSafe()
    val state = uintArrayOf(SIGMA[0], SIGMA[1], SIGMA[2], SIGMA[3], key1[0], key1[1], key1[2], key1[3], key1[4], key1[5], key1[6], key1[7], counter1[0], counter1[1], counter1[2], counter1[3])
    var inOutLen = inOut1.len()
    val buf = UByteArray(BlockLen) { 0u.toUByte() }
    while (inOutLen > 0) {
        chachaCore(buf, state)
        state[12] += 1u
        check(inOutLen == inOut1.len())
        // Both branches do the same thing, but the duplication helps the
        // compiler optimize (vectorize) the `BLOCK_LEN` case.
        if (inOutLen >= BlockLen) {
            inOut1 =
                inOut1
                    .splitFirstChunk({ inOut2 ->
                        xorAssignAtStart(buf, inOut2.input())
                        overwriteAtStart(inOut2.intoUnwrittenOutput().toMutableList(), buf)
                    }, BLOCK_LEN)
                    .unwrapOrElse({ param0: IndexError ->
                        // Since `inOutLen == inOut.len() && inOutLen >= BLOCK_LEN`.
                        error("unreachable")
                    })
        } else {
            xorAssignAtStart(buf, inOut.input())
            overwriteAtStart(inOut.intoUnwrittenOutput().toMutableList(), buf)
            break
        }
        inOutLen -= BlockLen
    }
}

// Performs 20 rounds of ChaCha on `input`, storing the result in `output`.
internal fun chachaCore(output: UByteArray, input: State) {
    val x = input
    for (unused in (0 until 20).stepBy(2)) {
        quarterround(x, 0, 4, 8, 12)
        quarterround(x, 1, 5, 9, 13)
        quarterround(x, 2, 6, 10, 14)
        quarterround(x, 3, 7, 11, 15)
        quarterround(x, 0, 5, 10, 15)
        quarterround(x, 1, 6, 11, 12)
        quarterround(x, 2, 7, 8, 13)
        quarterround(x, 3, 4, 9, 14)
    }
    for ((x1, input1) in (x.zip(input))) {
        x1 = x1.wrappingAdd(input1)
    }
    (output.chunksExactMut(sizeOf<UInt>(typeLayoutT = PrimitiveLayouts.U32)).zip(x)).forEach({ (output1, x2) -> output1.copyFromSlice(x2.toLeBytes()) })
}

internal fun quarterround(x: State, a: Int, b: Int, c: Int, d: Int) {
    fun step(x1: State, a1: Int, b1: Int, c1: Int, rotation: UInt) {
        x1[a1] = x1[a1].wrappingAdd(x1[b1])
        x1[c1] = (x1[c1] xor x1[a1]).rotateLeft(rotation)
    }
    step(x, a, b, d, 16u)
    step(x, c, d, b, 12u)
    step(x, a, b, d, 8u)
    step(x, c, d, b, 7u)
}

public typealias State = UIntArray

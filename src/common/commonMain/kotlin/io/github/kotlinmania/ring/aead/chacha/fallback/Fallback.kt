// port-lint: source aead/chacha/fallback.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha.fallback

import io.github.kotlinmania.ring.aead.chacha.BLOCK_LEN
import io.github.kotlinmania.ring.aead.chacha.Counter
import io.github.kotlinmania.ring.aead.chacha.Key
import io.github.kotlinmania.ring.aead.chacha.Overlapping
import io.github.kotlinmania.ring.aead.overlapping.array.Array
import io.github.kotlinmania.ring.aead.overlapping.base.IndexError
import io.github.kotlinmania.ring.bb.xorAssignAtStart
import io.github.kotlinmania.ring.polyfill.sliceutil.overwriteAtStart
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.num.rotateLeft
import io.github.kotlinmania.rustlang.core.num.wrappingAdd
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.slice.get
import io.github.kotlinmania.rustlang.core.slice.set
import io.github.kotlinmania.rustlang.core.toUsize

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
    val buf = UByteArray(BLOCK_LEN.toIndex()) { 0u.toUByte() }
    while (inOutLen > 0u) {
        chachaCore(buf, state)
        state[12] += 1u
        check(inOutLen == inOut1.len())
        // Both branches do the same thing, but the duplication helps the
        // compiler optimize (vectorize) the `BLOCK_LEN` case.
        if (inOutLen >= BLOCK_LEN) {
            inOut1 =
                inOut1
                    .splitFirstChunk({ inOut2: Array<UByte> ->
                        xorAssignAtStart(buf.chunksExactMut((buf.size + 1).toUsize()).intoRemainder(), inOut2.input())
                        overwriteAtStart(inOut2.intoUnwrittenOutput(), buf.toList())
                    }, BLOCK_LEN)
                    .unwrapOrElse({ param0: IndexError ->
                        // Since `inOutLen == inOut.len() && inOutLen >= BLOCK_LEN`.
                        error("unreachable")
                    })
        } else {
            xorAssignAtStart(buf.chunksExactMut((buf.size + 1).toUsize()).intoRemainder(), inOut1.input())
            overwriteAtStart(inOut1.intoUnwrittenOutput(), buf.toList())
            break
        }
        inOutLen -= BLOCK_LEN
    }
}

// Performs 20 rounds of ChaCha on `input`, storing the result in `output`.
internal fun chachaCore(output: UByteArray, input: State) {
    val x = input.copyOf()
    for (ignored in (0 until 20).step(2)) {
        quarterround(x, 0u.toUsize(), 4u.toUsize(), 8u.toUsize(), 12u.toUsize())
        quarterround(x, 1u.toUsize(), 5u.toUsize(), 9u.toUsize(), 13u.toUsize())
        quarterround(x, 2u.toUsize(), 6u.toUsize(), 10u.toUsize(), 14u.toUsize())
        quarterround(x, 3u.toUsize(), 7u.toUsize(), 11u.toUsize(), 15u.toUsize())
        quarterround(x, 0u.toUsize(), 5u.toUsize(), 10u.toUsize(), 15u.toUsize())
        quarterround(x, 1u.toUsize(), 6u.toUsize(), 11u.toUsize(), 12u.toUsize())
        quarterround(x, 2u.toUsize(), 7u.toUsize(), 8u.toUsize(), 13u.toUsize())
        quarterround(x, 3u.toUsize(), 4u.toUsize(), 9u.toUsize(), 14u.toUsize())
    }
    for (i in 0 until minOf(x.size, input.size)) {
        val input1 = input[i]
        x[i] = x[i].wrappingAdd(input1)
    }
    (output.chunksExactMut(sizeOf<UInt>(typeLayoutT = PrimitiveLayouts.U32)).zip(x)).forEach({ (output1, x1) ->
        run {
            val srcTmp4 =
                run {
                    val rawBits = x1
                    ubyteArrayOf(rawBits.toUByte(), (rawBits shr 8).toUByte(), (rawBits shr 16).toUByte(), (rawBits shr 24).toUByte())
                }
            check(srcTmp4.size == output1.size) { "source slice length (${srcTmp4.size}) does not match destination slice length (${output1.size})" }
            for (idxTmp4 in srcTmp4.indices) output1[idxTmp4] = srcTmp4[idxTmp4]
        }
    })
}

internal fun quarterround(x: State, a: Usize, b: Usize, c: Usize, d: Usize) {
    fun step(x1: State, a1: Usize, b1: Usize, c1: Usize, rotation: UInt) {
        x1[a1] = x1[a1].wrappingAdd(x1[b1])
        x1[c1] = (x1[c1] xor x1[a1]).rotateLeft(rotation)
    }
    step(x, a, b, d, 16u)
    step(x, c, d, b, 12u)
    step(x, a, b, d, 8u)
    step(x, c, d, b, 7u)
}

public typealias State = UIntArray

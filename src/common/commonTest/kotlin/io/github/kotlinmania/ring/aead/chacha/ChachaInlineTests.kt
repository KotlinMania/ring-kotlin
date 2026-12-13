// port-lint: tests aead/chacha.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha

import io.github.kotlinmania.ring.aead.chacha.fallback.chaCha20Ctr32
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.GetFeature
import io.github.kotlinmania.ring.cpu.arm.Neon
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.overlapping.IndexError
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.ring.testutil.testVectorFile
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.get
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.copyFromSlice
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public val MAX_ALIGNMENT_AND_OFFSET: Pair<Int, Int> = Pair(15, 259)

public val MAX_ALIGNMENT_AND_OFFSET_SUBSET: Pair<Int, Int> =
    if (true) {
        MAX_ALIGNMENT_AND_OFFSET
    } else {
        Pair(0, 0)
    }

// Verifies the encryption is successful when done on overlapping buffers.
//
// On some branches of the 32-bit x86 and ARM assembly code the in-place
// operation fails in some situations where the input/output buffers are
// not exactly overlapping. Such failures are dependent not only on the
// degree of overlapping but also the length of the data. `encryptWithin`
// works around that.
internal fun chacha20Test(maxAlignmentAndOffset: Pair<Int, Int>, f: (Key, Counter, Overlapping, Features) -> Unit) {
    val cpu = features()
    // Reuse a buffer to avoid slowing down the tests with allocations.
    val buf = Vec.fromElem(0u.toUByte(), 1300, PrimitiveLayouts.U8)
    run(
        testVectorFile("chacha_tests.txt"),
        closure1@{ section: String, testCase: TestCase ->
            check(section == "")
            val key = testCase.consumeBytes("Key")
            val key1: UByteArray =
                when (val tryResult = key.asSlice().tryInto()) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return@closure1 Result.Err<Unit, Unspecified>(tryResult.errValue())
                }
            val key2 = Key.new(key1)
            val ctr = testCase.consumeUsize("Ctr")
            val nonce = testCase.consumeBytes("Nonce")
            val input = testCase.consumeBytes("Input")
            val output = testCase.consumeBytes("Output")
            for (len in 0..input.len()) {
                chacha20TestCaseInner(key2, nonce.asSlice(), ctr.toUInt(), ((input).asSlice().subList(0, len)), ((output).asSlice().subList(0, len)), buf.asMutSlice(), maxAlignmentAndOffset, cpu, f)
            }
            Result.Ok<Unit, Unspecified>(Unit)
        },
    )
}

internal fun chacha20TestCaseInner(key: Key, nonce: List<UByte>, ctr: UInt, input: List<UByte>, expected: List<UByte>, buf: MutableList<UByte>, tupleArg6: Pair<Int, Int>, cpu: Features, f: (Key, Counter, Overlapping, Features) -> Unit) {
    val (maxAlignment, maxOffset) = tupleArg6
    val ARBITRARY: UByte = 123u.toUByte()
    for (alignment in 0..maxAlignment) {
        ((buf).subList(0, alignment)).fill(ARBITRARY)
        val buf1 = buf.subList(alignment, buf.size)
        for (offset in 0..maxOffset) {
            val buf2 = buf1.subList(0, (offset + input.size))
            ((buf2).subList(0, offset)).fill(ARBITRARY)
            val src = offset until Int.MAX_VALUE
            buf2[src.clone()].copyFromSlice(input)
            val ctr1 = Counter.fromNonceAndCtr(Nonce.tryAssumeUniqueForKey(nonce).unwrap(), ctr)
            val inOut = Overlapping.new(buf2, src).mapErr({ erase<IndexError>(it) }).unwrap()
            f(key, ctr1, inOut, cpu)
            check(((buf2).subList(0, input.size)) == expected)
        }
    }
}

public class ChachaInlineTests {
    @kotlin.test.Test
    public fun chacha20TestDefault() {
        // Always use `MAX_OFFSET` if we hav assembly code.
        val maxOffset =
            if (false) {
                MAX_ALIGNMENT_AND_OFFSET
            } else {
                MAX_ALIGNMENT_AND_OFFSET_SUBSET
            }
        chacha20Test(maxOffset, Key::encrypt)
    }

    // Smoketest the fallback implementation.
    @kotlin.test.Test
    public fun chacha20TestFallback() {
        chacha20Test(MAX_ALIGNMENT_AND_OFFSET_SUBSET, { key, ctr, inOut, cpu ->
            chaCha20Ctr32(key, ctr, inOut)
        })
    }
}

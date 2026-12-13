// port-lint: tests aead/aes.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.aes

import io.github.kotlinmania.ring.aead.aes.ffi.AesKey
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.aesgcm.MAX_IN_OUT_LEN
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.ring.testutil.testVectorFile
import io.github.kotlinmania.rustlang.core.convert.num.tryFrom
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU32
import io.github.kotlinmania.rustlang.core.result.Result

internal fun consumeKey(testCase: TestCase, name: String): Key {
    val key = testCase.consumeBytes(name)
    val key1 = (key).asSlice()
    val key2 =
        when (key1.size) {
            16 -> KeyBytes.Aes128(key1.toUByteArray())
            32 -> KeyBytes.Aes256(key1.toUByteArray())
            else -> error("unreachable")
        }
    return Key.new(key2, features()).unwrap()
}

public class AesInlineTests {
    @kotlin.test.Test
    public fun testAes() {
        run(
            testVectorFile("aes_tests.txt"),
            closure1@{ section: String, testCase: TestCase ->
                check(section == "")
                val key = consumeKey(testCase, "Key")
                val input = testCase.consumeBytes("Input")
                val block: Block =
                    when (val tryResult = input.asSlice().tryInto()) {
                        is Result.Ok<*, *> -> tryResult.okValue()
                        is Result.Err<*, *> -> return@closure1 Result.Err<Unit, Unspecified>(tryResult.errValue())
                    }
                val expectedOutput = testCase.consumeBytes("Output")
                val output = key.encryptBlock(block)
                check(output.asRef() == (expectedOutput).asSlice())
                Result.Ok<Unit, Unspecified>(Unit)
            },
        )
    }
}

internal fun testAesGcmCounterBlocks(inOutLen: Int, expectedFinalCounter: UByteArray) {
    fun ctr32(ctr: Counter): UByteArray = (((ctr.value).sliceArray(12 until ctr.value.size)))
    val roundedDown = inOutLen / BLOCK_LEN
    val blocks =
        roundedDown +
            (
                if (inOutLen % BLOCK_LEN == 0) {
                    0
                } else {
                    1
                }
            )
    val blocks1 =
        (
            UInt
                .tryFrom(blocks)
                .ok()
        )?.let({ NonZeroU32.new(it) })!!
    val nonce = Nonce.assumeUniqueForKey(UByteArray(12) { 1u.toUByte() })
    val ctr = Counter.one(nonce)
    check(ctr32(ctr) == ubyteArrayOf(0u.toUByte(), 0u.toUByte(), 0u.toUByte(), 1u.toUByte()))
    ctr.increment()
    check(ctr32(ctr) == ubyteArrayOf(0u.toUByte(), 0u.toUByte(), 0u.toUByte(), 2u.toUByte()))
    ctr.incrementByLessSafe(blocks1)
    // `MAX_IN_OUT_LEN` is less on 32-bit targets, so we don't even get
    // close to wrapping, but run the tests on them anyway.
    check((ctr32(ctr)).contentEquals(expectedFinalCounter))
}

public class AesAesGcmTestsInlineTests {
    @kotlin.test.Test
    public fun testAesGcmCounterBlocksMax() {
        testAesGcmCounterBlocks(MAX_IN_OUT_LEN, ubyteArrayOf(0u.toUByte(), 0u.toUByte(), 0u.toUByte(), 0u.toUByte()))
    }

    @kotlin.test.Test
    public fun testAesGcmCounterBlocksMaxMinusOne() {
        testAesGcmCounterBlocks(MAX_IN_OUT_LEN - BLOCK_LEN, ubyteArrayOf(0xffu.toUByte(), 0xffu.toUByte(), 0xffu.toUByte(), 0xffu.toUByte()))
    }
}

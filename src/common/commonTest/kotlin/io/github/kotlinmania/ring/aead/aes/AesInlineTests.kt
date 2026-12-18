// port-lint: tests aead/aes.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.aes

import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.aesgcm.MAX_IN_OUT_LEN
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.error.intounspecified.fromUnspecified
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.testutil.File
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.array.TryFromSliceError
import io.github.kotlinmania.rustlang.core.convert.num.tryFrom
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU32
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

internal fun consumeKey(testCase: TestCase, name: String): Key {
    val key = testCase.consumeBytes(name)
    val key1 = (key).asSlice()
    val key2 =
        when (key1.size.toUsize()) {
            16u.toUsize() ->
                KeyBytes.Aes128(
                    run {
                        val slice = key1
                        check(slice.size == AES_128_KEY_LEN.toIndex())
                        slice.toUByteArray()
                    },
                )
            32u.toUsize() ->
                KeyBytes.Aes256(
                    run {
                        val slice = key1
                        check(slice.size == AES_256_KEY_LEN.toIndex())
                        slice.toUByteArray()
                    },
                )
            else -> error("unreachable")
        }
    return Key.new(key2, features()).unwrap()
}

public class AesInlineTests {
    @kotlin.test.Test
    public fun testAes() {
        run(
            File(fileName = "aes_tests.txt", contents = "Key = 000102030405060708090a0b0c0d0e0f\nInput = 00112233445566778899aabbccddeeff\nOutput = 69c4e0d86a7b0430d8cdb78070b4c55a\n\nKey = 000102030405060708090a0b0c0d0e0f101112131415161718191a1b1c1d1e1f\nInput = 00112233445566778899aabbccddeeff\nOutput = 8ea2b7ca516745bfeafc49904b496089\n"),
            closure1@{ section: String, testCase: TestCase ->
                check(section == "")
                val key = consumeKey(testCase, "Key")
                val input = testCase.consumeBytes("Input")
                val block: Block =
                    when (
                        val tryResult =
                            run {
                                val slice = input.asSlice()
                                if (slice.size == BLOCK_LEN.toIndex()) Result.Ok<UByteArray, TryFromSliceError>(slice.toUByteArray()) else Result.Err<UByteArray, TryFromSliceError>(TryFromSliceError(Unit))
                            }
                    ) {
                        is Result.Ok<*, *> -> tryResult.okValue()
                        is Result.Err<*, *> -> return@closure1 Result.Err<Unit, Unspecified>(fromUnspecified(tryResult.errValue()))
                    }
                val expectedOutput = testCase.consumeBytes("Output")
                val output = key.encryptBlock(block)
                check(output.asList() == (expectedOutput).asSlice())
                Result.Ok<Unit, Unspecified>(Unit)
            },
        )
    }
}

internal fun testAesGcmCounterBlocks(inOutLen: Usize, expectedFinalCounter: UByteArray) {
    fun ctr32(ctr: Counter): UByteArray =
        run {
            val slice = (((ctr.value).sliceArray(12 until ctr.value.size)))
            check(slice.size == 4)
            slice.copyOf()
        }
    val roundedDown = inOutLen / BLOCK_LEN
    val blocks =
        roundedDown +
            (
                if (inOutLen % BLOCK_LEN == 0u.toUsize()) {
                    0u.toUsize()
                } else {
                    1u.toUsize()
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
    check((ctr32(ctr)).contentEquals(ubyteArrayOf(0u.toUByte(), 0u.toUByte(), 0u.toUByte(), 1u.toUByte())))
    ctr.increment()
    check((ctr32(ctr)).contentEquals(ubyteArrayOf(0u.toUByte(), 0u.toUByte(), 0u.toUByte(), 2u.toUByte())))
    ctr.incrementByLessSafe(blocks1)
    // `MAX_IN_OUT_LEN` is less on 32-bit targets, so we don't even get
    // close to wrapping, but run the tests on them anyway.
    if (Usize.BITS == 64u) {
        check((ctr32(ctr)).contentEquals(expectedFinalCounter))
    }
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

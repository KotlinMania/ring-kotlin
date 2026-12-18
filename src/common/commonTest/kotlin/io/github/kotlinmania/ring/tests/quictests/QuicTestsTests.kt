// port-lint: tests tests/quic_tests.rs
package io.github.kotlinmania.ring.tests.quictests

import io.github.kotlinmania.ring.aead.quic.AES_128
import io.github.kotlinmania.ring.aead.quic.AES_256
import io.github.kotlinmania.ring.aead.quic.Algorithm
import io.github.kotlinmania.ring.aead.quic.CHACHA20
import io.github.kotlinmania.ring.aead.quic.HeaderProtectionKey
import io.github.kotlinmania.ring.deprecatedtest.testFile
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.testutil.File
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

internal fun testQuic(alg: Algorithm, testFile: File) {
    testKeyLen(alg)
    testSampleLen(alg)
    run(
        testFile,
        closure1@{ section: String, testCase: TestCase ->
            check(section == "")
            val keyBytes = testCase.consumeBytes("KEY")
            val sample = testCase.consumeBytes("SAMPLE")
            val mask = testCase.consumeBytes("MASK")
            val key =
                when (val tryResult = HeaderProtectionKey.new(alg, keyBytes.asSlice())) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return@closure1 Result.Err<Unit, Unspecified>(tryResult.errValue())
                }
            check(
                mask.asRef().asSlice() ==
                    (
                        when (val tryResult = key.newMask(sample.asSlice())) {
                            is Result.Ok<*, *> -> tryResult.okValue()
                            is Result.Err<*, *> -> return@closure1 Result.Err<Unit, Unspecified>(tryResult.errValue())
                        }
                    ).asList(),
            )
            Result.Ok<Unit, Unspecified>(Unit)
        },
    )
}

internal fun testKeyLen(alg: Algorithm) {
    val keyLen = alg.keyLen()
    val keyData = Vec.fromElem(0u.toUByte(), keyLen + 1u, PrimitiveLayouts.U8)
    check(HeaderProtectionKey.new(alg, listOf()).isErr())
    check(HeaderProtectionKey.new(alg, ((keyData).asSlice().subList(0, keyLen.toIndex()))).isOk())
    check(HeaderProtectionKey.new(alg, ((keyData).asSlice().subList(0, (keyLen + 1u).toIndex()))).isErr())
    check(HeaderProtectionKey.new(alg, ((keyData).asSlice().subList(0, (keyLen - 1u).toIndex()))).isErr())
}

internal fun testSampleLen(alg: Algorithm) {
    val keyLen = alg.keyLen()
    val keyData = Vec.fromElem(0u.toUByte(), keyLen, PrimitiveLayouts.U8)
    val key = HeaderProtectionKey.new(alg, keyData.asSlice()).unwrap()
    val sampleLen = alg.sampleLen()
    check(sampleLen == 16u.toUsize())
    // For all currently-implemented algorithms
    val sampleData = Vec.fromElem(0u.toUByte(), sampleLen + 2u, PrimitiveLayouts.U8)
    // Sample is the right size.
    check(key.newMask(((sampleData).asSlice().subList(0, sampleLen.toIndex()))).isOk())
    // Sample is one byte too small.
    check(key.newMask(((sampleData).asSlice().subList(0, (sampleLen - 1u).toIndex()))).isErr())
    // Sample is one byte too big.
    check(key.newMask(((sampleData).asSlice().subList(0, (sampleLen + 1u).toIndex()))).isErr())
    // Sample is empty.
    check(key.newMask(listOf()).isErr())
}

public class QuicTestsTests {
    @kotlin.test.Test
    public fun quicAes128() {
        testQuic(AES_128, File(fileName = "quic_aes_128_tests.txt", contents = "KEY = e8904ecc2e37a6e4cc02271e319c804b\nSAMPLE = 13484ec85dc4d36349697c7d4ea1a159\nMASK = 67387ebf3a\n\nKEY = e8904ecc2e37a6e4cc02271e319c804b\nSAMPLE = 00000000000000000000000fffffffff\nMASK = feb191f8af\n\nKEY = e8904ecc2e37a6e4cc02271e319c804b\nSAMPLE = 000000000000000fffffffffffffffff\nMASK = 6f23441ee8\n"))
    }

    @kotlin.test.Test
    public fun quicAes256() {
        testQuic(AES_256, File(fileName = "quic_aes_256_tests.txt", contents = "KEY = 85af7213814aec7b92ace6284a906643912ec8853d00d158a927b8697c7ff585\nSAMPLE = 82a0db90f4cee12fa4afeddb74396cf6\nMASK = 670897adf5\n\nKEY = 85af7213814aec7b92ace6284a906643912ec8853d00d158a927b8697c7ff585\nSAMPLE = 000000000000000000000000ffffffff\nMASK = b77a18bb3f\n\nKEY = 85af7213814aec7b92ace6284a906643912ec8853d00d158a927b8697c7ff585\nSAMPLE = 000000000000000fffffffffffffffff\nMASK = 4aadd3cbef\n"))
    }

    @kotlin.test.Test
    public fun quicChacha20() {
        testQuic(CHACHA20, File(fileName = "quic_chacha20_tests.txt", contents = "KEY = 59bdff7a5bcdaacf319d99646c6273ad96687d2c74ace678f15a1c710675bb23\nSAMPLE = 215a7c1688b4ab7d830dcd052aef9f3c\nMASK = 6409a6196d\n"))
    }
}

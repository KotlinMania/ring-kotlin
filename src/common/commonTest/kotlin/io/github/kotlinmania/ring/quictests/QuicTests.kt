// port-lint: tests tests/quic_tests.rs
package io.github.kotlinmania.ring.quictests

import io.github.kotlinmania.ring.aead.quic
import io.github.kotlinmania.ring.testFile
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.result.Result

internal fun testQuic(alg: quic.Algorithm, testFile: test.File) {
    testKeyLen(alg)
    testSampleLen(alg)
    test.run(testFile, closure1@{ section, testCase ->
        check(section == "")
        val keyBytes = testCase.consumeBytes("KEY")
        val sample = testCase.consumeBytes("SAMPLE")
        val mask = testCase.consumeBytes("MASK")
        val key = when (val tryResult = quic.HeaderProtectionKey.new(alg, keyBytes)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return@closure1 Result.Err(tryResult.errValue()) }
        check(mask.asRef() == when (val tryResult = key.newMask(sample)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return@closure1 Result.Err(tryResult.errValue()) })
        Result.Ok<Unit, Any?>(Unit)
    })
}

internal fun testKeyLen(alg: quic.Algorithm) {
    val keyLen = alg.keyLen()
    val keyData = Vec.fromElem(0u.toUByte(), (keyLen + 1).toInt(), PrimitiveLayouts.U8)
    check(quic.HeaderProtectionKey.new(alg, listOf()).isErr())
    check(quic.HeaderProtectionKey.new(alg, ((keyData).asSlice().subList(0, keyLen))).isOk())
    check(quic.HeaderProtectionKey.new(alg, ((keyData).asSlice().subList(0, (keyLen + 1)))).isErr())
    check(quic.HeaderProtectionKey.new(alg, ((keyData).asSlice().subList(0, (keyLen - 1)))).isErr())
}

internal fun testSampleLen(alg: quic.Algorithm) {
    val keyLen = alg.keyLen()
    val keyData = Vec.fromElem(0u.toUByte(), (keyLen).toInt(), PrimitiveLayouts.U8)
    val key = quic.HeaderProtectionKey.new(alg, keyData).unwrap()
    val sampleLen = alg.sampleLen()
    check(sampleLen == 16)
    // For all currently-implemented algorithms
    val sampleData = Vec.fromElem(0u.toUByte(), (sampleLen + 2).toInt(), PrimitiveLayouts.U8)
    // Sample is the right size.
    check(key.newMask(((sampleData).asSlice().subList(0, sampleLen))).isOk())
    // Sample is one byte too small.
    check(key.newMask(((sampleData).asSlice().subList(0, (sampleLen - 1)))).isErr())
    // Sample is one byte too big.
    check(key.newMask(((sampleData).asSlice().subList(0, (sampleLen + 1)))).isErr())
    // Sample is empty.
    check(key.newMask(listOf()).isErr())
}

public class QuicTestsTests {
    @kotlin.test.Test
    public fun quicAes128() {
        testQuic(quic.AES_128, testFile("quic_aes_128_tests.txt"))
    }

    @kotlin.test.Test
    public fun quicAes256() {
        testQuic(quic.AES_256, testFile("quic_aes_256_tests.txt"))
    }

    @kotlin.test.Test
    public fun quicChacha20() {
        testQuic(quic.CHACHA20, testFile("quic_chacha20_tests.txt"))
    }
}

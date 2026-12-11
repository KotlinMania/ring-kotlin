// port-lint: tests tests/aead_tests.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aeadtests

import io.github.kotlinmania.ring.testFile
import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.error.Error
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.get
import io.github.kotlinmania.rustlang.core.ops.range.RangeFrom
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

// Generate the known answer test functions for the given algorithm and test
// case input file, where each test is implemented by a test in `$ test`.
//
// All of these tests can be run in parallel.
//
// Generate the tests for a given algorithm.
//
// All of these tests can be run in parallel.

public class AeadTestsAeadTestAes128GcmTests {
    @kotlin.test.Test
    public fun lessSafeKeyOpenInPlace() {
        testAead(aead.AES_128_GCM, ::lessSafeKeyOpenInPlace, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeyOpenWithin() {
        testAead(aead.AES_128_GCM, ::lessSafeKeyOpenWithin, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeySealInPlaceAppendTag() {
        testAead(aead.AES_128_GCM, ::lessSafeKeySealInPlaceAppendTag, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeySealInPlaceSeparateTag() {
        testAead(aead.AES_128_GCM, ::lessSafeKeySealInPlaceSeparateTag, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun openingKeyOpenInPlace() {
        testAead(aead.AES_128_GCM, ::openingKeyOpenInPlace, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun openingKeyOpenWithin() {
        testAead(aead.AES_128_GCM, ::openingKeyOpenWithin, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun sealingKeySealInPlaceAppendTag() {
        testAead(aead.AES_128_GCM, ::sealingKeySealInPlaceAppendTag, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun sealingKeySealInPlaceSeparateTag() {
        testAead(aead.AES_128_GCM, ::sealingKeySealInPlaceSeparateTag, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun testOpenInPlaceSeperateTag() {
        testAead(aead.AES_128_GCM, ::testOpenInPlaceSeperateTag, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun keySizes() {
        keySizes(aead.AES_128_GCM)
    }
}

public class AeadTestsAeadTestAes256GcmTests {
    @kotlin.test.Test
    public fun lessSafeKeyOpenInPlace() {
        testAead(aead.AES_256_GCM, ::lessSafeKeyOpenInPlace, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeyOpenWithin() {
        testAead(aead.AES_256_GCM, ::lessSafeKeyOpenWithin, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeySealInPlaceAppendTag() {
        testAead(aead.AES_256_GCM, ::lessSafeKeySealInPlaceAppendTag, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeySealInPlaceSeparateTag() {
        testAead(aead.AES_256_GCM, ::lessSafeKeySealInPlaceSeparateTag, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun openingKeyOpenInPlace() {
        testAead(aead.AES_256_GCM, ::openingKeyOpenInPlace, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun openingKeyOpenWithin() {
        testAead(aead.AES_256_GCM, ::openingKeyOpenWithin, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun sealingKeySealInPlaceAppendTag() {
        testAead(aead.AES_256_GCM, ::sealingKeySealInPlaceAppendTag, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun sealingKeySealInPlaceSeparateTag() {
        testAead(aead.AES_256_GCM, ::sealingKeySealInPlaceSeparateTag, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun testOpenInPlaceSeperateTag() {
        testAead(aead.AES_256_GCM, ::testOpenInPlaceSeperateTag, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun keySizes() {
        keySizes(aead.AES_256_GCM)
    }
}

public class AeadTestsAeadTestChacha20Poly1305Tests {
    @kotlin.test.Test
    public fun lessSafeKeyOpenInPlace() {
        testAead(aead.CHACHA20_POLY1305, ::lessSafeKeyOpenInPlace, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeyOpenWithin() {
        testAead(aead.CHACHA20_POLY1305, ::lessSafeKeyOpenWithin, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeySealInPlaceAppendTag() {
        testAead(aead.CHACHA20_POLY1305, ::lessSafeKeySealInPlaceAppendTag, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeySealInPlaceSeparateTag() {
        testAead(aead.CHACHA20_POLY1305, ::lessSafeKeySealInPlaceSeparateTag, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun openingKeyOpenInPlace() {
        testAead(aead.CHACHA20_POLY1305, ::openingKeyOpenInPlace, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun openingKeyOpenWithin() {
        testAead(aead.CHACHA20_POLY1305, ::openingKeyOpenWithin, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun sealingKeySealInPlaceAppendTag() {
        testAead(aead.CHACHA20_POLY1305, ::sealingKeySealInPlaceAppendTag, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun sealingKeySealInPlaceSeparateTag() {
        testAead(aead.CHACHA20_POLY1305, ::sealingKeySealInPlaceSeparateTag, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun testOpenInPlaceSeperateTag() {
        testAead(aead.CHACHA20_POLY1305, ::testOpenInPlaceSeperateTag, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun keySizes() {
        keySizes(aead.CHACHA20_POLY1305)
    }
}

public open class KnownAnswerTestCase internal constructor(
    public var key: List<UByte>,
    public var nonce: UByteArray,
    public var plaintext: List<UByte>,
    aadCtorArg: aead.Aad<List<UByte>>,
    public var ciphertext: List<UByte>,
    public var tag: List<UByte>,
) {
    public var aad: aead.Aad<List<UByte>> = aadCtorArg
        internal set

    public companion object {
        public operator fun invoke(
            key: List<UByte>,
            nonce: UByteArray,
            plaintext: List<UByte>,
            aad: aead.Aad<List<UByte>>,
            ciphertext: List<UByte>,
            tag: List<UByte>,
        ): KnownAnswerTestCase = KnownAnswerTestCase(
            key = key,
            nonce = nonce,
            plaintext = plaintext,
            aadCtorArg = aad,
            ciphertext = ciphertext,
            tag = tag,
        )
    }
}

internal fun testAead(aeadAlg: aead.Algorithm, f: (aead.Algorithm, KnownAnswerTestCase) -> Result<Unit, Unspecified>, testFile: test.File) {
    test.run(testFile, closure1@{ section, testCase ->
        check(section == "")
        val key = testCase.consumeBytes("KEY")
        val nonce = testCase.consumeBytes("NONCE")
        val plaintext = testCase.consumeBytes("IN")
        val aad = testCase.consumeBytes("AD")
        val ct = testCase.consumeBytes("CT")
        val tag = testCase.consumeBytes("TAG")
        val error = testCase.consumeOptionalString("FAILS")
        run {
            val matchVal = error.asDeref()
            when {
                matchVal != null && matchVal == "WRONG_NONCE_LENGTH" -> {
                    check(run {
                        val matchVal1 = aead.Nonce.tryAssumeUniqueForKey(nonce)
                        when {
                            matchVal1 is Result.Err && matchVal1.errValue() == Error.Unspecified -> true
                            else -> false
                        }
                    })
                    return@closure1 Result.Ok<Unit, Any?>(Unit)
                }
                matchVal != null -> {
                    val unexpected = matchVal
                    error("unexpected error in test data: $unexpected")
                }
                else -> {}
            }
        }
        val testCase1 = KnownAnswerTestCase(key = key, nonce = nonce.asSlice().toUByteArray(), plaintext = plaintext, aad = aead.Aad.from(aad), ciphertext = ct, tag = tag)
        f(aeadAlg, testCase1)
    })
}

internal fun testSealAppendTag(tc: KnownAnswerTestCase, seal: (aead.Nonce, Vec<UByte, Global>) -> Result<Unit, Unspecified>): Result<Unit, Unspecified> {
    val inOut = Vec.from(tc.plaintext, PrimitiveLayouts.U8)
    when (val tryResult = seal(aead.Nonce.assumeUniqueForKey(tc.nonce), inOut)) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
    }
    val expectedCiphertextAndTag = Vec.from(tc.ciphertext, PrimitiveLayouts.U8)
    expectedCiphertextAndTag.extendFromSlice(tc.tag)
    check(inOut == expectedCiphertextAndTag)
    return Result.Ok<Unit, Unspecified>(Unit)
}

internal fun testSealSeparateTag(tc: KnownAnswerTestCase, seal: (aead.Nonce, MutableList<UByte>) -> Result<aead.Tag, Unspecified>): Result<Unit, Unspecified> {
    val inOut = Vec.from(tc.plaintext, PrimitiveLayouts.U8)
    val actualTag = when (val tryResult = seal(aead.Nonce.assumeUniqueForKey(tc.nonce), inOut.asMutSlice())) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue()) }
    check(actualTag.asRef() == tc.tag)
    check(inOut.asSlice() == tc.ciphertext)
    return Result.Ok<Unit, Unspecified>(Unit)
}

internal fun testOpenInPlace(tc: KnownAnswerTestCase, openInPlace: (aead.Nonce, MutableList<UByte>) -> Result<MutableList<UByte>, Unspecified>): Result<Unit, Unspecified> {
    val nonce = aead.Nonce.assumeUniqueForKey(tc.nonce)
    val inOut = Vec.from(tc.ciphertext, PrimitiveLayouts.U8)
    inOut.extendFromSlice(tc.tag)
    val actualPlaintext = when (val tryResult = openInPlace(nonce, inOut.asMutSlice())) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue()) }
    check(actualPlaintext == tc.plaintext)
    check(((inOut).asSlice().subList(0, tc.plaintext.size)) == tc.plaintext)
    return Result.Ok<Unit, Unspecified>(Unit)
}

internal fun testOpenInPlaceSeperateTag(alg: aead.Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> {
    val key = makeLessSafeKey(alg, tc.key)
    val inOut = Vec.from(tc.ciphertext, PrimitiveLayouts.U8)
    val tag = tc.tag.tryInto().unwrap()
    // Test the simplest behavior.
    run {
        val nonce = aead.Nonce.assumeUniqueForKey(tc.nonce)
        val actualPlaintext = when (val tryResult = key.openInPlaceSeparateTag(nonce, tc.aad, tag, inOut, 0 until Int.MAX_VALUE)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue()) }
        check(actualPlaintext == tc.plaintext)
        check(((inOut).asSlice().subList(0, tc.plaintext.size)) == tc.plaintext)
    }
    // Test that ciphertext range shifting works as expected.
    run {
        val range = inOut.len() until Int.MAX_VALUE
        inOut.extendFromSlice(tc.ciphertext)
        val nonce1 = aead.Nonce.assumeUniqueForKey(tc.nonce)
        val actualPlaintext1 = when (val tryResult = key.openInPlaceSeparateTag(nonce1, tc.aad, tag, inOut, range)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue()) }
        check(actualPlaintext1 == tc.plaintext)
        check(((inOut).asSlice().subList(0, tc.plaintext.size)) == tc.plaintext)
    }
    return Result.Ok<Unit, Unspecified>(Unit)
}

internal fun testOpenWithin(tc: KnownAnswerTestCase, openWithin: (aead.Nonce, MutableList<UByte>, RangeFrom<Int>) -> Result<MutableList<UByte>, Unspecified>): Result<Unit, Unspecified> {
    // In release builds, test all prefix lengths from 0 to 4096 bytes.
    // Debug builds are too slow for this, so for those builds, only
    // test a smaller subset.
    // TLS record headers are 5 bytes long.
    // TLS explicit nonces for AES-GCM are 8 bytes long.
    val MINIMAL_IN_PREFIX_LENS: IntArray = intArrayOf(0, 1, 2, 5, 8, 5 + 8, 15, 16, 17, 31, 32, 33, 47, 48, 49, 63, 64, 65, 79, 80, 81, 95, 96, 97, 111, 112, 113, 127, 128, 129, 143, 144, 145, 255, 256, 257)
    val moreComprehensiveInPrefixLengths = MutableList(4096) { 0 }
    val inPrefixLengths =
        if (false) {
            MINIMAL_IN_PREFIX_LENS
        } else {
            for (b in 0 until moreComprehensiveInPrefixLengths.len()) {
                moreComprehensiveInPrefixLengths[b] = b
            }
            moreComprehensiveInPrefixLengths
        }
    val inOut = Vec.fromElem(123u.toUByte(), 4096, PrimitiveLayouts.U8)
    for (inPrefixLen in inPrefixLengths) {
        inOut.truncate(0)
        inOut.resize(inPrefixLen, 123)
        inOut.extendFromSlice(tc.ciphertext)
        inOut.extendFromSlice(tc.tag)
        val actualPlaintext = when (val tryResult = openWithin(aead.Nonce.assumeUniqueForKey(tc.nonce), inOut.asMutSlice(), inPrefixLen until Int.MAX_VALUE)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue()) }
        check(actualPlaintext == tc.plaintext)
        check(((inOut).asSlice().subList(0, tc.plaintext.size)) == tc.plaintext)
    }
    return Result.Ok<Unit, Unspecified>(Unit)
}

internal fun sealingKeySealInPlaceAppendTag(alg: aead.Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testSealAppendTag(tc, { nonce: aead.Nonce, inOut: Vec<UByte, Global> ->
        var key: aead.SealingKey<OneNonceSequence> = makeKey(alg, tc.key, nonce, { wArg0, wArg1 -> aead.SealingKey.new(wArg0, wArg1) })
        key.sealInPlaceAppendTag(tc.aad, inOut)
    })

internal fun sealingKeySealInPlaceSeparateTag(alg: aead.Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testSealSeparateTag(tc, { nonce: aead.Nonce, inOut: MutableList<UByte> ->
        var key = makeKey(alg, tc.key, nonce, { wArg0, wArg1 -> aead.SealingKey.new(wArg0, wArg1) })
        key.sealInPlaceSeparateTag(tc.aad, inOut)
    })

internal fun openingKeyOpenInPlace(alg: aead.Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testOpenInPlace(tc, { nonce: aead.Nonce, inOut: MutableList<UByte> ->
        var key = makeKey(alg, tc.key, nonce, { wArg0, wArg1 -> aead.OpeningKey.new(wArg0, wArg1) })
        key.openInPlace(tc.aad, inOut)
    })

internal fun openingKeyOpenWithin(alg: aead.Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testOpenWithin(tc, { nonce: aead.Nonce, inOut: MutableList<UByte>, ciphertextAndTag: RangeFrom<Int> ->
        var key: aead.OpeningKey<OneNonceSequence> = makeKey(alg, tc.key, nonce, { wArg0, wArg1 -> aead.OpeningKey.new(wArg0, wArg1) })
        key.openWithin(tc.aad, inOut, ciphertextAndTag)
    })

internal fun lessSafeKeySealInPlaceAppendTag(alg: aead.Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testSealAppendTag(tc, { nonce: aead.Nonce, inOut: Vec<UByte, Global> ->
        val key = makeLessSafeKey(alg, tc.key)
        key.sealInPlaceAppendTag(nonce, tc.aad, inOut)
    })

internal fun lessSafeKeyOpenInPlace(alg: aead.Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testOpenInPlace(tc, { nonce: aead.Nonce, inOut: MutableList<UByte> ->
        val key = makeLessSafeKey(alg, tc.key)
        key.openInPlace(nonce, tc.aad, inOut)
    })

internal fun lessSafeKeySealInPlaceSeparateTag(alg: aead.Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testSealSeparateTag(tc, { nonce: aead.Nonce, inOut: MutableList<UByte> ->
        val key = makeLessSafeKey(alg, tc.key)
        key.sealInPlaceSeparateTag(nonce, tc.aad, inOut)
    })

internal fun lessSafeKeyOpenWithin(alg: aead.Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testOpenWithin(tc, { nonce: aead.Nonce, inOut: MutableList<UByte>, ciphertextAndTag: RangeFrom<Int> ->
        val key = makeLessSafeKey(alg, tc.key)
        key.openWithin(nonce, tc.aad, inOut, ciphertextAndTag)
    })

internal fun keySizes(aeadAlg: aead.Algorithm) {
    val keyLen = aeadAlg.keyLen()
    val keyData = Vec.fromElem(0u.toUByte(), (keyLen * 2).toInt(), PrimitiveLayouts.U8)
    // Key is the right size.
    check(aead.UnboundKey.new(aeadAlg, ((keyData).asSlice().subList(0, keyLen))).isOk())
    // Key is one byte too small.
    check(aead.UnboundKey.new(aeadAlg, ((keyData).asSlice().subList(0, (keyLen - 1)))).isErr())
    // Key is one byte too large.
    check(aead.UnboundKey.new(aeadAlg, ((keyData).asSlice().subList(0, (keyLen + 1)))).isErr())
    // Key is half the required size.
    check(aead.UnboundKey.new(aeadAlg, ((keyData).asSlice().subList(0, (keyLen / 2)))).isErr())
    // Key is twice the required size.
    check(aead.UnboundKey.new(aeadAlg, ((keyData).asSlice().subList(0, (keyLen * 2)))).isErr())
    // Key is empty.
    check(aead.UnboundKey.new(aeadAlg, listOf()).isErr())
    // Key is one byte.
    check(aead.UnboundKey.new(aeadAlg, listOf(0)).isErr())
}

internal fun <T> testAeadKeyTraits() {}

internal fun testAeadLesssafekeyCloneForAlgorithm(algorithm: aead.Algorithm) {
    val testBytes: Vec<UByte, Global> = Vec.from((0 until 32).toList(), PrimitiveLayouts.U8)
    val keyBytes = ((testBytes).asSlice().subList(0, algorithm.keyLen()))
    val nonceBytes = ((testBytes).asSlice().subList(0, algorithm.nonceLen()))
    val key1: aead.LessSafeKey = aead.LessSafeKey.new(aead.UnboundKey.new(algorithm, keyBytes).unwrap())
    val key2 = key1.clone()
    // LessSafeKey doesn't support AsRef or PartialEq, so instead just check that both keys produce
    // the same encrypted output.
    val buf1: Vec<UByte, Global> = Vec.from((0 until 100).toList(), PrimitiveLayouts.U8)
    val buf2 = buf1.clone()
    val tag1 = key1.sealInPlaceSeparateTag(aead.Nonce.tryAssumeUniqueForKey(nonceBytes).unwrap(), aead.Aad.empty(), buf1).unwrap()
    val tag2 = key2.sealInPlaceSeparateTag(aead.Nonce.tryAssumeUniqueForKey(nonceBytes).unwrap(), aead.Aad.empty(), buf2).unwrap()
    check(tag1.asRef() == tag2.asRef())
    check(buf1 == buf2)
}

internal fun <K : aead.BoundKey<OneNonceSequence>> makeKey(algorithm: aead.Algorithm, key: List<UByte>, nonce: aead.Nonce, newKFn: (List<UByte>, OneNonceSequence) -> K): K {
    val key1 = aead.UnboundKey.new(algorithm, key).unwrap()
    val nonceSequence = OneNonceSequence.new(nonce)
    return newKFn(key1, nonceSequence)
}

internal fun makeLessSafeKey(algorithm: aead.Algorithm, key: List<UByte>): aead.LessSafeKey {
    val key1 = aead.UnboundKey.new(algorithm, key).unwrap()
    return aead.LessSafeKey.new(key1)
}

public open class OneNonceSequence(
    public var value: aead.Nonce?,
) : aead.NonceSequence {
    public var field0: aead.Nonce?
        get() = value
        set(v) {
            value = v
        }

    public open fun advance(): Result<aead.Nonce, Unspecified> = ((this.value.also { this.value = null })?.let { Result.Ok<aead.Nonce, Unspecified>(it) } ?: Result.Err<aead.Nonce, Unspecified>(Error.Unspecified))

    public companion object {
        /**
         * Constructs the sequence allowing `advance()` to be called
         * `allowedInvocations` times.
         */
        public fun new(nonce: aead.Nonce): OneNonceSequence = OneNonceSequence(nonce)
    }
}

public class AeadTestsTests {
    // Test that we reject non-standard nonce sizes.
    @kotlin.test.Test
    public fun testAeadNonceSizes() {
        val nonceLen = aead.NONCE_LEN
        val nonce = Vec.fromElem(0u.toUByte(), (nonceLen * 2).toInt(), PrimitiveLayouts.U8)
        check(aead.Nonce.tryAssumeUniqueForKey(((nonce).asSlice().subList(0, nonceLen))).isOk())
        check(aead.Nonce.tryAssumeUniqueForKey(((nonce).asSlice().subList(0, (nonceLen - 1)))).isErr())
        check(aead.Nonce.tryAssumeUniqueForKey(((nonce).asSlice().subList(0, (nonceLen + 1)))).isErr())
        check(aead.Nonce.tryAssumeUniqueForKey(((nonce).asSlice().subList(0, (nonceLen / 2)))).isErr())
        check(aead.Nonce.tryAssumeUniqueForKey(((nonce).asSlice().subList(0, (nonceLen * 2)))).isErr())
        check(aead.Nonce.tryAssumeUniqueForKey(listOf()).isErr())
        check(aead.Nonce.tryAssumeUniqueForKey(((nonce).asSlice().subList(0, 1))).isErr())
        check(aead.Nonce.tryAssumeUniqueForKey(((nonce).asSlice().subList(0, 16))).isErr())
        // 128 bits.
    }

    @kotlin.test.Test
    public fun aeadChacha20Poly1305Openssh() {
        // Note: testAeadKeySizes(...);
        test.run(testFile("aead_chacha20_poly1305_openssh_tests.txt"), { section, testCase ->
            check(section == "")
            val keyBytes = run {
                val asVec = testCase.consumeBytes("KEY")
                val asArray = UByteArray((aead.chacha20Poly1305Openssh.KEY_LEN).toInt()) { 0u.toUByte() }
                run { val dstTmp3 = asArray; val srcTmp3 = asVec; for (idxTmp3 in srcTmp3.indices) dstTmp3[idxTmp3] = srcTmp3[idxTmp3] }
                asArray
            }
            val sequenceNum: UInt = testCase.consumeUsize("SEQUENCE_NUMBER").tryInto().unwrap()
            val plaintext = testCase.consumeBytes("IN")
            val ct = testCase.consumeBytes("CT")
            val expectedTag = testCase.consumeBytes("TAG")
            var tag = UByteArray((aead.chacha20Poly1305Openssh.TAG_LEN).toInt()) { 0u.toUByte() }
            var sInOut = plaintext.clone()
            val sKey = aead.chacha20Poly1305Openssh.SealingKey.new(keyBytes)
            sKey.sealInPlace(sequenceNum, sInOut, tag)
            check(ct == sInOut)
            check(expectedTag == tag)
            val oKey = aead.chacha20Poly1305Openssh.OpeningKey.new(keyBytes)
            run {
                val oResult = oKey.openInPlace(sequenceNum, sInOut, tag)
                check((oResult).rustEquals(Result.Ok(plaintext[4 until plaintext.size])))
            }
            check(sInOut[0 until 4] == ct[0 until 4])
            check(sInOut[4 until sInOut.size] == plaintext[4 until plaintext.size])
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    @kotlin.test.Test
    public fun aeadTestAadTraits() {
        test.compileTimeAssertSend<aead.Aad<List<UByte>>>()
        test.compileTimeAssertSync<aead.Aad<List<UByte>>>()
        test.compileTimeAssertCopy<aead.Aad<List<UByte>>>()
        test.compileTimeAssertEq<aead.Aad<Vec<UByte, Global>>>()
        // `!Copy`
        val aad123 = aead.Aad.from(Vec.from(listOf(1, 2, 3)))
        // `!Copy`
        check(aad123 == aad123.clone())
        // Cover `Clone` and `PartialEq`
        check(RustAllocString.from("${aead.Aad.from(listOf(1, 2, 3))}") == "Aad([1, 2, 3])")
    }

    @kotlin.test.Test
    public fun testNonceTraits() {
        test.compileTimeAssertSend<aead.Nonce>()
        test.compileTimeAssertSync<aead.Nonce>()
    }

    @kotlin.test.Test
    public fun testTagTraits() {
        test.compileTimeAssertSend<aead.Tag>()
        test.compileTimeAssertSync<aead.Tag>()
        test.compileTimeAssertCopy<aead.Tag>()
        test.compileTimeAssertClone<aead.Tag>()
        val tag = aead.Tag.from(UByteArray(16) { 4u.toUByte() })
        // Cover `Copy`
        check(tag.asRef() == tag.clone().asRef())
        // Cover `Clone`
    }

    @kotlin.test.Test
    public fun testAeadKeyTraitsAll() {
        testAeadKeyTraits<aead.OpeningKey<OneNonceSequence>>()
        testAeadKeyTraits<aead.SealingKey<OneNonceSequence>>()
        testAeadKeyTraits<aead.LessSafeKey>()
    }

    @kotlin.test.Test
    public fun testAeadKeyDebug() {
        val keyBytes = List(32) { 0u.toUByte() }
        val nonce = List((aead.NONCE_LEN).toInt()) { 0 }
        val key = aead.UnboundKey.new(aead.AES_256_GCM, keyBytes).unwrap()
        check("UnboundKey { algorithm: AES_256_GCM }" == RustAllocString.from("$key"))
        val sealingKey: aead.SealingKey<OneNonceSequence> = makeKey(aead.AES_256_GCM, keyBytes, aead.Nonce.tryAssumeUniqueForKey(nonce).unwrap(), { wArg0, wArg1 -> aead.SealingKey.new(wArg0, wArg1) })
        check("SealingKey { algorithm: AES_256_GCM }" == RustAllocString.from("$sealingKey"))
        val openingKey: aead.OpeningKey<OneNonceSequence> = makeKey(aead.AES_256_GCM, keyBytes, aead.Nonce.tryAssumeUniqueForKey(nonce).unwrap(), { wArg0, wArg1 -> aead.OpeningKey.new(wArg0, wArg1) })
        check("OpeningKey { algorithm: AES_256_GCM }" == RustAllocString.from("$openingKey"))
        val key1: aead.LessSafeKey = makeLessSafeKey(aead.AES_256_GCM, keyBytes)
        check("LessSafeKey { algorithm: AES_256_GCM }" == RustAllocString.from("$key1"))
    }

    @kotlin.test.Test
    public fun testAeadLesssafekeyCloneAes128Gcm() {
        testAeadLesssafekeyCloneForAlgorithm(aead.AES_128_GCM)
    }

    @kotlin.test.Test
    public fun testAeadLesssafekeyCloneAes256Gcm() {
        testAeadLesssafekeyCloneForAlgorithm(aead.AES_256_GCM)
    }

    @kotlin.test.Test
    public fun testAeadLesssafekeyCloneChacha20Poly1305() {
        testAeadLesssafekeyCloneForAlgorithm(aead.CHACHA20_POLY1305)
    }
}

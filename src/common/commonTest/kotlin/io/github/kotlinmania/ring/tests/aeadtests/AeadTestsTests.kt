// port-lint: tests tests/aead_tests.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.tests.aeadtests

import io.github.kotlinmania.ring.aead.Aad
import io.github.kotlinmania.ring.aead.BoundKey
import io.github.kotlinmania.ring.aead.NonceSequence
import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.aead.algorithm.AES_128_GCM
import io.github.kotlinmania.ring.aead.algorithm.AES_256_GCM
import io.github.kotlinmania.ring.aead.algorithm.Algorithm
import io.github.kotlinmania.ring.aead.algorithm.CHACHA20_POLY1305
import io.github.kotlinmania.ring.aead.chacha20poly1305openssh.KEY_LEN
import io.github.kotlinmania.ring.aead.chacha20poly1305openssh.OpeningKey
import io.github.kotlinmania.ring.aead.chacha20poly1305openssh.SealingKey
import io.github.kotlinmania.ring.aead.chacha20poly1305openssh.TAG_LEN
import io.github.kotlinmania.ring.aead.empty
import io.github.kotlinmania.ring.aead.lesssafekey.LessSafeKey
import io.github.kotlinmania.ring.aead.nonce.NONCE_LEN
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.aead.unboundkey.UnboundKey
import io.github.kotlinmania.ring.deprecatedtest.testFile
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.testutil.File
import io.github.kotlinmania.ring.testutil.compileTimeAssertClone
import io.github.kotlinmania.ring.testutil.compileTimeAssertCopy
import io.github.kotlinmania.ring.testutil.compileTimeAssertEq
import io.github.kotlinmania.ring.testutil.compileTimeAssertSend
import io.github.kotlinmania.ring.testutil.compileTimeAssertSync
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.clone.clone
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
        testAead(AES_128_GCM, ::lessSafeKeyOpenInPlace, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeyOpenWithin() {
        testAead(AES_128_GCM, ::lessSafeKeyOpenWithin, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeySealInPlaceAppendTag() {
        testAead(AES_128_GCM, ::lessSafeKeySealInPlaceAppendTag, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeySealInPlaceSeparateTag() {
        testAead(AES_128_GCM, ::lessSafeKeySealInPlaceSeparateTag, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun openingKeyOpenInPlace() {
        testAead(AES_128_GCM, ::openingKeyOpenInPlace, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun openingKeyOpenWithin() {
        testAead(AES_128_GCM, ::openingKeyOpenWithin, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun sealingKeySealInPlaceAppendTag() {
        testAead(AES_128_GCM, ::sealingKeySealInPlaceAppendTag, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun sealingKeySealInPlaceSeparateTag() {
        testAead(AES_128_GCM, ::sealingKeySealInPlaceSeparateTag, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun testOpenInPlaceSeperateTag() {
        testAead(AES_128_GCM, ::testOpenInPlaceSeperateTag, testFile("aead_aes_128_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun keySizes() {
        keySizes(AES_128_GCM)
    }
}

public class AeadTestsAeadTestAes256GcmTests {
    @kotlin.test.Test
    public fun lessSafeKeyOpenInPlace() {
        testAead(AES_256_GCM, ::lessSafeKeyOpenInPlace, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeyOpenWithin() {
        testAead(AES_256_GCM, ::lessSafeKeyOpenWithin, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeySealInPlaceAppendTag() {
        testAead(AES_256_GCM, ::lessSafeKeySealInPlaceAppendTag, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeySealInPlaceSeparateTag() {
        testAead(AES_256_GCM, ::lessSafeKeySealInPlaceSeparateTag, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun openingKeyOpenInPlace() {
        testAead(AES_256_GCM, ::openingKeyOpenInPlace, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun openingKeyOpenWithin() {
        testAead(AES_256_GCM, ::openingKeyOpenWithin, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun sealingKeySealInPlaceAppendTag() {
        testAead(AES_256_GCM, ::sealingKeySealInPlaceAppendTag, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun sealingKeySealInPlaceSeparateTag() {
        testAead(AES_256_GCM, ::sealingKeySealInPlaceSeparateTag, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun testOpenInPlaceSeperateTag() {
        testAead(AES_256_GCM, ::testOpenInPlaceSeperateTag, testFile("aead_aes_256_gcm_tests.txt"))
    }

    @kotlin.test.Test
    public fun keySizes() {
        keySizes(AES_256_GCM)
    }
}

public class AeadTestsAeadTestChacha20Poly1305Tests {
    @kotlin.test.Test
    public fun lessSafeKeyOpenInPlace() {
        testAead(CHACHA20_POLY1305, ::lessSafeKeyOpenInPlace, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeyOpenWithin() {
        testAead(CHACHA20_POLY1305, ::lessSafeKeyOpenWithin, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeySealInPlaceAppendTag() {
        testAead(CHACHA20_POLY1305, ::lessSafeKeySealInPlaceAppendTag, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun lessSafeKeySealInPlaceSeparateTag() {
        testAead(CHACHA20_POLY1305, ::lessSafeKeySealInPlaceSeparateTag, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun openingKeyOpenInPlace() {
        testAead(CHACHA20_POLY1305, ::openingKeyOpenInPlace, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun openingKeyOpenWithin() {
        testAead(CHACHA20_POLY1305, ::openingKeyOpenWithin, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun sealingKeySealInPlaceAppendTag() {
        testAead(CHACHA20_POLY1305, ::sealingKeySealInPlaceAppendTag, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun sealingKeySealInPlaceSeparateTag() {
        testAead(CHACHA20_POLY1305, ::sealingKeySealInPlaceSeparateTag, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun testOpenInPlaceSeperateTag() {
        testAead(CHACHA20_POLY1305, ::testOpenInPlaceSeperateTag, testFile("aead_chacha20_poly1305_tests.txt"))
    }

    @kotlin.test.Test
    public fun keySizes() {
        keySizes(CHACHA20_POLY1305)
    }
}

public open class KnownAnswerTestCase internal constructor(
    public var key: List<UByte>,
    public var nonce: UByteArray,
    public var plaintext: List<UByte>,
    aadCtorArg: Aad<List<UByte>>,
    public var ciphertext: List<UByte>,
    public var tag: List<UByte>,
) {
    public var aad: Aad<List<UByte>> = aadCtorArg
        internal set

    public companion object {
        public operator fun invoke(
            key: List<UByte>,
            nonce: UByteArray,
            plaintext: List<UByte>,
            aad: Aad<List<UByte>>,
            ciphertext: List<UByte>,
            tag: List<UByte>,
        ): KnownAnswerTestCase =
            KnownAnswerTestCase(
                key = key,
                nonce = nonce,
                plaintext = plaintext,
                aadCtorArg = aad,
                ciphertext = ciphertext,
                tag = tag,
            )
    }
}

internal fun testAead(aeadAlg: Algorithm, f: (Algorithm, KnownAnswerTestCase) -> Result<Unit, Unspecified>, testFile: File) {
    run(
        testFile,
        closure1@{ section, testCase ->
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
                        check(
                            run {
                                val matchVal1 = Nonce.tryAssumeUniqueForKey(nonce)
                                when {
                                    matchVal1 is Result.Err && matchVal1.errValue() == Unspecified() -> true
                                    else -> false
                                }
                            },
                        )
                        return@closure1 Result.Ok<Unit, Any?>(Unit)
                    }
                    matchVal != null -> {
                        val unexpected = matchVal
                        error("unexpected error in test data: $unexpected")
                    }
                    else -> {}
                }
            }
            val testCase1 = KnownAnswerTestCase(key = key, nonce = nonce.asSlice().toUByteArray(), plaintext = plaintext, aad = Aad.from(aad), ciphertext = ct, tag = tag)
            f(aeadAlg, testCase1)
        },
    )
}

internal fun testSealAppendTag(tc: KnownAnswerTestCase, seal: (Nonce, Vec<UByte, Global>) -> Result<Unit, Unspecified>): Result<Unit, Unspecified> {
    val inOut = Vec.from(tc.plaintext, PrimitiveLayouts.U8)
    when (val tryResult = seal(Nonce.assumeUniqueForKey(tc.nonce), inOut)) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
    }
    val expectedCiphertextAndTag = Vec.from(tc.ciphertext, PrimitiveLayouts.U8)
    expectedCiphertextAndTag.extendFromSlice(tc.tag)
    check(inOut == expectedCiphertextAndTag)
    return Result.Ok<Unit, Unspecified>(Unit)
}

internal fun testSealSeparateTag(tc: KnownAnswerTestCase, seal: (Nonce, MutableList<UByte>) -> Result<Tag, Unspecified>): Result<Unit, Unspecified> {
    val inOut = Vec.from(tc.plaintext, PrimitiveLayouts.U8)
    val actualTag =
        when (val tryResult = seal(Nonce.assumeUniqueForKey(tc.nonce), inOut.asMutSlice())) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
    check(actualTag.asRef() == tc.tag)
    check(inOut.asSlice() == tc.ciphertext)
    return Result.Ok<Unit, Unspecified>(Unit)
}

internal fun testOpenInPlace(tc: KnownAnswerTestCase, openInPlace: (Nonce, MutableList<UByte>) -> Result<MutableList<UByte>, Unspecified>): Result<Unit, Unspecified> {
    val nonce = Nonce.assumeUniqueForKey(tc.nonce)
    val inOut = Vec.from(tc.ciphertext, PrimitiveLayouts.U8)
    inOut.extendFromSlice(tc.tag)
    val actualPlaintext =
        when (val tryResult = openInPlace(nonce, inOut.asMutSlice())) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
    check(actualPlaintext == tc.plaintext)
    check(((inOut).asSlice().subList(0, tc.plaintext.size)) == tc.plaintext)
    return Result.Ok<Unit, Unspecified>(Unit)
}

internal fun testOpenInPlaceSeperateTag(alg: Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> {
    val key = makeLessSafeKey(alg, tc.key)
    val inOut = Vec.from(tc.ciphertext, PrimitiveLayouts.U8)
    val tag = tc.tag.tryInto().unwrap()
    // Test the simplest behavior.
    run {
        val nonce = Nonce.assumeUniqueForKey(tc.nonce)
        val actualPlaintext =
            when (val tryResult = key.openInPlaceSeparateTag(nonce, tc.aad, tag, inOut.asMutSlice(), 0 until Int.MAX_VALUE)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
        check(actualPlaintext == tc.plaintext)
        check(((inOut).asSlice().subList(0, tc.plaintext.size)) == tc.plaintext)
    }
    // Test that ciphertext range shifting works as expected.
    run {
        val range = inOut.len() until Int.MAX_VALUE
        inOut.extendFromSlice(tc.ciphertext)
        val nonce1 = Nonce.assumeUniqueForKey(tc.nonce)
        val actualPlaintext1 =
            when (val tryResult = key.openInPlaceSeparateTag(nonce1, tc.aad, tag, inOut.asMutSlice(), range)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
        check(actualPlaintext1 == tc.plaintext)
        check(((inOut).asSlice().subList(0, tc.plaintext.size)) == tc.plaintext)
    }
    return Result.Ok<Unit, Unspecified>(Unit)
}

internal fun testOpenWithin(tc: KnownAnswerTestCase, openWithin: (Nonce, MutableList<UByte>, RangeFrom<Int>) -> Result<MutableList<UByte>, Unspecified>): Result<Unit, Unspecified> {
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
        val actualPlaintext =
            when (val tryResult = openWithin(Nonce.assumeUniqueForKey(tc.nonce), inOut.asMutSlice(), inPrefixLen until Int.MAX_VALUE)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
        check(actualPlaintext == tc.plaintext)
        check(((inOut).asSlice().subList(0, tc.plaintext.size)) == tc.plaintext)
    }
    return Result.Ok<Unit, Unspecified>(Unit)
}

internal fun sealingKeySealInPlaceAppendTag(alg: Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testSealAppendTag(tc, { nonce: Nonce, inOut: Vec<UByte, Global> ->
        var key: SealingKey<OneNonceSequence> = makeKey(alg, tc.key, nonce, { wArg0, wArg1 -> SealingKey.new(wArg0, wArg1) })
        key.sealInPlaceAppendTag(tc.aad, inOut)
    })

internal fun sealingKeySealInPlaceSeparateTag(alg: Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testSealSeparateTag(tc, { nonce: Nonce, inOut: MutableList<UByte> ->
        var key = makeKey(alg, tc.key, nonce, { wArg0, wArg1 -> SealingKey.new(wArg0, wArg1) })
        key.sealInPlaceSeparateTag(tc.aad, inOut)
    })

internal fun openingKeyOpenInPlace(alg: Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testOpenInPlace(tc, { nonce: Nonce, inOut: MutableList<UByte> ->
        var key = makeKey(alg, tc.key, nonce, { wArg0, wArg1 -> OpeningKey.new(wArg0, wArg1) })
        key.openInPlace(tc.aad, inOut)
    })

internal fun openingKeyOpenWithin(alg: Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testOpenWithin(tc, { nonce: Nonce, inOut: MutableList<UByte>, ciphertextAndTag: RangeFrom<Int> ->
        var key: OpeningKey<OneNonceSequence> = makeKey(alg, tc.key, nonce, { wArg0, wArg1 -> OpeningKey.new(wArg0, wArg1) })
        key.openWithin(tc.aad, inOut, ciphertextAndTag)
    })

internal fun lessSafeKeySealInPlaceAppendTag(alg: Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testSealAppendTag(tc, { nonce: Nonce, inOut: Vec<UByte, Global> ->
        val key = makeLessSafeKey(alg, tc.key)
        key.sealInPlaceAppendTag(nonce, tc.aad, inOut)
    })

internal fun lessSafeKeyOpenInPlace(alg: Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testOpenInPlace(tc, { nonce: Nonce, inOut: MutableList<UByte> ->
        val key = makeLessSafeKey(alg, tc.key)
        key.openInPlace(nonce, tc.aad, inOut)
    })

internal fun lessSafeKeySealInPlaceSeparateTag(alg: Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testSealSeparateTag(tc, { nonce: Nonce, inOut: MutableList<UByte> ->
        val key = makeLessSafeKey(alg, tc.key)
        key.sealInPlaceSeparateTag(nonce, tc.aad, inOut)
    })

internal fun lessSafeKeyOpenWithin(alg: Algorithm, tc: KnownAnswerTestCase): Result<Unit, Unspecified> =
    testOpenWithin(tc, { nonce: Nonce, inOut: MutableList<UByte>, ciphertextAndTag: RangeFrom<Int> ->
        val key = makeLessSafeKey(alg, tc.key)
        key.openWithin(nonce, tc.aad, inOut, ciphertextAndTag)
    })

internal fun keySizes(aeadAlg: Algorithm) {
    val keyLen = aeadAlg.keyLen()
    val keyData = Vec.fromElem(0u.toUByte(), keyLen * 2, PrimitiveLayouts.U8)
    // Key is the right size.
    check(UnboundKey.new(aeadAlg, ((keyData).asSlice().subList(0, keyLen))).isOk())
    // Key is one byte too small.
    check(UnboundKey.new(aeadAlg, ((keyData).asSlice().subList(0, (keyLen - 1)))).isErr())
    // Key is one byte too large.
    check(UnboundKey.new(aeadAlg, ((keyData).asSlice().subList(0, (keyLen + 1)))).isErr())
    // Key is half the required size.
    check(UnboundKey.new(aeadAlg, ((keyData).asSlice().subList(0, (keyLen / 2)))).isErr())
    // Key is twice the required size.
    check(UnboundKey.new(aeadAlg, ((keyData).asSlice().subList(0, (keyLen * 2)))).isErr())
    // Key is empty.
    check(UnboundKey.new(aeadAlg, listOf()).isErr())
    // Key is one byte.
    check(UnboundKey.new(aeadAlg, listOf(0u.toUByte())).isErr())
}

internal fun <T> testAeadKeyTraits() {}

internal fun testAeadLesssafekeyCloneForAlgorithm(algorithm: Algorithm) {
    val testBytes: Vec<UByte, Global> = Vec.from((0 until 32).toList(), PrimitiveLayouts.U8)
    val keyBytes = ((testBytes).asSlice().subList(0, algorithm.keyLen()))
    val nonceBytes = ((testBytes).asSlice().subList(0, algorithm.nonceLen()))
    val key1: LessSafeKey = LessSafeKey.new(UnboundKey.new(algorithm, keyBytes).unwrap())
    val key2 = key1.clone()
    // LessSafeKey doesn't support AsRef or PartialEq, so instead just check that both keys produce
    // the same encrypted output.
    val buf1: Vec<UByte, Global> = Vec.from((0 until 100).toList(), PrimitiveLayouts.U8)
    var buf2 = buf1.clone()
    val tag1 = key1.sealInPlaceSeparateTag(Nonce.tryAssumeUniqueForKey(nonceBytes).unwrap(), Aad.empty(), buf1.asMutSlice()).unwrap()
    val tag2 = key2.sealInPlaceSeparateTag(Nonce.tryAssumeUniqueForKey(nonceBytes).unwrap(), Aad.empty(), buf2.asMutSlice()).unwrap()
    check(tag1.asRef() == tag2.asRef())
    check(buf1 == buf2)
}

internal fun <K : BoundKey<OneNonceSequence>> makeKey(algorithm: Algorithm, key: List<UByte>, nonce: Nonce, newKFn: (UnboundKey, OneNonceSequence) -> K): K {
    val key1 = UnboundKey.new(algorithm, key).unwrap()
    val nonceSequence = OneNonceSequence.new(nonce)
    return newKFn(key1, nonceSequence)
}

internal fun makeLessSafeKey(algorithm: Algorithm, key: List<UByte>): LessSafeKey {
    val key1 = UnboundKey.new(algorithm, key).unwrap()
    return LessSafeKey.new(key1)
}

public open class OneNonceSequence(
    public var value: Nonce?,
) : NonceSequence {
    public var field0: Nonce?
        get() = value
        set(v) {
            value = v
        }

    public override fun advance(): Result<Nonce, Unspecified> = ((this.value.also { this.value = null })?.let { Result.Ok<Nonce, Unspecified>(it) } ?: Result.Err<Nonce, Unspecified>(Unspecified()))

    public companion object {
        /**
         * Constructs the sequence allowing `advance()` to be called
         * `allowedInvocations` times.
         */
        public fun new(nonce: Nonce): OneNonceSequence = OneNonceSequence(nonce)
    }
}

public class AeadTestsTests {
    // Test that we reject non-standard nonce sizes.
    @kotlin.test.Test
    public fun testAeadNonceSizes() {
        val nonceLen = NONCE_LEN
        val nonce = Vec.fromElem(0u.toUByte(), (nonceLen * 2).toInt(), PrimitiveLayouts.U8)
        check(Nonce.tryAssumeUniqueForKey(((nonce).asSlice().subList(0, nonceLen))).isOk())
        check(Nonce.tryAssumeUniqueForKey(((nonce).asSlice().subList(0, (nonceLen - 1)))).isErr())
        check(Nonce.tryAssumeUniqueForKey(((nonce).asSlice().subList(0, (nonceLen + 1)))).isErr())
        check(Nonce.tryAssumeUniqueForKey(((nonce).asSlice().subList(0, (nonceLen / 2)))).isErr())
        check(Nonce.tryAssumeUniqueForKey(((nonce).asSlice().subList(0, (nonceLen * 2)))).isErr())
        check(Nonce.tryAssumeUniqueForKey(listOf()).isErr())
        check(Nonce.tryAssumeUniqueForKey(((nonce).asSlice().subList(0, 1))).isErr())
        check(Nonce.tryAssumeUniqueForKey(((nonce).asSlice().subList(0, 16))).isErr())
        // 128 bits.
    }

    @kotlin.test.Test
    public fun aeadChacha20Poly1305Openssh() {
        // Note: testAeadKeySizes(...);
        run(File(fileName = "aead_chacha20_poly1305_openssh_tests.txt", contents = "KEY = 247a041f6780baf0de3741aa4436024b6a5169b0eab8a090a291f5900bf566a54ac2c64c0f38cab14a143111bc39d1873013f52f2e92062e375c1a5378ad9b32\nSEQUENCE_NUMBER = 94\nIN = 000000100f000000000000000000000000000000\nCT = c87186a24d89e672f37df98a95d0a0653e9f0fe4\nTAG = 075bc727e855c8d487bb3060c42267cd\n\nKEY = 50c985a29c39c3b75d6326e5f92d2bbc1341ff49b9eda105a853deab9125de9217856e27887b29b61989b8ba4f4169875f402289aeaef239457eceb8e8c2fcf7\nSEQUENCE_NUMBER = 52\nIN = 000000100e610000000000000000000000000000\nCT = b6cbf6d61986eb477ae0e4edfab641effc148824\nTAG = 7b476f69d8abc8b948ddc5f45f422f8b\n\nKEY = a1c0efe5bda4f6f95a55fc739c076d03515efdd22681ae0317e859dcefc247f0f5dd24c8cc30eda86adedcd96ca276ec446d84f5de6361cae806fdf37e5adfd3\nSEQUENCE_NUMBER = 83\nIN = 000000100d616200000000000000000000000000\nCT = 86805874b9db60ef614a96713a0b9bf974d5e615\nTAG = 3842b3a4ed2f1ffe7718d64ec95a178b\n\nKEY = 558f82aac8b8a7325dff1142bdf82956d2f053b6e5fcecd15f4a093896c5b15d35f695dc4e1e87738be0b8ef857c18d11d4f028fab34294de24434edbb03f01b\nSEQUENCE_NUMBER = 167\nIN = 000000100c616263000000000000000000000000\nCT = 38a55e905cbafa6d79ea8ea269954314e5412a14\nTAG = 243b307d2586e8c8cc110917b18fe542\n\nKEY = c88f4b95ac8cbe01c25868d57ea4f8566a0c4f2121d148de52e767eb9980e3c1c8d9a59d980a328cf7b44aaaa02b316872373795cf455da89e606498378542f9\nSEQUENCE_NUMBER = 101\nIN = 000000100b616263640000000000000000000000\nCT = 0d71526d3966e7c57786197ec4b06186a366629e\nTAG = b89cff146eb8c1114a8b2e106c26ca66\n\nKEY = 228780d2a7509f7a2558c2ec404b355ee7fc3028280d632b7f96c0a3eaf6471d9d2d16a79719d371ccddcc00bec9df03117f0383cbecba12c234f49fd2948c21\nSEQUENCE_NUMBER = 244\nIN = 000000100a616263646500000000000000000000\nCT = 1042673c3c557a61ff50d5e0ec36d1177c05442e\nTAG = b9457a825592b0f7e01f9e7d697ac16b\n\nKEY = 163f3940226dbe821210e403a333dca05e061bdd17f44d33ded87c5def0cc85f11d8aaed4635dd7a9e6b982a67eb3d6c396afe455b483ed4c84e41e5d4e46565\nSEQUENCE_NUMBER = 242\nIN = 0000001009616263646566000000000000000000\nCT = 8b73429d2990476ed1842d4acb3392b217b1ce51\nTAG = 7cd635f03f9febc0debcff7a42aec7e5\n\nKEY = 3898a07d0717c3143bb90f8073a78757fa39ae936fed0124524c4871e91d0e56b79d645ea0e00fa5fde3d725af662b1c5fdc4059b5a07c7a6824b4c19cee016e\nSEQUENCE_NUMBER = 224\nIN = 0000001008616263646566670000000000000000\nCT = 2ac8116b7d18ca54995aba0651bf9982cb1880ab\nTAG = 7a74631c17148c06bdfa5c3a66459aeb\n\nKEY = 31bb45d44639c499ac5ea60c7f94933b158ce82b2479149fb595654e2ba9cb7f710ba19b35c7a9150a1478f027adc706be98b3966462579a2c784887420033f9\nSEQUENCE_NUMBER = 51\nIN = 0000001007616263646566676800000000000000\nCT = ee8570b7d96a494cd4aad090710e17fd3d46c46a\nTAG = c5e62468a33c591d120b73967b88291a\n\nKEY = 4470511419b640eccc103ed560e05e910f7430cfa22cd06eac335a6e30e067adc1305400c0585130a722f09dfd9728aa20c1b1c91ee8837165dc4cf10ad1105d\nSEQUENCE_NUMBER = 86\nIN = 0000001006616263646566676869000000000000\nCT = 6374e59fb470d35c74912f37e574ded425263d81\nTAG = 9a2ede4f3d52bf51d096c351b259802a\n\nKEY = 166da003239df87cdb35f27804c9ae0c9269ca901eb322846c91fee8febff944c10b1c092012d0beb6e1d95dcc383bfbea85eebdd63e5ff39f584297e7c737d3\nSEQUENCE_NUMBER = 242\nIN = 00000010056162636465666768696a0000000000\nCT = 503cf64139aa6cd5310579bf7b22ecabfd37945c\nTAG = c199946b567076d4e615311fbfed69b6\n\nKEY = 389c2acc794e55d888297a63cf65525396780ad225ea696e8d6d24852483f71ec6d47e904e75d823902f8599453b548ff42c2f6c847d041cb9a89f3b0a530747\nSEQUENCE_NUMBER = 216\nIN = 00000010046162636465666768696a6b00000000\nCT = ef9ea674e7908aed8fdb9128163061dcb5d24f41\nTAG = ef9900822dda3f698bfd4a57c77498e7\n\nKEY = 4a3042e117e06543aeb7fc450dab16b8652fe0a79378f78d6cb0c23f50bdbf4ac00c92a0b330bd035d6cd3918ff1daeb65d0fe329d88305f0728661dccd7278d\nSEQUENCE_NUMBER = 204\nIN = 000000180b6162636465666768696a6b6c0000000000000000000000\nCT = 60bbfcf8be81835fe6fa7a1e482a0a6fdd8d11599c3786e3c7976893\nTAG = 411803ef2f1b4187c1019fb47290d0d1\n\nKEY = 635638619b3f7fb60edf16361791d85b87a6c0537199c41f3dd087339d2a6699845f6e437879ac929a14ad12721c56b30a98019e51ffcf6f1f0d11028579592f\nSEQUENCE_NUMBER = 51\nIN = 000000180a6162636465666768696a6b6c6d00000000000000000000\nCT = 0448a57007a3fa04f64ddcfe19074d18fa8fc9f559f3e4df91df5af9\nTAG = 2b26bca6a9b3e8cbe6f6ec480a831382\n\nKEY = 9db759c1e3e2223ee1dff2c8fb3b17728b40565160de8ced8b5b9d45a7f20891fd3d98fbbd42d6e7f518b9071097aa41b4378e64981e928735ea7b817720256e\nSEQUENCE_NUMBER = 121\nIN = 00000018096162636465666768696a6b6c6d6e000000000000000000\nCT = 4ea47a2c6b0b7a8f59a0a8ff643d914c4253a8f3a3489845ee1ec041\nTAG = 0e10c42a3328aeb49e6b4e3ab3fe31f8\n\nKEY = d56bdf0abeefa000a0bb483abc5e510f23f0b57162f16eec1d3c9a6e8384389d59a9b252a76eaeef7fa420009fc58a2d57f33a9bb1d56d04f2a15b38c394cf36\nSEQUENCE_NUMBER = 222\nIN = 00000018086162636465666768696a6b6c6d6e6f0000000000000000\nCT = 60037819e401c7a4bb49be3e12c58406f571ba2bc3af39cf336759c8\nTAG = 15aa3637c6248c7310a37dd7f95edc95\n\nKEY = f0d219074fb736b538e642cde19899cb25d9da4d2e2ad1f6ffca03493080f3ae53a3f2e6eb17ddcb47921d8d0ee8d4a9a7df64bd4c82708469dd86249897f8a9\nSEQUENCE_NUMBER = 89\nIN = 00000018076162636465666768696a6b6c6d6e6f7000000000000000\nCT = 9303e62a70c4bba867d816f29b08fe05871250fa619c9dfa185eec37\nTAG = c5beb415452669e7fdbbfd25cd2082b2\n\nKEY = c8af470f7b3e22551209d91c47db94fab3eb93b854d220dcad4495f72ac548f0a368090c1b3860d48584fa3e62e5569bee3559147971dc962d80096ffe7bee08\nSEQUENCE_NUMBER = 214\nIN = 00000018066162636465666768696a6b6c6d6e6f7071000000000000\nCT = 9536fac8b646ee969df606e6d64d40fbe05e9b495e821b300038c041\nTAG = 8e422bb115b662a6a4b11e713d598f24\n\nKEY = e68567491a8684c2cf71daa7ccf99c186a79b6cf328874f8a5d656ccbf6ed2c0384d05cc5ce49525f9eb9953e09ebad5d6fec3007b35c4700a0d2996c16c8884\nSEQUENCE_NUMBER = 162\nIN = 00000018056162636465666768696a6b6c6d6e6f7071720000000000\nCT = 5cc13e4c2a33f124ba14fb839ac8b209fdffb5cf9849db01b7985e86\nTAG = 3289f355b13403b1bf667d63afe74d7e\n\nKEY = cfcd2c688a4a02da67dce7bdb1e3bc2a058b71ea033e28fc9eaa779602ed10c417018ff175f7e7530919e9999fef36369bb8c5b82983f2c8b7bda8c2ddbfa99c\nSEQUENCE_NUMBER = 201\nIN = 00000018046162636465666768696a6b6c6d6e6f7071727300000000\nCT = 893c85250a37ee0fdf2a68a47e80c2c763c9bf39a8b51b0c800e5329\nTAG = 4fbf24214608f9ae7c24ebe720b5031d\n\nKEY = 82891b6e9fa6c259413a2893df1d5b931c421e779affd244b7d7e380c1b6f86bb653bb308de56e6460ae29e3baaa216434c53c1edef973ba4b6a6716a50f2584\nSEQUENCE_NUMBER = 15\nIN = 000000200b6162636465666768696a6b6c6d6e6f70717273740000000000000000000000\nCT = ff041f7e3aed8e76b2e6ecf6808453f618d5335b26f390181b2466fb0fc15f5b358eac7b\nTAG = d74db4633f889ab3b79fbfe3b63ac92d\n\nKEY = 8e293454cda0da79e46ec00694bcd1d558e37d007c80e8cad3545fd9204b62780fae8a6a7c274e251d25801772c3bebf971c7ef5388d7d5872bd6229a8136f2e\nSEQUENCE_NUMBER = 99\nIN = 000000200a6162636465666768696a6b6c6d6e6f70717273747500000000000000000000\nCT = 5314b3c960fd718e5db7cfe620745e4ca000152d4d6fcf4e013d8fb7b3e694edee9a0c98\nTAG = c67158f2c97f55741da930c1539e447f\n\nKEY = f3e8f40daa829cf112b6342733fd00a9264db1a7b9e570f852a1080efee3885bcfce36d16bc90dc0c1b0a7255ffe341d243fbafc0159d28cee444175643a7981\nSEQUENCE_NUMBER = 98\nIN = 00000020096162636465666768696a6b6c6d6e6f70717273747576000000000000000000\nCT = 8dc028c1fdce0b24ac16b50d1b06a1b2eb870c7c61b018cb4db8af1762e776189e128860\nTAG = ec01334504efbca042d3281c59227a0d\n\nKEY = 89db04faedbead197f637f6de4efec82844a8b0cafae5aeb3a575071a5cc288bcf25e901c45a836de5cf491e2222c9f3c61a75bc709587edf7a2b087aead865e\nSEQUENCE_NUMBER = 72\nIN = 00000020086162636465666768696a6b6c6d6e6f70717273747576770000000000000000\nCT = a911e28f149ba1163140e033d85a18d99da72f8f89130cbe65f5619eabb8711b812de08c\nTAG = 943f28926c39ea16d4922d250d78620b\n\nKEY = e8baf3e7abf88dee1331fac29a671c3a9e082335249667fe40a7453ce5ee840cd9a1d0915f008e5b8f1837282888ec06293ca3f26b586e09fc5e59f2cc9d46da\nSEQUENCE_NUMBER = 229\nIN = 00000020076162636465666768696a6b6c6d6e6f70717273747576777800000000000000\nCT = 2216092216da36450d9289f0f067b5260ee3c02a7e25c6af3b1e9bc4b46c8fa384b502fe\nTAG = 898e5c68627311981a8c0464da16849a\n\nKEY = e0f96cc3aa2eab959d38963506fa998a7af61b8497a92b6bb5d5480c86cc91f29db3c7bc9239a738729bf59b61667e0d461ecc5bd55826fb5e5487889726a9bd\nSEQUENCE_NUMBER = 68\nIN = 00000020066162636465666768696a6b6c6d6e6f70717273747576777879000000000000\nCT = 72fcc3e97bd4d7d1b012fe3db46fd4a5a8ebab38dfb690b5d77f0db0b6ebb839b8297535\nTAG = b12ffcb38bc3ce4213dea2d4e234fa0d\n\nKEY = 25d7735519841b062d5d80cc71af7343e1381c495a845fd8b16afccebb11116defff108af7bb79f1ae1f94f2a6f99ba803008cabbfe6b970083512d6295fb1ac\nSEQUENCE_NUMBER = 75\nIN = 00000020056162636465666768696a6b6c6d6e6f707172737475767778797a0000000000\nCT = b21973084ddee1cc3a39fd30d0b079d4e7a230941330a93c4dc60cd2f275a79f8c591cc3\nTAG = 9d2faca7ad12bd14ffe7573671ecb8ac\n\nKEY = fcfc5287ef501bb44062700e71b23abc15887a1811078186e8bc5ecdd89a14daf34c48b052d1adb0421075997409f0869f3b82c2d57e4cc954e290d95c3972a1\nSEQUENCE_NUMBER = 123\nIN = 00000020046162636465666768696a6b6c6d6e6f707172737475767778797a4100000000\nCT = 01a66de55a4ecf37f34cc817e7b3915cb0981ac8b9ec79fa21affa63190de50e313c31d2\nTAG = 3e446d3cf4c6eb1c417aee561d0b9189\n\nKEY = 1512c3fce6b96693b7471f4d4fbf6e874099439da98b60eb5fb493315f9e0f2da9391bdabb811dd736bfd7d20a233f78f473f8dc094b4d15f69561e4178dc8b1\nSEQUENCE_NUMBER = 221\nIN = 000000280b6162636465666768696a6b6c6d6e6f707172737475767778797a41420000000000000000000000\nCT = 98f720a10212103d0f87ef434cf92000a8449c00fdfe9f61006f13558b2f38b8e1956a8e613477edefc59784\nTAG = 92c27399431a38e15dc6ed72d0c25732\n\nKEY = cff80b763e4901929b8799656763e132d034ba9a073bef211d4a759693a961c6b97dac140e6612ce1b0fac7a10d0a10d8277cec0878c81bf181ea66728f29b0d\nSEQUENCE_NUMBER = 173\nIN = 000000280a6162636465666768696a6b6c6d6e6f707172737475767778797a41424300000000000000000000\nCT = 0dcb2e7e213ed8c9d380134d94992f50287ff485254d0d066ab47c06499847d8588914bf83163ea2f92d480c\nTAG = cc0a9ee25ef053e75409b1f65d76618e\n\nKEY = 570216cefc554a08864362d11a0df5fb80cc8a7d72e4934e3dfa45cd8862411d7cf2b1a07231264b6a953d3fe5cf0871192d41a4514558c1c169226160316306\nSEQUENCE_NUMBER = 77\nIN = 00000028096162636465666768696a6b6c6d6e6f707172737475767778797a41424344000000000000000000\nCT = 96e568fda7a734f57c1da802bb81e517db255885a7270987e3fa38e0f279d072b9ef99cd25de1af7e871ab41\nTAG = aeb507091dab6999308d81b18854e144\n\nKEY = 11353b93163bcdc55f3f53373a95760a458a036c18b70f4cc7916b6f48ff686b29ea0def8d5a1fc52b4e30407edd25e2c3baf6b24fa9f585d141aabc2e19d832\nSEQUENCE_NUMBER = 165\nIN = 00000028086162636465666768696a6b6c6d6e6f707172737475767778797a41424344450000000000000000\nCT = 3f70cb60c11c579b9a8e254a70b80a6f21ae42ab41db8123e9285b0e0dd300cc69e251fd10821dd909d23e0b\nTAG = badf5fed288cf6657cff798ff252c85c\n\nKEY = f690749ae24d2d5e5710a46b2d3a6eb929bd0cd9ebd501b7760191dd104dc34d1787205f7da01f279913703a8ab6813f8d265c2b2e93e35cf81c750df3d41aa4\nSEQUENCE_NUMBER = 254\nIN = 00000028076162636465666768696a6b6c6d6e6f707172737475767778797a41424344454600000000000000\nCT = 1bd7494c9f159342b1eb72ec456ccd2a81d62e77befcd8f86d3132c625db3060feb742562bb9b6a48e952df4\nTAG = c25f2198717e2fd726dfc00513ce1b9a\n\nKEY = 16c94fe1a75e6b0d40747a8afd0f0eb6c93dd4508fbc769d2b1e0c08eafdee3e067498792233dfd1cbcdc21092fb3e992ecff738e02376eda848ad5faba1c263\nSEQUENCE_NUMBER = 145\nIN = 00000028066162636465666768696a6b6c6d6e6f707172737475767778797a41424344454630000000000000\nCT = 07743e9894a44db0f47c3eceaac0e24a166920e97c8ac18633fd0c0aee798f73cff483836241dd2c938bc5c7\nTAG = bfdc5f251698843111031c70c46cf7f7\n\nKEY = c8a2dc33fe6b05ee86680255a160df7a73f8290c4cb778e086534aeeac3cdcbb0932b48ba767678b1f896bd16814d365052018af197566c6075f6b39f89a94c9\nSEQUENCE_NUMBER = 78\nIN = 00000028056162636465666768696a6b6c6d6e6f707172737475767778797a41424344454630310000000000\nCT = a40c4541268a28eeec6818f369c2887eb3472ab9c7f381c8cc896aef25692a7874c2ea1d6a014b04c2b9d03e\nTAG = e45d5cb5c3815a851d55d0426cb23477\n\nKEY = 1b92da5305b9a1e7234a2d6eca68511dc97fe79fdc7450454dc2313de8f06e068445fa61e14faa1fce49e527943c67475e10e9918f54d410d7ca507076231518\nSEQUENCE_NUMBER = 189\nIN = 00000028046162636465666768696a6b6c6d6e6f707172737475767778797a41424344454630313200000000\nCT = c12861016065604ee867c2b71e8f09bd0cf03b55ca477ca204cb5c1607733e9c651861944438d0b36cef247a\nTAG = f9af9a7ebecddf168d04f52218763aa7\n\nKEY = aa3f42ae78356f6529dc4eafbf3dd7aabfa6921188627e6b31f39fc4930b2c7f5f13cfea36e47000a59897a2aafde1ae53590a913dc90434d0a18bf1c39f15ee\nSEQUENCE_NUMBER = 62\nIN = 000000300b6162636465666768696a6b6c6d6e6f707172737475767778797a414243444546303132330000000000000000000000\nCT = 54a9962b5f227c41bdcd901279f2db09e91bf4f1320ae053f6b2625abdc06f12774d759bc1998d42799ef5656f964502e9509dbf\nTAG = 65b3b25f3f1bef915414b8348b2c8d5b\n\nKEY = e8fca7c957865ae62032c6de787488afb071a691cadf0a8c8d40562cbf80b6513c791a96791f001a2543930998816ba9b44413afe49cbd1695dadee2aec06965\nSEQUENCE_NUMBER = 158\nIN = 000000300a6162636465666768696a6b6c6d6e6f707172737475767778797a414243444546303132333400000000000000000000\nCT = ce31226c64cc9f72745d09df797884651a5946842f47a7ecafea736bf458f52bed38450a8f8521c279fa00eace3af900d68d56b7\nTAG = 3762da294869a8b6b2300d0f19527c42\n\nKEY = b21cd69cb3c867e3ce049c7f2584ad26d021ca0f2e94552425f264c442ab6276f2f86509da3bd7e17c5112275d6371cd2a60f490d296db84a6f79608497bfe1a\nSEQUENCE_NUMBER = 125\nIN = 00000030096162636465666768696a6b6c6d6e6f707172737475767778797a414243444546303132333435000000000000000000\nCT = fb882b59236f5d4f52b6f11b16b60b1c309d0a2eed260475703aa55baa04ac050e8ef46c25cfdc618381e0ec5babddb3bac43beb\nTAG = 9249fec7f5c071a24a896c4c004c6e86\n\nKEY = 542f6b64b56093ac155c4302174c1dbc69b28b5380297a05b66d2b4812e78c1f8bf504545b80d18e3dacb49d1dac9c3d2a02368b703365a517e4aadbf6f8d670\nSEQUENCE_NUMBER = 99\nIN = 00000030086162636465666768696a6b6c6d6e6f707172737475767778797a414243444546303132333435360000000000000000\nCT = 779ddcecbd4aa16a9e6f2cbd23bd7dd03f4bdff66a5eac48172b9d5973f5cbc822ce9ed5ac09410297538265c9ffa3b44255ab84\nTAG = 62a287ea3a6352f654eb126fd982cdf5\n\nKEY = 12d33230a04520cdd8370e10a82ac97c66a543db2f170b8fbd5651b9d8c340f9e4f82621e365a37fd410e746c652961fad19f262a249d1bd4855d70206fed407\nSEQUENCE_NUMBER = 237\nIN = 00000030076162636465666768696a6b6c6d6e6f707172737475767778797a414243444546303132333435363700000000000000\nCT = ca9d827499866f9942bee540624aba657afe3776d80da0505a15dd9ddca46eabb5c8383039a485f418049135e24e4ca484604f0f\nTAG = 5155e0ae129d8855d7b7c0ac56c547b6\n\nKEY = 9221b183ce2915a6b6e5d34e1e5cc0299f61a1e757e6e51dadf93bfac086a49bd8507916761b3f69cb3923f920885400256e6d356fc13878175d549492775c62\nSEQUENCE_NUMBER = 138\nIN = 00000030066162636465666768696a6b6c6d6e6f707172737475767778797a414243444546303132333435363738000000000000\nCT = 0199593a687e852219b18a1325bc32b4e697e33888b56687f013e8b0b487215583e8cf6951d84c8559f7c53a753d8f9c89e19529\nTAG = 9f5032a30e40cc2da4993976af9954b6\n\nKEY = f3237fb44613c2a6a1db060a3fd25118fff04db48d4d02088e33ca760e030554a8a762c6054c527ff3770ed155ce28dd5cb74e8ea45865f45f1c483817ee6ec5\nSEQUENCE_NUMBER = 187\nIN = 00000030056162636465666768696a6b6c6d6e6f707172737475767778797a414243444546303132333435363738390000000000\nCT = 5b15b628f774cdcbfb83b4ee6448139e1efe320c108a42be0526c33b7cf2b29f44e0cc0258126acf1e2f243a850c843361bd20eb\nTAG = f99defa15dcabe76dbf13c2f643694d9\n\nKEY = 7497bd5af9e8e9115533233d4f2fec5ae687473504b172a2da54eefefbf063860e2af83a1fa6a7ccbb02c49cef7d5c063b2bbc807c51f9f605cdea2678bf8478\nSEQUENCE_NUMBER = 218\nIN = 00000030046162636465666768696a6b6c6d6e6f707172737475767778797a414243444546303132333435363738396100000000\nCT = a6148988572c42545bff1c45aa3a4340492e004b81cbbf1897ff876d8306f211edaddf60fd97b539261527080b9afa4a14282043\nTAG = f507d8d51b57f41afb9c69780251b20f\n\nKEY = 8bca240f2520e87d0211bae810e04c2e69ca38d1dd44213e7277f6c9dfa15aa585520a4f288a30aef91a97a0c02caec7cc0fc2dba66162406cadf65e85d8f3af\nSEQUENCE_NUMBER = 59\nIN = 000000380b6162636465666768696a6b6c6d6e6f707172737475767778797a4142434445463031323334353637383961620000000000000000000000\nCT = 270fea0aa9e530a49aff4acda9d5c1954c3153f2184ee80cf80f959bf1146c0b66e38754733304194e297712a6174fc6344f4448bc3dbd2a88266d71\nTAG = bed23e779e7e238854be5f62fe751780\n\nKEY = 843c5d6c6d26e92c34391bd5b7c89cd612d15a88ed667f59040dcb1afe0f736b7357017d9b82f9b63c8e01bc6d9b842b9a69241c5b3c063cb695978c5f33af32\nSEQUENCE_NUMBER = 156\nIN = 000000380a6162636465666768696a6b6c6d6e6f707172737475767778797a4142434445463031323334353637383961626300000000000000000000\nCT = f29ec1fb4e72c9c261bee5855ba5e1c6e2a63670f891cfd175065e6674494870b7a1a5944f328407c559a0ce7f318630729708e7cd42714a4fae2910\nTAG = 8c88ab81fbc1009d9714d8e111c5b9ac\n\nKEY = 6c7841f1605b3944ad68ec2eba5f0d57882b7dd004a9c788d6134b56b0704a74e131eb4943e0a61b0fa8a82236901576a0699e83c803f95a767cbef53848baac\nSEQUENCE_NUMBER = 0\nIN = 00000038096162636465666768696a6b6c6d6e6f707172737475767778797a4142434445463031323334353637383961626364000000000000000000\nCT = b1d5d1e5d77fb49ac824463235901289e1658ac30f801ef96bfca359473f00af65ec2cdc5184896bcd2234aa7064e468b728d91aa30ead75c0af5bbc\nTAG = 0d59f94c58537d96078ff4e6d5f08794\n"), { section, testCase ->
            check(section == "")
            val keyBytes =
                run {
                    val asVec = testCase.consumeBytes("KEY")
                    var asArray = UByteArray((KEY_LEN).toInt()) { 0u.toUByte() }
                    run {
                        val dstTmp3 = asArray
                        val srcTmp3 = asVec
                        for (idxTmp3 in srcTmp3.indices) dstTmp3[idxTmp3] = srcTmp3[idxTmp3]
                    }
                    asArray
                }
            val sequenceNum: UInt = testCase.consumeUsize("SEQUENCE_NUMBER").tryInto().unwrap()
            val plaintext = testCase.consumeBytes("IN")
            val ct = testCase.consumeBytes("CT")
            val expectedTag = testCase.consumeBytes("TAG")
            var tag = UByteArray((TAG_LEN).toInt()) { 0u.toUByte() }
            var sInOut = plaintext.clone()
            val sKey = SealingKey.new(keyBytes)
            sKey.sealInPlace(sequenceNum, sInOut, tag)
            check(ct == sInOut)
            check(expectedTag == tag)
            val oKey = OpeningKey.new(keyBytes)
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
        compileTimeAssertSend<Aad<List<UByte>>>()
        compileTimeAssertSync<Aad<List<UByte>>>()
        compileTimeAssertCopy<Aad<List<UByte>>>()
        compileTimeAssertEq<Aad<Vec<UByte, Global>>>()
        // `!Copy`
        val aad123 = Aad.from(Vec.from(listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte()), PrimitiveLayouts.U8))
        // `!Copy`
        check(aad123 == aad123.clone())
        // Cover `Clone` and `PartialEq`
        check((RustAllocString.from("${Aad.from(listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte()))}")).asStr() == "Aad([1, 2, 3])")
    }

    @kotlin.test.Test
    public fun testNonceTraits() {
        compileTimeAssertSend<Nonce>()
        compileTimeAssertSync<Nonce>()
    }

    @kotlin.test.Test
    public fun testTagTraits() {
        compileTimeAssertSend<Tag>()
        compileTimeAssertSync<Tag>()
        compileTimeAssertCopy<Tag>()
        compileTimeAssertClone<Tag>()
        val tag = Tag.from(UByteArray(16) { 4u.toUByte() })
        val tag2 = tag
        // Cover `Copy`
        check(tag.asRef() == tag.clone().asRef())
        // Cover `Clone`
    }

    @kotlin.test.Test
    public fun testAeadKeyTraitsAll() {
        testAeadKeyTraits<OpeningKey<OneNonceSequence>>()
        testAeadKeyTraits<SealingKey<OneNonceSequence>>()
        testAeadKeyTraits<LessSafeKey>()
    }

    @kotlin.test.Test
    public fun testAeadKeyDebug() {
        val keyBytes = List(32) { 0u.toUByte() }
        val nonce = List((NONCE_LEN).toInt()) { 0 }
        val key = UnboundKey.new(AES_256_GCM, keyBytes).unwrap()
        check("UnboundKey { algorithm: AES_256_GCM }" == (RustAllocString.from("$key")).asStr())
        val sealingKey: SealingKey<OneNonceSequence> = makeKey(AES_256_GCM, keyBytes, Nonce.tryAssumeUniqueForKey(nonce).unwrap(), { wArg0, wArg1 -> SealingKey.new(wArg0, wArg1) })
        check("SealingKey { algorithm: AES_256_GCM }" == (RustAllocString.from("$sealingKey")).asStr())
        val openingKey: OpeningKey<OneNonceSequence> = makeKey(AES_256_GCM, keyBytes, Nonce.tryAssumeUniqueForKey(nonce).unwrap(), { wArg0, wArg1 -> OpeningKey.new(wArg0, wArg1) })
        check("OpeningKey { algorithm: AES_256_GCM }" == (RustAllocString.from("$openingKey")).asStr())
        val key1: LessSafeKey = makeLessSafeKey(AES_256_GCM, keyBytes)
        check("LessSafeKey { algorithm: AES_256_GCM }" == (RustAllocString.from("$key1")).asStr())
    }

    @kotlin.test.Test
    public fun testAeadLesssafekeyCloneAes128Gcm() {
        testAeadLesssafekeyCloneForAlgorithm(AES_128_GCM)
    }

    @kotlin.test.Test
    public fun testAeadLesssafekeyCloneAes256Gcm() {
        testAeadLesssafekeyCloneForAlgorithm(AES_256_GCM)
    }

    @kotlin.test.Test
    public fun testAeadLesssafekeyCloneChacha20Poly1305() {
        testAeadLesssafekeyCloneForAlgorithm(CHACHA20_POLY1305)
    }
}

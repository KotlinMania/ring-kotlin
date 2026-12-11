// port-lint: tests tests/ecdsa_tests.rs
package io.github.kotlinmania.ring.ecdsatests

import io.github.kotlinmania.ring.testFile
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.result.Result
import kotlin.io.encoding.Base64

public class EcdsaTestsTests {
    // ECDSA *signing* tests are in src/ec/ecdsa/signing.rs.
    @kotlin.test.Test
    public fun ecdsaFromPkcs8Test() {
        val rng = rand.SystemRandom.new()
        test.run(testFile("ecdsa_from_pkcs8_tests.txt"), { section, testCase ->
            check(section == "")
            val curveName = testCase.consumeString("Curve")
            val (thisFixed, thisAsn1, otherFixed, otherAsn1) =
                when (curveName) {
                    "P-256" -> Pair(Pair(signature.ECDSA_P256_SHA256_FIXED_SIGNING, signature.ECDSA_P256_SHA256_ASN1_SIGNING), Pair(signature.ECDSA_P384_SHA384_FIXED_SIGNING, signature.ECDSA_P384_SHA384_ASN1_SIGNING))
                    "P-384" -> Pair(Pair(signature.ECDSA_P384_SHA384_FIXED_SIGNING, signature.ECDSA_P384_SHA384_ASN1_SIGNING), Pair(signature.ECDSA_P256_SHA256_FIXED_SIGNING, signature.ECDSA_P256_SHA256_ASN1_SIGNING))
                    else -> error("unreachable")
                }
            val input = testCase.consumeBytes("Input")
            val error = testCase.consumeOptionalString("Error")
            run {
                val matchVal = Pair(signature.EcdsaKeyPair.fromPkcs8(thisFixed, input, rng), error.clone())
                when {
                    matchVal.first is Result.Ok && matchVal.second == null -> Unit
                    matchVal.first is Result.Err && matchVal.second == null -> {
                        val e = matchVal.first.errValue()
                        error("Failed with error \"$e\", but expected to succeed")
                    }
                    matchVal.first is Result.Ok && matchVal.second != null -> {
                        val e1 = matchVal.second!!
                        error("Succeeded, but expected error \"$e1\"")
                    }
                    else -> {
                        val actual = matchVal.first.errValue()
                        val expected = matchVal.second!!
                        check(RustAllocString.from("$actual") == expected)
                    }
                }
            }
            run {
                val matchVal1 = Pair(signature.EcdsaKeyPair.fromPkcs8(thisAsn1, input, rng), error)
                when {
                    matchVal1.first is Result.Ok && matchVal1.second == null -> Unit
                    matchVal1.first is Result.Err && matchVal1.second == null -> {
                        val e2 = matchVal1.first.errValue()
                        error("Failed with error \"$e2\", but expected to succeed")
                    }
                    matchVal1.first is Result.Ok && matchVal1.second != null -> {
                        val e3 = matchVal1.second!!
                        error("Succeeded, but expected error \"$e3\"")
                    }
                    else -> {
                        val actual1 = matchVal1.first.errValue()
                        val expected1 = matchVal1.second!!
                        check(RustAllocString.from("$actual1") == expected1)
                    }
                }
            }
            check(signature.EcdsaKeyPair.fromPkcs8(otherFixed, input, rng).isErr())
            check(signature.EcdsaKeyPair.fromPkcs8(otherAsn1, input, rng).isErr())
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    // Verify that, at least, we generate PKCS#8 documents that we can read.
    @kotlin.test.Test
    public fun ecdsaGeneratePkcs8Test() {
        val rng = rand.SystemRandom.new()
        for (alg in listOf(
            signature.ECDSA_P256_SHA256_ASN1_SIGNING,
            signature.ECDSA_P256_SHA256_FIXED_SIGNING,
            signature.ECDSA_P384_SHA384_ASN1_SIGNING,
            signature.ECDSA_P384_SHA384_FIXED_SIGNING,
        )) {
            val pkcs8 = signature.EcdsaKeyPair.generatePkcs8(alg, rng).unwrap()
            println("")
            for (b in pkcs8.asRef()) {
                print("$b")
            }
            println("")
            println("")
            signature.EcdsaKeyPair.fromPkcs8(alg, pkcs8.asRef(), rng).unwrap()
        }
    }

    @kotlin.test.Test
    public fun signatureEcdsaVerifyAsn1Test() {
        test.run(testFile("ecdsa_verify_asn1_tests.txt"), { section, testCase ->
            check(section == "")
            val curveName = testCase.consumeString("Curve")
            val digestName = testCase.consumeString("Digest")
            val msg = testCase.consumeBytes("Msg")
            val publicKey = testCase.consumeBytes("Q")
            val sig = testCase.consumeBytes("Sig")
            val isValid = testCase.consumeString("Result") == "P (0 )"
            val alg =
                run {
                    val matchVal = Pair(curveName, digestName)
                    when {
                        matchVal.first == "P-256" && matchVal.second == "SHA256" -> signature.ECDSA_P256_SHA256_ASN1
                        matchVal.first == "P-256" && matchVal.second == "SHA384" -> signature.ECDSA_P256_SHA384_ASN1
                        matchVal.first == "P-384" && matchVal.second == "SHA256" -> signature.ECDSA_P384_SHA256_ASN1
                        matchVal.first == "P-384" && matchVal.second == "SHA384" -> signature.ECDSA_P384_SHA384_ASN1
                        else -> {
                            error("Unsupported curve+digest: $curveName+$digestName")
                        }
                    }
                }
            val actualResult = signature.UnparsedPublicKey.new(alg, publicKey).verify(msg, sig)
            check(actualResult.isOk() == isValid)
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    @kotlin.test.Test
    public fun signatureEcdsaVerifyFixedTest() {
        test.run(testFile("ecdsa_verify_fixed_tests.txt"), { section, testCase ->
            check(section == "")
            val curveName = testCase.consumeString("Curve")
            val digestName = testCase.consumeString("Digest")
            val msg = testCase.consumeBytes("Msg")
            val publicKey = testCase.consumeBytes("Q")
            val sig = testCase.consumeBytes("Sig")
            val expectedResult = testCase.consumeString("Result")
            val alg =
                run {
                    val matchVal = Pair(curveName, digestName)
                    when {
                        matchVal.first == "P-256" && matchVal.second == "SHA256" -> signature.ECDSA_P256_SHA256_FIXED
                        matchVal.first == "P-384" && matchVal.second == "SHA384" -> signature.ECDSA_P384_SHA384_FIXED
                        else -> {
                            error("Unsupported curve+digest: $curveName+$digestName")
                        }
                    }
                }
            val isValid = expectedResult == "P (0 )"
            val actualResult = signature.UnparsedPublicKey.new(alg, publicKey).verify(msg, sig)
            check(actualResult.isOk() == isValid)
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    @kotlin.test.Test
    public fun ecdsaTestPublicKeyCoverage() {
        val PRIVATE_KEY: List<UByte> = Base64.decode("MIGHAgEAMBMGByqGSM49AgEGCCqGSM49AwEHBG0wawIBAQQgV4Mpv/BXv0jIS5/EYpQMV7tQnnfkQyKNvWJwVKH84oOhRANCAAT8EWaYo+MjZVDEye+pvU0GGWAqZdKTDpFQqzPoTbyD+KamuZM/NatZJF5bWnr13KdrM8vnru5ZgbPKNQvr9S7N").map { it.toUByte() }
        val PUBLIC_KEY: List<UByte> = Base64.decode("BPwRZpij4yNlUMTJ76m9TQYZYCpl0pMOkVCrM+hNvIP4pqa5kz81q1kkXltaevXcp2szy+eu7lmBs8o1C+v1Ls0=").map { it.toUByte() }
        val PUBLIC_KEY_DEBUG: String = "PublicKey(\"04fc116698a3e3236550c4c9efa9bd4d0619602a65d2930e9150ab33e84dbc83f8a6a6b9933f35ab59245e5b5a7af5dca76b33cbe7aeee5981b3ca350bebf52ecd\")"
        val rng = rand.SystemRandom.new()
        val keyPair = signature.EcdsaKeyPair.fromPkcs8(signature.ECDSA_P256_SHA256_FIXED_SIGNING, PRIVATE_KEY, rng).unwrap()
        // Test `AsRef<[UByte]>`
        check(keyPair.publicKey().asRef() == PUBLIC_KEY)
        // Test `Clone`.
        run<PublicKey> { keyPair.publicKey().clone() }
        // Test `Copy`.
        run<PublicKey> { keyPair.publicKey() }
        // Test `Debug`.
        check(PUBLIC_KEY_DEBUG == RustAllocString.from("${keyPair.publicKey()}"))
        check(RustAllocString.from("EcdsaKeyPair { public_key: ${keyPair.publicKey()} }") == RustAllocString.from("$keyPair"))
    }

    // This test is not a known-answer test, though it re-uses the known-answer
    // test vectors. Because the nonce is randomized, the signature will be
    // different each time. Because of that, here we simply verify that the
    // signature verifies correctly. The known-answer tests themselves are in
    // ecsda/signing.rs.
    @kotlin.test.Test
    public fun signatureEcdsaSignFixedSignAndVerifyTest() {
        val rng = rand.SystemRandom.new()
        test.run(testFile("../src/ec/suite_b/ecdsa/ecdsa_sign_fixed_tests.txt"), { section, testCase ->
            check(section == "")
            val curveName = testCase.consumeString("Curve")
            val digestName = testCase.consumeString("Digest")
            val msg = testCase.consumeBytes("Msg")
            val d = testCase.consumeBytes("d")
            val q = testCase.consumeBytes("Q")
            testCase.consumeBytes("k")
            testCase.consumeBytes("Sig")
            val (signingAlg, verificationAlg) =
                run {
                    val matchVal = Pair(curveName, digestName)
                    when {
                        matchVal.first == "P-256" && matchVal.second == "SHA256" -> Pair(signature.ECDSA_P256_SHA256_FIXED_SIGNING, signature.ECDSA_P256_SHA256_FIXED)
                        matchVal.first == "P-384" && matchVal.second == "SHA384" -> Pair(signature.ECDSA_P384_SHA384_FIXED_SIGNING, signature.ECDSA_P384_SHA384_FIXED)
                        else -> {
                            error("Unsupported curve+digest: $curveName+$digestName")
                        }
                    }
                }
            val privateKey = signature.EcdsaKeyPair.fromPrivateKeyAndPublicKey(signingAlg, d, q, rng).unwrap()
            val signature = privateKey.sign(rng, msg).unwrap()
            val publicKey = signature.UnparsedPublicKey.new(verificationAlg, q)
            check((publicKey.verify(msg, signature.asRef())).rustEquals(Result.Ok<Unit, Any?>(Unit)))
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    // This test is not a known-answer test, though it re-uses the known-answer
    // test vectors. Because the nonce is randomized, the signature will be
    // different each time. Because of that, here we simply verify that the
    // signature verifies correctly. The known-answer tests themselves are in
    // ecsda/signing.rs.
    @kotlin.test.Test
    public fun signatureEcdsaSignAsn1Test() {
        val rng = rand.SystemRandom.new()
        test.run(testFile("../src/ec/suite_b/ecdsa/ecdsa_sign_asn1_tests.txt"), { section, testCase ->
            check(section == "")
            val curveName = testCase.consumeString("Curve")
            val digestName = testCase.consumeString("Digest")
            val msg = testCase.consumeBytes("Msg")
            val d = testCase.consumeBytes("d")
            val q = testCase.consumeBytes("Q")
            testCase.consumeBytes("k")
            testCase.consumeBytes("Sig")
            val (signingAlg, verificationAlg) =
                run {
                    val matchVal = Pair(curveName, digestName)
                    when {
                        matchVal.first == "P-256" && matchVal.second == "SHA256" -> Pair(signature.ECDSA_P256_SHA256_ASN1_SIGNING, signature.ECDSA_P256_SHA256_ASN1)
                        matchVal.first == "P-384" && matchVal.second == "SHA384" -> Pair(signature.ECDSA_P384_SHA384_ASN1_SIGNING, signature.ECDSA_P384_SHA384_ASN1)
                        else -> {
                            error("Unsupported curve+digest: $curveName+$digestName")
                        }
                    }
                }
            val privateKey = signature.EcdsaKeyPair.fromPrivateKeyAndPublicKey(signingAlg, d, q, rng).unwrap()
            val signature = privateKey.sign(rng, msg).unwrap()
            val publicKey = signature.UnparsedPublicKey.new(verificationAlg, q)
            check((publicKey.verify(msg, signature.asRef())).rustEquals(Result.Ok<Unit, Any?>(Unit)))
            Result.Ok<Unit, Any?>(Unit)
        })
    }
}

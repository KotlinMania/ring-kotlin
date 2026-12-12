// port-lint: tests ec/suite_b/ecdsa/signing.rs
package io.github.kotlinmania.ring.ec.suiteb.ecdsa.signing

import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.rand.SystemRandom
import io.github.kotlinmania.ring.testutil.FixedSliceRandom
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.ring.testutil.testVectorFile
import io.github.kotlinmania.rustlang.core.result.Result

// ECDSA Signatures using the P-256 and P-384 curves.

public class SigningInlineTests {
    @kotlin.test.Test
    public fun signatureEcdsaSignFixedTest() {
        val rng = SystemRandom.new()
        run(testVectorFile("ecdsa_sign_fixed_tests.txt"), { section: String, testCase: TestCase ->
            check(section == "")
            val curveName = testCase.consumeString("Curve")
            val digestName = testCase.consumeString("Digest")
            val msg = testCase.consumeBytes("Msg")
            val d = testCase.consumeBytes("d")
            val q = testCase.consumeBytes("Q")
            val k = testCase.consumeBytes("k")
            val expectedResult = testCase.consumeBytes("Sig")
            val alg =
                run {
                    val matchVal = Pair(curveName, digestName)
                    when {
                        matchVal.first == "P-256" && matchVal.second == "SHA256" -> ECDSA_P256_SHA256_FIXED_SIGNING
                        matchVal.first == "P-384" && matchVal.second == "SHA384" -> ECDSA_P384_SHA384_FIXED_SIGNING
                        else -> {
                            error("Unsupported curve+digest: $curveName+$digestName")
                        }
                    }
                }
            val privateKey = EcdsaKeyPair.fromPrivateKeyAndPublicKey(alg, d.asSlice(), q.asSlice(), rng).unwrap()
            val rng1 =
                io.github.kotlinmania.ring.deprecatedtest
                    .FixedSliceRandom(bytes = k)
            val actualResult = privateKey.signWithFixedNonceDuringTest(rng1, msg.asSlice()).unwrap()
            check(actualResult.asRef() == (expectedResult).asSlice())
            Result.Ok<Unit, Unspecified>(Unit)
        })
    }

    @kotlin.test.Test
    public fun signatureEcdsaSignAsn1Test() {
        val rng = SystemRandom.new()
        run(testVectorFile("ecdsa_sign_asn1_tests.txt"), { section: String, testCase: TestCase ->
            check(section == "")
            val curveName = testCase.consumeString("Curve")
            val digestName = testCase.consumeString("Digest")
            val msg = testCase.consumeBytes("Msg")
            val d = testCase.consumeBytes("d")
            val q = testCase.consumeBytes("Q")
            val k = testCase.consumeBytes("k")
            val expectedResult = testCase.consumeBytes("Sig")
            val alg =
                run {
                    val matchVal = Pair(curveName, digestName)
                    when {
                        matchVal.first == "P-256" && matchVal.second == "SHA256" -> ECDSA_P256_SHA256_ASN1_SIGNING
                        matchVal.first == "P-384" && matchVal.second == "SHA384" -> ECDSA_P384_SHA384_ASN1_SIGNING
                        else -> {
                            error("Unsupported curve+digest: $curveName+$digestName")
                        }
                    }
                }
            val privateKey = EcdsaKeyPair.fromPrivateKeyAndPublicKey(alg, d.asSlice(), q.asSlice(), rng).unwrap()
            val rng1 =
                io.github.kotlinmania.ring.deprecatedtest
                    .FixedSliceRandom(bytes = k)
            val actualResult = privateKey.signWithFixedNonceDuringTest(rng1, msg.asSlice()).unwrap()
            check(actualResult.asRef() == (expectedResult).asSlice())
            Result.Ok<Unit, Unspecified>(Unit)
        })
    }
}

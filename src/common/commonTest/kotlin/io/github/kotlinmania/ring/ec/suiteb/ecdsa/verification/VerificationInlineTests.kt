// port-lint: tests ec/suite_b/ecdsa/verification.rs
package io.github.kotlinmania.ring.ec.suiteb.ecdsa.verification

import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.ec.suiteb.ecdsa.digestscalar.digestBytesScalar
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.ring.testutil.testVectorFile
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.alloc.vec.new
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input

// ECDSA Signatures using the P-256 and P-384 curves.

public class VerificationInlineTests {
    @kotlin.test.Test
    public fun testDigestBasedTestVectors() {
        val cpu = features()
        run(testVectorFile("../../../../crypto/fipsmodule/ecdsa/ecdsa_verify_tests.txt"), { section: String, testCase: TestCase ->
            check(section == "")
            val curveName = testCase.consumeString("Curve")
            val publicKey1 =
                run {
                    val publicKey = Vec.from(listOf(0x04))
                    publicKey.extend(testCase.consumeBytes("X"))
                    publicKey.extend(testCase.consumeBytes("Y"))
                    publicKey
                }
            val digest = testCase.consumeBytes("Digest")
            val sig1 =
                run {
                    val sig = Vec.new()
                    sig.extend(testCase.consumeBytes("R"))
                    sig.extend(testCase.consumeBytes("S"))
                    sig
                }
            val invalid = testCase.consumeOptionalString("Invalid")
            val alg =
                when (curveName) {
                    "P-256" -> ECDSA_P256_SHA256_FIXED
                    "P-384" -> ECDSA_P384_SHA384_FIXED
                    else -> {
                        error("Unsupported curve: $curveName")
                    }
                }
            val n = alg.ops.scalarOps.scalarModulus(cpu)
            val digest1 = digestBytesScalar(n, (digest).asSlice())
            val actualResult = alg.verifyDigest(Input.from(publicKey1), digest1, Input.from(sig1))
            check(actualResult.isOk() == invalid == null)
            Result.Ok<Unit, Unspecified>(Unit)
        })
    }
}

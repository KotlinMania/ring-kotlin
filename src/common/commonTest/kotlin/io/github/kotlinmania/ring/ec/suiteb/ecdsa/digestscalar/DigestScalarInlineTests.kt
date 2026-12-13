// port-lint: tests ec/suite_b/ecdsa/digest_scalar.rs
package io.github.kotlinmania.ring.ec.suiteb.ecdsa.digestscalar

import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.digest.SHA256
import io.github.kotlinmania.ring.digest.SHA384
import io.github.kotlinmania.ring.ec.suiteb.curve.P256
import io.github.kotlinmania.ring.ec.suiteb.curve.P384
import io.github.kotlinmania.ring.ec.suiteb.ops.Modulus
import io.github.kotlinmania.ring.ec.suiteb.ops.Scalar
import io.github.kotlinmania.ring.ec.suiteb.ops.scalarParseBigEndianVariable
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.limb.AllowZero
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.ring.testutil.testVectorFile
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
import io.github.kotlinmania.untrusted.input.Input

// ECDSA Signatures using the P-256 and P-384 curves.

public fun digestBytesScalar(n: Modulus<N>, digest: List<UByte>): Scalar = digestScalar(n, digest)

public class DigestScalarInlineTests {
    @kotlin.test.Test
    public fun test() {
        val cpu = features()
        run(testVectorFile("ecdsa_digest_scalar_tests.txt"), { section: String, testCase: TestCase ->
            check(section == "")
            val curveName = testCase.consumeString("Curve")
            val digestName = testCase.consumeString("Digest")
            val input = testCase.consumeBytes("Input")
            val output = testCase.consumeBytes("Output")
            val (ops, digestAlg) =
                run {
                    val matchVal = Pair(curveName, digestName)
                    when {
                        matchVal.first == "P-256" && matchVal.second == "SHA256" -> Pair(P256.PUBLIC_SCALAR_OPS, SHA256)
                        matchVal.first == "P-256" && matchVal.second == "SHA384" -> Pair(P256.PUBLIC_SCALAR_OPS, SHA384)
                        matchVal.first == "P-384" && matchVal.second == "SHA256" -> Pair(P384.PUBLIC_SCALAR_OPS, SHA256)
                        matchVal.first == "P-384" && matchVal.second == "SHA384" -> Pair(P384.PUBLIC_SCALAR_OPS, SHA384)
                        else -> {
                            error("Unsupported curve+digest: $curveName+$digestName")
                        }
                    }
                }
            val n = ops.scalarOps.scalarModulus(cpu)
            check(input.len() == digestAlg.outputLen())
            check(output.len() == ops.scalarOps.scalarBytesLen())
            check(output.len() == n.bytesLen())
            val expected = scalarParseBigEndianVariable(n, AllowZero.Yes, Input.from(output.asSlice())).unwrap()
            val actual = digestBytesScalar(n, input.asSlice())
            check(ops.scalarOps.leakLimbs(actual) == ops.scalarOps.leakLimbs(expected))
            Result.Ok<Unit, Unspecified>(Unit)
        })
    }
}

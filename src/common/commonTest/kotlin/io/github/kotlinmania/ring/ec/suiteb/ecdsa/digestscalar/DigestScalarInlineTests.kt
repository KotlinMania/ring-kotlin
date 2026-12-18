// port-lint: tests ec/suite_b/ecdsa/digest_scalar.rs
package io.github.kotlinmania.ring.ec.suiteb.ecdsa.digestscalar

import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.digest.SHA256
import io.github.kotlinmania.ring.digest.SHA384
import io.github.kotlinmania.ring.ec.suiteb.ops.Modulus
import io.github.kotlinmania.ring.ec.suiteb.ops.N
import io.github.kotlinmania.ring.ec.suiteb.ops.Scalar
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.PUBLIC_SCALAR_OPS
import io.github.kotlinmania.ring.ec.suiteb.ops.scalarParseBigEndianVariable
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.limb.AllowZero
import io.github.kotlinmania.ring.testutil.File
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

// ECDSA Signatures using the P-256 and P-384 curves.

public fun digestBytesScalar(n: Modulus<N>, digest: List<UByte>): Scalar<Unencoded> = digestScalarInner(n, digest)

public class DigestScalarInlineTests {
    @kotlin.test.Test
    public fun test() {
        val cpu = features()
        run(File(fileName = "ecdsa_digest_scalar_tests.txt", contents = "# Test vectors for the conversion of digest values to scalars.\n\n# Minimum Digest Values.\n\nCurve = P-256\nDigest = SHA256\nInput = 0000000000000000000000000000000000000000000000000000000000000000\nOutput = 0000000000000000000000000000000000000000000000000000000000000000\n\nCurve = P-256\nDigest = SHA384\nInput = 000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000\nOutput = 0000000000000000000000000000000000000000000000000000000000000000\n\nCurve = P-384\nDigest = SHA256\nInput = 0000000000000000000000000000000000000000000000000000000000000000\nOutput = 000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000\n\nCurve = P-384\nDigest = SHA384\nInput = 000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000\nOutput = 000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000\n\n# The truncated digest value is equal to n - 1 (not possible when digest is\n# shorter than the curve's scalars).\n\nCurve = P-256\nDigest = SHA256\nInput = FFFFFFFF00000000FFFFFFFFFFFFFFFFBCE6FAADA7179E84F3B9CAC2FC632550\nOutput = FFFFFFFF00000000FFFFFFFFFFFFFFFFBCE6FAADA7179E84F3B9CAC2FC632550\n\nCurve = P-256\nDigest = SHA384\nInput = FFFFFFFF00000000FFFFFFFFFFFFFFFFBCE6FAADA7179E84F3B9CAC2FC63255000000000000000000000000000000000\nOutput = FFFFFFFF00000000FFFFFFFFFFFFFFFFBCE6FAADA7179E84F3B9CAC2FC632550\n\nCurve = P-384\nDigest = SHA384\nInput = FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFC7634D81F4372DDF581A0DB248B0A77AECEC196ACCC52972\nOutput = FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFC7634D81F4372DDF581A0DB248B0A77AECEC196ACCC52972\n\n# The truncated digest value is equal to n (not possible when digest is shorter\n# than the curve's scalars).\n\nCurve = P-256\nDigest = SHA256\nInput = FFFFFFFF00000000FFFFFFFFFFFFFFFFBCE6FAADA7179E84F3B9CAC2FC632551\nOutput = 0000000000000000000000000000000000000000000000000000000000000000\n\nCurve = P-256\nDigest = SHA384\nInput = FFFFFFFF00000000FFFFFFFFFFFFFFFFBCE6FAADA7179E84F3B9CAC2FC63255100000000000000000000000000000000\nOutput = 0000000000000000000000000000000000000000000000000000000000000000\n\nCurve = P-384\nDigest = SHA384\nInput = FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFC7634D81F4372DDF581A0DB248B0A77AECEC196ACCC52973\nOutput = 000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000\n\n\n# Maximum digest values.\n\nCurve = P-256\nDigest = SHA256\nInput = FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF\nOutput = 00000000FFFFFFFF00000000000000004319055258E8617B0C46353D039CDAAE\n\nCurve = P-256\nDigest = SHA384\nInput = FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF\nOutput = 00000000FFFFFFFF00000000000000004319055258E8617B0C46353D039CDAAE\n\nCurve = P-384\nDigest = SHA256\nInput = FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF\nOutput = 00000000000000000000000000000000FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF\n\nCurve = P-384\nDigest = SHA384\nInput = FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF\nOutput = 000000000000000000000000000000000000000000000000389CB27E0BC8D220A7E5F24DB74F58851313E695333AD68C\n"), { section: String, testCase: TestCase ->
            check(section == "")
            val curveName = testCase.consumeString("Curve")
            val digestName = testCase.consumeString("Digest")
            val input = testCase.consumeBytes("Input")
            val output = testCase.consumeBytes("Output")
            val (ops, digestAlg) =
                run {
                    val matchVal = Pair(curveName.asStr(), digestName.asStr())
                    when {
                        matchVal.first == "P-256" && matchVal.second == "SHA256" -> Pair(PUBLIC_SCALAR_OPS, SHA256)
                        matchVal.first == "P-256" && matchVal.second == "SHA384" -> Pair(PUBLIC_SCALAR_OPS, SHA384)
                        matchVal.first == "P-384" && matchVal.second == "SHA256" -> Pair(io.github.kotlinmania.ring.ec.suiteb.ops.p384.PUBLIC_SCALAR_OPS, SHA256)
                        matchVal.first == "P-384" && matchVal.second == "SHA384" -> Pair(io.github.kotlinmania.ring.ec.suiteb.ops.p384.PUBLIC_SCALAR_OPS, SHA384)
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
            RustResult.Ok<Unit, Unspecified>(Unit)
        })
    }
}

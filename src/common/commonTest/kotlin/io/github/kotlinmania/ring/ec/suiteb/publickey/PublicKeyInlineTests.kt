// port-lint: tests ec/suite_b/public_key.rs
package io.github.kotlinmania.ring.ec.suiteb.publickey

import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.ec.suiteb.curve.P256
import io.github.kotlinmania.ring.ec.suiteb.curve.P384
import io.github.kotlinmania.ring.ec.suiteb.ops.PublicKeyOps
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.ring.testutil.testVectorFile
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input

// Functionality shared by operations on public keys (ECDSA verification and
// ECDH agreement).

internal fun publicKeyOpsFromCurveName(curveName: String): PublicKeyOps =
    if (curveName == "P-256") {
        P256.PUBLIC_KEY_OPS
    } else if (curveName == "P-384") {
        P384.PUBLIC_KEY_OPS
    } else {
        error("Unsupported curve: $curveName")
    }

public class PublicKeyInlineTests {
    @kotlin.test.Test
    public fun parseUncompressedPointTest() {
        val cpu = features()
        run(testVectorFile("suite_b_public_key_tests.txt"), { section: String, testCase: TestCase ->
            check(section == "")
            val curveName = testCase.consumeString("Curve")
            val publicKey = testCase.consumeBytes("Q")
            val publicKey1 = Input.from(publicKey.asSlice())
            val isValid = testCase.consumeString("Result") == "P"
            val curveOps = publicKeyOpsFromCurveName(curveName)
            val q = curveOps.common.elemModulus(cpu)
            val result = parseUncompressedPoint(curveOps, q, publicKey1)
            check(isValid == result.isOk())
            Result.Ok<Unit, Unspecified>(Unit)
        })
    }
}

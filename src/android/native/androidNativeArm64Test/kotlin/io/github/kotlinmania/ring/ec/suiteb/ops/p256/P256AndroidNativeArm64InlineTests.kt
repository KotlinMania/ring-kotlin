// port-lint: tests ec/suite_b/ops/p256.rs
package io.github.kotlinmania.ring.ec.suiteb.ops.p256

import io.github.kotlinmania.ring.ec.suiteb.tests.pointMulBaseTests
import io.github.kotlinmania.ring.testutil.testVectorFile

public class P256AndroidNativeArm64InlineTests {
    @kotlin.test.Test
    public fun p256PointMulBaseVartimeTest() {
        pointMulBaseTests(PRIVATE_KEY_OPS, ::pointMulBaseVartime, testVectorFile("p256_point_mul_base_tests.txt"))
    }
}

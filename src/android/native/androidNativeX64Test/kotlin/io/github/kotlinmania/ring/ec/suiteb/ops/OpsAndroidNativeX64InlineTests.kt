// port-lint: tests ec/suite_b/ops.rs
package io.github.kotlinmania.ring.ec.suiteb.ops

import io.github.kotlinmania.ring.ec.suiteb.ops.p256.COMMON_OPS
import io.github.kotlinmania.ring.testutil.testVectorFile
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

public fun interface FnCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr)
}

public class OpsAndroidNativeX64InlineTests {
    // There is no `ecpNistz256Neg` on other targets.
    @kotlin.test.Test
    public fun p256ElemNegTest() {
        fun ecpNistz256Neg(r: MutPtr, a: ConstPtr) = p256ElemNegTestExternEcpNistz256Neg(r, a)
        elemNegTest(COMMON_OPS, ::ecpNistz256Neg, testVectorFile("ops/p256_elem_neg_tests.txt"))
    }
}

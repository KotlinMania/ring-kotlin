// port-lint: tests ec/suite_b/ops.rs
package io.github.kotlinmania.ring.ec.suiteb.ops

import io.github.kotlinmania.ring.ec.suiteb.ops.p256.COMMON_OPS
import io.github.kotlinmania.ring.testutil.File
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

public class OpsAndroidNativeX64InlineTests {
    // There is no `ecpNistz256Neg` on other targets.
    @kotlin.test.Test
    public fun p256ElemNegTest() {
        fun ecpNistz256Neg(r: MutPtr, a: ConstPtr) = p256ElemNegTestExternEcpNistz256Neg(r, a)
        elemNegTest(COMMON_OPS, ::ecpNistz256Neg, File(fileName = "ops/p256_elem_neg_tests.txt", contents = "\na = 00\nb = 00\n\na = 01\nb = ffffffff00000001000000000000000000000000fffffffffffffffffffffffe\n\na = 02\nb = ffffffff00000001000000000000000000000000fffffffffffffffffffffffd\n\na = 03\nb = ffffffff00000001000000000000000000000000fffffffffffffffffffffffc\n\na = ffffffff00000001000000000000000000000000fffffffffffffffffffffffe\nb = 01\n\na = 7fffffff800000008000000000000000000000007fffffffffffffffffffffff\nb = 7fffffff80000000800000000000000000000000800000000000000000000000\n\na = 7fffffff80000000800000000000000000000000800000000000000000000000\nb = 7fffffff800000008000000000000000000000007fffffffffffffffffffffff\n\na = 8000000000000000000000000000000000000000000000000000000000000000\nb = 7fffffff00000001000000000000000000000000ffffffffffffffffffffffff\n"))
    }
}

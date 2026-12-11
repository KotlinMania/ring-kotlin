// port-lint: tests tests/error_tests.rs
package io.github.kotlinmania.ring.errortests

import io.github.kotlinmania.rustlang.core.error.Error

public class ErrorTestsTests {
    @kotlin.test.Test
    public fun errorImplStdErrorErrorTest() {
        test.compileTimeAssertStdErrorError<Unspecified>()
        test.compileTimeAssertStdErrorError<KeyRejected>()
    }
}

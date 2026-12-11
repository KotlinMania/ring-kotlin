// port-lint: tests tests/error_tests.rs
package io.github.kotlinmania.ring.tests.errortests

import io.github.kotlinmania.ring.error.keyrejected.KeyRejected
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.testutil.compileTimeAssertStdErrorError

public class ErrorTestsTests {
    @kotlin.test.Test
    public fun errorImplStdErrorErrorTest() {
        compileTimeAssertStdErrorError<Unspecified>()
        compileTimeAssertStdErrorError<KeyRejected>()
    }
}

// port-lint: tests testutil.rs
package io.github.kotlinmania.ring.testutil

import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

// Testing framework.
//
// Unlike the rest of *ring*, this testing framework uses panics pretty
// liberally. It was originally designed for internal use--it drives most of
// *ring*'s internal tests, and so it is optimized for getting *ring*'s tests
// written quickly at the expense of some usability. The documentation is
// lacking. The best way to learn it is to look at some examples. The digest
// tests are the most complicated because they use named sections. Other tests
// avoid named sections and so are easier to understand.
//
// # Examples
//
// ## Writing Tests
//
// Input files look like this:
//
// ```text
// # This is a comment.
//
// HMAC = SHA1
// Input = "My test data"
// Key = ""
// Output = 61afdecb95429ef494d61fdee15990cabf0826fc
//
// HMAC = SHA256
// Input = "Sample message for keylen<blocklen"
// Key = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F
// Output = A28CF43130EE696A98F14A37678B56BCFCBDD9E5CF69717FECF5480F0EBDF790
// ```
//
// Test cases are separated with blank lines. Note how the bytes of the `Key`
// attribute are specified as a quoted string in the first test case and as
// hex in the second test case; you can use whichever form is more convenient
// and you can mix and match within the same file. The empty sequence of bytes
// can only be represented with the quoted string form (`""`).
//
// Here's how you would consume the test data:
//
// ```ignore
// use ring.test;
//
// test.run(test.testVectorFile("hmacTests.txt"), |section, testCase| {
//     assertEq(section, ""); // This test doesn't use named sections.
//
//     let digestAlg = testCase.consumeDigestAlg("HMAC");
//     let input = testCase.consumeBytes("Input");
//     let key = testCase.consumeBytes("Key");
//     let output = testCase.consumeBytes("Output");
//
//     // Do the actual testing here
// });
// ```
//
// Note that `consumeDigestAlg` automatically maps the string "SHA1" to a
// reference to `digest.SHA1_FOR_LEGACY_USE_ONLY`, "SHA256" to
// `digest.SHA256`, etc.
//
// ## Output When a Test Fails
//
// When a test case fails, the framework automatically prints out the test
// case. If the test case failed with a panic, then the backtrace of the panic
// will be printed too. For example, let's say the failing test case looks
// like this:
//
// ```text
// Curve = P-256
// a = 2b11cb945c8cf152ffa4c9c2b1c965b019b35d0b7626919ef0ae6cb9d232f8af
// b = 18905f76a53755c679fb732b7762251075ba95fc5fedb60179e730d418a9143c
// r = 18905f76a53755c679fb732b7762251075ba95fc5fedb60179e730d418a9143c
// ```
// If the test fails, this will be printed (if `$ RUST_BACKTRACE` is `1`):
//
// ```text
// src/exampleTests.txt: Test panicked.
// Curve = P-256
// a = 2b11cb945c8cf152ffa4c9c2b1c965b019b35d0b7626919ef0ae6cb9d232f8af
// b = 18905f76a53755c679fb732b7762251075ba95fc5fedb60179e730d418a9143c
// r = 18905f76a53755c679fb732b7762251075ba95fc5fedb60179e730d418a9143c
// thread `exampleTest` panicked at Test failed.', src\testutil:206
// stack backtrace:
//    0:     0x7ff654a05c7c - std.rt.langStart.h61f4934e780b4dfc
//    1:     0x7ff654a04f32 - std.rt.langStart.h61f4934e780b4dfc
//    2:     0x7ff6549f505d - std.panicking.rustPanicWithHook.hfe203e3083c2b544
//    3:     0x7ff654a0825b - rustBeginUnwind
//    4:     0x7ff6549f63af - std.panicking.beginPanicFmt.h484cd47786497f03
//    5:     0x7ff654a07e9b - rustBeginUnwind
//    6:     0x7ff654a0ae95 - core.panicking.panicFmt.h257ceb0aa351d801
//    7:     0x7ff654a0b190 - core.panicking.panic.h4bb1497076d04ab9
//    8:     0x7ff65496dc41 - fromFile<closure>
//                         at C:\Users\Example\example\<core macros>:4
//    9:     0x7ff65496d49c - exampleTest
//                         at C:\Users\Example\example\src\example.rs:652
//   10:     0x7ff6549d192a - test.stats.Summary.new.ha139494ed2e4e01f
//   11:     0x7ff6549d51a2 - test.stats.Summary.new.ha139494ed2e4e01f
//   12:     0x7ff654a0a911 - _rust_maybe_catch_panic
//   13:     0x7ff6549d56dd - test.stats.Summary.new.ha139494ed2e4e01f
//   14:     0x7ff654a03783 - std.sys.thread.Thread.new.h2b08da6cd2517f79
//   15:     0x7ff968518101 - BaseThreadInitThunk
// ```
//
// Notice that the output shows the name of the data file
// (`src / exampleTests.txt`), the test inputs that led to the failure, and the
// stack trace to the line in the test code that panicked: entry 9 in the
// stack trace pointing to line 652 of the file `example.rs`.
//
// References a test input file.

internal fun errOne(testToFail: Usize) {
    var n = 0u.toUsize()
    run(File(fileName = "test_3_tests.txt", contents = "Key = 0\n\nKey = 1\n\nKey = 2\n"), { _, testCase: TestCase ->
        testCase.consumeString("Key")
        val result =
            if (n != testToFail) {
                Result.Ok<Unit, Unspecified>(Unit)
            } else {
                Result.Err<Unit, Unspecified>(Unspecified())
            }
        n += 1u
        result
    })
}

internal fun panicOne(testToFail: Usize) {
    var n = 0u.toUsize()
    run(File(fileName = "test_3_tests.txt", contents = "Key = 0\n\nKey = 1\n\nKey = 2\n"), { _, testCase: TestCase ->
        testCase.consumeString("Key")
        if (n == testToFail) {
            error("Oh Noes!")
        }
        n += 1u
        Result.Ok<Unit, Unspecified>(Unit)
    })
}

public class TestutilInlineTests {
    @kotlin.test.Test
    public fun oneOk() {
        run(File(fileName = "test_1_tests.txt", contents = "Key = Value\n\n\n"), { _, testCase: TestCase ->
            testCase.consumeString("Key")
            Result.Ok<Unit, Unspecified>(Unit)
        })
    }

    @kotlin.test.Test
    public fun oneErr() {
        val panic =
            kotlin.test.assertFails(block = fun() {
                run(File(fileName = "test_1_tests.txt", contents = "Key = Value\n\n\n"), { _, testCase: TestCase ->
                    testCase.consumeString("Key")
                    Result.Err<Unit, Unspecified>(Unspecified())
                })
            })
        kotlin.test.assertTrue(panic.message?.contains("Test failed.") == true)
    }

    @kotlin.test.Test
    public fun onePanics() {
        val panic =
            kotlin.test.assertFails(block = fun() {
                run(File(fileName = "test_1_tests.txt", contents = "Key = Value\n\n\n"), { _, testCase: TestCase ->
                    testCase.consumeString("Key")
                    error("Oh noes!")
                })
            })
        kotlin.test.assertTrue(panic.message?.contains("Oh noes!") == true)
    }

    @kotlin.test.Test
    public fun firstErr() {
        val panic =
            kotlin.test.assertFails(block = fun() {
                errOne(0u.toUsize())
            })
        kotlin.test.assertTrue(panic.message?.contains("Test failed.") == true)
    }

    @kotlin.test.Test
    public fun middleErr() {
        val panic =
            kotlin.test.assertFails(block = fun() {
                errOne(1u.toUsize())
            })
        kotlin.test.assertTrue(panic.message?.contains("Test failed.") == true)
    }

    @kotlin.test.Test
    public fun lastErr() {
        val panic =
            kotlin.test.assertFails(block = fun() {
                errOne(2u.toUsize())
            })
        kotlin.test.assertTrue(panic.message?.contains("Test failed.") == true)
    }

    @kotlin.test.Test
    public fun firstPanic() {
        val panic =
            kotlin.test.assertFails(block = fun() {
                panicOne(0u.toUsize())
            })
        kotlin.test.assertTrue(panic.message?.contains("Oh Noes!") == true)
    }

    @kotlin.test.Test
    public fun middlePanic() {
        val panic =
            kotlin.test.assertFails(block = fun() {
                panicOne(1u.toUsize())
            })
        kotlin.test.assertTrue(panic.message?.contains("Oh Noes!") == true)
    }

    @kotlin.test.Test
    public fun lastPanic() {
        val panic =
            kotlin.test.assertFails(block = fun() {
                panicOne(2u.toUsize())
            })
        kotlin.test.assertTrue(panic.message?.contains("Oh Noes!") == true)
    }

    @kotlin.test.Test
    public fun syntaxError() {
        val panic =
            kotlin.test.assertFails(block = fun() {
                run(File(fileName = "test_1_syntax_error_tests.txt", contents = "Key: 0\n"), { _, _ -> Result.Ok<Unit, Unspecified>(Unit) })
            })
        kotlin.test.assertTrue(panic.message?.contains("Syntax error: Expected Key = Value.") == true)
    }
}

// port-lint: tests tests/pbkdf2_tests.rs
package io.github.kotlinmania.ring.pbkdf2tests

import io.github.kotlinmania.ring.testFile
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.error.Error
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU32
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public class Pbkdf2TestsTests {
    /**
     * Test vectors from BoringSSL, Go, and other sources.
     */
    @kotlin.test.Test
    public fun pbkdf2Tests() {
        test.run(testFile("pbkdf2_tests.txt"), { section, testCase ->
            check(section == "")
            val algorithm = run {
                val digestAlg = testCase.consumeDigestAlg("Hash").unwrap()
                if (digestAlg == digest.SHA1_FOR_LEGACY_USE_ONLY) {
                    pbkdf2.PBKDF2_HMAC_SHA1
                } else if (digestAlg == digest.SHA256) {
                    pbkdf2.PBKDF2_HMAC_SHA256
                } else if (digestAlg == digest.SHA384) {
                    pbkdf2.PBKDF2_HMAC_SHA384
                } else if (digestAlg == digest.SHA512) {
                    pbkdf2.PBKDF2_HMAC_SHA512
                } else {
                    error("unreachable")
                }
            }
            val iterations: UInt = testCase.consumeUsize("c").tryInto().unwrap()
            val iterations1: NonZeroU32 = iterations.tryInto().unwrap()
            val secret = testCase.consumeBytes("P")
            val salt = testCase.consumeBytes("S")
            val dk = testCase.consumeBytes("DK")
            val verifyExpectedResult = testCase.consumeString("Verify")
            val verifyExpectedResult1 =
                when (verifyExpectedResult) {
                    "OK" -> Result.Ok<Unit, Any?>(Unit)
                    "Err" -> Result.Err(Error.Unspecified)
                    else -> error("Unsupported value of \"Verify\"")
                }
            run {
                val out = Vec.fromElem(0u.toUByte(), dk.len(), PrimitiveLayouts.U8)
                pbkdf2.derive(algorithm, iterations1, salt, secret, out)
                check((dk == out) == verifyExpectedResult1.isOk() || dk.isEmpty())
            }
            check(pbkdf2.verify(algorithm, iterations1, salt, secret, dk) == verifyExpectedResult1)
            Result.Ok<Unit, Any?>(Unit)
        })
    }
}

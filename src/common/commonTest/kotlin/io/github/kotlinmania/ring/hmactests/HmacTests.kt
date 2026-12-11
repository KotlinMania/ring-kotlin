// port-lint: tests tests/hmac_tests.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.hmactests

import io.github.kotlinmania.ring.testFile
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.result.Result

internal fun hmacTestCaseInner(algorithm: hmac.Algorithm, keyValue: List<UByte>, input: List<UByte>, output: List<UByte>, isOk: Boolean) {
    val key = hmac.Key.new(algorithm, keyValue)
    // One-shot API.
    run {
        val signature = hmac.sign(key, input)
        check(isOk == (signature.asRef() == output))
        check(isOk == hmac.verify(key, input, output).isOk())
    }
    // Multi-part API, one single part.
    run {
        val sCtx = hmac.Context.withKey(key)
        sCtx.update(input)
        val signature1 = sCtx.sign()
        check(isOk == (signature1.asRef() == output))
    }
    // Multi-part API, byte by byte.
    run {
        val ctx = hmac.Context.withKey(key)
        for (b in input) {
            ctx.update(ubyteArrayOf(b))
        }
        val signature2 = ctx.sign()
        check(isOk == (signature2.asRef() == output))
    }
}

public class HmacTestsTests {
    @kotlin.test.Test
    public fun hmacTests() {
        test.run(testFile("hmac_tests.txt"), closure1@{ section, testCase ->
            check(section == "")
            val digestAlg = testCase.consumeDigestAlg("HMAC")
            val keyValue = testCase.consumeBytes("Key")
            var input = testCase.consumeBytes("Input")
            val output = testCase.consumeBytes("Output")
            val algorithm = run {
                val digestAlg2 =
                    when (digestAlg) {
                        null -> {
                            return@closure1 Result.Ok<Unit, Any?>(Unit)
                        }
                        else -> {
                            val digestAlg1 = digestAlg
                            digestAlg1
                        }
                    }
                if (digestAlg2 == digest.SHA1_FOR_LEGACY_USE_ONLY) {
                    hmac.HMAC_SHA1_FOR_LEGACY_USE_ONLY
                } else if (digestAlg2 == digest.SHA256) {
                    hmac.HMAC_SHA256
                } else if (digestAlg2 == digest.SHA384) {
                    hmac.HMAC_SHA384
                } else if (digestAlg2 == digest.SHA512) {
                    hmac.HMAC_SHA512
                } else {
                    error("unreachable")
                }
            }
            hmacTestCaseInner(algorithm, keyValue, input, output, true)
            if (input.isEmpty()) {
                input.push(0)
            } else {
                input[0] = input[0] xor 1
            }
            hmacTestCaseInner(algorithm, keyValue, input, output, false)
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    @kotlin.test.Test
    public fun hmacDebug() {
        val key = hmac.Key.new(hmac.HMAC_SHA256, List(32) { 0 })
        check("Key { algorithm: SHA256 }" == RustAllocString.from("$key"))
        val ctx = hmac.Context.withKey(key)
        check("Context { algorithm: SHA256 }" == RustAllocString.from("$ctx"))
    }
}

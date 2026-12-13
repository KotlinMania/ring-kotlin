// port-lint: tests rsa/padding.rs
package io.github.kotlinmania.ring.rsa.padding

import io.github.kotlinmania.ring.bits.asUsizeBytesRoundedUp
import io.github.kotlinmania.ring.digest.digest
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.rsa.padding.pss.RSA_PSS_SHA256
import io.github.kotlinmania.ring.rsa.padding.pss.RSA_PSS_SHA384
import io.github.kotlinmania.ring.rsa.padding.pss.RSA_PSS_SHA512
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.testVectorFile
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input

public class PaddingInlineTests {
    @kotlin.test.Test
    public fun testPssPaddingVerify() {
        test.run(testVectorFile("rsa_pss_padding_tests.txt"), { section: String, testCase: TestCase ->
            check(section == "")
            val digestName = testCase.consumeString("Digest")
            val alg =
                when (digestName) {
                    "SHA256" -> RSA_PSS_SHA256
                    "SHA384" -> RSA_PSS_SHA384
                    "SHA512" -> RSA_PSS_SHA512
                    else -> error("Unsupported digest: $digestName")
                }
            val msg = testCase.consumeBytes("Msg")
            val msg1 = Input.from(msg.asSlice())
            val mHash = digest(alg.digestAlg(), msg1.asSliceLessSafe())
            val encoded = testCase.consumeBytes("EM")
            val encoded1 = Input.from(encoded.asSlice())
            testCase.consumeBytes("Salt")
            val bitLen = testCase.consumeUsizeBits("Len")
            val isValid = testCase.consumeString("Result") == "P"
            val actualResult = encoded1.readAll(Unspecified(), { m -> alg.verify(mHash, m, bitLen) })
            check(actualResult.isOk() == isValid)
            Result.Ok<Unit, Unspecified>(Unit)
        })
    }

    // Tests PSS encoding for various public modulus lengths.
    @kotlin.test.Test
    public fun testPssPaddingEncode() {
        test.run(
            testVectorFile("rsa_pss_padding_tests.txt"),
            closure1@{ section: String, testCase: TestCase ->
                check(section == "")
                val digestName = testCase.consumeString("Digest")
                val alg =
                    when (digestName) {
                        "SHA256" -> RSA_PSS_SHA256
                        "SHA384" -> RSA_PSS_SHA384
                        "SHA512" -> RSA_PSS_SHA512
                        else -> error("Unsupported digest: $digestName")
                    }
                val msg = testCase.consumeBytes("Msg")
                val salt = testCase.consumeBytes("Salt")
                val encoded = testCase.consumeBytes("EM")
                val bitLen = testCase.consumeUsizeBits("Len")
                val expectedResult = testCase.consumeString("Result")
                if (expectedResult != "P") {
                    return@closure1 Result.Ok<Unit, Unspecified>(Unit)
                }
                val rng = test.rand.FixedSliceRandom(bytes = salt)
                val mOut = Vec.fromElem(0u.toUByte(), bitLen.asUsizeBytesRoundedUp(), PrimitiveLayouts.U8)
                val digest = digest(alg.digestAlg(), msg.asSlice())
                alg.encode(digest, mOut.asMutSlice(), bitLen, rng).unwrap()
                check(mOut == encoded)
                Result.Ok<Unit, Unspecified>(Unit)
            },
        )
    }
}

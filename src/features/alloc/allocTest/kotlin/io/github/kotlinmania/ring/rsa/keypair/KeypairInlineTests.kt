// port-lint: tests rsa/keypair.rs
package io.github.kotlinmania.ring.rsa.keypair

import io.github.kotlinmania.ring.arithmetic.bigint.Elem
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.ring.testutil.testVectorFile
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public class KeypairInlineTests {
    @kotlin.test.Test
    public fun testRsakeypairPrivateExponentiate() {
        val cpu = features()
        run(testVectorFile("keypair_private_exponentiate_tests.txt"), { section: String, testCase: TestCase ->
            check(section == "")
            val key = testCase.consumeBytes("Key")
            val key1 = KeyPair.fromPkcs8(key.asSlice()).unwrap()
            val testCases =
                listOf(
                    testCase.consumeBytes("p"),
                    testCase.consumeBytes("p_plus_1"),
                    testCase.consumeBytes("p_minus_1"),
                    testCase.consumeBytes("q"),
                    testCase.consumeBytes("q_plus_1"),
                    testCase.consumeBytes("q_minus_1"),
                )
            for (testCase1 in testCases) {
                val padded = Vec.fromElem(0, key1.public.modulusLen())
                val zeroes = padded.len() - testCase1.len()
                run {
                    val dstTmp1 = padded
                    val srcTmp1 = testCase1
                    for (idxTmp1 in srcTmp1.indices) dstTmp1[(zeroes) + idxTmp1] = srcTmp1[idxTmp1]
                }
                run<Elem> { key1.privateExponentiate(padded.asSlice(), cpu).unwrap() }
            }
            Result.Ok<Unit, Unspecified>(Unit)
        })
    }
}

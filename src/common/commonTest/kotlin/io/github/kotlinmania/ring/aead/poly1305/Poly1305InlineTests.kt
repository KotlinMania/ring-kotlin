// port-lint: tests aead/poly1305.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.poly1305

import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.ring.testutil.testVectorFile
import io.github.kotlinmania.rustlang.core.result.Result

public class Poly1305InlineTests {
    // Adapted from BoringSSL's crypto/poly1305/poly1305Test.cc.
    @kotlin.test.Test
    public fun testPoly1305() {
        val cpuFeatures = features()
        run(testVectorFile("poly1305_test.txt"), { section: String, testCase: TestCase ->
            check(section == "")
            val key = testCase.consumeBytes("Key")
            val key1: UByteArray = key.asSlice().toUByteArray()
            val input = testCase.consumeBytes("Input")
            val expectedMac = testCase.consumeBytes("MAC")
            val key2 = Key.new(key1)
            val tupleStructVal = sign(key2, input.asSlice(), cpuFeatures)
            val actualMac = tupleStructVal.value
            check(expectedMac == actualMac.asRef())
            Result.Ok<Unit, Unspecified>(Unit)
        })
    }
}

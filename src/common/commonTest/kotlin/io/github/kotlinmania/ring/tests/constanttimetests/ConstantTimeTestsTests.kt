// port-lint: tests tests/constant_time_tests.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.tests.constanttimetests

import io.github.kotlinmania.ring.bb.verifySlicesAreEqual
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.rand.SystemRandom
import io.github.kotlinmania.ring.rand.generate
import io.github.kotlinmania.rustlang.core.result.Result

public class ConstantTimeTestsTests {
    // This logic is loosely based on BoringSSL's `TEST(ConstantTimeTest, MemCmp)`.
    @kotlin.test.Test
    public fun testVerifySlicesAreEqual() {
        val initial: UByteArray = generate(SystemRandom.new()).unwrap().expose()
        run {
            val copy = initial
            for (len in 0 until copy.size) {
                // Not equal because the lengths do not match.
                check((verifySlicesAreEqual(initial.asList(), ((copy).sliceArray(0 until len)).asList())).rustEquals(Result.Err<Unit, Unspecified>(Unspecified())))
                // Equal lengths and equal contents.
                check((verifySlicesAreEqual(((initial).sliceArray(0 until len)).asList(), ((copy).sliceArray(0 until len)).asList())).rustEquals(Result.Ok<Unit, Unspecified>(Unit)))
            }
            // Equal lengths and equal contents.
            check((verifySlicesAreEqual(initial.asList(), copy.asList())).rustEquals(Result.Ok<Unit, Unspecified>(Unit)))
        }
        for (i in 0 until initial.size) {
            for (bit in 0 until 8) {
                var copy1 = initial
                copy1[i] = copy1[i] xor (((1u.toUByte()).toUInt() shl bit).toUByte())
                for (len1 in 0..initial.size) {
                    // We flipped at least one bit in `copy`.
                    check(!(initial).contentEquals(copy1))
                    val a = ((initial).sliceArray(0 until len1))
                    val b = ((copy1).sliceArray(0 until len1))
                    val expectedResult =
                        if (i < len1) {
                            // The flipped bit is within `b` so `a` and `b` are not equal.
                            Result.Err(Unspecified())
                        } else {
                            // The flipped bit is outside of `b` so `a` and `b` are equal.
                            Result.Ok(Unit)
                        }
                    check((a.contentEquals(b)) == expectedResult.isOk())
                    // Sanity check.
                    check((verifySlicesAreEqual(a.asList(), b.asList())).rustEquals(expectedResult))
                    check((verifySlicesAreEqual(b.asList(), a.asList())).rustEquals(expectedResult))
                }
            }
        }
    }
}

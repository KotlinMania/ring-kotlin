// port-lint: tests tests/constant_time_tests.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.tests.constanttimetests

import io.github.kotlinmania.ring.deprecatedconstanttime.verifySlicesAreEqual
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.rand.SystemRandom
import io.github.kotlinmania.ring.rand.asMutBytesFromUByteArrayn
import io.github.kotlinmania.ring.rand.generate
import io.github.kotlinmania.ring.rand.randomlyConstructableZeroUByteArrayn
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.get
import io.github.kotlinmania.rustlang.core.slice.set
import io.github.kotlinmania.rustlang.core.toUsize

public class ConstantTimeTestsTests {
    // This logic is loosely based on BoringSSL's `TEST(ConstantTimeTest, MemCmp)`.
    @kotlin.test.Test
    public fun testVerifySlicesAreEqual() {
        val initial: UByteArray = generate<UByteArray>(SystemRandom.new(), { array -> array.asMutBytesFromUByteArrayn(256u.toUsize()) }, { randomlyConstructableZeroUByteArrayn(256u.toUsize()) }).unwrap().expose()
        run {
            val copy = initial
            for (len in 0u.toUsize() until copy.size.toUsize()) {
                // Not equal because the lengths do not match.
                check((verifySlicesAreEqual(initial.asList(), ((copy).sliceArray(0 until len.toIndex())).asList())).rustEquals(Result.Err<Unit, Unspecified>(Unspecified())))
                // Equal lengths and equal contents.
                check((verifySlicesAreEqual(((initial).sliceArray(0 until len.toIndex())).asList(), ((copy).sliceArray(0 until len.toIndex())).asList())).rustEquals(Result.Ok<Unit, Unspecified>(Unit)))
            }
            // Equal lengths and equal contents.
            check((verifySlicesAreEqual(initial.asList(), copy.asList())).rustEquals(Result.Ok<Unit, Unspecified>(Unit)))
        }
        for (i in 0u.toUsize() until initial.size.toUsize()) {
            for (bit in 0 until 8) {
                val copy1 = initial.copyOf()
                copy1[i] = copy1[i] xor (((1u.toUByte()).toUInt() shl bit).toUByte())
                for (len1 in 0u.toUsize()..initial.size.toUsize()) {
                    // We flipped at least one bit in `copy`.
                    check(!(initial).contentEquals(copy1))
                    val a = ((initial).sliceArray(0 until len1.toIndex()))
                    val b = ((copy1).sliceArray(0 until len1.toIndex()))
                    val expectedResult =
                        if (i < len1) {
                            // The flipped bit is within `b` so `a` and `b` are not equal.
                            Result.Err<Unit, Unspecified>(Unspecified())
                        } else {
                            // The flipped bit is outside of `b` so `a` and `b` are equal.
                            Result.Ok<Unit, Unspecified>(Unit)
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

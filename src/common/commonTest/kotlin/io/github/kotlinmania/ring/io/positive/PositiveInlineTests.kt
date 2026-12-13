// port-lint: tests io/positive.rs
package io.github.kotlinmania.ring.io.positive

import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input

// Serialization and deserialization.

public class PositiveInlineTests {
    @kotlin.test.Test
    public fun testFromBeBytes() {
        val TEST_CASES: List<Pair<List<UByte>, Result<List<UByte>, Unspecified>>> =
            listOf(
                Pair(listOf(), Result.Err<List<UByte>, Unspecified>(Unspecified())),
                Pair(listOf(0x00u.toUByte()), Result.Err<List<UByte>, Unspecified>(Unspecified())),
                Pair(listOf(0x00u.toUByte(), 0x01u.toUByte()), Result.Err<List<UByte>, Unspecified>(Unspecified())),
                Pair(listOf(0x01u.toUByte()), Result.Ok<List<UByte>, Unspecified>(listOf(0x01u.toUByte()))),
                Pair(listOf(0xffu.toUByte()), Result.Ok<List<UByte>, Unspecified>(listOf(0xffu.toUByte()))),
                Pair(listOf(0x00u.toUByte(), 0xffu.toUByte()), Result.Err<List<UByte>, Unspecified>(Unspecified())),
                Pair(listOf(0x01u.toUByte(), 0x00u.toUByte()), Result.Ok<List<UByte>, Unspecified>(listOf(0x01u.toUByte(), 0x00u.toUByte()))),
                Pair(listOf(0x01u.toUByte(), 0x00u.toUByte(), 0x00u.toUByte()), Result.Ok<List<UByte>, Unspecified>(listOf(0x01u.toUByte(), 0x00u.toUByte(), 0x00u.toUByte()))),
                Pair(listOf(0x01u.toUByte(), 0x01u.toUByte()), Result.Ok<List<UByte>, Unspecified>(listOf(0x01u.toUByte(), 0x01u.toUByte()))),
                Pair(listOf(0x01u.toUByte(), 0x00u.toUByte(), 0x01u.toUByte()), Result.Ok<List<UByte>, Unspecified>(listOf(0x01u.toUByte(), 0x00u.toUByte(), 0x01u.toUByte()))),
                Pair(listOf(0x01u.toUByte(), 0x01u.toUByte(), 0x01u.toUByte()), Result.Ok<List<UByte>, Unspecified>(listOf(0x01u.toUByte(), 0x01u.toUByte(), 0x01u.toUByte()))),
            )
        for ((input, result) in TEST_CASES) {
            val input1 = Input.from(input)
            check((Positive.fromBeBytes(input1).map({ p -> p.bigEndianWithoutLeadingZero() })).rustEquals(result))
        }
    }
}

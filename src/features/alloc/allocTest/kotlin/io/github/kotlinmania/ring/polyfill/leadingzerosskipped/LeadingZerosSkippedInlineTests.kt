// port-lint: tests polyfill/leading_zeros_skipped.rs
package io.github.kotlinmania.ring.polyfill.leadingzerosskipped

import io.github.kotlinmania.ring.polyfill.test.assertIterator
import io.github.kotlinmania.rustlang.core.slice.iter

private val TEST_CASES: List<Pair<List<UByte>, List<UByte>>> =
    listOf(
        Pair(listOf(), listOf()),
        Pair(listOf(0u.toUByte()), listOf(0u.toUByte())),
        Pair(listOf(0u.toUByte(), 1u.toUByte()), listOf(1u.toUByte())),
        Pair(listOf(0u.toUByte(), 0u.toUByte(), 1u.toUByte()), listOf(1u.toUByte())),
        Pair(listOf(0u.toUByte(), 0u.toUByte(), 0u.toUByte(), 1u.toUByte()), listOf(1u.toUByte())),
        Pair(listOf(1u.toUByte(), 0u.toUByte()), listOf(1u.toUByte(), 0u.toUByte())),
        Pair(listOf(0u.toUByte(), 1u.toUByte(), 0u.toUByte()), listOf(1u.toUByte(), 0u.toUByte())),
    )

public class LeadingZerosSkippedInlineTests {
    @kotlin.test.Test
    public fun testLeadingZeroesStripped() {
        ArrayDeque(TEST_CASES).forEach({ (input, expected) ->
            val stripped = LeadingZerosStripped.new(ArrayDeque(input).iter())
            assertIterator(stripped, expected, { value: LeadingZerosStripped<UByte> ->
                value.clone()
            })
        })
    }
}

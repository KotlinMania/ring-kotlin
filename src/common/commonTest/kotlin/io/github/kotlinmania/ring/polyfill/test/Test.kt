// port-lint: tests polyfill/test.rs
package io.github.kotlinmania.ring.polyfill.test

import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public fun <T> assertIterator(it: Iterator<T>, expected: List<T>) {
    // Assert that the cloned iterator is correct.
    assertExactSizeIterator(it.clone(), expected)
    // Assert that the original iterator is correct.
    assertExactSizeIterator(it, expected)
}

/**
 * Asserts that `it` adheres to the `ExactSizeIterator` contract.
 */
internal fun <T> assertExactSizeIterator(it: Iterator<T>, expected: List<T>) {
    check(it.len() == expected.size)
    check(
        Pair(0, null) ==
            run {
                val n = ArrayDeque(expected).size
                Pair(n, n)
            },
    )
    for (i in 0 until expected.size) {
        val len = it.len()
        check(len == expected.size - i)
        check(Pair(0, null) == Pair(len, len))
        check(if (it.hasNext()) it.next() else null == expected[i])
    }
    check(it.len() == 0)
    check(Pair(0, null) == Pair(0, 0))
    check(if (it.hasNext()) it.next() else null == null)
}

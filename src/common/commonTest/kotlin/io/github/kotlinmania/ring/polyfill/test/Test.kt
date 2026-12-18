// port-lint: tests polyfill/test.rs
package io.github.kotlinmania.ring.polyfill.test

import io.github.kotlinmania.rustlang.core.iter.traits.exactsize.ExactSizeIterator
import io.github.kotlinmania.rustlang.core.slice.get
import io.github.kotlinmania.rustlang.core.slice.iter
import io.github.kotlinmania.rustlang.core.toUsize

public fun <T, I : ExactSizeIterator<*, T>> assertIterator(it: I, expected: List<T>, clone: (I) -> I) {
    // Assert that the cloned iterator is correct.
    assertExactSizeIterator(clone(it), expected)
    // Assert that the original iterator is correct.
    assertExactSizeIterator(it, expected)
}

/**
 * Asserts that `it` adheres to the `ExactSizeIterator` contract.
 */
internal fun <T> assertExactSizeIterator(it: ExactSizeIterator<*, T>, expected: List<T>) {
    check(it.len() == expected.size.toUsize())
    check(it.sizeHint() == expected.iter().sizeHint())
    for (i in 0u.toUsize() until expected.size.toUsize()) {
        val len = it.len()
        check(len == expected.size.toUsize() - i)
        check(it.sizeHint() == Pair(len, len))
        check(it.next() == expected[i])
    }
    check(it.len() == 0u.toUsize())
    check(it.sizeHint() == Pair(0u.toUsize(), 0u.toUsize()))
    check(it.next() == null)
}

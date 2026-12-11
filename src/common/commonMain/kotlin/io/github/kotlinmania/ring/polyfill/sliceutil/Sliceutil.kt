// port-lint: source polyfill/sliceutil.rs
package io.github.kotlinmania.ring.polyfill.sliceutil

// Utilities to make dealing with slices less tediuous.

/**
 * Replaces the first N elements of `a` with the first N elements of `b`, where
 * N is `core.cmp.min(a.len(), b.len())`, leaving the rest unchanged.
 */
public fun <T> overwriteAtStart(a: MutableList<T>, b: List<T>) {
    val a1 = a
    (a1.zip(b)).forEach({ (a2, b1) ->
        a2 = b1
    })
}

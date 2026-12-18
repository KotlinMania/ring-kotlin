// port-lint: source polyfill/sliceutil.rs
package io.github.kotlinmania.ring.polyfill.sliceutil

// Utilities to make dealing with slices less tediuous.

/**
 * Replaces the first N elements of `a` with the first N elements of `b`, where
 * N is `core.cmp.min(a.len(), b.len())`, leaving the rest unchanged.
 */
public fun <T> overwriteAtStart(a: MutableList<T>, b: List<T>) {
    val a1 = a
    for (i in 0 until minOf(a1.size, b.size)) {
        val b1 = b[i]
        a1[i] = b1
    }
}

// port-lint: source polyfill/slice.rs
package io.github.kotlinmania.ring.polyfill.slice

import io.github.kotlinmania.rustlang.core.slice.splitAt
import io.github.kotlinmania.rustlang.core.slice.splitAtMut

// Note(MSRV feature(splitAtChecked)): Use `slice.splitAtChecked`.
//
// Note that the libcore version is implemented in terms of
// `slice.splitAtUnchecked()`, and `slice.splitAt()` was changed to be
// implemented in terms of `splitAtChecked`. For now, we implement this in
// terms of `splitAt` and rely on the optimizer to eliminate the panic.
public fun <T> splitAtChecked(slice: List<T>, i: Int): Pair<List<T>, List<T>>? =
    if (slice.size >= i) {
        slice.splitAt(i)
    } else {
        null
    }

// Note(MSRV-1.77): Use `slice.splitFirstChunkMut`.
public fun <T> splitFirstChunkMut(slice: MutableList<T>, n: Int = 0): Pair<List<T>, MutableList<T>>? =
    if (slice.size >= n) {
        val (head, tail) = slice.splitAtMut(n)
        head.tryInto().ok()?.let({ head1 -> Pair(head1, tail) })
    } else {
        null
    }

// port-lint: source polyfill/slice.rs
package io.github.kotlinmania.ring.polyfill.slice

import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.array.TryFromSliceError
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.splitAt
import io.github.kotlinmania.rustlang.core.slice.splitAtMut
import io.github.kotlinmania.rustlang.core.toUsize

// Note(MSRV feature(splitAtChecked)): Use `slice.splitAtChecked`.
//
// Note that the libcore version is implemented in terms of
// `slice.splitAtUnchecked()`, and `slice.splitAt()` was changed to be
// implemented in terms of `splitAtChecked`. For now, we implement this in
// terms of `splitAt` and rely on the optimizer to eliminate the panic.
public fun <T> splitAtChecked(slice: List<T>, i: Usize): Pair<List<T>, List<T>>? =
    if (slice.size.toUsize() >= i) {
        slice.splitAt(i)
    } else {
        null
    }

// Note(MSRV-1.77): Use `slice.splitFirstChunkMut`.
public fun <T> splitFirstChunkMut(slice: MutableList<T>, n: Usize): Pair<MutableList<T>, MutableList<T>>? =
    if (slice.size.toUsize() >= n) {
        val (head, tail) = slice.splitAtMut(n)
        (
            run {
                val sliceValue = head
                if (sliceValue.size == n.toIndex()) Result.Ok<MutableList<T>, TryFromSliceError>(sliceValue) else Result.Err<MutableList<T>, TryFromSliceError>(TryFromSliceError(Unit))
            }.ok()
        )?.let({ head1 -> Pair(head1, tail) })
    } else {
        null
    }

// port-lint: source polyfill/array_flat_map.rs
package io.github.kotlinmania.ring.polyfill.arrayflatmap

import io.github.kotlinmania.rustlang.core.iter.adapters.flatten.FlatMap
import io.github.kotlinmania.rustlang.core.num.checkedMul
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

/**
 * A specialized version of `core.iter.FlatMap` for mapping over exact-sized
 * iterators with a function that returns an array.
 *
 * `ArrayFlatMap` differs from `FlatMap` in that `ArrayFlatMap` implements
 * `ExactSizeIterator`. Since the result of `F` always has `LEN` elements, if
 * `I` is an exact-sized iterator of length `innerLen` then we know the
 * length of the flat-mapped result is `innerLen * LEN`. (The constructor
 * verifies that this multiplication doesn't overflow `Int`.)
 */
public open class ArrayFlatMap<I, Item, F> internal constructor(
    innerCtorArg: FlatMap<I, List<Item>, F>,
    public var remaining: Int,
) {
    public var inner: FlatMap<I, List<Item>, F> = innerCtorArg
        internal set

    public val len: Int = 0

    public open fun clone(): ArrayFlatMap<I, Item, F> = ArrayFlatMap(inner, remaining)

    public companion object {
        public operator fun <I, Item, F> invoke(
            inner: FlatMap<I, List<Item>, F>,
            remaining: Int,
        ): ArrayFlatMap<I, Item, F> =
            ArrayFlatMap<I, Item, F>(
                innerCtorArg = inner,
                remaining = remaining,
            )

        /**
         * Constructs an `ArrayFlatMap` wrapping the given iterator, using the
         * given function
         */
        public fun <I, Item> new(inner: I, f: (Item) -> List<Item>, len: Int = 0): ArrayFlatMap<I, Item, (Item) -> List<Item>>? where I : Iterator<Item> {
            val remaining = (inner.len().checkedMul(len) ?: return null)
            val inner1 = inner.flatMap(f)
            return ArrayFlatMap(inner = ::inner1, remaining = remaining)
        }
    }
}

public fun <I, Item> (ArrayFlatMap<I, Item, (Item) -> List<Item>>).next(len: Int = 0): Item? where I : Iterator<Item> {
    val result = this.inner.next()
    if (result != null) {
        this.remaining -= 1
    }
    return result
}

/**
 * Required for implementing `ExactSizeIterator`.
 */
public fun <I, Item> (ArrayFlatMap<I, Item, (Item) -> List<Item>>).sizeHint(len: Int = 0): Pair<Int, Int?> where I : Iterator<Item> = Pair(this.remaining, this.remaining)

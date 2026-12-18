// port-lint: source polyfill/array_flat_map.rs
package io.github.kotlinmania.ring.polyfill.arrayflatmap

import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.clone.Clone
import io.github.kotlinmania.rustlang.core.iter.adapters.flatten.FlatMap
import io.github.kotlinmania.rustlang.core.iter.traits.exactsize.ExactSizeIterator
import io.github.kotlinmania.rustlang.core.num.checkedMul

/**
 * A specialized version of `core.iter.FlatMap` for mapping over exact-sized
 * iterators with a function that returns an array.
 *
 * `ArrayFlatMap` differs from `FlatMap` in that `ArrayFlatMap` implements
 * `ExactSizeIterator`. Since the result of `F` always has `LEN` elements, if
 * `I` is an exact-sized iterator of length `innerLen` then we know the
 * length of the flat-mapped result is `innerLen * LEN`. (The constructor
 * verifies that this multiplication doesn't overflow `Usize`.)
 */
public open class ArrayFlatMap<Item>(
    public var inner: FlatMap<*, *, Item>,
    public var remaining: Usize,
) : ExactSizeIterator<ArrayFlatMap<Item>, Item>,
    Clone<ArrayFlatMap<Item>> {
    public override fun clone(): ArrayFlatMap<Item> = ArrayFlatMap(inner.clone(), remaining)

    public override fun next(): Item? {
        val result = this.inner.next()
        if (result != null) {
            this.remaining -= 1u
        }
        return result
    }

    /**
     * Required for implementing `ExactSizeIterator`.
     */
    public override fun sizeHint(): Pair<Usize, Usize?> = Pair(this.remaining, this.remaining)

    public companion object {
        /**
         * Constructs an `ArrayFlatMap` wrapping the given iterator, using the
         * given function
         */
        public fun <Item, I, IItem> new(inner: I, f: (IItem) -> List<Item>, len: Usize): ArrayFlatMap<Item>? where I : ExactSizeIterator<*, IItem> {
            val remaining = (inner.len().checkedMul(len) ?: return null)
            val inner1 = inner.flatMap(f)
            return ArrayFlatMap(inner = inner1, remaining = remaining)
        }
    }
}

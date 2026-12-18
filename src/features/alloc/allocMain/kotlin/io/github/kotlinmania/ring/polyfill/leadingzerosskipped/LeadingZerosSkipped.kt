// port-lint: source polyfill/leading_zeros_skipped.rs
package io.github.kotlinmania.ring.polyfill.leadingzerosskipped

import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.clone.Clone
import io.github.kotlinmania.rustlang.core.iter.adapters.peekable.Peekable
import io.github.kotlinmania.rustlang.core.iter.traits.exactsize.ExactSizeIterator

/**
 * An iterator that skips all leading zeros.
 *
 * When the wrapped iterator is all zeros, then the last item is retained.
 */
public open class LeadingZerosStripped<Item>(
    public var inner: Peekable<*, Item>,
) : ExactSizeIterator<LeadingZerosStripped<Item>, Item>,
    Clone<LeadingZerosStripped<Item>> {
    public override fun clone(): LeadingZerosStripped<Item> = LeadingZerosStripped(inner = this.inner.clone())

    public override fun next(): Item? = this.inner.next()

    public override fun sizeHint(): Pair<Usize, Usize?> = this.inner.sizeHint()

    public companion object
}

public fun <I> LeadingZerosStripped.Companion.new(inner: I): LeadingZerosStripped<UByte> where I : ExactSizeIterator<*, UByte> {
    var len = inner.len()
    val inner1 = inner.peekable()
    // Strip all leading zeroes, but don't strip the last byte if all bytes
    // were zero.
    while (len > 1u && inner1.nextIfEq(0u.toUByte()) != null) {
        len -= 1u
    }
    return LeadingZerosStripped(inner = inner1)
}

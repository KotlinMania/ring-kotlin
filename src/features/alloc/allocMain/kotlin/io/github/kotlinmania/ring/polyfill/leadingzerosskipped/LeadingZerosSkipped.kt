// port-lint: source polyfill/leading_zeros_skipped.rs
package io.github.kotlinmania.ring.polyfill.leadingzerosskipped

import io.github.kotlinmania.ring.polyfill.arrayflatmap.sizeHint
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.iter.adapters.peekable.Peekable
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.allocateNativeCell
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

/**
 * An iterator that skips all leading zeros.
 *
 * When the wrapped iterator is all zeros, then the last item is retained.
 */
public open class LeadingZerosStripped<I, Item> internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<Peekable<I>> = NativeHandleTypeLayout(),
) : Iterable<Item> where I : Iterator<Item> {
    override fun iterator(): Iterator<Item> =
        object : AbstractIterator<Item>() {
            override fun computeNext() {
                when (val v = this@LeadingZerosStripped.next()) {
                    null -> done()
                    else -> setNext(v)
                }
            }
        }

    public var inner: Peekable<I>
        get() = fieldLayout.readNative(fieldStorage.rawAddress)
        internal set(value) {
            fieldLayout.writeNative(fieldStorage.rawAddress, value)
        }

    internal constructor(inner: Peekable<I>, fieldLayout: TypeLayout<Peekable<I>> = NativeHandleTypeLayout()) : this(allocateNativeCell(inner, fieldLayout), fieldLayout)

    public fun pointerLayout(): TypeLayout<LeadingZerosStripped<I, Item>> = TransparentTypeLayout(fieldLayout, { ptr, layout -> LeadingZerosStripped<I, Item>(ptr, layout) }, { it.inner })

    public open fun clone(): LeadingZerosStripped<I, Item> = LeadingZerosStripped(inner = this.inner.clone(), fieldLayout = this.fieldLayout)

    public open fun next(): Item? = this.inner.next()

    public open fun sizeHint(): Pair<Int, Int?> = this.inner.sizeHint()

    public companion object {
        public operator fun <I, Item> invoke(inner: Peekable<I>, fieldLayout: TypeLayout<Peekable<I>> = NativeHandleTypeLayout()): LeadingZerosStripped<I, Item> where I : Iterator<Item> = LeadingZerosStripped<I, Item>(inner, fieldLayout)

        public fun <I, Item> fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<Peekable<I>> = NativeHandleTypeLayout()): LeadingZerosStripped<I, Item> where I : Iterator<Item> = LeadingZerosStripped<I, Item>(fieldStorage, fieldLayout)

        public fun <Item, I> new(inner: I, fieldLayout: TypeLayout<Peekable<I>> = NativeHandleTypeLayout()): LeadingZerosStripped<I, Item> where I : Iterator<Item>, I : Iterator<UByte> {
            var len = inner.len()
            val inner1 = inner.peekable()
            // Strip all leading zeroes, but don't strip the last byte if all bytes
            // were zero.
            while (len > 1 && inner1.nextIfEq(0) != null) {
                len -= 1
            }
            return LeadingZerosStripped(inner = inner1, fieldLayout = fieldLayout)
        }
    }
}

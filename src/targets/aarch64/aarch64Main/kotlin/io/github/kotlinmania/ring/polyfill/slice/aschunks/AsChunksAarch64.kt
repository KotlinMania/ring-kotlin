// port-lint: source polyfill/slice/as_chunks.rs
package io.github.kotlinmania.ring.polyfill.slice.aschunks

import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.AsChunksMut
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.cast
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.chunksExact
import io.github.kotlinmania.rustlang.core.toUsize

public actual open class AsChunks<T> actual constructor(
    public actual var value: List<T>,
    public actual val n: Usize,
) : Iterable<List<T>> {
    public actual var field0: List<T>
        get() = value
        set(v) {
            value = v
        }

    actual override fun iterator(): Iterator<List<T>> = this.intoIter().iterator()

    public actual open fun clone(): AsChunks<T> = AsChunks(value, n)

    public actual open fun asFlattened(): List<T> = this.value

    public open fun asPtr(): ConstPtr = this.value.asPtr().cast()

    public actual open fun isEmpty(): Boolean = this.value.isEmpty()

    public actual open fun len(): Usize = this.value.size.toUsize() / n

    public actual open fun index(index: Usize): List<T> {
        val start = n * index
        val slice = ((this.value).subList(start.toIndex(), (start + n).toIndex()))
        return run {
            val sliceValue = slice
            check(sliceValue.size == n.toIndex())
            sliceValue
        }
    }

    public actual open fun intoIter(): AsChunksIter<T> = AsChunksIter(this.value.chunksExact(n), n)

    public actual open operator fun get(index: Usize): List<T> = this.index(index)

    public actual companion object {
        public actual fun <T> fromRef(value: List<T>, n: Usize): AsChunks<T> = AsChunks(value, n)

        // `[[T; N]]` is implicitly convertable to `[[T; N]]` but our types can't
        // do that.
        public actual fun <T> from(asMut: AsChunksMut<T>, n: Usize): AsChunks<T> = AsChunks(asMut.asFlattened(), n)

        public actual fun <T> from(array: List<T>, n: Usize): AsChunks<T> = AsChunks(array, n)
    }
}

// Note: `implementation From<AsChunks<T, ( 2 * N )> for AsChunks<T, N>`.
public actual fun <T> fromAsChunksT(as2x: AsChunks<T>): AsChunks<T> = AsChunks(as2x.value, 4u.toUsize())

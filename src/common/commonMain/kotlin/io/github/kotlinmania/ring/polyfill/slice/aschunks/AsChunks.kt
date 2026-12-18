// port-lint: source polyfill/slice/as_chunks.rs
package io.github.kotlinmania.ring.polyfill.slice.aschunks

import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.AsChunksMut
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.slice.ChunksExact
import io.github.kotlinmania.rustlang.core.slice.splitAt
import io.github.kotlinmania.rustlang.core.toUsize

public fun <T> asChunks(slice: List<T>, n: Usize): Pair<AsChunks<T>, List<T>> {
    check(n != 0u.toUsize()) { "chunk size must be non-zero" }
    val len = slice.size.toUsize() / n
    val (multipleOfN, remainder) = slice.splitAt(len * n)
    return Pair(AsChunks(multipleOfN, n), remainder)
}

public expect class AsChunks<T>(
    value: List<T>,
    n: Usize,
) : Iterable<List<T>> {
    public var value: List<T>

    public val n: Usize

    public var field0: List<T>

    public override fun iterator(): Iterator<List<T>>

    public fun clone(): AsChunks<T>

    public fun asFlattened(): List<T>

    public fun isEmpty(): Boolean

    public fun len(): Usize

    public fun index(index: Usize): List<T>

    public fun intoIter(): AsChunksIter<T>

    public operator fun get(index: Usize): List<T>

    public companion object {
        public fun <T> fromRef(value: List<T>, n: Usize = value.size.toUsize()): AsChunks<T>

        public fun <T> from(asMut: AsChunksMut<T>, n: Usize): AsChunks<T>

        public fun <T> from(array: List<T>, n: Usize = array.size.toUsize()): AsChunks<T>
    }
}

public expect fun <T> fromAsChunksT(as2x: AsChunks<T>): AsChunks<T>

public open class AsChunksIter<T>(
    public var value: ChunksExact<T>,
    public val n: Usize,
) : Iterable<List<T>> {
    public var field0: ChunksExact<T>
        get() = value
        set(v) {
            value = v
        }

    override fun iterator(): Iterator<List<T>> =
        object : AbstractIterator<List<T>>() {
            override fun computeNext() {
                when (val v = this@AsChunksIter.next()) {
                    null -> done()
                    else -> setNext(v)
                }
            }
        }

    public open fun sizeHint(): Pair<Usize, Usize?> = Pair(Usize.ZERO, null)

    public open fun next(): List<T>? =
        this.value.next()?.let({ x ->
            run {
                val slice = x
                check(slice.size == n.toIndex())
                slice
            }
        })

    public companion object
}

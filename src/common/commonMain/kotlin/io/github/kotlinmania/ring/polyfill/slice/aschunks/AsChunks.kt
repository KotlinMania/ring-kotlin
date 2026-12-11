// port-lint: source polyfill/slice/as_chunks.rs
package io.github.kotlinmania.ring.polyfill.slice.aschunks

import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.AsChunksMut
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.cast
import io.github.kotlinmania.rustlang.core.ptr.fromRef
import io.github.kotlinmania.rustlang.core.slice.ChunksExact
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.chunksExact
import io.github.kotlinmania.rustlang.core.slice.splitAt

public fun <T> asChunks(slice: List<T>, n: Int = 0): Pair<AsChunks<T>, List<T>> {
    check(n != 0) { "chunk size must be non-zero" }
    val len = slice.size / n
    val (multipleOfN, remainder) = slice.splitAt(len * n)
    return Pair(AsChunks(multipleOfN), remainder)
}

public open class AsChunks<T>(
    public var value: List<T>,
) : Iterable<List<T>> {
    public var field0: List<T>
        get() = value
        set(v) {
            value = v
        }

    public val n: Int = 0

    override fun iterator(): Iterator<List<T>> = this.intoIter().iterator()

    public open fun clone(): AsChunks<T> = AsChunks(value)

    public open fun asFlattened(): List<T> = this.value

    public open fun asPtr(): ConstPtr = this.value.asPtr().cast()

    public open fun isEmpty(): Boolean = this.value.isEmpty()

    public open fun len(): Int = this.value.size / n

    public open fun index(index: Int): List<T> {
        val start = n * index
        val slice = ((this.value).subList(start, (start + n)))
        return slice.tryInto().unwrap()
    }

    public open fun intoIter(): AsChunksIter<T> = AsChunksIter(this.value.chunksExact(n))

    public open operator fun get(index: Int): List<T> = this.index(index)

    public companion object {
        public fun <T> fromRef(value: List<T>, n: Int = value.size): AsChunks<T> = AsChunks(value)

        // `[[T; N]]` is implicitly convertable to `[[T; N]]` but our types can't
        // do that.
        public fun <T> from(asMut: AsChunksMut<T>, n: Int = 0): AsChunks<T> = AsChunks(asMut.asFlattened())

        public fun <T> from(array: List<T>, n: Int = array.size): AsChunks<T> = AsChunks(array)
    }
}

public open class AsChunksIter<T>(
    public var value: ChunksExact<T>,
) : Iterable<List<T>> {
    public var field0: ChunksExact<T>
        get() = value
        set(v) {
            value = v
        }

    public val n: Int = 0

    override fun iterator(): Iterator<List<T>> =
        object : AbstractIterator<List<T>>() {
            override fun computeNext() {
                when (val v = this@AsChunksIter.next()) {
                    null -> done()
                    else -> setNext(v)
                }
            }
        }

    public open fun sizeHint(): Pair<Int, Int?> = Pair(0, null)

    public open fun next(): List<T>? = this.value.next()?.let({ x -> x.tryInto().unwrap() })

    public companion object
}

// Note: `implementation From<AsChunks<T, ( 2 * N )> for AsChunks<T, N>`.
public fun <T> fromAsChunksT(as2x: AsChunks<T>): AsChunks<T> = AsChunks(as2x.value)

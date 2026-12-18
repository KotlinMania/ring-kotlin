// port-lint: source polyfill/slice/as_chunks_mut.rs
package io.github.kotlinmania.ring.polyfill.slice.aschunksmut

import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.slice.ChunksMut
import io.github.kotlinmania.rustlang.core.slice.splitAtMut
import io.github.kotlinmania.rustlang.core.toUsize

public fun <T> asChunksMut(slice: MutableList<T>, n: Usize): Pair<AsChunksMut<T>, MutableList<T>> {
    check(n != 0u.toUsize()) { "chunk size must be non-zero" }
    val len = slice.size.toUsize() / n
    val (multipleOfN, remainder) = slice.splitAtMut(len * n)
    return Pair(AsChunksMut(multipleOfN, n), remainder)
}

public expect class AsChunksMut<T>(
    value: MutableList<T>,
    n: Usize,
) {
    public var value: MutableList<T>

    public val n: Usize

    public var field0: MutableList<T>

    public fun asFlattened(): List<T>

    public fun asFlattenedMut(): MutableList<T>

    public fun asRef(): AsChunks<T>

    public fun chunksMut(chunkLen: Usize): AsChunksMutChunksMutIter<T>

    public companion object
}

public open class AsChunksMutChunksMutIter<T>(
    public var value: ChunksMut<T>,
    public val n: Usize,
) : Iterable<AsChunksMut<T>> {
    public var field0: ChunksMut<T>
        get() = value
        set(v) {
            value = v
        }

    override fun iterator(): Iterator<AsChunksMut<T>> =
        object : AbstractIterator<AsChunksMut<T>>() {
            override fun computeNext() {
                when (val v = this@AsChunksMutChunksMutIter.next()) {
                    null -> done()
                    else -> setNext(v)
                }
            }
        }

    public open fun sizeHint(): Pair<Usize, Usize?> = Pair(Usize.ZERO, null)

    public open fun next(): AsChunksMut<T>? = this.value.next()?.let({ value -> AsChunksMut(value, n) })

    public companion object
}

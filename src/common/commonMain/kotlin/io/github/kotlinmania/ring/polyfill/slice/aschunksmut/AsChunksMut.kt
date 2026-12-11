// port-lint: source polyfill/slice/as_chunks_mut.rs
package io.github.kotlinmania.ring.polyfill.slice.aschunksmut

import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.cast
import io.github.kotlinmania.rustlang.core.ptr.mutptr.cast
import io.github.kotlinmania.rustlang.core.ptr.mutptr.splitAtMut
import io.github.kotlinmania.rustlang.core.slice.ChunksMut
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.chunksMut
import io.github.kotlinmania.rustlang.core.slice.splitAtMut

public fun <T> asChunksMut(slice: MutableList<T>, n: Int = 0): Pair<AsChunksMut<T>, MutableList<T>> {
    check(n != 0) { "chunk size must be non-zero" }
    val len = slice.size / n
    val (multipleOfN, remainder) = slice.splitAtMut(len * n)
    return Pair(AsChunksMut(multipleOfN), remainder)
}

public open class AsChunksMut<T>(
    public var value: MutableList<T>,
) {
    public var field0: MutableList<T>
        get() = value
        set(v) {
            value = v
        }

    public val n: Int = 0

    public open fun asFlattened(): List<T> = this.value

    public open fun asFlattenedMut(): MutableList<T> = this.value

    public open fun asPtr(): ConstPtr = this.value.asPtr().cast()

    public open fun asMutPtr(): MutPtr = this.value.asMutPtr().cast()

    public open fun asMut(): AsChunksMut<T> = AsChunksMut(this.value)

    public open fun asRef(): AsChunks<T> = AsChunks.from(this, n)

    // Argument moved from runtime argument to `const` argument so that
    // `CHUNK_LEN * N` is checked at compile time for overflow.
    public open fun chunksMut(chunkLen: Int): AsChunksMutChunksMutIter<T> = AsChunksMutChunksMutIter(this.value.chunksMut(chunkLen * n))

    public open fun splitAtMut(mid: Int): Pair<AsChunksMut<T>, AsChunksMut<T>> {
        val (before, after) = this.value.splitAtMut(mid * n)
        return Pair(AsChunksMut(before), AsChunksMut(after))
    }

    public companion object
}

public open class AsChunksMutChunksMutIter<T>(
    public var value: ChunksMut<T>,
) : Iterable<AsChunksMut<T>> {
    public var field0: ChunksMut<T>
        get() = value
        set(v) {
            value = v
        }

    public val n: Int = 0

    override fun iterator(): Iterator<AsChunksMut<T>> =
        object : AbstractIterator<AsChunksMut<T>>() {
            override fun computeNext() {
                when (val v = this@AsChunksMutChunksMutIter.next()) {
                    null -> done()
                    else -> setNext(v)
                }
            }
        }

    public open fun sizeHint(): Pair<Int, Int?> = Pair(0, null)

    public open fun next(): AsChunksMut<T>? = this.value.next()?.let({ AsChunksMut(it) })

    public companion object
}

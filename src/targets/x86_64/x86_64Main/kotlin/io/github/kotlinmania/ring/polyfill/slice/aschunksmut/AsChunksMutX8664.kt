// port-lint: source polyfill/slice/as_chunks_mut.rs
package io.github.kotlinmania.ring.polyfill.slice.aschunksmut

import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.cast
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.chunksMut
import io.github.kotlinmania.rustlang.core.slice.splitAtMut

public actual open class AsChunksMut<T> actual constructor(
    public actual var value: MutableList<T>,
    public actual val n: Usize,
) {
    public actual var field0: MutableList<T>
        get() = value
        set(v) {
            value = v
        }

    public actual open fun asFlattened(): List<T> = this.value

    public actual open fun asFlattenedMut(): MutableList<T> = this.value

    public open fun asPtr(): ConstPtr = this.value.asPtr().cast()

    public open fun asMut(): AsChunksMut<T> = AsChunksMut(this.value, n)

    public actual open fun asRef(): AsChunks<T> = AsChunks.from(this, n)

    // Argument moved from runtime argument to `const` argument so that
    // `CHUNK_LEN * N` is checked at compile time for overflow.
    public actual open fun chunksMut(chunkLen: Usize): AsChunksMutChunksMutIter<T> = AsChunksMutChunksMutIter(this.value.chunksMut(chunkLen * n), n)

    public open fun splitAtMut(mid: Usize): Pair<AsChunksMut<T>, AsChunksMut<T>> {
        val (before, after) = this.value.splitAtMut(mid * n)
        return Pair(AsChunksMut(before, n), AsChunksMut(after, n))
    }

    public actual companion object
}

// port-lint: source aead/overlapping/base.rs
package io.github.kotlinmania.ring.aead.overlapping.base

import io.github.kotlinmania.ring.aead.overlapping.array.Array
import io.github.kotlinmania.ring.error.LenMismatchError
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.num.checkedAdd
import io.github.kotlinmania.rustlang.core.ops.range.RangeFrom
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.add
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public open class Overlapping<T> internal constructor(
    // Invariant: self.src.start <= inOut.len().
    public var inOut: MutableList<T>,
    srcCtorArg: RangeFrom<Int>,
) {
    public var src: RangeFrom<Int> = srcCtorArg
        internal set

    public open fun intoUnwrittenOutput(): MutableList<T> {
        val len = this.len()
        return (
            run {
                val rRecv = this.inOut
                val rRng = 0 until len
                if (rRng.first >= 0 && rRng.last + 1 <= rRecv.size && rRng.first <= rRng.last + 1) rRecv.subList(rRng.first, rRng.last + 1) else null
            } ?: error("unreachable")
        )
    }

    public open fun len(): Int = this.input().size

    public open fun input(): List<T> = (
        run {
            val rRecv = this.inOut
            val rStart = this.src.clone().start
            if (rStart in 0..rRecv.size) rRecv.subList(rStart, rRecv.size) else null
        } ?: error("unreachable")
    )

    public open fun <R> withInputOutputLen(f: (ConstPtr, MutPtr, Int) -> R): R {
        val len = this.len()
        val output = this.inOut.asMutPtr()
        // Note: MSRV(1.65): use `output.castConst()`
        val outputConst: ConstPtr = (output).asConstPtr()
        // SAFETY: The constructor ensures that `src` is a valid range.
        // Equivalent to `self.inOut[src.clone()].asPtr()` but without
        // worries about compatibility with the stacked borrows model.
        // Note(MSRV-1.80, probably): Avoid special casing 0; see
        // https://github.com/rust-lang/rust/pull/117329
        // https://github.com/rust-lang/rustcCodegenGcc/issues/516
        val input =
            if (this.src.start == 0) {
                outputConst
            } else {
                outputConst.add(this.src.start, NativeHandleTypeLayout<T>())
            }
        return f(input, output, len)
    }

    // Perhaps unlike `slice.splitFirstChunkMut`, this is biased,
    // performance-wise, against the case where `N> self.len()`, so callers
    // should be structured to avoid that.
    //
    // If the result is `Err` then nothing was written to `self`; if anything
    // was written then the result will not be `Err`.
    public open fun splitFirstChunk(f: (Array<T>) -> Unit, n: Int = 0): Result<Overlapping<T>, IndexError> {
        val src = this.src.clone()
        val end =
            when (
                val tryResult = (
                    this.src.start
                        .checkedAdd(n)
                        ?.let { Result.Ok<Int, IndexError>(it) } ?: Result.Err<Int, IndexError>(IndexError.new(n))
                )
            ) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Overlapping<T>, IndexError>(tryResult.errValue())
            }
        val first =
            when (
                val tryResult = (
                    run {
                        val rRecv = this.inOut
                        val rRng = 0 until end
                        if (rRng.first >= 0 && rRng.last + 1 <= rRecv.size && rRng.first <= rRng.last + 1) rRecv.subList(rRng.first, rRng.last + 1) else null
                    }?.let { Result.Ok<MutableList<T>, IndexError>(it) } ?: Result.Err<MutableList<T>, IndexError>(IndexError.new(n))
                )
            ) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Overlapping<T>, IndexError>(tryResult.errValue())
            }
        val first1 =
            Overlapping.new(first, src).unwrapOrElse({ param0: IndexError ->
                // Since `end == src.start + N`.
                error("unreachable")
            })
        val first2 =
            Array.new(first1, n).unwrapOrElse({ param0: LenMismatchError ->
                // Since `end == src.start + N`.
                error("unreachable")
            })
        // Once we call `f`, we must return `Ok` because `f` may have written
        // over (part of) the input.
        return Result.Ok<Overlapping<T>, IndexError>(
            run {
                f(first2)
                val tail = (
                    run {
                        val rRecv = ((this.inOut).also { this.inOut = mutableListOf() })
                        val rStart = n
                        if (rStart in 0..rRecv.size) rRecv.subList(rStart, rRecv.size) else null
                    } ?: error("unreachable")
                )
                Overlapping.new(tail, this.src).unwrapOrElse({ param0: IndexError ->
                    // Follows from `end == src.start + N`.
                    error("unreachable")
                })
            },
        )
    }

    public companion object {
        public operator fun <T> invoke(
            inOut: MutableList<T>,
            src: RangeFrom<Int>,
        ): Overlapping<T> =
            Overlapping<T>(
                inOut = inOut,
                srcCtorArg = src,
            )

        public fun <T> from(inOut: MutableList<T>): Overlapping<T> = Overlapping(inOut = inOut, src = 0 until Int.MAX_VALUE)

        public fun <T> new(inOut: MutableList<T>, src: RangeFrom<Int>): Result<Overlapping<T>, IndexError> =
            when (
                run {
                    val rRecv = inOut
                    val rStart = src.clone().start
                    if (rStart in 0..rRecv.size) rRecv.subList(rStart, rRecv.size) else null
                }
            ) {
                null -> Result.Err<Overlapping<T>, IndexError>(IndexError.new(src.start))
                else -> Result.Ok<Overlapping<T>, IndexError>(Overlapping(inOut = inOut, src = src))
            }
    }
}

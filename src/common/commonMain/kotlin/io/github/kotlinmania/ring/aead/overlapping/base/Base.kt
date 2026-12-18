// port-lint: source aead/overlapping/base.rs
package io.github.kotlinmania.ring.aead.overlapping.base

import io.github.kotlinmania.ring.aead.overlapping.array.Array
import io.github.kotlinmania.ring.error.LenMismatchError
import io.github.kotlinmania.rustlang.core.Isize
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.ffi.primitives.CChar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CDouble
import io.github.kotlinmania.rustlang.core.ffi.primitives.CFloat
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CLong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CLonglong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CSchar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CShort
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUint
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUlong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUlonglong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUshort
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.checkedAdd
import io.github.kotlinmania.rustlang.core.ops.range.RangeFrom
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.add
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

public open class Overlapping<T> internal constructor(
    // Invariant: self.src.start <= inOut.len().
    public var inOut: MutableList<T>,
    srcCtorArg: RangeFrom<Usize>,
) {
    public var src: RangeFrom<Usize> = srcCtorArg
        internal set

    public open fun intoUnwrittenOutput(): MutableList<T> {
        val len = this.len()
        return (
            run {
                val rRecv = this.inOut
                val rStart = 0u.toUsize()
                val rEnd = len
                if (rStart <= rEnd && rEnd <= rRecv.size.toUsize()) rRecv.subList(rStart.toIndex(), rEnd.toIndex()) else null
            } ?: error("unreachable")
        )
    }

    public open fun len(): Usize = this.input().size.toUsize()

    public open fun input(): List<T> = (
        run {
            val rRecv = this.inOut
            val rStart = this.src.clone().start
            if (rStart <= rRecv.size.toUsize()) rRecv.subList(rStart.toIndex(), rRecv.size) else null
        } ?: error("unreachable")
    )

    public open fun <R> withInputOutputLen(f: (ConstPtr, MutPtr, Usize) -> R): R =
        withStackFrame { stackFrame ->
            val len = this.len()
            val output = stackFrame.allocMutPtr(this.inOut)
            // Note: MSRV(1.65): use `output.castConst()`
            val outputConst: ConstPtr = (output).asConstPtr()
            // SAFETY: The constructor ensures that `src` is a valid range.
            // Equivalent to `self.inOut[src.clone()].asPtr()` but without
            // worries about compatibility with the stacked borrows model.
            // Note(MSRV-1.80, probably): Avoid special casing 0; see
            // https://github.com/rust-lang/rust/pull/117329
            // https://github.com/rust-lang/rustcCodegenGcc/issues/516
            val input =
                if (this.src.start == 0u.toUsize()) {
                    outputConst
                } else {
                    outputConst.add(this.src.start, this.inOut.elementLayout())
                }
            run {
                val subSlice1 = output
                try {
                    f(input, subSlice1, len)
                } finally {
                    this.inOut.readBack(subSlice1)
                }
            }
        }

    // Perhaps unlike `slice.splitFirstChunkMut`, this is biased,
    // performance-wise, against the case where `N> self.len()`, so callers
    // should be structured to avoid that.
    //
    // If the result is `Err` then nothing was written to `self`; if anything
    // was written then the result will not be `Err`.
    public open fun splitFirstChunk(f: (Array<T>) -> Unit, n: Usize): Result<Overlapping<T>, IndexError> {
        val src = this.src.clone()
        val end =
            when (
                val tryResult = (
                    this.src.start
                        .checkedAdd(n)
                        ?.let { Result.Ok<Usize, IndexError>(it) } ?: Result.Err<Usize, IndexError>(IndexError.new(n))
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
                        val rStart = 0u.toUsize()
                        val rEnd = end
                        if (rStart <= rEnd && rEnd <= rRecv.size.toUsize()) rRecv.subList(rStart.toIndex(), rEnd.toIndex()) else null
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
                        val rEnd = rRecv.size.toUsize()
                        if (rStart <= rEnd && rEnd <= rRecv.size.toUsize()) rRecv.subList(rStart.toIndex(), rEnd.toIndex()) else null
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
            src: RangeFrom<Usize>,
        ): Overlapping<T> =
            Overlapping<T>(
                inOut = inOut,
                srcCtorArg = src,
            )

        public fun <T> from(inOut: MutableList<T>): Overlapping<T> = Overlapping(inOut = inOut, src = RangeFrom(0u.toUsize()))

        public fun <T> new(inOut: MutableList<T>, src: RangeFrom<Usize>): Result<Overlapping<T>, IndexError> =
            when (
                run {
                    val rRecv = inOut
                    val rStart = src.clone().start
                    if (rStart <= rRecv.size.toUsize()) rRecv.subList(rStart.toIndex(), rRecv.size) else null
                }
            ) {
                null -> Result.Err<Overlapping<T>, IndexError>(IndexError.new(src.start))
                else -> Result.Ok<Overlapping<T>, IndexError>(Overlapping(inOut = inOut, src = src))
            }
    }
}

public open class IndexError(
    public var index: Usize,
) {
    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<IndexError> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "IndexError",
                    fields =
                        listOf(
                            FieldSpec("index", PrimitiveLayouts.USIZE.sizeBytes, PrimitiveLayouts.USIZE.alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    IndexError(
                        (PrimitiveLayouts.USIZE).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("index")),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.USIZE).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("index"), value.index)
                },
            )

        public fun typeLayout(): StructTypeLayout<IndexError> = TYPE_LAYOUT

        public fun new(index: Usize): IndexError = IndexError(index = index)
    }
}

/** How the elements of this list are in native memory. A list without elements has none to tell it by, and none to read. */
@Suppress("UNCHECKED_CAST")
private fun <T> List<T>.elementLayout(): TypeLayout<T> {
    val first: Any = this.firstOrNull() ?: return PrimitiveLayouts.U8 as TypeLayout<T>
    val layout =
        when (first) {
            is Boolean -> PrimitiveLayouts.BOOL
            is Byte -> PrimitiveLayouts.I8
            is UByte -> PrimitiveLayouts.U8
            is Short -> PrimitiveLayouts.I16
            is UShort -> PrimitiveLayouts.U16
            is Int -> PrimitiveLayouts.I32
            is UInt -> PrimitiveLayouts.U32
            is Long -> PrimitiveLayouts.I64
            is ULong -> PrimitiveLayouts.U64
            is Isize -> PrimitiveLayouts.ISIZE
            is Usize -> PrimitiveLayouts.USIZE
            is Float -> PrimitiveLayouts.F32
            is Double -> PrimitiveLayouts.F64
            is CChar -> PrimitiveLayouts.C_CHAR
            is CSchar -> PrimitiveLayouts.C_SCHAR
            is CUchar -> PrimitiveLayouts.C_UCHAR
            is CShort -> PrimitiveLayouts.C_SHORT
            is CUshort -> PrimitiveLayouts.C_USHORT
            is CInt -> PrimitiveLayouts.C_INT
            is CUint -> PrimitiveLayouts.C_UINT
            is CLong -> PrimitiveLayouts.C_LONG
            is CUlong -> PrimitiveLayouts.C_ULONG
            is CLonglong -> PrimitiveLayouts.C_LONGLONG
            is CUlonglong -> PrimitiveLayouts.C_ULONGLONG
            is CFloat -> PrimitiveLayouts.C_FLOAT
            is CDouble -> PrimitiveLayouts.C_DOUBLE
            else -> throw UnsupportedOperationException("Cannot read a list of these elements from native memory")
        }
    return layout as TypeLayout<T>
}

/** Reads what was written through [pointer], which was made of the elements of this list. */
private fun <T> MutableList<T>.readBack(pointer: MutPtr) {
    val layout = this.elementLayout()
    for (index in this.indices) this[index] = layout.readNative(pointer.rawAddress + index * layout.strideBytes)
}

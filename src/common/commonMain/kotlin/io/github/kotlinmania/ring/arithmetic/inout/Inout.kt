// port-lint: source arithmetic/inout.rs
package io.github.kotlinmania.ring.arithmetic.inout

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
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

public interface AliasingSlices2<T> {
    /**
     * The pointers passed to `f` will be valid and non-null, and will not
     * be dangling, so they can be passed to C functions.
     *
     * The first pointer, `r`, may be pointing to uninitialized memory for
     * `expectedLen` elements of type `T`, properly aligned and writable.
     * `f` must not read from `r` before writing to it.
     *
     * The second & third pointers, `a` and `b`, point to `expectedLen`
     * values of type `T`, properly aligned.
     *
     * `r`, `a`, and/or `b` may alias each other only in the following ways:
     * `ptr.eq(r, a)`, `ptr.eq(r, b)`, and/or `ptr.eq(a, b)`; i.e. they
     * will not be "overlapping."
     *
     * Implementations of this trait shouldn't override this default
     * implementation.
     */
    public fun <R> withNonDanglingNonNullPointersRa(expectedLen: NonZeroUsize, f: (MutPtr, ConstPtr) -> R): Result<R, LenMismatchError> = this.withPotentiallyDanglingNonNullPointersRa(expectedLen.get(), f)

    /**
     * If `expectedLen == 0` then the pointers passed to `f` may be
     * dangling pointers, which should not be passed to C functions. In all
     * other respects, this works like
     * `Self.withNonDanglingNonNullPointersRab`.
     *
     * Implementations of this trait should implement this method and not
     * `withNonDanglingNonNullPointersRab`. Users of this trait should
     * use `withNonDanglingNonNullPointersRab` and not this.
     */
    public fun <R> withPotentiallyDanglingNonNullPointersRa(expectedLen: Usize, f: (MutPtr, ConstPtr) -> R): Result<R, LenMismatchError>
}

/**
 * What [AliasingSlices2] is implemented on as `[T]`.
 */
public open class AliasingSlices2OfMutSlice<T>(
    public var value: MutableList<T>,
) : AliasingSlices2<T> {
    public var field0: MutableList<T>
        get() = value
        set(v) {
            value = v
        }

    public override fun <R> withPotentiallyDanglingNonNullPointersRa(expectedLen: Usize, f: (MutPtr, ConstPtr) -> R): Result<R, LenMismatchError> {
        val r = this.value
        if (r.size.toUsize() != expectedLen) {
            return Result.Err<R, LenMismatchError>(LenMismatchError.new(r.size.toUsize()))
        }
        return Result.Ok<R, LenMismatchError>(
            withStackFrame { callFrame ->
                val subSlice0 = callFrame.allocMutPtr(r)
                val subSlice1 = callFrame.allocPtr(r)
                try {
                    f(subSlice0, subSlice1)
                } finally {
                    r.readBack(subSlice0)
                }
            },
        )
    }

    public companion object
}

/**
 * What [AliasingSlices2] is implemented on as `([T], [T])`.
 */
public open class AliasingSlices2OfTuple2<T>(
    public var value: Pair<MutableList<T>, List<T>>,
) : AliasingSlices2<T> {
    public var field0: Pair<MutableList<T>, List<T>>
        get() = value
        set(v) {
            value = v
        }

    public override fun <R> withPotentiallyDanglingNonNullPointersRa(expectedLen: Usize, f: (MutPtr, ConstPtr) -> R): Result<R, LenMismatchError> {
        val (r, a) = this.value
        if (r.size.toUsize() != expectedLen) {
            return Result.Err<R, LenMismatchError>(LenMismatchError.new(r.size.toUsize()))
        }
        if (a.size.toUsize() != expectedLen) {
            return Result.Err<R, LenMismatchError>(LenMismatchError.new(a.size.toUsize()))
        }
        return Result.Ok<R, LenMismatchError>(
            withStackFrame { callFrame ->
                val subSlice0 = callFrame.allocMutPtr(r)
                val subSlice1 = callFrame.allocPtr(a)
                try {
                    f(subSlice0, subSlice1)
                } finally {
                    r.readBack(subSlice0)
                }
            },
        )
    }

    public companion object
}

public interface AliasingSlices3<T> {
    /**
     * The pointers passed to `f` will all be non-null and properly aligned,
     * and will not be dangling.
     *
     * The first pointer, `r` points to potentially-uninitialized writable
     * space for `expectedLen` elements of type `T`. Accordingly, `f` must
     * not read from `r` before writing to it.
     *
     * The second & third pointers, `a` and `b`, point to `expectedLen`
     * initialized values of type `T`.
     *
     * `r`, `a`, and/or `b` may alias each other, but only in the following
     * ways: `ptr.eq(r, a)`, `ptr.eq(r, b)`, and/or `ptr.eq(a, b)`; they
     * will not be "overlapping."
     *
     * Implementations of this trait shouldn't override this default
     * implementation.
     */
    public fun <R> withNonDanglingNonNullPointersRab(expectedLen: NonZeroUsize, f: (MutPtr, ConstPtr, ConstPtr) -> R): Result<R, LenMismatchError> = this.withPotentiallyDanglingNonNullPointersRab(expectedLen.get(), f)

    /**
     * If `expectedLen == 0` then the pointers passed to `f` may be
     * dangling pointers, which should not be passed to C functions. In all
     * other respects, this works like
     * `Self.withNonDanglingNonNullPointersRab`.
     *
     * Implementations of this trait should implement this method and not
     * `withNonDanglingNonNullPointersRab`. Users of this trait should
     * use `withNonDanglingNonNullPointersRab` and not this.
     */
    public fun <R> withPotentiallyDanglingNonNullPointersRab(expectedLen: Usize, f: (MutPtr, ConstPtr, ConstPtr) -> R): Result<R, LenMismatchError>
}

/**
 * What [AliasingSlices3] is implemented on as `[T]`.
 */
public open class AliasingSlices3OfMutSlice<T>(
    public var value: MutableList<T>,
) : AliasingSlices3<T> {
    public var field0: MutableList<T>
        get() = value
        set(v) {
            value = v
        }

    public override fun <R> withPotentiallyDanglingNonNullPointersRab(expectedLen: Usize, f: (MutPtr, ConstPtr, ConstPtr) -> R): Result<R, LenMismatchError> = AliasingSlices2OfMutSlice((this.value)).withPotentiallyDanglingNonNullPointersRa(expectedLen, { r: MutPtr, a: ConstPtr -> f(r, (r).asConstPtr(), a) })

    public companion object
}

/**
 * What [AliasingSlices3] is implemented on as `([T], [T], [T])`.
 */
public open class AliasingSlices3OfTuple3<T>(
    public var value: Triple<MutableList<T>, List<T>, List<T>>,
) : AliasingSlices3<T> {
    public var field0: Triple<MutableList<T>, List<T>, List<T>>
        get() = value
        set(v) {
            value = v
        }

    public override fun <R> withPotentiallyDanglingNonNullPointersRab(expectedLen: Usize, f: (MutPtr, ConstPtr, ConstPtr) -> R): Result<R, LenMismatchError> {
        val (r, a, b) = this.value
        return AliasingSlices3OfTuple2(Pair(AliasingSlices2OfTuple2(Pair(r, a)), b)).withPotentiallyDanglingNonNullPointersRab(expectedLen, f)
    }

    public companion object
}

/**
 * What [AliasingSlices3] is implemented on as `(RA, [T])`.
 */
public open class AliasingSlices3OfTuple2<RA, T>(
    public var value: Pair<RA, List<T>>,
) : AliasingSlices3<T> where RA : AliasingSlices2<T> {
    public var field0: Pair<RA, List<T>>
        get() = value
        set(v) {
            value = v
        }

    public override fun <R> withPotentiallyDanglingNonNullPointersRab(expectedLen: Usize, f: (MutPtr, ConstPtr, ConstPtr) -> R): Result<R, LenMismatchError> {
        val (ra, b) = this.value
        if (b.size.toUsize() != expectedLen) {
            return Result.Err<R, LenMismatchError>(LenMismatchError.new(b.size.toUsize()))
        }
        return ra.withPotentiallyDanglingNonNullPointersRa(expectedLen, { r: MutPtr, a: ConstPtr ->
            withStackFrame { callFrame1 ->
                val subSlice2 = callFrame1.allocPtr(b)
                f(r, a, subSlice2)
            }
        })
    }

    public companion object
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

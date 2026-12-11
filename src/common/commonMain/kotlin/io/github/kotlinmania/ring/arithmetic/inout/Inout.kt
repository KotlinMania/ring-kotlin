// port-lint: source arithmetic/inout.rs
package io.github.kotlinmania.ring.arithmetic.inout

import io.github.kotlinmania.ring.error.LenMismatchError
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr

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
    public fun <R> withPotentiallyDanglingNonNullPointersRa(expectedLen: Int, f: (MutPtr, ConstPtr) -> R): Result<R, LenMismatchError>
}

public fun <T, R> MutableList<T>.withPotentiallyDanglingNonNullPointersRa(expectedLen: Int, f: (MutPtr, ConstPtr) -> R): Result<R, LenMismatchError> {
    val r = this
    if (r.size != expectedLen) {
        return Result.Err<R, LenMismatchError>(LenMismatchError.new(r.size))
    }
    return Result.Ok<R, LenMismatchError>(f(r.asMutPtr(), r.asPtr()))
}

public fun <T, R> Pair<MutableList<T>, List<T>>.withPotentiallyDanglingNonNullPointersRa(expectedLen: Int, f: (MutPtr, ConstPtr) -> R): Result<R, LenMismatchError> {
    val (r, a) = this
    if (r.size != expectedLen) {
        return Result.Err<R, LenMismatchError>(LenMismatchError.new(r.size))
    }
    if (a.size != expectedLen) {
        return Result.Err<R, LenMismatchError>(LenMismatchError.new(a.size))
    }
    return Result.Ok<R, LenMismatchError>(f(r.asMutPtr(), a.asPtr()))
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
    public fun <R> withPotentiallyDanglingNonNullPointersRab(expectedLen: Int, f: (MutPtr, ConstPtr, ConstPtr) -> R): Result<R, LenMismatchError>
}

public fun <T, R> MutableList<T>.withPotentiallyDanglingNonNullPointersRab(expectedLen: Int, f: (MutPtr, ConstPtr, ConstPtr) -> R): Result<R, LenMismatchError> = this.withPotentiallyDanglingNonNullPointersRa(expectedLen, { r, a -> f(r, r, a) })

public fun <T, R> Triple<MutableList<T>, List<T>, List<T>>.withPotentiallyDanglingNonNullPointersRab(expectedLen: Int, f: (MutPtr, ConstPtr, ConstPtr) -> R): Result<R, LenMismatchError> {
    val (r, a, b) = this
    return Pair(Pair(r, a), b).withPotentiallyDanglingNonNullPointersRab(expectedLen, f)
}

public fun <RA, T, R> Pair<RA, List<T>>.withPotentiallyDanglingNonNullPointersRab(expectedLen: Int, f: (MutPtr, ConstPtr, ConstPtr) -> R, withPotentiallyDanglingNonNullPointersRaRAFn: (RA, Int, (MutPtr, ConstPtr) -> R) -> Result<R, LenMismatchError>): Result<R, LenMismatchError> {
    val (ra, b) = this
    if (b.size != expectedLen) {
        return Result.Err<R, LenMismatchError>(LenMismatchError.new(b.size))
    }
    return withPotentiallyDanglingNonNullPointersRaRAFn(ra, expectedLen, { r, a -> f(r, a, b.asPtr()) })
}

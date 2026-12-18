// port-lint: source arithmetic/limbs/x86_64/mont.rs
package io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont

import io.github.kotlinmania.ring.arithmetic.LimbSliceError
import io.github.kotlinmania.ring.arithmetic.MAX_LIMBS
import io.github.kotlinmania.ring.arithmetic.ffi.bnMulMontFfi
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices2OfMutSlice
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices3
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices3OfTuple3
import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.cpu.intel.Adx
import io.github.kotlinmania.ring.cpu.intel.Bmi1
import io.github.kotlinmania.ring.cpu.intel.Bmi2
import io.github.kotlinmania.ring.error.LenMismatchError
import io.github.kotlinmania.ring.limb.LeakyWindow
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.limb.Window
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.ring.polyfill.slice.aschunks.fromAsChunksT
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.AsChunksMut
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.toUsize

public fun interface FnCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr, b: ConstPtr, n: ConstPtr, n0: N0, len: NonZeroSizeT)
}

public val MIN_4X: Usize = 8u.toUsize()

public fun mulMont5(r: AsChunksMut<Limb>, a: AsChunks<Limb>, b: AsChunks<Limb>, m: AsChunks<Limb>, n0: N0, maybeAdxBmi2: Pair<Adx, Bmi2>?): Result<Unit, LimbSliceError> = mulMont54x(AliasingSlices3OfTuple3(Triple(r.asFlattenedMut(), a.asFlattened(), b.asFlattened())), fromAsChunksT(m), n0, maybeAdxBmi2)

public val C_512_IS_LIMB_BITS_TIMES_8: Unit = check(8u * 64u == 512u)

public fun mulMont54x(inOut: AliasingSlices3<Limb>, n: AsChunks<Limb>, n0: N0, maybeAdxBmi2: Pair<Adx, Bmi2>?): Result<Unit, LimbSliceError> {
    val MOD_4X: Usize = 4u.toUsize()
    val n1 = n.asFlattened()
    return if (maybeAdxBmi2 != null) {
        val cpu = maybeAdxBmi2
        run {
            fun bnMulx4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n2: ConstPtr, n01: N0, len: NonZeroSizeT) = mulMont54xExternBnMulx4xMont(r, a, b, n2, n01, len)
            bnMulMontFfi<Pair<Adx, Bmi2>>(inOut, n1, n0, cpu, ::bnMulx4xMont, MIN_4X, MOD_4X)
        }
    } else {
        run {
            fun bnMul4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n2: ConstPtr, n01: N0, len: NonZeroSizeT) = mulMont54xExternBnMul4xMont(r, a, b, n2, n01, len)
            bnMulMontFfi<Unit>(inOut, n1, n0, Unit, ::bnMul4xMont, MIN_4X, MOD_4X)
        }
    }
}

public fun sqrMont5(inOut: AsChunksMut<Limb>, n: AsChunks<Limb>, n0: N0, maybeAdxBmi2: Pair<Adx, Bmi2>?): Result<Unit, LimbSliceError> {
    fun bnSqr8xMont(rp: MutPtr, ap: ConstPtr, mulxAdxCapable: Limb, np: ConstPtr, n01: N0, num: NonZeroSizeT) = sqrMont5ExternBnSqr8xMont(rp, ap, mulxAdxCapable, np, n01, num)
    val inOut1 = inOut.asFlattenedMut()
    val n1 = n.asFlattened()
    val numLimbs =
        when (val tryResult = (NonZeroUsize.new(n1.size.toUsize())?.let { Result.Ok<NonZeroUsize, LimbSliceError>(it) } ?: Result.Err<NonZeroUsize, LimbSliceError>(LimbSliceError.tooShort(n1.size.toUsize())))) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, LimbSliceError>(tryResult.errValue())
        }
    // Avoid stack overflow from the alloca inside.
    if (numLimbs.get() > MAX_LIMBS) {
        return Result.Err<Unit, LimbSliceError>(LimbSliceError.tooLong(numLimbs.get()))
    }
    // `Limb.from(mulxAdx.isSome())`, but intentionally branchy.
    val mulxAdxCapable =
        when (maybeAdxBmi2) {
            null -> (if (false) 1.toULong() else 0.toULong())
            else -> (if (true) 1.toULong() else 0.toULong())
        }
    return AliasingSlices2OfMutSlice(inOut1)
        .withNonDanglingNonNullPointersRa(numLimbs, { r: MutPtr, a: ConstPtr ->
            withStackFrame { stackFrame1 ->
                val n2 = stackFrame1.allocPtr(n1)
                // Non-dangling because numLimbs > 0.
                bnSqr8xMont(r, a, mulxAdxCapable, n2, n0, numLimbs)
            }
        })
        .mapErr(LimbSliceError::lenMismatch)
}

public fun scatter5(a: AsChunks<Limb>, table: AsChunksMut<Limb>, power: LeakyWindow): Result<Unit, LimbSliceError> {
    fun bnScatter5(inp: ConstPtr, num: NonZeroSizeT, table1: MutPtr, power1: LeakyWindow) = scatter5ExternBnScatter5(inp, num, table1, power1)
    val numLimbs =
        when (val tryResult = checkCommon(a, table.asRef())) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, LimbSliceError>(tryResult.errValue())
        }
    val a1 = a.asFlattened()
    val table1 = table.asFlattenedMut()
    check(power < 32uL)
    withStackFrame { callFrame ->
        val subSlice0 = callFrame.allocPtr(a1)
        val subSlice2 = callFrame.allocMutPtr(table1)
        try {
            bnScatter5(subSlice0, numLimbs, subSlice2, power)
        } finally {
            for (subIdx2 in table1.indices) table1[subIdx2] = PrimitiveLayouts.U64.readNative(subSlice2.rawAddress + subIdx2 * PrimitiveLayouts.U64.strideBytes)
        }
    }
    return Result.Ok<Unit, LimbSliceError>(Unit)
}

// SAFETY: `power` must be less than 32.
public fun gather5(r: AsChunksMut<Limb>, table: AsChunks<Limb>, power: Window): Result<Unit, LimbSliceError> {
    fun bnGather5(out: MutPtr, num: NonZeroSizeT, table1: ConstPtr, power1: Window) = gather5ExternBnGather5(out, num, table1, power1)
    val numLimbs =
        when (val tryResult = checkCommon(r.asRef(), table)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, LimbSliceError>(tryResult.errValue())
        }
    val r1 = r.asFlattenedMut()
    val table1 = table.asFlattened()
    // SAFETY: We cannot assert that `power` is in range because it is secret.
    // Note: Create a `Window5` type that is guaranteed to be in range.
    withStackFrame { callFrame ->
        val subSlice0 = callFrame.allocMutPtr(r1)
        val subSlice2 = callFrame.allocPtr(table1)
        try {
            bnGather5(subSlice0, numLimbs, subSlice2, power)
        } finally {
            for (subIdx0 in r1.indices) r1[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
        }
    }
    return Result.Ok<Unit, LimbSliceError>(Unit)
}

// SAFETY: `power` must be less than 32.
public fun mulMontGather5Amm(r: AsChunksMut<Limb>, a: AsChunks<Limb>, table: AsChunks<Limb>, n: AsChunks<Limb>, n0: N0, power: Window, maybeAdxBmi1Bmi2: Triple<Adx, Bmi1, Bmi2>?): Result<Unit, LimbSliceError> {
    fun bnMul4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) = mulMontGather5AmmExternBnMul4xMontGather5(rp, ap, table1, np, n01, num, power1)

    fun bnMulx4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) = mulMontGather5AmmExternBnMulx4xMontGather5(rp, ap, table1, np, n01, num, power1)
    return withStackFrame { stackFrame ->
        val numLimbs =
            when (val tryResult = checkCommonWithN(r.asRef(), table, n)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, LimbSliceError>(tryResult.errValue())
            }
        val a1 = a.asFlattened()
        if (a1.size.toUsize() != numLimbs.get()) {
            return Result.Err<Unit, LimbSliceError>(LimbSliceError.lenMismatch(LenMismatchError.new(a1.size.toUsize())))
        }
        val r1 = r.asFlattenedMut()
        val r2 = stackFrame.allocMutPtr(r1)
        val a2 = stackFrame.allocPtr(a1)
        val table1 = table.asFlattened()
        val table2 = stackFrame.allocPtr(table1)
        val n1 = n.asFlattened()
        val n2 = stackFrame.allocPtr(n1)
        // SAFETY: We cannot assert that `power` is in range because it is secret.
        // Note: Create a `Window5` type that is guaranteed to be in range.
        if (maybeAdxBmi1Bmi2 != null) {
            run {
                val subSlice0 = r2
                try {
                    bnMulx4xMontGather5(subSlice0, a2, table2, n2, n0, numLimbs, power)
                } finally {
                    for (subIdx0 in r1.indices) r1[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
                }
            }
        } else {
            run {
                val subSlice0 = r2
                try {
                    bnMul4xMontGather5(subSlice0, a2, table2, n2, n0, numLimbs, power)
                } finally {
                    for (subIdx0 in r1.indices) r1[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
                }
            }
        }
        Result.Ok<Unit, LimbSliceError>(Unit)
    }
}

// SAFETY: `power` must be less than 32.
public fun power5Amm(inOut: AsChunksMut<Limb>, table: AsChunks<Limb>, n: AsChunks<Limb>, n0: N0, power: Window, maybeAdxBmi1Bmi2: Triple<Adx, Bmi1, Bmi2>?): Result<Unit, LimbSliceError> {
    fun bnPower5Nohw(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) = power5AmmExternBnPower5Nohw(rp, ap, table1, np, n01, num, power1)

    fun bnPowerx5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) = power5AmmExternBnPowerx5(rp, ap, table1, np, n01, num, power1)
    return withStackFrame { stackFrame ->
        val numLimbs =
            when (val tryResult = checkCommonWithN(inOut.asRef(), table, n)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, LimbSliceError>(tryResult.errValue())
            }
        val inOut1 = inOut.asFlattenedMut()
        val r = stackFrame.allocMutPtr(inOut1)
        val a = stackFrame.allocPtr(inOut1)
        val table1 = table.asFlattened()
        val table2 = stackFrame.allocPtr(table1)
        val n1 = n.asFlattened()
        val n2 = stackFrame.allocPtr(n1)
        // SAFETY: We cannot assert that `power` is in range because it is secret.
        // Note: Create a `Window5` type that is guaranteed to be in range.
        if (maybeAdxBmi1Bmi2 != null) {
            run {
                val subSlice0 = r
                try {
                    bnPowerx5(subSlice0, a, table2, n2, n0, numLimbs, power)
                } finally {
                    for (subIdx0 in inOut1.indices) inOut1[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
                }
            }
        } else {
            run {
                val subSlice0 = r
                try {
                    bnPower5Nohw(subSlice0, a, table2, n2, n0, numLimbs, power)
                } finally {
                    for (subIdx0 in inOut1.indices) inOut1[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
                }
            }
        }
        Result.Ok<Unit, LimbSliceError>(Unit)
    }
}

// Helps the compiler will be able to hoist all of these checks out of the
// loops in the caller. Try to help the compiler by doing the checks
// consistently in each function and also by inlining this function and all the
// callers.
internal fun checkCommon(a: AsChunks<Limb>, table: AsChunks<Limb>): Result<NonZeroUsize, LimbSliceError> {
    check((table.asPtr().rawAddress.toUsize()) % 16u == 0u.toUsize())
    // According to BoringSSL.
    val a1 = a.asFlattened()
    val table1 = table.asFlattened()
    val numLimbs =
        when (val tryResult = (NonZeroUsize.new(a1.size.toUsize())?.let { Result.Ok<NonZeroUsize, LimbSliceError>(it) } ?: Result.Err<NonZeroUsize, LimbSliceError>(LimbSliceError.tooShort(a1.size.toUsize())))) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<NonZeroUsize, LimbSliceError>(tryResult.errValue())
        }
    if (numLimbs.get() > MAX_LIMBS) {
        return Result.Err<NonZeroUsize, LimbSliceError>(LimbSliceError.tooLong(a1.size.toUsize()))
    }
    if (numLimbs.get() * 32u != table1.size.toUsize()) {
        return Result.Err<NonZeroUsize, LimbSliceError>(LimbSliceError.lenMismatch(LenMismatchError.new(table1.size.toUsize())))
    }
    return Result.Ok<NonZeroUsize, LimbSliceError>(numLimbs)
}

internal fun checkCommonWithN(a: AsChunks<Limb>, table: AsChunks<Limb>, n: AsChunks<Limb>): Result<NonZeroUsize, LimbSliceError> {
    // Choose `a` instead of `n` so that every function starts with
    // `checkCommon` passing the exact same arguments, so that the compiler
    // can easily de-dupe the checks.
    val numLimbs =
        when (val tryResult = checkCommon(a, table)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<NonZeroUsize, LimbSliceError>(tryResult.errValue())
        }
    val n1 = n.asFlattened()
    if (n1.size.toUsize() != numLimbs.get()) {
        return Result.Err<NonZeroUsize, LimbSliceError>(LimbSliceError.lenMismatch(LenMismatchError.new(n1.size.toUsize())))
    }
    return Result.Ok<NonZeroUsize, LimbSliceError>(numLimbs)
}

internal expect fun mulMont54xExternBnMulx4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n2: ConstPtr, n01: N0, len: NonZeroSizeT)

internal expect fun mulMont54xExternBnMul4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n2: ConstPtr, n01: N0, len: NonZeroSizeT)

internal expect fun sqrMont5ExternBnSqr8xMont(rp: MutPtr, ap: ConstPtr, mulxAdxCapable: Limb, np: ConstPtr, n01: N0, num: NonZeroSizeT)

internal expect fun scatter5ExternBnScatter5(inp: ConstPtr, num: NonZeroSizeT, table1: MutPtr, power1: LeakyWindow)

internal expect fun gather5ExternBnGather5(out: MutPtr, num: NonZeroSizeT, table1: ConstPtr, power1: Window)

internal expect fun mulMontGather5AmmExternBnMul4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window)

internal expect fun mulMontGather5AmmExternBnMulx4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window)

internal expect fun power5AmmExternBnPower5Nohw(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window)

internal expect fun power5AmmExternBnPowerx5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window)

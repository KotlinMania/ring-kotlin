// port-lint: source arithmetic/limbs/x86_64/mont.rs
package io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont

import io.github.kotlinmania.ring.arithmetic.LimbSliceError
import io.github.kotlinmania.ring.arithmetic.MAX_LIMBS
import io.github.kotlinmania.ring.arithmetic.ffi.bnMulMontFfi
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices3
import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.cpu.intel.Adx
import io.github.kotlinmania.ring.cpu.intel.Bmi1
import io.github.kotlinmania.ring.cpu.intel.Bmi2
import io.github.kotlinmania.ring.error.LenMismatchError
import io.github.kotlinmania.ring.limb.LeakyWindow
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.limb.Window
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.AsChunksMut
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.asRef
import io.github.kotlinmania.rustlang.core.ptr.mutptr.asRef
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr

public fun interface FnCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr, b: ConstPtr, n: ConstPtr, n0: N0, len: NonZeroSizeT)
}

public val C_512_IS_LIMB_BITS_TIMES_8: Unit = check(8 * 64u == 512)

public fun mulMont5(r: AsChunksMut<Limb>, a: AsChunks<Limb>, b: AsChunks<Limb>, m: AsChunks<Limb>, n0: N0, maybeAdxBmi2: Pair<Adx, Bmi2>?): Result<Unit, LimbSliceError> = mulMont54x(Triple(r.asFlattenedMut(), a.asFlattened(), b.asFlattened()), m, n0, maybeAdxBmi2)

public val MIN_4X: Int = 8

public fun mulMont54x(inOut: AliasingSlices3<Limb>, n: AsChunks<Limb>, n0: N0, maybeAdxBmi2: Pair<Adx, Bmi2>?): Result<Unit, LimbSliceError> {
    val MOD_4X: Int = 4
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
            bnMulMontFfi<Unit>(inOut, n, n0, Unit, ::bnMul4xMont, MIN_4X, MOD_4X)
        }
    }
}

public fun sqrMont5(inOut: AsChunksMut<Limb>, n: AsChunks<Limb>, n0: N0, maybeAdxBmi2: Pair<Adx, Bmi2>?): Result<Unit, LimbSliceError> {
    fun bnSqr8xMont(rp: MutPtr, ap: ConstPtr, mulxAdxCapable: Limb, np: ConstPtr, n01: N0, num: NonZeroSizeT) = sqrMont5ExternBnSqr8xMont(rp, ap, mulxAdxCapable, np, n01, num)
    val inOut1 = inOut.asFlattenedMut()
    val n1 = n.asFlattened()
    val numLimbs =
        when (val tryResult = NonZeroUsize.new(n1.size).okOrElse({ LimbSliceError.tooShort(n1.size) })) {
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
            null -> LeakyWord.from(false)
            else -> LeakyWord.from(true)
        }
    return inOut1
        .withNonDanglingNonNullPointersRa(numLimbs, { r, a ->
            val n2 = n1.asPtr()
            // Non-dangling because numLimbs > 0.
            bnSqr8xMont(r, a, mulxAdxCapable, n2, n0, numLimbs)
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
    bnScatter5(a1.asPtr(), numLimbs, table1.asMutPtr(), power)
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
    bnGather5(r1.asMutPtr(), numLimbs, table1.asPtr(), power)
    return Result.Ok<Unit, LimbSliceError>(Unit)
}

// SAFETY: `power` must be less than 32.
public fun mulMontGather5Amm(r: AsChunksMut<Limb>, a: AsChunks<Limb>, table: AsChunks<Limb>, n: AsChunks<Limb>, n0: N0, power: Window, maybeAdxBmi1Bmi2: Triple<Adx, Bmi1, Bmi2>?): Result<Unit, LimbSliceError> {
    fun bnMul4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) = mulMontGather5AmmExternBnMul4xMontGather5(rp, ap, table1, np, n01, num, power1)

    fun bnMulx4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) = mulMontGather5AmmExternBnMulx4xMontGather5(rp, ap, table1, np, n01, num, power1)
    val numLimbs =
        when (val tryResult = checkCommonWithN(r.asRef(), table, n)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, LimbSliceError>(tryResult.errValue())
        }
    val a1 = a.asFlattened()
    if (a1.size != numLimbs.get()) {
        return Result.Err<Unit, LimbSliceError>(LimbSliceError.lenMismatch(LenMismatchError.new(a1.size)))
    }
    val r1 = r.asFlattenedMut()
    val r2 = r1.asMutPtr()
    val a2 = a1.asPtr()
    val table1 = table.asFlattened()
    val table2 = table1.asPtr()
    val n1 = n.asFlattened()
    val n2 = n1.asPtr()
    // SAFETY: We cannot assert that `power` is in range because it is secret.
    // Note: Create a `Window5` type that is guaranteed to be in range.
    if (maybeAdxBmi1Bmi2 != null) {
        bnMulx4xMontGather5(r2, a2, table2, n2, n0, numLimbs, power)
    } else {
        bnMul4xMontGather5(r2, a2, table2, n2, n0, numLimbs, power)
    }
    return Result.Ok<Unit, LimbSliceError>(Unit)
}

// SAFETY: `power` must be less than 32.
public fun power5Amm(inOut: AsChunksMut<Limb>, table: AsChunks<Limb>, n: AsChunks<Limb>, n0: N0, power: Window, maybeAdxBmi1Bmi2: Triple<Adx, Bmi1, Bmi2>?): Result<Unit, LimbSliceError> {
    fun bnPower5Nohw(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) = power5AmmExternBnPower5Nohw(rp, ap, table1, np, n01, num, power1)

    fun bnPowerx5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) = power5AmmExternBnPowerx5(rp, ap, table1, np, n01, num, power1)
    val numLimbs =
        when (val tryResult = checkCommonWithN(inOut.asRef(), table, n)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, LimbSliceError>(tryResult.errValue())
        }
    val inOut1 = inOut.asFlattenedMut()
    val r = inOut1.asMutPtr()
    val a = inOut1.asPtr()
    val table1 = table.asFlattened()
    val table2 = table1.asPtr()
    val n1 = n.asFlattened()
    val n2 = n1.asPtr()
    // SAFETY: We cannot assert that `power` is in range because it is secret.
    // Note: Create a `Window5` type that is guaranteed to be in range.
    if (maybeAdxBmi1Bmi2 != null) {
        bnPowerx5(r, a, table2, n2, n0, numLimbs, power)
    } else {
        bnPower5Nohw(r, a, table2, n2, n0, numLimbs, power)
    }
    return Result.Ok<Unit, LimbSliceError>(Unit)
}

// Helps the compiler will be able to hoist all of these checks out of the
// loops in the caller. Try to help the compiler by doing the checks
// consistently in each function and also by inlining this function and all the
// callers.
internal fun checkCommon(a: AsChunks<Limb>, table: AsChunks<Limb>): Result<NonZeroUsize, LimbSliceError> {
    check((table.asPtr().rawAddress.toInt()) % 16 == 0)
    // According to BoringSSL.
    val a1 = a.asFlattened()
    val table1 = table.asFlattened()
    val numLimbs =
        when (val tryResult = NonZeroUsize.new(a1.size).okOrElse({ LimbSliceError.tooShort(a1.size) })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<NonZeroUsize, LimbSliceError>(tryResult.errValue())
        }
    if (numLimbs.get() > MAX_LIMBS) {
        return Result.Err<NonZeroUsize, LimbSliceError>(LimbSliceError.tooLong(a1.size))
    }
    if (numLimbs.get() * 32 != table1.size) {
        return Result.Err<NonZeroUsize, LimbSliceError>(LimbSliceError.lenMismatch(LenMismatchError.new(table1.size)))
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
    if (n1.size != numLimbs.get()) {
        return Result.Err<NonZeroUsize, LimbSliceError>(LimbSliceError.lenMismatch(LenMismatchError.new(n1.size)))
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

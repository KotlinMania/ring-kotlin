@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont

import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5
import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5
import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5
import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw
import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5
import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5
import io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont.cinterop.ringArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.limb.LeakyWindow
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.limb.Window
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal fun sqrMont5ExternBnSqr8xMont(rp: MutPtr, ap: ConstPtr, mulxAdxCapable: Limb, np: ConstPtr, n01: ConstPtr, num: NonZeroSizeT) {
    ringArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont(rp.rawAddress.toCPointer<ByteVar>(), ap.rawAddress.toCPointer<ByteVar>(), mulxAdxCapable, np.rawAddress.toCPointer<ByteVar>(), n01.rawAddress.toCPointer<ByteVar>(), num.get().toULong())
}

internal fun scatter5ExternBnScatter5(inp: ConstPtr, num: NonZeroSizeT, table1: MutPtr, power1: LeakyWindow) {
    ringArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5(inp.rawAddress.toCPointer<ByteVar>(), num.get().toULong(), table1.rawAddress.toCPointer<ByteVar>(), power1)
}

internal fun gather5ExternBnGather5(out: MutPtr, num: NonZeroSizeT, table1: ConstPtr, power1: Window) {
    ringArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5(out.rawAddress.toCPointer<ByteVar>(), num.get().toULong(), table1.rawAddress.toCPointer<ByteVar>(), power1)
}

internal fun mulMontGather5AmmExternBnMul4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: ConstPtr, num: NonZeroSizeT, power1: Window) {
    ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5(rp.rawAddress.toCPointer<ByteVar>(), ap.rawAddress.toCPointer<ByteVar>(), table1.rawAddress.toCPointer<ByteVar>(), np.rawAddress.toCPointer<ByteVar>(), n01.rawAddress.toCPointer<ByteVar>(), num.get().toULong(), power1)
}

internal fun mulMontGather5AmmExternBnMulx4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: ConstPtr, num: NonZeroSizeT, power1: Window) {
    ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5(rp.rawAddress.toCPointer<ByteVar>(), ap.rawAddress.toCPointer<ByteVar>(), table1.rawAddress.toCPointer<ByteVar>(), np.rawAddress.toCPointer<ByteVar>(), n01.rawAddress.toCPointer<ByteVar>(), num.get().toULong(), power1)
}

internal fun power5AmmExternBnPower5Nohw(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: ConstPtr, num: NonZeroSizeT, power1: Window) {
    ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw(rp.rawAddress.toCPointer<ByteVar>(), ap.rawAddress.toCPointer<ByteVar>(), table1.rawAddress.toCPointer<ByteVar>(), np.rawAddress.toCPointer<ByteVar>(), n01.rawAddress.toCPointer<ByteVar>(), num.get().toULong(), power1)
}

internal fun power5AmmExternBnPowerx5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: ConstPtr, num: NonZeroSizeT, power1: Window) {
    ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5(rp.rawAddress.toCPointer<ByteVar>(), ap.rawAddress.toCPointer<ByteVar>(), table1.rawAddress.toCPointer<ByteVar>(), np.rawAddress.toCPointer<ByteVar>(), n01.rawAddress.toCPointer<ByteVar>(), num.get().toULong(), power1)
}

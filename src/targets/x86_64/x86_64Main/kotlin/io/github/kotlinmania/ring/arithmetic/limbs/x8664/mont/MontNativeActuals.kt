@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.limb.LeakyWindow
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.limb.Window
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ExperimentalForeignApi

internal fun sqrMont5ExternBnSqr8xMont(rp: MutPtr, ap: ConstPtr, mulxAdxCapable: Limb, np: ConstPtr, n01: ConstPtr, num: NonZeroSizeT) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for sqrMont5ExternBnSqr8xMont")
}

internal fun scatter5ExternBnScatter5(inp: ConstPtr, num: NonZeroSizeT, table1: MutPtr, power1: LeakyWindow) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for scatter5ExternBnScatter5")
}

internal fun gather5ExternBnGather5(out: MutPtr, num: NonZeroSizeT, table1: ConstPtr, power1: Window) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for gather5ExternBnGather5")
}

internal fun mulMontGather5AmmExternBnMul4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: ConstPtr, num: NonZeroSizeT, power1: Window) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for mulMontGather5AmmExternBnMul4xMontGather5")
}

internal fun mulMontGather5AmmExternBnMulx4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: ConstPtr, num: NonZeroSizeT, power1: Window) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for mulMontGather5AmmExternBnMulx4xMontGather5")
}

internal fun power5AmmExternBnPower5Nohw(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: ConstPtr, num: NonZeroSizeT, power1: Window) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for power5AmmExternBnPower5Nohw")
}

internal fun power5AmmExternBnPowerx5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: ConstPtr, num: NonZeroSizeT, power1: Window) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for power5AmmExternBnPowerx5")
}

@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.limbs.aarch64.mont

import io.github.kotlinmania.ring.arithmetic.limbs.aarch64.mont.cinterop.ringArithmeticLimbsAarch64MontAarch64mainSqrMont5ExternBnSqr8xMont
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal fun sqrMont5ExternBnSqr8xMont(rp: MutPtr, ap: ConstPtr, apAgain: ConstPtr, np: ConstPtr, n01: ConstPtr, num: NonZeroSizeT) {
    ringArithmeticLimbsAarch64MontAarch64mainSqrMont5ExternBnSqr8xMont(rp.rawAddress.toCPointer<ByteVar>(), ap.rawAddress.toCPointer<ByteVar>(), apAgain.rawAddress.toCPointer<ByteVar>(), np.rawAddress.toCPointer<ByteVar>(), n01.rawAddress.toCPointer<ByteVar>(), num.get().toULong())
}

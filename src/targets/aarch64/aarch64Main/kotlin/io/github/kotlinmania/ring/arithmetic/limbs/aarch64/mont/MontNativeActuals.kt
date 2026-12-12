@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.limbs.aarch64.mont

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ExperimentalForeignApi

internal fun sqrMont5ExternBnSqr8xMont(rp: MutPtr, ap: ConstPtr, apAgain: ConstPtr, np: ConstPtr, n01: ConstPtr, num: NonZeroSizeT) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for sqrMont5ExternBnSqr8xMont")
}

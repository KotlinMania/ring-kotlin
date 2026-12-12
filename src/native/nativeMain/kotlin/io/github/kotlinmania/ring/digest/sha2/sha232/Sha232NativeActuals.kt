@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.digest.sha2.sha232

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ExperimentalForeignApi

internal actual fun blockDataOrder32ExternSha256BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for blockDataOrder32ExternSha256BlockDataOrderNohw")
}

internal actual fun blockDataOrder32ExternSha256BlockDataOrderHw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for blockDataOrder32ExternSha256BlockDataOrderHw")
}

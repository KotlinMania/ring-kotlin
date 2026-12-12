@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.digest.sha2.sha264

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ExperimentalForeignApi

internal actual fun blockDataOrder64ExternSha512BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for blockDataOrder64ExternSha512BlockDataOrderNohw")
}

internal actual fun blockDataOrder64ExternSha512BlockDataOrderHw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for blockDataOrder64ExternSha512BlockDataOrderHw")
}

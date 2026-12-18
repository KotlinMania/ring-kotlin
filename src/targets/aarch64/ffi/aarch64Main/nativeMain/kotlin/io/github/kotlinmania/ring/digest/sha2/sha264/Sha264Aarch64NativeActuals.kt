@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.digest.sha2.sha264

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.digest.sha2.sha264.cinterop.ringDigestSha2Sha264Aarch64mainBlockDataOrder64ExternSha512BlockDataOrderHw
import io.github.kotlinmania.ring.digest.sha2.sha264.cinterop.ringDigestSha2Sha264Aarch64mainBlockDataOrder64ExternSha512BlockDataOrderNohw
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun blockDataOrder64ExternSha512BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    ringDigestSha2Sha264Aarch64mainBlockDataOrder64ExternSha512BlockDataOrderNohw(state1.rawAddress.toCPointer<ByteVar>(), data1.rawAddress.toCPointer<ByteVar>(), num.get().toULong())
}

internal actual fun blockDataOrder64ExternSha512BlockDataOrderHw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    ringDigestSha2Sha264Aarch64mainBlockDataOrder64ExternSha512BlockDataOrderHw(state1.rawAddress.toCPointer<ByteVar>(), data1.rawAddress.toCPointer<ByteVar>(), num.get().toULong())
}

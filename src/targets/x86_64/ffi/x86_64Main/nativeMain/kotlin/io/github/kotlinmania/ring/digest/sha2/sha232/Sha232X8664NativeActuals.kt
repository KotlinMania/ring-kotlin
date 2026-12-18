@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.digest.sha2.sha232

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.digest.sha2.sha232.cinterop.ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderAvx
import io.github.kotlinmania.ring.digest.sha2.sha232.cinterop.ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderHw
import io.github.kotlinmania.ring.digest.sha2.sha232.cinterop.ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderNohw
import io.github.kotlinmania.ring.digest.sha2.sha232.cinterop.ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderSsse3
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun blockDataOrder32ExternSha256BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderNohw(state1.rawAddress.toCPointer<ByteVar>(), data1.rawAddress.toCPointer<ByteVar>(), num.get().toULong())
}

internal actual fun blockDataOrder32ExternSha256BlockDataOrderSsse3(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderSsse3(state1.rawAddress.toCPointer<ByteVar>(), data1.rawAddress.toCPointer<ByteVar>(), num.get().toULong())
}

internal actual fun blockDataOrder32ExternSha256BlockDataOrderAvx(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderAvx(state1.rawAddress.toCPointer<ByteVar>(), data1.rawAddress.toCPointer<ByteVar>(), num.get().toULong())
}

internal actual fun blockDataOrder32ExternSha256BlockDataOrderHw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderHw(state1.rawAddress.toCPointer<ByteVar>(), data1.rawAddress.toCPointer<ByteVar>(), num.get().toULong())
}

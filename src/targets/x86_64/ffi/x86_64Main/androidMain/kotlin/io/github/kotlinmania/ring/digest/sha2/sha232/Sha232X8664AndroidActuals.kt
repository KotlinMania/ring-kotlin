@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.digest.sha2.sha232

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object DigestSha2Sha232X8664mainJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderNohw(state1: Long, data1: Long, num: Long)

    @JvmStatic
    external fun ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderSsse3(state1: Long, data1: Long, num: Long)

    @JvmStatic
    external fun ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderAvx(state1: Long, data1: Long, num: Long)

    @JvmStatic
    external fun ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderHw(state1: Long, data1: Long, num: Long)
}

internal actual fun blockDataOrder32ExternSha256BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    DigestSha2Sha232X8664mainJniBridge.ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderNohw(state1.rawAddress, data1.rawAddress, num.get().toLong())
}

internal actual fun blockDataOrder32ExternSha256BlockDataOrderSsse3(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    DigestSha2Sha232X8664mainJniBridge.ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderSsse3(state1.rawAddress, data1.rawAddress, num.get().toLong())
}

internal actual fun blockDataOrder32ExternSha256BlockDataOrderAvx(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    DigestSha2Sha232X8664mainJniBridge.ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderAvx(state1.rawAddress, data1.rawAddress, num.get().toLong())
}

internal actual fun blockDataOrder32ExternSha256BlockDataOrderHw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    DigestSha2Sha232X8664mainJniBridge.ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderHw(state1.rawAddress, data1.rawAddress, num.get().toLong())
}

@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.digest.sha2.sha264

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object DigestSha2Sha264Aarch64mainJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringDigestSha2Sha264Aarch64mainBlockDataOrder64ExternSha512BlockDataOrderNohw(state1: Long, data1: Long, num: Long)

    @JvmStatic
    external fun ringDigestSha2Sha264Aarch64mainBlockDataOrder64ExternSha512BlockDataOrderHw(state1: Long, data1: Long, num: Long)
}

internal actual fun blockDataOrder64ExternSha512BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    DigestSha2Sha264Aarch64mainJniBridge.ringDigestSha2Sha264Aarch64mainBlockDataOrder64ExternSha512BlockDataOrderNohw(state1.rawAddress, data1.rawAddress, num.get().toLong())
}

internal actual fun blockDataOrder64ExternSha512BlockDataOrderHw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    DigestSha2Sha264Aarch64mainJniBridge.ringDigestSha2Sha264Aarch64mainBlockDataOrder64ExternSha512BlockDataOrderHw(state1.rawAddress, data1.rawAddress, num.get().toLong())
}

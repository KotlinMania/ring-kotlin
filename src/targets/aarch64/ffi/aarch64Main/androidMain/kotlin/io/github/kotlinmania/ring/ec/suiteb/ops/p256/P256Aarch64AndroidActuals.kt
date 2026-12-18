@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops.p256

import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object EcSuitebOpsP256Aarch64mainJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringEcSuitebOpsP256Aarch64mainPointMulBaseVartimeExternP256PointMulBaseVartime(r: Long, gScalar1: Long)
}

internal actual fun pointMulBaseVartimeExternP256PointMulBaseVartime(r: MutPtr, gScalar1: ConstPtr) {
    EcSuitebOpsP256Aarch64mainJniBridge.ringEcSuitebOpsP256Aarch64mainPointMulBaseVartimeExternP256PointMulBaseVartime(r.rawAddress, gScalar1.rawAddress)
}

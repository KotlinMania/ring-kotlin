@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops.p256

import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object EcSuitebOpsP256JniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase(r: Long, gScalar1: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime(r: Long, gScalar1: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256P256MulMont(r: Long, a: Long, b: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256P256SqrMont(r: Long, a: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256P256PointAdd(r: Long, a: Long, b: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256P256PointMul(r: Long, pScalar: Long, pX: Long, pY: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256P256ScalarMulMont(r: Long, a: Long, b: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256P256ScalarSqrRepMont(r: Long, a: Long, rep: Long)
}

internal actual fun p256PointMulBaseImplExternP256PointMulBase(r: MutPtr, gScalar1: ConstPtr) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase(r.rawAddress, gScalar1.rawAddress)
}

internal actual fun pointMulBaseVartimeExternP256PointMulBaseVartime(r: MutPtr, gScalar1: ConstPtr) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime(r.rawAddress, gScalar1.rawAddress)
}

public actual fun p256MulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256P256MulMont(r.rawAddress, a.rawAddress, b.rawAddress)
}

public actual fun p256SqrMont(r: MutPtr, a: ConstPtr) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256P256SqrMont(r.rawAddress, a.rawAddress)
}

public actual fun p256PointAdd(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256P256PointAdd(r.rawAddress, a.rawAddress, b.rawAddress)
}

public actual fun p256PointMul(r: MutPtr, pScalar: ConstPtr, pX: ConstPtr, pY: ConstPtr) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256P256PointMul(r.rawAddress, pScalar.rawAddress, pX.rawAddress, pY.rawAddress)
}

public actual fun p256ScalarMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256P256ScalarMulMont(r.rawAddress, a.rawAddress, b.rawAddress)
}

public actual fun p256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256P256ScalarSqrRepMont(r.rawAddress, a.rawAddress, rep.toLong())
}

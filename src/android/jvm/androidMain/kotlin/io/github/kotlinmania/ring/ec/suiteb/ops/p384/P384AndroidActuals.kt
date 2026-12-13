@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops.p384

import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object EcSuitebOpsP384JniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringEcSuitebOpsP384P384ElemMulMont(r: Long, a: Long, b: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP384P384PointAdd(r: Long, a: Long, b: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP384P384PointMul(r: Long, pScalar: Long, pX: Long, pY: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP384P384ScalarMulMont(r: Long, a: Long, b: Long)
}

public actual fun p384ElemMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    EcSuitebOpsP384JniBridge.ringEcSuitebOpsP384P384ElemMulMont(r.rawAddress, a.rawAddress, b.rawAddress)
}

public actual fun p384PointAdd(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    EcSuitebOpsP384JniBridge.ringEcSuitebOpsP384P384PointAdd(r.rawAddress, a.rawAddress, b.rawAddress)
}

public actual fun p384PointMul(r: MutPtr, pScalar: ConstPtr, pX: ConstPtr, pY: ConstPtr) {
    EcSuitebOpsP384JniBridge.ringEcSuitebOpsP384P384PointMul(r.rawAddress, pScalar.rawAddress, pX.rawAddress, pY.rawAddress)
}

public actual fun p384ScalarMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    EcSuitebOpsP384JniBridge.ringEcSuitebOpsP384P384ScalarMulMont(r.rawAddress, a.rawAddress, b.rawAddress)
}

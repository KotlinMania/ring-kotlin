@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops

import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object EcSuitebOpsJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringEcSuitebOpsP384ElemSubTestExternP384ElemSub(r: Long, a: Long, b: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP384ElemDivBy2TestExternP384ElemDivBy2(r: Long, a: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP384ElemNegTestExternP384ElemNeg(r: Long, a: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256PointSumMixedTestExternP256PointAddAffine(r: Long, a: Long, b: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256PointDoubleTestExternP256PointDouble(r: Long, a: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP384PointDoubleTestExternP384PointDouble(r: Long, a: Long)
}

internal actual fun p384ElemSubTestExternP384ElemSub(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    EcSuitebOpsJniBridge.ringEcSuitebOpsP384ElemSubTestExternP384ElemSub(r.rawAddress, a.rawAddress, b.rawAddress)
}

internal actual fun p384ElemDivBy2TestExternP384ElemDivBy2(r: MutPtr, a: ConstPtr) {
    EcSuitebOpsJniBridge.ringEcSuitebOpsP384ElemDivBy2TestExternP384ElemDivBy2(r.rawAddress, a.rawAddress)
}

internal actual fun p384ElemNegTestExternP384ElemNeg(r: MutPtr, a: ConstPtr) {
    EcSuitebOpsJniBridge.ringEcSuitebOpsP384ElemNegTestExternP384ElemNeg(r.rawAddress, a.rawAddress)
}

internal actual fun p256ScalarSquareTestExternP256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for p256ScalarSquareTestExternP256ScalarSqrRepMont")
}

internal actual fun p256PointSumMixedTestExternP256PointAddAffine(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    EcSuitebOpsJniBridge.ringEcSuitebOpsP256PointSumMixedTestExternP256PointAddAffine(r.rawAddress, a.rawAddress, b.rawAddress)
}

internal actual fun p256PointDoubleTestExternP256PointDouble(r: MutPtr, a: ConstPtr) {
    EcSuitebOpsJniBridge.ringEcSuitebOpsP256PointDoubleTestExternP256PointDouble(r.rawAddress, a.rawAddress)
}

internal actual fun p384PointDoubleTestExternP384PointDouble(r: MutPtr, a: ConstPtr) {
    EcSuitebOpsJniBridge.ringEcSuitebOpsP384PointDoubleTestExternP384PointDouble(r.rawAddress, a.rawAddress)
}

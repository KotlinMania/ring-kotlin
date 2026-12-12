@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops

import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object EcSuitebOpsCommonTestJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(r: Long, a: Long, b: Long)

    @JvmStatic
    external fun ringEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(r: Long, a: Long)

    @JvmStatic
    external fun ringEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(r: Long, a: Long)

    @JvmStatic
    external fun ringEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(r: Long, a: Long, rep: Long)

    @JvmStatic
    external fun ringEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(r: Long, a: Long, b: Long)

    @JvmStatic
    external fun ringEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(r: Long, a: Long)

    @JvmStatic
    external fun ringEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(r: Long, a: Long)
}

internal actual fun p384ElemSubTestExternP384ElemSub(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    EcSuitebOpsCommonTestJniBridge.ringEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(r.rawAddress, a.rawAddress, b.rawAddress)
}

internal actual fun p384ElemDivBy2TestExternP384ElemDivBy2(r: MutPtr, a: ConstPtr) {
    EcSuitebOpsCommonTestJniBridge.ringEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(r.rawAddress, a.rawAddress)
}

internal actual fun p384ElemNegTestExternP384ElemNeg(r: MutPtr, a: ConstPtr) {
    EcSuitebOpsCommonTestJniBridge.ringEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(r.rawAddress, a.rawAddress)
}

internal actual fun p256ScalarSquareTestExternP256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord) {
    EcSuitebOpsCommonTestJniBridge.ringEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(r.rawAddress, a.rawAddress, rep.toLong())
}

internal actual fun p256PointSumMixedTestExternP256PointAddAffine(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    EcSuitebOpsCommonTestJniBridge.ringEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(r.rawAddress, a.rawAddress, b.rawAddress)
}

internal actual fun p256PointDoubleTestExternP256PointDouble(r: MutPtr, a: ConstPtr) {
    EcSuitebOpsCommonTestJniBridge.ringEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(r.rawAddress, a.rawAddress)
}

internal actual fun p384PointDoubleTestExternP384PointDouble(r: MutPtr, a: ConstPtr) {
    EcSuitebOpsCommonTestJniBridge.ringEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(r.rawAddress, a.rawAddress)
}

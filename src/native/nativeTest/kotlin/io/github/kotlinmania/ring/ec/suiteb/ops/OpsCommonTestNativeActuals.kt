@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops

import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.ring.ec.suiteb.ops.cinterop.ringEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble
import io.github.kotlinmania.ring.ec.suiteb.ops.cinterop.ringEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine
import io.github.kotlinmania.ring.ec.suiteb.ops.cinterop.ringEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont
import io.github.kotlinmania.ring.ec.suiteb.ops.cinterop.ringEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2
import io.github.kotlinmania.ring.ec.suiteb.ops.cinterop.ringEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg
import io.github.kotlinmania.ring.ec.suiteb.ops.cinterop.ringEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub
import io.github.kotlinmania.ring.ec.suiteb.ops.cinterop.ringEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun p384ElemSubTestExternP384ElemSub(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    ringEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b.rawAddress.toCPointer<ByteVar>())
}

internal actual fun p384ElemDivBy2TestExternP384ElemDivBy2(r: MutPtr, a: ConstPtr) {
    ringEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>())
}

internal actual fun p384ElemNegTestExternP384ElemNeg(r: MutPtr, a: ConstPtr) {
    ringEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>())
}

internal actual fun p256ScalarSquareTestExternP256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord) {
    ringEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), rep)
}

internal actual fun p256PointSumMixedTestExternP256PointAddAffine(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    ringEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b.rawAddress.toCPointer<ByteVar>())
}

internal actual fun p256PointDoubleTestExternP256PointDouble(r: MutPtr, a: ConstPtr) {
    ringEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>())
}

internal actual fun p384PointDoubleTestExternP384PointDouble(r: MutPtr, a: ConstPtr) {
    ringEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>())
}

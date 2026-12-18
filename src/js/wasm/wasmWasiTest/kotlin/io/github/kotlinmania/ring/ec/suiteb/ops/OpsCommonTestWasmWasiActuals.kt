@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.ec.suiteb.ops

import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.ring.withFunctionsCalledByC
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

// The C wrapper is import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub")
private external fun wasiRingEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(p0: Int, p1: Int, p2: Int)

internal actual fun p384ElemSubTestExternP384ElemSub(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    withFunctionsCalledByC { wasiRingEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(r.rawAddress.toInt(), a.rawAddress.toInt(), b.rawAddress.toInt()) }
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2")
private external fun wasiRingEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(p0: Int, p1: Int)

internal actual fun p384ElemDivBy2TestExternP384ElemDivBy2(r: MutPtr, a: ConstPtr) {
    withFunctionsCalledByC { wasiRingEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(r.rawAddress.toInt(), a.rawAddress.toInt()) }
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg")
private external fun wasiRingEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(p0: Int, p1: Int)

internal actual fun p384ElemNegTestExternP384ElemNeg(r: MutPtr, a: ConstPtr) {
    withFunctionsCalledByC { wasiRingEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(r.rawAddress.toInt(), a.rawAddress.toInt()) }
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont")
private external fun wasiRingEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(p0: Int, p1: Int, p2: Long)

internal actual fun p256ScalarSquareTestExternP256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord) {
    withFunctionsCalledByC { wasiRingEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(r.rawAddress.toInt(), a.rawAddress.toInt(), rep.toLong()) }
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine")
private external fun wasiRingEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(p0: Int, p1: Int, p2: Int)

internal actual fun p256PointSumMixedTestExternP256PointAddAffine(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    withFunctionsCalledByC { wasiRingEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(r.rawAddress.toInt(), a.rawAddress.toInt(), b.rawAddress.toInt()) }
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble")
private external fun wasiRingEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(p0: Int, p1: Int)

internal actual fun p256PointDoubleTestExternP256PointDouble(r: MutPtr, a: ConstPtr) {
    withFunctionsCalledByC { wasiRingEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(r.rawAddress.toInt(), a.rawAddress.toInt()) }
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble")
private external fun wasiRingEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(p0: Int, p1: Int)

internal actual fun p384PointDoubleTestExternP384PointDouble(r: MutPtr, a: ConstPtr) {
    withFunctionsCalledByC { wasiRingEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(r.rawAddress.toInt(), a.rawAddress.toInt()) }
}

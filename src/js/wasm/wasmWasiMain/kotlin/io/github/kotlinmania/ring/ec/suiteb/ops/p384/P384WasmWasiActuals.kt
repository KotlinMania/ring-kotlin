@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.ec.suiteb.ops.p384

import io.github.kotlinmania.ring.withFunctionsCalledByC
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

// The C wrapper is import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsP384P384ElemMulMont")
private external fun wasiRingEcSuitebOpsP384P384ElemMulMont(p0: Int, p1: Int, p2: Int)

public actual fun p384ElemMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    withFunctionsCalledByC { wasiRingEcSuitebOpsP384P384ElemMulMont(r.rawAddress.toInt(), a.rawAddress.toInt(), b.rawAddress.toInt()) }
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsP384P384PointAdd")
private external fun wasiRingEcSuitebOpsP384P384PointAdd(p0: Int, p1: Int, p2: Int)

public actual fun p384PointAdd(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    withFunctionsCalledByC { wasiRingEcSuitebOpsP384P384PointAdd(r.rawAddress.toInt(), a.rawAddress.toInt(), b.rawAddress.toInt()) }
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsP384P384PointMul")
private external fun wasiRingEcSuitebOpsP384P384PointMul(p0: Int, p1: Int, p2: Int, p3: Int)

public actual fun p384PointMul(r: MutPtr, pScalar: ConstPtr, pX: ConstPtr, pY: ConstPtr) {
    withFunctionsCalledByC { wasiRingEcSuitebOpsP384P384PointMul(r.rawAddress.toInt(), pScalar.rawAddress.toInt(), pX.rawAddress.toInt(), pY.rawAddress.toInt()) }
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsP384P384ScalarMulMont")
private external fun wasiRingEcSuitebOpsP384P384ScalarMulMont(p0: Int, p1: Int, p2: Int)

public actual fun p384ScalarMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    withFunctionsCalledByC { wasiRingEcSuitebOpsP384P384ScalarMulMont(r.rawAddress.toInt(), a.rawAddress.toInt(), b.rawAddress.toInt()) }
}

@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.ec.suiteb.ops.p256

import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase")
private external fun wasiRingEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase(p0: Int, p1: Int)

internal actual fun p256PointMulBaseImplExternP256PointMulBase(r: MutPtr, gScalar1: ConstPtr) {
    wasiRingEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase(r.rawAddress.toInt(), gScalar1.rawAddress.toInt())
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime")
private external fun wasiRingEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime(p0: Int, p1: Int)

internal actual fun pointMulBaseVartimeExternP256PointMulBaseVartime(r: MutPtr, gScalar1: ConstPtr) {
    wasiRingEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime(r.rawAddress.toInt(), gScalar1.rawAddress.toInt())
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsP256P256MulMont")
private external fun wasiRingEcSuitebOpsP256P256MulMont(p0: Int, p1: Int, p2: Int)

public actual fun p256MulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    wasiRingEcSuitebOpsP256P256MulMont(r.rawAddress.toInt(), a.rawAddress.toInt(), b.rawAddress.toInt())
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsP256P256SqrMont")
private external fun wasiRingEcSuitebOpsP256P256SqrMont(p0: Int, p1: Int)

public actual fun p256SqrMont(r: MutPtr, a: ConstPtr) {
    wasiRingEcSuitebOpsP256P256SqrMont(r.rawAddress.toInt(), a.rawAddress.toInt())
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsP256P256PointAdd")
private external fun wasiRingEcSuitebOpsP256P256PointAdd(p0: Int, p1: Int, p2: Int)

public actual fun p256PointAdd(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    wasiRingEcSuitebOpsP256P256PointAdd(r.rawAddress.toInt(), a.rawAddress.toInt(), b.rawAddress.toInt())
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsP256P256PointMul")
private external fun wasiRingEcSuitebOpsP256P256PointMul(p0: Int, p1: Int, p2: Int, p3: Int)

public actual fun p256PointMul(r: MutPtr, pScalar: ConstPtr, pX: ConstPtr, pY: ConstPtr) {
    wasiRingEcSuitebOpsP256P256PointMul(r.rawAddress.toInt(), pScalar.rawAddress.toInt(), pX.rawAddress.toInt(), pY.rawAddress.toInt())
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsP256P256ScalarMulMont")
private external fun wasiRingEcSuitebOpsP256P256ScalarMulMont(p0: Int, p1: Int, p2: Int)

public actual fun p256ScalarMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    wasiRingEcSuitebOpsP256P256ScalarMulMont(r.rawAddress.toInt(), a.rawAddress.toInt(), b.rawAddress.toInt())
}

@kotlin.wasm.WasmImport("ring", "ringEcSuitebOpsP256P256ScalarSqrRepMont")
private external fun wasiRingEcSuitebOpsP256P256ScalarSqrRepMont(p0: Int, p1: Int, p2: Long)

public actual fun p256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord) {
    wasiRingEcSuitebOpsP256P256ScalarSqrRepMont(r.rawAddress.toInt(), a.rawAddress.toInt(), rep.toLong())
}

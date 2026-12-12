@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.ec.suiteb.ops.p384

import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

// The host must provide the C companion wrapper exports in import module ring.
public actual fun p384ElemMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcSuitebOpsP384P384ElemMulMont")
}

public actual fun p384PointAdd(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcSuitebOpsP384P384PointAdd")
}

public actual fun p384PointMul(r: MutPtr, pScalar: ConstPtr, pX: ConstPtr, pY: ConstPtr) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcSuitebOpsP384P384PointMul")
}

public actual fun p384ScalarMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcSuitebOpsP384P384ScalarMulMont")
}

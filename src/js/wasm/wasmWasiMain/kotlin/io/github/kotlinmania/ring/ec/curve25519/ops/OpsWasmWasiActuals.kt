@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.ops

import io.github.kotlinmania.ring.bssl.Result
import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

// The host must provide the C companion wrapper exports in import module ring.
internal actual fun fromScalarmultBaseExternX25519GeScalarmultBase(h: ExtPoint, a: Scalar, hasFe25519Adx: CInt) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase")
}

public actual fun x25519FeInvert(out: Elem<T>, z: ConstPtr) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcCurve25519OpsX25519FeInvert")
}

public actual fun x25519FeIsnegative(elem: ConstPtr): UByte =
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcCurve25519OpsX25519FeIsnegative")

public actual fun x25519FeMulTtt(h: Elem<T>, f: ConstPtr, g: ConstPtr) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcCurve25519OpsX25519FeMulTtt")
}

public actual fun x25519FeNeg(f: Elem<T>) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcCurve25519OpsX25519FeNeg")
}

public actual fun x25519FeTobytes(bytes: EncodedPoint, elem: ConstPtr) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcCurve25519OpsX25519FeTobytes")
}

public actual fun x25519GeFrombytesVartime(h: ExtPoint, s: EncodedPoint): Result =
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringEcCurve25519OpsX25519GeFrombytesVartime")

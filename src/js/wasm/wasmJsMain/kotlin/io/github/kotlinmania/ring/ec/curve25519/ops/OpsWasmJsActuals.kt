@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.ops

import io.github.kotlinmania.ring.bssl.Result
import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

@JsFun("() => { if (typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_ring = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_ring = null; return false; } try { globalThis.__km_napi_ring = req('@kotlinmania/ring-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_ring = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_ring = null; return false; }")
private external fun initEcCurve25519OpsNapiAddon(): Boolean

private val ecCurve25519OpsNapiAvailable: Boolean = initEcCurve25519OpsNapiAddon()

@JsFun("(p0) => globalThis.__km_napi_ring.ringEcCurve25519OpsX25519FeIsnegative(p0)")
private external fun wasmRingEcCurve25519OpsX25519FeIsnegative(p0: String): Int

@JsFun("(p0, p1) => globalThis.__km_napi_ring.ringEcCurve25519OpsX25519FeTobytes(p0, p1)")
private external fun wasmRingEcCurve25519OpsX25519FeTobytes(p0: String, p1: String)

internal actual fun fromScalarmultBaseExternX25519GeScalarmultBase(h: ExtPoint, a: Scalar, hasFe25519Adx: CInt) {
    throw UnsupportedOperationException("Native FFI addon is not available")
}

public actual fun x25519FeInvert(out: Elem<T>, z: ConstPtr) {
    throw UnsupportedOperationException("Native FFI addon is not available")
}

public actual fun x25519FeIsnegative(elem: ConstPtr): UByte =
    if (ecCurve25519OpsNapiAvailable) wasmRingEcCurve25519OpsX25519FeIsnegative(elem.rawAddress.toString()).toUByte() else throw UnsupportedOperationException("Native FFI addon is not available")

public actual fun x25519FeMulTtt(h: Elem<T>, f: ConstPtr, g: ConstPtr) {
    throw UnsupportedOperationException("Native FFI addon is not available")
}

public actual fun x25519FeNeg(f: Elem<T>) {
    throw UnsupportedOperationException("Native FFI addon is not available")
}

public actual fun x25519FeTobytes(bytes: EncodedPoint, elem: ConstPtr) {
    if (!(ecCurve25519OpsNapiAvailable)) throw UnsupportedOperationException("Native FFI addon is not available")
    val bytesLayout = PrimitiveArrayLayouts.uByteArray(bytes.size)
    val bytesSize = maxOf(1L, bytesLayout.sizeBytes)
    val bytesAlign = maxOf(1L, bytesLayout.alignBytes)
    var bytesAddr = 0L
    try {
        bytesAddr = kmAlloc(bytesSize, bytesAlign)
        bytesLayout.writeNative(bytesAddr, bytes)
        wasmRingEcCurve25519OpsX25519FeTobytes(bytesAddr.toString(), elem.rawAddress.toString())
        val bytesAfter = bytesLayout.readNative(bytesAddr)
        bytesAfter.copyInto(bytes)
    } finally {
        if (bytesAddr != 0L) kmDealloc(bytesAddr, bytesSize, bytesAlign)
    }
}

public actual fun x25519GeFrombytesVartime(h: ExtPoint, s: EncodedPoint): Result =
    throw UnsupportedOperationException("Native FFI addon is not available")

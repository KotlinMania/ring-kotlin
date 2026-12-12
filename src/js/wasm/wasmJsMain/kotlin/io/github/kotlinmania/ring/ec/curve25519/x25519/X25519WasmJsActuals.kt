@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

@JsFun("() => { if (typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_ring = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_ring = null; return false; } try { globalThis.__km_napi_ring = req('@kotlinmania/ring-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_ring = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_ring = null; return false; }")
private external fun initEcCurve25519X25519NapiAddon(): Boolean

private val ecCurve25519X25519NapiAvailable: Boolean = initEcCurve25519X25519NapiAddon()

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(p0, p1, p2)")
private external fun wasmRingEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(p0: String, p1: String, p2: Int)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(p0, p1, p2)")
private external fun wasmRingEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(p0: String, p1: String, p2: String)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(p0, p1, p2)")
private external fun wasmRingEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(p0: String, p1: String, p2: String)

internal actual fun x25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut: PublicKey, privateKey1: ConstPtr, useAdx: CInt) {
    if (ecCurve25519X25519NapiAvailable) {
        wasmRingEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut.rawAddress.toString(), privateKey1.rawAddress.toString(), useAdx)
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun scalarMultExternX25519ScalarMultGenericMasked(out2: EncodedPoint, scalar1: ConstPtr, point1: ConstPtr) {
    if (ecCurve25519X25519NapiAvailable) {
        wasmRingEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(out2.rawAddress.toString(), scalar1.rawAddress.toString(), point1.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun scalarMultExternX25519ScalarMultAdx(out2: EncodedPoint, scalar1: ConstPtr, point1: ConstPtr) {
    if (ecCurve25519X25519NapiAvailable) {
        wasmRingEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(out2.rawAddress.toString(), scalar1.rawAddress.toString(), point1.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

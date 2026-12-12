@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.suiteb.ops.p384

import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

@JsFun("() => { if (typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_ring = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_ring = null; return false; } try { globalThis.__km_napi_ring = req('@kotlinmania/ring-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_ring = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_ring = null; return false; }")
private external fun initEcSuitebOpsP384NapiAddon(): Boolean

private val ecSuitebOpsP384NapiAvailable: Boolean = initEcSuitebOpsP384NapiAddon()

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcSuitebOpsP384P384ElemMulMont(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsP384P384ElemMulMont(p0: String, p1: String, p2: String)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcSuitebOpsP384P384PointAdd(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsP384P384PointAdd(p0: String, p1: String, p2: String)

@JsFun("(p0, p1, p2, p3) => globalThis.__km_napi_ring.ringEcSuitebOpsP384P384PointMul(p0, p1, p2, p3)")
private external fun wasmRingEcSuitebOpsP384P384PointMul(p0: String, p1: String, p2: String, p3: String)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcSuitebOpsP384P384ScalarMulMont(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsP384P384ScalarMulMont(p0: String, p1: String, p2: String)

public actual fun p384ElemMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    if (ecSuitebOpsP384NapiAvailable) {
        wasmRingEcSuitebOpsP384P384ElemMulMont(r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

public actual fun p384PointAdd(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    if (ecSuitebOpsP384NapiAvailable) {
        wasmRingEcSuitebOpsP384P384PointAdd(r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

public actual fun p384PointMul(r: MutPtr, pScalar: ConstPtr, pX: ConstPtr, pY: ConstPtr) {
    if (ecSuitebOpsP384NapiAvailable) {
        wasmRingEcSuitebOpsP384P384PointMul(r.rawAddress.toString(), pScalar.rawAddress.toString(), pX.rawAddress.toString(), pY.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

public actual fun p384ScalarMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    if (ecSuitebOpsP384NapiAvailable) {
        wasmRingEcSuitebOpsP384P384ScalarMulMont(r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

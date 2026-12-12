@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.suiteb.ops.p256

import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

@JsFun("() => { if (typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_ring = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_ring = null; return false; } try { globalThis.__km_napi_ring = req('@kotlinmania/ring-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_ring = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_ring = null; return false; }")
private external fun initEcSuitebOpsP256NapiAddon(): Boolean

private val ecSuitebOpsP256NapiAvailable: Boolean = initEcSuitebOpsP256NapiAddon()

@JsFun("(p0, p1) => globalThis.__km_napi_ring.ringEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase(p0, p1)")
private external fun wasmRingEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase(p0: String, p1: String)

@JsFun("(p0, p1) => globalThis.__km_napi_ring.ringEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime(p0, p1)")
private external fun wasmRingEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime(p0: String, p1: String)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcSuitebOpsP256P256MulMont(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsP256P256MulMont(p0: String, p1: String, p2: String)

@JsFun("(p0, p1) => globalThis.__km_napi_ring.ringEcSuitebOpsP256P256SqrMont(p0, p1)")
private external fun wasmRingEcSuitebOpsP256P256SqrMont(p0: String, p1: String)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcSuitebOpsP256P256PointAdd(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsP256P256PointAdd(p0: String, p1: String, p2: String)

@JsFun("(p0, p1, p2, p3) => globalThis.__km_napi_ring.ringEcSuitebOpsP256P256PointMul(p0, p1, p2, p3)")
private external fun wasmRingEcSuitebOpsP256P256PointMul(p0: String, p1: String, p2: String, p3: String)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcSuitebOpsP256P256ScalarMulMont(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsP256P256ScalarMulMont(p0: String, p1: String, p2: String)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcSuitebOpsP256P256ScalarSqrRepMont(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsP256P256ScalarSqrRepMont(p0: String, p1: String, p2: String)

internal actual fun p256PointMulBaseImplExternP256PointMulBase(r: MutPtr, gScalar1: ConstPtr) {
    if (ecSuitebOpsP256NapiAvailable) {
        wasmRingEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase(r.rawAddress.toString(), gScalar1.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun pointMulBaseVartimeExternP256PointMulBaseVartime(r: MutPtr, gScalar1: ConstPtr) {
    if (ecSuitebOpsP256NapiAvailable) {
        wasmRingEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime(r.rawAddress.toString(), gScalar1.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

public actual fun p256MulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    if (ecSuitebOpsP256NapiAvailable) {
        wasmRingEcSuitebOpsP256P256MulMont(r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

public actual fun p256SqrMont(r: MutPtr, a: ConstPtr) {
    if (ecSuitebOpsP256NapiAvailable) {
        wasmRingEcSuitebOpsP256P256SqrMont(r.rawAddress.toString(), a.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

public actual fun p256PointAdd(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    if (ecSuitebOpsP256NapiAvailable) {
        wasmRingEcSuitebOpsP256P256PointAdd(r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

public actual fun p256PointMul(r: MutPtr, pScalar: ConstPtr, pX: ConstPtr, pY: ConstPtr) {
    if (ecSuitebOpsP256NapiAvailable) {
        wasmRingEcSuitebOpsP256P256PointMul(r.rawAddress.toString(), pScalar.rawAddress.toString(), pX.rawAddress.toString(), pY.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

public actual fun p256ScalarMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    if (ecSuitebOpsP256NapiAvailable) {
        wasmRingEcSuitebOpsP256P256ScalarMulMont(r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

public actual fun p256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord) {
    if (ecSuitebOpsP256NapiAvailable) {
        wasmRingEcSuitebOpsP256P256ScalarSqrRepMont(r.rawAddress.toString(), a.rawAddress.toString(), rep.toLong().toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

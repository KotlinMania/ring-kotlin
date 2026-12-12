@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.suiteb.ops

import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

@JsFun("() => { if (typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_ring = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_ring = null; return false; } try { globalThis.__km_napi_ring = req('@kotlinmania/ring-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_ring = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_ring = null; return false; }")
private external fun initEcSuitebOpsCommonTestNapiAddon(): Boolean

private val ecSuitebOpsCommonTestNapiAvailable: Boolean = initEcSuitebOpsCommonTestNapiAddon()

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(p0: String, p1: String, p2: String)

@JsFun("(p0, p1) => globalThis.__km_napi_ring.ringEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(p0, p1)")
private external fun wasmRingEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(p0: String, p1: String)

@JsFun("(p0, p1) => globalThis.__km_napi_ring.ringEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(p0, p1)")
private external fun wasmRingEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(p0: String, p1: String)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(p0: String, p1: String, p2: String)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(p0: String, p1: String, p2: String)

@JsFun("(p0, p1) => globalThis.__km_napi_ring.ringEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(p0, p1)")
private external fun wasmRingEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(p0: String, p1: String)

@JsFun("(p0, p1) => globalThis.__km_napi_ring.ringEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(p0, p1)")
private external fun wasmRingEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(p0: String, p1: String)

internal actual fun p384ElemSubTestExternP384ElemSub(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    if (ecSuitebOpsCommonTestNapiAvailable) {
        wasmRingEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun p384ElemDivBy2TestExternP384ElemDivBy2(r: MutPtr, a: ConstPtr) {
    if (ecSuitebOpsCommonTestNapiAvailable) {
        wasmRingEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(r.rawAddress.toString(), a.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun p384ElemNegTestExternP384ElemNeg(r: MutPtr, a: ConstPtr) {
    if (ecSuitebOpsCommonTestNapiAvailable) {
        wasmRingEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(r.rawAddress.toString(), a.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun p256ScalarSquareTestExternP256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord) {
    if (ecSuitebOpsCommonTestNapiAvailable) {
        wasmRingEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(r.rawAddress.toString(), a.rawAddress.toString(), rep.toLong().toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun p256PointSumMixedTestExternP256PointAddAffine(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    if (ecSuitebOpsCommonTestNapiAvailable) {
        wasmRingEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun p256PointDoubleTestExternP256PointDouble(r: MutPtr, a: ConstPtr) {
    if (ecSuitebOpsCommonTestNapiAvailable) {
        wasmRingEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(r.rawAddress.toString(), a.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun p384PointDoubleTestExternP384PointDouble(r: MutPtr, a: ConstPtr) {
    if (ecSuitebOpsCommonTestNapiAvailable) {
        wasmRingEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(r.rawAddress.toString(), a.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

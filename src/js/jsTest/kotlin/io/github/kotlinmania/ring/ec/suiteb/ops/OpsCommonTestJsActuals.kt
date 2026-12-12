@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops

import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private val ecSuitebOpsCommonTestNapiAddon: dynamic =
    js("(function() { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; })()")

internal actual fun p384ElemSubTestExternP384ElemSub(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    if (ecSuitebOpsCommonTestNapiAddon != null) {
        ecSuitebOpsCommonTestNapiAddon.ringEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun p384ElemDivBy2TestExternP384ElemDivBy2(r: MutPtr, a: ConstPtr) {
    if (ecSuitebOpsCommonTestNapiAddon != null) {
        ecSuitebOpsCommonTestNapiAddon.ringEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(r.rawAddress.toString(), a.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun p384ElemNegTestExternP384ElemNeg(r: MutPtr, a: ConstPtr) {
    if (ecSuitebOpsCommonTestNapiAddon != null) {
        ecSuitebOpsCommonTestNapiAddon.ringEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(r.rawAddress.toString(), a.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun p256ScalarSquareTestExternP256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord) {
    if (ecSuitebOpsCommonTestNapiAddon != null) {
        ecSuitebOpsCommonTestNapiAddon.ringEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(r.rawAddress.toString(), a.rawAddress.toString(), rep.toLong().toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun p256PointSumMixedTestExternP256PointAddAffine(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    if (ecSuitebOpsCommonTestNapiAddon != null) {
        ecSuitebOpsCommonTestNapiAddon.ringEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun p256PointDoubleTestExternP256PointDouble(r: MutPtr, a: ConstPtr) {
    if (ecSuitebOpsCommonTestNapiAddon != null) {
        ecSuitebOpsCommonTestNapiAddon.ringEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(r.rawAddress.toString(), a.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun p384PointDoubleTestExternP384PointDouble(r: MutPtr, a: ConstPtr) {
    if (ecSuitebOpsCommonTestNapiAddon != null) {
        ecSuitebOpsCommonTestNapiAddon.ringEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(r.rawAddress.toString(), a.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

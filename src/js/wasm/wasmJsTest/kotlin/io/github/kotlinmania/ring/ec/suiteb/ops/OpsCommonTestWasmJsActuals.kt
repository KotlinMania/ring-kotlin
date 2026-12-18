@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.suiteb.ops

import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} try { var nested = req('@kotlinmania/ring-native-bindings/node-ring/index.js'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = nested; return nested; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadEcSuitebOpsCommonTestNapiAddon(): JsAny?

private val ecSuitebOpsCommonTestNapiAddon: JsAny? = loadEcSuitebOpsCommonTestNapiAddon()

@JsFun("(addon, p0, p1, p2) => addon.ringEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(addon: JsAny?, p0: String, p1: String, p2: String)

@JsFun("(addon, p0, p1) => addon.ringEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(p0, p1)")
private external fun wasmRingEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(addon: JsAny?, p0: String, p1: String)

@JsFun("(addon, p0, p1) => addon.ringEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(p0, p1)")
private external fun wasmRingEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(addon: JsAny?, p0: String, p1: String)

@JsFun("(addon, p0, p1, p2) => addon.ringEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(addon: JsAny?, p0: String, p1: String, p2: String)

@JsFun("(addon, p0, p1, p2) => addon.ringEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(addon: JsAny?, p0: String, p1: String, p2: String)

@JsFun("(addon, p0, p1) => addon.ringEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(p0, p1)")
private external fun wasmRingEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(addon: JsAny?, p0: String, p1: String)

@JsFun("(addon, p0, p1) => addon.ringEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(p0, p1)")
private external fun wasmRingEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(addon: JsAny?, p0: String, p1: String)

internal actual fun p384ElemSubTestExternP384ElemSub(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    wasmRingEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(ecSuitebOpsCommonTestNapiAddon, r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
}

internal actual fun p384ElemDivBy2TestExternP384ElemDivBy2(r: MutPtr, a: ConstPtr) {
    wasmRingEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(ecSuitebOpsCommonTestNapiAddon, r.rawAddress.toString(), a.rawAddress.toString())
}

internal actual fun p384ElemNegTestExternP384ElemNeg(r: MutPtr, a: ConstPtr) {
    wasmRingEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(ecSuitebOpsCommonTestNapiAddon, r.rawAddress.toString(), a.rawAddress.toString())
}

internal actual fun p256ScalarSquareTestExternP256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord) {
    wasmRingEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(ecSuitebOpsCommonTestNapiAddon, r.rawAddress.toString(), a.rawAddress.toString(), rep.toLong().toString())
}

internal actual fun p256PointSumMixedTestExternP256PointAddAffine(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    wasmRingEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(ecSuitebOpsCommonTestNapiAddon, r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
}

internal actual fun p256PointDoubleTestExternP256PointDouble(r: MutPtr, a: ConstPtr) {
    wasmRingEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(ecSuitebOpsCommonTestNapiAddon, r.rawAddress.toString(), a.rawAddress.toString())
}

internal actual fun p384PointDoubleTestExternP384PointDouble(r: MutPtr, a: ConstPtr) {
    wasmRingEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(ecSuitebOpsCommonTestNapiAddon, r.rawAddress.toString(), a.rawAddress.toString())
}

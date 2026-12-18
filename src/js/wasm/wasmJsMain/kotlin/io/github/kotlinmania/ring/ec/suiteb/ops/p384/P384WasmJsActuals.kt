@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.suiteb.ops.p384

import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} try { var nested = req('@kotlinmania/ring-native-bindings/node-ring/index.js'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = nested; return nested; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadEcSuitebOpsP384NapiAddon(): JsAny?

private val ecSuitebOpsP384NapiAddon: JsAny? = loadEcSuitebOpsP384NapiAddon()

@JsFun("(addon, p0, p1, p2) => addon.ringEcSuitebOpsP384P384ElemMulMont(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsP384P384ElemMulMont(addon: JsAny?, p0: String, p1: String, p2: String)

@JsFun("(addon, p0, p1, p2) => addon.ringEcSuitebOpsP384P384PointAdd(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsP384P384PointAdd(addon: JsAny?, p0: String, p1: String, p2: String)

@JsFun("(addon, p0, p1, p2, p3) => addon.ringEcSuitebOpsP384P384PointMul(p0, p1, p2, p3)")
private external fun wasmRingEcSuitebOpsP384P384PointMul(addon: JsAny?, p0: String, p1: String, p2: String, p3: String)

@JsFun("(addon, p0, p1, p2) => addon.ringEcSuitebOpsP384P384ScalarMulMont(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsP384P384ScalarMulMont(addon: JsAny?, p0: String, p1: String, p2: String)

public actual fun p384ElemMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    wasmRingEcSuitebOpsP384P384ElemMulMont(ecSuitebOpsP384NapiAddon, r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
}

public actual fun p384PointAdd(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    wasmRingEcSuitebOpsP384P384PointAdd(ecSuitebOpsP384NapiAddon, r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
}

public actual fun p384PointMul(r: MutPtr, pScalar: ConstPtr, pX: ConstPtr, pY: ConstPtr) {
    wasmRingEcSuitebOpsP384P384PointMul(ecSuitebOpsP384NapiAddon, r.rawAddress.toString(), pScalar.rawAddress.toString(), pX.rawAddress.toString(), pY.rawAddress.toString())
}

public actual fun p384ScalarMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    wasmRingEcSuitebOpsP384P384ScalarMulMont(ecSuitebOpsP384NapiAddon, r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
}

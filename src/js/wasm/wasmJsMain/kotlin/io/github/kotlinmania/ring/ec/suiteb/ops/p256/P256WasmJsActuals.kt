@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.suiteb.ops.p256

import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadEcSuitebOpsP256NapiAddon(): JsAny?

private val ecSuitebOpsP256NapiAddon: JsAny? = loadEcSuitebOpsP256NapiAddon()

@JsFun("(addon, p0, p1) => addon.ringEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase(p0, p1)")
private external fun wasmRingEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase(addon: JsAny?, p0: String, p1: String)

@JsFun("(addon, p0, p1) => addon.ringEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime(p0, p1)")
private external fun wasmRingEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime(addon: JsAny?, p0: String, p1: String)

@JsFun("(addon, p0, p1, p2) => addon.ringEcSuitebOpsP256P256MulMont(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsP256P256MulMont(addon: JsAny?, p0: String, p1: String, p2: String)

@JsFun("(addon, p0, p1) => addon.ringEcSuitebOpsP256P256SqrMont(p0, p1)")
private external fun wasmRingEcSuitebOpsP256P256SqrMont(addon: JsAny?, p0: String, p1: String)

@JsFun("(addon, p0, p1, p2) => addon.ringEcSuitebOpsP256P256PointAdd(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsP256P256PointAdd(addon: JsAny?, p0: String, p1: String, p2: String)

@JsFun("(addon, p0, p1, p2, p3) => addon.ringEcSuitebOpsP256P256PointMul(p0, p1, p2, p3)")
private external fun wasmRingEcSuitebOpsP256P256PointMul(addon: JsAny?, p0: String, p1: String, p2: String, p3: String)

@JsFun("(addon, p0, p1, p2) => addon.ringEcSuitebOpsP256P256ScalarMulMont(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsP256P256ScalarMulMont(addon: JsAny?, p0: String, p1: String, p2: String)

@JsFun("(addon, p0, p1, p2) => addon.ringEcSuitebOpsP256P256ScalarSqrRepMont(p0, p1, p2)")
private external fun wasmRingEcSuitebOpsP256P256ScalarSqrRepMont(addon: JsAny?, p0: String, p1: String, p2: String)

internal actual fun p256PointMulBaseImplExternP256PointMulBase(r: MutPtr, gScalar1: ConstPtr) {
    wasmRingEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase(ecSuitebOpsP256NapiAddon, r.rawAddress.toString(), gScalar1.rawAddress.toString())
}

internal actual fun pointMulBaseVartimeExternP256PointMulBaseVartime(r: MutPtr, gScalar1: ConstPtr) {
    wasmRingEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime(ecSuitebOpsP256NapiAddon, r.rawAddress.toString(), gScalar1.rawAddress.toString())
}

public actual fun p256MulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    wasmRingEcSuitebOpsP256P256MulMont(ecSuitebOpsP256NapiAddon, r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
}

public actual fun p256SqrMont(r: MutPtr, a: ConstPtr) {
    wasmRingEcSuitebOpsP256P256SqrMont(ecSuitebOpsP256NapiAddon, r.rawAddress.toString(), a.rawAddress.toString())
}

public actual fun p256PointAdd(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    wasmRingEcSuitebOpsP256P256PointAdd(ecSuitebOpsP256NapiAddon, r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
}

public actual fun p256PointMul(r: MutPtr, pScalar: ConstPtr, pX: ConstPtr, pY: ConstPtr) {
    wasmRingEcSuitebOpsP256P256PointMul(ecSuitebOpsP256NapiAddon, r.rawAddress.toString(), pScalar.rawAddress.toString(), pX.rawAddress.toString(), pY.rawAddress.toString())
}

public actual fun p256ScalarMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    wasmRingEcSuitebOpsP256P256ScalarMulMont(ecSuitebOpsP256NapiAddon, r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString())
}

public actual fun p256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord) {
    wasmRingEcSuitebOpsP256P256ScalarSqrRepMont(ecSuitebOpsP256NapiAddon, r.rawAddress.toString(), a.rawAddress.toString(), rep.toLong().toString())
}

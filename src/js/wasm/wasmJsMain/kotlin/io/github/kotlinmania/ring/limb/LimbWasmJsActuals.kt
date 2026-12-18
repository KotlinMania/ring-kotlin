@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.slice.get

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} try { var nested = req('@kotlinmania/ring-native-bindings/node-ring/index.js'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = nested; return nested; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadLimbNapiAddon(): JsAny?

private val limbNapiAddon: JsAny? = loadLimbNapiAddon()

@JsFun("(addon, p0, p1, p2) => addon.ringLimbLimbsLessThanLimbsExternLimbsLessThan(p0, p1, p2)")
private external fun wasmRingLimbLimbsLessThanLimbsExternLimbsLessThan(addon: JsAny?, p0: String, p1: String, p2: String): String

@JsFun("(addon, p0) => addon.ringLimbLimbIsZeroExternLimbIsZero(p0)")
private external fun wasmRingLimbLimbIsZeroExternLimbIsZero(addon: JsAny?, p0: String): String

@JsFun("(addon, p0, p1, p2) => addon.ringLimbLimbsReduceOnceExternLimbsReduceOnce(p0, p1, p2)")
private external fun wasmRingLimbLimbsReduceOnceExternLimbsReduceOnce(addon: JsAny?, p0: String, p1: String, p2: String)

@JsFun("(addon, p0, p1, p2, p3, p4) => addon.ringLimbLimbsAddAssignModExternLimbsAddMod(p0, p1, p2, p3, p4)")
private external fun wasmRingLimbLimbsAddAssignModExternLimbsAddMod(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String)

@JsFun("(addon, p0, p1, p2, p3) => addon.ringLimbLimbsDoubleModExternLimbsShlMod(p0, p1, p2, p3)")
private external fun wasmRingLimbLimbsDoubleModExternLimbsShlMod(addon: JsAny?, p0: String, p1: String, p2: String, p3: String)

@JsFun("(addon, p0, p1) => addon.ringLimbLimbShr(p0, p1)")
private external fun wasmRingLimbLimbShr(addon: JsAny?, p0: String, p1: String): String

internal actual fun limbsLessThanLimbsExternLimbsLessThan(a1: ConstPtr, b1: ConstPtr, numLimbs: NonZeroSizeT): LimbMask =
    LimbMask(wasmRingLimbLimbsLessThanLimbsExternLimbsLessThan(limbNapiAddon, a1.rawAddress.toString(), b1.rawAddress.toString(), numLimbs.get().toLong().toString()).toULong())

internal actual fun limbIsZeroExternLimbIsZero(limb1: Limb): LimbMask =
    LimbMask(wasmRingLimbLimbIsZeroExternLimbIsZero(limbNapiAddon, limb1.toLong().toString()).toULong())

internal actual fun limbsReduceOnceExternLimbsReduceOnce(r1: MutPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    wasmRingLimbLimbsReduceOnceExternLimbsReduceOnce(limbNapiAddon, r1.rawAddress.toString(), m1.rawAddress.toString(), numLimbs.get().toLong().toString())
}

internal actual fun limbsAddAssignModExternLimbsAddMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    wasmRingLimbLimbsAddAssignModExternLimbsAddMod(limbNapiAddon, r.rawAddress.toString(), a1.rawAddress.toString(), b1.rawAddress.toString(), m1.rawAddress.toString(), numLimbs.get().toLong().toString())
}

internal actual fun limbsDoubleModExternLimbsShlMod(r1: MutPtr, a: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    wasmRingLimbLimbsDoubleModExternLimbsShlMod(limbNapiAddon, r1.rawAddress.toString(), a.rawAddress.toString(), m1.rawAddress.toString(), numLimbs.get().toLong().toString())
}

public actual fun limbShr(a: Limb, shift: SizeT): Limb =
    wasmRingLimbLimbShr(limbNapiAddon, a.toLong().toString(), shift.toLong().toString()).toULong()

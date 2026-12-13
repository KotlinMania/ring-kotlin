@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.SizeT

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadLimbCommonTestNapiAddon(): JsAny?

private val limbCommonTestNapiAddon: JsAny? = loadLimbCommonTestNapiAddon()

@JsFun("(addon, p0, p1) => addon.ringLimbCommonTestLimbShr(p0, p1)")
private external fun wasmRingLimbCommonTestLimbShr(addon: JsAny?, p0: String, p1: String): String

public actual fun limbShr(a: Limb, shift: SizeT): Limb =
    wasmRingLimbCommonTestLimbShr(limbCommonTestNapiAddon, a.toLong().toString(), shift.toLong().toString()).toULong()

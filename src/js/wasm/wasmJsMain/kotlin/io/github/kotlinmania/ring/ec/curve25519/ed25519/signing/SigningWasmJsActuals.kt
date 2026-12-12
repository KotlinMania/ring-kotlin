@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.signing

import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

@JsFun("() => { if (typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_ring = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_ring = null; return false; } try { globalThis.__km_napi_ring = req('@kotlinmania/ring-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_ring = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_ring = null; return false; }")
private external fun initEcCurve25519Ed25519SigningNapiAddon(): Boolean

private val ecCurve25519Ed25519SigningNapiAvailable: Boolean = initEcCurve25519Ed25519SigningNapiAddon()

@JsFun("(p0, p1, p2, p3) => globalThis.__km_napi_ring.ringEcCurve25519Ed25519SigningSignExternX25519ScMuladd(p0, p1, p2, p3)")
private external fun wasmRingEcCurve25519Ed25519SigningSignExternX25519ScMuladd(p0: String, p1: String, p2: String, p3: String)

internal actual fun signExternX25519ScMuladd(s: UByteArray, a: ConstPtr, b: ConstPtr, c: ConstPtr) {
    if (ecCurve25519Ed25519SigningNapiAvailable) {
        wasmRingEcCurve25519Ed25519SigningSignExternX25519ScMuladd(s.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString(), c.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

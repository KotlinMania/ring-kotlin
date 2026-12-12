@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.aead.poly1305.ffifallback

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

@JsFun("() => { if (typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_ring = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_ring = null; return false; } try { globalThis.__km_napi_ring = req('@kotlinmania/ring-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_ring = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_ring = null; return false; }")
private external fun initAeadPoly1305FfiFallbackNapiAddon(): Boolean

private val aeadPoly1305FfiFallbackNapiAvailable: Boolean = initAeadPoly1305FfiFallbackNapiAddon()

@JsFun("(p0, p1) => globalThis.__km_napi_ring.ringAeadPoly1305FfiFallbackNewContextExternCryptoPoly1305Init(p0, p1)")
private external fun wasmRingAeadPoly1305FfiFallbackNewContextExternCryptoPoly1305Init(p0: String, p1: String)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringAeadPoly1305FfiFallbackUpdateInternalExternCryptoPoly1305Update(p0, p1, p2)")
private external fun wasmRingAeadPoly1305FfiFallbackUpdateInternalExternCryptoPoly1305Update(p0: String, p1: String, p2: String)

@JsFun("(p0, p1) => globalThis.__km_napi_ring.ringAeadPoly1305FfiFallbackFinishExternCryptoPoly1305Finish(p0, p1)")
private external fun wasmRingAeadPoly1305FfiFallbackFinishExternCryptoPoly1305Finish(p0: String, p1: String)

internal actual fun newContextExternCryptoPoly1305Init(state: Poly1305StateSt, key: ConstPtr) {
    if (aeadPoly1305FfiFallbackNapiAvailable) {
        wasmRingAeadPoly1305FfiFallbackNewContextExternCryptoPoly1305Init(state.rawAddress.toString(), key.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun updateInternalExternCryptoPoly1305Update(state: Poly1305StateSt, input1: ConstPtr, inLen: NonZeroSizeT) {
    if (aeadPoly1305FfiFallbackNapiAvailable) {
        wasmRingAeadPoly1305FfiFallbackUpdateInternalExternCryptoPoly1305Update(state.rawAddress.toString(), input1.rawAddress.toString(), inLen.get().toLong().toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun finishExternCryptoPoly1305Finish(statep: Poly1305StateSt, mac: UByteArray) {
    if (aeadPoly1305FfiFallbackNapiAvailable) {
        wasmRingAeadPoly1305FfiFallbackFinishExternCryptoPoly1305Finish(statep.rawAddress.toString(), mac.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.scalar

@JsFun("() => { if (typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_ring = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_ring = null; return false; } try { globalThis.__km_napi_ring = req('@kotlinmania/ring-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_ring = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_ring = null; return false; }")
private external fun initEcCurve25519ScalarNapiAddon(): Boolean

private val ecCurve25519ScalarNapiAvailable: Boolean = initEcCurve25519ScalarNapiAddon()

@JsFun("(p0) => globalThis.__km_napi_ring.ringEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce(p0)")
private external fun wasmRingEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce(p0: String)

@JsFun("(p0) => globalThis.__km_napi_ring.ringEcCurve25519ScalarFromBytesMaskedExternX25519ScMask(p0)")
private external fun wasmRingEcCurve25519ScalarFromBytesMaskedExternX25519ScMask(p0: String)

internal actual fun fromSha512DigestReducedExternX25519ScReduce(s: UnreducedScalar) {
    if (ecCurve25519ScalarNapiAvailable) {
        wasmRingEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce(s.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun fromBytesMaskedExternX25519ScMask(a: UByteArray) {
    if (ecCurve25519ScalarNapiAvailable) {
        wasmRingEcCurve25519ScalarFromBytesMaskedExternX25519ScMask(a.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

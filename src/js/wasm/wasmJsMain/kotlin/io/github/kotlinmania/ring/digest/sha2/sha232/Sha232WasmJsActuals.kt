@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.digest.sha2.sha232

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

@JsFun("() => { if (typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_ring = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_ring = null; return false; } try { globalThis.__km_napi_ring = req('@kotlinmania/ring-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_ring = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_ring = null; return false; }")
private external fun initDigestSha2Sha232NapiAddon(): Boolean

private val digestSha2Sha232NapiAvailable: Boolean = initDigestSha2Sha232NapiAddon()

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringDigestSha2Sha232BlockDataOrder32ExternSha256BlockDataOrderNohw(p0, p1, p2)")
private external fun wasmRingDigestSha2Sha232BlockDataOrder32ExternSha256BlockDataOrderNohw(p0: String, p1: String, p2: String)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringDigestSha2Sha232BlockDataOrder32ExternSha256BlockDataOrderHw(p0, p1, p2)")
private external fun wasmRingDigestSha2Sha232BlockDataOrder32ExternSha256BlockDataOrderHw(p0: String, p1: String, p2: String)

internal actual fun blockDataOrder32ExternSha256BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    if (digestSha2Sha232NapiAvailable) {
        wasmRingDigestSha2Sha232BlockDataOrder32ExternSha256BlockDataOrderNohw(state1.rawAddress.toString(), data1.rawAddress.toString(), num.get().toLong().toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun blockDataOrder32ExternSha256BlockDataOrderHw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    if (digestSha2Sha232NapiAvailable) {
        wasmRingDigestSha2Sha232BlockDataOrder32ExternSha256BlockDataOrderHw(state1.rawAddress.toString(), data1.rawAddress.toString(), num.get().toLong().toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

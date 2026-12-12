@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

@JsFun("() => { if (typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_ring = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_ring = null; return false; } try { globalThis.__km_napi_ring = req('@kotlinmania/ring-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_ring = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_ring = null; return false; }")
private external fun initLimbNapiAddon(): Boolean

private val limbNapiAvailable: Boolean = initLimbNapiAddon()

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringLimbLimbsLessThanLimbsExternLimbsLessThan(p0, p1, p2)")
private external fun wasmRingLimbLimbsLessThanLimbsExternLimbsLessThan(p0: String, p1: String, p2: String): String

@JsFun("(p0) => globalThis.__km_napi_ring.ringLimbLimbIsZeroExternLimbIsZero(p0)")
private external fun wasmRingLimbLimbIsZeroExternLimbIsZero(p0: String): String

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringLimbLimbsReduceOnceExternLimbsReduceOnce(p0, p1, p2)")
private external fun wasmRingLimbLimbsReduceOnceExternLimbsReduceOnce(p0: String, p1: String, p2: String)

@JsFun("(p0, p1, p2, p3, p4) => globalThis.__km_napi_ring.ringLimbLimbsAddAssignModExternLimbsAddMod(p0, p1, p2, p3, p4)")
private external fun wasmRingLimbLimbsAddAssignModExternLimbsAddMod(p0: String, p1: String, p2: String, p3: String, p4: String)

@JsFun("(p0, p1, p2, p3) => globalThis.__km_napi_ring.ringLimbLimbsDoubleModExternLimbsShlMod(p0, p1, p2, p3)")
private external fun wasmRingLimbLimbsDoubleModExternLimbsShlMod(p0: String, p1: String, p2: String, p3: String)

internal actual fun limbsLessThanLimbsExternLimbsLessThan(a1: ConstPtr, b1: ConstPtr, numLimbs: NonZeroSizeT): LimbMask =
    if (limbNapiAvailable) LimbMask(wasmRingLimbLimbsLessThanLimbsExternLimbsLessThan(a1.rawAddress.toString(), b1.rawAddress.toString(), numLimbs.get().toLong().toString()).toULong()) else throw UnsupportedOperationException("Native FFI addon is not available")

internal actual fun limbIsZeroExternLimbIsZero(limb1: Limb): LimbMask =
    if (limbNapiAvailable) LimbMask(wasmRingLimbLimbIsZeroExternLimbIsZero(limb1.toLong().toString()).toULong()) else throw UnsupportedOperationException("Native FFI addon is not available")

internal actual fun limbsReduceOnceExternLimbsReduceOnce(r1: MutPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    if (limbNapiAvailable) {
        wasmRingLimbLimbsReduceOnceExternLimbsReduceOnce(r1.rawAddress.toString(), m1.rawAddress.toString(), numLimbs.get().toLong().toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun limbsAddAssignModExternLimbsAddMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    if (limbNapiAvailable) {
        wasmRingLimbLimbsAddAssignModExternLimbsAddMod(r.rawAddress.toString(), a1.rawAddress.toString(), b1.rawAddress.toString(), m1.rawAddress.toString(), numLimbs.get().toLong().toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun limbsDoubleModExternLimbsShlMod(r1: MutPtr, a: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    if (limbNapiAvailable) {
        wasmRingLimbLimbsDoubleModExternLimbsShlMod(r1.rawAddress.toString(), a.rawAddress.toString(), m1.rawAddress.toString(), numLimbs.get().toLong().toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

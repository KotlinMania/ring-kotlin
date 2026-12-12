@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private val limbNapiAddon: dynamic =
    js("(function() { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; })()")

internal actual fun limbsLessThanLimbsExternLimbsLessThan(a1: ConstPtr, b1: ConstPtr, numLimbs: NonZeroSizeT): LimbMask =
    if (limbNapiAddon != null) LimbMask((limbNapiAddon.ringLimbLimbsLessThanLimbsExternLimbsLessThan(a1.rawAddress.toString(), b1.rawAddress.toString(), numLimbs.get().toLong().toString()) as String).toULong()) else throw UnsupportedOperationException("Native FFI addon is not available")

internal actual fun limbIsZeroExternLimbIsZero(limb1: Limb): LimbMask =
    if (limbNapiAddon != null) LimbMask((limbNapiAddon.ringLimbLimbIsZeroExternLimbIsZero(limb1.toLong().toString()) as String).toULong()) else throw UnsupportedOperationException("Native FFI addon is not available")

internal actual fun limbsReduceOnceExternLimbsReduceOnce(r1: MutPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    if (limbNapiAddon != null) {
        limbNapiAddon.ringLimbLimbsReduceOnceExternLimbsReduceOnce(r1.rawAddress.toString(), m1.rawAddress.toString(), numLimbs.get().toLong().toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun limbsAddAssignModExternLimbsAddMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    if (limbNapiAddon != null) {
        limbNapiAddon.ringLimbLimbsAddAssignModExternLimbsAddMod(r.rawAddress.toString(), a1.rawAddress.toString(), b1.rawAddress.toString(), m1.rawAddress.toString(), numLimbs.get().toLong().toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun limbsDoubleModExternLimbsShlMod(r1: MutPtr, a: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    if (limbNapiAddon != null) {
        limbNapiAddon.ringLimbLimbsDoubleModExternLimbsShlMod(r1.rawAddress.toString(), a.rawAddress.toString(), m1.rawAddress.toString(), numLimbs.get().toLong().toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

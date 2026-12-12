@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ops

import io.github.kotlinmania.ring.bssl.Result
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

private val ecCurve25519OpsNapiAddon: dynamic =
    js("(function() { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; })()")

internal actual fun fromScalarmultBaseExternX25519GeScalarmultBase(h: ExtPoint, a: ConstPtr, hasFe25519Adx: CInt) {
    if (ecCurve25519OpsNapiAddon != null) {
        ecCurve25519OpsNapiAddon.ringEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(h.rawAddress.toString(), a.rawAddress.toString(), hasFe25519Adx)
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

public actual fun x25519FeInvert(out: Elem<T>, z: ConstPtr) {
    if (ecCurve25519OpsNapiAddon != null) {
        ecCurve25519OpsNapiAddon.ringEcCurve25519OpsX25519FeInvert(out.rawAddress.toString(), z.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

public actual fun x25519FeIsnegative(elem: ConstPtr): UByte =
    if (ecCurve25519OpsNapiAddon != null) (ecCurve25519OpsNapiAddon.ringEcCurve25519OpsX25519FeIsnegative(elem.rawAddress.toString()) as Int).toUByte() else throw UnsupportedOperationException("Native FFI addon is not available")

public actual fun x25519FeMulTtt(h: Elem<T>, f: ConstPtr, g: ConstPtr) {
    if (ecCurve25519OpsNapiAddon != null) {
        ecCurve25519OpsNapiAddon.ringEcCurve25519OpsX25519FeMulTtt(h.rawAddress.toString(), f.rawAddress.toString(), g.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

public actual fun x25519FeNeg(f: Elem<T>) {
    if (ecCurve25519OpsNapiAddon != null) {
        ecCurve25519OpsNapiAddon.ringEcCurve25519OpsX25519FeNeg(f.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

public actual fun x25519FeTobytes(bytes: EncodedPoint, elem: ConstPtr) {
    if (ecCurve25519OpsNapiAddon != null) {
        ecCurve25519OpsNapiAddon.ringEcCurve25519OpsX25519FeTobytes(bytes.rawAddress.toString(), elem.rawAddress.toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

public actual fun x25519GeFrombytesVartime(h: ExtPoint, s: ConstPtr): Result =
    if (ecCurve25519OpsNapiAddon != null) Result((ecCurve25519OpsNapiAddon.ringEcCurve25519OpsX25519GeFrombytesVartime(h.rawAddress.toString(), s.rawAddress.toString()) as Int)) else throw UnsupportedOperationException("Native FFI addon is not available")

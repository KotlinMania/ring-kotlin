@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.scalar

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} try { var nested = req('@kotlinmania/ring-native-bindings/node-ring/index.js'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = nested; return nested; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadEcCurve25519ScalarNapiAddon(): JsAny?

private val ecCurve25519ScalarNapiAddon: JsAny? = loadEcCurve25519ScalarNapiAddon()

@JsFun("(addon, p0) => addon.ringEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce(p0)")
private external fun wasmRingEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce(addon: JsAny?, p0: String)

@JsFun("(addon, p0) => addon.ringEcCurve25519ScalarFromBytesMaskedExternX25519ScMask(p0)")
private external fun wasmRingEcCurve25519ScalarFromBytesMaskedExternX25519ScMask(addon: JsAny?, p0: String)

internal actual fun fromSha512DigestReducedExternX25519ScReduce(s: UnreducedScalar) {
    val sLayout = PrimitiveArrayLayouts.uByteArray(s.size)
    val sSize = maxOf(1L, sLayout.sizeBytes)
    val sAlign = maxOf(1L, sLayout.alignBytes)
    var sAddr = 0L
    try {
        sAddr = kmAlloc(sSize, sAlign)
        sLayout.writeNative(sAddr, s)
        wasmRingEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce(ecCurve25519ScalarNapiAddon, sAddr.toString())
        val sAfter = sLayout.readNative(sAddr)
        sAfter.copyInto(s)
    } finally {
        if (sAddr != 0L) kmDealloc(sAddr, sSize, sAlign)
    }
}

internal actual fun fromBytesMaskedExternX25519ScMask(a: UByteArray) {
    val aLayout = PrimitiveArrayLayouts.uByteArray(a.size)
    val aSize = maxOf(1L, aLayout.sizeBytes)
    val aAlign = maxOf(1L, aLayout.alignBytes)
    var aAddr = 0L
    try {
        aAddr = kmAlloc(aSize, aAlign)
        aLayout.writeNative(aAddr, a)
        wasmRingEcCurve25519ScalarFromBytesMaskedExternX25519ScMask(ecCurve25519ScalarNapiAddon, aAddr.toString())
        val aAfter = aLayout.readNative(aAddr)
        aAfter.copyInto(a)
    } finally {
        if (aAddr != 0L) kmDealloc(aAddr, aSize, aAlign)
    }
}

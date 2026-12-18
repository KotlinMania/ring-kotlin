@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.signing

import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} try { var nested = req('@kotlinmania/ring-native-bindings/node-ring/index.js'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = nested; return nested; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadEcCurve25519Ed25519SigningNapiAddon(): JsAny?

private val ecCurve25519Ed25519SigningNapiAddon: JsAny? = loadEcCurve25519Ed25519SigningNapiAddon()

@JsFun("(addon, p0, p1, p2, p3) => addon.ringEcCurve25519Ed25519SigningSignExternX25519ScMuladd(p0, p1, p2, p3)")
private external fun wasmRingEcCurve25519Ed25519SigningSignExternX25519ScMuladd(addon: JsAny?, p0: String, p1: String, p2: String, p3: String)

internal actual fun signExternX25519ScMuladd(s: UByteArray, a: Scalar, b: Scalar, c: Scalar) {
    val sLayout = PrimitiveArrayLayouts.uByteArray(s.size)
    val sSize = maxOf(1L, sLayout.sizeBytes)
    val sAlign = maxOf(1L, sLayout.alignBytes)
    var sAddr = 0L
    val aValue = a.value
    val aLayout = PrimitiveArrayLayouts.uByteArray(aValue.size)
    val aSize = maxOf(1L, aLayout.sizeBytes)
    val aAlign = maxOf(1L, aLayout.alignBytes)
    var aAddr = 0L
    val bValue = b.value
    val bLayout = PrimitiveArrayLayouts.uByteArray(bValue.size)
    val bSize = maxOf(1L, bLayout.sizeBytes)
    val bAlign = maxOf(1L, bLayout.alignBytes)
    var bAddr = 0L
    val cValue = c.value
    val cLayout = PrimitiveArrayLayouts.uByteArray(cValue.size)
    val cSize = maxOf(1L, cLayout.sizeBytes)
    val cAlign = maxOf(1L, cLayout.alignBytes)
    var cAddr = 0L
    try {
        sAddr = kmAlloc(sSize, sAlign)
        sLayout.writeNative(sAddr, s)
        aAddr = kmAlloc(aSize, aAlign)
        aLayout.writeNative(aAddr, aValue)
        bAddr = kmAlloc(bSize, bAlign)
        bLayout.writeNative(bAddr, bValue)
        cAddr = kmAlloc(cSize, cAlign)
        cLayout.writeNative(cAddr, cValue)
        wasmRingEcCurve25519Ed25519SigningSignExternX25519ScMuladd(ecCurve25519Ed25519SigningNapiAddon, sAddr.toString(), aAddr.toString(), bAddr.toString(), cAddr.toString())
        val sAfter = sLayout.readNative(sAddr)
        sAfter.copyInto(s)
    } finally {
        if (cAddr != 0L) kmDealloc(cAddr, cSize, cAlign)
        if (bAddr != 0L) kmDealloc(bAddr, bSize, bAlign)
        if (aAddr != 0L) kmDealloc(aAddr, aSize, aAlign)
        if (sAddr != 0L) kmDealloc(sAddr, sSize, sAlign)
    }
}

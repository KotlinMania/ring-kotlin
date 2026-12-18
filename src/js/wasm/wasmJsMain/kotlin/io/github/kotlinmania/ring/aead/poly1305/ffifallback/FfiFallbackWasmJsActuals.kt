@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.aead.poly1305.ffifallback

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} try { var nested = req('@kotlinmania/ring-native-bindings/node-ring/index.js'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = nested; return nested; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadAeadPoly1305FfiFallbackNapiAddon(): JsAny?

private val aeadPoly1305FfiFallbackNapiAddon: JsAny? = loadAeadPoly1305FfiFallbackNapiAddon()

@JsFun("(addon, p0, p1) => addon.ringAeadPoly1305FfiFallbackNewContextExternCryptoPoly1305Init(p0, p1)")
private external fun wasmRingAeadPoly1305FfiFallbackNewContextExternCryptoPoly1305Init(addon: JsAny?, p0: String, p1: String)

@JsFun("(addon, p0, p1, p2) => addon.ringAeadPoly1305FfiFallbackUpdateInternalExternCryptoPoly1305Update(p0, p1, p2)")
private external fun wasmRingAeadPoly1305FfiFallbackUpdateInternalExternCryptoPoly1305Update(addon: JsAny?, p0: String, p1: String, p2: String)

@JsFun("(addon, p0, p1) => addon.ringAeadPoly1305FfiFallbackFinishExternCryptoPoly1305Finish(p0, p1)")
private external fun wasmRingAeadPoly1305FfiFallbackFinishExternCryptoPoly1305Finish(addon: JsAny?, p0: String, p1: String)

internal actual fun newContextExternCryptoPoly1305Init(state: Poly1305StateSt, key: UByteArray) {
    val stateLayout = Poly1305StateSt.TYPE_LAYOUT
    val stateSize = maxOf(1L, stateLayout.sizeBytes)
    val stateAlign = maxOf(1L, stateLayout.alignBytes)
    var stateAddr = 0L
    val keyLayout = PrimitiveArrayLayouts.uByteArray(key.size)
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    try {
        stateAddr = kmAlloc(stateSize, stateAlign)
        stateLayout.writeNative(stateAddr, state)
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        wasmRingAeadPoly1305FfiFallbackNewContextExternCryptoPoly1305Init(aeadPoly1305FfiFallbackNapiAddon, stateAddr.toString(), keyAddr.toString())
        val stateAfter = stateLayout.readNative(stateAddr)
        state.r0 = stateAfter.r0
        state.r1 = stateAfter.r1
        state.r2 = stateAfter.r2
        state.r3 = stateAfter.r3
        state.r4 = stateAfter.r4
        state.s1 = stateAfter.s1
        state.s2 = stateAfter.s2
        state.s3 = stateAfter.s3
        state.s4 = stateAfter.s4
        state.h0 = stateAfter.h0
        state.h1 = stateAfter.h1
        state.h2 = stateAfter.h2
        state.h3 = stateAfter.h3
        state.h4 = stateAfter.h4
        state.key = stateAfter.key
    } finally {
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
        if (stateAddr != 0L) kmDealloc(stateAddr, stateSize, stateAlign)
    }
}

internal actual fun updateInternalExternCryptoPoly1305Update(state: Poly1305StateSt, input1: ConstPtr, inLen: NonZeroSizeT) {
    val stateLayout = Poly1305StateSt.TYPE_LAYOUT
    val stateSize = maxOf(1L, stateLayout.sizeBytes)
    val stateAlign = maxOf(1L, stateLayout.alignBytes)
    var stateAddr = 0L
    try {
        stateAddr = kmAlloc(stateSize, stateAlign)
        stateLayout.writeNative(stateAddr, state)
        wasmRingAeadPoly1305FfiFallbackUpdateInternalExternCryptoPoly1305Update(aeadPoly1305FfiFallbackNapiAddon, stateAddr.toString(), input1.rawAddress.toString(), inLen.get().toLong().toString())
        val stateAfter = stateLayout.readNative(stateAddr)
        state.r0 = stateAfter.r0
        state.r1 = stateAfter.r1
        state.r2 = stateAfter.r2
        state.r3 = stateAfter.r3
        state.r4 = stateAfter.r4
        state.s1 = stateAfter.s1
        state.s2 = stateAfter.s2
        state.s3 = stateAfter.s3
        state.s4 = stateAfter.s4
        state.h0 = stateAfter.h0
        state.h1 = stateAfter.h1
        state.h2 = stateAfter.h2
        state.h3 = stateAfter.h3
        state.h4 = stateAfter.h4
        state.key = stateAfter.key
    } finally {
        if (stateAddr != 0L) kmDealloc(stateAddr, stateSize, stateAlign)
    }
}

internal actual fun finishExternCryptoPoly1305Finish(statep: Poly1305StateSt, mac: UByteArray) {
    val statepLayout = Poly1305StateSt.TYPE_LAYOUT
    val statepSize = maxOf(1L, statepLayout.sizeBytes)
    val statepAlign = maxOf(1L, statepLayout.alignBytes)
    var statepAddr = 0L
    val macLayout = PrimitiveArrayLayouts.uByteArray(mac.size)
    val macSize = maxOf(1L, macLayout.sizeBytes)
    val macAlign = maxOf(1L, macLayout.alignBytes)
    var macAddr = 0L
    try {
        statepAddr = kmAlloc(statepSize, statepAlign)
        statepLayout.writeNative(statepAddr, statep)
        macAddr = kmAlloc(macSize, macAlign)
        macLayout.writeNative(macAddr, mac)
        wasmRingAeadPoly1305FfiFallbackFinishExternCryptoPoly1305Finish(aeadPoly1305FfiFallbackNapiAddon, statepAddr.toString(), macAddr.toString())
        val statepAfter = statepLayout.readNative(statepAddr)
        statep.r0 = statepAfter.r0
        statep.r1 = statepAfter.r1
        statep.r2 = statepAfter.r2
        statep.r3 = statepAfter.r3
        statep.r4 = statepAfter.r4
        statep.s1 = statepAfter.s1
        statep.s2 = statepAfter.s2
        statep.s3 = statepAfter.s3
        statep.s4 = statepAfter.s4
        statep.h0 = statepAfter.h0
        statep.h1 = statepAfter.h1
        statep.h2 = statepAfter.h2
        statep.h3 = statepAfter.h3
        statep.h4 = statepAfter.h4
        statep.key = statepAfter.key
        val macAfter = macLayout.readNative(macAddr)
        macAfter.copyInto(mac)
    } finally {
        if (macAddr != 0L) kmDealloc(macAddr, macSize, macAlign)
        if (statepAddr != 0L) kmDealloc(statepAddr, statepSize, statepAlign)
    }
}

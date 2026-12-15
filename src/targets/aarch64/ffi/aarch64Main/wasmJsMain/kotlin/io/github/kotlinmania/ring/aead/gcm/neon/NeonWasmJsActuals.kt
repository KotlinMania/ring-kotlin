@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.aead.gcm.neon

import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadAeadGcmNeonAarch64mainNapiAddon(): JsAny?

private val aeadGcmNeonAarch64mainNapiAddon: JsAny? = loadAeadGcmNeonAarch64mainNapiAddon()

@JsFun("(addon, p0, p1) => addon.ringAeadGcmNeonAarch64mainNewExternGcmInitNeon(p0, p1)")
private external fun wasmRingAeadGcmNeonAarch64mainNewExternGcmInitNeon(addon: JsAny?, p0: String, p1: String)

@JsFun("(addon, p0, p1) => addon.ringAeadGcmNeonAarch64mainUpdateBlockExternGcmGmultNeon(p0, p1)")
private external fun wasmRingAeadGcmNeonAarch64mainUpdateBlockExternGcmGmultNeon(addon: JsAny?, p0: String, p1: String)

@JsFun("(addon, p0, p1, p2, p3) => addon.ringAeadGcmNeonAarch64mainUpdateBlocksExternGcmGhashNeon(p0, p1, p2, p3)")
private external fun wasmRingAeadGcmNeonAarch64mainUpdateBlocksExternGcmGhashNeon(addon: JsAny?, p0: String, p1: String, p2: String, p3: String)

internal actual fun newExternGcmInitNeon(hTable: HTable, h: ULongArray) {
    val hTableLayout = HTable.typeLayout()
    val hTableSize = maxOf(1L, hTableLayout.sizeBytes)
    val hTableAlign = maxOf(1L, hTableLayout.alignBytes)
    var hTableAddr = 0L
    val hLayout = PrimitiveArrayLayouts.uLongArray(h.size)
    val hSize = maxOf(1L, hLayout.sizeBytes)
    val hAlign = maxOf(1L, hLayout.alignBytes)
    var hAddr = 0L
    try {
        hTableAddr = kmAlloc(hTableSize, hTableAlign)
        hTableLayout.writeNative(hTableAddr, hTable)
        hAddr = kmAlloc(hSize, hAlign)
        hLayout.writeNative(hAddr, h)
        wasmRingAeadGcmNeonAarch64mainNewExternGcmInitNeon(aeadGcmNeonAarch64mainNapiAddon, hTableAddr.toString(), hAddr.toString())
        val hTableAfter = hTableLayout.readNative(hTableAddr)
        hTable.htable = hTableAfter.htable
    } finally {
        if (hAddr != 0L) kmDealloc(hAddr, hSize, hAlign)
        if (hTableAddr != 0L) kmDealloc(hTableAddr, hTableSize, hTableAlign)
    }
}

internal actual fun updateBlockExternGcmGmultNeon(xi1: Xi, htable: HTable) {
    val xi1Value = xi1.value
    val xi1Layout = PrimitiveArrayLayouts.uByteArray(xi1Value.size)
    val xi1Size = maxOf(1L, xi1Layout.sizeBytes)
    val xi1Align = maxOf(1L, xi1Layout.alignBytes)
    var xi1Addr = 0L
    val htableLayout = HTable.typeLayout()
    val htableSize = maxOf(1L, htableLayout.sizeBytes)
    val htableAlign = maxOf(1L, htableLayout.alignBytes)
    var htableAddr = 0L
    try {
        xi1Addr = kmAlloc(xi1Size, xi1Align)
        xi1Layout.writeNative(xi1Addr, xi1Value)
        htableAddr = kmAlloc(htableSize, htableAlign)
        htableLayout.writeNative(htableAddr, htable)
        wasmRingAeadGcmNeonAarch64mainUpdateBlockExternGcmGmultNeon(aeadGcmNeonAarch64mainNapiAddon, xi1Addr.toString(), htableAddr.toString())
        val xi1After = xi1Layout.readNative(xi1Addr)
        xi1.value = xi1After
    } finally {
        if (htableAddr != 0L) kmDealloc(htableAddr, htableSize, htableAlign)
        if (xi1Addr != 0L) kmDealloc(xi1Addr, xi1Size, xi1Align)
    }
}

internal actual fun updateBlocksExternGcmGhashNeon(xi1: Xi, htable: HTable, inp: ConstPtr, len: NonZeroSizeT) {
    val xi1Value = xi1.value
    val xi1Layout = PrimitiveArrayLayouts.uByteArray(xi1Value.size)
    val xi1Size = maxOf(1L, xi1Layout.sizeBytes)
    val xi1Align = maxOf(1L, xi1Layout.alignBytes)
    var xi1Addr = 0L
    val htableLayout = HTable.typeLayout()
    val htableSize = maxOf(1L, htableLayout.sizeBytes)
    val htableAlign = maxOf(1L, htableLayout.alignBytes)
    var htableAddr = 0L
    try {
        xi1Addr = kmAlloc(xi1Size, xi1Align)
        xi1Layout.writeNative(xi1Addr, xi1Value)
        htableAddr = kmAlloc(htableSize, htableAlign)
        htableLayout.writeNative(htableAddr, htable)
        wasmRingAeadGcmNeonAarch64mainUpdateBlocksExternGcmGhashNeon(aeadGcmNeonAarch64mainNapiAddon, xi1Addr.toString(), htableAddr.toString(), inp.rawAddress.toString(), len.get().toLong().toString())
        val xi1After = xi1Layout.readNative(xi1Addr)
        xi1.value = xi1After
    } finally {
        if (htableAddr != 0L) kmDealloc(htableAddr, htableSize, htableAlign)
        if (xi1Addr != 0L) kmDealloc(xi1Addr, xi1Size, xi1Align)
    }
}

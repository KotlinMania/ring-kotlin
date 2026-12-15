@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.aead.aes.fallback

import io.github.kotlinmania.ring.aead.aes.Block
import io.github.kotlinmania.ring.aead.aes.ffi.AesKey
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadAeadAesFallbackNapiAddon(): JsAny?

private val aeadAesFallbackNapiAddon: JsAny? = loadAeadAesFallbackNapiAddon()

@JsFun("(addon, p0, p1, p2) => addon.ringAeadAesFallbackNewExternAesNohwSetEncryptKey(p0, p1, p2)")
private external fun wasmRingAeadAesFallbackNewExternAesNohwSetEncryptKey(addon: JsAny?, p0: String, p1: String, p2: String): Int

@JsFun("(addon, p0, p1, p2) => addon.ringAeadAesFallbackEncryptBlockExternAesNohwEncrypt(p0, p1, p2)")
private external fun wasmRingAeadAesFallbackEncryptBlockExternAesNohwEncrypt(addon: JsAny?, p0: String, p1: String, p2: String)

@JsFun("(addon, p0, p1, p2, p3, p4) => addon.ringAeadAesFallbackCtr32EncryptWithinExternAesNohwCtr32EncryptBlocks(p0, p1, p2, p3, p4)")
private external fun wasmRingAeadAesFallbackCtr32EncryptWithinExternAesNohwCtr32EncryptBlocks(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String)

internal actual fun newExternAesNohwSetEncryptKey(userKey: ConstPtr, bits: BitLength<CInt>, key: MutPtr): CInt {
    val bitsLayout = BitLength.typeLayout<CInt>(PrimitiveLayouts.I32)
    val bitsSize = maxOf(1L, bitsLayout.sizeBytes)
    val bitsAlign = maxOf(1L, bitsLayout.alignBytes)
    var bitsAddr = 0L
    try {
        bitsAddr = kmAlloc(bitsSize, bitsAlign)
        bitsLayout.writeNative(bitsAddr, bits)
        val kmResult = wasmRingAeadAesFallbackNewExternAesNohwSetEncryptKey(aeadAesFallbackNapiAddon, userKey.rawAddress.toString(), bitsAddr.toString(), key.rawAddress.toString())
        return kmResult
    } finally {
        if (bitsAddr != 0L) kmDealloc(bitsAddr, bitsSize, bitsAlign)
    }
}

internal actual fun encryptBlockExternAesNohwEncrypt(a: Block, r: MutPtr, key: AesKey) {
    val aLayout = PrimitiveArrayLayouts.uByteArray(a.size)
    val aSize = maxOf(1L, aLayout.sizeBytes)
    val aAlign = maxOf(1L, aLayout.alignBytes)
    var aAddr = 0L
    val keyLayout = AesKey.typeLayout()
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    try {
        aAddr = kmAlloc(aSize, aAlign)
        aLayout.writeNative(aAddr, a)
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        wasmRingAeadAesFallbackEncryptBlockExternAesNohwEncrypt(aeadAesFallbackNapiAddon, aAddr.toString(), r.rawAddress.toString(), keyAddr.toString())
    } finally {
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
        if (aAddr != 0L) kmDealloc(aAddr, aSize, aAlign)
    }
}

internal actual fun ctr32EncryptWithinExternAesNohwCtr32EncryptBlocks(input: ConstPtr, output: MutPtr, blocks: NonZeroSizeT, key: AesKey, ivec: Counter) {
    val keyLayout = AesKey.typeLayout()
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    val ivecValue = ivec.value
    val ivecLayout = PrimitiveArrayLayouts.uByteArray(ivecValue.size)
    val ivecSize = maxOf(1L, ivecLayout.sizeBytes)
    val ivecAlign = maxOf(1L, ivecLayout.alignBytes)
    var ivecAddr = 0L
    try {
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        ivecAddr = kmAlloc(ivecSize, ivecAlign)
        ivecLayout.writeNative(ivecAddr, ivecValue)
        wasmRingAeadAesFallbackCtr32EncryptWithinExternAesNohwCtr32EncryptBlocks(aeadAesFallbackNapiAddon, input.rawAddress.toString(), output.rawAddress.toString(), blocks.get().toLong().toString(), keyAddr.toString(), ivecAddr.toString())
    } finally {
        if (ivecAddr != 0L) kmDealloc(ivecAddr, ivecSize, ivecAlign)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

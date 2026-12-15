@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.aead.aesgcm.aarch64

import io.github.kotlinmania.ring.aead.aes.ffi.AesKey
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU64
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadAeadAesgcmAarch64Aarch64mainNapiAddon(): JsAny?

private val aeadAesgcmAarch64Aarch64mainNapiAddon: JsAny? = loadAeadAesgcmAarch64Aarch64mainNapiAddon()

@JsFun("(addon, p0, p1, p2, p3, p4, p5, p6) => addon.ringAeadAesgcmAarch64Aarch64mainSealWholeExternAesGcmEncKernel(p0, p1, p2, p3, p4, p5, p6)")
private external fun wasmRingAeadAesgcmAarch64Aarch64mainSealWholeExternAesGcmEncKernel(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String, p5: String, p6: String)

@JsFun("(addon, p0, p1, p2, p3, p4, p5, p6) => addon.ringAeadAesgcmAarch64Aarch64mainOpenWholeExternAesGcmDecKernel(p0, p1, p2, p3, p4, p5, p6)")
private external fun wasmRingAeadAesgcmAarch64Aarch64mainOpenWholeExternAesGcmDecKernel(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String, p5: String, p6: String)

internal actual fun sealWholeExternAesGcmEncKernel(input: ConstPtr, inBits: BitLength<NonZeroU64>, output: MutPtr, xi: Xi, ivec: Counter, key: AesKey, htable: HTable) {
    val xiValue = xi.value
    val xiLayout = PrimitiveArrayLayouts.uByteArray(xiValue.size)
    val xiSize = maxOf(1L, xiLayout.sizeBytes)
    val xiAlign = maxOf(1L, xiLayout.alignBytes)
    var xiAddr = 0L
    val ivecValue = ivec.value
    val ivecLayout = PrimitiveArrayLayouts.uByteArray(ivecValue.size)
    val ivecSize = maxOf(1L, ivecLayout.sizeBytes)
    val ivecAlign = maxOf(1L, ivecLayout.alignBytes)
    var ivecAddr = 0L
    val keyLayout = AesKey.typeLayout()
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    val htableLayout = HTable.typeLayout()
    val htableSize = maxOf(1L, htableLayout.sizeBytes)
    val htableAlign = maxOf(1L, htableLayout.alignBytes)
    var htableAddr = 0L
    try {
        xiAddr = kmAlloc(xiSize, xiAlign)
        xiLayout.writeNative(xiAddr, xiValue)
        ivecAddr = kmAlloc(ivecSize, ivecAlign)
        ivecLayout.writeNative(ivecAddr, ivecValue)
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        htableAddr = kmAlloc(htableSize, htableAlign)
        htableLayout.writeNative(htableAddr, htable)
        wasmRingAeadAesgcmAarch64Aarch64mainSealWholeExternAesGcmEncKernel(
            aeadAesgcmAarch64Aarch64mainNapiAddon,
            input.rawAddress.toString(),
            inBits.value
                .get()
                .toLong()
                .toString(),
            output.rawAddress.toString(),
            xiAddr.toString(),
            ivecAddr.toString(),
            keyAddr.toString(),
            htableAddr.toString(),
        )
        val xiAfter = xiLayout.readNative(xiAddr)
        xi.value = xiAfter
        val ivecAfter = ivecLayout.readNative(ivecAddr)
        ivec.value = ivecAfter
    } finally {
        if (htableAddr != 0L) kmDealloc(htableAddr, htableSize, htableAlign)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
        if (ivecAddr != 0L) kmDealloc(ivecAddr, ivecSize, ivecAlign)
        if (xiAddr != 0L) kmDealloc(xiAddr, xiSize, xiAlign)
    }
}

internal actual fun openWholeExternAesGcmDecKernel(input1: ConstPtr, inBits: BitLength<NonZeroU64>, output1: MutPtr, xi: Xi, ivec: Counter, key: AesKey, htable: HTable) {
    val xiValue = xi.value
    val xiLayout = PrimitiveArrayLayouts.uByteArray(xiValue.size)
    val xiSize = maxOf(1L, xiLayout.sizeBytes)
    val xiAlign = maxOf(1L, xiLayout.alignBytes)
    var xiAddr = 0L
    val ivecValue = ivec.value
    val ivecLayout = PrimitiveArrayLayouts.uByteArray(ivecValue.size)
    val ivecSize = maxOf(1L, ivecLayout.sizeBytes)
    val ivecAlign = maxOf(1L, ivecLayout.alignBytes)
    var ivecAddr = 0L
    val keyLayout = AesKey.typeLayout()
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    val htableLayout = HTable.typeLayout()
    val htableSize = maxOf(1L, htableLayout.sizeBytes)
    val htableAlign = maxOf(1L, htableLayout.alignBytes)
    var htableAddr = 0L
    try {
        xiAddr = kmAlloc(xiSize, xiAlign)
        xiLayout.writeNative(xiAddr, xiValue)
        ivecAddr = kmAlloc(ivecSize, ivecAlign)
        ivecLayout.writeNative(ivecAddr, ivecValue)
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        htableAddr = kmAlloc(htableSize, htableAlign)
        htableLayout.writeNative(htableAddr, htable)
        wasmRingAeadAesgcmAarch64Aarch64mainOpenWholeExternAesGcmDecKernel(
            aeadAesgcmAarch64Aarch64mainNapiAddon,
            input1.rawAddress.toString(),
            inBits.value
                .get()
                .toLong()
                .toString(),
            output1.rawAddress.toString(),
            xiAddr.toString(),
            ivecAddr.toString(),
            keyAddr.toString(),
            htableAddr.toString(),
        )
        val xiAfter = xiLayout.readNative(xiAddr)
        xi.value = xiAfter
        val ivecAfter = ivecLayout.readNative(ivecAddr)
        ivec.value = ivecAfter
    } finally {
        if (htableAddr != 0L) kmDealloc(htableAddr, htableSize, htableAlign)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
        if (ivecAddr != 0L) kmDealloc(ivecAddr, ivecSize, ivecAlign)
        if (xiAddr != 0L) kmDealloc(xiAddr, xiSize, xiAlign)
    }
}

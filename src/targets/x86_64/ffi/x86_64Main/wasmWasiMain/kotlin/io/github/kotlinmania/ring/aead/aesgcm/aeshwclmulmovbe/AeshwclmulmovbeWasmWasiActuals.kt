@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.aead.aesgcm.aeshwclmulmovbe

import io.github.kotlinmania.ring.aead.aes.ffi.AesKey
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringAeadAesgcmAeshwclmulmovbeX8664mainSealExternAesniGcmEncrypt")
private external fun wasiRingAeadAesgcmAeshwclmulmovbeX8664mainSealExternAesniGcmEncrypt(p0: Int, p1: Int, p2: Long, p3: Int, p4: Int, p5: Int, p6: Int): Long

internal actual fun sealExternAesniGcmEncrypt(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi): SizeT {
    val keyLayout = AesKey.typeLayout()
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    val ivecValue = ivec.value
    val ivecLayout = PrimitiveArrayLayouts.uByteArray(ivecValue.size)
    val ivecSize = maxOf(1L, ivecLayout.sizeBytes)
    val ivecAlign = maxOf(1L, ivecLayout.alignBytes)
    var ivecAddr = 0L
    val htableLayout = HTable.typeLayout()
    val htableSize = maxOf(1L, htableLayout.sizeBytes)
    val htableAlign = maxOf(1L, htableLayout.alignBytes)
    var htableAddr = 0L
    val xiValue = xi.value
    val xiLayout = PrimitiveArrayLayouts.uByteArray(xiValue.size)
    val xiSize = maxOf(1L, xiLayout.sizeBytes)
    val xiAlign = maxOf(1L, xiLayout.alignBytes)
    var xiAddr = 0L
    try {
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        ivecAddr = kmAlloc(ivecSize, ivecAlign)
        ivecLayout.writeNative(ivecAddr, ivecValue)
        htableAddr = kmAlloc(htableSize, htableAlign)
        htableLayout.writeNative(htableAddr, htable)
        xiAddr = kmAlloc(xiSize, xiAlign)
        xiLayout.writeNative(xiAddr, xiValue)
        val kmResult = wasiRingAeadAesgcmAeshwclmulmovbeX8664mainSealExternAesniGcmEncrypt(input.rawAddress.toInt(), output.rawAddress.toInt(), len.toLong(), keyAddr.toInt(), ivecAddr.toInt(), htableAddr.toInt(), xiAddr.toInt()).toULong()
        val ivecAfter = ivecLayout.readNative(ivecAddr)
        ivec.value = ivecAfter
        val xiAfter = xiLayout.readNative(xiAddr)
        xi.value = xiAfter
        return kmResult
    } finally {
        if (xiAddr != 0L) kmDealloc(xiAddr, xiSize, xiAlign)
        if (htableAddr != 0L) kmDealloc(htableAddr, htableSize, htableAlign)
        if (ivecAddr != 0L) kmDealloc(ivecAddr, ivecSize, ivecAlign)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringAeadAesgcmAeshwclmulmovbeX8664mainOpenExternAesniGcmDecrypt")
private external fun wasiRingAeadAesgcmAeshwclmulmovbeX8664mainOpenExternAesniGcmDecrypt(p0: Int, p1: Int, p2: Long, p3: Int, p4: Int, p5: Int, p6: Int): Long

internal actual fun openExternAesniGcmDecrypt(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi): SizeT {
    val keyLayout = AesKey.typeLayout()
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    val ivecValue = ivec.value
    val ivecLayout = PrimitiveArrayLayouts.uByteArray(ivecValue.size)
    val ivecSize = maxOf(1L, ivecLayout.sizeBytes)
    val ivecAlign = maxOf(1L, ivecLayout.alignBytes)
    var ivecAddr = 0L
    val htableLayout = HTable.typeLayout()
    val htableSize = maxOf(1L, htableLayout.sizeBytes)
    val htableAlign = maxOf(1L, htableLayout.alignBytes)
    var htableAddr = 0L
    val xiValue = xi.value
    val xiLayout = PrimitiveArrayLayouts.uByteArray(xiValue.size)
    val xiSize = maxOf(1L, xiLayout.sizeBytes)
    val xiAlign = maxOf(1L, xiLayout.alignBytes)
    var xiAddr = 0L
    try {
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        ivecAddr = kmAlloc(ivecSize, ivecAlign)
        ivecLayout.writeNative(ivecAddr, ivecValue)
        htableAddr = kmAlloc(htableSize, htableAlign)
        htableLayout.writeNative(htableAddr, htable)
        xiAddr = kmAlloc(xiSize, xiAlign)
        xiLayout.writeNative(xiAddr, xiValue)
        val kmResult = wasiRingAeadAesgcmAeshwclmulmovbeX8664mainOpenExternAesniGcmDecrypt(input.rawAddress.toInt(), output.rawAddress.toInt(), len.toLong(), keyAddr.toInt(), ivecAddr.toInt(), htableAddr.toInt(), xiAddr.toInt()).toULong()
        val ivecAfter = ivecLayout.readNative(ivecAddr)
        ivec.value = ivecAfter
        val xiAfter = xiLayout.readNative(xiAddr)
        xi.value = xiAfter
        return kmResult
    } finally {
        if (xiAddr != 0L) kmDealloc(xiAddr, xiSize, xiAlign)
        if (htableAddr != 0L) kmDealloc(htableAddr, htableSize, htableAlign)
        if (ivecAddr != 0L) kmDealloc(ivecAddr, ivecSize, ivecAlign)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

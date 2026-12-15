@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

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

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringAeadAesFallbackNewExternAesNohwSetEncryptKey")
private external fun wasiRingAeadAesFallbackNewExternAesNohwSetEncryptKey(p0: Int, p1: Int, p2: Int): Int

internal actual fun newExternAesNohwSetEncryptKey(userKey: ConstPtr, bits: BitLength<CInt>, key: MutPtr): CInt {
    val bitsLayout = BitLength.typeLayout<CInt>(PrimitiveLayouts.I32)
    val bitsSize = maxOf(1L, bitsLayout.sizeBytes)
    val bitsAlign = maxOf(1L, bitsLayout.alignBytes)
    var bitsAddr = 0L
    try {
        bitsAddr = kmAlloc(bitsSize, bitsAlign)
        bitsLayout.writeNative(bitsAddr, bits)
        val kmResult = wasiRingAeadAesFallbackNewExternAesNohwSetEncryptKey(userKey.rawAddress.toInt(), bitsAddr.toInt(), key.rawAddress.toInt())
        return kmResult
    } finally {
        if (bitsAddr != 0L) kmDealloc(bitsAddr, bitsSize, bitsAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringAeadAesFallbackEncryptBlockExternAesNohwEncrypt")
private external fun wasiRingAeadAesFallbackEncryptBlockExternAesNohwEncrypt(p0: Int, p1: Int, p2: Int)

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
        wasiRingAeadAesFallbackEncryptBlockExternAesNohwEncrypt(aAddr.toInt(), r.rawAddress.toInt(), keyAddr.toInt())
    } finally {
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
        if (aAddr != 0L) kmDealloc(aAddr, aSize, aAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringAeadAesFallbackCtr32EncryptWithinExternAesNohwCtr32EncryptBlocks")
private external fun wasiRingAeadAesFallbackCtr32EncryptWithinExternAesNohwCtr32EncryptBlocks(p0: Int, p1: Int, p2: Long, p3: Int, p4: Int)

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
        wasiRingAeadAesFallbackCtr32EncryptWithinExternAesNohwCtr32EncryptBlocks(input.rawAddress.toInt(), output.rawAddress.toInt(), blocks.get().toLong(), keyAddr.toInt(), ivecAddr.toInt())
    } finally {
        if (ivecAddr != 0L) kmDealloc(ivecAddr, ivecSize, ivecAlign)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

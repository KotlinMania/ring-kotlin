@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.aead.aes.hw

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
@kotlin.wasm.WasmImport("ring", "ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyAlt")
private external fun wasiRingAeadAesHwX8664mainNewExternAesHwSetEncryptKeyAlt(p0: Int, p1: Int, p2: Int): Int

internal actual fun newExternAesHwSetEncryptKeyAlt(userKey: ConstPtr, bits: BitLength<CInt>, key: MutPtr): CInt {
    val bitsLayout = BitLength.typeLayout<CInt>(PrimitiveLayouts.I32)
    val bitsSize = maxOf(1L, bitsLayout.sizeBytes)
    val bitsAlign = maxOf(1L, bitsLayout.alignBytes)
    var bitsAddr = 0L
    try {
        bitsAddr = kmAlloc(bitsSize, bitsAlign)
        bitsLayout.writeNative(bitsAddr, bits)
        val kmResult = wasiRingAeadAesHwX8664mainNewExternAesHwSetEncryptKeyAlt(userKey.rawAddress.toInt(), bitsAddr.toInt(), key.rawAddress.toInt())
        return kmResult
    } finally {
        if (bitsAddr != 0L) kmDealloc(bitsAddr, bitsSize, bitsAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyBase")
private external fun wasiRingAeadAesHwX8664mainNewExternAesHwSetEncryptKeyBase(p0: Int, p1: Int, p2: Int): Int

internal actual fun newExternAesHwSetEncryptKeyBase(userKey: ConstPtr, bits: BitLength<CInt>, key: MutPtr): CInt {
    val bitsLayout = BitLength.typeLayout<CInt>(PrimitiveLayouts.I32)
    val bitsSize = maxOf(1L, bitsLayout.sizeBytes)
    val bitsAlign = maxOf(1L, bitsLayout.alignBytes)
    var bitsAddr = 0L
    try {
        bitsAddr = kmAlloc(bitsSize, bitsAlign)
        bitsLayout.writeNative(bitsAddr, bits)
        val kmResult = wasiRingAeadAesHwX8664mainNewExternAesHwSetEncryptKeyBase(userKey.rawAddress.toInt(), bitsAddr.toInt(), key.rawAddress.toInt())
        return kmResult
    } finally {
        if (bitsAddr != 0L) kmDealloc(bitsAddr, bitsSize, bitsAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringAeadAesHwX8664mainCtr32EncryptWithinExternAesHwCtr32EncryptBlocks")
private external fun wasiRingAeadAesHwX8664mainCtr32EncryptWithinExternAesHwCtr32EncryptBlocks(p0: Int, p1: Int, p2: Long, p3: Int, p4: Int)

internal actual fun ctr32EncryptWithinExternAesHwCtr32EncryptBlocks(input: ConstPtr, output: MutPtr, blocks: NonZeroSizeT, key: AesKey, ivec: Counter) {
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
        wasiRingAeadAesHwX8664mainCtr32EncryptWithinExternAesHwCtr32EncryptBlocks(input.rawAddress.toInt(), output.rawAddress.toInt(), blocks.get().toLong(), keyAddr.toInt(), ivecAddr.toInt())
    } finally {
        if (ivecAddr != 0L) kmDealloc(ivecAddr, ivecSize, ivecAlign)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

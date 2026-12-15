@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.aes.fallback

import io.github.kotlinmania.ring.aead.aes.Block
import io.github.kotlinmania.ring.aead.aes.fallback.cinterop.ringAeadAesFallbackCtr32EncryptWithinExternAesNohwCtr32EncryptBlocks
import io.github.kotlinmania.ring.aead.aes.fallback.cinterop.ringAeadAesFallbackEncryptBlockExternAesNohwEncrypt
import io.github.kotlinmania.ring.aead.aes.fallback.cinterop.ringAeadAesFallbackNewExternAesNohwSetEncryptKey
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
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun newExternAesNohwSetEncryptKey(userKey: ConstPtr, bits: BitLength<CInt>, key: MutPtr): CInt {
    val bitsLayout = BitLength.typeLayout<CInt>(PrimitiveLayouts.I32)
    val bitsSize = maxOf(1L, bitsLayout.sizeBytes)
    val bitsAlign = maxOf(1L, bitsLayout.alignBytes)
    var bitsAddr = 0L
    try {
        bitsAddr = kmAlloc(bitsSize, bitsAlign)
        bitsLayout.writeNative(bitsAddr, bits)
        val kmResult = ringAeadAesFallbackNewExternAesNohwSetEncryptKey(userKey.rawAddress.toCPointer<ByteVar>(), bitsAddr.toCPointer<ByteVar>(), key.rawAddress.toCPointer<ByteVar>())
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
        ringAeadAesFallbackEncryptBlockExternAesNohwEncrypt(aAddr.toCPointer<ByteVar>(), r.rawAddress.toCPointer<ByteVar>(), keyAddr.toCPointer<ByteVar>())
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
        ringAeadAesFallbackCtr32EncryptWithinExternAesNohwCtr32EncryptBlocks(input.rawAddress.toCPointer<ByteVar>(), output.rawAddress.toCPointer<ByteVar>(), blocks.get().toULong(), keyAddr.toCPointer<ByteVar>(), ivecAddr.toCPointer<ByteVar>())
    } finally {
        if (ivecAddr != 0L) kmDealloc(ivecAddr, ivecSize, ivecAlign)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

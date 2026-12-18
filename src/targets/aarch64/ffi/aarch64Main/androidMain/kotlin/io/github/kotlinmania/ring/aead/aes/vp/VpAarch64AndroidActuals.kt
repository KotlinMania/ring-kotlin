@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.aes.vp

import io.github.kotlinmania.ring.aead.aes.ffi.AesKey
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.toCInt
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object AeadAesVpAarch64mainJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringAeadAesVpAarch64mainNewExternVpaesSetEncryptKey(userKey: Long, bits: Int, key: Long): Int

    @JvmStatic
    external fun ringAeadAesVpAarch64mainCtr32EncryptWithinExternVpaesCtr32EncryptBlocks(input: Long, output: Long, blocks: Long, key: Long, ivec: Long)
}

internal actual fun newExternVpaesSetEncryptKey(userKey: ConstPtr, bits: BitLength<CInt>, key: MutPtr): CInt =
    AeadAesVpAarch64mainJniBridge.ringAeadAesVpAarch64mainNewExternVpaesSetEncryptKey(userKey.rawAddress, bits.value.toInt(), key.rawAddress).toCInt()

internal actual fun ctr32EncryptWithinExternVpaesCtr32EncryptBlocks(input: ConstPtr, output: MutPtr, blocks: NonZeroSizeT, key: AesKey, ivec: Counter) {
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
        AeadAesVpAarch64mainJniBridge.ringAeadAesVpAarch64mainCtr32EncryptWithinExternVpaesCtr32EncryptBlocks(input.rawAddress, output.rawAddress, blocks.get().toLong(), keyAddr, ivecAddr)
    } finally {
        if (ivecAddr != 0L) kmDealloc(ivecAddr, ivecSize, ivecAlign)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.aes.hw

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

private object AeadAesHwAarch64mainJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringAeadAesHwAarch64mainNewExternAesHwSetEncryptKey(userKey: Long, bits: Int, key: Long): Int

    @JvmStatic
    external fun ringAeadAesHwAarch64mainCtr32EncryptWithinExternAesHwCtr32EncryptBlocks(input: Long, output: Long, blocks: Long, key: Long, ivec: Long)
}

internal actual fun newExternAesHwSetEncryptKey(userKey: ConstPtr, bits: BitLength<CInt>, key: MutPtr): CInt =
    AeadAesHwAarch64mainJniBridge.ringAeadAesHwAarch64mainNewExternAesHwSetEncryptKey(userKey.rawAddress, bits.value.toInt(), key.rawAddress).toCInt()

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
        AeadAesHwAarch64mainJniBridge.ringAeadAesHwAarch64mainCtr32EncryptWithinExternAesHwCtr32EncryptBlocks(input.rawAddress, output.rawAddress, blocks.get().toLong(), keyAddr, ivecAddr)
    } finally {
        if (ivecAddr != 0L) kmDealloc(ivecAddr, ivecSize, ivecAlign)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

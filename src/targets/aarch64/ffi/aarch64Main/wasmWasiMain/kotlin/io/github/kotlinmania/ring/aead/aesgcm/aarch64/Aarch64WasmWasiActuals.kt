@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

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

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringAeadAesgcmAarch64Aarch64mainSealWholeExternAesGcmEncKernel")
private external fun wasiRingAeadAesgcmAarch64Aarch64mainSealWholeExternAesGcmEncKernel(p0: Int, p1: Long, p2: Int, p3: Int, p4: Int, p5: Int, p6: Int)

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
        wasiRingAeadAesgcmAarch64Aarch64mainSealWholeExternAesGcmEncKernel(input.rawAddress.toInt(), inBits.value.get().toLong(), output.rawAddress.toInt(), xiAddr.toInt(), ivecAddr.toInt(), keyAddr.toInt(), htableAddr.toInt())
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

@kotlin.wasm.WasmImport("ring", "ringAeadAesgcmAarch64Aarch64mainOpenWholeExternAesGcmDecKernel")
private external fun wasiRingAeadAesgcmAarch64Aarch64mainOpenWholeExternAesGcmDecKernel(p0: Int, p1: Long, p2: Int, p3: Int, p4: Int, p5: Int, p6: Int)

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
        wasiRingAeadAesgcmAarch64Aarch64mainOpenWholeExternAesGcmDecKernel(input1.rawAddress.toInt(), inBits.value.get().toLong(), output1.rawAddress.toInt(), xiAddr.toInt(), ivecAddr.toInt(), keyAddr.toInt(), htableAddr.toInt())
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

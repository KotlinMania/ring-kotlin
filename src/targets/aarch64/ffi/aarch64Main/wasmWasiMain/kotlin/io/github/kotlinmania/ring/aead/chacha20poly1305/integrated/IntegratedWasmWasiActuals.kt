@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.aead.chacha20poly1305.integrated

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringAeadChacha20poly1305IntegratedAarch64mainSealExternChacha20Poly1305Seal")
private external fun wasiRingAeadChacha20poly1305IntegratedAarch64mainSealExternChacha20Poly1305Seal(p0: Int, p1: Int, p2: Long, p3: Int, p4: Long, p5: Int)

internal actual fun <SealDataIn> sealExternChacha20Poly1305Seal(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: ULong, ad: ConstPtr, adLen: ULong, data: InOut<SealDataIn>, typeLayoutSealDataIn: TypeLayout<SealDataIn>) {
    val dataLayout = InOut.typeLayout<SealDataIn>(typeLayoutSealDataIn)
    val dataSize = maxOf(1L, dataLayout.sizeBytes)
    val dataAlign = maxOf(1L, dataLayout.alignBytes)
    var dataAddr = 0L
    try {
        dataAddr = kmAlloc(dataSize, dataAlign)
        dataLayout.writeNative(dataAddr, data)
        wasiRingAeadChacha20poly1305IntegratedAarch64mainSealExternChacha20Poly1305Seal(outCiphertext.rawAddress.toInt(), plaintext.rawAddress.toInt(), plaintextLen.toLong(), ad.rawAddress.toInt(), adLen.toLong(), dataAddr.toInt())
        val dataAfter = dataLayout.readNative(dataAddr)
        data.input = dataAfter.input
        data.out = dataAfter.out
    } finally {
        if (dataAddr != 0L) kmDealloc(dataAddr, dataSize, dataAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringAeadChacha20poly1305IntegratedAarch64mainOpenExternChacha20Poly1305Open")
private external fun wasiRingAeadChacha20poly1305IntegratedAarch64mainOpenExternChacha20Poly1305Open(p0: Int, p1: Int, p2: Long, p3: Int, p4: Long, p5: Int)

internal actual fun <OpenDataIn> openExternChacha20Poly1305Open(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<OpenDataIn>, typeLayoutOpenDataIn: TypeLayout<OpenDataIn>) {
    val data1Layout = InOut.typeLayout<OpenDataIn>(typeLayoutOpenDataIn)
    val data1Size = maxOf(1L, data1Layout.sizeBytes)
    val data1Align = maxOf(1L, data1Layout.alignBytes)
    var data1Addr = 0L
    try {
        data1Addr = kmAlloc(data1Size, data1Align)
        data1Layout.writeNative(data1Addr, data1)
        wasiRingAeadChacha20poly1305IntegratedAarch64mainOpenExternChacha20Poly1305Open(outPlaintext.rawAddress.toInt(), ciphertext.rawAddress.toInt(), plaintextLen.toLong(), ad1.rawAddress.toInt(), adLen1.toLong(), data1Addr.toInt())
        val data1After = data1Layout.readNative(data1Addr)
        data1.input = data1After.input
        data1.out = data1After.out
    } finally {
        if (data1Addr != 0L) kmDealloc(data1Addr, data1Size, data1Align)
    }
}

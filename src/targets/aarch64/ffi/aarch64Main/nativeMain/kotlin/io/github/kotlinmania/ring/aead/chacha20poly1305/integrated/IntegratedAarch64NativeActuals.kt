@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha20poly1305.integrated

import io.github.kotlinmania.ring.aead.chacha20poly1305.integrated.cinterop.ringAeadChacha20poly1305IntegratedAarch64mainOpenExternChacha20Poly1305Open
import io.github.kotlinmania.ring.aead.chacha20poly1305.integrated.cinterop.ringAeadChacha20poly1305IntegratedAarch64mainSealExternChacha20Poly1305Seal
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun <SealDataIn> sealExternChacha20Poly1305Seal(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: Usize, ad: ConstPtr, adLen: Usize, data: InOut<SealDataIn>, typeLayoutSealDataIn: TypeLayout<SealDataIn>) {
    val dataLayout = InOut.typeLayout<SealDataIn>(typeLayoutSealDataIn)
    val dataSize = maxOf(1L, dataLayout.sizeBytes)
    val dataAlign = maxOf(1L, dataLayout.alignBytes)
    var dataAddr = 0L
    try {
        dataAddr = kmAlloc(dataSize, dataAlign)
        dataLayout.writeNative(dataAddr, data)
        ringAeadChacha20poly1305IntegratedAarch64mainSealExternChacha20Poly1305Seal(outCiphertext.rawAddress.toCPointer<ByteVar>(), plaintext.rawAddress.toCPointer<ByteVar>(), plaintextLen.toULong(), ad.rawAddress.toCPointer<ByteVar>(), adLen.toULong(), dataAddr.toCPointer<ByteVar>())
        val dataAfter = dataLayout.readNative(dataAddr)
        data.input = dataAfter.input
        data.out = dataAfter.out
    } finally {
        if (dataAddr != 0L) kmDealloc(dataAddr, dataSize, dataAlign)
    }
}

internal actual fun <OpenDataIn> openExternChacha20Poly1305Open(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: Usize, ad1: ConstPtr, adLen1: Usize, data1: InOut<OpenDataIn>, typeLayoutOpenDataIn: TypeLayout<OpenDataIn>) {
    val data1Layout = InOut.typeLayout<OpenDataIn>(typeLayoutOpenDataIn)
    val data1Size = maxOf(1L, data1Layout.sizeBytes)
    val data1Align = maxOf(1L, data1Layout.alignBytes)
    var data1Addr = 0L
    try {
        data1Addr = kmAlloc(data1Size, data1Align)
        data1Layout.writeNative(data1Addr, data1)
        ringAeadChacha20poly1305IntegratedAarch64mainOpenExternChacha20Poly1305Open(outPlaintext.rawAddress.toCPointer<ByteVar>(), ciphertext.rawAddress.toCPointer<ByteVar>(), plaintextLen.toULong(), ad1.rawAddress.toCPointer<ByteVar>(), adLen1.toULong(), data1Addr.toCPointer<ByteVar>())
        val data1After = data1Layout.readNative(data1Addr)
        data1.input = data1After.input
        data1.out = data1After.out
    } finally {
        if (data1Addr != 0L) kmDealloc(data1Addr, data1Size, data1Align)
    }
}

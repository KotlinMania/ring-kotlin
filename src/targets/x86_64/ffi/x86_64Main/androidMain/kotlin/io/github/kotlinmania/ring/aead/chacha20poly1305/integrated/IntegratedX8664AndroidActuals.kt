@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha20poly1305.integrated

import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object AeadChacha20poly1305IntegratedX8664mainJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealAvx2(outCiphertext: Long, plaintext: Long, plaintextLen: Long, ad1: Long, adLen1: Long, data1: Long)

    @JvmStatic
    external fun ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealSse41(outCiphertext: Long, plaintext: Long, plaintextLen: Long, ad1: Long, adLen1: Long, data1: Long)

    @JvmStatic
    external fun ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenAvx2(outPlaintext: Long, ciphertext: Long, plaintextLen: Long, ad1: Long, adLen1: Long, data1: Long)

    @JvmStatic
    external fun ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenSse41(outPlaintext: Long, ciphertext: Long, plaintextLen: Long, ad1: Long, adLen1: Long, data1: Long)
}

internal actual fun <SealDataIn> sealExternChacha20Poly1305SealAvx2(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: Usize, ad1: ConstPtr, adLen1: Usize, data1: InOut<SealDataIn>, typeLayoutSealDataIn: TypeLayout<SealDataIn>) {
    val data1Layout = InOut.typeLayout<SealDataIn>(typeLayoutSealDataIn)
    val data1Size = maxOf(1L, data1Layout.sizeBytes)
    val data1Align = maxOf(1L, data1Layout.alignBytes)
    var data1Addr = 0L
    try {
        data1Addr = kmAlloc(data1Size, data1Align)
        data1Layout.writeNative(data1Addr, data1)
        AeadChacha20poly1305IntegratedX8664mainJniBridge.ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealAvx2(outCiphertext.rawAddress, plaintext.rawAddress, plaintextLen.toLong(), ad1.rawAddress, adLen1.toLong(), data1Addr)
        val data1After = data1Layout.readNative(data1Addr)
        data1.input = data1After.input
        data1.out = data1After.out
    } finally {
        if (data1Addr != 0L) kmDealloc(data1Addr, data1Size, data1Align)
    }
}

internal actual fun <SealDataIn> sealExternChacha20Poly1305SealSse41(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: Usize, ad1: ConstPtr, adLen1: Usize, data1: InOut<SealDataIn>, typeLayoutSealDataIn: TypeLayout<SealDataIn>) {
    val data1Layout = InOut.typeLayout<SealDataIn>(typeLayoutSealDataIn)
    val data1Size = maxOf(1L, data1Layout.sizeBytes)
    val data1Align = maxOf(1L, data1Layout.alignBytes)
    var data1Addr = 0L
    try {
        data1Addr = kmAlloc(data1Size, data1Align)
        data1Layout.writeNative(data1Addr, data1)
        AeadChacha20poly1305IntegratedX8664mainJniBridge.ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealSse41(outCiphertext.rawAddress, plaintext.rawAddress, plaintextLen.toLong(), ad1.rawAddress, adLen1.toLong(), data1Addr)
        val data1After = data1Layout.readNative(data1Addr)
        data1.input = data1After.input
        data1.out = data1After.out
    } finally {
        if (data1Addr != 0L) kmDealloc(data1Addr, data1Size, data1Align)
    }
}

internal actual fun <OpenDataIn> openExternChacha20Poly1305OpenAvx2(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: Usize, ad1: ConstPtr, adLen1: Usize, data1: InOut<OpenDataIn>, typeLayoutOpenDataIn: TypeLayout<OpenDataIn>) {
    val data1Layout = InOut.typeLayout<OpenDataIn>(typeLayoutOpenDataIn)
    val data1Size = maxOf(1L, data1Layout.sizeBytes)
    val data1Align = maxOf(1L, data1Layout.alignBytes)
    var data1Addr = 0L
    try {
        data1Addr = kmAlloc(data1Size, data1Align)
        data1Layout.writeNative(data1Addr, data1)
        AeadChacha20poly1305IntegratedX8664mainJniBridge.ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenAvx2(outPlaintext.rawAddress, ciphertext.rawAddress, plaintextLen.toLong(), ad1.rawAddress, adLen1.toLong(), data1Addr)
        val data1After = data1Layout.readNative(data1Addr)
        data1.input = data1After.input
        data1.out = data1After.out
    } finally {
        if (data1Addr != 0L) kmDealloc(data1Addr, data1Size, data1Align)
    }
}

internal actual fun <OpenDataIn> openExternChacha20Poly1305OpenSse41(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: Usize, ad1: ConstPtr, adLen1: Usize, data1: InOut<OpenDataIn>, typeLayoutOpenDataIn: TypeLayout<OpenDataIn>) {
    val data1Layout = InOut.typeLayout<OpenDataIn>(typeLayoutOpenDataIn)
    val data1Size = maxOf(1L, data1Layout.sizeBytes)
    val data1Align = maxOf(1L, data1Layout.alignBytes)
    var data1Addr = 0L
    try {
        data1Addr = kmAlloc(data1Size, data1Align)
        data1Layout.writeNative(data1Addr, data1)
        AeadChacha20poly1305IntegratedX8664mainJniBridge.ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenSse41(outPlaintext.rawAddress, ciphertext.rawAddress, plaintextLen.toLong(), ad1.rawAddress, adLen1.toLong(), data1Addr)
        val data1After = data1Layout.readNative(data1Addr)
        data1.input = data1After.input
        data1.out = data1After.out
    } finally {
        if (data1Addr != 0L) kmDealloc(data1Addr, data1Size, data1Align)
    }
}

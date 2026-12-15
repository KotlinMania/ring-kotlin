@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.aead.chacha20poly1305.integrated

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealAvx2")
private external fun wasiRingAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealAvx2(p0: Int, p1: Int, p2: Long, p3: Int, p4: Long, p5: Int)

internal actual fun <SealDataIn> sealExternChacha20Poly1305SealAvx2(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<SealDataIn>, typeLayoutSealDataIn: TypeLayout<SealDataIn>) {
    val data1Layout = InOut.typeLayout<SealDataIn>(typeLayoutSealDataIn)
    val data1Size = maxOf(1L, data1Layout.sizeBytes)
    val data1Align = maxOf(1L, data1Layout.alignBytes)
    var data1Addr = 0L
    try {
        data1Addr = kmAlloc(data1Size, data1Align)
        data1Layout.writeNative(data1Addr, data1)
        wasiRingAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealAvx2(outCiphertext.rawAddress.toInt(), plaintext.rawAddress.toInt(), plaintextLen.toLong(), ad1.rawAddress.toInt(), adLen1.toLong(), data1Addr.toInt())
        val data1After = data1Layout.readNative(data1Addr)
        data1.input = data1After.input
        data1.out = data1After.out
    } finally {
        if (data1Addr != 0L) kmDealloc(data1Addr, data1Size, data1Align)
    }
}

@kotlin.wasm.WasmImport("ring", "ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealSse41")
private external fun wasiRingAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealSse41(p0: Int, p1: Int, p2: Long, p3: Int, p4: Long, p5: Int)

internal actual fun <SealDataIn> sealExternChacha20Poly1305SealSse41(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<SealDataIn>, typeLayoutSealDataIn: TypeLayout<SealDataIn>) {
    val data1Layout = InOut.typeLayout<SealDataIn>(typeLayoutSealDataIn)
    val data1Size = maxOf(1L, data1Layout.sizeBytes)
    val data1Align = maxOf(1L, data1Layout.alignBytes)
    var data1Addr = 0L
    try {
        data1Addr = kmAlloc(data1Size, data1Align)
        data1Layout.writeNative(data1Addr, data1)
        wasiRingAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealSse41(outCiphertext.rawAddress.toInt(), plaintext.rawAddress.toInt(), plaintextLen.toLong(), ad1.rawAddress.toInt(), adLen1.toLong(), data1Addr.toInt())
        val data1After = data1Layout.readNative(data1Addr)
        data1.input = data1After.input
        data1.out = data1After.out
    } finally {
        if (data1Addr != 0L) kmDealloc(data1Addr, data1Size, data1Align)
    }
}

@kotlin.wasm.WasmImport("ring", "ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenAvx2")
private external fun wasiRingAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenAvx2(p0: Int, p1: Int, p2: Long, p3: Int, p4: Long, p5: Int)

internal actual fun <OpenDataIn> openExternChacha20Poly1305OpenAvx2(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<OpenDataIn>, typeLayoutOpenDataIn: TypeLayout<OpenDataIn>) {
    val data1Layout = InOut.typeLayout<OpenDataIn>(typeLayoutOpenDataIn)
    val data1Size = maxOf(1L, data1Layout.sizeBytes)
    val data1Align = maxOf(1L, data1Layout.alignBytes)
    var data1Addr = 0L
    try {
        data1Addr = kmAlloc(data1Size, data1Align)
        data1Layout.writeNative(data1Addr, data1)
        wasiRingAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenAvx2(outPlaintext.rawAddress.toInt(), ciphertext.rawAddress.toInt(), plaintextLen.toLong(), ad1.rawAddress.toInt(), adLen1.toLong(), data1Addr.toInt())
        val data1After = data1Layout.readNative(data1Addr)
        data1.input = data1After.input
        data1.out = data1After.out
    } finally {
        if (data1Addr != 0L) kmDealloc(data1Addr, data1Size, data1Align)
    }
}

@kotlin.wasm.WasmImport("ring", "ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenSse41")
private external fun wasiRingAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenSse41(p0: Int, p1: Int, p2: Long, p3: Int, p4: Long, p5: Int)

internal actual fun <OpenDataIn> openExternChacha20Poly1305OpenSse41(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<OpenDataIn>, typeLayoutOpenDataIn: TypeLayout<OpenDataIn>) {
    val data1Layout = InOut.typeLayout<OpenDataIn>(typeLayoutOpenDataIn)
    val data1Size = maxOf(1L, data1Layout.sizeBytes)
    val data1Align = maxOf(1L, data1Layout.alignBytes)
    var data1Addr = 0L
    try {
        data1Addr = kmAlloc(data1Size, data1Align)
        data1Layout.writeNative(data1Addr, data1)
        wasiRingAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenSse41(outPlaintext.rawAddress.toInt(), ciphertext.rawAddress.toInt(), plaintextLen.toLong(), ad1.rawAddress.toInt(), adLen1.toLong(), data1Addr.toInt())
        val data1After = data1Layout.readNative(data1Addr)
        data1.input = data1After.input
        data1.out = data1After.out
    } finally {
        if (data1Addr != 0L) kmDealloc(data1Addr, data1Size, data1Align)
    }
}

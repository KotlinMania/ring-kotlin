@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha20poly1305.integrated

import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ExperimentalForeignApi

internal fun sealExternChacha20Poly1305SealAvx2(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<SealDataIn>) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for sealExternChacha20Poly1305SealAvx2")
}

internal fun sealExternChacha20Poly1305SealSse41(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<SealDataIn>) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for sealExternChacha20Poly1305SealSse41")
}

internal fun openExternChacha20Poly1305OpenAvx2(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<OpenDataIn>) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for openExternChacha20Poly1305OpenAvx2")
}

internal fun openExternChacha20Poly1305OpenSse41(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<OpenDataIn>) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for openExternChacha20Poly1305OpenSse41")
}

@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha20poly1305.integrated

import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ExperimentalForeignApi

internal fun sealExternChacha20Poly1305Seal(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: ULong, ad: ConstPtr, adLen: ULong, data: InOut<SealDataIn>) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for sealExternChacha20Poly1305Seal")
}

internal fun openExternChacha20Poly1305Open(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<OpenDataIn>) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for openExternChacha20Poly1305Open")
}

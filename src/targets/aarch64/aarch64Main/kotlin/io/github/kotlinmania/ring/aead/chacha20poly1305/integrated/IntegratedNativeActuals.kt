@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha20poly1305.integrated

import io.github.kotlinmania.ring.aead.chacha20poly1305.integrated.cinterop.ringAeadChacha20poly1305IntegratedAarch64mainOpenExternChacha20Poly1305Open
import io.github.kotlinmania.ring.aead.chacha20poly1305.integrated.cinterop.ringAeadChacha20poly1305IntegratedAarch64mainSealExternChacha20Poly1305Seal
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal fun sealExternChacha20Poly1305Seal(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: ULong, ad: ConstPtr, adLen: ULong, data: InOut<SealDataIn>) {
    ringAeadChacha20poly1305IntegratedAarch64mainSealExternChacha20Poly1305Seal(outCiphertext.rawAddress.toCPointer<ByteVar>(), plaintext.rawAddress.toCPointer<ByteVar>(), plaintextLen, ad.rawAddress.toCPointer<ByteVar>(), adLen, data.rawAddress.toCPointer<ByteVar>())
}

internal fun openExternChacha20Poly1305Open(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<OpenDataIn>) {
    ringAeadChacha20poly1305IntegratedAarch64mainOpenExternChacha20Poly1305Open(outPlaintext.rawAddress.toCPointer<ByteVar>(), ciphertext.rawAddress.toCPointer<ByteVar>(), plaintextLen, ad1.rawAddress.toCPointer<ByteVar>(), adLen1, data1.rawAddress.toCPointer<ByteVar>())
}

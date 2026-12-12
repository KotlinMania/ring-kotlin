@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha20poly1305.integrated

import io.github.kotlinmania.ring.aead.chacha20poly1305.integrated.cinterop.ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenAvx2
import io.github.kotlinmania.ring.aead.chacha20poly1305.integrated.cinterop.ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenSse41
import io.github.kotlinmania.ring.aead.chacha20poly1305.integrated.cinterop.ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealAvx2
import io.github.kotlinmania.ring.aead.chacha20poly1305.integrated.cinterop.ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealSse41
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal fun sealExternChacha20Poly1305SealAvx2(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<SealDataIn>) {
    ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealAvx2(outCiphertext.rawAddress.toCPointer<ByteVar>(), plaintext.rawAddress.toCPointer<ByteVar>(), plaintextLen, ad1.rawAddress.toCPointer<ByteVar>(), adLen1, data1.rawAddress.toCPointer<ByteVar>())
}

internal fun sealExternChacha20Poly1305SealSse41(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<SealDataIn>) {
    ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealSse41(outCiphertext.rawAddress.toCPointer<ByteVar>(), plaintext.rawAddress.toCPointer<ByteVar>(), plaintextLen, ad1.rawAddress.toCPointer<ByteVar>(), adLen1, data1.rawAddress.toCPointer<ByteVar>())
}

internal fun openExternChacha20Poly1305OpenAvx2(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<OpenDataIn>) {
    ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenAvx2(outPlaintext.rawAddress.toCPointer<ByteVar>(), ciphertext.rawAddress.toCPointer<ByteVar>(), plaintextLen, ad1.rawAddress.toCPointer<ByteVar>(), adLen1, data1.rawAddress.toCPointer<ByteVar>())
}

internal fun openExternChacha20Poly1305OpenSse41(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<OpenDataIn>) {
    ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenSse41(outPlaintext.rawAddress.toCPointer<ByteVar>(), ciphertext.rawAddress.toCPointer<ByteVar>(), plaintextLen, ad1.rawAddress.toCPointer<ByteVar>(), adLen1, data1.rawAddress.toCPointer<ByteVar>())
}

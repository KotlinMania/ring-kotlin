@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.aesgcm.vaesclmulavx2

import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.aesgcm.vaesclmulavx2.cinterop.ringAeadAesgcmVaesclmulavx2X8664mainOpenWholeVaesClmulAvx2ExternAesGcmDecUpdateVaesAvx2
import io.github.kotlinmania.ring.aead.aesgcm.vaesclmulavx2.cinterop.ringAeadAesgcmVaesclmulavx2X8664mainSealWholeVaesClmulAvx2ExternAesGcmEncUpdateVaesAvx2
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal fun sealWholeVaesClmulAvx2ExternAesGcmEncUpdateVaesAvx2(input: ConstPtr, output: MutPtr, len: SizeT, key: ConstPtr, ivec: ConstPtr, htable: ConstPtr, xi: Xi) {
    ringAeadAesgcmVaesclmulavx2X8664mainSealWholeVaesClmulAvx2ExternAesGcmEncUpdateVaesAvx2(input.rawAddress.toCPointer<ByteVar>(), output.rawAddress.toCPointer<ByteVar>(), len, key.rawAddress.toCPointer<ByteVar>(), ivec.rawAddress.toCPointer<ByteVar>(), htable.rawAddress.toCPointer<ByteVar>(), xi.rawAddress.toCPointer<ByteVar>())
}

internal fun openWholeVaesClmulAvx2ExternAesGcmDecUpdateVaesAvx2(input: ConstPtr, output: MutPtr, len: SizeT, key: ConstPtr, ivec: Counter, htable: ConstPtr, xi: Xi) {
    ringAeadAesgcmVaesclmulavx2X8664mainOpenWholeVaesClmulAvx2ExternAesGcmDecUpdateVaesAvx2(input.rawAddress.toCPointer<ByteVar>(), output.rawAddress.toCPointer<ByteVar>(), len, key.rawAddress.toCPointer<ByteVar>(), ivec.rawAddress.toCPointer<ByteVar>(), htable.rawAddress.toCPointer<ByteVar>(), xi.rawAddress.toCPointer<ByteVar>())
}

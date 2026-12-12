@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.clmul

import io.github.kotlinmania.ring.aead.gcm.clmul.cinterop.ringAeadGcmClmulAarch64mainUpdateBlockExternGcmGmultClmul
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal fun updateBlockExternGcmGmultClmul(xi1: Xi, htable: ConstPtr) {
    ringAeadGcmClmulAarch64mainUpdateBlockExternGcmGmultClmul(xi1.rawAddress.toCPointer<ByteVar>(), htable.rawAddress.toCPointer<ByteVar>())
}

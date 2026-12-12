@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.neon

import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.aead.gcm.neon.cinterop.ringAeadGcmNeonAarch64mainUpdateBlockExternGcmGmultNeon
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal fun updateBlockExternGcmGmultNeon(xi1: Xi, htable: ConstPtr) {
    ringAeadGcmNeonAarch64mainUpdateBlockExternGcmGmultNeon(xi1.rawAddress.toCPointer<ByteVar>(), htable.rawAddress.toCPointer<ByteVar>())
}

@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.clmul

import io.github.kotlinmania.ring.aead.gcm.clmul.cinterop.ringAeadGcmClmulAarch64mainUpdateBlockExternGcmGmultClmul
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal fun updateBlockExternGcmGmultClmul(xi1: Xi, htable: ConstPtr) {
    val xi1Value = xi1.value
    val xi1Layout = PrimitiveArrayLayouts.uByteArray(xi1Value.size)
    val xi1Size = maxOf(1L, xi1Layout.sizeBytes)
    val xi1Align = maxOf(1L, xi1Layout.alignBytes)
    var xi1Addr = 0L
    try {
        xi1Addr = kmAlloc(xi1Size, xi1Align)
        xi1Layout.writeNative(xi1Addr, xi1Value)
        ringAeadGcmClmulAarch64mainUpdateBlockExternGcmGmultClmul(xi1Addr.toCPointer<ByteVar>(), htable.rawAddress.toCPointer<ByteVar>())
        val xi1After = xi1Layout.readNative(xi1Addr)
        xi1.value = xi1After
    } finally {
        if (xi1Addr != 0L) kmDealloc(xi1Addr, xi1Size, xi1Align)
    }
}

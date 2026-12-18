@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.bb

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.toCInt
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

private object BbJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringBbCryptoMemcmp(a: Long, b: Long, len: Long): Int
}

public actual fun cryptoMemcmp(a: ConstPtr, b: ConstPtr, len: NonZeroSizeT): CInt =
    BbJniBridge.ringBbCryptoMemcmp(a.rawAddress, b.rawAddress, len.get().toLong()).toCInt()

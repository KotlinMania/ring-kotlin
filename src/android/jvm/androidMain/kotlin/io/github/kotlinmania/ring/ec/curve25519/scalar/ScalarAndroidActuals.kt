@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.scalar

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts

private object EcCurve25519ScalarJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce(s: Long)

    @JvmStatic
    external fun ringEcCurve25519ScalarFromBytesMaskedExternX25519ScMask(a: Long)
}

internal actual fun fromSha512DigestReducedExternX25519ScReduce(s: UnreducedScalar) {
    val sLayout = PrimitiveArrayLayouts.uByteArray(s.size)
    val sSize = maxOf(1L, sLayout.sizeBytes)
    val sAlign = maxOf(1L, sLayout.alignBytes)
    var sAddr = 0L
    try {
        sAddr = kmAlloc(sSize, sAlign)
        sLayout.writeNative(sAddr, s)
        EcCurve25519ScalarJniBridge.ringEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce(sAddr)
        val sAfter = sLayout.readNative(sAddr)
        sAfter.copyInto(s)
    } finally {
        if (sAddr != 0L) kmDealloc(sAddr, sSize, sAlign)
    }
}

internal actual fun fromBytesMaskedExternX25519ScMask(a: UByteArray) {
    val aLayout = PrimitiveArrayLayouts.uByteArray(a.size)
    val aSize = maxOf(1L, aLayout.sizeBytes)
    val aAlign = maxOf(1L, aLayout.alignBytes)
    var aAddr = 0L
    try {
        aAddr = kmAlloc(aSize, aAlign)
        aLayout.writeNative(aAddr, a)
        EcCurve25519ScalarJniBridge.ringEcCurve25519ScalarFromBytesMaskedExternX25519ScMask(aAddr)
        val aAfter = aLayout.readNative(aAddr)
        aAfter.copyInto(a)
    } finally {
        if (aAddr != 0L) kmDealloc(aAddr, aSize, aAlign)
    }
}

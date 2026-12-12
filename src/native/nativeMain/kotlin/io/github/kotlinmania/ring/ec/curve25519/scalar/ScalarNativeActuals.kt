@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.scalar

import io.github.kotlinmania.ring.ec.curve25519.scalar.cinterop.ringEcCurve25519ScalarFromBytesMaskedExternX25519ScMask
import io.github.kotlinmania.ring.ec.curve25519.scalar.cinterop.ringEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun fromSha512DigestReducedExternX25519ScReduce(s: UnreducedScalar) {
    val sLayout = PrimitiveArrayLayouts.uByteArray(s.size)
    val sSize = maxOf(1L, sLayout.sizeBytes)
    val sAlign = maxOf(1L, sLayout.alignBytes)
    var sAddr = 0L
    try {
        sAddr = kmAlloc(sSize, sAlign)
        sLayout.writeNative(sAddr, s)
        ringEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce(sAddr.toCPointer<ByteVar>())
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
        ringEcCurve25519ScalarFromBytesMaskedExternX25519ScMask(aAddr.toCPointer<ByteVar>())
        val aAfter = aLayout.readNative(aAddr)
        aAfter.copyInto(a)
    } finally {
        if (aAddr != 0L) kmDealloc(aAddr, aSize, aAlign)
    }
}

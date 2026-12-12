@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.scalar

import io.github.kotlinmania.ring.ec.curve25519.scalar.cinterop.ringEcCurve25519ScalarFromBytesMaskedExternX25519ScMask
import io.github.kotlinmania.ring.ec.curve25519.scalar.cinterop.ringEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun fromSha512DigestReducedExternX25519ScReduce(s: UnreducedScalar) {
    ringEcCurve25519ScalarFromSha512DigestReducedExternX25519ScReduce(s.rawAddress.toCPointer<ByteVar>())
}

internal actual fun fromBytesMaskedExternX25519ScMask(a: UByteArray) {
    ringEcCurve25519ScalarFromBytesMaskedExternX25519ScMask(a.rawAddress.toCPointer<ByteVar>())
}

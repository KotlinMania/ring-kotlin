@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.signing

import io.github.kotlinmania.ring.ec.curve25519.ed25519.signing.cinterop.ringEcCurve25519Ed25519SigningSignExternX25519ScMuladd
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun signExternX25519ScMuladd(s: UByteArray, a: ConstPtr, b: ConstPtr, c: ConstPtr) {
    ringEcCurve25519Ed25519SigningSignExternX25519ScMuladd(s.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b.rawAddress.toCPointer<ByteVar>(), c.rawAddress.toCPointer<ByteVar>())
}

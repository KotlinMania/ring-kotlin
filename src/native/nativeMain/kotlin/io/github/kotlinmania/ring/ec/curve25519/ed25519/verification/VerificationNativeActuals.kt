@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.verification

import io.github.kotlinmania.ring.ec.curve25519.ops.Point
import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import kotlinx.cinterop.ExperimentalForeignApi

public actual fun x25519GeDoubleScalarmultVartime(r: Point, aCoeff: Scalar, a: ConstPtr, bCoeff: Scalar) {
    throw UnsupportedOperationException("Unsupported C ABI bridge for x25519GeDoubleScalarmultVartime")
}

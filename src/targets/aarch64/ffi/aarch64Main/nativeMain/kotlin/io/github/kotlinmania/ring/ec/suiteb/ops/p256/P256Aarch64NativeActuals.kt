@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops.p256

import io.github.kotlinmania.ring.ec.suiteb.ops.p256.cinterop.ringEcSuitebOpsP256Aarch64mainPointMulBaseVartimeExternP256PointMulBaseVartime
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun pointMulBaseVartimeExternP256PointMulBaseVartime(r: MutPtr, gScalar1: ConstPtr) {
    ringEcSuitebOpsP256Aarch64mainPointMulBaseVartimeExternP256PointMulBaseVartime(r.rawAddress.toCPointer<ByteVar>(), gScalar1.rawAddress.toCPointer<ByteVar>())
}

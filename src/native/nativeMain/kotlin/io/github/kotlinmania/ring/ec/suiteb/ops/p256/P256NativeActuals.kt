@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops.p256

import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.cinterop.ringEcSuitebOpsP256P256MulMont
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.cinterop.ringEcSuitebOpsP256P256PointAdd
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.cinterop.ringEcSuitebOpsP256P256PointMul
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.cinterop.ringEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.cinterop.ringEcSuitebOpsP256P256ScalarMulMont
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.cinterop.ringEcSuitebOpsP256P256ScalarSqrRepMont
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.cinterop.ringEcSuitebOpsP256P256SqrMont
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.cinterop.ringEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun p256PointMulBaseImplExternP256PointMulBase(r: MutPtr, gScalar1: ConstPtr) {
    ringEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase(r.rawAddress.toCPointer<ByteVar>(), gScalar1.rawAddress.toCPointer<ByteVar>())
}

internal actual fun pointMulBaseVartimeExternP256PointMulBaseVartime(r: MutPtr, gScalar1: ConstPtr) {
    ringEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime(r.rawAddress.toCPointer<ByteVar>(), gScalar1.rawAddress.toCPointer<ByteVar>())
}

public actual fun p256MulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    ringEcSuitebOpsP256P256MulMont(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b.rawAddress.toCPointer<ByteVar>())
}

public actual fun p256SqrMont(r: MutPtr, a: ConstPtr) {
    ringEcSuitebOpsP256P256SqrMont(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>())
}

public actual fun p256PointAdd(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    ringEcSuitebOpsP256P256PointAdd(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b.rawAddress.toCPointer<ByteVar>())
}

public actual fun p256PointMul(r: MutPtr, pScalar: ConstPtr, pX: ConstPtr, pY: ConstPtr) {
    ringEcSuitebOpsP256P256PointMul(r.rawAddress.toCPointer<ByteVar>(), pScalar.rawAddress.toCPointer<ByteVar>(), pX.rawAddress.toCPointer<ByteVar>(), pY.rawAddress.toCPointer<ByteVar>())
}

public actual fun p256ScalarMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    ringEcSuitebOpsP256P256ScalarMulMont(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b.rawAddress.toCPointer<ByteVar>())
}

public actual fun p256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord) {
    ringEcSuitebOpsP256P256ScalarSqrRepMont(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), rep)
}

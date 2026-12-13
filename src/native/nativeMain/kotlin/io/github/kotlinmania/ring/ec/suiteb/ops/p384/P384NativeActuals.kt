@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops.p384

import io.github.kotlinmania.ring.ec.suiteb.ops.p384.cinterop.ringEcSuitebOpsP384P384ElemMulMont
import io.github.kotlinmania.ring.ec.suiteb.ops.p384.cinterop.ringEcSuitebOpsP384P384PointAdd
import io.github.kotlinmania.ring.ec.suiteb.ops.p384.cinterop.ringEcSuitebOpsP384P384PointMul
import io.github.kotlinmania.ring.ec.suiteb.ops.p384.cinterop.ringEcSuitebOpsP384P384ScalarMulMont
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

public actual fun p384ElemMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    ringEcSuitebOpsP384P384ElemMulMont(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b.rawAddress.toCPointer<ByteVar>())
}

public actual fun p384PointAdd(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    ringEcSuitebOpsP384P384PointAdd(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b.rawAddress.toCPointer<ByteVar>())
}

public actual fun p384PointMul(r: MutPtr, pScalar: ConstPtr, pX: ConstPtr, pY: ConstPtr) {
    ringEcSuitebOpsP384P384PointMul(r.rawAddress.toCPointer<ByteVar>(), pScalar.rawAddress.toCPointer<ByteVar>(), pX.rawAddress.toCPointer<ByteVar>(), pY.rawAddress.toCPointer<ByteVar>())
}

public actual fun p384ScalarMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    ringEcSuitebOpsP384P384ScalarMulMont(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b.rawAddress.toCPointer<ByteVar>())
}

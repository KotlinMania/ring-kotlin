@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops

import io.github.kotlinmania.ring.ec.suiteb.ops.cinterop.ringEcSuitebOpsAndroidNativeX64testP256ElemNegTestExternEcpNistz256Neg
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal fun p256ElemNegTestExternEcpNistz256Neg(r: MutPtr, a: ConstPtr) {
    ringEcSuitebOpsAndroidNativeX64testP256ElemNegTestExternEcpNistz256Neg(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>())
}

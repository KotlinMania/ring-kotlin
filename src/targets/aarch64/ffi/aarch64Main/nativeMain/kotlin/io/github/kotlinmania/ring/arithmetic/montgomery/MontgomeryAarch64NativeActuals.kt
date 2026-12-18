@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.ring.arithmetic.montgomery.cinterop.ringArithmeticMontgomeryAarch64mainLimbsMulMontExternBnMul4xMont
import io.github.kotlinmania.ring.arithmetic.montgomery.cinterop.ringArithmeticMontgomeryAarch64mainLimbsMulMontExternBnMulMontNohw
import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun limbsMulMontExternBnMul4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n1: ConstPtr, n01: N0, len: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        ringArithmeticMontgomeryAarch64mainLimbsMulMontExternBnMul4xMont(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b.rawAddress.toCPointer<ByteVar>(), n1.rawAddress.toCPointer<ByteVar>(), n01Addr.toCPointer<ByteVar>(), len.get().toULong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun limbsMulMontExternBnMulMontNohw(r: MutPtr, a: ConstPtr, b: ConstPtr, n1: ConstPtr, n01: N0, len: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        ringArithmeticMontgomeryAarch64mainLimbsMulMontExternBnMulMontNohw(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b.rawAddress.toCPointer<ByteVar>(), n1.rawAddress.toCPointer<ByteVar>(), n01Addr.toCPointer<ByteVar>(), len.get().toULong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

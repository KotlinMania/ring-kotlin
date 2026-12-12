@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.ring.arithmetic.montgomery.cinterop.ringArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace
import io.github.kotlinmania.ring.arithmetic.montgomery.cinterop.ringArithmeticMontgomeryLimbsMulAddLimb
import io.github.kotlinmania.ring.arithmetic.montgomery.cinterop.ringArithmeticMontgomeryLimbsMulMontExternBnMul4xMont
import io.github.kotlinmania.ring.arithmetic.montgomery.cinterop.ringArithmeticMontgomeryLimbsMulMontExternBnMulMontNohw
import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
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
        ringArithmeticMontgomeryLimbsMulMontExternBnMul4xMont(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b.rawAddress.toCPointer<ByteVar>(), n1.rawAddress.toCPointer<ByteVar>(), n01Addr.toCPointer<ByteVar>(), len.get().toULong())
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
        ringArithmeticMontgomeryLimbsMulMontExternBnMulMontNohw(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b.rawAddress.toCPointer<ByteVar>(), n1.rawAddress.toCPointer<ByteVar>(), n01Addr.toCPointer<ByteVar>(), len.get().toULong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun limbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1: MutPtr, numR: SizeT, a: MutPtr, numA: SizeT, n: ConstPtr, numN: SizeT, n01: N0): io.github.kotlinmania.ring.bssl.Result {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        val kmResult = Result(ringArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1.rawAddress.toCPointer<ByteVar>(), numR, a.rawAddress.toCPointer<ByteVar>(), numA, n.rawAddress.toCPointer<ByteVar>(), numN, n01Addr.toCPointer<ByteVar>()))
        return kmResult
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

public actual fun limbsMulAddLimb(r: MutPtr, a: ConstPtr, b: Limb, numLimbs: SizeT): Limb =
    ringArithmeticMontgomeryLimbsMulAddLimb(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b, numLimbs)

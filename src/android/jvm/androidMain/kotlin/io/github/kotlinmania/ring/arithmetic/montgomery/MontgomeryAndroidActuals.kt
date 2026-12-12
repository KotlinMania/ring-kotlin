@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result

private object ArithmeticMontgomeryJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1: Long, numR: Long, a: Long, numA: Long, n: Long, numN: Long, n01: Long): Int

    @JvmStatic
    external fun ringArithmeticMontgomeryLimbsMulAddLimb(r: Long, a: Long, b: Long, numLimbs: Long): Long
}

internal actual fun limbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1: MutPtr, numR: SizeT, a: MutPtr, numA: SizeT, n: ConstPtr, numN: SizeT, n01: ConstPtr): io.github.kotlinmania.ring.bssl.Result =
    Result(ArithmeticMontgomeryJniBridge.ringArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1.rawAddress, numR.toLong(), a.rawAddress, numA.toLong(), n.rawAddress, numN.toLong(), n01.rawAddress))

public actual fun limbsMulAddLimb(r: MutPtr, a: ConstPtr, b: Limb, numLimbs: SizeT): Limb =
    ArithmeticMontgomeryJniBridge.ringArithmeticMontgomeryLimbsMulAddLimb(r.rawAddress, a.rawAddress, b.toLong(), numLimbs.toLong()).toULong()

@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.ring.arithmetic.montgomery.cinterop.ringArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace
import io.github.kotlinmania.ring.arithmetic.montgomery.cinterop.ringArithmeticMontgomeryLimbsMulAddLimb
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun limbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1: MutPtr, numR: SizeT, a: MutPtr, numA: SizeT, n: ConstPtr, numN: SizeT, n01: ConstPtr): io.github.kotlinmania.ring.bssl.Result =
    Result(ringArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1.rawAddress.toCPointer<ByteVar>(), numR, a.rawAddress.toCPointer<ByteVar>(), numA, n.rawAddress.toCPointer<ByteVar>(), numN, n01.rawAddress.toCPointer<ByteVar>()))

public actual fun limbsMulAddLimb(r: MutPtr, a: ConstPtr, b: Limb, numLimbs: SizeT): Limb =
    ringArithmeticMontgomeryLimbsMulAddLimb(r.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), b, numLimbs)

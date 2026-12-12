@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.bigint

import io.github.kotlinmania.ring.arithmetic.bigint.cinterop.ringArithmeticBigintElemSubExternLimbsSubMod
import io.github.kotlinmania.ring.arithmetic.bigint.cinterop.ringArithmeticBigintGatherExternLimbsSelect51232
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.limb.Window
import io.github.kotlinmania.rustlang.core.mem.get
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun elemSubExternLimbsSubMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    ringArithmeticBigintElemSubExternLimbsSubMod(r.rawAddress.toCPointer<ByteVar>(), a1.rawAddress.toCPointer<ByteVar>(), b1.rawAddress.toCPointer<ByteVar>(), m1.rawAddress.toCPointer<ByteVar>(), numLimbs.get().toULong())
}

internal actual fun gatherExternLimbsSelect51232(r: MutPtr, table1: ConstPtr, numLimbs: SizeT, i1: Window): io.github.kotlinmania.ring.bssl.Result =
    Result(ringArithmeticBigintGatherExternLimbsSelect51232(r.rawAddress.toCPointer<ByteVar>(), table1.rawAddress.toCPointer<ByteVar>(), numLimbs, i1))

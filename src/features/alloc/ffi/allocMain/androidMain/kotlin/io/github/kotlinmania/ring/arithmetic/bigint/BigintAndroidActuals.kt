@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.bigint

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.limb.Window
import io.github.kotlinmania.rustlang.core.mem.get
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result

private object ArithmeticBigintJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringArithmeticBigintElemSubExternLimbsSubMod(r: Long, a1: Long, b1: Long, m1: Long, numLimbs: Long)

    @JvmStatic
    external fun ringArithmeticBigintGatherExternLimbsSelect51232(r: Long, table1: Long, numLimbs: Long, i1: Long): Int
}

internal actual fun elemSubExternLimbsSubMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    ArithmeticBigintJniBridge.ringArithmeticBigintElemSubExternLimbsSubMod(r.rawAddress, a1.rawAddress, b1.rawAddress, m1.rawAddress, numLimbs.get().toLong())
}

internal actual fun gatherExternLimbsSelect51232(r: MutPtr, table1: ConstPtr, numLimbs: SizeT, i1: Window): io.github.kotlinmania.ring.bssl.Result =
    Result(ArithmeticBigintJniBridge.ringArithmeticBigintGatherExternLimbsSelect51232(r.rawAddress, table1.rawAddress, numLimbs.toLong(), i1.toLong()))

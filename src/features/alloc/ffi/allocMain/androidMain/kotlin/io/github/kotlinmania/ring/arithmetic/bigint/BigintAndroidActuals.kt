@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.bigint

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.limb.Window
import io.github.kotlinmania.rustlang.core.intrinsics.kmAllocZeroed
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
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
    external fun ringArithmeticBigintGatherExternLimbsSelect51232(r: Long, table1: Long, numLimbs: Long, i1: Long, kmRetAddr: Long)
}

internal actual fun elemSubExternLimbsSubMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    ArithmeticBigintJniBridge.ringArithmeticBigintElemSubExternLimbsSubMod(r.rawAddress, a1.rawAddress, b1.rawAddress, m1.rawAddress, numLimbs.get().toLong())
}

internal actual fun gatherExternLimbsSelect51232(r: MutPtr, table1: ConstPtr, numLimbs: SizeT, i1: Window): io.github.kotlinmania.ring.bssl.Result {
    val kmRetLayout =
        io.github.kotlinmania.ring.bssl.Result
            .typeLayout()
    val kmRetSize = maxOf(1L, kmRetLayout.sizeBytes)
    val kmRetAlign = maxOf(1L, kmRetLayout.alignBytes)
    var kmRetAddr = 0L
    try {
        kmRetAddr = kmAllocZeroed(kmRetSize, kmRetAlign)
        ArithmeticBigintJniBridge.ringArithmeticBigintGatherExternLimbsSelect51232(r.rawAddress, table1.rawAddress, numLimbs.toLong(), i1.toLong(), kmRetAddr)
        return io.github.kotlinmania.ring.bssl
            .Result(kmRetLayout.readNative(kmRetAddr).value)
    } finally {
        if (kmRetAddr != 0L) kmDealloc(kmRetAddr, kmRetSize, kmRetAlign)
    }
}

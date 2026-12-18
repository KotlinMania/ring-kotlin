@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.slice.get

private object LimbJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringLimbLimbsLessThanLimbsExternLimbsLessThan(a1: Long, b1: Long, numLimbs: Long): Long

    @JvmStatic
    external fun ringLimbLimbIsZeroExternLimbIsZero(limb1: Long): Long

    @JvmStatic
    external fun ringLimbLimbsReduceOnceExternLimbsReduceOnce(r1: Long, m1: Long, numLimbs: Long)

    @JvmStatic
    external fun ringLimbLimbsAddAssignModExternLimbsAddMod(r: Long, a1: Long, b1: Long, m1: Long, numLimbs: Long)

    @JvmStatic
    external fun ringLimbLimbsDoubleModExternLimbsShlMod(r1: Long, a: Long, m1: Long, numLimbs: Long)

    @JvmStatic
    external fun ringLimbLimbShr(a: Long, shift: Long): Long
}

internal actual fun limbsLessThanLimbsExternLimbsLessThan(a1: ConstPtr, b1: ConstPtr, numLimbs: NonZeroSizeT): LimbMask =
    LimbMask(LimbJniBridge.ringLimbLimbsLessThanLimbsExternLimbsLessThan(a1.rawAddress, b1.rawAddress, numLimbs.get().toLong()).toULong())

internal actual fun limbIsZeroExternLimbIsZero(limb1: Limb): LimbMask =
    LimbMask(LimbJniBridge.ringLimbLimbIsZeroExternLimbIsZero(limb1.toLong()).toULong())

internal actual fun limbsReduceOnceExternLimbsReduceOnce(r1: MutPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    LimbJniBridge.ringLimbLimbsReduceOnceExternLimbsReduceOnce(r1.rawAddress, m1.rawAddress, numLimbs.get().toLong())
}

internal actual fun limbsAddAssignModExternLimbsAddMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    LimbJniBridge.ringLimbLimbsAddAssignModExternLimbsAddMod(r.rawAddress, a1.rawAddress, b1.rawAddress, m1.rawAddress, numLimbs.get().toLong())
}

internal actual fun limbsDoubleModExternLimbsShlMod(r1: MutPtr, a: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    LimbJniBridge.ringLimbLimbsDoubleModExternLimbsShlMod(r1.rawAddress, a.rawAddress, m1.rawAddress, numLimbs.get().toLong())
}

public actual fun limbShr(a: Limb, shift: SizeT): Limb =
    LimbJniBridge.ringLimbLimbShr(a.toLong(), shift.toLong()).toULong()

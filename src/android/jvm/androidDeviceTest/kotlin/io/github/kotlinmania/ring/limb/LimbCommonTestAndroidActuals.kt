@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.SizeT

private object LimbCommonTestJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringLimbCommonTestLimbShr(a: Long, shift: Long): Long
}

public actual fun limbShr(a: Limb, shift: SizeT): Limb =
    LimbCommonTestJniBridge.ringLimbCommonTestLimbShr(a.toLong(), shift.toLong()).toULong()

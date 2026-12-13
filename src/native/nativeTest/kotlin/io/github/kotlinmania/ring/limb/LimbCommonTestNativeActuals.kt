@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.limb.cinterop.ringLimbCommonTestLimbShr
import kotlinx.cinterop.ExperimentalForeignApi

public actual fun limbShr(a: Limb, shift: SizeT): Limb =
    ringLimbCommonTestLimbShr(a, shift)

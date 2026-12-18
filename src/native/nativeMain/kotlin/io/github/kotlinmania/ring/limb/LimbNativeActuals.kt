@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.limb.cinterop.ringLimbLimbIsZeroExternLimbIsZero
import io.github.kotlinmania.ring.limb.cinterop.ringLimbLimbShr
import io.github.kotlinmania.ring.limb.cinterop.ringLimbLimbsAddAssignModExternLimbsAddMod
import io.github.kotlinmania.ring.limb.cinterop.ringLimbLimbsDoubleModExternLimbsShlMod
import io.github.kotlinmania.ring.limb.cinterop.ringLimbLimbsLessThanLimbsExternLimbsLessThan
import io.github.kotlinmania.ring.limb.cinterop.ringLimbLimbsReduceOnceExternLimbsReduceOnce
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.slice.get
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun limbsLessThanLimbsExternLimbsLessThan(a1: ConstPtr, b1: ConstPtr, numLimbs: NonZeroSizeT): LimbMask =
    LimbMask(ringLimbLimbsLessThanLimbsExternLimbsLessThan(a1.rawAddress.toCPointer<ByteVar>(), b1.rawAddress.toCPointer<ByteVar>(), numLimbs.get().toULong()))

internal actual fun limbIsZeroExternLimbIsZero(limb1: Limb): LimbMask =
    LimbMask(ringLimbLimbIsZeroExternLimbIsZero(limb1))

internal actual fun limbsReduceOnceExternLimbsReduceOnce(r1: MutPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    ringLimbLimbsReduceOnceExternLimbsReduceOnce(r1.rawAddress.toCPointer<ByteVar>(), m1.rawAddress.toCPointer<ByteVar>(), numLimbs.get().toULong())
}

internal actual fun limbsAddAssignModExternLimbsAddMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    ringLimbLimbsAddAssignModExternLimbsAddMod(r.rawAddress.toCPointer<ByteVar>(), a1.rawAddress.toCPointer<ByteVar>(), b1.rawAddress.toCPointer<ByteVar>(), m1.rawAddress.toCPointer<ByteVar>(), numLimbs.get().toULong())
}

internal actual fun limbsDoubleModExternLimbsShlMod(r1: MutPtr, a: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    ringLimbLimbsDoubleModExternLimbsShlMod(r1.rawAddress.toCPointer<ByteVar>(), a.rawAddress.toCPointer<ByteVar>(), m1.rawAddress.toCPointer<ByteVar>(), numLimbs.get().toULong())
}

public actual fun limbShr(a: Limb, shift: SizeT): Limb =
    ringLimbLimbShr(a, shift.toULong())

@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.withFunctionsCalledByC
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.slice.get

// The C wrapper is import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringLimbLimbsLessThanLimbsExternLimbsLessThan")
private external fun wasiRingLimbLimbsLessThanLimbsExternLimbsLessThan(p0: Int, p1: Int, p2: Long): Long

internal actual fun limbsLessThanLimbsExternLimbsLessThan(a1: ConstPtr, b1: ConstPtr, numLimbs: NonZeroSizeT): LimbMask =
    LimbMask(withFunctionsCalledByC { wasiRingLimbLimbsLessThanLimbsExternLimbsLessThan(a1.rawAddress.toInt(), b1.rawAddress.toInt(), numLimbs.get().toLong()) }.toULong())

@kotlin.wasm.WasmImport("ring", "ringLimbLimbIsZeroExternLimbIsZero")
private external fun wasiRingLimbLimbIsZeroExternLimbIsZero(p0: Long): Long

internal actual fun limbIsZeroExternLimbIsZero(limb1: Limb): LimbMask =
    LimbMask(withFunctionsCalledByC { wasiRingLimbLimbIsZeroExternLimbIsZero(limb1.toLong()) }.toULong())

@kotlin.wasm.WasmImport("ring", "ringLimbLimbsReduceOnceExternLimbsReduceOnce")
private external fun wasiRingLimbLimbsReduceOnceExternLimbsReduceOnce(p0: Int, p1: Int, p2: Long)

internal actual fun limbsReduceOnceExternLimbsReduceOnce(r1: MutPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    withFunctionsCalledByC { wasiRingLimbLimbsReduceOnceExternLimbsReduceOnce(r1.rawAddress.toInt(), m1.rawAddress.toInt(), numLimbs.get().toLong()) }
}

@kotlin.wasm.WasmImport("ring", "ringLimbLimbsAddAssignModExternLimbsAddMod")
private external fun wasiRingLimbLimbsAddAssignModExternLimbsAddMod(p0: Int, p1: Int, p2: Int, p3: Int, p4: Long)

internal actual fun limbsAddAssignModExternLimbsAddMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    withFunctionsCalledByC { wasiRingLimbLimbsAddAssignModExternLimbsAddMod(r.rawAddress.toInt(), a1.rawAddress.toInt(), b1.rawAddress.toInt(), m1.rawAddress.toInt(), numLimbs.get().toLong()) }
}

@kotlin.wasm.WasmImport("ring", "ringLimbLimbsDoubleModExternLimbsShlMod")
private external fun wasiRingLimbLimbsDoubleModExternLimbsShlMod(p0: Int, p1: Int, p2: Int, p3: Long)

internal actual fun limbsDoubleModExternLimbsShlMod(r1: MutPtr, a: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    withFunctionsCalledByC { wasiRingLimbLimbsDoubleModExternLimbsShlMod(r1.rawAddress.toInt(), a.rawAddress.toInt(), m1.rawAddress.toInt(), numLimbs.get().toLong()) }
}

@kotlin.wasm.WasmImport("ring", "ringLimbLimbShr")
private external fun wasiRingLimbLimbShr(p0: Long, p1: Long): Long

public actual fun limbShr(a: Limb, shift: SizeT): Limb =
    withFunctionsCalledByC { wasiRingLimbLimbShr(a.toLong(), shift.toLong()) }.toULong()

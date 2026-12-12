@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringLimbLimbsLessThanLimbsExternLimbsLessThan")
private external fun wasiRingLimbLimbsLessThanLimbsExternLimbsLessThan(p0: Int, p1: Int, p2: Long): Long

internal actual fun limbsLessThanLimbsExternLimbsLessThan(a1: ConstPtr, b1: ConstPtr, numLimbs: NonZeroSizeT): LimbMask =
    LimbMask(wasiRingLimbLimbsLessThanLimbsExternLimbsLessThan(a1.rawAddress.toInt(), b1.rawAddress.toInt(), numLimbs.get().toLong()).toULong())

@kotlin.wasm.WasmImport("ring", "ringLimbLimbIsZeroExternLimbIsZero")
private external fun wasiRingLimbLimbIsZeroExternLimbIsZero(p0: Long): Long

internal actual fun limbIsZeroExternLimbIsZero(limb1: Limb): LimbMask =
    LimbMask(wasiRingLimbLimbIsZeroExternLimbIsZero(limb1.toLong()).toULong())

@kotlin.wasm.WasmImport("ring", "ringLimbLimbsReduceOnceExternLimbsReduceOnce")
private external fun wasiRingLimbLimbsReduceOnceExternLimbsReduceOnce(p0: Int, p1: Int, p2: Long)

internal actual fun limbsReduceOnceExternLimbsReduceOnce(r1: MutPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    wasiRingLimbLimbsReduceOnceExternLimbsReduceOnce(r1.rawAddress.toInt(), m1.rawAddress.toInt(), numLimbs.get().toLong())
}

@kotlin.wasm.WasmImport("ring", "ringLimbLimbsAddAssignModExternLimbsAddMod")
private external fun wasiRingLimbLimbsAddAssignModExternLimbsAddMod(p0: Int, p1: Int, p2: Int, p3: Int, p4: Long)

internal actual fun limbsAddAssignModExternLimbsAddMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    wasiRingLimbLimbsAddAssignModExternLimbsAddMod(r.rawAddress.toInt(), a1.rawAddress.toInt(), b1.rawAddress.toInt(), m1.rawAddress.toInt(), numLimbs.get().toLong())
}

@kotlin.wasm.WasmImport("ring", "ringLimbLimbsDoubleModExternLimbsShlMod")
private external fun wasiRingLimbLimbsDoubleModExternLimbsShlMod(p0: Int, p1: Int, p2: Int, p3: Long)

internal actual fun limbsDoubleModExternLimbsShlMod(r1: MutPtr, a: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    wasiRingLimbLimbsDoubleModExternLimbsShlMod(r1.rawAddress.toInt(), a.rawAddress.toInt(), m1.rawAddress.toInt(), numLimbs.get().toLong())
}

@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

// The host must provide the C companion wrapper exports in import module ring.
internal actual fun limbsLessThanLimbsExternLimbsLessThan(a1: ConstPtr, b1: ConstPtr, numLimbs: NonZeroSizeT): LimbMask =
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringLimbLimbsLessThanLimbsExternLimbsLessThan")

@kotlin.wasm.WasmImport("ring", "ringLimbLimbIsZeroExternLimbIsZero")
private external fun wasiRingLimbLimbIsZeroExternLimbIsZero(limb1: Long): Long

internal actual fun limbIsZeroExternLimbIsZero(limb1: Limb): LimbMask =
    wasiRingLimbLimbIsZeroExternLimbIsZero(limb1.toLong()).toULong()

internal actual fun limbsReduceOnceExternLimbsReduceOnce(r1: MutPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringLimbLimbsReduceOnceExternLimbsReduceOnce")
}

internal actual fun limbsAddAssignModExternLimbsAddMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringLimbLimbsAddAssignModExternLimbsAddMod")
}

internal actual fun limbsDoubleModExternLimbsShlMod(r1: MutPtr, a: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    throw UnsupportedOperationException("WasmWasi FFI requires a host memory/callback/aggregate or variadic ABI adapter for ringLimbLimbsDoubleModExternLimbsShlMod")
}

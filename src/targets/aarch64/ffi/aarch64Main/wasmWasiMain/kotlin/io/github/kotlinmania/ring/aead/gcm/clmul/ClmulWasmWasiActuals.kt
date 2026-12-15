@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.aead.gcm.clmul

import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringAeadGcmClmulAarch64mainNewExternGcmInitClmul")
private external fun wasiRingAeadGcmClmulAarch64mainNewExternGcmInitClmul(p0: Int, p1: Int)

internal actual fun newExternGcmInitClmul(hTable: HTable, h: ULongArray) {
    val hTableLayout = HTable.typeLayout()
    val hTableSize = maxOf(1L, hTableLayout.sizeBytes)
    val hTableAlign = maxOf(1L, hTableLayout.alignBytes)
    var hTableAddr = 0L
    val hLayout = PrimitiveArrayLayouts.uLongArray(h.size)
    val hSize = maxOf(1L, hLayout.sizeBytes)
    val hAlign = maxOf(1L, hLayout.alignBytes)
    var hAddr = 0L
    try {
        hTableAddr = kmAlloc(hTableSize, hTableAlign)
        hTableLayout.writeNative(hTableAddr, hTable)
        hAddr = kmAlloc(hSize, hAlign)
        hLayout.writeNative(hAddr, h)
        wasiRingAeadGcmClmulAarch64mainNewExternGcmInitClmul(hTableAddr.toInt(), hAddr.toInt())
        val hTableAfter = hTableLayout.readNative(hTableAddr)
        hTable.htable = hTableAfter.htable
    } finally {
        if (hAddr != 0L) kmDealloc(hAddr, hSize, hAlign)
        if (hTableAddr != 0L) kmDealloc(hTableAddr, hTableSize, hTableAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringAeadGcmClmulAarch64mainUpdateBlockExternGcmGmultClmul")
private external fun wasiRingAeadGcmClmulAarch64mainUpdateBlockExternGcmGmultClmul(p0: Int, p1: Int)

internal actual fun updateBlockExternGcmGmultClmul(xi1: Xi, htable: HTable) {
    val xi1Value = xi1.value
    val xi1Layout = PrimitiveArrayLayouts.uByteArray(xi1Value.size)
    val xi1Size = maxOf(1L, xi1Layout.sizeBytes)
    val xi1Align = maxOf(1L, xi1Layout.alignBytes)
    var xi1Addr = 0L
    val htableLayout = HTable.typeLayout()
    val htableSize = maxOf(1L, htableLayout.sizeBytes)
    val htableAlign = maxOf(1L, htableLayout.alignBytes)
    var htableAddr = 0L
    try {
        xi1Addr = kmAlloc(xi1Size, xi1Align)
        xi1Layout.writeNative(xi1Addr, xi1Value)
        htableAddr = kmAlloc(htableSize, htableAlign)
        htableLayout.writeNative(htableAddr, htable)
        wasiRingAeadGcmClmulAarch64mainUpdateBlockExternGcmGmultClmul(xi1Addr.toInt(), htableAddr.toInt())
        val xi1After = xi1Layout.readNative(xi1Addr)
        xi1.value = xi1After
    } finally {
        if (htableAddr != 0L) kmDealloc(htableAddr, htableSize, htableAlign)
        if (xi1Addr != 0L) kmDealloc(xi1Addr, xi1Size, xi1Align)
    }
}

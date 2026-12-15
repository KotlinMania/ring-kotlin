@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.cpu.intel

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.sync.atomic.AtomicU32

// The host provides the C wrapper as import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternAVX2AVAILABLE")
private external fun wasiRingCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternAVX2AVAILABLE(): Int

internal actual val cpuidToCapsAndSetCFlagsExternAVX2_AVAILABLE: AtomicU32
    get() = AtomicU32.TYPE_LAYOUT.readNative(wasiRingCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternAVX2AVAILABLE().toUInt().toLong())

@kotlin.wasm.WasmImport("ring", "ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternADXBMI2AVAILABLE")
private external fun wasiRingCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternADXBMI2AVAILABLE(): Int

internal actual val cpuidToCapsAndSetCFlagsExternADX_BMI2_AVAILABLE: AtomicU32
    get() = AtomicU32.TYPE_LAYOUT.readNative(wasiRingCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternADXBMI2AVAILABLE().toUInt().toLong())

@kotlin.wasm.WasmImport("ring", "ringCpuIntelX8664mainGetOrInitExternOpensslCpuidSetup")
private external fun wasiRingCpuIntelX8664mainGetOrInitExternOpensslCpuidSetup(p0: Int)

internal actual fun getOrInitExternOpensslCpuidSetup(out: UIntArray) {
    val outLayout = PrimitiveArrayLayouts.uIntArray(out.size)
    val outSize = maxOf(1L, outLayout.sizeBytes)
    val outAlign = maxOf(1L, outLayout.alignBytes)
    var outAddr = 0L
    try {
        outAddr = kmAlloc(outSize, outAlign)
        outLayout.writeNative(outAddr, out)
        wasiRingCpuIntelX8664mainGetOrInitExternOpensslCpuidSetup(outAddr.toInt())
        val outAfter = outLayout.readNative(outAddr)
        outAfter.copyInto(out)
    } finally {
        if (outAddr != 0L) kmDealloc(outAddr, outSize, outAlign)
    }
}

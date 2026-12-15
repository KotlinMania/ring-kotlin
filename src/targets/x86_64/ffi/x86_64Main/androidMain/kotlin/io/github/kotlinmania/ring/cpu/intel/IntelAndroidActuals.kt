@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.cpu.intel

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.sync.atomic.AtomicU32

private object CpuIntelX8664mainJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternAVX2AVAILABLE(): Long

    @JvmStatic
    external fun ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternADXBMI2AVAILABLE(): Long

    @JvmStatic
    external fun ringCpuIntelX8664mainGetOrInitExternOpensslCpuidSetup(out: Long)
}

internal actual val cpuidToCapsAndSetCFlagsExternAVX2_AVAILABLE: AtomicU32
    get() = AtomicU32.TYPE_LAYOUT.readNative(CpuIntelX8664mainJniBridge.ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternAVX2AVAILABLE())

internal actual val cpuidToCapsAndSetCFlagsExternADX_BMI2_AVAILABLE: AtomicU32
    get() = AtomicU32.TYPE_LAYOUT.readNative(CpuIntelX8664mainJniBridge.ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternADXBMI2AVAILABLE())

internal actual fun getOrInitExternOpensslCpuidSetup(out: UIntArray) {
    val outLayout = PrimitiveArrayLayouts.uIntArray(out.size)
    val outSize = maxOf(1L, outLayout.sizeBytes)
    val outAlign = maxOf(1L, outLayout.alignBytes)
    var outAddr = 0L
    try {
        outAddr = kmAlloc(outSize, outAlign)
        outLayout.writeNative(outAddr, out)
        CpuIntelX8664mainJniBridge.ringCpuIntelX8664mainGetOrInitExternOpensslCpuidSetup(outAddr)
        val outAfter = outLayout.readNative(outAddr)
        outAfter.copyInto(out)
    } finally {
        if (outAddr != 0L) kmDealloc(outAddr, outSize, outAlign)
    }
}

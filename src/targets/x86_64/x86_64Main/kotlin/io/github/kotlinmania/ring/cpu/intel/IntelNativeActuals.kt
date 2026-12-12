@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.cpu.intel

import io.github.kotlinmania.ring.cpu.intel.cinterop.ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternADXBMI2AVAILABLE
import io.github.kotlinmania.ring.cpu.intel.cinterop.ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternAVX2AVAILABLE
import io.github.kotlinmania.ring.cpu.intel.cinterop.ringCpuIntelX8664mainGetOrInitExternOpensslCpuidSetup
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.sync.atomic.AtomicU32
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer
import kotlinx.cinterop.toLong

internal val cpuidToCapsAndSetCFlagsExternAVX2_AVAILABLE: AtomicU32
    get() = AtomicU32.TYPE_LAYOUT.readNative((ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternAVX2AVAILABLE()?.toLong() ?: 0L).also { check(it != 0L) { "The C symbol ring_core_0_17_14__avx2_available is not linked" } })

internal val cpuidToCapsAndSetCFlagsExternADX_BMI2_AVAILABLE: AtomicU32
    get() = AtomicU32.TYPE_LAYOUT.readNative((ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternADXBMI2AVAILABLE()?.toLong() ?: 0L).also { check(it != 0L) { "The C symbol ring_core_0_17_14__adx_bmi2_available is not linked" } })

internal fun getOrInitExternOpensslCpuidSetup(out: UIntArray) {
    val outLayout = PrimitiveArrayLayouts.uIntArray(out.size)
    val outSize = maxOf(1L, outLayout.sizeBytes)
    val outAlign = maxOf(1L, outLayout.alignBytes)
    var outAddr = 0L
    try {
        outAddr = kmAlloc(outSize, outAlign)
        outLayout.writeNative(outAddr, out)
        ringCpuIntelX8664mainGetOrInitExternOpensslCpuidSetup(outAddr.toCPointer<ByteVar>())
        val outAfter = outLayout.readNative(outAddr)
        outAfter.copyInto(out)
    } finally {
        if (outAddr != 0L) kmDealloc(outAddr, outSize, outAlign)
    }
}

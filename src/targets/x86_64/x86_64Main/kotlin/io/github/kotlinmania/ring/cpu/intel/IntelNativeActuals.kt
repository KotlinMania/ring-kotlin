@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.cpu.intel

import io.github.kotlinmania.ring.cpu.intel.cinterop.ringCpuIntelX8664mainGetOrInitExternOpensslCpuidSetup
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.sync.atomic.AtomicU32
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal val cpuidToCapsAndSetCFlagsExternAVX2_AVAILABLE: AtomicU32
    get() = throw UnsupportedOperationException("Unsupported C ABI static bridge for cpuidToCapsAndSetCFlagsExternAVX2_AVAILABLE")

internal val cpuidToCapsAndSetCFlagsExternADX_BMI2_AVAILABLE: AtomicU32
    get() = throw UnsupportedOperationException("Unsupported C ABI static bridge for cpuidToCapsAndSetCFlagsExternADX_BMI2_AVAILABLE")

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

@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.arithmetic.bigint

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.limb.Window
import io.github.kotlinmania.ring.withFunctionsCalledByC
import io.github.kotlinmania.rustlang.core.intrinsics.kmAllocZeroed
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result

// The C wrapper is import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringArithmeticBigintElemSubExternLimbsSubMod")
private external fun wasiRingArithmeticBigintElemSubExternLimbsSubMod(p0: Int, p1: Int, p2: Int, p3: Int, p4: Long)

internal actual fun elemSubExternLimbsSubMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    withFunctionsCalledByC { wasiRingArithmeticBigintElemSubExternLimbsSubMod(r.rawAddress.toInt(), a1.rawAddress.toInt(), b1.rawAddress.toInt(), m1.rawAddress.toInt(), numLimbs.get().toLong()) }
}

@kotlin.wasm.WasmImport("ring", "ringArithmeticBigintGatherExternLimbsSelect51232")
private external fun wasiRingArithmeticBigintGatherExternLimbsSelect51232(p0: Int, p1: Int, p2: Long, p3: Long, p4: Int)

internal actual fun gatherExternLimbsSelect51232(r: MutPtr, table1: ConstPtr, numLimbs: SizeT, i1: Window): io.github.kotlinmania.ring.bssl.Result {
    val kmRetLayout =
        io.github.kotlinmania.ring.bssl.Result
            .typeLayout()
    val kmRetSize = maxOf(1L, kmRetLayout.sizeBytes)
    val kmRetAlign = maxOf(1L, kmRetLayout.alignBytes)
    var kmRetAddr = 0L
    try {
        kmRetAddr = kmAllocZeroed(kmRetSize, kmRetAlign)
        withFunctionsCalledByC { wasiRingArithmeticBigintGatherExternLimbsSelect51232(r.rawAddress.toInt(), table1.rawAddress.toInt(), numLimbs.toLong(), i1.toLong(), kmRetAddr.toInt()) }
        return io.github.kotlinmania.ring.bssl
            .Result(kmRetLayout.readNative(kmRetAddr).value)
    } finally {
        if (kmRetAddr != 0L) kmDealloc(kmRetAddr, kmRetSize, kmRetAlign)
    }
}

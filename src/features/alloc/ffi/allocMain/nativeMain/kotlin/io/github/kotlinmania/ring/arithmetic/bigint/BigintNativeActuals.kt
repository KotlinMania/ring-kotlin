@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.bigint

import io.github.kotlinmania.ring.arithmetic.bigint.cinterop.ringArithmeticBigintElemSubExternLimbsSubMod
import io.github.kotlinmania.ring.arithmetic.bigint.cinterop.ringArithmeticBigintGatherExternLimbsSelect51232
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.limb.Window
import io.github.kotlinmania.rustlang.core.intrinsics.kmAllocZeroed
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toCPointer

internal actual fun elemSubExternLimbsSubMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    ringArithmeticBigintElemSubExternLimbsSubMod(r.rawAddress.toCPointer<ByteVar>(), a1.rawAddress.toCPointer<ByteVar>(), b1.rawAddress.toCPointer<ByteVar>(), m1.rawAddress.toCPointer<ByteVar>(), numLimbs.get().toULong())
}

internal actual fun gatherExternLimbsSelect51232(r: MutPtr, table1: ConstPtr, numLimbs: SizeT, i1: Window): io.github.kotlinmania.ring.bssl.Result {
    val kmRetLayout =
        io.github.kotlinmania.ring.bssl.Result
            .typeLayout()
    val kmRetSize = maxOf(1L, kmRetLayout.sizeBytes)
    val kmRetAlign = maxOf(1L, kmRetLayout.alignBytes)
    var kmRetAddr = 0L
    try {
        kmRetAddr = kmAllocZeroed(kmRetSize, kmRetAlign)
        ringArithmeticBigintGatherExternLimbsSelect51232(r.rawAddress.toCPointer<ByteVar>(), table1.rawAddress.toCPointer<ByteVar>(), numLimbs.toULong(), i1, kmRetAddr.toCPointer<ByteVar>())
        return io.github.kotlinmania.ring.bssl
            .Result(kmRetLayout.readNative(kmRetAddr).value)
    } finally {
        if (kmRetAddr != 0L) kmDealloc(kmRetAddr, kmRetSize, kmRetAlign)
    }
}

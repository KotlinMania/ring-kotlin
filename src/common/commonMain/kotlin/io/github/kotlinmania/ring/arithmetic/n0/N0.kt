// port-lint: source arithmetic/n0.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.n0

import io.github.kotlinmania.ring.limb.LIMB_BITS
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout

public open class N0(
    public var value: ULongArray,
) {
    public var field0: ULongArray
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): N0 = N0(value.copyOf())

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<N0> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "N0",
                    fields =
                        listOf(
                            FieldSpec("value", 16L, 8L),
                        ),
                    repr = ReprKind.TRANSPARENT,
                ),
                { addr ->
                    N0(
                        (PrimitiveArrayLayouts.uLongArray(2)).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uLongArray(2)).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<N0> = TYPE_LAYOUT

        public fun precalculated(n0: ULong): N0 {
            if (Usize.BITS == 64u) {
                N0(ulongArrayOf(n0, 0uL))
            }
            return N0(ulongArrayOf(n0, (n0 shr LIMB_BITS.toInt())))
        }
    }
}

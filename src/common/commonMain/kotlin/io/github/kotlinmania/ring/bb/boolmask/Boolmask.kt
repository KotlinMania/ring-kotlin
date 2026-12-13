// port-lint: source bb/boolmask.rs
package io.github.kotlinmania.ring.bb.boolmask

import io.github.kotlinmania.ring.bb.word.Word
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.ops.bit.BitAnd

// BoolMask is either `BoolMask.TRUE` or `BoolMask.FALSE`.
public open class BoolMask(
    public var value: Word,
) : BitAnd<BoolMask, BoolMask> {
    public var field0: Word
        get() = value
        set(v) {
            value = v
        }

    /**
     * Returns true if `self` is `BoolMask.TRUE`; otherwise, returns false
     * (`self` is `BoolMask.FALSE`).
     */
    public open fun leak(): Boolean = this.value != 0uL

    public override fun bitand(rhs: BoolMask): BoolMask = BoolMask(this.value and rhs.value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<BoolMask> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "BoolMask",
                    fields =
                        listOf(
                            FieldSpec("value", 8L, 8L),
                        ),
                    repr = ReprKind.TRANSPARENT,
                ),
                { addr ->
                    BoolMask(
                        (PrimitiveLayouts.U64).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.U64).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<BoolMask> = TYPE_LAYOUT
    }
}

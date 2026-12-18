package io.github.kotlinmania.ring.error

import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout

public open class TooMuchOutputRequestedError(
    // Note that this might not actually be the (exact) output length
    // requested, and its units might be lost. For example, it could be any of
    // the following:
    //
    // * The length in bytes of the entire output.
    // * The length in bytes of some *part* of the output.
    // * A bit length.
    // * A length in terms of "blocks" or other grouping of output values.
    // * Some intermediate quantity that was used when checking the output
    // length.
    // * Some arbitrary value.
    public var impreciseOutputLength: Usize,
) {
    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<TooMuchOutputRequestedError> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "TooMuchOutputRequestedError",
                    fields =
                        listOf(
                            FieldSpec("impreciseOutputLength", PrimitiveLayouts.USIZE.sizeBytes, PrimitiveLayouts.USIZE.alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    TooMuchOutputRequestedError(
                        (PrimitiveLayouts.USIZE).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("impreciseOutputLength")),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.USIZE).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("impreciseOutputLength"), value.impreciseOutputLength)
                },
            )

        public fun typeLayout(): StructTypeLayout<TooMuchOutputRequestedError> = TYPE_LAYOUT

        public fun new(impreciseOutputLength: Usize): TooMuchOutputRequestedError = TooMuchOutputRequestedError(impreciseOutputLength = impreciseOutputLength)
    }
}

public open class LenMismatchError(
    public var len: Usize,
) {
    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<LenMismatchError> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "LenMismatchError",
                    fields =
                        listOf(
                            FieldSpec("len", PrimitiveLayouts.USIZE.sizeBytes, PrimitiveLayouts.USIZE.alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    LenMismatchError(
                        (PrimitiveLayouts.USIZE).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("len")),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.USIZE).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("len"), value.len)
                },
            )

        public fun typeLayout(): StructTypeLayout<LenMismatchError> = TYPE_LAYOUT

        public fun new(len: Usize): LenMismatchError = LenMismatchError(len = len)
    }
}

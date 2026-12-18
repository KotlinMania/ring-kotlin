// port-lint: source bssl.rs
package io.github.kotlinmania.ring.bssl

import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.toCInt
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

/**
 * An `int` returned from a foreign function containing **1** if the function
 * was successful or **0** if an error occurred. This is the convention used by
 * C code in `ring`.
 */
public open class Result(
    public var value: CInt,
) {
    public var field0: CInt
        get() = value
        set(v) {
            value = v
        }

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Result> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Result",
                    fields =
                        listOf(
                            FieldSpec("value", 4L, 4L),
                        ),
                    repr = ReprKind.TRANSPARENT,
                ),
                { addr ->
                    Result(
                        (PrimitiveLayouts.C_INT).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.C_INT).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Result> = TYPE_LAYOUT
    }
}

public fun fromResultUnspecified(ret: Result): io.github.kotlinmania.rustlang.core.result.Result<Unit, Unspecified> =
    when (val matchVal = ret.value) {
        1.toCInt() -> RustResult.Ok<Unit, Unspecified>(Unit)
        else -> {
            val c = matchVal
            check(c == 0.toCInt())
            RustResult.Err<Unit, Unspecified>(Unspecified())
        }
    }

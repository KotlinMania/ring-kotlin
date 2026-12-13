// port-lint: source io/writer.rs
package io.github.kotlinmania.ring.io.writer

import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.alloc.vec.withCapacity
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.num.checkedAdd
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
import io.github.kotlinmania.untrusted.input.Input

public interface Accumulator {
    public fun writeByte(value: UByte): Result<Unit, TooLongError>

    public fun writeBytes(value: List<UByte>): Result<Unit, TooLongError>
}

public open class LengthMeasurement(
    public var len: Int,
) : Accumulator {
    public override fun writeByte(value: UByte): Result<Unit, TooLongError> {
        this.len =
            when (val tryResult = (this.len.checkedAdd(1)?.let { Result.Ok<Int, TooLongError>(it) } ?: Result.Err<Int, TooLongError>(TooLongError.new()))) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, TooLongError>(tryResult.errValue())
            }
        return Result.Ok<Unit, TooLongError>(Unit)
    }

    public override fun writeBytes(value: List<UByte>): Result<Unit, TooLongError> {
        this.len =
            when (val tryResult = (this.len.checkedAdd(value.size)?.let { Result.Ok<Int, TooLongError>(it) } ?: Result.Err<Int, TooLongError>(TooLongError.new()))) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, TooLongError>(tryResult.errValue())
            }
        return Result.Ok<Unit, TooLongError>(Unit)
    }

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<LengthMeasurement> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "LengthMeasurement",
                    fields =
                        listOf(
                            FieldSpec("len", 4L, 4L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    LengthMeasurement(
                        (PrimitiveLayouts.USIZE32).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.USIZE32).writeNative(addr, value.len)
                },
            )

        public fun typeLayout(): StructTypeLayout<LengthMeasurement> = TYPE_LAYOUT

        public fun zero(): LengthMeasurement = LengthMeasurement(len = 0)
    }
}

public fun Int.Companion.from(len: LengthMeasurement): Int = len.len

public open class Writer internal constructor(
    bytesCtorArg: Vec<UByte, Global>,
    public var requestedCapacity: Int,
) : Accumulator {
    public var bytes: Vec<UByte, Global> = bytesCtorArg
        internal set

    public override fun writeByte(value: UByte): Result<Unit, TooLongError> {
        this.bytes.push(value)
        return Result.Ok<Unit, TooLongError>(Unit)
    }

    public override fun writeBytes(value: List<UByte>): Result<Unit, TooLongError> {
        this.bytes.extend(value)
        return Result.Ok<Unit, TooLongError>(Unit)
    }

    public companion object {
        public operator fun invoke(
            bytes: Vec<UByte, Global>,
            requestedCapacity: Int,
        ): Writer =
            Writer(
                bytesCtorArg = bytes,
                requestedCapacity = requestedCapacity,
            )

        public fun withCapacity(capacity: LengthMeasurement): Writer = Writer(bytes = Vec.withCapacity<UByte>(capacity.len, PrimitiveLayouts.U8), requestedCapacity = capacity.len)
    }
}

public fun fromBoxUByteSlice(writer: Writer): List<UByte> {
    check(writer.requestedCapacity == writer.bytes.len())
    return writer.bytes.intoBoxedSlice()
}

public fun writeCopy(accumulator: Accumulator, toCopy: Input): Result<Unit, TooLongError> = accumulator.writeBytes(toCopy.asSliceLessSafe())

public open class TooLongError(
    public var value: Unit,
) {
    public var field0: Unit
        get() = value
        set(v) {
            value = v
        }

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<TooLongError> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "TooLongError",
                    fields =
                        listOf(
                            FieldSpec("value", 0L, 1L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    TooLongError(
                        (PrimitiveLayouts.UNIT).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.UNIT).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<TooLongError> = TYPE_LAYOUT

        public fun new(): TooLongError = TooLongError(Unit)
    }
}

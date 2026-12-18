// port-lint: source io/der_writer.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.io.derwriter

import io.github.kotlinmania.ring.io.der.Tag
import io.github.kotlinmania.ring.io.positive.Positive
import io.github.kotlinmania.ring.io.writer.Accumulator
import io.github.kotlinmania.ring.io.writer.LengthMeasurement
import io.github.kotlinmania.ring.io.writer.TooLongError
import io.github.kotlinmania.ring.io.writer.Writer
import io.github.kotlinmania.ring.io.writer.from
import io.github.kotlinmania.ring.io.writer.fromBoxUByteSlice
import io.github.kotlinmania.ring.io.writer.writeCopy
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.convert.num.tryFrom
import io.github.kotlinmania.rustlang.core.result.Result

public fun writePositiveInteger(output: Accumulator, value: Positive): Result<Unit, TooLongError> {
    val firstByte = value.firstByte()
    val value1 = value.bigEndianWithoutLeadingZeroAsInput()
    return writeTlv(
        output,
        Tag.Integer,
        closure@{ output1: Accumulator ->
            if ((firstByte and 0x80u.toUByte()) != 0u.toUByte()) {
                when (val tryResult = output1.writeByte(0u.toUByte())) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return@closure Result.Err<Unit, TooLongError>(tryResult.errValue())
                }
                // Disambiguate negative number.
            }
            writeCopy(output1, value1)
        },
    )
}

public fun writeAll(tag: Tag, writeValue: (Accumulator) -> Result<Unit, TooLongError>): Result<List<UByte>, TooLongError> {
    val length1 =
        run {
            val length = LengthMeasurement.zero()
            when (val tryResult = writeTlv(length, tag, writeValue)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<List<UByte>, TooLongError>(tryResult.errValue())
            }
            length
        }
    val output = Writer.withCapacity(length1)
    when (val tryResult = writeTlv(output, tag, writeValue)) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<List<UByte>, TooLongError>(tryResult.errValue())
    }
    return Result.Ok<List<UByte>, TooLongError>(fromBoxUByteSlice(output))
}

internal fun writeTlv(output: Accumulator, tag: Tag, writeValue: (Accumulator) -> Result<Unit, TooLongError>): Result<Unit, TooLongError> {
    val length1: Usize =
        run {
            val length = LengthMeasurement.zero()
            when (val tryResult = writeValue(length)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, TooLongError>(tryResult.errValue())
            }
            Usize.from(length)
        }
    val length2: UShort =
        when (val tryResult = UShort.tryFrom(length1).mapErr({ TooLongError.new() })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, TooLongError>(tryResult.errValue())
        }
    when (val tryResult = output.writeByte(tag.into())) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Unit, TooLongError>(tryResult.errValue())
    }
    val (lo, hi) =
        run {
            val rawBits = length2.toUInt()
            ubyteArrayOf(rawBits.toUByte(), (rawBits shr 8).toUByte())
        }
    if (length2 >= 0x100u.toUShort()) {
        when (val tryResult = output.writeByte(0x82u.toUByte())) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, TooLongError>(tryResult.errValue())
        }
        when (val tryResult = output.writeByte(hi)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, TooLongError>(tryResult.errValue())
        }
    } else if (length2 >= 0x80u.toUShort()) {
        when (val tryResult = output.writeByte(0x81u.toUByte())) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, TooLongError>(tryResult.errValue())
        }
    }
    when (val tryResult = output.writeByte(lo)) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Unit, TooLongError>(tryResult.errValue())
    }
    return writeValue(output)
}

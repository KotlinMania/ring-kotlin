// port-lint: source io/der.rs
package io.github.kotlinmania.ring.io.der

import io.github.kotlinmania.ring.error.intounspecified.fromUnspecified
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.io.positive.Positive
import io.github.kotlinmania.rustlang.core.Isize
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.splitFirst
import io.github.kotlinmania.rustlang.core.toIsize
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.untrusted.reader.Reader

// Building blocks for parsing DER-encoded ASN.1 structures.
//
// This module contains the foundational parts of an ASN.1 DER parser.

public val CONSTRUCTED: UByte = ((1u.toUByte()).toUInt() shl 5).toUByte()

public val CONTEXT_SPECIFIC: UByte = ((2u.toUByte()).toUInt() shl 6).toUByte()

public sealed class Tag(
    public val value: UByte,
) {
    public data object Boolean : Tag(0x01u.toUByte())
    public data object Integer : Tag(0x02u.toUByte())
    public data object BitString : Tag(0x03u.toUByte())
    public data object OctetString : Tag(0x04u.toUByte())
    public data object Null : Tag(0x05u.toUByte())
    public data object Oid : Tag(0x06u.toUByte())
    public data object Sequence : Tag(CONSTRUCTED or 0x10u.toUByte())

    // 0x30
    public data object UTCTime : Tag(0x17u.toUByte())
    public data object GeneralizedTime : Tag(0x18u.toUByte())
    public data object ContextSpecific1 : Tag(CONTEXT_SPECIFIC or 1u.toUByte())
    public data object ContextSpecificConstructed0 : Tag(CONTEXT_SPECIFIC or CONSTRUCTED or 0u.toUByte())
    public data object ContextSpecificConstructed1 : Tag(CONTEXT_SPECIFIC or CONSTRUCTED or 1u.toUByte())
    public data object ContextSpecificConstructed3 : Tag(CONTEXT_SPECIFIC or CONSTRUCTED or 3u.toUByte())

    public fun rustEquals(other: Tag): kotlin.Boolean = this == other

    public fun toByte(): Byte = value.toByte()

    public fun toUByte(): UByte = value

    public fun toShort(): Short = value.toShort()

    public fun toUShort(): UShort = value.toUShort()

    public fun toInt(): Int = value.toInt()

    public fun toUInt(): UInt = value.toUInt()

    public fun toLong(): Long = value.toLong()

    public fun toULong(): ULong = value.toULong()

    public fun toIsize(): Isize = value.toIsize()

    public fun toUsize(): Usize = value.toUsize()

    // `implementation From<Tag> for UByte` but as a `const fun`.
    public open fun into(): UByte = this.toUByte()

    public companion object {
        public fun fromValue(value: UByte): Tag =
            when (value) {
                Tag.Boolean.value -> Tag.Boolean
                Tag.Integer.value -> Tag.Integer
                Tag.BitString.value -> Tag.BitString
                Tag.OctetString.value -> Tag.OctetString
                Tag.Null.value -> Tag.Null
                Tag.Oid.value -> Tag.Oid
                Tag.Sequence.value -> Tag.Sequence
                Tag.UTCTime.value -> Tag.UTCTime
                Tag.GeneralizedTime.value -> Tag.GeneralizedTime
                Tag.ContextSpecific1.value -> Tag.ContextSpecific1
                Tag.ContextSpecificConstructed0.value -> Tag.ContextSpecificConstructed0
                Tag.ContextSpecificConstructed1.value -> Tag.ContextSpecificConstructed1
                Tag.ContextSpecificConstructed3.value -> Tag.ContextSpecificConstructed3
                else -> throw IllegalArgumentException("Invalid Tag discriminant: " + value)
            }

        public fun typeLayout(): TypeLayout<Tag> =
            TransparentTypeLayout<Tag, UByte>(PrimitiveLayouts.U8, ::fromValue, { it.value })
    }
}

public fun Usize.Companion.from(tag: Tag): Usize = tag.into().toUsize()

public fun UByte.Companion.from(tag: Tag): UByte = tag.into()

public fun expectTagAndGetValue(input: Reader, tag: Tag): Result<Input, Unspecified> {
    val (actualTag, inner) =
        when (val tryResult = readTagAndGetValue(input)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Input, Unspecified>(tryResult.errValue())
        }
    if (Usize.from(tag) != actualTag.toUsize()) {
        return Result.Err<Input, Unspecified>(Unspecified())
    }
    return Result.Ok<Input, Unspecified>(inner)
}

public fun readTagAndGetValue(input: Reader): Result<Pair<UByte, Input>, Unspecified> {
    val tag =
        when (val tryResult = input.readByte()) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Pair<UByte, Input>, Unspecified>(fromUnspecified(tryResult.errValue()))
        }
    if ((tag and 0x1Fu.toUByte()) == 0x1Fu.toUByte()) {
        return Result.Err<Pair<UByte, Input>, Unspecified>(Unspecified())
        // High tag number form is not allowed.
    }
    // If the high order bit of the first byte is set to zero then the length
    // is encoded in the seven remaining bits of that byte. Otherwise, those
    // seven bits represent the number of bytes used to encode the length.
    val length =
        run {
            val matchVal =
                when (val tryResult = input.readByte()) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Pair<UByte, Input>, Unspecified>(fromUnspecified(tryResult.errValue()))
                }
            when {
                (matchVal and 0x80u.toUByte()) == 0u.toUByte() -> {
                    val n = matchVal
                    n.toUsize()
                }
                matchVal == 0x81u.toUByte() -> {
                    val secondByte =
                        when (val tryResult = input.readByte()) {
                            is Result.Ok<*, *> -> tryResult.okValue()
                            is Result.Err<*, *> -> return Result.Err<Pair<UByte, Input>, Unspecified>(fromUnspecified(tryResult.errValue()))
                        }
                    if (secondByte < 128u.toUByte()) {
                        return Result.Err<Pair<UByte, Input>, Unspecified>(Unspecified())
                        // Not the canonical encoding.
                    }
                    secondByte.toUsize()
                }
                matchVal == 0x82u.toUByte() -> {
                    val secondByte1 =
                        (
                            when (val tryResult = input.readByte()) {
                                is Result.Ok<*, *> -> tryResult.okValue()
                                is Result.Err<*, *> -> return Result.Err<Pair<UByte, Input>, Unspecified>(fromUnspecified(tryResult.errValue()))
                            }
                        ).toUsize()
                    val thirdByte =
                        (
                            when (val tryResult = input.readByte()) {
                                is Result.Ok<*, *> -> tryResult.okValue()
                                is Result.Err<*, *> -> return Result.Err<Pair<UByte, Input>, Unspecified>(fromUnspecified(tryResult.errValue()))
                            }
                        ).toUsize()
                    val combined = (secondByte1 shl 8) or thirdByte
                    if (combined < 256u) {
                        return Result.Err<Pair<UByte, Input>, Unspecified>(Unspecified())
                        // Not the canonical encoding.
                    }
                    combined
                }
                else -> {
                    return Result.Err<Pair<UByte, Input>, Unspecified>(Unspecified())
                    // We don't support longer lengths.
                }
            }
        }
    val inner =
        when (val tryResult = input.readBytes(length)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Pair<UByte, Input>, Unspecified>(fromUnspecified(tryResult.errValue()))
        }
    return Result.Ok<Pair<UByte, Input>, Unspecified>(Pair(tag, inner))
}

public fun bitStringWithNoUnusedBits(input: Reader): Result<Input, Unspecified> = bitStringTaggedWithNoUnusedBits(Tag.BitString, input)

public fun bitStringTaggedWithNoUnusedBits(tag: Tag, input: Reader): Result<Input, Unspecified> {
    return nested(
        input,
        tag,
        Unspecified(),
        closure@{ value: Reader ->
            val unusedBitsAtEnd =
                when (val tryResult = value.readByte().mapErr({ Unspecified() })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return@closure Result.Err<Input, Unspecified>(tryResult.errValue())
                }
            if (unusedBitsAtEnd != 0u.toUByte()) {
                return@closure Result.Err<Input, Unspecified>(Unspecified())
            }
            Result.Ok<Input, Unspecified>(value.readBytesToEnd())
        },
    )
}

// Note: investigate taking decoder as a reference to reduce generated code
// size.
public fun <R, E> nested(input: Reader, tag: Tag, error: E, decoder: (Reader) -> Result<R, E>): Result<R, E> {
    val inner =
        when (val tryResult = expectTagAndGetValue(input, tag).mapErr({ error })) {
            is Result.Ok -> tryResult.okValue()
            is Result.Err -> return Result.Err<R, E>(tryResult.errValue())
        }
    return inner.readAll(error, decoder)
}

public fun nonnegativeInteger(input: Reader): Result<Input, Unspecified> {
    val value =
        when (val tryResult = expectTagAndGetValue(input, Tag.Integer)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Input, Unspecified>(tryResult.errValue())
        }
    return run {
        val matchVal =
            when (val tryResult = (value.asSliceLessSafe().splitFirst()?.let { Result.Ok<Pair<UByte, List<UByte>>, Unspecified>(it) } ?: Result.Err<Pair<UByte, List<UByte>>, Unspecified>(Unspecified()))) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Input, Unspecified>(tryResult.errValue())
            }
        when {
            // Zero or leading zero.
            matchVal.first == 0u.toUByte() -> {
                val rest = matchVal.second
                run {
                    val matchVal1 = rest.firstOrNull()
                    when {
                        // Zero.
                        matchVal1 == null -> Result.Ok<Input, Unspecified>(value)
                        // Necessary leading zero.
                        matchVal1 and 0x80u.toUByte() == 0x80u.toUByte() -> Result.Ok<Input, Unspecified>(Input.from(rest))
                        // Unnecessary leading zero.
                        else -> Result.Err<Input, Unspecified>(Unspecified())
                    }
                }
            }
            // Positive value with no leading zero.
            matchVal.first and 0x80u.toUByte() == 0u.toUByte() -> Result.Ok<Input, Unspecified>(value)
            // Negative value.
            else -> Result.Err<Input, Unspecified>(Unspecified())
        }
    }
}

/**
 * Parse as integer with a value in the in the range [0, 255], returning its
 * numeric value. This is typically used for parsing version numbers.
 */
public fun smallNonnegativeInteger(input: Reader): Result<UByte, Unspecified> {
    val value =
        when (val tryResult = nonnegativeInteger(input)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<UByte, Unspecified>(tryResult.errValue())
        }
    return run {
        val matchVal = value.asSliceLessSafe()
        when {
            matchVal.size == 1 -> {
                val b = matchVal[0]
                Result.Ok<UByte, Unspecified>(b)
            }
            else -> Result.Err<UByte, Unspecified>(Unspecified())
        }
    }
}

/**
 * Parses a positive DER integer, returning the big-endian-encoded value,
 * sans any leading zero byte.
 */
public fun positiveInteger(input: Reader): Result<Positive, Unspecified> {
    val value =
        when (val tryResult = nonnegativeInteger(input)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Positive, Unspecified>(tryResult.errValue())
        }
    return Positive.fromBeBytes(value)
}

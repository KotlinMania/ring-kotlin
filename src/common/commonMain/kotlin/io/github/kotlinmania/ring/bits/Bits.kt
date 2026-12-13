// port-lint: source bits.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.bits

import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.ring.polyfill.u64FromUsize
import io.github.kotlinmania.rustlang.core.convert.tryInto
import io.github.kotlinmania.rustlang.core.error.Error
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.num.checkedMul
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU64
import io.github.kotlinmania.rustlang.core.result.Result

// Bit lengths.

/**
 * The length of something, in bits.
 *
 * This can represent a bit length that isn't a whole number of bytes.
 */
public open class BitLength<T>(
    public var value: T,
) {
    public var field0: T
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): BitLength<T> = BitLength(value)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BitLength<*>) return false
        if (this.value != other.value) return false
        return true
    }

    override fun hashCode(): Int = this.value.hashCode()

    override fun toString(): String = "BitLength(value=$value)"

    /**
     * The number of bits this bit length represents, as the underlying type.
     */
    public open fun asBits(): T = this.value

    public companion object {
        public fun <T> typeLayout(typeLayoutT: TypeLayout<T>): StructTypeLayout<BitLength<T>> {
            val structLayout =
                StructLayout.compute(
                    name = "BitLength",
                    fields =
                        listOf(
                            FieldSpec("value", typeLayoutT.sizeBytes, typeLayoutT.alignBytes),
                        ),
                    repr = ReprKind.TRANSPARENT,
                )
            return StructTypeLayout(
                structLayout,
                { addr ->
                    BitLength(
                        (typeLayoutT).readNative(addr + structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (typeLayoutT).writeNative(addr + structLayout.offsetOf("value"), value.value)
                },
            )
        }

        /**
         * Constructs a `BitLength` from the given length in bits.
         */
        public fun <T> fromBits(bits: T): BitLength<T> = BitLength(bits)
    }
}

public interface FromByteLen<T, SelfType> {
    /**
     * Constructs a `BitLength` from the given length in bytes.
     *
     * Fails if `bytes * 8` is too large for a `T`.
     */
    public fun fromByteLen(bytes: T): Result<SelfType, InputTooLongError<T>>
}

public fun fromByteLenBitLengthInt(bytes: Int): Result<BitLength<Int>, InputTooLongError<Int>> =
    when (val matchVal = bytes.checkedMul(8)) {
        null -> Result.Err<BitLength<Int>, InputTooLongError<Int>>(InputTooLongError.new(bytes))
        else -> {
            val bits = matchVal
            Result.Ok<BitLength<Int>, InputTooLongError<Int>>(BitLength(bits))
        }
    }

public fun fromByteLenBitLengthULong(bytes: ULong): Result<BitLength<ULong>, InputTooLongError<ULong>> =
    when (val matchVal = bytes.checkedMul(8uL)) {
        null -> Result.Err<BitLength<ULong>, InputTooLongError<ULong>>(InputTooLongError.new(bytes))
        else -> {
            val bits = matchVal
            Result.Ok<BitLength<ULong>, InputTooLongError<ULong>>(BitLength(bits))
        }
    }

public fun fromByteLenBitLengthULong(bytes: Int): Result<BitLength<ULong>, InputTooLongError<Int>> =
    when (val matchVal = u64FromUsize(bytes).checkedMul(8uL)) {
        null -> Result.Err<BitLength<ULong>, InputTooLongError<Int>>(InputTooLongError.new(bytes))
        else -> {
            val bits = matchVal
            Result.Ok<BitLength<ULong>, InputTooLongError<Int>>(BitLength(bits))
        }
    }

// Lengths measured in bits, where all arithmetic is guaranteed not to
// overflow.

/**
 * The bit length, rounded up to a whole number of bytes.
 */
public fun BitLength<Int>.asUsizeBytesRoundedUp(): Int {
    // Equivalent to (self.0 + 7) / 8, except with no potential for
    // overflow and without branches.
    // Branchless roundUp = if self.0 & 0b111 != 0 ( 1 ) else ( 0 );
    val roundUp = ((this.value shr 2) or (this.value shr 1) or this.value) and 1
    return (this.value / 8) + roundUp
}

public fun BitLength<ULong>.toBeBytes(): UByteArray =
    run {
        val rawBits = this.value
        ubyteArrayOf((rawBits shr 56).toUByte(), (rawBits shr 48).toUByte(), (rawBits shr 40).toUByte(), (rawBits shr 32).toUByte(), (rawBits shr 24).toUByte(), (rawBits shr 16).toUByte(), (rawBits shr 8).toUByte(), rawBits.toUByte())
    }

public fun fromBitLengthULong(destructuredArg0: BitLength<Int>): BitLength<ULong> {
    val value = destructuredArg0.value
    return BitLength(u64FromUsize(value))
}

public fun tryFromBitLengthNonZeroU64(destructuredArg0: BitLength<ULong>): Result<BitLength<NonZeroU64>, Error> {
    val value = destructuredArg0.value
    return value.tryInto().map({ BitLength(it) })
}

public val TEST_AS_USIZE_BYTES_ROUNDED_UP_EVEN: Unit = check(BitLength.fromBits(8192).asUsizeBytesRoundedUp() == 8192 / 8)

public val TEST_AS_USIZE_BYTES_ROUNDED_UP_ONE_BIT_HIGH: Unit = check(BitLength.fromBits(8192 + 1).asUsizeBytesRoundedUp() == (8192 / 8) + 1)

public val TEST_AS_USIZE_BYTES_ROUNDED_UP_SEVEN_BITS_HIGH: Unit = check(BitLength.fromBits(8192 + 7).asUsizeBytesRoundedUp() == (8192 / 8) + 1)

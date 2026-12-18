// port-lint: source bits.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.bits

import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.ring.polyfill.u64FromUsize
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.num.checkedMul
import io.github.kotlinmania.rustlang.core.num.error.TryFromIntError
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU64
import io.github.kotlinmania.rustlang.core.num.nonzero.tryFromNonZeroULong
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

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

    override fun toString(): String = "BitLength($value)"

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

public operator fun <T : Comparable<T>> BitLength<T>.compareTo(other: BitLength<T>): Int = this.value.compareTo(other.value)

public interface FromByteLen<T, SelfType> {
    /**
     * Constructs a `BitLength` from the given length in bytes.
     *
     * Fails if `bytes * 8` is too large for a `T`.
     */
    public fun fromByteLen(bytes: T): Result<SelfType, InputTooLongError<T>>
}

public fun fromByteLenBitLengthUsize(bytes: Usize): Result<BitLength<Usize>, InputTooLongError<Usize>> =
    when (val matchVal = bytes.checkedMul(8u.toUsize())) {
        null -> Result.Err<BitLength<Usize>, InputTooLongError<Usize>>(InputTooLongError.new(bytes))
        else -> {
            val bits = matchVal
            Result.Ok<BitLength<Usize>, InputTooLongError<Usize>>(BitLength(bits))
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

public fun fromByteLenBitLengthULong(bytes: Usize): Result<BitLength<ULong>, InputTooLongError<Usize>> =
    when (val matchVal = u64FromUsize(bytes).checkedMul(8uL)) {
        null -> Result.Err<BitLength<ULong>, InputTooLongError<Usize>>(InputTooLongError.new(bytes))
        else -> {
            val bits = matchVal
            Result.Ok<BitLength<ULong>, InputTooLongError<Usize>>(BitLength(bits))
        }
    }

// Lengths measured in bits, where all arithmetic is guaranteed not to
// overflow.

/**
 * The bit length, rounded up to a whole number of bytes.
 */
public fun BitLength<Usize>.asUsizeBytesRoundedUp(): Usize {
    // Equivalent to (self.0 + 7) / 8, except with no potential for
    // overflow and without branches.
    // Branchless roundUp = if self.0 & 0b111 != 0 ( 1 ) else ( 0 );
    val roundUp = ((this.value shr 2) or (this.value shr 1) or this.value) and 1u
    return (this.value / 8u) + roundUp
}

public fun BitLength<ULong>.toBeBytes(): UByteArray =
    run {
        val rawBits = this.value
        ubyteArrayOf((rawBits shr 56).toUByte(), (rawBits shr 48).toUByte(), (rawBits shr 40).toUByte(), (rawBits shr 32).toUByte(), (rawBits shr 24).toUByte(), (rawBits shr 16).toUByte(), (rawBits shr 8).toUByte(), rawBits.toUByte())
    }

public fun fromBitLengthULong(destructuredArg0: BitLength<Usize>): BitLength<ULong> {
    val value = destructuredArg0.value
    return BitLength(u64FromUsize(value))
}

public fun tryFromBitLengthNonZeroU64(destructuredArg0: BitLength<ULong>): Result<BitLength<NonZeroU64>, TryFromIntError> {
    val value = destructuredArg0.value
    return tryFromNonZeroULong(value).map { NonZeroU64.newUnchecked(it.get()) }.map({ BitLength(it) })
}

public val TEST_AS_USIZE_BYTES_ROUNDED_UP_EVEN: Unit = check(BitLength.fromBits(8192u.toUsize()).asUsizeBytesRoundedUp() == 8192u.toUsize() / 8u.toUsize())

public val TEST_AS_USIZE_BYTES_ROUNDED_UP_ONE_BIT_HIGH: Unit = check(BitLength.fromBits(8192u.toUsize() + 1u.toUsize()).asUsizeBytesRoundedUp() == (8192u.toUsize() / 8u.toUsize()) + 1u.toUsize())

public val TEST_AS_USIZE_BYTES_ROUNDED_UP_SEVEN_BITS_HIGH: Unit = check(BitLength.fromBits(8192u.toUsize() + 7u.toUsize()).asUsizeBytesRoundedUp() == (8192u.toUsize() / 8u.toUsize()) + 1u.toUsize())

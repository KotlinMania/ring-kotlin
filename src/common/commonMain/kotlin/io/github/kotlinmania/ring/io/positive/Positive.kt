// port-lint: source io/positive.rs
package io.github.kotlinmania.ring.io.positive

import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input

// Serialization and deserialization.

/**
 * A serialized positive integer.
 */
public open class Positive(
    public var value: Input,
) {
    public var field0: Input
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Positive = Positive(value)

    /**
     * Returns the value, ordered from significant byte to least significant
     * byte, without any leading zeros. The result is guaranteed to be
     * non-empty.
     */
    public open fun bigEndianWithoutLeadingZero(): List<UByte> = this.bigEndianWithoutLeadingZeroAsInput().asSliceLessSafe()

    public open fun bigEndianWithoutLeadingZeroAsInput(): Input = this.value

    /**
     * Returns the first byte.
     *
     * Will not panic because the value is guaranteed to have at least one
     * byte.
     */
    public open fun firstByte(): UByte {
        // This won't panic because
        return this.value.asSliceLessSafe()[0]
    }

    public companion object {
        public fun fromBeBytes(input: Input): Result<Positive, Unspecified> {
            // Empty inputs are not allowed.
            val firstByte =
                when (val tryResult = (input.asSliceLessSafe().firstOrNull()?.let { Result.Ok<UByte, Unspecified>(it) } ?: Result.Err<UByte, Unspecified>(Unspecified()))) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Positive, Unspecified>(tryResult.errValue())
                }
            // Zero isn't allowed and leading zeros aren't allowed.
            if (firstByte == 0u.toUByte()) {
                return Result.Err<Positive, Unspecified>(Unspecified())
            }
            return Result.Ok<Positive, Unspecified>(Positive(input))
        }
    }
}

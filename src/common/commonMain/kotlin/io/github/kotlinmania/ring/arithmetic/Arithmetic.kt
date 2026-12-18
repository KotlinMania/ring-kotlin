// port-lint: source arithmetic.rs
package io.github.kotlinmania.ring.arithmetic

import io.github.kotlinmania.ring.error.LenMismatchError
import io.github.kotlinmania.ring.limb.LIMB_BITS
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.toUsize

// The minimum number of limbs allowed for any `[Limb]` operation.
//
// Note: Use `256 / LIMB_BITS` so that the limit is independent of limb size.
public val MIN_LIMBS: Usize = 4u.toUsize()

// The maximum number of limbs allowed for any `[Limb]` operation.
public val MAX_LIMBS: Usize = 8192u.toUsize() / LIMB_BITS

public sealed class LimbSliceError {
    public data class LenMismatch(
        public var value: LenMismatchError,
    ) : LimbSliceError()
    public data class TooShort(
        public var value: Usize,
    ) : LimbSliceError()
    public data class TooLong(
        public var value: Usize,
    ) : LimbSliceError()

    public companion object {
        public fun lenMismatch(value: LenMismatchError): LimbSliceError = LimbSliceError.LenMismatch(value)

        public fun tooShort(value: Usize): LimbSliceError = LimbSliceError.TooShort(value)

        public fun tooLong(value: Usize): LimbSliceError = LimbSliceError.TooLong(value)
    }
}

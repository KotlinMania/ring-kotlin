// port-lint: source rsa/public_exponent.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.rsa.publicexponent

import io.github.kotlinmania.ring.error.keyrejected.KeyRejected
import io.github.kotlinmania.ring.error.keyrejected.tooLarge
import io.github.kotlinmania.ring.error.keyrejected.tooSmall
import io.github.kotlinmania.ring.polyfill.arrayflatmap.ArrayFlatMap
import io.github.kotlinmania.ring.polyfill.leadingzerosskipped.LeadingZerosStripped
import io.github.kotlinmania.ring.polyfill.leadingzerosskipped.new
import io.github.kotlinmania.ring.polyfill.unwrapconst.unwrapConst
import io.github.kotlinmania.rustlang.core.iter.traits.exactsize.ExactSizeIterator
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU64
import io.github.kotlinmania.rustlang.core.num.nonzero.compareTo
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.iter
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input

/**
 * The exponent `e` of an RSA public key.
 */
public open class PublicExponent(
    internal var value: NonZeroU64,
) {
    public var field0: NonZeroU64
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): PublicExponent = PublicExponent(value)

    /**
     * The big-endian encoding of the exponent.
     *
     * There are no leading zeros.
     */
    public open fun beBytes(): ExactSizeIterator<*, UByte> {
        // The `unwrap()` won't fail as `self.0` is only a few bytes long.
        val bytes = (ArrayFlatMap.new<UByte, _, _>(listOf(this.value.get()).iter(), { value: ULong -> ubyteArrayOf((value shr 56).toUByte(), (value shr 48).toUByte(), (value shr 40).toUByte(), (value shr 32).toUByte(), (value shr 24).toUByte(), (value shr 16).toUByte(), (value shr 8).toUByte(), value.toUByte()).asList() }, 8u.toUsize()))!!
        return LeadingZerosStripped.new(bytes)
    }

    public open fun value(): NonZeroU64 = this.value

    public companion object {
        public val C_3: PublicExponent
            get() = PublicExponent(unwrapConst(NonZeroU64.new(3uL)))

        public val C_65537: PublicExponent
            get() = PublicExponent(unwrapConst(NonZeroU64.new(65537uL)))

        // This limit was chosen to bound the performance of the simple
        // exponentiation-by-squaring implementation in `elemExpVartime`. In
        // particular, it helps mitigate theoretical resource exhaustion attacks. 33
        // bits was chosen as the limit based on the recommendations in [1] and
        // [2]. Windows CryptoAPI (at least older versions) doesn't support values
        // larger than 32 bits [3], so it is unlikely that exponents larger than 32
        // bits are being used for anything Windows commonly does.
        //
        // [1] https://www.imperialviolet.org/2012/03/16/rsae.html
        // [2] https://www.imperialviolet.org/2012/03/17/rsados.html
        // [3] https://msdn.microsoft.com/en-us/library/aa387685(VS.85).aspx
        public val MAX: PublicExponent
            get() = PublicExponent(unwrapConst(NonZeroU64.new((1uL shl 33) - 1uL)))

        public fun fromBeBytes(input: Input, minValue: PublicExponent): Result<PublicExponent, KeyRejected> {
            // See `PublicKey.fromModulusAndExponent` for background on the step
            // numbering.
            if (input.len() > 5u) {
                return Result.Err<PublicExponent, KeyRejected>(KeyRejected.tooLarge())
            }
            val value =
                kotlin.run {
                    val tryResult =
                        input.readAll(
                            KeyRejected.invalidEncoding(),
                            closure@fun(input1): Result<ULong, KeyRejected> {
                                // The exponent can't be zero and it can't be prefixed with
                                // zero-valued bytes.
                                if (input1.peek(0u.toUByte())) {
                                    return@closure Result.Err<ULong, KeyRejected>(KeyRejected.invalidEncoding())
                                }
                                var value = 0uL
                                while (true) {
                                    val byte =
                                        when (val tryResult = input1.readByte().mapErr({ param0 -> KeyRejected.invalidEncoding() })) {
                                            is Result.Ok<*, *> -> tryResult.okValue()
                                            is Result.Err<*, *> -> return@closure Result.Err<ULong, KeyRejected>(tryResult.errValue())
                                        }
                                    value = (value shl 8) or byte.toULong()
                                    if (input1.atEnd()) {
                                        return@closure Result.Ok<ULong, KeyRejected>(value)
                                    }
                                }
                            },
                        )
                    ; when (tryResult) {
                        is Result.Ok<*, *> -> tryResult.okValue()
                        is Result.Err<*, *> -> return Result.Err<PublicExponent, KeyRejected>(tryResult.errValue())
                    }
                }
            // Step 2 / Step b. NIST SP800-89 defers to FIPS 186-3, which requires
            // `e >= 65537`. We enforce this when signing, but are more flexible in
            // verification, for compatibility. Only small public exponents are
            // supported.
            val value1 =
                when (val tryResult = (NonZeroU64.new(value)?.let { Result.Ok<NonZeroU64, KeyRejected>(it) } ?: Result.Err<NonZeroU64, KeyRejected>(KeyRejected.tooSmall()))) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<PublicExponent, KeyRejected>(tryResult.errValue())
                }
            if (value1 < minValue.value) {
                return Result.Err<PublicExponent, KeyRejected>(KeyRejected.tooSmall())
            }
            if (value1 > PublicExponent.MAX.value) {
                return Result.Err<PublicExponent, KeyRejected>(KeyRejected.tooLarge())
            }
            // Step 3 / Step c.
            if (value1.get() and 1uL != 1uL) {
                return Result.Err<PublicExponent, KeyRejected>(KeyRejected.invalidComponent())
            }
            return Result.Ok<PublicExponent, KeyRejected>(PublicExponent(value1))
        }
    }
}

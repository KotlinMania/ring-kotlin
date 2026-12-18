// port-lint: source rsa/public_modulus.rs
package io.github.kotlinmania.ring.rsa.publicmodulus

import io.github.kotlinmania.ring.arithmetic.bigint.Elem
import io.github.kotlinmania.ring.arithmetic.bigint.One
import io.github.kotlinmania.ring.arithmetic.bigint.cloneInto
import io.github.kotlinmania.ring.arithmetic.bigint.modulus.Modulus
import io.github.kotlinmania.ring.arithmetic.bigint.modulus.OwnedModulus
import io.github.kotlinmania.ring.arithmetic.bigint.modulus.beBytes
import io.github.kotlinmania.ring.arithmetic.bigint.modulus.clone
import io.github.kotlinmania.ring.arithmetic.bigint.modulusvalue.OwnedModulusValue
import io.github.kotlinmania.ring.arithmetic.bigint.newRR
import io.github.kotlinmania.ring.arithmetic.montgomery.RR
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.bits.asUsizeBytesRoundedUp
import io.github.kotlinmania.ring.bits.compareTo
import io.github.kotlinmania.ring.bits.fromByteLenBitLengthUsize
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.ring.error.keyrejected.KeyRejected
import io.github.kotlinmania.ring.error.keyrejected.tooLarge
import io.github.kotlinmania.ring.error.keyrejected.tooSmall
import io.github.kotlinmania.ring.rsa.N
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.iter.traits.exactsize.ExactSizeIterator
import io.github.kotlinmania.rustlang.core.ops.range.RangeInclusive
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input

/**
 * The modulus (n) of an RSA public key.
 */
public open class PublicModulus(
    internal var value: OwnedModulus<N>,
    internal var oneRR: One<N, RR>,
) {
    public open fun clone(): PublicModulus {
        val value = this.value
        val oneRR = this.oneRR
        val value1 = value.clone()
        // Note: Shouldn't really be needed just to call `allocZero()`,
        // but not worth optimizing away.
        val cpu = features()
        val n = value1.modulus(cpu)
        val oneRR1 = oneRR.cloneInto(n.allocZero())
        return PublicModulus(value = value1, oneRR = oneRR1)
    }

    //
    // impl core.fmt.Debug for PublicModulus (
    // fn fmt(&self, fmt: ::core.fmt.Formatter) -> Result<(), ::core.fmt.Error> (
    // self.value.fmt(fmt)
    // )
    // )

    /**
     * The big-endian encoding of the modulus.
     *
     * There are no leading zeros.
     */
    public open fun beBytes(): ExactSizeIterator<*, UByte> = this.value.beBytes()

    /**
     * The length of the modulus in bits.
     */
    public open fun lenBits(): BitLength<Usize> = this.value.lenBits()

    public open fun value(cpuFeatures: Features): Modulus<N> = this.value.modulus(cpuFeatures)

    public open fun oneRR(): Elem<N, RR> = this.oneRR.asRef()

    public companion object {
        public fun fromBeBytes(n: Input, allowedBitLengths: RangeInclusive<BitLength<Usize>>, cpuFeatures: Features): Result<PublicModulus, KeyRejected> {
            // `pkcs1Encode` depends on this not being small. Otherwise,
            // `pkcs1Encode` would generate padding that is invalid (too few 0xFF
            // bytes) for very small keys.
            val MIN_BITS: BitLength<Usize> = BitLength.fromBits(1024u.toUsize())
            // See `PublicKey.fromModulusAndExponent` for background on the step
            // numbering.
            val minBits = allowedBitLengths.start()
            val maxBits = allowedBitLengths.end()
            // Step 3 / Step c for `n` (out of order).
            val value =
                when (val tryResult = OwnedModulusValue.fromBeBytes<N>(n)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<PublicModulus, KeyRejected>(tryResult.errValue())
                }
            val bits = value.lenBits()
            // Step 1 / Step a. Note: SP800-56Br1 and SP800-89 require the length of
            // the public modulus to be exactly 2048 or 3072 bits, but we are more
            // flexible to be compatible with other commonly-used crypto libraries.
            check(minBits >= MIN_BITS)
            val bitsRoundedUp = fromByteLenBitLengthUsize(bits.asUsizeBytesRoundedUp()).mapErr({ erase<InputTooLongError<Usize>>(it) }).unwrap()
            // Note: safe?
            if (bitsRoundedUp < minBits) {
                return Result.Err<PublicModulus, KeyRejected>(KeyRejected.tooSmall())
            }
            if (bits > maxBits) {
                return Result.Err<PublicModulus, KeyRejected>(KeyRejected.tooLarge())
            }
            val value1 = OwnedModulus.from(value)
            val m = value1.modulus(cpuFeatures)
            val oneRR = One.newRR(m.allocZero(), m)
            return Result.Ok<PublicModulus, KeyRejected>(PublicModulus(value = value1, oneRR = oneRR))
        }
    }
}

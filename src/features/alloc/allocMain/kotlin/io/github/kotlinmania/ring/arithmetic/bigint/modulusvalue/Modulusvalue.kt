// port-lint: source arithmetic/bigint/modulusvalue.rs
package io.github.kotlinmania.ring.arithmetic.bigint.modulusvalue

import io.github.kotlinmania.ring.arithmetic.MAX_LIMBS
import io.github.kotlinmania.ring.arithmetic.MIN_LIMBS
import io.github.kotlinmania.ring.arithmetic.bigint.PublicModulus
import io.github.kotlinmania.ring.arithmetic.bigint.boxedlimbs.BoxedLimbs
import io.github.kotlinmania.ring.arithmetic.bigint.modulus.Modulus
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.bits.compareTo
import io.github.kotlinmania.ring.error.keyrejected.KeyRejected
import io.github.kotlinmania.ring.error.keyrejected.tooLarge
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.limb.LIMB_BYTES
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.limb.limbsMinimalBits
import io.github.kotlinmania.ring.limb.limbsRejectEvenLeakBit
import io.github.kotlinmania.ring.limb.parseBigEndianAndPadConsttime
import io.github.kotlinmania.ring.limb.verifyLimbsLessThanLimbsLeakBit
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.untrusted.reader.Reader

/**
 * `OwnedModulus`, without the overhead of Montgomery multiplication support.
 */
public open class OwnedModulusValue<M>(
    internal var limbs: BoxedLimbs<M>,
    // Also `value >= 3`.
    internal var lenBits: BitLength<Usize>,
) {
    public open fun <L> verifyLessThan(l: Modulus<L>): Result<Unit, Unspecified> {
        if (this.lenBits() > l.lenBits()) {
            return Result.Err<Unit, Unspecified>(Unspecified())
        }
        if (this.limbs
                .deref()
                .size
                .toUsize() == l.limbs().size.toUsize()
        ) {
            when (val tryResult = verifyLimbsLessThanLimbsLeakBit(this.limbs.deref(), l.limbs())) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
        }
        return Result.Ok<Unit, Unspecified>(Unit)
    }

    public open fun lenBits(): BitLength<Usize> = this.lenBits

    public open fun limbs(): List<Limb> = this.limbs.deref()

    public companion object {
        public fun <M> fromBeBytes(input: Input): Result<OwnedModulusValue<M>, KeyRejected> {
            check(MIN_LIMBS >= 2u)
            val numLimbs = (input.len() + LIMB_BYTES - 1u) / LIMB_BYTES
            if (numLimbs < MIN_LIMBS) {
                return Result.Err<OwnedModulusValue<M>, KeyRejected>(KeyRejected.unexpectedError())
            }
            if (numLimbs > MAX_LIMBS) {
                return Result.Err<OwnedModulusValue<M>, KeyRejected>(KeyRejected.tooLarge())
            }
            // The above implies n >= 3, so we don't need to check that.
            // Reject leading zeros. Also reject the value zero ([0]) because zero
            // isn't positive.
            if (Reader.new(input).peek(0u.toUByte())) {
                return Result.Err<OwnedModulusValue<M>, KeyRejected>(KeyRejected.invalidEncoding())
            }
            val limbs = BoxedLimbs.zero<M>(numLimbs)
            when (val tryResult = parseBigEndianAndPadConsttime(input, limbs.derefMut()).mapErr({ param0 -> KeyRejected.unexpectedError() })) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<OwnedModulusValue<M>, KeyRejected>(tryResult.errValue())
            }
            when (val tryResult = limbsRejectEvenLeakBit(limbs.deref()).mapErr({ KeyRejected.invalidComponent() })) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<OwnedModulusValue<M>, KeyRejected>(tryResult.errValue())
            }
            val lenBits = limbsMinimalBits(limbs.deref())
            return Result.Ok<OwnedModulusValue<M>, KeyRejected>(OwnedModulusValue(limbs = limbs, lenBits = lenBits))
        }
    }
}

public fun <M : PublicModulus> OwnedModulusValue<M>.clone(): OwnedModulusValue<M> = OwnedModulusValue(limbs = this.limbs.clone(), lenBits = this.lenBits)

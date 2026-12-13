// port-lint: source arithmetic/bigint/modulus.rs
package io.github.kotlinmania.ring.arithmetic.bigint.modulus

import io.github.kotlinmania.ring.arithmetic.bigint.Elem
import io.github.kotlinmania.ring.arithmetic.bigint.PublicModulus
import io.github.kotlinmania.ring.arithmetic.bigint.Storage
import io.github.kotlinmania.ring.arithmetic.bigint.boxedlimbs.BoxedLimbs
import io.github.kotlinmania.ring.arithmetic.bigint.modulusvalue.OwnedModulusValue
import io.github.kotlinmania.ring.arithmetic.bigint.modulusvalue.clone
import io.github.kotlinmania.ring.arithmetic.bigint.unwrapImpossibleLenMismatchError
import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.limb.LIMB_BITS
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.limb.limbsDoubleMod
import io.github.kotlinmania.ring.limb.limbsNegativeOdd
import io.github.kotlinmania.ring.limb.unstrippedBeBytes
import io.github.kotlinmania.ring.polyfill.leadingzerosskipped.LeadingZerosStripped
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.marker.PhantomData
import io.github.kotlinmania.rustlang.core.result.Result

/**
 * The modulus *m* for a ring ℤ/mℤ, along with the precomputed values needed
 * for efficient Montgomery multiplication modulo *m*. The value must be odd
 * and larger than 2. The larger-than-1 requirement is imposed, at least, by
 * the modular inversion code.
 */
public open class OwnedModulus<M>(
    public var inner: OwnedModulusValue<M>,
    // n0 * N == -1 (mod r).
    //
    // r == 2**(N0.LimbsUsed * LIMB_BITS) and LG_LITTLE_R == lg(r). This
    // ensures that we can do integer division by |r| by simply ignoring
    // `N0.LIMBS_USED` limbs. Similarly, we can calculate values modulo `r` by
    // just looking at the lowest `N0.LIMBS_USED` limbs. This is what makes
    // Montgomery multiplication efficient.
    //
    // As shown in Algorithm 1 of "Fast Prime Field Elliptic Curve Cryptography
    // with 256 Bit Primes" by Shay Gueron and Vlad Krasnov, in the loop of a
    // multi-limb Montgomery multiplication of a * b (mod n), given the
    // unreduced product t == a * b, we repeatedly calculate:
    //
    // t1 := t % r         |t1| is |t|'s lowest limb (see previous paragraph).
    // t2 := t1*n0*n
    // t3 := t + t2
    // t := t3 / r         copy all limbs of |t3| except the lowest to |t|.
    //
    // In the last step, it would only make sense to ignore the lowest limb of
    // |t3| if it were zero. The middle steps ensure that this is the case:
    //
    // t3 ==  0 (mod r)
    // t + t2 ==  0 (mod r)
    // t + t1*n0*n ==  0 (mod r)
    // t1*n0*n == -t (mod r)
    // t*n0*n == -t (mod r)
    // n0*n == -1 (mod r)
    // n0 == -1/n (mod r)
    //
    // Thus, in each iteration of the loop, we multiply by the constant factor
    // n0, the negative inverse of n (mod r).
    //
    // Note(perf): Not all 32-bit platforms actually make use of n0[1]. For the
    // ones that don't, we could use a shorter `R` value and use faster `Limb`
    // calculations instead of double-precision `ULong` calculations.
    public var n0: N0,
) {
    public open fun <L> toElem(l: Modulus<L>): Result<Elem<L, Unencoded>, Unspecified> {
        when (val tryResult = this.inner.verifyLessThan(l)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Elem<L, Unencoded>, Unspecified>(tryResult.errValue())
        }
        var limbs = BoxedLimbs.zero<M>(l.limbs().size)
        run {
            val dstTmp0 = limbs
            val srcTmp0 = this.inner.limbs()
            for (idxTmp0 in srcTmp0.indices) dstTmp0[idxTmp0] = srcTmp0[idxTmp0]
        }
        return Result.Ok<Elem<L, Unencoded>, Unspecified>(Elem(limbs = limbs, encoding = PhantomData()))
    }

    public open fun modulus(cpuFeatures: Features): Modulus<M> = Modulus<M>(limbs = this.inner.limbs(), n0 = this.n0, lenBits = this.lenBits(), m = PhantomData(), cpuFeatures = cpuFeatures)

    public open fun lenBits(): BitLength<Int> = this.inner.lenBits()

    public companion object {
        public fun <M> from(n: OwnedModulusValue<M>): OwnedModulus<M> {
            // nModR = n % r. As explained in the documentation for `n0`, this is
            // done by taking the lowest `N0.LIMBS_USED` limbs of `n`.
            val n0 =
                run {
                    fun bnNegInvModRU64(n1: ULong): ULong = fromExternBnNegInvModRU64(n1)
                    // Note: u64.from isn't guaranteed to be constant time.
                    var nModR: ULong = n.limbs()[0]
                    if (N0.LIMBS_USED == 2) {
                        // Note: If we use `<< LIMB_BITS` here then 64-bit builds
                        // fail to compile because of `deny(exceedingBitshifts)`.
                        check(LIMB_BITS == 32)
                        nModR = nModR or (n.limbs()[1] shl 32)
                    }
                    N0.precalculated(bnNegInvModRU64(nModR))
                }
            return OwnedModulus(inner = n, n0 = n0)
        }
    }
}

public fun <M : PublicModulus> OwnedModulus<M>.clone(): OwnedModulus<M> = OwnedModulus(inner = this.inner.clone(), n0 = this.n0)

public fun <M : PublicModulus> OwnedModulus<M>.beBytes(): LeadingZerosStripped<Iterator<UByte>, UByte> = LeadingZerosStripped.new(unstrippedBeBytes(this.inner.limbs()))

public open class Modulus<M>(
    internal var limbs: List<Limb>,
    internal var n0: N0,
    internal var lenBits: BitLength<Int>,
    public var m: PhantomData<M>,
    internal var cpuFeatures: Features,
) {
    public open fun oneR(out: MutableList<Limb>) {
        check(this.limbs.size == out.size)
        val r = this.limbs.size * LIMB_BITS
        // out = 2**r - m where m = self.
        limbsNegativeOdd(out, this.limbs)
        val lgM = this.lenBits().asBits()
        val leadingZeroBitsInM = r - lgM
        // When m's length is a multiple of LIMB_BITS, which is the case we
        // most want to optimize for, then we already have
        // out == 2**r - m == 2**r (mod m).
        if (leadingZeroBitsInM != 0) {
            check(leadingZeroBitsInM < LIMB_BITS)
            // Correct out to 2**(lg m) (mod m). `limbsNegativeOdd` flipped
            // all the leading zero bits to ones. Flip them back.
            out.lastOrNull()!! = out.lastOrNull()!! and ((0uL.inv()) shr leadingZeroBitsInM)
            // Now we have out == 2**(lg m) (mod m). Keep doubling until we get
            // to 2**r (mod m).
            for (unused in 0 until leadingZeroBitsInM) {
                limbsDoubleMod(out, this.limbs).unwrapOrElse(unwrapImpossibleLenMismatchError)
            }
        }
        // Now out == 2**r (mod m) == 1*R.
    }

    // Note: Note Avoid duplication with `Modulus`.
    public open fun allocZero(): Storage<M> = Storage(limbs = BoxedLimbs.zero<M>(this.limbs.size))

    public open fun limbs(): List<Limb> = this.limbs

    public open fun n0(): N0 = this.n0

    public open fun lenBits(): BitLength<Int> = this.lenBits

    public open fun cpuFeatures(): Features = this.cpuFeatures

    public companion object
}

internal expect fun fromExternBnNegInvModRU64(n1: ULong): ULong

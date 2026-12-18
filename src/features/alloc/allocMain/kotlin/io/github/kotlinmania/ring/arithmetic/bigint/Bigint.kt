// port-lint: source arithmetic/bigint.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.bigint

import io.github.kotlinmania.ring.arithmetic.LimbSliceError
import io.github.kotlinmania.ring.arithmetic.MAX_LIMBS
import io.github.kotlinmania.ring.arithmetic.bigint.boxedlimbs.BoxedLimbs
import io.github.kotlinmania.ring.arithmetic.bigint.modulus.Modulus
import io.github.kotlinmania.ring.arithmetic.bigint.privateexponent.PrivateExponent
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices2OfMutSlice
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices3OfTuple2
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices3OfTuple3
import io.github.kotlinmania.ring.arithmetic.limbs512.storage.AlignedStorage
import io.github.kotlinmania.ring.arithmetic.limbs512.storage.LIMBS_PER_CHUNK
import io.github.kotlinmania.ring.arithmetic.montgomery.Encoding
import io.github.kotlinmania.ring.arithmetic.montgomery.R
import io.github.kotlinmania.ring.arithmetic.montgomery.RInverse
import io.github.kotlinmania.ring.arithmetic.montgomery.RR
import io.github.kotlinmania.ring.arithmetic.montgomery.Rrr
import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.arithmetic.montgomery.limbsFromMontInPlace
import io.github.kotlinmania.ring.arithmetic.montgomery.limbsMulMont
import io.github.kotlinmania.ring.arithmetic.montgomery.limbsSquareMont
import io.github.kotlinmania.ring.bb.boolmask.BoolMask
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.bits.compareTo
import io.github.kotlinmania.ring.bssl.fromResultUnspecified
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.error.LenMismatchError
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.limb.LIMB_BITS
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.limb.Window
import io.github.kotlinmania.ring.limb.bigEndianFromLimbs
import io.github.kotlinmania.ring.limb.fold5BitWindows
import io.github.kotlinmania.ring.limb.limbsAddAssignMod
import io.github.kotlinmania.ring.limb.limbsAreZero
import io.github.kotlinmania.ring.limb.limbsDoubleMod
import io.github.kotlinmania.ring.limb.limbsEqualLimbsConsttime
import io.github.kotlinmania.ring.limb.limbsReduceOnce
import io.github.kotlinmania.ring.limb.verifyLimbsEqual1LeakBit
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.ring.polyfill.slice.aschunks.asChunks
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.marker.PhantomData
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.leadingZeros
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU64
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.num.trailingZeros
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.splitAtMut
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input

// Multi-precision integers.
//
// # Modular Arithmetic.
//
// Modular arithmetic is done in finite commutative rings ℤ/mℤ for some
// modulus *m*. We work in finite commutative rings instead of finite fields
// because the RSA public modulus *n* is not prime, which means ℤ/nℤ contains
// nonzero elements that have no multiplicative inverse, so ℤ/nℤ is not a
// finite field.
//
// In some calculations we need to deal with multiple rings at once. For
// example, RSA private key operations operate in the rings ℤ/nℤ, ℤ/pℤ, and
// ℤ/qℤ. Types and functions dealing with such rings are all parameterized
// over a type `M` to ensure that we don't wrongly mix up the math, e.g. by
// multiplying an element of ℤ/pℤ by an element of ℤ/qℤ modulo q. This follows
// the "unit" pattern described in [Static checking of units in Servo].
//
// `Elem` also uses the static unit checking pattern to statically track the
// Montgomery factors that need to be canceled out in each value using it's
// `E` parameter.
//
// [Static checking of units in Servo]:
//     https://blog.mozilla.org/research/2014/06/23/static-checking-of-units-in-servo/

public interface PublicModulus

// When we need to create a new `Elem`, first we create a `Storage` and then
// move its `limbs` into the new element. When we want to recylce an `Elem`s
// memory allocation, we convert it back into a `Storage`.
public open class Storage<M>(
    public var limbs: BoxedLimbs<M>,
) {
    public companion object
}

public fun <M, E> fromStorageM(elem: Elem<M, E>): Storage<M> = Storage(limbs = elem.limbs)

//
// Defaulting `E` to `Unencoded` is a convenience for callers from outside this
// submodule. However, for maximum clarity, we always explicitly use
// `Unencoded` within the `bigint` submodule.

/**
 * Elements of ℤ/mℤ for some modulus *m*.
 */
public open class Elem<M, E>(
    public var limbs: BoxedLimbs<M>,
    /**
     * The number of Montgomery factors that need to be canceled out from
     * `value` to get the actual value.
     */
    public var encoding: PhantomData<E>,
) {
    public open fun cloneInto(out: Storage<M>): Elem<M, E> {
        run {
            val dstTmp0 = out.limbs.derefMut()
            val srcTmp0 = this.limbs.deref()
            check(srcTmp0.size == dstTmp0.size) { "source slice length (${srcTmp0.size}) does not match destination slice length (${dstTmp0.size})" }
            for (idxTmp0 in srcTmp0.indices) dstTmp0[idxTmp0] = srcTmp0[idxTmp0]
        }
        return Elem<M, E>(limbs = out.limbs, encoding = this.encoding)
    }

    public open fun isZero(): Boolean = limbsAreZero(this.limbs.deref()).leak()

    public companion object
}

/**
 * Does a Montgomery reduction on `limbs` assuming they are Montgomery-encoded (`R`) and assuming
 * they are the same size as `m`, but perhaps not reduced mod `m`. The result will be
 * fully reduced mod `m`.
 *
 * WARNING: Takes a `Storage` as an in/out value.
 */
internal fun <M> fromMontgomeryAmm(inOut: Storage<M>, m: Modulus<M>): Elem<M, Unencoded> {
    val one = ULongArray(MAX_LIMBS.toIndex()) { 0uL }
    one[0] = 1uL
    val one1 = ((one).sliceArray(0 until m.limbs().size))
    limbsMulMont(AliasingSlices3OfTuple2(Pair(AliasingSlices2OfMutSlice(inOut.limbs.derefMut()), one1.asList())), m.limbs(), m.n0(), m.cpuFeatures()).unwrapOrElse(::unwrapImpossibleLimbSliceError)
    return Elem<M, Unencoded>(limbs = inOut.limbs, encoding = PhantomData())
}

public fun <M> Elem<M, R>.intoUnencoded(m: Modulus<M>): Elem<M, Unencoded> = fromMontgomeryAmm(fromStorageM(this), m)

public fun <M> Elem.Companion.fromBeBytesPadded(input: Input, m: Modulus<M>): Result<Elem<M, Unencoded>, Unspecified> {
    return Result.Ok<Elem<M, Unencoded>, Unspecified>(
        Elem<M, Unencoded>(
            limbs =
                when (val tryResult = BoxedLimbs.fromBeBytesPaddedLessThan(input, m)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Elem<M, Unencoded>, Unspecified>(tryResult.errValue())
                },
            encoding = PhantomData(),
        ),
    )
}

public fun <M> Elem<M, Unencoded>.fillBeBytes(out: MutableList<UByte>) {
    // See Falko Strenzke, "Manger's Attack revisited", ICICS 2010.
    bigEndianFromLimbs(this.limbs.deref(), out)
}

public fun <Output, M, AF, BF> elemMulInto(out: Storage<M>, a: Elem<M, AF>, b: Elem<M, BF>, m: Modulus<M>): Elem<M, Output> where Output : Encoding {
    limbsMulMont(AliasingSlices3OfTuple3(Triple(out.limbs.derefMut(), b.limbs.deref(), a.limbs.deref())), m.limbs(), m.n0(), m.cpuFeatures()).unwrapOrElse(::unwrapImpossibleLimbSliceError)
    return Elem<M, Output>(limbs = out.limbs, encoding = PhantomData())
}

public fun <Output, M, AF, BF> elemMul(a: Elem<M, AF>, b: Elem<M, BF>, m: Modulus<M>): Elem<M, Output> where Output : Encoding {
    limbsMulMont(AliasingSlices3OfTuple2(Pair(AliasingSlices2OfMutSlice(b.limbs.derefMut()), a.limbs.deref())), m.limbs(), m.n0(), m.cpuFeatures()).unwrapOrElse(::unwrapImpossibleLimbSliceError)
    return Elem<M, Output>(limbs = b.limbs, encoding = PhantomData())
}

// r *= 2.
internal fun <M, AF> elemDouble(r: Elem<M, AF>, m: Modulus<M>) {
    limbsDoubleMod(r.limbs.derefMut(), m.limbs()).unwrapOrElse({ arg0: LenMismatchError -> unwrapImpossibleLenMismatchError<Unit>(arg0) })
}

// Note: This is currently unused, but we intend to eventually use this to
// reduce elements (x mod q) mod p in the RSA CRT. If/when we do so, we
// should update the testing so it is reflective of that usage, instead of
// the old usage.
public fun <A, M> elemReducedOnce(r: Storage<M>, a: Elem<A, Unencoded>, m: Modulus<M>, otherModulusLenBits: BitLength<Usize>): Elem<M, Unencoded> {
    check(m.lenBits() == otherModulusLenBits)
    run {
        val dstTmp1 = r.limbs.derefMut()
        val srcTmp1 = a.limbs.deref()
        check(srcTmp1.size == dstTmp1.size) { "source slice length (${srcTmp1.size}) does not match destination slice length (${dstTmp1.size})" }
        for (idxTmp1 in srcTmp1.indices) dstTmp1[idxTmp1] = srcTmp1[idxTmp1]
    }
    limbsReduceOnce(r.limbs.derefMut(), m.limbs()).unwrapOrElse({ arg0: LenMismatchError -> unwrapImpossibleLenMismatchError<Unit>(arg0) })
    return Elem<M, Unencoded>(limbs = r.limbs, encoding = PhantomData())
}

public fun <Larger, Smaller> elemReduced(r: Storage<Smaller>, a: Elem<Larger, Unencoded>, m: Modulus<Smaller>, otherPrimeLenBits: BitLength<Usize>): Elem<Smaller, RInverse> {
    // This is stricter than required mathematically but this is what we
    // guarantee and this is easier to check. The real requirement is that
    // that `a<m * R` where `R` is the Montgomery `R` for `m`.
    check(otherPrimeLenBits == m.lenBits())
    // `limbsFromMontInPlace` requires this.
    check(
        a.limbs
            .deref()
            .size
            .toUsize() == m.limbs().size.toUsize() * 2u,
    )
    val tmp = ULongArray(MAX_LIMBS.toIndex()) { 0uL }
    val tmp1 =
        run {
            val array = tmp
            object : AbstractMutableList<ULong>() {
                override val size: Int get() = array.size
                override fun get(index: Int): ULong = array[index]
                override fun set(index: Int, element: ULong): ULong = array[index].also { array[index] = element }
                override fun add(index: Int, element: ULong): Unit = throw UnsupportedOperationException("a slice has a fixed length")
                override fun removeAt(index: Int): ULong = throw UnsupportedOperationException("a slice has a fixed length")
            }
        }.subList(0, a.limbs.deref().size)
    run {
        val srcTmp2 = a.limbs.deref()
        check(srcTmp2.size == tmp1.size) { "source slice length (${srcTmp2.size}) does not match destination slice length (${tmp1.size})" }
        for (idxTmp2 in srcTmp2.indices) tmp1[idxTmp2] = srcTmp2[idxTmp2]
    }
    limbsFromMontInPlace(r.limbs.derefMut(), tmp1, m.limbs(), m.n0())
    return Elem<Smaller, RInverse>(limbs = r.limbs, encoding = PhantomData())
}

internal fun <Output, M, E> elemSquared(a: Elem<M, E>, m: Modulus<M>): Elem<M, Output> where Output : Encoding {
    limbsSquareMont(a.limbs.derefMut(), m.limbs(), m.n0(), m.cpuFeatures()).unwrapOrElse(::unwrapImpossibleLimbSliceError)
    return Elem<M, Output>(limbs = a.limbs, encoding = PhantomData())
}

public fun <Larger, Smaller> elemWiden(r: Storage<Larger>, a: Elem<Smaller, Unencoded>, m: Modulus<Larger>, smallerModulusBits: BitLength<Usize>): Result<Elem<Larger, Unencoded>, Unspecified> {
    if (smallerModulusBits >= m.lenBits()) {
        return Result.Err<Elem<Larger, Unencoded>, Unspecified>(Unspecified())
    }
    val (toCopy, toZero) =
        r.limbs.derefMut().splitAtMut(
            a.limbs
                .deref()
                .size
                .toUsize(),
        )
    run {
        val srcTmp3 = a.limbs.deref()
        check(srcTmp3.size == toCopy.size) { "source slice length (${srcTmp3.size}) does not match destination slice length (${toCopy.size})" }
        for (idxTmp3 in srcTmp3.indices) toCopy[idxTmp3] = srcTmp3[idxTmp3]
    }
    toZero.fill(0uL)
    return Result.Ok<Elem<Larger, Unencoded>, Unspecified>(Elem<Larger, Unencoded>(limbs = r.limbs, encoding = PhantomData()))
}

// Note: Document why this works for all Montgomery factors.
public fun <M, E> elemAdd(a: Elem<M, E>, b: Elem<M, E>, m: Modulus<M>): Elem<M, E> {
    limbsAddAssignMod(a.limbs.derefMut(), b.limbs.deref(), m.limbs()).unwrapOrElse({ arg0: LenMismatchError -> unwrapImpossibleLenMismatchError<Unit>(arg0) })
    return a
}

// Note: Document why this works for all Montgomery factors.
public fun <M, E> elemSub(a: Elem<M, E>, b: Elem<M, E>, m: Modulus<M>): Elem<M, E> {
    fun limbsSubMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) = elemSubExternLimbsSubMod(r, a1, b1, m1, numLimbs)
    val numLimbs = NonZeroUsize.new(m.limbs().size.toUsize())!!
    AliasingSlices3OfTuple2(Pair(AliasingSlices2OfMutSlice(a.limbs.derefMut()), b.limbs.deref()))
        .withNonDanglingNonNullPointersRab(numLimbs, { r: MutPtr, a1: ConstPtr, b1: ConstPtr ->
            withStackFrame { stackFrame1 ->
                val m1 = stackFrame1.allocPtr(m.limbs())
                // Also non-dangling because numLimbs is non-zero.
                limbsSubMod(r, a1, b1, m1, numLimbs)
            }
        })
        .unwrapOrElse({ arg0: LenMismatchError -> unwrapImpossibleLenMismatchError<Unit>(arg0) })
    return a
}

// The value 1, Montgomery-encoded some number of times.
public open class One<M, E>(
    public var value: Elem<M, E>,
) : AsRef<Elem<M, E>> {
    public var field0: Elem<M, E>
        get() = value
        set(v) {
            value = v
        }

    public override fun asRef(): Elem<M, E> = this.value

    public companion object
}

// Returns RR = = R**2 (mod n) where R = 2**r is the smallest power of
// 2**LIMB_BITS such that R > m.
//
// Even though the assembly on some 32-bit platforms works with 64-bit
// values, using `LIMB_BITS` here, rather than `N0.LIMBS_USED * LIMB_BITS`,
// is correct because R**2 will still be a multiple of the latter as
// `N0.LIMBS_USED` is either one or two.
public fun <M> One.Companion.newRR(out: Storage<M>, m: Modulus<M>): One<M, RR> {
    // Because t | r:
    //
    // MontExp(2**t * R, r / t)
    // = (2**t)**(r / t)   * R (mod m) by definition of MontExp.
    // = (2**t)**(1/t * r) * R (mod m)
    // = (2**(t * 1/t))**r * R (mod m)
    // = (2**1)**r         * R (mod m)
    // = 2**r              * R (mod m)
    // = R * R                 (mod m)
    // = RR
    //
    // Like BoringSSL, use t = w (`m.limbs.len()`) which ensures that the exponent is a power
    // of two. Consequently, there will be no multiplications in the Montgomery exponentiation;
    // there will only be lg(r / t) squarings.
    //
    // lg(r / t)
    // = lg((w * 2**b) / t)
    // = lg((t * 2**b) / t)
    // = lg(2**b)
    // = b
    // Note(MSRV:1.67): const B: u32 = LIMB_BITS.ilog2();
    val B: UInt =
        if (true) {
            6u
        } else if (false) {
            5u
        } else {
            error("unsupported target_pointer_width")
        }
    check(LIMB_BITS == 1u.toUsize() shl B.toInt())
    // The number of limbs in the numbers involved.
    val w = m.limbs().size.toUsize()
    // The length of the numbers involved, in bits. R = 2**r.
    val r = w * LIMB_BITS
    m.oneR(out.limbs.derefMut())
    var acc: Elem<M, R> = Elem<M, R>(limbs = out.limbs, encoding = PhantomData())
    // 2**t * R can be calculated by t doublings starting with R.
    //
    // Choose a t that divides r and where t doublings are cheaper than 1 squaring.
    //
    // We could choose other values of t than w. But if t < d then the exponentiation that
    // follows would require multiplications. Normally d is 1 (i.e. the modulus length is a
    // power of two: RSA 1024, 2048, 4097, 8192) or 3 (RSA 1536, 3072).
    //
    // Note(perf): Currently t = w / 2 is slightly faster. Note(perf): Optimize `elemDouble`
    // and re-run benchmarks to rebalance this.
    val t = w
    val z = w.trailingZeros()
    val d = w shr z.toInt()
    check(w == d * (1u.toUsize() shl z.toInt()))
    check(d <= t)
    check(t < r)
    for (ignored in 0u.toUsize() until t) {
        elemDouble(acc, m)
    }
    check(r == t * (1u.toUsize() shl B.toInt()))
    for (ignored in 0u until B) {
        acc = elemSquared(acc, m)
    }
    return One(Elem<M, RR>(limbs = acc.limbs, encoding = PhantomData()))
}

public fun <M> One.Companion.newRRR(destructuredArg0: One<M, RR>, m: Modulus<M>): One<M, Rrr> {
    val oneRR = destructuredArg0.value
    return One(elemSquared(oneRR, m))
}

public fun <M : PublicModulus, E> One<M, E>.cloneInto(out: Storage<M>): One<M, E> = One(this.value.cloneInto(out))

// Note: The test coverage needs to be expanded, e.g. test with the largest
// accepted exponent and with the most common values of 65537 and 3.

/**
 * Calculates base**exponent (mod m).
 *
 * The run time  is a function of the number of limbs in `m` and the bit
 * length and Hamming Weight of `exponent`. The bounds on `m` are pretty
 * obvious but the bounds on `exponent` are less obvious. Callers should
 * document the bounds they place on the maximum value and maximum Hamming
 * weight of `exponent`.
 */
public fun <M> elemExpVartime(out: Storage<M>, base: Elem<M, R>, exponent: NonZeroU64, m: Modulus<M>): Elem<M, R> {
    // Use what [Knuth] calls the "S-and-X binary method", i.e. variable-time
    // square-and-multiply that scans the exponent from the most significant
    // bit to the least significant bit (left-to-right). Left-to-right requires
    // less storage compared to right-to-left scanning, at the cost of needing
    // to compute `exponent.leadingZeros()`, which we assume to be cheap.
    //
    // As explained in [Knuth], exponentiation by squaring is the most
    // efficient algorithm when the Hamming weight is 2 or less. It isn't the
    // most efficient for all other, uncommon, exponent values but any
    // suboptimality is bounded at least by the small bit length of `exponent`
    // as enforced by its type.
    //
    // This implementation is slightly simplified by taking advantage of the
    // fact that we require the exponent to be a positive integer.
    //
    // [Knuth]: The Art of Computer Programming, Volume 2: Seminumerical
    // Algorithms (3rd Edition), Section 4.6.3.
    val exponent1 = exponent.get()
    var acc = base.cloneInto(out)
    var bit = 1uL shl (64u - 1u - exponent1.leadingZeros()).toInt()
    check((exponent1 and bit) != 0uL)
    while (bit > 1uL) {
        bit = bit shr 1
        acc = elemSquared(acc, m)
        if ((exponent1 and bit) != 0uL) {
            acc = elemMul(base, acc, m)
        }
    }
    return acc
}

public fun <N, P> elemExpConsttime(out: Storage<P>, base: Elem<N, Unencoded>, oneRRR: One<P, Rrr>, exponent: PrivateExponent, p: Modulus<P>, otherPrimeLenBits: BitLength<Usize>): Result<Elem<P, Unencoded>, LimbSliceError> {
    // `elemExpConsttimeInner` is parameterized on `STORAGE_LIMBS` only so
    // we can run tests with larger-than-supported-in-operation test vectors.
    return elemExpConsttimeInner<N, P>(out, base, oneRRR, exponent, p, otherPrimeLenBits, ELEM_EXP_CONSTTIME_MAX_MODULUS_LIMBS * STORAGE_ENTRIES)
}

// The maximum modulus size supported for `elemExpConsttime` in normal
// operation.
public val ELEM_EXP_CONSTTIME_MAX_MODULUS_LIMBS: Usize = 2048u.toUsize() / LIMB_BITS

public val WINDOW_BITS: UInt = 5u

public val TABLE_ENTRIES: Usize = 1u.toUsize() shl WINDOW_BITS.toInt()

public val STORAGE_ENTRIES: Usize =
    TABLE_ENTRIES +
        if (false) {
            3u.toUsize()
        } else {
            0u.toUsize()
        }

public val LIMBS_PER_CHUNK_DIVIDES_ELEM_EXP_CONSTTIME_MAX_MODULUS_LIMBS: Unit = check(ELEM_EXP_CONSTTIME_MAX_MODULUS_LIMBS % LIMBS_PER_CHUNK == 0u.toUsize())

internal fun <N, M> elemExpConsttimeInner(out: Storage<M>, baseModN: Elem<N, Unencoded>, oneRRR: One<M, Rrr>, exponent: PrivateExponent, m: Modulus<M>, otherPrimeLenBits: BitLength<Usize>, storageLimbs: Usize): Result<Elem<M, Unencoded>, LimbSliceError> {
    fun <M> gather(table: List<Limb>, acc: Elem<M, R>, i: Window) {
        fun limbsSelect51232(r: MutPtr, table1: ConstPtr, numLimbs: SizeT, i1: Window): io.github.kotlinmania.ring.bssl.Result = gatherExternLimbsSelect51232(r, table1, numLimbs, i1)
        fromResultUnspecified(
            withStackFrame { callFrame1 ->
                val subPlaceNested10 = acc.limbs.derefMut()
                val subSliceNested10 = callFrame1.allocMutPtr(subPlaceNested10)
                val subSliceNested11 = callFrame1.allocPtr(table)
                try {
                    limbsSelect51232(
                        subSliceNested10,
                        subSliceNested11,
                        acc.limbs
                            .deref()
                            .size
                            .toUsize(),
                        i,
                    )
                } finally {
                    for (subIdxNested10 in subPlaceNested10.indices) subPlaceNested10[subIdxNested10] = PrimitiveLayouts.U64.readNative(subSliceNested10.rawAddress + subIdxNested10 * PrimitiveLayouts.U64.strideBytes)
                }
            },
        ).unwrap()
    }
    fun <M> power(table: List<Limb>, acc: Elem<M, R>, m1: Modulus<M>, i: Window, tmp: Elem<M, R>): Pair<Elem<M, R>, Elem<M, R>> {
        var acc1 = acc
        for (ignored in 0u until WINDOW_BITS) {
            acc1 = elemSquared(acc1, m1)
        }
        gather(table, tmp, i)
        val acc2: Elem<M, R> = elemMul(tmp, acc1, m1)
        return Pair(acc2, tmp)
    }
    fun entry(table: List<Limb>, i: Usize, numLimbs: Usize): List<Limb> = ((((table).subList((i * numLimbs).toIndex(), (table).size))).subList(0, numLimbs.toIndex()))
    fun entryMut(table: MutableList<Limb>, i: Usize, numLimbs: Usize): MutableList<Limb> = ((table).subList((i * numLimbs).toIndex(), (table).size)).subList(0, numLimbs.toIndex())
    val baseRinverse: Elem<M, RInverse> = elemReduced(out, baseModN, m, otherPrimeLenBits)
    val numLimbs = m.limbs().size.toUsize()
    val mChunked: AsChunks<Limb> =
        run {
            val matchVal = asChunks(m.limbs(), LIMBS_PER_CHUNK)
            when {
                matchVal.second.isEmpty() -> {
                    val m1 = matchVal.first
                    m1
                }
                else -> {
                    return Result.Err<Elem<M, Unencoded>, LimbSliceError>(LimbSliceError.lenMismatch(LenMismatchError.new(numLimbs)))
                }
            }
        }
    val cpe = mChunked.len()
    // 512-bit chunks per entry.
    // This code doesn't have the strict alignment requirements that the x8664
    // version does, but uses the same aligned storage for convenience.
    check(storageLimbs % (STORAGE_ENTRIES * LIMBS_PER_CHUNK) == 0u.toUsize())
    // Note: `const`
    val table = AlignedStorage.zeroed(storageLimbs)
    val table1 =
        when (val tryResult = table.alignedChunksMut(TABLE_ENTRIES, cpe).mapErr(LimbSliceError::lenMismatch)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Elem<M, Unencoded>, LimbSliceError>(tryResult.errValue())
        }
    // Note: Rewrite the below in terms of `AsChunks`.
    val table2 = table1.asFlattenedMut()
    // table[0] = base**0 (i.e. 1).
    m.oneR(entryMut(table2, 0u.toUsize(), numLimbs))
    // table[1] = base*R == (base/R * RRR)/R
    when (val tryResult = limbsMulMont(AliasingSlices3OfTuple3(Triple(entryMut(table2, 1u.toUsize(), numLimbs), baseRinverse.limbs.deref(), oneRRR.asRef().limbs.deref())), m.limbs(), m.n0(), m.cpuFeatures())) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Elem<M, Unencoded>, LimbSliceError>(tryResult.errValue())
    }
    for (i in 2u.toUsize() until TABLE_ENTRIES) {
        val (src1, src2) =
            if (i % 2u == 0u.toUsize()) {
                Pair(i / 2u, i / 2u)
            } else {
                Pair(i - 1u, 1u.toUsize())
            }
        val (previous, rest) = table2.splitAtMut(numLimbs * i)
        val src11 = entry(previous, src1, numLimbs)
        val src21 = entry(previous, src2, numLimbs)
        val dst = entryMut(rest, 0u.toUsize(), numLimbs)
        when (val tryResult = limbsMulMont(AliasingSlices3OfTuple3(Triple(dst, src11, src21)), m.limbs(), m.n0(), m.cpuFeatures())) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Elem<M, Unencoded>, LimbSliceError>(tryResult.errValue())
        }
    }
    val acc = Elem<M, R>(limbs = baseRinverse.limbs, encoding = PhantomData())
    val tmp = m.allocZero()
    val tmp1 = Elem<M, R>(limbs = tmp.limbs, encoding = PhantomData())
    val (acc1, _) =
        fold5BitWindows(exponent.limbs(), { initialWindow: ULong ->
            gather(table2, acc, initialWindow)
            Pair(acc, tmp1)
        }, { (acc1, tmp2): Pair<Elem<M, R>, Elem<M, R>>, window: ULong ->
            power(table2, acc1, m, window, tmp2)
        })
    return Result.Ok<Elem<M, Unencoded>, LimbSliceError>(acc1.intoUnencoded(m))
}

/**
 * Verified a == b**-1 (mod m), i.e. a**-1 == b (mod m).
 */
public fun <M> verifyInversesConsttime(a: Elem<M, R>, b: Elem<M, Unencoded>, m: Modulus<M>): Result<Unit, Unspecified> {
    val r: Elem<M, Unencoded> = elemMul(a, b, m)
    return verifyLimbsEqual1LeakBit(r.limbs.deref())
}

public fun <M, E> elemVerifyEqualConsttime(a: Elem<M, E>, b: Elem<M, E>): Result<Unit, Unspecified> {
    val equal = limbsEqualLimbsConsttime(a.limbs.deref(), b.limbs.deref()).unwrapOrElse({ arg0: LenMismatchError -> unwrapImpossibleLenMismatchError<BoolMask>(arg0) })
    if (!equal.leak()) {
        return Result.Err<Unit, Unspecified>(Unspecified())
    }
    return Result.Ok<Unit, Unspecified>(Unit)
}

internal inline fun <reified T> unwrapImpossibleLenMismatchError(structArg0: LenMismatchError): T {
    error("unreachable")
}

internal fun unwrapImpossibleLimbSliceError(err: LimbSliceError) {
    when (err) {
        is LimbSliceError.LenMismatch -> error("unreachable")
        is LimbSliceError.TooShort -> error("unreachable")
        is LimbSliceError.TooLong -> error("unreachable")
    }
}

internal expect fun elemSubExternLimbsSubMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT)

internal expect fun gatherExternLimbsSelect51232(r: MutPtr, table1: ConstPtr, numLimbs: SizeT, i1: Window): io.github.kotlinmania.ring.bssl.Result

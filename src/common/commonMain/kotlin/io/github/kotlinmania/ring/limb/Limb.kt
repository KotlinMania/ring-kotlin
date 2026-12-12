// port-lint: source limb.rs
package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.arithmetic.inout.withNonDanglingNonNullPointersRab
import io.github.kotlinmania.ring.bb.boolmask.BoolMask
import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.ring.bb.word.Word
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.error.LenMismatchError
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.polyfill.arrayflatmap.ArrayFlatMap
import io.github.kotlinmania.ring.polyfill.sliceutil.overwriteAtStart
import io.github.kotlinmania.ring.polyfill.usizeFromU32
import io.github.kotlinmania.rustlang.core.iter.sources.repeat.repeat
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
import io.github.kotlinmania.untrusted.input.Input

// Unsigned multi-precision integer arithmetic.
//
// Limbs ordered least-significant-limb to most-significant-limb. The bits
// limbs use the native endianness.

// Note: Not correct for x32 ABIs.
public typealias Limb = Word

public typealias LeakyLimb = LeakyWord

public val LIMB_BITS: Int = usizeFromU32(64u)

public val LIMB_BYTES: Int = (LIMB_BITS + 7) / 8

public typealias LimbMask = BoolMask

public fun limbsEqualLimbsConsttime(a: List<Limb>, b: List<Limb>): Result<LimbMask, LenMismatchError> {
    if (a.size != b.size) {
        return Result.Err<LimbMask, LenMismatchError>(LenMismatchError.new(a.size))
    }
    val all = (a.zip(b)).fold(0, { running, (a1, b1) -> running or (a1 xor b1) })
    return Result.Ok<LimbMask, LenMismatchError>(limbIsZero(all))
}

internal fun limbsLessThanLimbs(a: List<Limb>, b: List<Limb>): Result<LimbMask, LenMismatchError> {
    fun limbsLessThan(a1: ConstPtr, b1: ConstPtr, numLimbs: NonZeroSizeT): LimbMask = limbsLessThanLimbsExternLimbsLessThan(a1, b1, numLimbs)
    // Use `b.len` because usually `b` will be the modulus which is likely to
    // have had its length checked already so this can be elided by the
    // optimizer.
    // Note: Questionable whether `LenMismatchError` is appropriate.
    val len =
        when (val tryResult = NonZeroUsize.new(b.size).okOrElse({ LenMismatchError.new(a.size) })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<LimbMask, LenMismatchError>(tryResult.errValue())
        }
    if (a.size != len.get()) {
        return Result.Err<LimbMask, LenMismatchError>(LenMismatchError.new(a.size))
    }
    return Result.Ok<LimbMask, LenMismatchError>(limbsLessThan(a.asPtr(), b.asPtr(), len))
}

public fun verifyLimbsLessThanLimbsLeakBit(a: List<Limb>, b: List<Limb>): Result<Unit, Unspecified> {
    val r =
        when (val tryResult = limbsLessThanLimbs(a, b).mapErr({ erase<LenMismatchError>(it) })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
    return if (r.leak()) {
        Result.Ok<Unit, Unspecified>(Unit)
    } else {
        Result.Err<Unit, Unspecified>(Unspecified())
    }
}

public fun limbsLessThanLimbsVartime(a: List<Limb>, b: List<Limb>): Result<Boolean, LenMismatchError> {
    val r =
        when (val tryResult = limbsLessThanLimbs(a, b)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Boolean, LenMismatchError>(tryResult.errValue())
        }
    return Result.Ok<Boolean, LenMismatchError>(r.leak())
}

internal fun limbIsZero(limb: Limb): LimbMask {
    fun externLimbIsZero(limb1: Limb): LimbMask = limbIsZeroExternLimbIsZero(limb1)
    return limbIsZero(limb)
}

public fun limbsAreZero(limbs: List<Limb>): LimbMask = limbIsZero(limbs.fold(0, { a, b -> a or b }))

/**
 * Equivalent to `if (r >= m) ( r -= m; )`
 */
public fun limbsReduceOnce(r: MutableList<Limb>, m: List<Limb>): Result<Unit, LenMismatchError> {
    fun externLimbsReduceOnce(r1: MutPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) = limbsReduceOnceExternLimbsReduceOnce(r1, m1, numLimbs)
    val numLimbs =
        when (val tryResult = NonZeroUsize.new(r.size).okOrElse({ LenMismatchError.new(m.size) })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, LenMismatchError>(tryResult.errValue())
        }
    val r1 = r.asMutPtr()
    // Non-dangling because numLimbs is non-zero.
    val m1 = m.asPtr()
    // Non-dangling because numLimbs is non-zero.
    limbsReduceOnce(r1, m1, numLimbs)
    return Result.Ok<Unit, LenMismatchError>(Unit)
}

public sealed class AllowZero {
    public data object No : AllowZero()
    public data object Yes : AllowZero()

    public fun rustEquals(other: AllowZero): Boolean = this == other

    private fun kmDiscriminant(): Int =
        when (this) {
            No -> 0
            Yes -> 1
        }

    public fun toByte(): Byte = kmDiscriminant().toByte()

    public fun toUByte(): UByte = kmDiscriminant().toUByte()

    public fun toShort(): Short = kmDiscriminant().toShort()

    public fun toUShort(): UShort = kmDiscriminant().toUShort()

    public fun toInt(): Int = kmDiscriminant()

    public fun toUInt(): UInt = kmDiscriminant().toUInt()

    public fun toLong(): Long = kmDiscriminant().toLong()

    public fun toULong(): ULong = kmDiscriminant().toULong()
}

/**
 * Parses `input` into `result`, verifies that the value is less than
 * `maxExclusive`, and pads `result` with zeros to its length. If `allowZero`
 * is not `AllowZero.Yes`, zero values are rejected.
 *
 * This attempts to be constant-time with respect to the actual value *only if*
 * the value is actually in range. In other words, this won't leak anything
 * about a valid value, but it might leak small amounts of information about an
 * invalid value (which constraint it failed).
 */
public fun parseBigEndianInRangeAndPadConsttime(input: Input, allowZero: AllowZero, maxExclusive: List<Limb>, result: MutableList<Limb>): Result<Unit, Unspecified> {
    when (val tryResult = parseBigEndianAndPadConsttime(input, result)) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
    }
    when (val tryResult = verifyLimbsLessThanLimbsLeakBit(result, maxExclusive)) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
    }
    if (allowZero != AllowZero.Yes) {
        if (limbsAreZero(result).leak()) {
            return Result.Err<Unit, Unspecified>(Unspecified())
        }
    }
    return Result.Ok<Unit, Unspecified>(Unit)
}

/**
 * Parses `input` into `result`, padding `result` with zeros to its length.
 * This attempts to be constant-time with respect to the value but not with
 * respect to the length; it is assumed that the length is public knowledge.
 */
public fun parseBigEndianAndPadConsttime(input: Input, result: MutableList<Limb>): Result<Unit, Unspecified> {
    if (input.isEmpty()) {
        return Result.Err<Unit, Unspecified>(Unspecified())
    }
    val inputLimbs =
        input.asSliceLessSafe().rchunks(LIMB_BYTES).map({ chunk ->
            val padded = MutableList(LIMB_BYTES) { 0 }
            overwriteAtStart(padded.subList((LIMB_BYTES - chunk.len()), padded.size), chunk)
            LeakyWord.fromBeBytes(padded)
        })
    if (inputLimbs.len() > result.size) {
        return Result.Err<Unit, Unspecified>(Unspecified())
    }
    run {
        val zipSlice1 = inputLimbs.chain(repeat(0u.toUByte()))
        for (zipIdx in 0 until minOf(result.size, zipSlice1.size)) {
            val i = zipSlice1[zipIdx]
            result[zipIdx] = i
        }
    }
    return Result.Ok<Unit, Unspecified>(Unit)
}

public fun bigEndianFromLimbs(limbs: List<Limb>, out: MutableList<UByte>) {
    val beBytes = unstrippedBeBytes(limbs)
    check(out.size == beBytes.len())
    (out.zip(beBytes)).forEach({ (o, i) ->
        o = i
    })
}

/**
 * Returns an iterator of the big-endian encoding of `limbs`.
 *
 * The number of bytes returned will be a multiple of `LIMB_BYTES`
 * and thus may be padded with leading zeros.
 */
public fun unstrippedBeBytes(limbs: List<Limb>): Iterator<UByte> {
    // The unwrap is safe because a slice can never be larger than `Int` bytes.
    return ArrayFlatMap.new(ArrayDeque(limbs).asReversed(), LeakyWord::toBeBytes)!!
}

// Used in FFI
public typealias Window = Word

// Used in FFI
public typealias LeakyWindow = LeakyWord

public fun limbsAddAssignMod(a: MutableList<Limb>, b: List<Limb>, m: List<Limb>): Result<Unit, LenMismatchError> {
    fun limbsAddMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) = limbsAddAssignModExternLimbsAddMod(r, a1, b1, m1, numLimbs)
    val numLimbs =
        when (val tryResult = NonZeroUsize.new(m.size).okOrElse({ LenMismatchError.new(m.size) })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, LenMismatchError>(tryResult.errValue())
        }
    return Pair(a, b).withNonDanglingNonNullPointersRab(numLimbs, { r, a1, b1 ->
        val m1 = m.asPtr()
        // Also non-dangling because `numLimbs` is non-zero.
        limbsAddMod(r, a1, b1, m1, numLimbs)
    })
}

// r *= 2 (mod m).
public fun limbsDoubleMod(r: MutableList<Limb>, m: List<Limb>): Result<Unit, LenMismatchError> {
    fun limbsShlMod(r1: MutPtr, a: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) = limbsDoubleModExternLimbsShlMod(r1, a, m1, numLimbs)
    val numLimbs =
        when (val tryResult = NonZeroUsize.new(m.size).okOrElse({ LenMismatchError.new(m.size) })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, LenMismatchError>(tryResult.errValue())
        }
    return r.withNonDanglingNonNullPointersRa(numLimbs, { r1, a ->
        val m1 = m.asPtr()
        // Also non-dangling because numLimbs > 0.
        run {
            limbsShlMod(r1, a, m1, numLimbs)
        }
    })
}

// *r = -a, assuming a is odd.
public fun limbsNegativeOdd(r: MutableList<Limb>, a: List<Limb>) {
    val r1 = r
    check(r1.size == a.size)
    // Two's complement step 1: flip all the bits.
    // The compiler should optimize this to vectorized (a ^ !0).
    (r1.zip(a)).forEach({ (r2, a1) ->
        r2 = !a1
    })
    // Two's complement step 2: Add one. Since `a` is odd, `r` is even. Thus we
    // can use a bitwise or for addition.
    r1[0] = r1[0] or 1uL
}

internal expect fun limbsLessThanLimbsExternLimbsLessThan(a1: ConstPtr, b1: ConstPtr, numLimbs: NonZeroSizeT): LimbMask

internal expect fun limbIsZeroExternLimbIsZero(limb1: Limb): LimbMask

internal expect fun limbsReduceOnceExternLimbsReduceOnce(r1: MutPtr, m1: ConstPtr, numLimbs: NonZeroSizeT)

internal expect fun limbsAddAssignModExternLimbsAddMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT)

internal expect fun limbsDoubleModExternLimbsShlMod(r1: MutPtr, a: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT)

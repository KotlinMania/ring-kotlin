// port-lint: source limb.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices2OfMutSlice
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices3OfTuple2
import io.github.kotlinmania.ring.bb.boolmask.BoolMask
import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.ring.bb.word.Word
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.error.LenMismatchError
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.polyfill.arrayflatmap.ArrayFlatMap
import io.github.kotlinmania.ring.polyfill.sliceutil.overwriteAtStart
import io.github.kotlinmania.ring.polyfill.usizeFromU32
import io.github.kotlinmania.rustlang.core.Isize
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.iter.traits.exactsize.ExactSizeIterator
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.get
import io.github.kotlinmania.rustlang.core.slice.iter
import io.github.kotlinmania.rustlang.core.slice.rchunks
import io.github.kotlinmania.rustlang.core.slice.set
import io.github.kotlinmania.rustlang.core.toIsize
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input

// Unsigned multi-precision integer arithmetic.
//
// Limbs ordered least-significant-limb to most-significant-limb. The bits
// limbs use the native endianness.

// Note: Not correct for x32 ABIs.
public typealias Limb = Word

public typealias LeakyLimb = LeakyWord

public val LIMB_BITS: Usize = usizeFromU32(64u)

public val LIMB_BYTES: Usize = (LIMB_BITS + 7u) / 8u

public typealias LimbMask = BoolMask

public fun limbsEqualLimbsConsttime(a: List<Limb>, b: List<Limb>): Result<LimbMask, LenMismatchError> {
    if (a.size.toUsize() != b.size.toUsize()) {
        return Result.Err<LimbMask, LenMismatchError>(LenMismatchError.new(a.size.toUsize()))
    }
    val all = (a.zip(b)).fold(0uL, { running, (a1, b1) -> running or (a1 xor b1) })
    return Result.Ok<LimbMask, LenMismatchError>(limbIsZero(all))
}

internal fun limbsLessThanLimbs(a: List<Limb>, b: List<Limb>): Result<LimbMask, LenMismatchError> {
    fun limbsLessThan(a1: ConstPtr, b1: ConstPtr, numLimbs: NonZeroSizeT): LimbMask = limbsLessThanLimbsExternLimbsLessThan(a1, b1, numLimbs)
    // Use `b.len` because usually `b` will be the modulus which is likely to
    // have had its length checked already so this can be elided by the
    // optimizer.
    // Note: Questionable whether `LenMismatchError` is appropriate.
    val len =
        when (val tryResult = (NonZeroUsize.new(b.size.toUsize())?.let { Result.Ok<NonZeroUsize, LenMismatchError>(it) } ?: Result.Err<NonZeroUsize, LenMismatchError>(LenMismatchError.new(a.size.toUsize())))) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<LimbMask, LenMismatchError>(tryResult.errValue())
        }
    if (a.size.toUsize() != len.get()) {
        return Result.Err<LimbMask, LenMismatchError>(LenMismatchError.new(a.size.toUsize()))
    }
    return Result.Ok<LimbMask, LenMismatchError>(
        withStackFrame { callFrame ->
            val subSlice0 = callFrame.allocPtr(a)
            val subSlice1 = callFrame.allocPtr(b)
            limbsLessThan(subSlice0, subSlice1, len)
        },
    )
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
    return externLimbIsZero(limb)
}

public fun limbsAreZero(limbs: List<Limb>): LimbMask = limbIsZero(limbs.fold(0uL, { a, b -> a or b }))

/**
 * Leaks one bit of information (other than the lengths of the inputs):
 * Whether the given limbs are even.
 */
public fun limbsRejectEvenLeakBit(limbs: List<Limb>): Result<Unit, Unspecified> {
    val bottom =
        when (val tryResult = (limbs.firstOrNull()?.let { Result.Ok<Limb, Unspecified>(it) } ?: Result.Err<Limb, Unspecified>(Unspecified()))) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
    if (limbIsZero(bottom and 1uL).leak()) {
        return Result.Err<Unit, Unspecified>(Unspecified())
    }
    return Result.Ok<Unit, Unspecified>(Unit)
}

public fun verifyLimbsEqual1LeakBit(a: List<Limb>): Result<Unit, Unspecified> {
    run {
        val matchVal = a
        if (matchVal.size >= 1) {
            val bottom = matchVal[0]
            val rest = matchVal.subList(1, matchVal.size)
            val equal = limbIsZero(bottom xor 1uL) and limbsAreZero(rest)
            if (equal.leak()) {
                return Result.Ok<Unit, Unspecified>(Unit)
            }
        }
    }
    return Result.Err<Unit, Unspecified>(Unspecified())
}

//
// This strives to be constant-time with respect to the values of all bits
// except the most significant bit. This does not attempt to be constant-time
// with respect to `a.len()` or the value of the result or the value of the
// most significant bit (It's 1, unless the input is zero, in which case it's
// zero.)

/**
 * Returns the number of bits in `a`.
 */
public fun limbsMinimalBits(a: List<Limb>): BitLength<Usize> {
    for (numLimbs in (1u.toUsize()..a.size.toUsize()).reversed()) {
        val highLimb = a[numLimbs - 1u]
        // Find the number of set bits in |highLimb| by a linear scan from the
        // most significant bit to the least significant bit. This works great
        // for the most common inputs because usually the most significant bit
        // it set.
        for (highLimbNumBits in (1u.toUsize()..LIMB_BITS).reversed()) {
            val shifted = limbShr(highLimb, highLimbNumBits - 1u)
            if (shifted != 0uL) {
                return BitLength.fromBits(((numLimbs - 1u) * LIMB_BITS) + highLimbNumBits)
            }
        }
    }
    // No bits were set.
    return BitLength.fromBits(0u.toUsize())
}

/**
 * Equivalent to `if (r >= m) ( r -= m; )`
 */
public fun limbsReduceOnce(r: MutableList<Limb>, m: List<Limb>): Result<Unit, LenMismatchError> {
    fun externLimbsReduceOnce(r1: MutPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) = limbsReduceOnceExternLimbsReduceOnce(r1, m1, numLimbs)
    return withStackFrame { stackFrame ->
        val numLimbs =
            when (val tryResult = (NonZeroUsize.new(r.size.toUsize())?.let { Result.Ok<NonZeroUsize, LenMismatchError>(it) } ?: Result.Err<NonZeroUsize, LenMismatchError>(LenMismatchError.new(m.size.toUsize())))) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, LenMismatchError>(tryResult.errValue())
            }
        val r1 = stackFrame.allocMutPtr(r)
        // Non-dangling because numLimbs is non-zero.
        val m1 = stackFrame.allocPtr(m)
        // Non-dangling because numLimbs is non-zero.
        run {
            val subSlice0 = r1
            try {
                externLimbsReduceOnce(subSlice0, m1, numLimbs)
            } finally {
                for (subIdx0 in r.indices) r[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
            }
        }
        Result.Ok<Unit, LenMismatchError>(Unit)
    }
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

    public fun toIsize(): Isize = kmDiscriminant().toIsize()

    public fun toUsize(): Usize = kmDiscriminant().toUsize()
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
        input.asSliceLessSafe().rchunks(LIMB_BYTES).toList().map({ chunk ->
            val padded = UByteArray(LIMB_BYTES.toIndex()) { 0u.toUByte() }
            run {
                val subSlice0 = padded.slice((LIMB_BYTES - chunk.size.toUsize()).toIndex() until padded.size).toMutableList()
                try {
                    overwriteAtStart(subSlice0, chunk)
                } finally {
                    for (subIdx0 in subSlice0.indices) padded[((LIMB_BYTES - chunk.size.toUsize()).toIndex()) + subIdx0] = subSlice0[subIdx0]
                }
            }
            run {
                val bytesTmp0 = padded
                ((bytesTmp0[0].toULong() shl 56) or (bytesTmp0[1].toULong() shl 48) or (bytesTmp0[2].toULong() shl 40) or (bytesTmp0[3].toULong() shl 32) or (bytesTmp0[4].toULong() shl 24) or (bytesTmp0[5].toULong() shl 16) or (bytesTmp0[6].toULong() shl 8) or bytesTmp0[7].toULong())
            }
        })
    if (inputLimbs.size.toUsize() > result.size.toUsize()) {
        return Result.Err<Unit, Unspecified>(Unspecified())
    }
    run {
        val zipIter1 = (inputLimbs.asSequence() + generateSequence { 0uL }).iterator()
        for (zipIdx in result.indices) {
            if (!zipIter1.hasNext()) break
            val i = zipIter1.next()
            result[zipIdx] = i
        }
    }
    return Result.Ok<Unit, Unspecified>(Unit)
}

public fun bigEndianFromLimbs(limbs: List<Limb>, out: MutableList<UByte>) {
    val beBytes = unstrippedBeBytes(limbs)
    check(out.size.toUsize() == beBytes.len())
    run {
        val zipIter1 = beBytes.iterator()
        for (zipIdx in out.indices) {
            if (!zipIter1.hasNext()) break
            val i = zipIter1.next()
            out[zipIdx] = i
        }
    }
}

/**
 * Returns an iterator of the big-endian encoding of `limbs`.
 *
 * The number of bytes returned will be a multiple of `LIMB_BYTES`
 * and thus may be padded with leading zeros.
 */
public fun unstrippedBeBytes(limbs: List<Limb>): ExactSizeIterator<*, UByte> {
    // The unwrap is safe because a slice can never be larger than `Usize` bytes.
    return ArrayFlatMap.new(limbs.asReversed().iter(), { value: ULong -> ubyteArrayOf((value shr 56).toUByte(), (value shr 48).toUByte(), (value shr 40).toUByte(), (value shr 32).toUByte(), (value shr 24).toUByte(), (value shr 16).toUByte(), (value shr 8).toUByte(), value.toUByte()).asList() }, 8u.toUsize())!!
}

// Used in FFI
public typealias Window = Word

// Used in FFI
public typealias LeakyWindow = LeakyWord

public fun limbsAddAssignMod(a: MutableList<Limb>, b: List<Limb>, m: List<Limb>): Result<Unit, LenMismatchError> {
    fun limbsAddMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) = limbsAddAssignModExternLimbsAddMod(r, a1, b1, m1, numLimbs)
    val numLimbs =
        when (val tryResult = (NonZeroUsize.new(m.size.toUsize())?.let { Result.Ok<NonZeroUsize, LenMismatchError>(it) } ?: Result.Err<NonZeroUsize, LenMismatchError>(LenMismatchError.new(m.size.toUsize())))) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, LenMismatchError>(tryResult.errValue())
        }
    return AliasingSlices3OfTuple2(Pair(AliasingSlices2OfMutSlice(a), b)).withNonDanglingNonNullPointersRab(numLimbs, { r: MutPtr, a1: ConstPtr, b1: ConstPtr ->
        withStackFrame { stackFrame1 ->
            val m1 = stackFrame1.allocPtr(m)
            // Also non-dangling because `numLimbs` is non-zero.
            limbsAddMod(r, a1, b1, m1, numLimbs)
        }
    })
}

// r *= 2 (mod m).
public fun limbsDoubleMod(r: MutableList<Limb>, m: List<Limb>): Result<Unit, LenMismatchError> {
    fun limbsShlMod(r1: MutPtr, a: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) = limbsDoubleModExternLimbsShlMod(r1, a, m1, numLimbs)
    val numLimbs =
        when (val tryResult = (NonZeroUsize.new(m.size.toUsize())?.let { Result.Ok<NonZeroUsize, LenMismatchError>(it) } ?: Result.Err<NonZeroUsize, LenMismatchError>(LenMismatchError.new(m.size.toUsize())))) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, LenMismatchError>(tryResult.errValue())
        }
    return AliasingSlices2OfMutSlice(r).withNonDanglingNonNullPointersRa(numLimbs, { r1: MutPtr, a: ConstPtr ->
        withStackFrame { stackFrame1 ->
            val m1 = stackFrame1.allocPtr(m)
            // Also non-dangling because numLimbs > 0.
            run {
                limbsShlMod(r1, a, m1, numLimbs)
            }
        }
    })
}

// *r = -a, assuming a is odd.
public fun limbsNegativeOdd(r: MutableList<Limb>, a: List<Limb>) {
    val r1 = r
    check(r1.size.toUsize() == a.size.toUsize())
    // Two's complement step 1: flip all the bits.
    // The compiler should optimize this to vectorized (a ^ !0).
    for (i in 0 until minOf(r1.size, a.size)) {
        val a1 = a[i]
        r1[i] = a1.inv()
    }
    // Two's complement step 2: Add one. Since `a` is odd, `r` is even. Thus we
    // can use a bitwise or for addition.
    r1[0] = r1[0] or 1uL
}

public expect fun limbShr(a: Limb, shift: SizeT): Limb

internal expect fun limbsLessThanLimbsExternLimbsLessThan(a1: ConstPtr, b1: ConstPtr, numLimbs: NonZeroSizeT): LimbMask

internal expect fun limbIsZeroExternLimbIsZero(limb1: Limb): LimbMask

internal expect fun limbsReduceOnceExternLimbsReduceOnce(r1: MutPtr, m1: ConstPtr, numLimbs: NonZeroSizeT)

internal expect fun limbsAddAssignModExternLimbsAddMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT)

internal expect fun limbsDoubleModExternLimbsShlMod(r1: MutPtr, a: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT)

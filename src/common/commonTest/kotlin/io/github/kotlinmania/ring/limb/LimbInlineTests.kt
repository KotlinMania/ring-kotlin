// port-lint: tests limb.rs
package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.cfgif.cfgIf
import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.alloc.vec.fromIteratorFromIterVecT
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.untrusted.input.Input

// Unsigned multi-precision integer arithmetic.
//
// Limbs ordered least-significant-limb to most-significant-limb. The bits
// limbs use the native endianness.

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
public fun limbsMinimalBits(a: List<Limb>): BitLength<Int> {
    for (numLimbs in ArrayDeque((1..a.size).reversed().toList())) {
        val highLimb = a[numLimbs - 1]
        // Find the number of set bits in |highLimb| by a linear scan from the
        // most significant bit to the least significant bit. This works great
        // for the most common inputs because usually the most significant bit
        // it set.
        for (highLimbNumBits in ArrayDeque((1..LIMB_BITS).reversed().toList())) {
            val shifted = limbShr(highLimb, (highLimbNumBits - 1).toULong())
            if (shifted != 0uL) {
                return BitLength.fromBits(((numLimbs - 1) * LIMB_BITS) + highLimbNumBits)
            }
        }
    }
    // No bits were set.
    return BitLength.fromBits(0)
}

public expect fun limbShr(a: Limb, shift: SizeT): Limb

public val MAX: LeakyLimb = ULong.MAX_VALUE

internal fun leakInTest(a: LimbMask): Boolean = a.leak()

public val ZEROES: List<List<LeakyLimb>> =
    listOf(
        listOf(),
        listOf(0uL),
        listOf(0uL, 0uL),
        listOf(0uL, 0uL, 0uL),
        listOf(0uL, 0uL, 0uL, 0uL),
        listOf(0uL, 0uL, 0uL, 0uL, 0uL),
        listOf(0uL, 0uL, 0uL, 0uL, 0uL, 0uL, 0uL),
        listOf(0uL, 0uL, 0uL, 0uL, 0uL, 0uL, 0uL, 0uL),
        listOf(0uL, 0uL, 0uL, 0uL, 0uL, 0uL, 0uL, 0uL, 0uL),
    )

public val NONZEROES: List<List<LeakyLimb>> = listOf(listOf(1uL), listOf(0uL, 1uL), listOf(1uL, 1uL), listOf(1uL, 0uL, 0uL, 0uL), listOf(0uL, 1uL, 0uL, 0uL), listOf(0uL, 0uL, 1uL, 0uL), listOf(0uL, 0uL, 0uL, 1uL))

public class LimbInlineTests {
    @kotlin.test.Test
    public fun testLimbsAreEven() {
        val EVENS: List<List<LeakyLimb>> = listOf(listOf(), listOf(0uL), listOf(2uL), listOf(0uL, 0uL), listOf(2uL, 0uL), listOf(0uL, 1uL), listOf(0uL, 2uL), listOf(0uL, 3uL), listOf(0uL, 0uL, 0uL, 0uL, MAX))
        val ODDS: List<List<LeakyLimb>> = listOf(listOf(1uL), listOf(3uL), listOf(1uL, 0uL), listOf(3uL, 0uL), listOf(1uL, 1uL), listOf(1uL, 2uL), listOf(1uL, 3uL), listOf(1uL, 0uL, 0uL, 0uL, MAX))
        for (even in EVENS) {
            val even1 = fromIteratorFromIterVecT(ArrayDeque((ArrayDeque(even)).map({ LeakyWord.from(it) })))
            check(
                run {
                    val matchVal = limbsRejectEvenLeakBit(even1)
                    when {
                        matchVal is Result.Err && matchVal.errValue() == Unspecified() -> true
                        else -> false
                    }
                },
            )
        }
        for (odd in ODDS) {
            val odd1 = fromIteratorFromIterVecT(ArrayDeque((ArrayDeque(odd)).map({ LeakyWord.from(it) })))
            check(
                run {
                    val matchVal1 = limbsRejectEvenLeakBit(odd1)
                    when (matchVal1) {
                        is Result.Ok<*, *> -> {
                            true
                        }
                        is Result.Err<*, *> -> {
                            false
                        }
                    }
                },
            )
        }
    }

    @kotlin.test.Test
    public fun testLimbsAreZero() {
        for (zero in ZEROES) {
            val zero1 = fromIteratorFromIterVecT(ArrayDeque((ArrayDeque(zero)).map({ LeakyWord.from(it) })))
            check(leakInTest(limbsAreZero(zero1)))
        }
        for (nonzero in NONZEROES) {
            val nonzero1 = fromIteratorFromIterVecT(ArrayDeque((ArrayDeque(nonzero)).map({ LeakyWord.from(it) })))
            check(!leakInTest(limbsAreZero(nonzero1)))
        }
    }

    @kotlin.test.Test
    public fun testLimbsEqualLimb() {
        // Equal
        val EQUAL: List<List<LeakyLimb>> = listOf(listOf(1uL), listOf(1uL, 0uL), listOf(1uL, 0uL, 0uL), listOf(1uL, 0uL, 0uL, 0uL, 0uL, 0uL, 0uL))

        // Unequal
        val UNEQUAL: List<List<LeakyLimb>> =
            listOf(
                listOf(0uL),
                listOf(2uL),
                listOf(3uL),
                listOf(MAX),
                listOf(0uL, 1uL),
                listOf(1uL, 1uL),
                listOf(0uL, 0uL, 0uL, 0uL, 0uL, 0uL, 0uL, 1uL),
                listOf(0uL, 0uL, 0uL, 0uL, 1uL, 0uL, 0uL, 0uL),
                listOf(0uL, 0uL, 0uL, 0uL, 1uL, 0uL, 0uL, 1uL),
                listOf(MAX, 1uL),
            )
        for (a in EQUAL) {
            val a1 = fromIteratorFromIterVecT(ArrayDeque((ArrayDeque(a)).map({ LeakyWord.from(it) })))
            check(
                run {
                    val matchVal = verifyLimbsEqual1LeakBit(a1)
                    when (matchVal) {
                        is Result.Ok<*, *> -> {
                            true
                        }
                        is Result.Err<*, *> -> {
                            false
                        }
                    }
                },
            )
        }
        for (a2 in UNEQUAL) {
            val a3 = fromIteratorFromIterVecT(ArrayDeque((ArrayDeque(a2)).map({ LeakyWord.from(it) })))
            check(
                run {
                    val matchVal1 = verifyLimbsEqual1LeakBit(a3)
                    when {
                        matchVal1 is Result.Err && matchVal1.errValue() == Unspecified() -> true
                        else -> false
                    }
                },
            )
        }
    }

    @kotlin.test.Test
    public fun testParseBigEndianAndPadConsttime() {
        val LIMBS: Int = 4
        val TEST_CASES: List<Pair<List<UByte>, List<Limb>>> =
            listOf(
                Pair(listOf(1u.toUByte()), listOf(1uL, 0uL)),
                Pair(listOf(1u.toUByte(), 2u.toUByte()), listOf(0x102uL, 0uL)),
                Pair(listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte()), listOf(0x10203uL, 0uL)),
                Pair(listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte(), 4u.toUByte()), listOf(0x1020304uL, 0uL)),
                Pair(listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte(), 4u.toUByte(), 5u.toUByte()), listOf(0x102030405uL, 0uL)),
                Pair(listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte(), 4u.toUByte(), 5u.toUByte(), 6u.toUByte()), listOf(0x10203040506uL, 0uL)),
                Pair(listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte(), 4u.toUByte(), 5u.toUByte(), 6u.toUByte(), 7u.toUByte()), listOf(0x1020304050607uL, 0uL)),
                Pair(listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte(), 4u.toUByte(), 5u.toUByte(), 6u.toUByte(), 7u.toUByte(), 8u.toUByte()), listOf(0x102030405060708uL, 0uL)),
                Pair(listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte(), 4u.toUByte(), 5u.toUByte(), 6u.toUByte(), 7u.toUByte(), 8u.toUByte(), 9u.toUByte()), listOf(0x0203040506070809uL, 0x1uL)),
                Pair(listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte(), 4u.toUByte(), 5u.toUByte(), 6u.toUByte(), 7u.toUByte(), 8u.toUByte(), 9u.toUByte(), 0xau.toUByte()), listOf(0x030405060708090auL, 0x102uL)),
                Pair(listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte(), 4u.toUByte(), 5u.toUByte(), 6u.toUByte(), 7u.toUByte(), 8u.toUByte(), 9u.toUByte(), 0xau.toUByte(), 0xbu.toUByte()), listOf(0x0405060708090a0buL, 0x10203uL)),
            )
        run {
            // Empty input.
            val inp = Input.from(listOf())
            val result = List(LIMBS) { 0 }.map({ From.from(it) })
            check(parseBigEndianAndPadConsttime(inp, result).isErr())
        }
        // The input is longer than will fit in the given number of limbs.
        run {
            val inp1 = listOf(1, 2, 3, 4, 5, 6, 7, 8, 9)
            val inp2 = Input.from(inp1)
            val result1 = List(8 / LIMB_BYTES) { 0 }.map({ From.from(it) })
            check(parseBigEndianAndPadConsttime(inp2, result1).isErr())
        }
        // Less than a full limb.
        run {
            val inp3 = listOf(0xfe)
            val inp4 = Input.from(inp3)
            val result2 = List(LIMBS) { 0 }.map({ From.from(it) })
            check((Result.Ok<Unit, Unspecified>(Unit)).rustEquals(parseBigEndianAndPadConsttime(inp4, result2)))
            check(listOf(0xfe, 0, 0, 0) == result2)
        }
        // A whole limb for 32-bit, half a limb for 64-bit.
        run {
            val inp5 = listOf(0xbe, 0xef, 0xf0, 0x0d)
            val inp6 = Input.from(inp5)
            val result3 = List(LIMBS) { 0 }.map({ From.from(it) })
            check((Result.Ok<Unit, Unspecified>(Unit)).rustEquals(parseBigEndianAndPadConsttime(inp6, result3)))
            check(listOf(0xbeeff00d, 0, 0, 0) == result3)
        }
        for ((beBytes, limbs) in TEST_CASES) {
            val buf = MutableList(2) { 0uL }
            parseBigEndianAndPadConsttime(Input.from(beBytes), buf).unwrap()
            check(limbs == buf)
        }
    }

    @kotlin.test.Test
    public fun testBigEndianFromLimbsSameLength() {
        val limbs = listOf(0x89900aabbccddeefuL, 0x0112233445566778uL, 0x99aabbccddeeff00uL, 0x1122334455667788uL)
        val limbs1 = limbs.map({ From.from(it) })
        val expected =
            listOf(
                0x11,
                0x22,
                0x33,
                0x44,
                0x55,
                0x66,
                0x77,
                0x88,
                0x99,
                0xaa,
                0xbb,
                0xcc,
                0xdd,
                0xee,
                0xff,
                0x00,
                0x01,
                0x12,
                0x23,
                0x34,
                0x45,
                0x56,
                0x67,
                0x78,
                0x89,
                0x90,
                0x0a,
                0xab,
                0xbc,
                0xcd,
                0xde,
                0xef,
            )
        val out = MutableList(32) { 0xabu.toUByte() }
        bigEndianFromLimbs(limbs1, out.toMutableList())
        check(out == expected)
    }

    @kotlin.test.Test
    public fun testBigEndianFromLimbsFewerLimbs() {
        kotlin.test.assertFails(block = fun() {
            // One fewer limb.
            val limbs = listOf(0x89900aabbccddeefuL, 0x0112233445566778uL, 0x99aabbccddeeff00uL)
            val limbs1 = limbs.map({ From.from(it) })
            val out = MutableList(32) { 0xabu.toUByte() }
            bigEndianFromLimbs(limbs1, out.toMutableList())
        })
    }

    @kotlin.test.Test
    public fun testLimbsMinimalBits() {
        val ALL_ONES: LeakyLimb = ULong.MAX_VALUE
        val CASES: List<Pair<List<LeakyLimb>, Int>> =
            listOf(
                Pair(listOf(), 0),
                Pair(listOf(0uL), 0),
                Pair(listOf(ALL_ONES), LIMB_BITS),
                Pair(listOf(ALL_ONES, 0uL), LIMB_BITS),
                Pair(listOf(ALL_ONES, 1uL), LIMB_BITS + 1),
                Pair(listOf(0uL, 0uL), 0),
                Pair(listOf(1uL, 0uL), 1),
                Pair(listOf(0uL, 1uL), LIMB_BITS + 1),
                Pair(listOf(0uL, ALL_ONES), 2 * LIMB_BITS),
                Pair(listOf(ALL_ONES, ALL_ONES), 2 * LIMB_BITS),
                Pair(listOf(ALL_ONES, ALL_ONES shr 1), 2 * LIMB_BITS - 1),
                Pair(listOf(ALL_ONES, 0x40uL), LIMB_BITS + 7),
                Pair(listOf(ALL_ONES, 0x50uL), LIMB_BITS + 7),
                Pair(listOf(ALL_ONES, ALL_ONES shr 1), LIMB_BITS + (LIMB_BITS) - 1),
            )
        for ((limbs, bits) in CASES) {
            val limbs1 = fromIteratorFromIterVecT(ArrayDeque((ArrayDeque(limbs)).map({ LeakyWord.from(it) })))
            check(limbsMinimalBits(limbs1).asBits() == bits)
        }
    }
}

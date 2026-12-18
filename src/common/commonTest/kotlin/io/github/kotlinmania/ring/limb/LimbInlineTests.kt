// port-lint: tests limb.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.alloc.vec.fromIteratorFromIterVecT
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input

// Unsigned multi-precision integer arithmetic.
//
// Limbs ordered least-significant-limb to most-significant-limb. The bits
// limbs use the native endianness.

private val EVENS: List<List<LeakyLimb>> = listOf(listOf(), listOf(0uL), listOf(2uL), listOf(0uL, 0uL), listOf(2uL, 0uL), listOf(0uL, 1uL), listOf(0uL, 2uL), listOf(0uL, 3uL), listOf(0uL, 0uL, 0uL, 0uL, MAX))

private val ODDS: List<List<LeakyLimb>> = listOf(listOf(1uL), listOf(3uL), listOf(1uL, 0uL), listOf(3uL, 0uL), listOf(1uL, 1uL), listOf(1uL, 2uL), listOf(1uL, 3uL), listOf(1uL, 0uL, 0uL, 0uL, MAX))

// Equal
private val EQUAL: List<List<LeakyLimb>> = listOf(listOf(1uL), listOf(1uL, 0uL), listOf(1uL, 0uL, 0uL), listOf(1uL, 0uL, 0uL, 0uL, 0uL, 0uL, 0uL))

// Unequal
private val UNEQUAL: List<List<LeakyLimb>> =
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

private val TEST_CASES: List<Pair<List<UByte>, List<Limb>>> =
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

public val MAX: LeakyLimb
    get() = ULong.MAX_VALUE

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
        for (even in EVENS) {
            val even1 = fromIteratorFromIterVecT(ArrayDeque(even), PrimitiveLayouts.U64)
            check(
                run {
                    val matchVal = limbsRejectEvenLeakBit(even1.asSlice())
                    when {
                        matchVal is Result.Err && matchVal.errValue() == Unspecified() -> true
                        else -> false
                    }
                },
            )
        }
        for (odd in ODDS) {
            val odd1 = fromIteratorFromIterVecT(ArrayDeque(odd), PrimitiveLayouts.U64)
            check(
                run {
                    val matchVal1 = limbsRejectEvenLeakBit(odd1.asSlice())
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
            val zero1 = fromIteratorFromIterVecT(ArrayDeque(zero), PrimitiveLayouts.U64)
            check(leakInTest(limbsAreZero(zero1.asSlice())))
        }
        for (nonzero in NONZEROES) {
            val nonzero1 = fromIteratorFromIterVecT(ArrayDeque(nonzero), PrimitiveLayouts.U64)
            check(!leakInTest(limbsAreZero(nonzero1.asSlice())))
        }
    }

    @kotlin.test.Test
    public fun testLimbsEqualLimb() {
        for (a in EQUAL) {
            val a1 = fromIteratorFromIterVecT(ArrayDeque(a), PrimitiveLayouts.U64)
            check(
                run {
                    val matchVal = verifyLimbsEqual1LeakBit(a1.asSlice())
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
            val a3 = fromIteratorFromIterVecT(ArrayDeque(a2), PrimitiveLayouts.U64)
            check(
                run {
                    val matchVal1 = verifyLimbsEqual1LeakBit(a3.asSlice())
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
        val LIMBS: Usize = 4u.toUsize()
        run {
            // Empty input.
            val inp = Input.from(listOf())
            val result = (ULongArray(LIMBS.toIndex()) { 0uL }).toULongArray()
            check(
                run {
                    val subSlice1 = result.toMutableList()
                    try {
                        parseBigEndianAndPadConsttime(inp, subSlice1)
                    } finally {
                        for (subIdx1 in subSlice1.indices) result[subIdx1] = subSlice1[subIdx1]
                    }
                }.isErr(),
            )
        }
        // The input is longer than will fit in the given number of limbs.
        run {
            val inp1 = ubyteArrayOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte(), 4u.toUByte(), 5u.toUByte(), 6u.toUByte(), 7u.toUByte(), 8u.toUByte(), 9u.toUByte())
            val inp2 = Input.from(inp1.asList())
            val result1 = (ULongArray((8u.toUsize() / LIMB_BYTES).toIndex()) { 0uL }).toULongArray()
            check(
                run {
                    val subSlice1 = result1.toMutableList()
                    try {
                        parseBigEndianAndPadConsttime(inp2, subSlice1)
                    } finally {
                        for (subIdx1 in subSlice1.indices) result1[subIdx1] = subSlice1[subIdx1]
                    }
                }.isErr(),
            )
        }
        // Less than a full limb.
        run {
            val inp3 = ubyteArrayOf(0xfeu.toUByte())
            val inp4 = Input.from(inp3.asList())
            val result2 = (ULongArray(LIMBS.toIndex()) { 0uL }).toULongArray()
            check(
                (Result.Ok<Unit, Unspecified>(Unit)).rustEquals(
                    run {
                        val subSlice1 = result2.toMutableList()
                        try {
                            parseBigEndianAndPadConsttime(inp4, subSlice1)
                        } finally {
                            for (subIdx1 in subSlice1.indices) result2[subIdx1] = subSlice1[subIdx1]
                        }
                    },
                ),
            )
            check((ulongArrayOf(0xfeuL, 0uL, 0uL, 0uL)).contentEquals(result2))
        }
        // A whole limb for 32-bit, half a limb for 64-bit.
        run {
            val inp5 = ubyteArrayOf(0xbeu.toUByte(), 0xefu.toUByte(), 0xf0u.toUByte(), 0x0du.toUByte())
            val inp6 = Input.from(inp5.asList())
            val result3 = (ULongArray(LIMBS.toIndex()) { 0uL }).toULongArray()
            check(
                (Result.Ok<Unit, Unspecified>(Unit)).rustEquals(
                    run {
                        val subSlice1 = result3.toMutableList()
                        try {
                            parseBigEndianAndPadConsttime(inp6, subSlice1)
                        } finally {
                            for (subIdx1 in subSlice1.indices) result3[subIdx1] = subSlice1[subIdx1]
                        }
                    },
                ),
            )
            check((ulongArrayOf(0xbeeff00duL, 0uL, 0uL, 0uL)).contentEquals(result3))
        }
        for ((beBytes, limbs) in TEST_CASES) {
            val buf = ULongArray(2) { 0uL }
            run {
                val subSlice1 = buf.toMutableList()
                try {
                    parseBigEndianAndPadConsttime(Input.from(beBytes), subSlice1)
                } finally {
                    for (subIdx1 in subSlice1.indices) buf[subIdx1] = subSlice1[subIdx1]
                }
            }.unwrap()
            check(limbs == buf.asList())
        }
    }

    @kotlin.test.Test
    public fun testBigEndianFromLimbsSameLength() {
        val limbs = listOf(0x89900aabbccddeefuL, 0x0112233445566778uL, 0x99aabbccddeeff00uL, 0x1122334455667788uL)
        val limbs1 = limbs.toULongArray()
        val expected = ubyteArrayOf(0x11u.toUByte(), 0x22u.toUByte(), 0x33u.toUByte(), 0x44u.toUByte(), 0x55u.toUByte(), 0x66u.toUByte(), 0x77u.toUByte(), 0x88u.toUByte(), 0x99u.toUByte(), 0xaau.toUByte(), 0xbbu.toUByte(), 0xccu.toUByte(), 0xddu.toUByte(), 0xeeu.toUByte(), 0xffu.toUByte(), 0x00u.toUByte(), 0x01u.toUByte(), 0x12u.toUByte(), 0x23u.toUByte(), 0x34u.toUByte(), 0x45u.toUByte(), 0x56u.toUByte(), 0x67u.toUByte(), 0x78u.toUByte(), 0x89u.toUByte(), 0x90u.toUByte(), 0x0au.toUByte(), 0xabu.toUByte(), 0xbcu.toUByte(), 0xcdu.toUByte(), 0xdeu.toUByte(), 0xefu.toUByte())
        val out = UByteArray(32) { 0xabu.toUByte() }
        bigEndianFromLimbs(limbs1.asList(), out.chunksExactMut((out.size + 1).toUsize()).intoRemainder())
        check((out).contentEquals(expected))
    }

    @kotlin.test.Test
    public fun testBigEndianFromLimbsFewerLimbs() {
        kotlin.test.assertFails(block = fun() {
            // One fewer limb.
            val limbs = listOf(0x89900aabbccddeefuL, 0x0112233445566778uL, 0x99aabbccddeeff00uL)
            val limbs1 = limbs.toULongArray()
            val out = UByteArray(32) { 0xabu.toUByte() }
            bigEndianFromLimbs(limbs1.asList(), out.chunksExactMut((out.size + 1).toUsize()).intoRemainder())
        })
    }

    @kotlin.test.Test
    public fun testLimbsMinimalBits() {
        val ALL_ONES: LeakyLimb = ULong.MAX_VALUE
        val CASES: List<Pair<List<LeakyLimb>, Usize>> =
            listOf(
                Pair(listOf(), 0u.toUsize()),
                Pair(listOf(0uL), 0u.toUsize()),
                Pair(listOf(ALL_ONES), LIMB_BITS),
                Pair(listOf(ALL_ONES, 0uL), LIMB_BITS),
                Pair(listOf(ALL_ONES, 1uL), LIMB_BITS + 1u),
                Pair(listOf(0uL, 0uL), 0u.toUsize()),
                Pair(listOf(1uL, 0uL), 1u.toUsize()),
                Pair(listOf(0uL, 1uL), LIMB_BITS + 1u),
                Pair(listOf(0uL, ALL_ONES), 2u.toUsize() * LIMB_BITS),
                Pair(listOf(ALL_ONES, ALL_ONES), 2u.toUsize() * LIMB_BITS),
                Pair(listOf(ALL_ONES, ALL_ONES shr 1), 2u.toUsize() * LIMB_BITS - 1u),
                Pair(listOf(ALL_ONES, 0x40uL), LIMB_BITS + 7u),
                Pair(listOf(ALL_ONES, 0x50uL), LIMB_BITS + 7u),
                Pair(listOf(ALL_ONES, ALL_ONES shr 1), LIMB_BITS + (LIMB_BITS) - 1u),
            )
        for ((limbs, bits) in CASES) {
            val limbs1 = fromIteratorFromIterVecT(ArrayDeque(limbs), PrimitiveLayouts.U64)
            check(limbsMinimalBits(limbs1.asSlice()).asBits() == bits)
        }
    }
}

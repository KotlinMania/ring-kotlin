// port-lint: tests io/der.rs
package io.github.kotlinmania.ring.io.der

import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.raw.fromRef
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.untrusted.reader.Reader

// Building blocks for parsing DER-encoded ASN.1 structures.
//
// This module contains the foundational parts of an ASN.1 DER parser.

internal fun <R> withI(value: List<UByte>, f: (Reader) -> Result<R, Unspecified>): Result<R, Unspecified> = Input.from(value).readAll(Unspecified(), f)

public val ZERO_INTEGER: List<UByte> = listOf(0x02u.toUByte(), 0x01u.toUByte(), 0x00u.toUByte())

public val GOOD_POSITIVE_INTEGERS_SMALL: List<Pair<List<UByte>, UByte>> =
    listOf(
        Pair(listOf(0x02u.toUByte(), 0x01u.toUByte(), 0x01u.toUByte()), 0x01u.toUByte()),
        Pair(listOf(0x02u.toUByte(), 0x01u.toUByte(), 0x02u.toUByte()), 0x02u.toUByte()),
        Pair(listOf(0x02u.toUByte(), 0x01u.toUByte(), 0x7eu.toUByte()), 0x7eu.toUByte()),
        Pair(listOf(0x02u.toUByte(), 0x01u.toUByte(), 0x7fu.toUByte()), 0x7fu.toUByte()),
        Pair(listOf(0x02u.toUByte(), 0x02u.toUByte(), 0x00u.toUByte(), 0x80u.toUByte()), 0x80u.toUByte()),
        Pair(listOf(0x02u.toUByte(), 0x02u.toUByte(), 0x00u.toUByte(), 0x81u.toUByte()), 0x81u.toUByte()),
        Pair(listOf(0x02u.toUByte(), 0x02u.toUByte(), 0x00u.toUByte(), 0xfeu.toUByte()), 0xfeu.toUByte()),
        Pair(listOf(0x02u.toUByte(), 0x02u.toUByte(), 0x00u.toUByte(), 0xffu.toUByte()), 0xffu.toUByte()),
    )

public val GOOD_POSITIVE_INTEGERS_LARGE: List<Pair<List<UByte>, List<UByte>>> =
    listOf(
        Pair(listOf(0x02u.toUByte(), 0x02u.toUByte(), 0x01u.toUByte(), 0x00u.toUByte()), listOf(0x01u.toUByte(), 0x00u.toUByte())),
        Pair(listOf(0x02u.toUByte(), 0x02u.toUByte(), 0x02u.toUByte(), 0x01u.toUByte()), listOf(0x02u.toUByte(), 0x01u.toUByte())),
        Pair(listOf(0x02u.toUByte(), 0x02u.toUByte(), 0x7eu.toUByte(), 0xfeu.toUByte()), listOf(0x7eu.toUByte(), 0xfeu.toUByte())),
        Pair(listOf(0x02u.toUByte(), 0x02u.toUByte(), 0x7fu.toUByte(), 0xffu.toUByte()), listOf(0x7fu.toUByte(), 0xffu.toUByte())),
        Pair(listOf(0x02u.toUByte(), 0x03u.toUByte(), 0x00u.toUByte(), 0x80u.toUByte(), 0x00u.toUByte()), listOf(0x80u.toUByte(), 0x00u.toUByte())),
        Pair(listOf(0x02u.toUByte(), 0x03u.toUByte(), 0x00u.toUByte(), 0x81u.toUByte(), 0x01u.toUByte()), listOf(0x81u.toUByte(), 0x01u.toUByte())),
        Pair(listOf(0x02u.toUByte(), 0x03u.toUByte(), 0x00u.toUByte(), 0xfeu.toUByte(), 0xfeu.toUByte()), listOf(0xfeu.toUByte(), 0xfeu.toUByte())),
        Pair(listOf(0x02u.toUByte(), 0x03u.toUByte(), 0x00u.toUByte(), 0xffu.toUByte(), 0xffu.toUByte()), listOf(0xffu.toUByte(), 0xffu.toUByte())),
    )

public val BAD_NONNEGATIVE_INTEGERS: List<List<UByte>> =
    listOf(
        listOf(),
        listOf(0x02u.toUByte()),
        listOf(0x02u.toUByte(), 0x00u.toUByte()),
        listOf(0x02u.toUByte(), 0x00u.toUByte(), 0x01u.toUByte()),
        listOf(0x02u.toUByte(), 0x01u.toUByte()),
        listOf(0x02u.toUByte(), 0x01u.toUByte(), 0x00u.toUByte(), 0x01u.toUByte()),
        listOf(0x02u.toUByte(), 0x01u.toUByte(), 0x01u.toUByte(), 0x00u.toUByte()),
        listOf(0x02u.toUByte(), 0x02u.toUByte(), 0x01u.toUByte()),
        listOf(0x02u.toUByte(), 0x01u.toUByte(), 0x80u.toUByte()),
        listOf(0x02u.toUByte(), 0x01u.toUByte(), 0x81u.toUByte()),
        listOf(0x02u.toUByte(), 0x01u.toUByte(), 0xfeu.toUByte()),
        listOf(0x02u.toUByte(), 0x01u.toUByte(), 0xffu.toUByte()),
        listOf(0x02u.toUByte(), 0x02u.toUByte(), 0x00u.toUByte(), 0x00u.toUByte()),
        listOf(0x02u.toUByte(), 0x02u.toUByte(), 0x00u.toUByte(), 0x01u.toUByte()),
        listOf(0x02u.toUByte(), 0x02u.toUByte(), 0x00u.toUByte(), 0x02u.toUByte()),
        listOf(0x02u.toUByte(), 0x02u.toUByte(), 0x00u.toUByte(), 0x7eu.toUByte()),
        listOf(0x02u.toUByte(), 0x02u.toUByte(), 0x00u.toUByte(), 0x7fu.toUByte()),
    )

public class DerInlineTests {
    @kotlin.test.Test
    public fun testSmallNonnegativeInteger() {
        val zero = Pair(ZERO_INTEGER, 0x00)
        for ((testIn, testOut) in listOf(zero).chain(ArrayDeque(GOOD_POSITIVE_INTEGERS_SMALL))) {
            val result =
                withI(
                    testIn,
                    closure1@{ input: Reader ->
                        check(smallNonnegativeInteger(input) == testOut)
                        Result.Ok<Unit, Any?>(Unit)
                    },
                )
            check((result).rustEquals(Result.Ok<R, Unspecified>(Unit)))
        }
        for (testIn1 in ArrayDeque((ArrayDeque(BAD_NONNEGATIVE_INTEGERS)) + (GOOD_POSITIVE_INTEGERS_LARGE.map({ (input, _) -> input })))) {
            val result1 = withI(testIn1, ::smallNonnegativeInteger)
            check((result1).rustEquals(Result.Err<R, Unspecified>(Unspecified())))
        }
    }

    @kotlin.test.Test
    public fun testPositiveInteger() {
        for ((testIn, testOut) in GOOD_POSITIVE_INTEGERS_SMALL.map({ (testIn, testOut) -> Pair(testIn, fromRef(testOut)) }).chain(ArrayDeque(GOOD_POSITIVE_INTEGERS_LARGE))) {
            val result =
                withI(
                    testIn,
                    closure3@{ input: Reader ->
                        check(positiveInteger(input).bigEndianWithoutLeadingZero() == testOut)
                        Result.Ok<Unit, Any?>(Unit)
                    },
                )
            check((result).rustEquals(Result.Ok<R, Unspecified>(Unit)))
        }
        for (testIn1 in listOf(ZERO_INTEGER).chain(ArrayDeque(BAD_NONNEGATIVE_INTEGERS))) {
            val result1 = withI(testIn1, ::positiveInteger)
            check(
                when {
                    result1 is Result.Err && result1.errValue() == Unspecified() -> true
                    else -> false
                },
            )
        }
    }
}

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
        val zero = Pair(ZERO_INTEGER, 0x00u.toUByte())
        for ((testIn, testOut) in (listOf(zero) + ArrayDeque(GOOD_POSITIVE_INTEGERS_SMALL))) {
            val result =
                withI(
                    testIn,
                    closure1@{ input: Reader ->
                        check(
                            when (val tryResult = smallNonnegativeInteger(input)) {
                                is Result.Ok<*, *> -> tryResult.okValue()
                                is Result.Err<*, *> -> return@closure1 Result.Err<Unit, Unspecified>(tryResult.errValue())
                            } == testOut,
                        )
                        Result.Ok<Unit, Unspecified>(Unit)
                    },
                )
            check((result).rustEquals(Result.Ok<Unit, Unspecified>(Unit)))
        }
        for (testIn1 in ArrayDeque((ArrayDeque(BAD_NONNEGATIVE_INTEGERS)) + (GOOD_POSITIVE_INTEGERS_LARGE.map({ (input, _) -> input })))) {
            val result1 = withI(testIn1, ::smallNonnegativeInteger)
            check((result1).rustEquals(Result.Err<UByte, Unspecified>(Unspecified())))
        }
    }

    @kotlin.test.Test
    public fun testPositiveInteger() {
        for ((testIn, testOut) in (GOOD_POSITIVE_INTEGERS_SMALL.map({ (testIn, testOut) -> Pair(testIn, fromRef(testOut)) }) + ArrayDeque(GOOD_POSITIVE_INTEGERS_LARGE))) {
            val result =
                withI(
                    testIn,
                    closure3@{ input: Reader ->
                        check(
                            when (val tryResult = positiveInteger(input)) {
                                is Result.Ok<*, *> -> tryResult.okValue()
                                is Result.Err<*, *> -> return@closure3 Result.Err<Unit, Unspecified>(tryResult.errValue())
                            }.bigEndianWithoutLeadingZero() == testOut,
                        )
                        Result.Ok<Unit, Unspecified>(Unit)
                    },
                )
            check((result).rustEquals(Result.Ok<Unit, Unspecified>(Unit)))
        }
        for (testIn1 in (listOf(ZERO_INTEGER) + ArrayDeque(BAD_NONNEGATIVE_INTEGERS))) {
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

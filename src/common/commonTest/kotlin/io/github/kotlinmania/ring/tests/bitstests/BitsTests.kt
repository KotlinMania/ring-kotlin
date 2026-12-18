// port-lint: tests tests/bits_tests.rs
package io.github.kotlinmania.ring.tests.bitstests

import io.github.kotlinmania.ring.bits.asUsizeBytesRoundedUp
import io.github.kotlinmania.ring.bits.fromByteLenBitLengthULong
import io.github.kotlinmania.ring.bits.fromByteLenBitLengthUsize
import io.github.kotlinmania.ring.polyfill.u64FromUsize
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

public class BitsTestsTests {
    @kotlin.test.Test
    public fun testFromByteLenOverflow() {
        val USIZE_MAX_VALID_BYTES: Usize = Usize.MAX_VALUE / 8u
        val U64_MAX_VALID_BYTES: ULong = ULong.MAX_VALUE / 8uL
        // Maximum valid input for BitLength<Usize>.
        run {
            val matchVal = fromByteLenBitLengthUsize(USIZE_MAX_VALID_BYTES)
            when (matchVal) {
                is Result.Ok<*, *> -> {
                    val bits = matchVal.okValue()
                    check(bits.asUsizeBytesRoundedUp() == USIZE_MAX_VALID_BYTES)
                    check(bits.asBits() == Usize.MAX_VALUE and (0x7u.toUsize()).inv())
                }
                is Result.Err<*, *> -> {
                    error("unreachable")
                }
            }
        }
        // Minimum invalid Usize input for BitLength<Usize>.
        check(fromByteLenBitLengthUsize(USIZE_MAX_VALID_BYTES + 1u).isErr())
        // Minimum invalid Usize input for BitLength<u64> on 64-bit targets.
        run {
            val r = fromByteLenBitLengthULong(USIZE_MAX_VALID_BYTES + 1u)
            if (Usize.BITS == 64u) {
                check(r.isErr())
            } else {
                when (r) {
                    is Result.Ok<*, *> -> {
                        val bits1 = r.okValue()
                        check(bits1.asBits() == (u64FromUsize(USIZE_MAX_VALID_BYTES) + 1uL) * 8uL)
                    }
                    is Result.Err<*, *> -> {
                        error("unreachable")
                    }
                }
            }
        }
        // Maximum valid u64 input for BitLength<u64>.
        run {
            val matchVal1 = fromByteLenBitLengthULong(U64_MAX_VALID_BYTES)
            when (matchVal1) {
                is Result.Ok<*, *> -> {
                    val bits2 = matchVal1.okValue()
                    check(bits2.asBits() == ULong.MAX_VALUE and 0x7uL.inv())
                }
                is Result.Err<*, *> -> {
                    error("unreachable")
                }
            }
        }
        // Minimum invalid Usize input for BitLength<u64> on 64-bit targets.
        check(fromByteLenBitLengthULong(U64_MAX_VALID_BYTES + 1uL).isErr())
    }
}

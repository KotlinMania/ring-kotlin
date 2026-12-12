// port-lint: tests tests/bits_tests.rs
package io.github.kotlinmania.ring.tests.bitstests

import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.bits.asUsizeBytesRoundedUp
import io.github.kotlinmania.ring.polyfill.u64FromUsize
import io.github.kotlinmania.rustlang.core.result.Result

public class BitsTestsTests {
    @kotlin.test.Test
    public fun testFromByteLenOverflow() {
        val USIZE_MAX_VALID_BYTES: Int = (UInt.MAX_VALUE / 8u).toInt()
        val U64_MAX_VALID_BYTES: ULong = ULong.MAX_VALUE / 8uL
        // Maximum valid input for BitLength<Int>.
        run {
            val matchVal = BitLength.fromByteLen(USIZE_MAX_VALID_BYTES)
            when (matchVal) {
                is Result.Ok<*, *> -> {
                    val bits = matchVal.okValue()
                    check(bits.asUsizeBytesRoundedUp() == USIZE_MAX_VALID_BYTES)
                    check(bits.asBits() == Int.MAX_VALUE and 0x7.inv())
                }
                is Result.Err<*, *> -> {
                    error("unreachable")
                }
            }
        }
        // Minimum invalid Int input for BitLength<Int>.
        check(BitLength.fromByteLen(USIZE_MAX_VALID_BYTES + 1).isErr())
        // Minimum invalid Int input for BitLength<u64> on 64-bit targets.
        run {
            val r = BitLength.fromByteLen(USIZE_MAX_VALID_BYTES + 1)
            if (true) {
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
            val matchVal1 = BitLength.fromByteLen(U64_MAX_VALID_BYTES)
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
        // Minimum invalid Int input for BitLength<u64> on 64-bit targets.
        check(BitLength.fromByteLen(U64_MAX_VALID_BYTES + 1uL).isErr())
    }
}

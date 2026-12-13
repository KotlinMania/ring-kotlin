@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.bb

import io.github.kotlinmania.ring.bb.boolmask.BoolMask
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.rand.SystemRandom
import io.github.kotlinmania.ring.rand.asMutBytes
import io.github.kotlinmania.ring.rand.generate
import io.github.kotlinmania.rustlang.core.result.Result

// Building blocks.

internal fun leakInTest(a: BoolMask): Boolean = a.leak()

public class BbInlineTests {
    @kotlin.test.Test
    public fun testConstantTime(): Result<Unit, Unspecified> {
        fun bsslConstantTimeTestMain(): io.github.kotlinmania.ring.bssl.Result = testConstantTimeExternBsslConstantTimeTestMain()
        return Result.from(bsslConstantTimeTestMain())
    }

    @kotlin.test.Test
    public fun constantTimeConditionalMemcpy(): Result<Unit, Unspecified> {
        val rng = SystemRandom.new()
        for (unused in 0 until 100) {
            fun bsslConstantTimeTestConditionalMemcpy(dst: UByteArray, src: UByteArray, b: BoolMask) = constantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dst, src, b)
            val out =
                when (val tryResult = generate<UByteArray>(rng, { wArg0 -> wArg0.asMutBytes() }, { UByteArray.zero() })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
                }.expose()
            val input =
                when (val tryResult = generate<UByteArray>(rng, { wArg0 -> wArg0.asMutBytes() }, { UByteArray.zero() })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
                }.expose()
            // Mask to 16 bits to make zero more likely than it would otherwise be.
            val b =
                (
                    when (val tryResult = generate<UByteArray>(rng, { wArg0 -> wArg0.asMutBytes() }, { UByteArray.zero() })) {
                        is Result.Ok<*, *> -> tryResult.okValue()
                        is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
                    }.expose()[0] and 0x0f
                ) == 0
            val refIn = input
            val refOut =
                if (b) {
                    input
                } else {
                    out
                }
            bsslConstantTimeTestConditionalMemcpy(
                out,
                input,
                if (b) {
                    BoolMask.TRUE
                } else {
                    BoolMask.FALSE
                },
            )
            check(refIn == input)
            check(refOut == out)
        }
        return Result.Ok<Unit, Unspecified>(Unit)
    }

    @kotlin.test.Test
    public fun constantTimeConditionalMemxor(): Result<Unit, Unspecified> {
        val rng = SystemRandom.new()
        for (unused in 0 until 256) {
            fun bsslConstantTimeTestConditionalMemxor(dst: UByteArray, src: UByteArray, b: BoolMask) = constantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dst, src, b)
            val out =
                when (val tryResult = generate<UByteArray>(rng, { wArg0 -> wArg0.asMutBytes() }, { UByteArray.zero() })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
                }.expose()
            val input =
                when (val tryResult = generate<UByteArray>(rng, { wArg0 -> wArg0.asMutBytes() }, { UByteArray.zero() })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
                }.expose()
            // Mask to 16 bits to make zero more likely than it would otherwise be.
            val b =
                (
                    when (val tryResult = generate<UByteArray>(rng, { wArg0 -> wArg0.asMutBytes() }, { UByteArray.zero() })) {
                        is Result.Ok<*, *> -> tryResult.okValue()
                        is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
                    }.expose()[0] and 0x0f
                ) != 0
            val refIn = input
            val refOut = out
            if (b) {
                xorAssignAtStart(refOut, refIn)
            }
            run {
                bsslConstantTimeTestConditionalMemxor(
                    out,
                    input,
                    if (b) {
                        BoolMask.TRUE
                    } else {
                        BoolMask.FALSE
                    },
                )
            }
            check(refIn == input)
            check(refOut == out)
        }
        return Result.Ok<Unit, Unspecified>(Unit)
    }

    @kotlin.test.Test
    public fun testBoolMaskBitwiseAndIsLogicalAnd() {
        check(leakInTest(BoolMask.TRUE and BoolMask.TRUE))
        check(!leakInTest(BoolMask.TRUE and BoolMask.FALSE))
        check(!leakInTest(BoolMask.FALSE and BoolMask.TRUE))
        check(!leakInTest(BoolMask.FALSE and BoolMask.FALSE))
    }
}

internal expect fun testConstantTimeExternBsslConstantTimeTestMain(): io.github.kotlinmania.ring.bssl.Result

internal expect fun constantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dst: UByteArray, src: UByteArray, b: BoolMask)

internal expect fun constantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dst: UByteArray, src: UByteArray, b: BoolMask)

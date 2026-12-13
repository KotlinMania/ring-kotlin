// port-lint: tests arithmetic/bigint.rs
package io.github.kotlinmania.ring.arithmetic.bigint

import io.github.kotlinmania.ring.arithmetic.LimbSliceError
import io.github.kotlinmania.ring.arithmetic.bigint.boxedlimbs.BoxedLimbs
import io.github.kotlinmania.ring.arithmetic.bigint.modulus.Modulus
import io.github.kotlinmania.ring.arithmetic.bigint.modulus.OwnedModulus
import io.github.kotlinmania.ring.arithmetic.bigint.modulusvalue.OwnedModulusValue
import io.github.kotlinmania.ring.arithmetic.bigint.privateexponent.PrivateExponent
import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.limb.LIMB_BITS
import io.github.kotlinmania.ring.limb.parseBigEndianAndPadConsttime
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.ring.testutil.testVectorFile
import io.github.kotlinmania.rustlang.core.marker.PhantomData
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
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

// Type-level representation of an arbitrary modulus.
public open class M : PublicModulus {
    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<M> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "M",
                    fields = emptyList(),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    M()
                },
                { addr, value ->
                },
            )

        public fun typeLayout(): StructTypeLayout<M> = TYPE_LAYOUT
    }
}

internal fun <M> consumeElem(testCase: TestCase, name: String, m: Modulus<M>): Elem<M, Unencoded> {
    val value = testCase.consumeBytes(name)
    return Elem.fromBeBytesPadded(Input.from(value.asSlice()), m).unwrap()
}

internal fun <M> consumeElemUnchecked(testCase: TestCase, name: String, numLimbs: Int): Elem<M, Unencoded> {
    val bytes = testCase.consumeBytes(name)
    var limbs = BoxedLimbs.zero<M>(numLimbs)
    parseBigEndianAndPadConsttime(Input.from(bytes.asSlice()), limbs.deref()).unwrap()
    return Elem(limbs = limbs, encoding = PhantomData())
}

internal fun <M> consumeModulus(testCase: TestCase, name: String): OwnedModulus<M> {
    val value = testCase.consumeBytes(name)
    return OwnedModulus.from(OwnedModulusValue.fromBeBytes<M>(Input.from(value.asSlice())).unwrap())
}

internal fun <M, E> assertElemEq(a: Elem<M, E>, b: Elem<M, E>) {
    if (elemVerifyEqualConsttime(a, b).isErr()) {
        error("${a.limbs} != ${b.limbs}")
    }
}

internal fun <M> intoEncoded(out: Storage<M>, a: Elem<M, Unencoded>, m: Modulus<M>): Elem<M, R> {
    val oneRR = One.newRR(out, m)
    return elemMul(oneRR.asRef(), a, m)
}

public class BigintInlineTests {
    @kotlin.test.Test
    public fun testElemExpConsttime() {
        val cpuFeatures = features()
        run(testVectorFile("../../crypto/fipsmodule/bn/test/mod_exp_tests.txt"), { section: String, testCase: TestCase ->
            check(section == "")
            val m = consumeModulus<M>(testCase, "M")
            val m1 = m.modulus(cpuFeatures)
            val expectedResult = consumeElem(testCase, "ModExp", m1)
            val base = consumeElem(testCase, "A", m1)
            val e =
                run {
                    val bytes = testCase.consumeBytes("E")
                    PrivateExponent.fromBeBytesForTestOnly(Input.from(bytes.asSlice()), m1).expect("valid exponent")
                }
            val oneRR = One.newRR(m1.allocZero(), m1)
            val oneRRR = One.newRRR(oneRR, m1)
            open class N
            val otherModulusLenBits = m1.lenBits()
            val base1: Elem<N, Unencoded> =
                run {
                    var limbs = BoxedLimbs.zero(base.limbs.deref().len() * 2)
                    run {
                        val dstTmp1 = limbs
                        val srcTmp1 = base.limbs
                        for (idxTmp1 in srcTmp1.indices) dstTmp1[idxTmp1] = srcTmp1[idxTmp1]
                    }
                    Elem(limbs = limbs, encoding = PhantomData())
                }
            val tooBig = m1.limbs().size > ELEM_EXP_CONSTTIME_MAX_MODULUS_LIMBS
            val actualResult1 =
                if (!tooBig) {
                    elemExpConsttime(m1.allocZero(), base1, oneRRR, e, m1, otherModulusLenBits)
                } else {
                    val actualResult = elemExpConsttime(m1.allocZero(), base1, oneRRR, e, m1, otherModulusLenBits)
                    check(actualResult.isErr())
                    elemExpConsttimeInner(m1.allocZero(), base1, oneRRR, e, m1, otherModulusLenBits, (4096 / LIMB_BITS) * STORAGE_ENTRIES)
                }
            when {
                actualResult1 is Result.Ok -> {
                    val r = actualResult1.okValue()
                    assertElemEq(r, expectedResult)
                }
                actualResult1 is Result.Err && actualResult1.errValue() is LimbSliceError.LenMismatch -> error("panic")
                actualResult1 is Result.Err && actualResult1.errValue() is LimbSliceError.TooLong -> error("panic")
                actualResult1 is Result.Err && actualResult1.errValue() is LimbSliceError.TooShort -> error("panic")
                else -> error("unreachable")
            }
            Result.Ok<Unit, Unspecified>(Unit)
        })
    }

    // Note: fn testElemExpVartime() using
    // "src/rsa/bigintElemExpVartimeTests.txt". See that file for details.
    // In the meantime, the function is tested indirectly via the RSA
    // verification and signing tests.
    @kotlin.test.Test
    public fun testElemMul() {
        val cpuFeatures = features()
        run(testVectorFile("../../crypto/fipsmodule/bn/test/mod_mul_tests.txt"), { section: String, testCase: TestCase ->
            check(section == "")
            val m = consumeModulus<M>(testCase, "M")
            val m1 = m.modulus(cpuFeatures)
            val expectedResult = consumeElem(testCase, "ModMul", m1)
            val a = consumeElem(testCase, "A", m1)
            val b = consumeElem(testCase, "B", m1)
            val b1 = intoEncoded(m1.allocZero(), b, m1)
            val a1 = intoEncoded(m1.allocZero(), a, m1)
            val actualResult = elemMul(a1, b1, m1)
            val actualResult1 = actualResult.intoUnencoded(m1)
            assertElemEq(actualResult1, expectedResult)
            Result.Ok<Unit, Unspecified>(Unit)
        })
    }

    @kotlin.test.Test
    public fun testElemSquared() {
        val cpuFeatures = features()
        run(testVectorFile("bigint_elem_squared_tests.txt"), { section: String, testCase: TestCase ->
            check(section == "")
            val m = consumeModulus<M>(testCase, "M")
            val m1 = m.modulus(cpuFeatures)
            val expectedResult = consumeElem(testCase, "ModSquare", m1)
            val a = consumeElem(testCase, "A", m1)
            val a1 = intoEncoded(m1.allocZero(), a, m1)
            val actualResult = elemSquared(a1, m1)
            val actualResult1 = actualResult.intoUnencoded(m1)
            assertElemEq(actualResult1, expectedResult)
            Result.Ok<Unit, Unspecified>(Unit)
        })
    }

    @kotlin.test.Test
    public fun testElemReduced() {
        val cpuFeatures = features()
        run(testVectorFile("bigint_elem_reduced_tests.txt"), { section: String, testCase: TestCase ->
            check(section == "")
            open class M
            val m = consumeModulus<M>(testCase, "M")
            val m1 = m.modulus(cpuFeatures)
            val expectedResult = consumeElem(testCase, "R", m1)
            val a = consumeElemUnchecked<M>(testCase, "A", expectedResult.limbs.deref().len() * 2)
            val otherModulusLenBits = m.lenBits()
            val actualResult = elemReduced(m1.allocZero(), a, m1, otherModulusLenBits)
            val oneRR = One.newRR(m1.allocZero(), m1)
            val actualResult1 = elemMul(oneRR.asRef(), actualResult, m1)
            assertElemEq(actualResult1, expectedResult)
            Result.Ok<Unit, Unspecified>(Unit)
        })
    }

    @kotlin.test.Test
    public fun testElemReducedOnce() {
        val cpuFeatures = features()
        run(testVectorFile("bigint_elem_reduced_once_tests.txt"), { section: String, testCase: TestCase ->
            check(section == "")
            open class M
            open class O
            val m = consumeModulus<M>(testCase, "m")
            val m1 = m.modulus(cpuFeatures)
            val a = consumeElemUnchecked<O>(testCase, "a", m1.limbs().size)
            val expectedResult = consumeElem<M>(testCase, "r", m1)
            val otherModulusLenBits = m1.lenBits()
            val actualResult = elemReducedOnce(m1.allocZero(), a, m1, otherModulusLenBits)
            assertElemEq(actualResult, expectedResult)
            Result.Ok<Unit, Unspecified>(Unit)
        })
    }
}

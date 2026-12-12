// port-lint: tests ec/suite_b/ops.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops

import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.ec.curve25519.ops.Encoding
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.NumLimbs
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.GENERATOR
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.PRIVATE_KEY_OPS
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.PRIVATE_SCALAR_OPS
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.PUBLIC_KEY_OPS
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.PUBLIC_SCALAR_OPS
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.SCALAR_OPS
import io.github.kotlinmania.ring.ec.suiteb.ops.p384.COMMON_OPS
import io.github.kotlinmania.ring.ec.suiteb.privatekey.bigEndianAffineFromJacobian
import io.github.kotlinmania.ring.ec.suiteb.publickey.parseUncompressedPoint
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.limb.AllowZero
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.testutil.File
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.fromHex
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.ring.testutil.testVectorFile
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.marker.PhantomData
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.asMutPtr
import io.github.kotlinmania.rustlang.core.mem.asPtr
import io.github.kotlinmania.rustlang.core.mem.get
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.splitAtMut
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.slice.splitAtMut
import io.github.kotlinmania.rustlang.core.str.len
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

public fun interface FnCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr, b: ConstPtr)
}

public fun interface FnCallback1 {
    public operator fun invoke(r: MutPtr, a: ConstPtr)
}

public fun interface FnCallback2 {
    public operator fun invoke(r: MutPtr, a: ConstPtr, rep: LeakyWord)
}

public val ZERO_SCALAR: Scalar = Scalar(limbs = List((NumLimbs.MAX).toInt()) { 0 }, m = PhantomData(), encoding = PhantomData())

internal interface Convert<E : Encoding> {
    public fun convert(q: Modulus<Q>): Elem<E>
}

internal fun Elem<R>.convert(q: Modulus<Q>): Elem<R> = this

internal fun Elem<R>.convertUnencoded(q: Modulus<Q>): Elem<Unencoded> = q.elemUnencoded(this)

internal fun qMinusNPlusNEquals0Test(ops: PublicScalarOps) {
    val cops = ops.scalarOps.common
    val q = cops.elemModulus(features())
    val x = Elem.from(ops.qMinusN)
    q.addAssign(x, Elem.from(cops.n))
    check(q.isZero(x))
}

internal fun elemAddTest(ops: PublicScalarOps, testFile: File) {
    val cops = ops.publicKeyOps.common
    val q = cops.elemModulus(features())
    run(testFile, { section: String, testCase: TestCase ->
        check(section == "")
        val a = consumeElem(q, testCase, "a")
        val b = consumeElem(q, testCase, "b")
        val expectedSum = consumeElem(q, testCase, "r")
        var actualSum = a
        q.addAssign(actualSum, b)
        assertLimbsAreEqual(cops, actualSum.limbs, expectedSum.limbs)
        var actualSum1 = b
        q.addAssign(actualSum1, a)
        assertLimbsAreEqual(cops, actualSum1.limbs, expectedSum.limbs)
        RustResult.Ok<Unit, Unspecified>(Unit)
    })
}

internal fun elemSubTest(ops: CommonOps, elemSub: FnCallback, testFile: File) {
    val q = ops.elemModulus(features())
    run(testFile, { section: String, testCase: TestCase ->
        check(section == "")
        val a = consumeElem(q, testCase, "a")
        val b = consumeElem(q, testCase, "b")
        val r = consumeElem(q, testCase, "r")
        var actualDifference = Elem.zero<R>()
        run {
            elemSub(actualDifference.limbs.asMutPtr(), r.limbs.asPtr(), b.limbs.asPtr())
        }
        assertLimbsAreEqual(ops, actualDifference.limbs, a.limbs)
        var actualDifference1 = Elem.zero<R>()
        run {
            elemSub(actualDifference1.limbs.asMutPtr(), r.limbs.asPtr(), a.limbs.asPtr())
        }
        assertLimbsAreEqual(ops, actualDifference1.limbs, b.limbs)
        RustResult.Ok<Unit, Unspecified>(Unit)
    })
}

internal fun elemDivBy2Test(ops: CommonOps, elemDivBy2: FnCallback1, testFile: File) {
    val q = ops.elemModulus(features())
    run(testFile, { section: String, testCase: TestCase ->
        check(section == "")
        val a = consumeElem(q, testCase, "a")
        val r = consumeElem(q, testCase, "r")
        var actualResult = Elem.zero<R>()
        run {
            elemDivBy2(actualResult.limbs.asMutPtr(), a.limbs.asPtr())
        }
        assertLimbsAreEqual(ops, actualResult.limbs, r.limbs)
        RustResult.Ok<Unit, Unspecified>(Unit)
    })
}

internal fun elemNegTest(ops: CommonOps, elemNeg: FnCallback1, testFile: File) {
    val q = ops.elemModulus(features())
    run(testFile, { section: String, testCase: TestCase ->
        check(section == "")
        val a = consumeElem(q, testCase, "a")
        val b = consumeElem(q, testCase, "b")
        run {
            val actualResult = Elem.zero<R>()
            run {
                elemNeg(actualResult.limbs.asMutPtr(), a.limbs.asPtr())
            }
            assertLimbsAreEqual(ops, actualResult.limbs, b.limbs)
        }
        run {
            val actualResult1 = Elem.zero<R>()
            run {
                elemNeg(actualResult1.limbs.asMutPtr(), b.limbs.asPtr())
            }
            assertLimbsAreEqual(ops, actualResult1.limbs, a.limbs)
        }
        RustResult.Ok<Unit, Unspecified>(Unit)
    })
}

internal fun elemMulTest(ops: CommonOps, testFile: File) {
    val q = ops.elemModulus(features())
    run(testFile, { section: String, testCase: TestCase ->
        check(section == "")
        var a = consumeElem(q, testCase, "a")
        val b = consumeElem(q, testCase, "b")
        val r = consumeElem(q, testCase, "r")
        q.elemMul(a, b)
        assertLimbsAreEqual(ops, a.limbs, r.limbs)
        RustResult.Ok<Unit, Unspecified>(Unit)
    })
}

internal fun scalarMulTest(ops: ScalarOps, testFile: File) {
    val cpu = features()
    val cops = ops.common
    val n = cops.scalarModulus(cpu)
    run(testFile, { section: String, testCase: TestCase ->
        check(section == "")
        val a = consumeScalar(n, testCase, "a")
        val b = consumeScalarMont(n, testCase, "b")
        val expectedResult = consumeScalar(n, testCase, "r")
        val actualResult = ops.scalarProduct(a, b, cpu)
        assertLimbsAreEqual(cops, actualResult.limbs, expectedResult.limbs)
        RustResult.Ok<Unit, Unspecified>(Unit)
    })
}

// Note: There's no `p384ScalarSquareTest()` because there's no dedicated
// `p384ScalarSqrRepMont()`.
internal fun scalarSquareTest(ops: ScalarOps, sqrRep: FnCallback2, testFile: File) {
    val cpu = features()
    val cops = ops.common
    val n = cops.scalarModulus(cpu)
    run(testFile, { section: String, testCase: TestCase ->
        check(section == "")
        val cpu1 = features()
        val a = consumeScalar(n, testCase, "a")
        val expectedResult = consumeScalar(n, testCase, "r")
        run {
            val actualResult: Scalar<R> = Scalar(limbs = List((NumLimbs.MAX).toInt()) { 0 }, m = PhantomData(), encoding = PhantomData())
            run {
                sqrRep(actualResult.limbs.asMutPtr(), a.limbs.asPtr(), 1uL)
            }
            assertLimbsAreEqual(cops, actualResult.limbs, expectedResult.limbs)
        }
        run {
            val actualResult1 = ops.scalarProduct(a, a, cpu1)
            assertLimbsAreEqual(cops, actualResult1.limbs, expectedResult.limbs)
        }
        RustResult.Ok<Unit, Unspecified>(Unit)
    })
}

internal fun pointSumTest(ops: PrivateKeyOps, testFile: File) {
    val cpu = features()
    run(testFile, { section: String, testCase: TestCase ->
        check(section == "")
        val a = consumeJacobianPoint(ops, testCase, "a")
        val b = consumeJacobianPoint(ops, testCase, "b")
        val rExpected: TestPoint<R> = consumePoint(ops, testCase, "r")
        val rActual = ops.pointSum(a, b, cpu)
        assertPointActualEqualsExpected(ops, rActual, rExpected)
        RustResult.Ok<Unit, Unspecified>(Unit)
    })
}

// Note: There is no `nistz384PointAddAffine()`.
internal fun pointSumMixedTest(ops: PrivateKeyOps, pointAddAffine: FnCallback, testFile: File) {
    run(testFile, { section: String, testCase: TestCase ->
        check(section == "")
        val a = consumeJacobianPoint(ops, testCase, "a")
        val b = consumeAffinePoint(ops, testCase, "b")
        val rExpected: TestPoint<R> = consumePoint(ops, testCase, "r")
        var rActual = Point.newAtInfinity()
        run {
            pointAddAffine(rActual.xyz.asMutPtr(), a.xyz.asPtr(), b.xy.asPtr())
        }
        assertPointActualEqualsExpected(ops, rActual, rExpected)
        RustResult.Ok<Unit, Unspecified>(Unit)
    })
}

internal fun pointDoubleTest(ops: PrivateKeyOps, pointDouble: FnCallback1, testFile: File) {
    run(testFile, { section: String, testCase: TestCase ->
        check(section == "")
        val a = consumeJacobianPoint(ops, testCase, "a")
        val rExpected: TestPoint<R> = consumePoint(ops, testCase, "r")
        var rActual = Point.newAtInfinity()
        run {
            pointDouble(rActual.xyz.asMutPtr(), a.xyz.asPtr())
        }
        assertPointActualEqualsExpected(ops, rActual, rExpected)
        RustResult.Ok<Unit, Unspecified>(Unit)
    })
}

internal fun pointMulSerializedTest(privOps: PrivateKeyOps, pubOps: PublicKeyOps, testFile: File) {
    val cpu = features()
    val cops = pubOps.common
    val q = cops.elemModulus(cpu)
    val n = cops.scalarModulus(cpu)
    run(testFile, { section: String, testCase: TestCase ->
        check(section == "")
        val pScalar = consumeScalar(n, testCase, "p_scalar")
        val p = testCase.consumeBytes("p")
        val p1 = parseUncompressedPoint(pubOps, q, Input.from(p.asSlice())).expect("valid point")
        val expectedResult = testCase.consumeBytes("r")
        val product = privOps.pointMul(pScalar, p1, features())
        val actualResult = Vec.fromElem(4u.toUByte(), 1 + (2 * cops.len()), PrimitiveLayouts.U8)
        run {
            val (x, y) = ((actualResult).asSlice().subList(1, (actualResult).len())).splitAtMut(cops.len())
            bigEndianAffineFromJacobian(privOps, q, x, y, product).expect("successful encoding")
        }
        check(expectedResult == actualResult)
        RustResult.Ok<Unit, Unspecified>(Unit)
    })
}

public fun pointMulBaseTests(ops: PrivateKeyOps, f: (Scalar, Features) -> Point, testFile: File) {
    val cpu = features()
    val n = ops.common.scalarModulus(cpu)
    run(testFile, { section: String, testCase: TestCase ->
        check(section == "")
        val gScalar = consumeScalar(n, testCase, "g_scalar")
        val expectedResult: TestPoint<Unencoded> = consumePoint(ops, testCase, "r")
        val actualResult = f(gScalar, cpu)
        assertPointActualEqualsExpected(ops, actualResult, expectedResult)
        RustResult.Ok<Unit, Unspecified>(Unit)
    })
}

internal fun <E : Encoding> assertPointActualEqualsExpected(ops: PrivateKeyOps, actualPoint: Point, expectedPoint: TestPoint<E>) {
    val cpu = features()
    val cops = ops.common
    val q = cops.elemModulus(cpu)
    val actualX = q.pointX(actualPoint)
    val actualY = q.pointY(actualPoint)
    val actualZ = q.pointZ(actualPoint)
    when (expectedPoint) {
        is TestPoint.Infinity -> {
            val zero = Elem.zero()
            assertElemsAreEqual(q, actualZ, zero)
        }
        is TestPoint.Affine -> {
            val (expectedX, expectedY) = expectedPoint
            val zzInv = ops.elemInverseSquared(q, actualZ)
            val xAff = q.elemProduct(actualX, zzInv)
            val yAff =
                run {
                    val zzzzInv = q.elemSquared(zzInv)
                    val zzzInv = q.elemProduct(actualZ, zzzzInv)
                    q.elemProduct(actualY, zzzInv)
                }
            val xAff1 = xAff.convert(q)
            val yAff1 = yAff.convert(q)
            assertElemsAreEqual(q, xAff1, expectedX)
            assertElemsAreEqual(q, yAff1, expectedY)
        }
    }
}

internal fun consumeJacobianPoint(ops: PrivateKeyOps, testCase: TestCase, name: String): Point {
    val q = ops.common.elemModulus(features())
    val input = testCase.consumeString(name)
    val elems = Vec.from(input.split(", ").toList(), NativeHandleTypeLayout<String>())
    check(elems.len() == 3)
    val p = Point.newAtInfinity()
    consumePointElem(q, p.xyz, elems.asSlice(), 0)
    consumePointElem(q, p.xyz, elems.asSlice(), 1)
    consumePointElem(q, p.xyz, elems.asSlice(), 2)
    return p
}

public open class AffinePoint(
    public var xy: ULongArray,
) {
    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<AffinePoint> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "AffinePoint",
                    fields =
                        listOf(
                            FieldSpec("xy", ((2 * NumLimbs.MAX).toLong() * (PrimitiveLayouts.U64).strideBytes), 8L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    AffinePoint(
                        (PrimitiveArrayLayouts.uLongArray((2 * NumLimbs.MAX).toInt())).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uLongArray((2 * NumLimbs.MAX).toInt())).writeNative(addr, value.xy)
                },
            )

        public fun typeLayout(): StructTypeLayout<AffinePoint> = TYPE_LAYOUT
    }
}

internal fun consumeAffinePoint(ops: PrivateKeyOps, testCase: TestCase, name: String): AffinePoint {
    val q = ops.common.elemModulus(features())
    val input = testCase.consumeString(name)
    val elems = Vec.from(input.split(", ").toList(), NativeHandleTypeLayout<String>())
    check(elems.len() == 2)
    val p = AffinePoint(xy = ULongArray((2 * NumLimbs.MAX).toInt()) { 0uL })
    consumePointElem(q, p.xy, elems.asSlice(), 0)
    consumePointElem(q, p.xy, elems.asSlice(), 1)
    return p
}

internal fun consumePointElem(q: Modulus<Q>, limbsOut: MutableList<Limb>, elems: List<String>, i: Int) {
    val numLimbs = q.numLimbs.into()
    val bytes = fromHex(elems[i]).unwrap()
    val bytes1 = Input.from(bytes.asSlice())
    val r: Elem<Unencoded> = elemParseBigEndianFixedConsttime(q, bytes1).unwrap()
    // Note: “Transmute” this to `Elem<R>` limbs.
    run {
        val dstTmp0 = limbsOut
        val srcTmp0 = r.limbs[0 until numLimbs]
        for (idxTmp0 in srcTmp0.indices) dstTmp0[((i * numLimbs)) + idxTmp0] = srcTmp0[idxTmp0]
    }
}

public sealed class TestPoint<E : Encoding> {
    public class Infinity<E : Encoding> : TestPoint<E>()
    public class Affine<E : Encoding> internal constructor(
        field0CtorArg: Elem<E>,
        field1CtorArg: Elem<E>,
    ) : TestPoint<E>() {
        public var field0: Elem<E> = field0CtorArg
            internal set
        public var field1: Elem<E> = field1CtorArg
            internal set

        public operator fun component1(): Elem<E> = this.field0

        public operator fun component2(): Elem<E> = this.field1

        public fun copy(field0: Elem<E> = this.field0, field1: Elem<E> = this.field1): Affine<E> = Affine<E>(field0CtorArg = field0, field1CtorArg = field1)

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Affine<*>) return false
            if (this.field0 != other.field0) return false
            if (this.field1 != other.field1) return false
            return true
        }

        override fun hashCode(): Int {
            var result = this.field0.hashCode()
            result = 31 * result + this.field1.hashCode()
            return result
        }

        public companion object {
            public operator fun <E : Encoding> invoke(
                field0: Elem<E>,
                field1: Elem<E>,
            ): Affine<E> =
                Affine<E>(
                    field0CtorArg = field0,
                    field1CtorArg = field1,
                )
        }
    }
}

internal fun <E : Encoding> consumePoint(ops: PrivateKeyOps, testCase: TestCase, name: String): TestPoint<E> {
    fun <E : Encoding> consumePointElem(q: Modulus<Q>, elems: List<String>, i: Int): Elem<E> {
        val bytes = fromHex(elems[i]).unwrap()
        val bytes1 = Input.from(bytes.asSlice())
        val unencoded: Elem<Unencoded> = elemParseBigEndianFixedConsttime(q, bytes1).unwrap()
        // Note: “Transmute” this to `Elem<R>` limbs.
        return Elem(limbs = unencoded.limbs, m = PhantomData(), encoding = PhantomData())
    }
    val q = ops.common.elemModulus(features())
    val input = testCase.consumeString(name)
    if (input == "inf") {
        return TestPoint.Infinity()
    }
    val elems = Vec.from(input.split(", ").toList(), NativeHandleTypeLayout<String>())
    check(elems.len() == 2)
    val x = consumePointElem(q, elems.asSlice(), 0)
    val y = consumePointElem(q, elems.asSlice(), 1)
    return TestPoint.Affine(x, y)
}

internal fun <E : Encoding> assertElemsAreEqual(q: Modulus<Q>, a: Elem<E>, b: Elem<E>) {
    assertLimbsAreEqual(q.cops, a.limbs, b.limbs)
}

internal fun assertLimbsAreEqual(ops: CommonOps, actual: ULongArray, expected: ULongArray) {
    val numLimbs = ops.numLimbs.into()
    if (!((actual).sliceArray(0 until numLimbs)).contentEquals(((expected).sliceArray(0 until numLimbs)))) {
        val actualS = RustAllocString.new()
        val expectedS = RustAllocString.new()
        for (j in 0 until numLimbs) {
            val formatted = RustAllocString.from("${actual[numLimbs - j - 1]}")
            actualS.pushStr(formatted.asStr())
            val formatted1 = RustAllocString.from("${expected[numLimbs - j - 1]}")
            expectedS.pushStr(formatted1.asStr())
        }
        error("Actual != Expected,\nActual = $actualS, Expected = $expectedS")
    }
}

internal fun consumeElem(q: Modulus<Q>, testCase: TestCase, name: String): Elem<R> {
    val unpaddedBytes = testCase.consumeBytes(name)
    val bytes = Vec.fromElem(0, q.bytesLen() - unpaddedBytes.len())
    bytes.extend(unpaddedBytes)
    val bytes1 = Input.from(bytes.asSlice())
    val r: Elem<Unencoded> = elemParseBigEndianFixedConsttime(q, bytes1).unwrap()
    // Note: “Transmute” this to an `Elem<R>`.
    return Elem(limbs = r.limbs, m = PhantomData(), encoding = PhantomData())
}

internal fun consumeScalar(n: Modulus<N>, testCase: TestCase, name: String): Scalar {
    val bytes = testCase.consumeBytes(name)
    val bytes1 = Input.from(bytes.asSlice())
    return scalarParseBigEndianVariable(n, AllowZero.Yes, bytes1).unwrap()
}

internal fun consumeScalarMont(n: Modulus<N>, testCase: TestCase, name: String): Scalar<R> {
    val bytes = testCase.consumeBytes(name)
    val bytes1 = Input.from(bytes.asSlice())
    val s = scalarParseBigEndianVariable(n, AllowZero.Yes, bytes1).unwrap()
    // “Transmute” it to a `Scalar<R>`.
    return Scalar(limbs = s.limbs, m = PhantomData(), encoding = PhantomData())
}

public class OpsInlineTests {
    @kotlin.test.Test
    public fun p256QMinusNPlusNEquals0Test() {
        qMinusNPlusNEquals0Test(PUBLIC_SCALAR_OPS)
    }

    @kotlin.test.Test
    public fun p384QMinusNPlusNEquals0Test() {
        qMinusNPlusNEquals0Test(io.github.kotlinmania.ring.ec.suiteb.ops.p384.PUBLIC_SCALAR_OPS)
    }

    @kotlin.test.Test
    public fun p256ElemAddTest() {
        elemAddTest(PUBLIC_SCALAR_OPS, testVectorFile("ops/p256_elem_sum_tests.txt"))
    }

    @kotlin.test.Test
    public fun p384ElemAddTest() {
        elemAddTest(io.github.kotlinmania.ring.ec.suiteb.ops.p384.PUBLIC_SCALAR_OPS, testVectorFile("ops/p384_elem_sum_tests.txt"))
    }

    // Note: There's no `p256Sub` in *ring*; it's logic is inlined into
    // the point arithmetic functions. Thus, we can't test it.
    @kotlin.test.Test
    public fun p384ElemSubTest() {
        fun p384ElemSub(r: MutPtr, a: ConstPtr, b: ConstPtr) = p384ElemSubTestExternP384ElemSub(r, a, b)
        elemSubTest(COMMON_OPS, ::p384ElemSub, testVectorFile("ops/p384_elem_sum_tests.txt"))
    }

    // Note: There's no `p256DivBy2` in *ring*; it's logic is inlined
    // into the point arithmetic functions. Thus, we can't test it.
    @kotlin.test.Test
    public fun p384ElemDivBy2Test() {
        fun p384ElemDivBy2(r: MutPtr, a: ConstPtr) = p384ElemDivBy2TestExternP384ElemDivBy2(r, a)
        elemDivBy2Test(COMMON_OPS, ::p384ElemDivBy2, testVectorFile("ops/p384_elem_div_by_2_tests.txt"))
    }

    @kotlin.test.Test
    public fun p384ElemNegTest() {
        fun p384ElemNeg(r: MutPtr, a: ConstPtr) = p384ElemNegTestExternP384ElemNeg(r, a)
        elemNegTest(COMMON_OPS, ::p384ElemNeg, testVectorFile("ops/p384_elem_neg_tests.txt"))
    }

    @kotlin.test.Test
    public fun p256ElemMulTest() {
        elemMulTest(io.github.kotlinmania.ring.ec.suiteb.ops.p256.COMMON_OPS, testVectorFile("ops/p256_elem_mul_tests.txt"))
    }

    @kotlin.test.Test
    public fun p384ElemMulTest() {
        elemMulTest(COMMON_OPS, testVectorFile("ops/p384_elem_mul_tests.txt"))
    }

    @kotlin.test.Test
    public fun p256ScalarMulTest() {
        scalarMulTest(SCALAR_OPS, testVectorFile("ops/p256_scalar_mul_tests.txt"))
    }

    @kotlin.test.Test
    public fun p384ScalarMulTest() {
        scalarMulTest(io.github.kotlinmania.ring.ec.suiteb.ops.p384.SCALAR_OPS, testVectorFile("ops/p384_scalar_mul_tests.txt"))
    }

    @kotlin.test.Test
    public fun p256ScalarSquareTest() {
        fun p256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord) = p256ScalarSquareTestExternP256ScalarSqrRepMont(r, a, rep)
        scalarSquareTest(SCALAR_OPS, ::p256ScalarSqrRepMont, testVectorFile("ops/p256_scalar_square_tests.txt"))
    }

    @kotlin.test.Test
    public fun p256ScalarInvToMontZeroPanicTest() {
        val panic =
            kotlin.test.assertFails(block = fun() {
                PRIVATE_SCALAR_OPS.scalarInvToMont(ZERO_SCALAR, features())
            })
        kotlin.test.assertTrue(panic.message?.contains("!self.scalar_ops.common.is_zero(a)") == true)
    }

    @kotlin.test.Test
    public fun p384ScalarInvToMontZeroPanicTest() {
        val panic =
            kotlin.test.assertFails(block = fun() {
                io.github.kotlinmania.ring.ec.suiteb.ops.p384.PRIVATE_SCALAR_OPS
                    .scalarInvToMont(ZERO_SCALAR, features())
            })
        kotlin.test.assertTrue(panic.message?.contains("!self.scalar_ops.common.is_zero(a)") == true)
    }

    @kotlin.test.Test
    public fun p256PointSumTest() {
        pointSumTest(PRIVATE_KEY_OPS, testVectorFile("ops/p256_point_sum_tests.txt"))
    }

    @kotlin.test.Test
    public fun p384PointSumTest() {
        pointSumTest(io.github.kotlinmania.ring.ec.suiteb.ops.p384.PRIVATE_KEY_OPS, testVectorFile("ops/p384_point_sum_tests.txt"))
    }

    @kotlin.test.Test
    public fun p256PointSumMixedTest() {
        fun p256PointAddAffine(r: MutPtr, a: ConstPtr, b: ConstPtr) = p256PointSumMixedTestExternP256PointAddAffine(r, a, b)
        pointSumMixedTest(PRIVATE_KEY_OPS, ::p256PointAddAffine, testVectorFile("ops/p256_point_sum_mixed_tests.txt"))
    }

    @kotlin.test.Test
    public fun p256PointDoubleTest() {
        fun p256PointDouble(r: MutPtr, a: ConstPtr) = p256PointDoubleTestExternP256PointDouble(r, a)
        pointDoubleTest(PRIVATE_KEY_OPS, ::p256PointDouble, testVectorFile("ops/p256_point_double_tests.txt"))
    }

    @kotlin.test.Test
    public fun p384PointDoubleTest() {
        fun p384PointDouble(r: MutPtr, a: ConstPtr) = p384PointDoubleTestExternP384PointDouble(r, a)
        pointDoubleTest(io.github.kotlinmania.ring.ec.suiteb.ops.p384.PRIVATE_KEY_OPS, ::p384PointDouble, testVectorFile("ops/p384_point_double_tests.txt"))
    }

    /**
     * Note: We should be testing `pointMul` with points other than the generator.
     */
    @kotlin.test.Test
    public fun p256PointMulTest() {
        val generator = Pair(Elem.from(GENERATOR.first), Elem.from(GENERATOR.second))
        pointMulBaseTests(PRIVATE_KEY_OPS, { s, cpu -> PRIVATE_KEY_OPS.pointMul(s, generator, cpu) }, testVectorFile("ops/p256_point_mul_base_tests.txt"))
    }

    /**
     * Note: We should be testing `pointMul` with points other than the generator.
     */
    @kotlin.test.Test
    public fun p384PointMulTest() {
        val generator = Pair(Elem.from(io.github.kotlinmania.ring.ec.suiteb.ops.p384.GENERATOR.first), Elem.from(io.github.kotlinmania.ring.ec.suiteb.ops.p384.GENERATOR.second))
        pointMulBaseTests(io.github.kotlinmania.ring.ec.suiteb.ops.p384.PRIVATE_KEY_OPS, { s, cpu ->
            io.github.kotlinmania.ring.ec.suiteb.ops.p384.PRIVATE_KEY_OPS
                .pointMul(s, generator, cpu)
        }, testVectorFile("ops/p384_point_mul_base_tests.txt"))
    }

    @kotlin.test.Test
    public fun p256PointMulSerializedTest() {
        pointMulSerializedTest(PRIVATE_KEY_OPS, PUBLIC_KEY_OPS, testVectorFile("ops/p256_point_mul_serialized_tests.txt"))
    }

    @kotlin.test.Test
    public fun p256PointMulBaseTest() {
        pointMulBaseTests(PRIVATE_KEY_OPS, { s, cpu -> PRIVATE_KEY_OPS.pointMulBase(s, cpu) }, testVectorFile("ops/p256_point_mul_base_tests.txt"))
    }

    @kotlin.test.Test
    public fun p384PointMulBaseTest() {
        pointMulBaseTests(io.github.kotlinmania.ring.ec.suiteb.ops.p384.PRIVATE_KEY_OPS, { s, cpu ->
            io.github.kotlinmania.ring.ec.suiteb.ops.p384.PRIVATE_KEY_OPS
                .pointMulBase(s, cpu)
        }, testVectorFile("ops/p384_point_mul_base_tests.txt"))
    }
}

internal expect fun p384ElemSubTestExternP384ElemSub(r: MutPtr, a: ConstPtr, b: ConstPtr)

internal expect fun p384ElemDivBy2TestExternP384ElemDivBy2(r: MutPtr, a: ConstPtr)

internal expect fun p384ElemNegTestExternP384ElemNeg(r: MutPtr, a: ConstPtr)

internal expect fun p256ScalarSquareTestExternP256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord)

internal expect fun p256PointSumMixedTestExternP256PointAddAffine(r: MutPtr, a: ConstPtr, b: ConstPtr)

internal expect fun p256PointDoubleTestExternP256PointDouble(r: MutPtr, a: ConstPtr)

internal expect fun p384PointDoubleTestExternP384PointDouble(r: MutPtr, a: ConstPtr)

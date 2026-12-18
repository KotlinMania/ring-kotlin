// port-lint: source ec/suite_b/ops.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops

import io.github.kotlinmania.ring.arithmetic.montgomery.Encoding
import io.github.kotlinmania.ring.arithmetic.montgomery.R
import io.github.kotlinmania.ring.arithmetic.montgomery.RR
import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.bb.boolmask.BoolMask
import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.NumLimbs
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.binaryOpAssign
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.mulMont
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.one
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.unaryOp
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.unaryOpAssign
import io.github.kotlinmania.ring.error.LenMismatchError
import io.github.kotlinmania.ring.error.intounspecified.fromUnspecified
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.limb.AllowZero
import io.github.kotlinmania.ring.limb.LIMB_BYTES
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.limb.LimbMask
import io.github.kotlinmania.ring.limb.limbsAddAssignMod
import io.github.kotlinmania.ring.limb.limbsAreZero
import io.github.kotlinmania.ring.limb.limbsEqualLimbsConsttime
import io.github.kotlinmania.ring.limb.limbsLessThanLimbsVartime
import io.github.kotlinmania.ring.limb.limbsReduceOnce
import io.github.kotlinmania.ring.limb.parseBigEndianAndPadConsttime
import io.github.kotlinmania.ring.limb.parseBigEndianInRangeAndPadConsttime
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.marker.PhantomData
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.untrusted.reader.Reader
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

public fun interface CommonOpsElemMulMontCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr, b: ConstPtr)
}

public fun interface CommonOpsElemSqrMontCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr)
}

public fun interface PrivateKeyOpsElemInvSquaredCallback {
    public operator fun invoke(q: Modulus<Q>, a: Elem<R>): Elem<R>
}

public fun interface PrivateKeyOpsPointMulBaseImplCallback {
    public operator fun invoke(a: Scalar<Unencoded>, cpu: Features): Point
}

public fun interface PrivateKeyOpsPointMulImplCallback {
    public operator fun invoke(r: MutPtr, pScalar: ConstPtr, pX: ConstPtr, pY: ConstPtr)
}

public fun interface PublicScalarOpsTwinMulCallback {
    public operator fun invoke(gScalar: Scalar<Unencoded>, pScalar: Scalar<Unencoded>, pXy: Pair<Elem<R>, Elem<R>>, cpu: Features): Point
}

public fun interface PublicScalarOpsScalarInvToMontVartimeCallback {
    public operator fun invoke(s: Scalar<Unencoded>, cpu: Features): Scalar<R>
}

public fun interface PrivateScalarOpsScalarInvToMontCallback {
    public operator fun invoke(a: Scalar<R>, cpu: Features): Scalar<R>
}

/**
 * A field element, i.e. an element of ℤ/qℤ for the curve's field modulus
 * *q*.
 */
public typealias Elem<E> = io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, E>

public typealias PublicElem<E> = io.github.kotlinmania.ring.ec.suiteb.ops.elem.PublicElem<Q, E>

/**
 * Represents the (prime) order *q* of the curve's prime field.
 */
public open class Q(
    public val handle: Long = -1L,
) {
    public val ptr: Long get() = handle
}

/**
 * A scalar. Its value is in [0, n). Zero-valued scalars are forbidden in most
 * contexts.
 */
public typealias Scalar<E> = io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<N, E>

public typealias PublicScalar<E> = io.github.kotlinmania.ring.ec.suiteb.ops.elem.PublicElem<N, E>

/**
 * Represents the prime order *n* of the curve's group.
 */
public open class N(
    public val handle: Long = -1L,
) {
    public val ptr: Long get() = handle
}

public open class Modulus<M>(
    // Note: [Limb; elem.NumLimbs.Max]
    public var limbs: ULongArray,
    public var numLimbs: NumLimbs,
    public var cops: CommonOps,
    public var m: PhantomData<M>,
    internal var cpu: Features,
) {
    public open fun cpu(): Features = this.cpu

    // Keep in sync with `CommonOps.len()`.
    public open fun bytesLen(): Usize = this.numLimbs.into() * LIMB_BYTES

    public open fun <E : Encoding> addAssign(a: io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<M, E>, b: io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<M, E>) {
        val numLimbs = this.numLimbs.into()
        run {
            val subSlice0 = a.limbs.slice(0 until numLimbs.toIndex()).toMutableList()
            try {
                limbsAddAssignMod(subSlice0, ((b.limbs).sliceArray(0 until numLimbs.toIndex())).asList(), ((this.limbs).sliceArray(0 until numLimbs.toIndex())).asList())
            } finally {
                for (subIdx0 in subSlice0.indices) a.limbs[subIdx0] = subSlice0[subIdx0]
            }
        }.unwrapOrElse({ arg0: LenMismatchError -> unwrapImpossibleLenMismatchError<Unit>(arg0) })
    }

    public open fun <E : Encoding> isZero(a: io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<M, E>): Boolean = this.cops.isZero(a)

    public companion object
}

public open class Point(
    // The coordinates are stored in a contiguous array, where the first
    // `ops.numLimbs` elements are the X coordinate, the next
    // `ops.numLimbs` elements are the Y coordinate, and the next
    // `ops.numLimbs` elements are the Z coordinate. This layout is dictated
    // by the requirements of the nistz256 code.
    public var xyz: ULongArray,
) {
    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Point> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Point",
                    fields =
                        listOf(
                            FieldSpec("xyz", ((3u.toUsize() * NumLimbs.MAX).toLong() * (PrimitiveLayouts.U64).strideBytes), 8L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Point(
                        (PrimitiveArrayLayouts.uLongArray((3u.toUsize() * NumLimbs.MAX).toIndex())).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uLongArray((3u.toUsize() * NumLimbs.MAX).toIndex())).writeNative(addr, value.xyz)
                },
            )

        public fun typeLayout(): StructTypeLayout<Point> = TYPE_LAYOUT

        public fun newAtInfinity(): Point = Point(xyz = ULongArray((3u.toUsize() * NumLimbs.MAX).toIndex()) { 0uL })
    }
}

/**
 * Operations and values needed by all curve operations.
 */
public open class CommonOps internal constructor(
    public var numLimbs: NumLimbs,
    public var q: PublicModulus,
    nCtorArg: PublicElem<Unencoded>,
    aCtorArg: PublicElem<R>,
    bCtorArg: PublicElem<R>,
    // In all cases, `r`, `a`, and `b` may all alias each other.
    public var elemMulMont: CommonOpsElemMulMontCallback,
    public var elemSqrMont: CommonOpsElemSqrMontCallback,
) {
    public var n: PublicElem<Unencoded> = nCtorArg
        internal set

    public var a: PublicElem<R> = aCtorArg
        internal set

    // Must be -3 mod q
    public var b: PublicElem<R> = bCtorArg
        internal set

    public open fun elemModulus(cpuFeatures: Features): Modulus<Q> = Modulus<Q>(limbs = this.q.p, numLimbs = this.numLimbs, cops = this, m = PhantomData(), cpu = cpuFeatures)

    public open fun scalarModulus(cpuFeatures: Features): Modulus<N> = Modulus<N>(limbs = this.n.limbs, numLimbs = this.numLimbs, cops = this, m = PhantomData(), cpu = cpuFeatures)

    // The length of a field element, which is the same as the length of a
    // scalar, in bytes.
    public open fun len(): Usize {
        // Keep in sync with `Modulus<M>.len()`
        return this.numLimbs.into() * LIMB_BYTES
    }

    public open fun <M, E : Encoding> isZero(a: io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<M, E>): Boolean {
        val numLimbs = this.numLimbs.into()
        return limbsAreZero(((a.limbs).sliceArray(0 until numLimbs.toIndex())).asList()).leak()
    }

    public open fun elemMul(a: Elem<R>, b: Elem<R>, cpu: Features) {
        binaryOpAssign(this.elemMulMont::invoke, a, b)
    }

    public open fun <Output, EA : Encoding, EB : Encoding> elemProduct(a: Elem<EA>, b: Elem<EB>, cpu: Features): Elem<Output> where Output : Encoding = mulMont(this.elemMulMont::invoke, a, b)

    public open fun elemSquare(a: Elem<R>, cpu: Features) {
        unaryOpAssign(this.elemSqrMont::invoke, a)
    }

    public open fun elemSquared(a: Elem<R>, cpu: Features): Elem<R> = unaryOp(this.elemSqrMont::invoke, a)

    public companion object {
        public operator fun invoke(
            numLimbs: NumLimbs,
            q: PublicModulus,
            n: PublicElem<Unencoded>,
            a: PublicElem<R>,
            b: PublicElem<R>,
            elemMulMont: CommonOpsElemMulMontCallback,
            elemSqrMont: CommonOpsElemSqrMontCallback,
        ): CommonOps =
            CommonOps(
                numLimbs = numLimbs,
                q = q,
                nCtorArg = n,
                aCtorArg = a,
                bCtorArg = b,
                elemMulMont = elemMulMont,
                elemSqrMont = elemSqrMont,
            )
    }
}

public fun <E : Encoding> Modulus<Q>.elemsAreEqual(a: Elem<E>, b: Elem<E>): LimbMask {
    val numLimbs = this.numLimbs.into()
    return limbsEqualLimbsConsttime(((a.limbs).sliceArray(0 until numLimbs.toIndex())).asList(), ((b.limbs).sliceArray(0 until numLimbs.toIndex())).asList()).unwrapOrElse({ arg0: LenMismatchError -> unwrapImpossibleLenMismatchError<BoolMask>(arg0) })
}

public fun Modulus<Q>.elemUnencoded(a: Elem<R>): Elem<Unencoded> =
    this.elemProduct(
        a,
        io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem
            .one(),
    )

public fun Modulus<Q>.elemMul(a: Elem<R>, b: Elem<R>) {
    this.cops.elemMul(a, b, this.cpu)
}

public fun <Output, EA : Encoding, EB : Encoding> Modulus<Q>.elemProduct(a: Elem<EA>, b: Elem<EB>): Elem<Output> where Output : Encoding = this.cops.elemProduct(a, b, this.cpu)

public fun Modulus<Q>.elemSquare(a: Elem<R>) {
    this.cops.elemSquare(a, this.cpu)
}

public fun Modulus<Q>.elemSquared(a: Elem<R>): Elem<R> = this.cops.elemSquared(a, this.cpu)

public fun Modulus<Q>.elemVerifyIsNotZero(a: Elem<R>): RustResult<Unit, Unspecified> =
    if (this.isZero(a)) {
        RustResult.Err<Unit, Unspecified>(Unspecified())
    } else {
        RustResult.Ok<Unit, Unspecified>(Unit)
    }

public fun Modulus<Q>.a(): PublicElem<R> = this.cops.a

public fun Modulus<Q>.b(): PublicElem<R> = this.cops.b

public fun Modulus<Q>.pointX(p: Point): Elem<R> {
    val numLimbs = this.numLimbs.into()
    val r =
        io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem
            .zero<Q, R>()
    run {
        val copyLen0 = r.limbs.size
        val copyEnd0 = numLimbs.toIndex()
        val srcTmp0 = ((p.xyz).sliceArray(0 until numLimbs.toIndex()))
        check(0 in 0..copyEnd0 && copyEnd0 <= copyLen0 && srcTmp0.size == copyEnd0 - 0) { "source slice length (${srcTmp0.size}) does not match destination slice length (${copyEnd0 - 0})" }
        srcTmp0.copyInto(r.limbs, destinationOffset = 0)
    }
    return r
}

public fun Modulus<Q>.pointY(p: Point): Elem<R> {
    val numLimbs = this.numLimbs.into()
    val r =
        io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem
            .zero<Q, R>()
    run {
        val copyLen1 = r.limbs.size
        val copyEnd1 = numLimbs.toIndex()
        val srcTmp1 = ((p.xyz).sliceArray(numLimbs.toIndex() until (2u.toUsize() * numLimbs).toIndex()))
        check(0 in 0..copyEnd1 && copyEnd1 <= copyLen1 && srcTmp1.size == copyEnd1 - 0) { "source slice length (${srcTmp1.size}) does not match destination slice length (${copyEnd1 - 0})" }
        srcTmp1.copyInto(r.limbs, destinationOffset = 0)
    }
    return r
}

public fun Modulus<Q>.pointZ(p: Point): Elem<R> {
    val numLimbs = this.numLimbs.into()
    val r =
        io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem
            .zero<Q, R>()
    run {
        val copyLen2 = r.limbs.size
        val copyEnd2 = numLimbs.toIndex()
        val srcTmp2 = ((p.xyz).sliceArray((2u.toUsize() * numLimbs).toIndex() until (3u.toUsize() * numLimbs).toIndex()))
        check(0 in 0..copyEnd2 && copyEnd2 <= copyLen2 && srcTmp2.size == copyEnd2 - 0) { "source slice length (${srcTmp2.size}) does not match destination slice length (${copyEnd2 - 0})" }
        srcTmp2.copyInto(r.limbs, destinationOffset = 0)
    }
    return r
}

public open class PublicModulus internal constructor(
    public var p: ULongArray,
    rrCtorArg: PublicElem<RR>,
) {
    public var rr: PublicElem<RR> = rrCtorArg
        internal set

    public companion object {
        public operator fun invoke(
            p: ULongArray,
            rr: PublicElem<RR>,
        ): PublicModulus =
            PublicModulus(
                p = p,
                rrCtorArg = rr,
            )
    }
}

/**
 * Operations on private keys, for ECDH and ECDSA signing.
 */
public open class PrivateKeyOps(
    public var common: CommonOps,
    public var elemInvSquared: PrivateKeyOpsElemInvSquaredCallback,
    public var pointMulBaseImpl: PrivateKeyOpsPointMulBaseImplCallback,
    public var pointMulImpl: PrivateKeyOpsPointMulImplCallback,
    public var pointAddJacobianImpl: CommonOpsElemMulMontCallback,
) {
    public open fun pointSum(a: Point, b: Point, cpu: Features): Point {
        val r = Point.newAtInfinity()
        withStackFrame { callFrame ->
            val subSlice0 = callFrame.allocMutPtr(r.xyz)
            val subSlice1 = callFrame.allocPtr(a.xyz)
            val subSlice2 = callFrame.allocPtr(b.xyz)
            try {
                (this.pointAddJacobianImpl)(subSlice0, subSlice1, subSlice2)
            } finally {
                for (subIdx0 in r.xyz.indices) r.xyz[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
            }
        }
        return r
    }

    public open fun leakLimbs(a: Elem<Unencoded>): List<Limb> =
        (
            (a.limbs).sliceArray(
                0 until
                    this.common.numLimbs
                        .into()
                        .toIndex(),
            )
        ).asList()

    public open fun pointMulBase(a: Scalar<Unencoded>, cpu: Features): Point = (this.pointMulBaseImpl)(a, cpu)

    public open fun pointMul(pScalar: Scalar<Unencoded>, tupleArg1: Pair<Elem<R>, Elem<R>>, cpu: Features): Point {
        val (pX, pY) = tupleArg1
        val r = Point.newAtInfinity()
        run {
            withStackFrame { callFrame ->
                val subSlice0 = callFrame.allocMutPtr(r.xyz)
                val subSlice1 = callFrame.allocPtr(pScalar.limbs)
                val subSlice2 = callFrame.allocPtr(pX.limbs)
                val subSlice3 = callFrame.allocPtr(pY.limbs)
                try {
                    (this.pointMulImpl)(subSlice0, subSlice1, subSlice2, subSlice3)
                } finally {
                    for (subIdx0 in r.xyz.indices) r.xyz[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
                }
            }
        }
        return r
    }

    public open fun elemInverseSquared(q: Modulus<Q>, a: Elem<R>): Elem<R> = (this.elemInvSquared)(q, a)

    public companion object
}

/**
 * Operations and values needed by all operations on public keys (ECDH
 * agreement and ECDSA verification).
 */
public open class PublicKeyOps(
    public var common: CommonOps,
) {
    // The serialized bytes are in big-endian order, zero-padded. The limbs
    // of `Elem` are in the native endianness, least significant limb to
    // most significant limb. Besides the parsing, conversion, this also
    // implements NIST SP 800-56A Step 2: "Verify that xQ and yQ are integers
    // in the interval [0, p-1] in the case that q is an odd prime p[.]"
    public open fun elemParse(q: Modulus<Q>, input: Reader): RustResult<Elem<R>, Unspecified> {
        features()
        val encodedValue =
            when (val tryResult = input.readBytes(this.common.len())) {
                is RustResult.Ok<*, *> -> tryResult.okValue()
                is RustResult.Err<*, *> -> return RustResult.Err<Elem<R>, Unspecified>(fromUnspecified(tryResult.errValue()))
            }
        val parsed =
            when (val tryResult = elemParseBigEndianFixedConsttime(q, encodedValue)) {
                is RustResult.Ok<*, *> -> tryResult.okValue()
                is RustResult.Err<*, *> -> return RustResult.Err<Elem<R>, Unspecified>(tryResult.errValue())
            }
        val r =
            io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem
                .zero<Q, R>()
        val rr = Elem.from(this.common.q.rr)
        // Montgomery encode (elemToMont).
        // Note: do something about this.
        withStackFrame { callFrame ->
            val subSlice0 = callFrame.allocMutPtr(r.limbs)
            val subSlice1 = callFrame.allocPtr(parsed.limbs)
            val subSlice2 = callFrame.allocPtr(rr.limbs)
            try {
                (this.common.elemMulMont)(subSlice0, subSlice1, subSlice2)
            } finally {
                for (subIdx0 in r.limbs.indices) r.limbs[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
            }
        }
        return RustResult.Ok<Elem<R>, Unspecified>(r)
    }

    public companion object
}

// Operations used by both ECDSA signing and ECDSA verification. In general
// these must be side-channel resistant.
public open class ScalarOps(
    public var common: CommonOps,
    public var scalarMulMont: CommonOpsElemMulMontCallback,
) {
    public open fun scalarModulus(cpuFeatures: Features): Modulus<N> = this.common.scalarModulus(cpuFeatures)

    // The (maximum) length of a scalar, not including any padding.
    public open fun scalarBytesLen(): Usize = this.common.len()

    public open fun leakLimbs(s: Scalar<Unencoded>): List<Limb> =
        (
            (s.limbs).sliceArray(
                0 until
                    this.common.numLimbs
                        .into()
                        .toIndex(),
            )
        ).asList()

    public open fun <Output, EA : Encoding, EB : Encoding> scalarProduct(a: Scalar<EA>, b: Scalar<EB>, cpu: Features): Scalar<Output> where Output : Encoding = mulMont(this.scalarMulMont::invoke, a, b)

    public companion object
}

/**
 * Operations on public scalars needed by ECDSA signature verification.
 */
public open class PublicScalarOps internal constructor(
    public var scalarOps: ScalarOps,
    public var publicKeyOps: PublicKeyOps,
    public var twinMul: PublicScalarOpsTwinMulCallback,
    internal var scalarInvToMontVartime: PublicScalarOpsScalarInvToMontVartimeCallback,
    qMinusNCtorArg: PublicElem<Unencoded>,
) {
    public var qMinusN: PublicElem<Unencoded> = qMinusNCtorArg
        internal set

    public open fun n(): PublicElem<Unencoded> = this.scalarOps.common.n

    public open fun scalarAsElem(a: Scalar<Unencoded>): Elem<Unencoded> = Elem<Q, Unencoded>(limbs = a.limbs.copyOf(), m = PhantomData(), encoding = PhantomData())

    public open fun scalarInvToMontVartime(s: Scalar<Unencoded>, cpu: Features): Scalar<R> = (this.scalarInvToMontVartime)(s, cpu)

    public companion object {
        public operator fun invoke(
            scalarOps: ScalarOps,
            publicKeyOps: PublicKeyOps,
            twinMul: PublicScalarOpsTwinMulCallback,
            scalarInvToMontVartime: PublicScalarOpsScalarInvToMontVartimeCallback,
            qMinusN: PublicElem<Unencoded>,
        ): PublicScalarOps =
            PublicScalarOps(
                scalarOps = scalarOps,
                publicKeyOps = publicKeyOps,
                twinMul = twinMul,
                scalarInvToMontVartime = scalarInvToMontVartime,
                qMinusNCtorArg = qMinusN,
            )
    }
}

public fun Modulus<Q>.elemLessThanVartime(a: Elem<Unencoded>, b: PublicElem<Unencoded>): Boolean {
    val numLimbs = this.numLimbs.into()
    return limbsLessThanLimbsVartime(((a.limbs).sliceArray(0 until numLimbs.toIndex())).asList(), ((b.limbs).sliceArray(0 until numLimbs.toIndex())).asList()).unwrapOrElse({ param0: LenMismatchError -> error("unreachable") })
}

public open class PrivateScalarOps internal constructor(
    public var scalarOps: ScalarOps,
    oneRrModNCtorArg: PublicScalar<RR>,
    // 1 * R**2 (mod n). TOOD: Use One<RR>.
    internal var scalarInvToMont: PrivateScalarOpsScalarInvToMontCallback,
) {
    public var oneRrModN: PublicScalar<RR> = oneRrModNCtorArg
        internal set

    public open fun toMont(s: Scalar<Unencoded>, cpu: Features): Scalar<R> = this.scalarOps.scalarProduct(s, Elem.from(this.oneRrModN), cpu)

    /**
     * Returns the modular inverse of `a` (mod `n`). Panics if `a` is zero.
     */
    public open fun scalarInvToMont(a: Scalar<Unencoded>, cpu: Features): Scalar<R> {
        check(!this.scalarOps.common.isZero(a)) { "assertion failed: !self.scalar_ops.common.is_zero(a)" }
        val a1 = this.toMont(a, cpu)
        return (this.scalarInvToMont)(a1, cpu)
    }

    public companion object {
        public operator fun invoke(
            scalarOps: ScalarOps,
            oneRrModN: PublicScalar<RR>,
            scalarInvToMont: PrivateScalarOpsScalarInvToMontCallback,
        ): PrivateScalarOps =
            PrivateScalarOps(
                scalarOps = scalarOps,
                oneRrModNCtorArg = oneRrModN,
                scalarInvToMont = scalarInvToMont,
            )
    }
}

// Note: Inefficient and unnecessarily depends on `PrivateKeyOps`. Note: implement interleaved wNAF
// multiplication.
internal fun twinMulInefficient(ops: PrivateKeyOps, gScalar: Scalar<Unencoded>, pScalar: Scalar<Unencoded>, pXy: Pair<Elem<R>, Elem<R>>, cpu: Features): Point {
    val scaledG = ops.pointMulBase(gScalar, cpu)
    val scaledP = ops.pointMul(pScalar, pXy, cpu)
    return ops.pointSum(scaledG, scaledP, cpu)
}

// This assumes n < q < 2*n.
public fun Modulus<N>.elemReducedToScalar(elem: Elem<Unencoded>): Scalar<Unencoded> {
    val numLimbs = this.numLimbs.into()
    val rLimbs = elem.limbs.copyOf()
    run {
        val subSlice0 = rLimbs.slice(0 until numLimbs.toIndex()).toMutableList()
        try {
            limbsReduceOnce(subSlice0, ((this.limbs).sliceArray(0 until numLimbs.toIndex())).asList())
        } finally {
            for (subIdx0 in subSlice0.indices) rLimbs[subIdx0] = subSlice0[subIdx0]
        }
    }.unwrapOrElse({ arg0: LenMismatchError -> unwrapImpossibleLenMismatchError<Unit>(arg0) })
    return Scalar<N, Unencoded>(limbs = rLimbs, m = PhantomData(), encoding = PhantomData())
}

// Returns (`a` squared `squarings` times) * `b`.
internal fun elemSqrMul(ops: CommonOps, a: Elem<R>, squarings: LeakyWord, b: Elem<R>, cpu: Features): Elem<R> {
    check(squarings >= 1uL)
    val tmp = ops.elemSquared(a, cpu)
    for (ignored in 1uL until squarings) {
        ops.elemSquare(tmp, cpu)
    }
    return ops.elemProduct(tmp, b, cpu)
}

// Sets `acc` = (`acc` squared `squarings` times) * `b`.
internal fun elemSqrMulAcc(ops: CommonOps, acc: Elem<R>, squarings: LeakyWord, b: Elem<R>, cpu: Features) {
    check(squarings >= 1uL)
    for (ignored in 0uL until squarings) {
        ops.elemSquare(acc, cpu)
    }
    ops.elemMul(acc, b, cpu)
}

public fun elemParseBigEndianFixedConsttime(q: Modulus<Q>, bytes: Input): RustResult<Elem<Unencoded>, Unspecified> = parseBigEndianFixedConsttime(q, bytes, AllowZero.Yes)

public fun scalarParseBigEndianFixedConsttime(n: Modulus<N>, bytes: Input): RustResult<Scalar<Unencoded>, Unspecified> = parseBigEndianFixedConsttime(n, bytes, AllowZero.No)

public fun scalarParseBigEndianVariable(n: Modulus<N>, allowZero: AllowZero, bytes: Input): RustResult<Scalar<Unencoded>, Unspecified> {
    val numLimbs = n.numLimbs.into()
    val r =
        io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem
            .zero<N, Unencoded>()
    when (
        val tryResult =
            run {
                val subSlice3 = r.limbs.slice(0 until numLimbs.toIndex()).toMutableList()
                try {
                    parseBigEndianInRangeAndPadConsttime(bytes, allowZero, ((n.limbs).sliceArray(0 until numLimbs.toIndex())).asList(), subSlice3)
                } finally {
                    for (subIdx3 in subSlice3.indices) r.limbs[subIdx3] = subSlice3[subIdx3]
                }
            }
    ) {
        is RustResult.Ok<*, *> -> tryResult.okValue()
        is RustResult.Err<*, *> -> return RustResult.Err<Scalar<Unencoded>, Unspecified>(tryResult.errValue())
    }
    return RustResult.Ok<Scalar<Unencoded>, Unspecified>(r)
}

public fun scalarParseBigEndianPartiallyReducedVariableConsttime(n: Modulus<N>, bytes: Input): RustResult<Scalar<Unencoded>, Unspecified> {
    val numLimbs = n.numLimbs.into()
    val r =
        io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem
            .zero<N, Unencoded>()
    run {
        val r1 =
            run {
                val array = r.limbs
                object : AbstractMutableList<ULong>() {
                    override val size: Int get() = array.size
                    override fun get(index: Int): ULong = array[index]
                    override fun set(index: Int, element: ULong): ULong = array[index].also { array[index] = element }
                    override fun add(index: Int, element: ULong): Unit = throw UnsupportedOperationException("a slice has a fixed length")
                    override fun removeAt(index: Int): ULong = throw UnsupportedOperationException("a slice has a fixed length")
                }
            }.subList(0, numLimbs.toIndex())
        when (val tryResult = parseBigEndianAndPadConsttime(bytes, r1)) {
            is RustResult.Ok<*, *> -> tryResult.okValue()
            is RustResult.Err<*, *> -> return RustResult.Err<Scalar<Unencoded>, Unspecified>(tryResult.errValue())
        }
        limbsReduceOnce(r1, ((n.limbs).sliceArray(0 until numLimbs.toIndex())).asList()).unwrapOrElse({ arg0: LenMismatchError -> unwrapImpossibleLenMismatchError<Unit>(arg0) })
    }
    return RustResult.Ok<Scalar<Unencoded>, Unspecified>(r)
}

internal fun <M> parseBigEndianFixedConsttime(m: Modulus<M>, bytes: Input, allowZero: AllowZero): RustResult<io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<M, Unencoded>, Unspecified> {
    val numLimbs = m.numLimbs.into()
    if (bytes.len() != m.bytesLen()) {
        return RustResult.Err<io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<M, Unencoded>, Unspecified>(Unspecified())
    }
    val r =
        io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem
            .zero<M, Unencoded>()
    when (
        val tryResult =
            run {
                val subSlice3 = r.limbs.slice(0 until numLimbs.toIndex()).toMutableList()
                try {
                    parseBigEndianInRangeAndPadConsttime(bytes, allowZero, ((m.limbs).sliceArray(0 until numLimbs.toIndex())).asList(), subSlice3)
                } finally {
                    for (subIdx3 in subSlice3.indices) r.limbs[subIdx3] = subSlice3[subIdx3]
                }
            }
    ) {
        is RustResult.Ok<*, *> -> tryResult.okValue()
        is RustResult.Err<*, *> -> return RustResult.Err<io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<M, Unencoded>, Unspecified>(tryResult.errValue())
    }
    return RustResult.Ok<io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<M, Unencoded>, Unspecified>(r)
}

internal inline fun <reified T> unwrapImpossibleLenMismatchError(structArg0: LenMismatchError): T {
    error("unreachable")
}

// port-lint: source ec/curve25519/ops.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ops

import io.github.kotlinmania.ring.bssl.fromResultUnspecified
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.limb.LIMB_BITS
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.toCInt
import io.github.kotlinmania.rustlang.core.marker.PhantomData
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.get
import io.github.kotlinmania.rustlang.core.slice.set
import io.github.kotlinmania.rustlang.core.toUsize

// Elliptic curve operations on the birationally equivalent curves Curve25519
// and Edwards25519.

// Elem<T>`is`fe` in curve25519/internal.h.
// Elem<L> is `feLoose` in curve25519/internal.h.
// Keep this in sync with curve25519/internal.h.
public open class Elem<E : Encoding> internal constructor(
    public var limbs: ULongArray,
    encodingCtorArg: PhantomData<E>,
) {
    // This is called `v` in the C code.
    public var encoding: PhantomData<E> = encodingCtorArg
        internal set

    public companion object {
        public fun <E : Encoding> typeLayout(): StructTypeLayout<Elem<E>> {
            val structLayout =
                StructLayout.compute(
                    name = "Elem",
                    fields =
                        listOf(
                            FieldSpec("limbs", ((ELEM_LIMBS).toLong() * (PrimitiveLayouts.U64).strideBytes), 8L),
                            FieldSpec("encoding", 0L, 1L),
                        ),
                    repr = ReprKind.C,
                )
            return StructTypeLayout(
                structLayout,
                { addr ->
                    Elem(
                        (PrimitiveArrayLayouts.uLongArray(ELEM_LIMBS.toIndex())).readNative(addr),
                        (PhantomData.typeLayout<E>()).readNative(addr + structLayout.offsetOf("encoding")),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uLongArray(ELEM_LIMBS.toIndex())).writeNative(addr, value.limbs)
                    (PhantomData.typeLayout<E>()).writeNative(addr + structLayout.offsetOf("encoding"), value.encoding)
                },
            )
        }

        public operator fun <E : Encoding> invoke(
            limbs: ULongArray,
            encoding: PhantomData<E>,
        ): Elem<E> =
            Elem<E>(
                limbs = limbs,
                encodingCtorArg = encoding,
            )

        public fun <E : Encoding> zero(): Elem<E> = Elem<E>(limbs = ULongArray(ELEM_LIMBS.toIndex()) { 0uL }, encoding = PhantomData())
    }
}

public interface Encoding

public open class T : Encoding {
    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<T> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "T",
                    fields = emptyList(),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    T()
                },
                { addr, value ->
                },
            )

        public fun typeLayout(): StructTypeLayout<T> = TYPE_LAYOUT
    }
}

public val ELEM_LIMBS: Usize = 5u.toUsize() * 64u.toUsize() / LIMB_BITS

public fun Elem<T>.negate() {
    run {
        x25519FeNeg(this)
    }
}

// An encoding of a curve point. If on Curve25519, it should be encoded as
// described in Section 5 of [RFC 7748]. If on Edwards25519, it should be
// encoded as described in section 5.1.2 of [RFC 8032].
//
// [RFC 7748] https://tools.ietf.org/html/rfc7748#section-5
// [RFC 8032] https://tools.ietf.org/html/rfc8032#section-5.1.2
public typealias EncodedPoint = UByteArray

public val ELEM_LEN: Usize = 32u.toUsize()

// Keep this in sync with `geP3` in curve25519/internal.h.
public open class ExtPoint internal constructor(
    xCtorArg: Elem<T>,
    yCtorArg: Elem<T>,
    zCtorArg: Elem<T>,
    tCtorArg: Elem<T>,
) {
    public var x: Elem<T> = xCtorArg
        internal set

    public var y: Elem<T> = yCtorArg
        internal set

    public var z: Elem<T> = zCtorArg
        internal set

    public var t: Elem<T> = tCtorArg
        internal set

    public open fun intoEncodedPoint(cpuFeatures: Features): EncodedPoint = encodePoint(this.x, this.y, this.z, cpuFeatures)

    public open fun invertVartime() {
        this.x.negate()
        this.t.negate()
    }

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<ExtPoint> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "ExtPoint",
                    fields =
                        listOf(
                            FieldSpec("x", Elem.typeLayout<T>().sizeBytes, 8L),
                            FieldSpec("y", Elem.typeLayout<T>().sizeBytes, 8L),
                            FieldSpec("z", Elem.typeLayout<T>().sizeBytes, 8L),
                            FieldSpec("t", Elem.typeLayout<T>().sizeBytes, 8L),
                        ),
                    repr = ReprKind.C,
                ),
                { addr ->
                    ExtPoint(
                        (Elem.typeLayout<T>()).readNative(addr),
                        (Elem.typeLayout<T>()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("y")),
                        (Elem.typeLayout<T>()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("z")),
                        (Elem.typeLayout<T>()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("t")),
                    )
                },
                { addr, value ->
                    (Elem.typeLayout<T>()).writeNative(addr, value.x)
                    (Elem.typeLayout<T>()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("y"), value.y)
                    (Elem.typeLayout<T>()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("z"), value.z)
                    (Elem.typeLayout<T>()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("t"), value.t)
                },
            )

        public fun typeLayout(): StructTypeLayout<ExtPoint> = TYPE_LAYOUT

        public operator fun invoke(
            x: Elem<T>,
            y: Elem<T>,
            z: Elem<T>,
            t: Elem<T>,
        ): ExtPoint =
            ExtPoint(
                xCtorArg = x,
                yCtorArg = y,
                zCtorArg = z,
                tCtorArg = t,
            )

        // Returns the result of multiplying the base point by the scalar in constant time.
        public fun fromScalarmultBase(scalar: Scalar, cpu: Features): ExtPoint {
            fun x25519GeScalarmultBase(h: ExtPoint, a: Scalar, hasFe25519Adx: CInt) = fromScalarmultBaseExternX25519GeScalarmultBase(h, a, hasFe25519Adx)
            val r = ExtPoint(x = Elem.zero<T>(), y = Elem.zero<T>(), z = Elem.zero<T>(), t = Elem.zero<T>())
            run {
                x25519GeScalarmultBase(r, scalar, (if (hasFe25519Adx(cpu)) 1.toCInt() else 0.toCInt()))
            }
            return r
        }

        public fun fromEncodedPointVartime(encoded: EncodedPoint): Result<ExtPoint, Unspecified> {
            val point = ExtPoint(x = Elem.zero<T>(), y = Elem.zero<T>(), z = Elem.zero<T>(), t = Elem.zero<T>())
            return fromResultUnspecified(x25519GeFrombytesVartime(point, encoded)).map({ point })
        }
    }
}

// Keep this in sync with `geP2` in curve25519/internal.h.
public open class Point internal constructor(
    xCtorArg: Elem<T>,
    yCtorArg: Elem<T>,
    zCtorArg: Elem<T>,
) {
    public var x: Elem<T> = xCtorArg
        internal set

    public var y: Elem<T> = yCtorArg
        internal set

    public var z: Elem<T> = zCtorArg
        internal set

    public open fun intoEncodedPoint(cpuFeatures: Features): EncodedPoint = encodePoint(this.x, this.y, this.z, cpuFeatures)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Point> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Point",
                    fields =
                        listOf(
                            FieldSpec("x", Elem.typeLayout<T>().sizeBytes, 8L),
                            FieldSpec("y", Elem.typeLayout<T>().sizeBytes, 8L),
                            FieldSpec("z", Elem.typeLayout<T>().sizeBytes, 8L),
                        ),
                    repr = ReprKind.C,
                ),
                { addr ->
                    Point(
                        (Elem.typeLayout<T>()).readNative(addr),
                        (Elem.typeLayout<T>()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("y")),
                        (Elem.typeLayout<T>()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("z")),
                    )
                },
                { addr, value ->
                    (Elem.typeLayout<T>()).writeNative(addr, value.x)
                    (Elem.typeLayout<T>()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("y"), value.y)
                    (Elem.typeLayout<T>()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("z"), value.z)
                },
            )

        public fun typeLayout(): StructTypeLayout<Point> = TYPE_LAYOUT

        public operator fun invoke(
            x: Elem<T>,
            y: Elem<T>,
            z: Elem<T>,
        ): Point =
            Point(
                xCtorArg = x,
                yCtorArg = y,
                zCtorArg = z,
            )

        public fun newAtInfinity(): Point = Point(x = Elem.zero<T>(), y = Elem.zero<T>(), z = Elem.zero<T>())
    }
}

internal fun encodePoint(x: Elem<T>, y: Elem<T>, z: Elem<T>, cpuFeatures: Features): EncodedPoint {
    val bytes = UByteArray(ELEM_LEN.toIndex()) { 0u.toUByte() }
    val signBit: UByte =
        run {
            val recip = Elem.zero<T>()
            x25519FeInvert(recip, z)
            val xOverZ = Elem.zero<T>()
            x25519FeMulTtt(xOverZ, x, recip)
            val yOverZ = Elem.zero<T>()
            x25519FeMulTtt(yOverZ, y, recip)
            x25519FeTobytes(bytes, yOverZ)
            x25519FeIsnegative(xOverZ)
        }
    // The preceding computations must execute in constant time, but this
    // doesn't need to.
    bytes[ELEM_LEN - 1u] = bytes[ELEM_LEN - 1u] xor ((signBit.toUInt() shl 7).toUByte())
    return bytes
}

public expect fun hasFe25519Adx(cpu: Features): Boolean

public expect fun x25519FeInvert(out: Elem<T>, z: Elem<T>)

public expect fun x25519FeIsnegative(elem: Elem<T>): UByte

public expect fun x25519FeMulTtt(h: Elem<T>, f: Elem<T>, g: Elem<T>)

public expect fun x25519FeNeg(f: Elem<T>)

public expect fun x25519FeTobytes(bytes: EncodedPoint, elem: Elem<T>)

public expect fun x25519GeFrombytesVartime(h: ExtPoint, s: EncodedPoint): io.github.kotlinmania.ring.bssl.Result

internal expect fun fromScalarmultBaseExternX25519GeScalarmultBase(h: ExtPoint, a: Scalar, hasFe25519Adx: CInt)

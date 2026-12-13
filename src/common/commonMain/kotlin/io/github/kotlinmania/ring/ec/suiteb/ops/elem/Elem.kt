// port-lint: source ec/suite_b/ops/elem.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops.elem

import io.github.kotlinmania.ring.arithmetic.constant.limbsFromHex
import io.github.kotlinmania.ring.arithmetic.montgomery.Encoding
import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.rustlang.core.array.fromFn
import io.github.kotlinmania.rustlang.core.marker.PhantomData
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.asMutPtr
import io.github.kotlinmania.rustlang.core.mem.asPtr
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.NUM_LIMBS as P256_NUM_LIMBS
import io.github.kotlinmania.ring.ec.suiteb.ops.p384.NUM_LIMBS as P384_NUM_LIMBS

public fun interface FnCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr, b: ConstPtr)
}

public fun interface FnCallback1 {
    public operator fun invoke(r: MutPtr, a: ConstPtr)
}

public sealed class NumLimbs {
    public data object P256 : NumLimbs()
    public data object P384 : NumLimbs()

    private fun kmDiscriminant(): Int =
        when (this) {
            P256 -> 0
            P384 -> 1
        }

    public fun toByte(): Byte = kmDiscriminant().toByte()

    public fun toUByte(): UByte = kmDiscriminant().toUByte()

    public fun toShort(): Short = kmDiscriminant().toShort()

    public fun toUShort(): UShort = kmDiscriminant().toUShort()

    public fun toInt(): Int = kmDiscriminant()

    public fun toUInt(): UInt = kmDiscriminant().toUInt()

    public fun toLong(): Long = kmDiscriminant().toLong()

    public fun toULong(): ULong = kmDiscriminant().toULong()

    public open fun into(): Int =
        when (this) {
            NumLimbs.P256 -> P256_NUM_LIMBS
            NumLimbs.P384 -> P384_NUM_LIMBS
        }

    public companion object {
        public val MAX: Int = NumLimbs.P384.into()
    }
}

/**
 * Elements of ℤ/mℤ for some modulus *m*. Elements are always fully reduced
 * with respect to *m*; i.e. the 0 <= x < m for every value x.
 */
public open class Elem<M, E : Encoding> internal constructor(
    // Note: pub
    public var limbs: ULongArray,
    /**
     * The modulus *m* for the ring ℤ/mℤ for which this element is a value.
     */
    public var m: PhantomData<M>,
    encodingCtorArg: PhantomData<E>,
) {
    /**
     * The number of Montgomery factors that need to be canceled out from
     * `value` to get the actual value.
     */
    public var encoding: PhantomData<E> = encodingCtorArg
        internal set

    public open fun clone(): Elem<M, E> = Elem(limbs, m, encoding)

    public companion object {
        public fun <M, E : Encoding> typeLayout(): StructTypeLayout<Elem<M, E>> {
            val structLayout =
                StructLayout.compute(
                    name = "Elem",
                    fields =
                        listOf(
                            FieldSpec("limbs", ((NumLimbs.MAX).toLong() * (PrimitiveLayouts.U64).strideBytes), 8L),
                            FieldSpec("m", 0L, 1L),
                            FieldSpec("encoding", 0L, 1L),
                        ),
                    repr = ReprKind.RUST,
                )
            return StructTypeLayout(
                structLayout,
                { addr ->
                    Elem(
                        (PrimitiveArrayLayouts.uLongArray(NumLimbs.MAX)).readNative(addr),
                        (PhantomData.typeLayout<M>()).readNative(addr + structLayout.offsetOf("m")),
                        (PhantomData.typeLayout<E>()).readNative(addr + structLayout.offsetOf("encoding")),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uLongArray(NumLimbs.MAX)).writeNative(addr, value.limbs)
                    (PhantomData.typeLayout<M>()).writeNative(addr + structLayout.offsetOf("m"), value.m)
                    (PhantomData.typeLayout<E>()).writeNative(addr + structLayout.offsetOf("encoding"), value.encoding)
                },
            )
        }

        public operator fun <M, E : Encoding> invoke(
            limbs: ULongArray,
            m: PhantomData<M>,
            encoding: PhantomData<E>,
        ): Elem<M, E> =
            Elem<M, E>(
                limbs = limbs,
                m = m,
                encodingCtorArg = encoding,
            )

        public fun <M, E : Encoding> from(value: PublicElem<M, E>): Elem<M, E> = Elem<M, E>(limbs = fromFn({ i -> LeakyWord.from(value.limbs[i]) }), m = value.m, encoding = value.encoding)

        // There's no need to convert `value` to the Montgomery domain since
        // 0 * R**2 (mod m) == 0, so neither the modulus nor the encoding are needed
        // as inputs for constructing a zero-valued element.
        public fun <M, E : Encoding> zero(): Elem<M, E> = Elem<M, E>(limbs = ULongArray(NumLimbs.MAX) { 0uL }, m = PhantomData(), encoding = PhantomData())
    }
}

public open class PublicElem<M, E : Encoding> internal constructor(
    public var limbs: ULongArray,
    public var m: PhantomData<M>,
    encodingCtorArg: PhantomData<E>,
) {
    public var encoding: PhantomData<E> = encodingCtorArg
        internal set

    public companion object {
        public fun <M, E : Encoding> typeLayout(): StructTypeLayout<PublicElem<M, E>> {
            val structLayout =
                StructLayout.compute(
                    name = "PublicElem",
                    fields =
                        listOf(
                            FieldSpec("limbs", ((NumLimbs.MAX).toLong() * (PrimitiveLayouts.U64).strideBytes), 8L),
                            FieldSpec("m", 0L, 1L),
                            FieldSpec("encoding", 0L, 1L),
                        ),
                    repr = ReprKind.RUST,
                )
            return StructTypeLayout(
                structLayout,
                { addr ->
                    PublicElem(
                        (PrimitiveArrayLayouts.uLongArray(NumLimbs.MAX)).readNative(addr),
                        (PhantomData.typeLayout<M>()).readNative(addr + structLayout.offsetOf("m")),
                        (PhantomData.typeLayout<E>()).readNative(addr + structLayout.offsetOf("encoding")),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uLongArray(NumLimbs.MAX)).writeNative(addr, value.limbs)
                    (PhantomData.typeLayout<M>()).writeNative(addr + structLayout.offsetOf("m"), value.m)
                    (PhantomData.typeLayout<E>()).writeNative(addr + structLayout.offsetOf("encoding"), value.encoding)
                },
            )
        }

        public operator fun <M, E : Encoding> invoke(
            limbs: ULongArray,
            m: PhantomData<M>,
            encoding: PhantomData<E>,
        ): PublicElem<M, E> =
            PublicElem<M, E>(
                limbs = limbs,
                m = m,
                encodingCtorArg = encoding,
            )

        public fun <M, E : Encoding> fromHex(hex: String): PublicElem<M, E> = PublicElem<M, E>(limbs = limbsFromHex(hex), m = PhantomData(), encoding = PhantomData())
    }
}

public fun <M> Elem.Companion.one(): Elem<M, Unencoded> {
    val r = Elem.zero<M, Unencoded>()
    r.limbs[0] = 1uL
    return r
}

public fun <Output, M, EA : Encoding, EB : Encoding> mulMont(f: FnCallback, a: Elem<M, EA>, b: Elem<M, EB>): Elem<M, Output> where Output : Encoding = binaryOp(f, a, b)

// let r = f(a, b); return r;
public fun <M, EA : Encoding, EB : Encoding, ER : Encoding> binaryOp(f: FnCallback, a: Elem<M, EA>, b: Elem<M, EB>): Elem<M, ER> {
    val r = Elem.zero()
    f(r.limbs.asMutPtr(), a.limbs.asPtr(), b.limbs.asPtr())
    return r
}

// a := f(a, b);
public fun <M, EA : Encoding, EB : Encoding> binaryOpAssign(f: FnCallback, a: Elem<M, EA>, b: Elem<M, EB>) {
    f(a.limbs.asMutPtr(), a.limbs.asPtr(), b.limbs.asPtr())
}

// let r = f(a); return r;
public fun <M, E : Encoding> unaryOp(f: FnCallback1, a: Elem<M, E>): Elem<M, E> {
    val r = Elem.zero<M, E>()
    f(r.limbs.asMutPtr(), a.limbs.asPtr())
    return r
}

// a := f(a);
public fun <M, E : Encoding> unaryOpAssign(f: FnCallback1, a: Elem<M, E>) {
    f(a.limbs.asMutPtr(), a.limbs.asPtr())
}

// a := f(a, a);
public fun <M, E : Encoding> unaryOpFromBinaryOpAssign(f: FnCallback, a: Elem<M, E>) {
    f(a.limbs.asMutPtr(), a.limbs.asPtr(), a.limbs.asPtr())
}

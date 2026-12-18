// port-lint: source ec/suite_b/ops/p256.rs
package io.github.kotlinmania.ring.ec.suiteb.ops.p256

import io.github.kotlinmania.ring.arithmetic.constant.limbsFromHex
import io.github.kotlinmania.ring.arithmetic.montgomery.R
import io.github.kotlinmania.ring.arithmetic.montgomery.RR
import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.ec.suiteb.ops.CommonOps
import io.github.kotlinmania.ring.ec.suiteb.ops.Elem
import io.github.kotlinmania.ring.ec.suiteb.ops.Modulus
import io.github.kotlinmania.ring.ec.suiteb.ops.N
import io.github.kotlinmania.ring.ec.suiteb.ops.Point
import io.github.kotlinmania.ring.ec.suiteb.ops.PrivateKeyOps
import io.github.kotlinmania.ring.ec.suiteb.ops.PrivateScalarOps
import io.github.kotlinmania.ring.ec.suiteb.ops.PublicKeyOps
import io.github.kotlinmania.ring.ec.suiteb.ops.PublicModulus
import io.github.kotlinmania.ring.ec.suiteb.ops.PublicScalarOps
import io.github.kotlinmania.ring.ec.suiteb.ops.Q
import io.github.kotlinmania.ring.ec.suiteb.ops.Scalar
import io.github.kotlinmania.ring.ec.suiteb.ops.ScalarOps
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.NumLimbs
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.PublicElem
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.binaryOp
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.binaryOpAssign
import io.github.kotlinmania.ring.ec.suiteb.ops.elemSqrMul
import io.github.kotlinmania.ring.ec.suiteb.ops.elemSqrMulAcc
import io.github.kotlinmania.ring.ec.suiteb.ops.elemSquare
import io.github.kotlinmania.ring.limb.LIMB_BITS
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.toUsize

public fun interface FnCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr, b: ConstPtr)
}

public val NUM_LIMBS: Usize by lazy {
    256u.toUsize() / LIMB_BITS
}

public val COMMON_OPS: CommonOps by lazy {
    CommonOps(numLimbs = NumLimbs.P256, q = PublicModulus(p = limbsFromHex("ffffffff00000001000000000000000000000000ffffffffffffffffffffffff", NumLimbs.MAX), rr = PublicElem.fromHex<Q, RR>("4fffffffdfffffffffffffffefffffffbffffffff0000000000000003")), n = PublicElem.fromHex<Q, Unencoded>("ffffffff00000000ffffffffffffffffbce6faada7179e84f3b9cac2fc632551"), a = PublicElem.fromHex<Q, R>("fffffffc00000004000000000000000000000003fffffffffffffffffffffffc"), b = PublicElem.fromHex<Q, R>("dc30061d04874834e5a220abf7212ed6acf005cd78843090d89cdf6229c4bddf"), elemMulMont = ::p256MulMont, elemSqrMont = ::p256SqrMont)
}

public val PRIVATE_KEY_OPS: PrivateKeyOps by lazy {
    PrivateKeyOps(common = COMMON_OPS, elemInvSquared = ::p256ElemInvSquared, pointMulBaseImpl = ::p256PointMulBaseImpl, pointMulImpl = ::p256PointMul, pointAddJacobianImpl = ::p256PointAdd)
}

internal fun p256ElemInvSquared(q: Modulus<Q>, a: Elem<R>): Elem<R> {
    // Calculate a**-2 (mod q) == a**(q - 3) (mod q)
    //
    // The exponent (q - 3) is:
    //
    // 0xffffffff00000001000000000000000000000000fffffffffffffffffffffffc
    fun sqrMul(q1: Modulus<Q>, a1: Elem<R>, squarings: LeakyWord, b: Elem<R>): Elem<R> = elemSqrMul(COMMON_OPS, a1, squarings, b, q1.cpu())
    fun sqrMulAcc(q1: Modulus<Q>, a1: Elem<R>, squarings: LeakyWord, b: Elem<R>) {
        elemSqrMulAcc(COMMON_OPS, a1, squarings, b, q1.cpu())
    }
    val b1 = a
    val b11 = sqrMul(q, b1, 1uL, b1)
    val b111 = sqrMul(q, b11, 1uL, b1)
    val f11 = sqrMul(q, b111, 3uL, b111)
    val fff = sqrMul(q, f11, 6uL, f11)
    val fff111 = sqrMul(q, fff, 3uL, b111)
    val fffffff11 = sqrMul(q, fff111, 15uL, fff111)
    val ffffffff = sqrMul(q, fffffff11, 2uL, b11)
    // ffffffff00000001
    val acc = sqrMul(q, ffffffff, 31uL + 1uL, b1)
    // ffffffff00000001000000000000000000000000ffffffff
    sqrMulAcc(q, acc, 96uL + 32uL, ffffffff)
    // ffffffff00000001000000000000000000000000ffffffffffffffff
    sqrMulAcc(q, acc, 32uL, ffffffff)
    // ffffffff00000001000000000000000000000000fffffffffffffffffffffff11
    sqrMulAcc(q, acc, 30uL, fffffff11)
    // ffffffff00000001000000000000000000000000fffffffffffffffffffffffc
    q.elemSquare(acc)
    q.elemSquare(acc)
    return acc
}

internal fun p256PointMulBaseImpl(gScalar: Scalar<Unencoded>, cpu: Features): Point {
    fun p256PointMulBase(r: MutPtr, gScalar1: ConstPtr) = p256PointMulBaseImplExternP256PointMulBase(r, gScalar1)
    val r = Point.newAtInfinity()
    run {
        withStackFrame { callFrame ->
            val subSlice0 = callFrame.allocMutPtr(r.xyz)
            val subSlice1 = callFrame.allocPtr(gScalar.limbs)
            try {
                p256PointMulBase(subSlice0, subSlice1)
            } finally {
                for (subIdx0 in r.xyz.indices) r.xyz[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
            }
        }
    }
    return r
}

public val PUBLIC_KEY_OPS: PublicKeyOps by lazy {
    PublicKeyOps(common = COMMON_OPS)
}

public val SCALAR_OPS: ScalarOps by lazy {
    ScalarOps(common = COMMON_OPS, scalarMulMont = ::p256ScalarMulMont)
}

public val PRIVATE_SCALAR_OPS: PrivateScalarOps by lazy {
    PrivateScalarOps(scalarOps = SCALAR_OPS, oneRrModN = PublicElem.fromHex<N, RR>("66e12d94f3d956202845b2392b6bec594699799c49bd6fa683244c95be79eea2"), scalarInvToMont = ::p256ScalarInvToMont)
}

public expect val PUBLIC_SCALAR_OPS: PublicScalarOps

internal fun p256ScalarInvToMont(a: Scalar<R>, cpu: Features): Scalar<R> {
    // Calculate the modular inverse of scalar |a| using Fermat's Little
    // Theorem:
    //
    // a**-1 (mod n) == a**(n - 2) (mod n)
    //
    // The exponent (n - 2) is:
    //
    // 0xffffffff00000000ffffffffffffffffbce6faada7179e84f3b9cac2fc63254f
    fun mul(a1: Scalar<R>, b: Scalar<R>): Scalar<R> = binaryOp<N, R, R, R>(::p256ScalarMulMont, a1, b)
    fun sqr(a1: Scalar<R>): Scalar<R> {
        val tmp =
            io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem
                .zero<N, R>()
        withStackFrame { callFrame ->
            val subSlice0 = callFrame.allocMutPtr(tmp.limbs)
            val subSlice1 = callFrame.allocPtr(a1.limbs)
            try {
                p256ScalarSqrRepMont(subSlice0, subSlice1, 1uL)
            } finally {
                for (subIdx0 in tmp.limbs.indices) tmp.limbs[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
            }
        }
        return tmp
    }

    // Returns (`a` squared `squarings` times) * `b`.
    fun sqrMul(a1: Scalar<R>, squarings: LeakyWord, b: Scalar<R>): Scalar<R> {
        check(squarings >= 1uL)
        val tmp =
            io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem
                .zero<N, R>()
        withStackFrame { callFrame ->
            val subSlice0 = callFrame.allocMutPtr(tmp.limbs)
            val subSlice1 = callFrame.allocPtr(a1.limbs)
            try {
                p256ScalarSqrRepMont(subSlice0, subSlice1, squarings)
            } finally {
                for (subIdx0 in tmp.limbs.indices) tmp.limbs[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
            }
        }
        return mul(tmp, b)
    }

    // Sets `acc` = (`acc` squared `squarings` times) * `b`.
    fun sqrMulAcc(acc: Scalar<R>, squarings: LeakyWord, b: Scalar<R>) {
        check(squarings >= 1uL)
        withStackFrame { callFrame ->
            val subSlice0 = callFrame.allocMutPtr(acc.limbs)
            val subSlice1 = callFrame.allocPtr(acc.limbs)
            try {
                p256ScalarSqrRepMont(subSlice0, subSlice1, squarings)
            } finally {
                for (subIdx0 in acc.limbs.indices) acc.limbs[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
            }
        }
        binaryOpAssign(::p256ScalarMulMont, acc, b)
    }
    val v1 = a
    val v10 = sqr(v1)
    // 2
    val v100 = sqr(v10)
    // 4
    val v101 = mul(v100, v1)
    // 5
    val v111 = mul(v101, v10)
    // 7
    val v1000 = sqr(v100)
    // 8
    val v10000 = sqr(v1000)
    // 16
    val v100000 = sqr(v10000)
    // 32
    val v100111 = mul(v111, v100000)
    // 39 = 7 + 32
    val v101011 = mul(v100, v100111)
    // 43 = 4 + 39
    val v101111 = mul(v100, v101011)
    // 47 = 4 + 39
    val v1001111 = mul(v100000, v101111)
    // 79 = 32 + 47
    val v86 = sqr(v101011)
    // 86 = 43 * 2
    val v1011011 = mul(v101, v86)
    // 91 = 5 + 86
    val v92 = mul(v1, v1011011)
    // 92 = 1 + 91
    val v1100011 = mul(v111, v92)
    // 99 = 7 + 92
    val v10111111 = mul(v92, v1100011)
    // 191 = 92 + 99
    val v11011111 = mul(v100000, v10111111)
    // 223 = 32 + 191
    val ff = mul(v100000, v11011111)
    // 255 = 32 + 223
    val ffff = sqrMul(ff, 0uL + 8uL, ff)
    val ffffffff = sqrMul(ffff, 0uL + 16uL, ffff)
    // ffffffff00000000ffffffff
    val acc = sqrMul(ffffffff, 32uL + 32uL, ffffffff)
    // ffffffff00000000ffffffffffffffff
    sqrMulAcc(acc, 0uL + 32uL, ffffffff)
    // The rest of the exponent, in binary, is:
    //
    // 1011110011100110111110101010110110100111000101111001111010000100
    // 1111001110111001110010101100001011111100011000110010010101001111
    sqrMulAcc(acc, 6uL, v101111)
    sqrMulAcc(acc, 2uL + 3uL, v111)
    sqrMulAcc(acc, 2uL + 8uL, v11011111)
    sqrMulAcc(acc, 1uL + 3uL, v101)
    sqrMulAcc(acc, 1uL + 7uL, v1011011)
    sqrMulAcc(acc, 1uL + 6uL, v100111)
    sqrMulAcc(acc, 3uL + 6uL, v101111)
    sqrMulAcc(acc, 2uL + 3uL, v111)
    sqrMulAcc(acc, 3uL, v101)
    sqrMulAcc(acc, 4uL + 7uL, v1001111)
    sqrMulAcc(acc, 2uL + 3uL, v111)
    sqrMulAcc(acc, 1uL + 3uL, v111)
    sqrMulAcc(acc, 2uL + 3uL, v111)
    sqrMulAcc(acc, 2uL + 6uL, v101011)
    sqrMulAcc(acc, 4uL + 8uL, v10111111)
    sqrMulAcc(acc, 3uL + 7uL, v1100011)
    sqrMulAcc(acc, 2uL + 1uL, v1)
    sqrMulAcc(acc, 2uL + 3uL, v101)
    sqrMulAcc(acc, 1uL + 7uL, v1001111)
    return acc
}

public expect fun p256MulMont(r: MutPtr, a: ConstPtr, b: ConstPtr)

public expect fun p256SqrMont(r: MutPtr, a: ConstPtr)

public expect fun p256PointAdd(r: MutPtr, a: ConstPtr, b: ConstPtr)

public expect fun p256PointMul(r: MutPtr, pScalar: ConstPtr, pX: ConstPtr, pY: ConstPtr)

public expect fun p256ScalarMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr)

public expect fun p256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord)

internal expect fun p256PointMulBaseImplExternP256PointMulBase(r: MutPtr, gScalar1: ConstPtr)

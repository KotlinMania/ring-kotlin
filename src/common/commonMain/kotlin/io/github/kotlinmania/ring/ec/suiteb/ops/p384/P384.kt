// port-lint: source ec/suite_b/ops/p384.rs
package io.github.kotlinmania.ring.ec.suiteb.ops.p384

import io.github.kotlinmania.ring.arithmetic.constant.limbsFromHex
import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.ec.suiteb.ops.CommonOps
import io.github.kotlinmania.ring.ec.suiteb.ops.Elem
import io.github.kotlinmania.ring.ec.suiteb.ops.Modulus
import io.github.kotlinmania.ring.ec.suiteb.ops.Point
import io.github.kotlinmania.ring.ec.suiteb.ops.PrivateKeyOps
import io.github.kotlinmania.ring.ec.suiteb.ops.PrivateScalarOps
import io.github.kotlinmania.ring.ec.suiteb.ops.PublicElem
import io.github.kotlinmania.ring.ec.suiteb.ops.PublicKeyOps
import io.github.kotlinmania.ring.ec.suiteb.ops.PublicModulus
import io.github.kotlinmania.ring.ec.suiteb.ops.PublicScalarOps
import io.github.kotlinmania.ring.ec.suiteb.ops.Scalar
import io.github.kotlinmania.ring.ec.suiteb.ops.ScalarOps
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.NumLimbs
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.binaryOp
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.binaryOpAssign
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.unaryOpFromBinaryOpAssign
import io.github.kotlinmania.ring.ec.suiteb.ops.elemSqrMul
import io.github.kotlinmania.ring.ec.suiteb.ops.elemSqrMulAcc
import io.github.kotlinmania.ring.ec.suiteb.ops.elemSquare
import io.github.kotlinmania.ring.ec.suiteb.ops.twinMulInefficient
import io.github.kotlinmania.ring.limb.LIMB_BITS
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

public fun interface FnCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr, b: ConstPtr)
}

public val NUM_LIMBS: Int = 384 / LIMB_BITS

public val COMMON_OPS: CommonOps = CommonOps(numLimbs = Elem.NumLimbs.P384, q = PublicModulus(p = limbsFromHex("fffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffeffffffff0000000000000000ffffffff"), rr = PublicElem.fromHex("10000000200000000fffffffe000000000000000200000000fffffffe00000001")), n = PublicElem.fromHex("ffffffffffffffffffffffffffffffffffffffffffffffffc7634d81f4372ddf581a0db248b0a77aecec196accc52973"), a = PublicElem.fromHex("fffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffbfffffffc0000000000000003fffffffc"), b = PublicElem.fromHex("cd08114b604fbff9b62b21f41f022094e3374bee94938ae277f2209b1920022ef729add87a4c32ec081188719d412dcc"), elemMulMont = ::p384ElemMulMont, elemSqrMont = ::p384ElemSqrMont)

public val GENERATOR: Pair<PublicElem<R>, PublicElem<R>> = Pair(PublicElem.fromHex("4d3aadc2299e1513812ff723614ede2b6454868459a30eff879c3afc541b4d6e20e378e2a0d6ce383dd0756649c0b528"), PublicElem.fromHex("2b78abc25a15c5e9dd8002263969a840c6c3521968f4ffd98bade7562e83b050a1bfa8bf7bb4a9ac23043dad4b03a4fe"))

public val PRIVATE_KEY_OPS: PrivateKeyOps = PrivateKeyOps(common = COMMON_OPS, elemInvSquared = ::p384ElemInvSquared, pointMulBaseImpl = ::p384PointMulBaseImpl, pointMulImpl = ::p384PointMul, pointAddJacobianImpl = ::p384PointAdd)

internal fun p384ElemInvSquared(q: Modulus<Q>, a: Elem<R>): Elem<R> {
    // Calculate a**-2 (mod q) == a**(q - 3) (mod q)
    //
    // The exponent (q - 3) is:
    //
    // 0xfffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffe\
    // ffffffff0000000000000000fffffffc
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
    val fffffffffffffff = sqrMul(q, fffffff11, 30uL, fffffff11)
    val ffffffffffffffffffffffffffffff = sqrMul(q, fffffffffffffff, 60uL, fffffffffffffff)
    // ffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff
    val acc = sqrMul(q, ffffffffffffffffffffffffffffff, 120uL, ffffffffffffffffffffffffffffff)
    // fffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff111
    sqrMulAcc(q, acc, 15uL, fff111)
    // fffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffeffffffff
    sqrMulAcc(q, acc, 1uL + 30uL, fffffff11)
    sqrMulAcc(q, acc, 2uL, b11)
    // fffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffeffffffff
    // 0000000000000000fffffff11
    sqrMulAcc(q, acc, 64uL + 30uL, fffffff11)
    // fffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffeffffffff
    // 0000000000000000fffffffc
    q.elemSquare(acc)
    q.elemSquare(acc)
    return acc
}

internal fun p384PointMulBaseImpl(a: Scalar, cpu: Features): Point {
    // Note: Not efficient. Note: Precompute multiples of the generator.
    val generator = Pair(Elem.from(GENERATOR.first), Elem.from(GENERATOR.second))
    return PRIVATE_KEY_OPS.pointMul(a, generator, cpu)
}

public val PUBLIC_KEY_OPS: PublicKeyOps = PublicKeyOps(common = COMMON_OPS)

public val SCALAR_OPS: ScalarOps = ScalarOps(common = COMMON_OPS, scalarMulMont = ::p384ScalarMulMont)

public val PUBLIC_SCALAR_OPS: PublicScalarOps =
    PublicScalarOps(scalarOps = SCALAR_OPS, publicKeyOps = PUBLIC_KEY_OPS, twinMul = { gScalar, pScalar, pXy, cpu ->
        twinMulInefficient(PRIVATE_KEY_OPS, gScalar, pScalar, pXy, cpu)
    }, qMinusN = PublicElem.fromHex("389cb27e0bc8d21fa7e5f24cb74f58851313e696333ad68c"), scalarInvToMontVartime = { s, cpu -> PRIVATE_SCALAR_OPS.scalarInvToMont(s, cpu) })

public val PRIVATE_SCALAR_OPS: PrivateScalarOps = PrivateScalarOps(scalarOps = SCALAR_OPS, oneRrModN = PublicElem.fromHex("c84ee012b39bf213fb05b7a28266895d40d49174aab1cc5bc3e483afcb82947ff3d81e5df1aa4192d319b2419b409a9"), scalarInvToMont = ::p384ScalarInvToMont)

internal fun p384ScalarInvToMont(a: Scalar<R>, cpu: Features): Scalar<R> {
    // Calculate the modular inverse of scalar |a| using Fermat's Little
    // Theorem:
    //
    // a**-1 (mod n) == a**(n - 2) (mod n)
    //
    // The exponent (n - 2) is:
    //
    // 0xffffffffffffffffffffffffffffffffffffffffffffffffc7634d81f4372ddf\
    // 581a0db248b0a77aecec196accc52971
    fun mul(a1: Scalar<R>, b: Scalar<R>): Scalar<R> = binaryOp(::p384ScalarMulMont, a1, b)
    fun sqr(a1: Scalar<R>): Scalar<R> = binaryOp(::p384ScalarMulMont, a1, a1)
    fun sqrMut(a1: Scalar<R>) {
        unaryOpFromBinaryOpAssign(::p384ScalarMulMont, a1)
    }

    // Returns (`a` squared `squarings` times) * `b`.
    fun sqrMul(a1: Scalar<R>, squarings: LeakyWord, b: Scalar<R>): Scalar<R> {
        check(squarings >= 1uL)
        val tmp = sqr(a1)
        for (unused in 1uL until squarings) {
            sqrMut(tmp)
        }
        return mul(tmp, b)
    }

    // Sets `acc` = (`acc` squared `squarings` times) * `b`.
    fun sqrMulAcc(acc: Scalar<R>, squarings: LeakyWord, b: Scalar<R>) {
        check(squarings >= 1uL)
        for (unused in 0uL until squarings) {
            sqrMut(acc)
        }
        binaryOpAssign(::p384ScalarMulMont, acc, b)
    }

    // Indexes into `d`.
    val B_1: Int = 0
    val B_11: Int = 1
    val B_101: Int = 2
    val B_111: Int = 3
    val B_1001: Int = 4
    val B_1011: Int = 5
    val B_1101: Int = 6
    val B_1111: Int = 7
    val DIGIT_COUNT: Int = 8

    // The rest of the exponent, in binary, is:
    //
    // 1100011101100011010011011000000111110100001101110010110111011111
    // 0101100000011010000011011011001001001000101100001010011101111010
    // 1110110011101100000110010110101011001100110001010010100101110001
    val REMAINING_WINDOWS: List<Pair<UByte, UByte>> =
        listOf(
            Pair(2u.toUByte(), B_11.toUByte()),
            Pair((3u.toUByte() + 3u.toUByte()).toUByte(), B_111.toUByte()),
            Pair((1u.toUByte() + 2u.toUByte()).toUByte(), B_11.toUByte()),
            Pair((3u.toUByte() + 2u.toUByte()).toUByte(), B_11.toUByte()),
            Pair((1u.toUByte() + 4u.toUByte()).toUByte(), B_1001.toUByte()),
            Pair(4u.toUByte(), B_1011.toUByte()),
            Pair((6u.toUByte() + 4u.toUByte()).toUByte(), B_1111.toUByte()),
            Pair(3u.toUByte(), B_101.toUByte()),
            Pair((4u.toUByte() + 1u.toUByte()).toUByte(), B_1.toUByte()),
            Pair(4u.toUByte(), B_1011.toUByte()),
            Pair(4u.toUByte(), B_1001.toUByte()),
            Pair((1u.toUByte() + 4u.toUByte()).toUByte(), B_1101.toUByte()),
            Pair(4u.toUByte(), B_1101.toUByte()),
            Pair(4u.toUByte(), B_1111.toUByte()),
            Pair((1u.toUByte() + 4u.toUByte()).toUByte(), B_1011.toUByte()),
            Pair((6u.toUByte() + 4u.toUByte()).toUByte(), B_1101.toUByte()),
            Pair((5u.toUByte() + 4u.toUByte()).toUByte(), B_1101.toUByte()),
            Pair(4u.toUByte(), B_1011.toUByte()),
            Pair((2u.toUByte() + 4u.toUByte()).toUByte(), B_1001.toUByte()),
            Pair((2u.toUByte() + 1u.toUByte()).toUByte(), B_1.toUByte()),
            Pair((3u.toUByte() + 4u.toUByte()).toUByte(), B_1011.toUByte()),
            Pair((4u.toUByte() + 3u.toUByte()).toUByte(), B_101.toUByte()),
            Pair((2u.toUByte() + 3u.toUByte()).toUByte(), B_111.toUByte()),
            Pair((1u.toUByte() + 4u.toUByte()).toUByte(), B_1111.toUByte()),
            Pair((1u.toUByte() + 4u.toUByte()).toUByte(), B_1011.toUByte()),
            Pair(4u.toUByte(), B_1011.toUByte()),
            Pair((2u.toUByte() + 3u.toUByte()).toUByte(), B_111.toUByte()),
            Pair((1u.toUByte() + 2u.toUByte()).toUByte(), B_11.toUByte()),
            Pair((5u.toUByte() + 2u.toUByte()).toUByte(), B_11.toUByte()),
            Pair((2u.toUByte() + 4u.toUByte()).toUByte(), B_1011.toUByte()),
            Pair((1u.toUByte() + 3u.toUByte()).toUByte(), B_101.toUByte()),
            Pair((1u.toUByte() + 2u.toUByte()).toUByte(), B_11.toUByte()),
            Pair((2u.toUByte() + 2u.toUByte()).toUByte(), B_11.toUByte()),
            Pair((2u.toUByte() + 2u.toUByte()).toUByte(), B_11.toUByte()),
            Pair((3u.toUByte() + 3u.toUByte()).toUByte(), B_101.toUByte()),
            Pair((2u.toUByte() + 3u.toUByte()).toUByte(), B_101.toUByte()),
            Pair((2u.toUByte() + 3u.toUByte()).toUByte(), B_101.toUByte()),
            Pair(2u.toUByte(), B_11.toUByte()),
            Pair((3u.toUByte() + 1u.toUByte()).toUByte(), B_1.toUByte()),
        )
    val d =
        run {
            val repeatElem0 = Elem.zero()
            MutableList(DIGIT_COUNT) { repeatElem0 }
        }
    d[B_1] = a
    val b10 = sqr(d[B_1])
    for (i in B_11 until DIGIT_COUNT) {
        d[i] = mul(d[i - 1], b10)
    }
    val ff = sqrMul(d[B_1111], 0uL + 4uL, d[B_1111])
    val ffff = sqrMul(ff, 0uL + 8uL, ff)
    val ffffffff = sqrMul(ffff, 0uL + 16uL, ffff)
    val ffffffffffffffff = sqrMul(ffffffff, 0uL + 32uL, ffffffff)
    val ffffffffffffffffffffffff = sqrMul(ffffffffffffffff, 0uL + 32uL, ffffffff)
    // ffffffffffffffffffffffffffffffffffffffffffffffff
    val acc = sqrMul(ffffffffffffffffffffffff, 0uL + 96uL, ffffffffffffffffffffffff)
    for ((squarings, digit) in REMAINING_WINDOWS) {
        sqrMulAcc(acc, LeakyWord.from(squarings), d[digit.toInt()])
    }
    return acc
}

internal fun p384ElemSqrMont(r: MutPtr, a: ConstPtr) {
    // Note: Inefficient. Note: Make a dedicated squaring routine.
    run {
        p384ElemMulMont(r, a, a)
    }
}

public expect fun p384ElemMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr)

public expect fun p384PointAdd(r: MutPtr, a: ConstPtr, b: ConstPtr)

public expect fun p384PointMul(r: MutPtr, pScalar: ConstPtr, pX: ConstPtr, pY: ConstPtr)

public expect fun p384ScalarMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr)

// port-lint: source digest/sha2/fallback.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.digest.sha2.fallback

import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.ring.polyfill.slice.aschunks.asChunks
import io.github.kotlinmania.rustlang.core.convert.AsMut
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping
import io.github.kotlinmania.rustlang.core.ops.arith.Add
import io.github.kotlinmania.rustlang.core.ops.arith.AddAssign
import io.github.kotlinmania.rustlang.core.ops.bit.BitAnd
import io.github.kotlinmania.rustlang.core.ops.bit.BitOr
import io.github.kotlinmania.rustlang.core.ops.bit.BitXor
import io.github.kotlinmania.rustlang.core.ops.bit.Not
import io.github.kotlinmania.rustlang.core.ops.bit.Shr
import io.github.kotlinmania.rustlang.core.slice.rotateRight

public fun <W, InputBytes, S : Sha2<S, W, InputBytes>> blockDataOrder(h: List<S>, m: AsChunks<UByte>, blockLen: Int = 0, bytesLen: Int, fromBeBytesSFn: (InputBytes) -> S, zeroWSFn: () -> W): List<S> where W : AsRef<List<S>>, W : AsMut<List<S>> {
    for (M in m.intoIter()) {
        val (m: AsChunks<UByte>, remainder: List<UByte>) = asChunks(m)
        check(remainder.isEmpty())
        // FIPS 180-4 (6.2.2, 6.4.2) Step 1
        //
        // Note(MSRV): Use `val W: [S.from(0); S.ROUNDS]` instead; depends on
        // https://github.com/rust-lang/rust/issues/43408.
        val w = zeroWSFn()
        val w1 = w.asMut()
        (w1.iterMut().zip(m)).forEach({ (wt, mt) ->
            val mt1: InputBytes = mt.into()
            wt = fromBeBytesSFn(mt1)
        })
        for (t in 16 until S.ROUNDS) {
            w1[t] = sigma1(w1[t - 2]) + w1[t - 7] + sigma0(w1[t - 15]) + w1[t - 16]
        }
        // FIPS 180-4 (6.2.2, 6.4.2) Step 2
        var a = h[0]
        var b = h[1]
        var c = h[2]
        var d = h[3]
        var e = h[4]
        var f = h[5]
        var g = h[6]
        var h1 = h[7]
        // FIPS 180-4 (6.2.2, 6.4.2) Step 3
        for ((Kt, Wt) in (
            S.K
                .asRef()
                .iter()
                .zip(w1.iter())
        )) {
            val t1 = h1 + sigma1(e) + ch(e, f, g) + Kt + Wt
            val t2 = sigma0(a) + maj(a, b, c)
            h1 = g
            g = f
            f = e
            e = d + t1
            d = c
            c = b
            b = a
            a = t1 + t2
        }
        // FIPS 180-4 (6.2.2, 6.4.2) Step 4
        h[0] += a
        h[1] += b
        h[2] += c
        h[3] += d
        h[4] += e
        h[5] += f
        h[6] += g
        h[7] += h1
    }
    return h
}

// FIPS 180-4 (4.1.1, 4.1.2, 4.1.3)
public fun <InputBytes, W : Word<W, InputBytes>> ch(x: W, y: W, z: W): W = (x and y) or (x.inv() and z)

// FIPS 180-4 (4.1.1, 4.1.2, 4.1.3)
public fun <InputBytes, W : Word<W, InputBytes>> maj(x: W, y: W, z: W): W = (x and y) or (x and z) or (y and z)

// FIPS 180-4 (4.1.2, 4.1.3)
internal fun <W, InputBytes, S : Sha2<S, W, InputBytes>> sigma0(x: S): S where W : AsRef<List<S>>, W : AsMut<List<S>> = x.rotr(x.BIG_SIGMA_0.first) xor x.rotr(x.BIG_SIGMA_0.second) xor x.rotr(x.BIG_SIGMA_0.third)

// FIPS 180-4 (4.1.2, 4.1.3)
internal fun <W, InputBytes, S : Sha2<S, W, InputBytes>> sigma1(x: S): S where W : AsRef<List<S>>, W : AsMut<List<S>> = x.rotr(x.BIG_SIGMA_1.first) xor x.rotr(x.BIG_SIGMA_1.second) xor x.rotr(x.BIG_SIGMA_1.third)

// Commonality between SHA-1 and SHA-2 words.
public interface Word<T, InputBytes> :
    Add<T, T>,
    AddAssign<T>,
    BitAnd<T, T>,
    BitOr<T, T>,
    Not<T> {
    public val ZERO: T

    public fun fromBeBytes(input: InputBytes): T

    public fun rotr(count: UInt): T
}

/**
 * A SHA-2 input word.
 */
public interface Sha2<T : Sha2<T, W, InputBytes>, out W, InputBytes> :
    Word<T, InputBytes>,
    BitXor<T, T>,
    Shr<Int, T> {
    public val BIG_SIGMA_0: Triple<UInt, UInt, UInt>

    public val BIG_SIGMA_1: Triple<UInt, UInt, UInt>

    public val SMALL_SIGMA_0: Triple<UInt, UInt, Int>

    public val SMALL_SIGMA_1: Triple<UInt, UInt, Int>

    public val ROUNDS: Int

    public fun zeroW(): W

    public val K: W
}

public val ZERO: Wrapping<UInt> = Wrapping(0)

public fun wordFromBeBytesWrappingUInt(input: UByteArray): Wrapping<UInt> =
    Wrapping(
        run {
            val bytesTmp0 = input
            ((bytesTmp0[0].toUInt() shl 24) or (bytesTmp0[1].toUInt() shl 16) or (bytesTmp0[2].toUInt() shl 8) or bytesTmp0[3].toUInt())
        },
    )

public fun Wrapping<UInt>.rotr(count: UInt): Wrapping<UInt> = Wrapping(this.value.rotateRight(count))

// SHA-256
// FIPS 180-4 4.1.2
public val BIG_SIGMA_0: Triple<UInt, UInt, UInt> = Triple(2, 13, 22)

public val BIG_SIGMA_1: Triple<UInt, UInt, UInt> = Triple(6, 11, 25)

public val SMALL_SIGMA_0: Triple<UInt, UInt, Int> = Triple(7, 18, 3)

public val SMALL_SIGMA_1: Triple<UInt, UInt, Int> = Triple(17, 19, 10)

// FIPS 180-4 (6.2.2) Step 1
public val ROUNDS: Int = 64

public fun sha2ZeroWWrappingUInt(): List<Wrapping<UInt>> = List(Wrapping.ROUNDS) { Wrapping.ZERO }

// FIPS 180-4 4.2.2
public val K: List<Wrapping<UInt>> =
    listOf(
        Wrapping(0x428a2f98),
        Wrapping(0x71374491),
        Wrapping(0xb5c0fbcf),
        Wrapping(0xe9b5dba5),
        Wrapping(0x3956c25b),
        Wrapping(0x59f111f1),
        Wrapping(0x923f82a4),
        Wrapping(0xab1c5ed5),
        Wrapping(0xd807aa98),
        Wrapping(0x12835b01),
        Wrapping(0x243185be),
        Wrapping(0x550c7dc3),
        Wrapping(0x72be5d74),
        Wrapping(0x80deb1fe),
        Wrapping(0x9bdc06a7),
        Wrapping(0xc19bf174),
        Wrapping(0xe49b69c1),
        Wrapping(0xefbe4786),
        Wrapping(0x0fc19dc6),
        Wrapping(0x240ca1cc),
        Wrapping(0x2de92c6f),
        Wrapping(0x4a7484aa),
        Wrapping(0x5cb0a9dc),
        Wrapping(0x76f988da),
        Wrapping(0x983e5152),
        Wrapping(0xa831c66d),
        Wrapping(0xb00327c8),
        Wrapping(0xbf597fc7),
        Wrapping(0xc6e00bf3),
        Wrapping(0xd5a79147),
        Wrapping(0x06ca6351),
        Wrapping(0x14292967),
        Wrapping(0x27b70a85),
        Wrapping(0x2e1b2138),
        Wrapping(0x4d2c6dfc),
        Wrapping(0x53380d13),
        Wrapping(0x650a7354),
        Wrapping(0x766a0abb),
        Wrapping(0x81c2c92e),
        Wrapping(0x92722c85),
        Wrapping(0xa2bfe8a1),
        Wrapping(0xa81a664b),
        Wrapping(0xc24b8b70),
        Wrapping(0xc76c51a3),
        Wrapping(0xd192e819),
        Wrapping(0xd6990624),
        Wrapping(0xf40e3585),
        Wrapping(0x106aa070),
        Wrapping(0x19a4c116),
        Wrapping(0x1e376c08),
        Wrapping(0x2748774c),
        Wrapping(0x34b0bcb5),
        Wrapping(0x391c0cb3),
        Wrapping(0x4ed8aa4a),
        Wrapping(0x5b9cca4f),
        Wrapping(0x682e6ff3),
        Wrapping(0x748f82ee),
        Wrapping(0x78a5636f),
        Wrapping(0x84c87814),
        Wrapping(0x8cc70208),
        Wrapping(0x90befffa),
        Wrapping(0xa4506ceb),
        Wrapping(0xbef9a3f7),
        Wrapping(0xc67178f2),
    )

public val ZERO1: Wrapping<ULong> = Wrapping(0)

public fun wordFromBeBytesWrappingULong(input: UByteArray): Wrapping<ULong> =
    Wrapping(
        run {
            val bytesTmp1 = input
            ((bytesTmp1[0].toULong() shl 56) or (bytesTmp1[1].toULong() shl 48) or (bytesTmp1[2].toULong() shl 40) or (bytesTmp1[3].toULong() shl 32) or (bytesTmp1[4].toULong() shl 24) or (bytesTmp1[5].toULong() shl 16) or (bytesTmp1[6].toULong() shl 8) or bytesTmp1[7].toULong())
        },
    )

@kotlin.jvm.JvmName("WrappingRotrOverload2")
public fun Wrapping<ULong>.rotr(count: UInt): Wrapping<ULong> = Wrapping(this.value.rotateRight(count))

// SHA-384 and SHA-512
// FIPS 180-4 4.1.3
public val BIG_SIGMA_01: Triple<UInt, UInt, UInt> = Triple(28, 34, 39)

public val BIG_SIGMA_11: Triple<UInt, UInt, UInt> = Triple(14, 18, 41)

public val SMALL_SIGMA_01: Triple<UInt, UInt, Int> = Triple(1, 8, 7)

public val SMALL_SIGMA_11: Triple<UInt, UInt, Int> = Triple(19, 61, 6)

// FIPS 180-4 (6.4.2) Step 1
public val ROUNDS1: Int = 80

public fun sha2ZeroWWrappingULong(): List<Wrapping<ULong>> = List(Wrapping.ROUNDS) { Wrapping.ZERO }

// FIPS 180-4 4.2.3
public val K1: List<Wrapping<ULong>> =
    listOf(
        Wrapping(0x428a2f98d728ae22),
        Wrapping(0x7137449123ef65cd),
        Wrapping(0xb5c0fbcfec4d3b2fuL),
        Wrapping(0xe9b5dba58189dbbcuL),
        Wrapping(0x3956c25bf348b538),
        Wrapping(0x59f111f1b605d019),
        Wrapping(0x923f82a4af194f9buL),
        Wrapping(0xab1c5ed5da6d8118uL),
        Wrapping(0xd807aa98a3030242uL),
        Wrapping(0x12835b0145706fbe),
        Wrapping(0x243185be4ee4b28c),
        Wrapping(0x550c7dc3d5ffb4e2),
        Wrapping(0x72be5d74f27b896f),
        Wrapping(0x80deb1fe3b1696b1uL),
        Wrapping(0x9bdc06a725c71235uL),
        Wrapping(0xc19bf174cf692694uL),
        Wrapping(0xe49b69c19ef14ad2uL),
        Wrapping(0xefbe4786384f25e3uL),
        Wrapping(0x0fc19dc68b8cd5b5),
        Wrapping(0x240ca1cc77ac9c65),
        Wrapping(0x2de92c6f592b0275),
        Wrapping(0x4a7484aa6ea6e483),
        Wrapping(0x5cb0a9dcbd41fbd4),
        Wrapping(0x76f988da831153b5),
        Wrapping(0x983e5152ee66dfabuL),
        Wrapping(0xa831c66d2db43210uL),
        Wrapping(0xb00327c898fb213fuL),
        Wrapping(0xbf597fc7beef0ee4uL),
        Wrapping(0xc6e00bf33da88fc2uL),
        Wrapping(0xd5a79147930aa725uL),
        Wrapping(0x06ca6351e003826f),
        Wrapping(0x142929670a0e6e70),
        Wrapping(0x27b70a8546d22ffc),
        Wrapping(0x2e1b21385c26c926),
        Wrapping(0x4d2c6dfc5ac42aed),
        Wrapping(0x53380d139d95b3df),
        Wrapping(0x650a73548baf63de),
        Wrapping(0x766a0abb3c77b2a8),
        Wrapping(0x81c2c92e47edaee6uL),
        Wrapping(0x92722c851482353buL),
        Wrapping(0xa2bfe8a14cf10364uL),
        Wrapping(0xa81a664bbc423001uL),
        Wrapping(0xc24b8b70d0f89791uL),
        Wrapping(0xc76c51a30654be30uL),
        Wrapping(0xd192e819d6ef5218uL),
        Wrapping(0xd69906245565a910uL),
        Wrapping(0xf40e35855771202auL),
        Wrapping(0x106aa07032bbd1b8),
        Wrapping(0x19a4c116b8d2d0c8),
        Wrapping(0x1e376c085141ab53),
        Wrapping(0x2748774cdf8eeb99),
        Wrapping(0x34b0bcb5e19b48a8),
        Wrapping(0x391c0cb3c5c95a63),
        Wrapping(0x4ed8aa4ae3418acb),
        Wrapping(0x5b9cca4f7763e373),
        Wrapping(0x682e6ff3d6b2b8a3),
        Wrapping(0x748f82ee5defb2fc),
        Wrapping(0x78a5636f43172f60),
        Wrapping(0x84c87814a1f0ab72uL),
        Wrapping(0x8cc702081a6439ecuL),
        Wrapping(0x90befffa23631e28uL),
        Wrapping(0xa4506cebde82bde9uL),
        Wrapping(0xbef9a3f7b2c67915uL),
        Wrapping(0xc67178f2e372532buL),
        Wrapping(0xca273eceea26619cuL),
        Wrapping(0xd186b8c721c0c207uL),
        Wrapping(0xeada7dd6cde0eb1euL),
        Wrapping(0xf57d4f7fee6ed178uL),
        Wrapping(0x06f067aa72176fba),
        Wrapping(0x0a637dc5a2c898a6),
        Wrapping(0x113f9804bef90dae),
        Wrapping(0x1b710b35131c471b),
        Wrapping(0x28db77f523047d84),
        Wrapping(0x32caab7b40c72493),
        Wrapping(0x3c9ebe0a15c9bebc),
        Wrapping(0x431d67c49c100d4c),
        Wrapping(0x4cc5d4becb3e42b6),
        Wrapping(0x597f299cfc657e2a),
        Wrapping(0x5fcb6fab3ad6faec),
        Wrapping(0x6c44198c4a475817),
    )

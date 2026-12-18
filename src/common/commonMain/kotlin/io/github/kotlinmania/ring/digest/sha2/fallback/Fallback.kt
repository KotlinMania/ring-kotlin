// port-lint: source digest/sha2/fallback.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.digest.sha2.fallback

import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.ring.polyfill.slice.aschunks.asChunks
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.num.rotateRight
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping
import io.github.kotlinmania.rustlang.core.slice.get
import io.github.kotlinmania.rustlang.core.slice.set
import io.github.kotlinmania.rustlang.core.toUsize

public fun blockDataOrderWrappingU32(upperH: MutableList<Wrapping<UInt>>, m: AsChunks<UByte>, blockLen: Usize): MutableList<Wrapping<UInt>> {
    val upperH1 = upperH.toMutableList()
    for (m1 in m.intoIter()) {
        val (m2: AsChunks<UByte>, remainder: List<UByte>) = asChunks(m1, 4u.toUsize())
        check(remainder.isEmpty())
        // FIPS 180-4 (6.2.2, 6.4.2) Step 1
        //
        // Note(MSRV): Use `val W: [S.from(0); S.ROUNDS]` instead; depends on
        // https://github.com/rust-lang/rust/issues/43408.
        val w = sha2ZeroWWrappingU32().toMutableList()
        val w1 = w
        run {
            val zipIter1 = m2.iterator()
            for (i in w1.indices) {
                if (!zipIter1.hasNext()) break
                val mt = zipIter1.next()
                val mt1: UByteArray = mt.toUByteArray()
                w1[i] = wordFromBeBytesWrappingU32(mt1)
            }
        }
        for (t in 16u.toUsize() until SHA2_ROUNDS_WRAPPING_U32) {
            w1[t] = Wrapping(((sigma1WrappingU32(w1[t - 2u]).value + w1[t - 7u].value) + sigma0WrappingU32(w1[t - 15u]).value) + w1[t - 16u].value)
        }
        // FIPS 180-4 (6.2.2, 6.4.2) Step 2
        var a = upperH1[0]
        var b = upperH1[1]
        var c = upperH1[2]
        var d = upperH1[3]
        var e = upperH1[4]
        var f = upperH1[5]
        var g = upperH1[6]
        var h = upperH1[7]
        // FIPS 180-4 (6.2.2, 6.4.2) Step 3
        for ((kt, wt) in (SHA2_K_WRAPPING_U32.zip(w1))) {
            val t1 = Wrapping((((h.value + upperSigma1WrappingU32(e).value) + chWrappingU32(e, f, g).value) + kt.value) + wt.value)
            val t2 = Wrapping(upperSigma0WrappingU32(a).value + majWrappingU32(a, b, c).value)
            h = g
            g = f
            f = e
            e = Wrapping(d.value + t1.value)
            d = c
            c = b
            b = a
            a = Wrapping(t1.value + t2.value)
        }
        // FIPS 180-4 (6.2.2, 6.4.2) Step 4
        upperH1[0] = Wrapping(upperH1[0].value + a.value)
        upperH1[1] = Wrapping(upperH1[1].value + b.value)
        upperH1[2] = Wrapping(upperH1[2].value + c.value)
        upperH1[3] = Wrapping(upperH1[3].value + d.value)
        upperH1[4] = Wrapping(upperH1[4].value + e.value)
        upperH1[5] = Wrapping(upperH1[5].value + f.value)
        upperH1[6] = Wrapping(upperH1[6].value + g.value)
        upperH1[7] = Wrapping(upperH1[7].value + h.value)
    }
    return upperH1
}

public fun blockDataOrderWrappingU64(upperH: MutableList<Wrapping<ULong>>, m: AsChunks<UByte>, blockLen: Usize): MutableList<Wrapping<ULong>> {
    val upperH1 = upperH.toMutableList()
    for (m1 in m.intoIter()) {
        val (m2: AsChunks<UByte>, remainder: List<UByte>) = asChunks(m1, 8u.toUsize())
        check(remainder.isEmpty())
        val w = sha2ZeroWWrappingU64().toMutableList()
        val w1 = w
        run {
            val zipIter1 = m2.iterator()
            for (i in w1.indices) {
                if (!zipIter1.hasNext()) break
                val mt = zipIter1.next()
                val mt1: UByteArray = mt.toUByteArray()
                w1[i] = wordFromBeBytesWrappingU64(mt1)
            }
        }
        for (t in 16u.toUsize() until SHA2_ROUNDS_WRAPPING_U64) {
            w1[t] = Wrapping(((sigma1WrappingU64(w1[t - 2u]).value + w1[t - 7u].value) + sigma0WrappingU64(w1[t - 15u]).value) + w1[t - 16u].value)
        }
        var a = upperH1[0]
        var b = upperH1[1]
        var c = upperH1[2]
        var d = upperH1[3]
        var e = upperH1[4]
        var f = upperH1[5]
        var g = upperH1[6]
        var h = upperH1[7]
        for ((kt, wt) in (SHA2_K_WRAPPING_U64.zip(w1))) {
            val t1 = Wrapping((((h.value + upperSigma1WrappingU64(e).value) + chWrappingU64(e, f, g).value) + kt.value) + wt.value)
            val t2 = Wrapping(upperSigma0WrappingU64(a).value + majWrappingU64(a, b, c).value)
            h = g
            g = f
            f = e
            e = Wrapping(d.value + t1.value)
            d = c
            c = b
            b = a
            a = Wrapping(t1.value + t2.value)
        }
        upperH1[0] = Wrapping(upperH1[0].value + a.value)
        upperH1[1] = Wrapping(upperH1[1].value + b.value)
        upperH1[2] = Wrapping(upperH1[2].value + c.value)
        upperH1[3] = Wrapping(upperH1[3].value + d.value)
        upperH1[4] = Wrapping(upperH1[4].value + e.value)
        upperH1[5] = Wrapping(upperH1[5].value + f.value)
        upperH1[6] = Wrapping(upperH1[6].value + g.value)
        upperH1[7] = Wrapping(upperH1[7].value + h.value)
    }
    return upperH1
}

// FIPS 180-4 (4.1.1, 4.1.2, 4.1.3)
public fun chWrappingU32(x: Wrapping<UInt>, y: Wrapping<UInt>, z: Wrapping<UInt>): Wrapping<UInt> = Wrapping((x.value and y.value) or (x.value.inv() and z.value))

public fun chWrappingU64(x: Wrapping<ULong>, y: Wrapping<ULong>, z: Wrapping<ULong>): Wrapping<ULong> = Wrapping((x.value and y.value) or (x.value.inv() and z.value))

// FIPS 180-4 (4.1.1, 4.1.2, 4.1.3)
public fun majWrappingU32(x: Wrapping<UInt>, y: Wrapping<UInt>, z: Wrapping<UInt>): Wrapping<UInt> = Wrapping(((x.value and y.value) or (x.value and z.value)) or (y.value and z.value))

public fun majWrappingU64(x: Wrapping<ULong>, y: Wrapping<ULong>, z: Wrapping<ULong>): Wrapping<ULong> = Wrapping(((x.value and y.value) or (x.value and z.value)) or (y.value and z.value))

// FIPS 180-4 (4.1.2, 4.1.3)
internal fun upperSigma0WrappingU32(x: Wrapping<UInt>): Wrapping<UInt> = Wrapping((wordRotrWrappingU32(x, SHA2_BIG_SIGMA_0_WRAPPING_U32.first).value xor wordRotrWrappingU32(x, SHA2_BIG_SIGMA_0_WRAPPING_U32.second).value) xor wordRotrWrappingU32(x, SHA2_BIG_SIGMA_0_WRAPPING_U32.third).value)

internal fun upperSigma0WrappingU64(x: Wrapping<ULong>): Wrapping<ULong> = Wrapping((wordRotrWrappingU64(x, SHA2_BIG_SIGMA_0_WRAPPING_U64.first).value xor wordRotrWrappingU64(x, SHA2_BIG_SIGMA_0_WRAPPING_U64.second).value) xor wordRotrWrappingU64(x, SHA2_BIG_SIGMA_0_WRAPPING_U64.third).value)

// FIPS 180-4 (4.1.2, 4.1.3)
internal fun upperSigma1WrappingU32(x: Wrapping<UInt>): Wrapping<UInt> = Wrapping((wordRotrWrappingU32(x, SHA2_BIG_SIGMA_1_WRAPPING_U32.first).value xor wordRotrWrappingU32(x, SHA2_BIG_SIGMA_1_WRAPPING_U32.second).value) xor wordRotrWrappingU32(x, SHA2_BIG_SIGMA_1_WRAPPING_U32.third).value)

internal fun upperSigma1WrappingU64(x: Wrapping<ULong>): Wrapping<ULong> = Wrapping((wordRotrWrappingU64(x, SHA2_BIG_SIGMA_1_WRAPPING_U64.first).value xor wordRotrWrappingU64(x, SHA2_BIG_SIGMA_1_WRAPPING_U64.second).value) xor wordRotrWrappingU64(x, SHA2_BIG_SIGMA_1_WRAPPING_U64.third).value)

// FIPS 180-4 (4.1.2, 4.1.3)
internal fun sigma0WrappingU32(x: Wrapping<UInt>): Wrapping<UInt> = Wrapping((wordRotrWrappingU32(x, SHA2_SMALL_SIGMA_0_WRAPPING_U32.first).value xor wordRotrWrappingU32(x, SHA2_SMALL_SIGMA_0_WRAPPING_U32.second).value) xor (x.value shr SHA2_SMALL_SIGMA_0_WRAPPING_U32.third.toInt()))

internal fun sigma0WrappingU64(x: Wrapping<ULong>): Wrapping<ULong> = Wrapping((wordRotrWrappingU64(x, SHA2_SMALL_SIGMA_0_WRAPPING_U64.first).value xor wordRotrWrappingU64(x, SHA2_SMALL_SIGMA_0_WRAPPING_U64.second).value) xor (x.value shr SHA2_SMALL_SIGMA_0_WRAPPING_U64.third.toInt()))

// FIPS 180-4 (4.1.2, 4.1.3)
internal fun sigma1WrappingU32(x: Wrapping<UInt>): Wrapping<UInt> = Wrapping((wordRotrWrappingU32(x, SHA2_SMALL_SIGMA_1_WRAPPING_U32.first).value xor wordRotrWrappingU32(x, SHA2_SMALL_SIGMA_1_WRAPPING_U32.second).value) xor (x.value shr SHA2_SMALL_SIGMA_1_WRAPPING_U32.third.toInt()))

internal fun sigma1WrappingU64(x: Wrapping<ULong>): Wrapping<ULong> = Wrapping((wordRotrWrappingU64(x, SHA2_SMALL_SIGMA_1_WRAPPING_U64.first).value xor wordRotrWrappingU64(x, SHA2_SMALL_SIGMA_1_WRAPPING_U64.second).value) xor (x.value shr SHA2_SMALL_SIGMA_1_WRAPPING_U64.third.toInt()))

// FIPS 180-4 4.1.2
public val SHA2_BIG_SIGMA_0_WRAPPING_U32: Triple<UInt, UInt, UInt> = Triple(2u, 13u, 22u)

// Commonality between SHA-1 and SHA-2 words.
public fun wordFromBeBytesWrappingU32(input: UByteArray): Wrapping<UInt> =
    Wrapping(
        run {
            val bytesTmp0 = input
            ((bytesTmp0[0].toUInt() shl 24) or (bytesTmp0[1].toUInt() shl 16) or (bytesTmp0[2].toUInt() shl 8) or bytesTmp0[3].toUInt())
        },
    )

public fun wordRotrWrappingU32(value: Wrapping<UInt>, count: UInt): Wrapping<UInt> = Wrapping(value.value.rotateRight(count))

public val SHA2_BIG_SIGMA_1_WRAPPING_U32: Triple<UInt, UInt, UInt> = Triple(6u, 11u, 25u)

public val SHA2_SMALL_SIGMA_0_WRAPPING_U32: Triple<UInt, UInt, Usize> = Triple(7u, 18u, 3u.toUsize())

public val SHA2_SMALL_SIGMA_1_WRAPPING_U32: Triple<UInt, UInt, Usize> = Triple(17u, 19u, 10u.toUsize())

// FIPS 180-4 (6.2.2) Step 1
public val SHA2_ROUNDS_WRAPPING_U32: Usize = 64u.toUsize()

// FIPS 180-4 4.1.3
public val SHA2_BIG_SIGMA_0_WRAPPING_U64: Triple<UInt, UInt, UInt> = Triple(28u, 34u, 39u)

public fun sha2ZeroWWrappingU32(): MutableList<Wrapping<UInt>> = MutableList(SHA2_ROUNDS_WRAPPING_U32.toIndex()) { WORD_ZERO_WRAPPING_U32 }

public val SHA2_BIG_SIGMA_1_WRAPPING_U64: Triple<UInt, UInt, UInt> = Triple(14u, 18u, 41u)

public val SHA2_SMALL_SIGMA_0_WRAPPING_U64: Triple<UInt, UInt, Usize> = Triple(1u, 8u, 7u.toUsize())

public fun wordFromBeBytesWrappingU64(input: UByteArray): Wrapping<ULong> =
    Wrapping(
        run {
            val bytesTmp1 = input
            ((bytesTmp1[0].toULong() shl 56) or (bytesTmp1[1].toULong() shl 48) or (bytesTmp1[2].toULong() shl 40) or (bytesTmp1[3].toULong() shl 32) or (bytesTmp1[4].toULong() shl 24) or (bytesTmp1[5].toULong() shl 16) or (bytesTmp1[6].toULong() shl 8) or bytesTmp1[7].toULong())
        },
    )

public fun wordRotrWrappingU64(value: Wrapping<ULong>, count: UInt): Wrapping<ULong> = Wrapping(value.value.rotateRight(count))

public val SHA2_SMALL_SIGMA_1_WRAPPING_U64: Triple<UInt, UInt, Usize> = Triple(19u, 61u, 6u.toUsize())

// FIPS 180-4 (6.4.2) Step 1
public val SHA2_ROUNDS_WRAPPING_U64: Usize = 80u.toUsize()

public val WORD_ZERO_WRAPPING_U32: Wrapping<UInt> = Wrapping(0u)

// FIPS 180-4 4.2.2
public val SHA2_K_WRAPPING_U32: MutableList<Wrapping<UInt>> =
    mutableListOf(
        Wrapping(0x428a2f98u),
        Wrapping(0x71374491u),
        Wrapping(0xb5c0fbcfu),
        Wrapping(0xe9b5dba5u),
        Wrapping(0x3956c25bu),
        Wrapping(0x59f111f1u),
        Wrapping(0x923f82a4u),
        Wrapping(0xab1c5ed5u),
        Wrapping(0xd807aa98u),
        Wrapping(0x12835b01u),
        Wrapping(0x243185beu),
        Wrapping(0x550c7dc3u),
        Wrapping(0x72be5d74u),
        Wrapping(0x80deb1feu),
        Wrapping(0x9bdc06a7u),
        Wrapping(0xc19bf174u),
        Wrapping(0xe49b69c1u),
        Wrapping(0xefbe4786u),
        Wrapping(0x0fc19dc6u),
        Wrapping(0x240ca1ccu),
        Wrapping(0x2de92c6fu),
        Wrapping(0x4a7484aau),
        Wrapping(0x5cb0a9dcu),
        Wrapping(0x76f988dau),
        Wrapping(0x983e5152u),
        Wrapping(0xa831c66du),
        Wrapping(0xb00327c8u),
        Wrapping(0xbf597fc7u),
        Wrapping(0xc6e00bf3u),
        Wrapping(0xd5a79147u),
        Wrapping(0x06ca6351u),
        Wrapping(0x14292967u),
        Wrapping(0x27b70a85u),
        Wrapping(0x2e1b2138u),
        Wrapping(0x4d2c6dfcu),
        Wrapping(0x53380d13u),
        Wrapping(0x650a7354u),
        Wrapping(0x766a0abbu),
        Wrapping(0x81c2c92eu),
        Wrapping(0x92722c85u),
        Wrapping(0xa2bfe8a1u),
        Wrapping(0xa81a664bu),
        Wrapping(0xc24b8b70u),
        Wrapping(0xc76c51a3u),
        Wrapping(0xd192e819u),
        Wrapping(0xd6990624u),
        Wrapping(0xf40e3585u),
        Wrapping(0x106aa070u),
        Wrapping(0x19a4c116u),
        Wrapping(0x1e376c08u),
        Wrapping(0x2748774cu),
        Wrapping(0x34b0bcb5u),
        Wrapping(0x391c0cb3u),
        Wrapping(0x4ed8aa4au),
        Wrapping(0x5b9cca4fu),
        Wrapping(0x682e6ff3u),
        Wrapping(0x748f82eeu),
        Wrapping(0x78a5636fu),
        Wrapping(0x84c87814u),
        Wrapping(0x8cc70208u),
        Wrapping(0x90befffau),
        Wrapping(0xa4506cebu),
        Wrapping(0xbef9a3f7u),
        Wrapping(0xc67178f2u),
    )

public val WORD_ZERO_WRAPPING_U64: Wrapping<ULong> = Wrapping(0uL)

public fun sha2ZeroWWrappingU64(): MutableList<Wrapping<ULong>> = MutableList(SHA2_ROUNDS_WRAPPING_U64.toIndex()) { WORD_ZERO_WRAPPING_U64 }

// FIPS 180-4 4.2.3
public val SHA2_K_WRAPPING_U64: MutableList<Wrapping<ULong>> =
    mutableListOf(
        Wrapping(0x428a2f98d728ae22uL),
        Wrapping(0x7137449123ef65cduL),
        Wrapping(0xb5c0fbcfec4d3b2fuL),
        Wrapping(0xe9b5dba58189dbbcuL),
        Wrapping(0x3956c25bf348b538uL),
        Wrapping(0x59f111f1b605d019uL),
        Wrapping(0x923f82a4af194f9buL),
        Wrapping(0xab1c5ed5da6d8118uL),
        Wrapping(0xd807aa98a3030242uL),
        Wrapping(0x12835b0145706fbeuL),
        Wrapping(0x243185be4ee4b28cuL),
        Wrapping(0x550c7dc3d5ffb4e2uL),
        Wrapping(0x72be5d74f27b896fuL),
        Wrapping(0x80deb1fe3b1696b1uL),
        Wrapping(0x9bdc06a725c71235uL),
        Wrapping(0xc19bf174cf692694uL),
        Wrapping(0xe49b69c19ef14ad2uL),
        Wrapping(0xefbe4786384f25e3uL),
        Wrapping(0x0fc19dc68b8cd5b5uL),
        Wrapping(0x240ca1cc77ac9c65uL),
        Wrapping(0x2de92c6f592b0275uL),
        Wrapping(0x4a7484aa6ea6e483uL),
        Wrapping(0x5cb0a9dcbd41fbd4uL),
        Wrapping(0x76f988da831153b5uL),
        Wrapping(0x983e5152ee66dfabuL),
        Wrapping(0xa831c66d2db43210uL),
        Wrapping(0xb00327c898fb213fuL),
        Wrapping(0xbf597fc7beef0ee4uL),
        Wrapping(0xc6e00bf33da88fc2uL),
        Wrapping(0xd5a79147930aa725uL),
        Wrapping(0x06ca6351e003826fuL),
        Wrapping(0x142929670a0e6e70uL),
        Wrapping(0x27b70a8546d22ffcuL),
        Wrapping(0x2e1b21385c26c926uL),
        Wrapping(0x4d2c6dfc5ac42aeduL),
        Wrapping(0x53380d139d95b3dfuL),
        Wrapping(0x650a73548baf63deuL),
        Wrapping(0x766a0abb3c77b2a8uL),
        Wrapping(0x81c2c92e47edaee6uL),
        Wrapping(0x92722c851482353buL),
        Wrapping(0xa2bfe8a14cf10364uL),
        Wrapping(0xa81a664bbc423001uL),
        Wrapping(0xc24b8b70d0f89791uL),
        Wrapping(0xc76c51a30654be30uL),
        Wrapping(0xd192e819d6ef5218uL),
        Wrapping(0xd69906245565a910uL),
        Wrapping(0xf40e35855771202auL),
        Wrapping(0x106aa07032bbd1b8uL),
        Wrapping(0x19a4c116b8d2d0c8uL),
        Wrapping(0x1e376c085141ab53uL),
        Wrapping(0x2748774cdf8eeb99uL),
        Wrapping(0x34b0bcb5e19b48a8uL),
        Wrapping(0x391c0cb3c5c95a63uL),
        Wrapping(0x4ed8aa4ae3418acbuL),
        Wrapping(0x5b9cca4f7763e373uL),
        Wrapping(0x682e6ff3d6b2b8a3uL),
        Wrapping(0x748f82ee5defb2fcuL),
        Wrapping(0x78a5636f43172f60uL),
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
        Wrapping(0x06f067aa72176fbauL),
        Wrapping(0x0a637dc5a2c898a6uL),
        Wrapping(0x113f9804bef90daeuL),
        Wrapping(0x1b710b35131c471buL),
        Wrapping(0x28db77f523047d84uL),
        Wrapping(0x32caab7b40c72493uL),
        Wrapping(0x3c9ebe0a15c9bebcuL),
        Wrapping(0x431d67c49c100d4cuL),
        Wrapping(0x4cc5d4becb3e42b6uL),
        Wrapping(0x597f299cfc657e2auL),
        Wrapping(0x5fcb6fab3ad6faecuL),
        Wrapping(0x6c44198c4a475817uL),
    )

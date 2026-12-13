// port-lint: source aead/gcm/fallback.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.fallback

import io.github.kotlinmania.ring.BlockLen
import io.github.kotlinmania.ring.aead.gcm.UpdateBlock
import io.github.kotlinmania.ring.aead.gcm.UpdateBlocks
import io.github.kotlinmania.ring.aead.gcm.ffi.KeyValue
import io.github.kotlinmania.ring.aead.gcm.ffi.U128
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.convert.num.from
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.num.wrappingSub
import io.github.kotlinmania.rustlang.core.slice.copyFromSlice
import io.github.kotlinmania.rustlang.core.slice.splitAtMut

public open class Key(
    public var h: U128,
) : UpdateBlock,
    UpdateBlocks {
    public open fun clone(): Key = Key(h)

    public override fun updateBlock(xi: Xi, a: UByteArray) {
        xi.bitxorAssign(a)
        gmult(xi, this.h)
    }

    public override fun updateBlocks(xi: Xi, input: AsChunks<UByte>) {
        ghash(xi, this.h, input)
    }

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Key> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Key",
                    fields =
                        listOf(
                            FieldSpec("h", 16L, 16L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Key(
                        (PrimitiveLayouts.U128).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.U128).writeNative(addr, value.h)
                },
            )

        public fun typeLayout(): StructTypeLayout<Key> = TYPE_LAYOUT

        public fun new(value: KeyValue): Key = Key(h = init(value))
    }
}

internal fun gcmMul64Nohw(a: ULong, b: ULong): Pair<ULong, ULong> {
    fun lo(a1: U128): ULong = a1.toULong()
    fun hi(a1: U128): ULong = lo(a1 shr 64)
    fun mul(a1: ULong, b1: ULong): U128 = U128.from(a1) * U128.from(b1)
    // One term every four bits means the largest term is 64/4 = 16, which barely
    // overflows into the next term. Using one term every five bits would cost 25
    // multiplications instead of 16. It is faster to mask off the bottom four
    // bits of |a|, giving a largest term of 60/4 = 15, and apply the bottom bits
    // separately.
    val a0 = a and 0x1111111111111110uL
    val a1 = a and 0x2222222222222220uL
    val a2 = a and 0x4444444444444440uL
    val a3 = a and 0x8888888888888880uL
    val b0 = b and 0x1111111111111111uL
    val b1 = b and 0x2222222222222222uL
    val b2 = b and 0x4444444444444444uL
    val b3 = b and 0x8888888888888888uL
    val c0 = mul(a0, b0) xor mul(a1, b3) xor mul(a2, b2) xor mul(a3, b1)
    val c1 = mul(a0, b1) xor mul(a1, b0) xor mul(a2, b3) xor mul(a3, b2)
    val c2 = mul(a0, b2) xor mul(a1, b1) xor mul(a2, b0) xor mul(a3, b3)
    val c3 = mul(a0, b3) xor mul(a1, b2) xor mul(a2, b1) xor mul(a3, b0)
    // Multiply the bottom four bits of |a| with |b|.
    val a0Mask = 0uL.wrappingSub(a and 1uL)
    val a1Mask = 0uL.wrappingSub((a shr 1) and 1uL)
    val a2Mask = 0uL.wrappingSub((a shr 2) and 1uL)
    val a3Mask = 0uL.wrappingSub((a shr 3) and 1uL)
    val extra = U128.from(a0Mask and b) xor (U128.from(a1Mask and b) shl 1) xor (U128.from(a2Mask and b) shl 2) xor (U128.from(a3Mask and b) shl 3)
    val lo = (lo(c0) and 0x1111111111111111uL) xor (lo(c1) and 0x2222222222222222uL) xor (lo(c2) and 0x4444444444444444uL) xor (lo(c3) and 0x8888888888888888uL) xor lo(extra)
    val hi = (hi(c0) and 0x1111111111111111uL) xor (hi(c1) and 0x2222222222222222uL) xor (hi(c2) and 0x4444444444444444uL) xor (hi(c3) and 0x8888888888888888uL) xor hi(extra)
    return Pair(lo, hi)
}

internal fun init(value: KeyValue): U128 {
    val xi = value.intoInner()
    // We implement GHASH in terms of POLYVAL, as described in RFC 8452. This
    // avoids a shift by 1 in the multiplication, needed to account for bit
    // reversal losing a bit after multiplication, that is,
    // rev128(X) * rev128(Y) = rev255(X*Y).
    //
    // Per Appendix A, we run mulXPolyval. Note this is the same transformation
    // applied by |gcmInitClmul|, etc. Note |Xi| has already been byteswapped.
    //
    // See also slide 16 of
    // https://crypto.stanford.edu/RealWorldCrypto/slides/gueron.pdf
    var lo = xi[1]
    var hi = xi[0]
    var carry = hi shr 63
    carry = 0uL.wrappingSub(carry)
    hi = hi shl 1
    hi = hi or (lo shr 63)
    lo = lo shl 1
    // The irreducible polynomial is 1 + x^121 + x^126 + x^127 + x^128, so we
    // conditionally add 0xc200...0001.
    lo = lo xor (carry and 1uL)
    hi = hi xor (carry and 0xc200000000000000uL)
    // This implementation does not use the rest of |Htable|.
    return U128(hi = hi, lo = lo)
}

internal fun gcmPolyvalNohw(xi: ULongArray, h: U128) {
    var xi1 = xi
    // Karatsuba multiplication. The product of |Xi| and |H| is stored in |r0|
    // through |r3|. Note there is no byte or bit reversal because we are
    // evaluating POLYVAL.
    var (r0, r1) = gcmMul64Nohw(xi1[0], h.lo)
    var (r2, r3) = gcmMul64Nohw(xi1[1], h.hi)
    var (mid0, mid1) = gcmMul64Nohw(xi1[0] xor xi1[1], h.hi xor h.lo)
    mid0 = mid0 xor (r0 xor r2)
    mid1 = mid1 xor (r1 xor r3)
    r2 = r2 xor mid1
    r1 = r1 xor mid0
    // Now we multiply our 256-bit result by x^-128 and reduce. |r2| and
    // |r3| shifts into position and we must multiply |r0| and |r1| by x^-128. We
    // have:
    //
    // 1 = x^121 + x^126 + x^127 + x^128
    // x^-128 = x^-7 + x^-2 + x^-1 + 1
    //
    // This is the GHASH reduction step, but with bits flowing in reverse.
    // The x^-7, x^-2, and x^-1 terms shift bits past x^0, which would require
    // another reduction steps. Instead, we gather the excess bits, incorporate
    // them into |r0| and |r1| and reduce once. See slides 17-19
    // of https://crypto.stanford.edu/RealWorldCrypto/slides/gueron.pdf.
    r1 = r1 xor ((r0 shl 63) xor (r0 shl 62) xor (r0 shl 57))
    // 1
    r2 = r2 xor r0
    r3 = r3 xor r1
    // x^-1
    r2 = r2 xor (r0 shr 1)
    r2 = r2 xor (r1 shl 63)
    r3 = r3 xor (r1 shr 1)
    // x^-2
    r2 = r2 xor (r0 shr 2)
    r2 = r2 xor (r1 shl 62)
    r3 = r3 xor (r1 shr 2)
    // x^-7
    r2 = r2 xor (r0 shr 7)
    r2 = r2 xor (r1 shl 57)
    r3 = r3 xor (r1 shr 7)
    xi1 = ulongArrayOf(r2, r3)
}

internal fun gmult(xi: Xi, h: U128) {
    withSwappedXi(xi, { swapped ->
        gcmPolyvalNohw(swapped, h)
    })
}

internal fun ghash(xi: Xi, h: U128, input: AsChunks<UByte>) {
    withSwappedXi(xi, { swapped ->
        input.intoIter().forEach({ input1 ->
            val input2 = input1.arraySplitMap(ULong::fromBeBytes)
            swapped[0] = swapped[0] xor input2[1]
            swapped[1] = swapped[1] xor input2[0]
            gcmPolyvalNohw(swapped, h)
        })
    })
}

internal fun withSwappedXi(destructuredArg0: Xi, f: (ULongArray) -> Unit) {
    val xi = destructuredArg0.value
    val unswapped: ULongArray = xi.arraySplitMap(ULong::fromBeBytes)
    val swapped: ULongArray = ulongArrayOf(unswapped[1], unswapped[0])
    f(swapped)
    val (xi0, xi1) = xi.splitAtMut(BlockLen / 2)
    xi0.copyFromSlice(ULong.toBeBytes(swapped[1]))
    xi1.copyFromSlice(ULong.toBeBytes(swapped[0]))
}

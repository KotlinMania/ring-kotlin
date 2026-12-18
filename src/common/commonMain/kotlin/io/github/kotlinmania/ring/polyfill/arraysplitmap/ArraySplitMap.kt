// port-lint: source polyfill/array_split_map.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.polyfill.arraysplitmap

// Copyright 2023 Brian Smith.
//
// Permission to use, copy, modify, and/or distribute this software for any
// purpose with or without fee is hereby granted, provided that the above
// copyright notice and this permission notice appear in all copies.
//
// THE SOFTWARE IS PROVIDED "AS IS" AND THE AUTHOR DISCLAIMS ALL WARRANTIES
// WITH REGARD TO THIS SOFTWARE INCLUDING ALL IMPLIED WARRANTIES OF
// MERCHANTABILITY AND FITNESS. IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY
// SPECIAL, DIRECT, INDIRECT, OR CONSEQUENTIAL DAMAGES OR ANY DAMAGES
// WHATSOEVER RESULTING FROM LOSS OF USE, DATA OR PROFITS, WHETHER IN AN ACTION
// OF CONTRACT, NEGLIGENCE OR OTHER TORTIOUS ACTION, ARISING OUT OF OR IN
// CONNECTION WITH THE USE OR PERFORMANCE OF THIS SOFTWARE.
public interface ArraySplitMap<I, O> {
    public fun arraySplitMap(f: (List<I>) -> O): List<O>
}

public fun <I, O> List<I>.arraySplitMapIOFromIArray12(f: (List<I>) -> O): List<O> {
    val a0 = this[0]
    val a1 = this[1]
    val a2 = this[2]
    val a3 = this[3]
    val b0 = this[4]
    val b1 = this[5]
    val b2 = this[6]
    val b3 = this[7]
    val c0 = this[8]
    val c1 = this[9]
    val c2 = this[10]
    val c3 = this[11]
    return listOf(f(listOf(a0, a1, a2, a3)), f(listOf(b0, b1, b2, b3)), f(listOf(c0, c1, c2, c3)))
}

public fun <I, O> List<I>.arraySplitMapIOFromIArray16(f: (List<I>) -> O): List<O> {
    val a0 = this[0]
    val a1 = this[1]
    val a2 = this[2]
    val a3 = this[3]
    val b0 = this[4]
    val b1 = this[5]
    val b2 = this[6]
    val b3 = this[7]
    val c0 = this[8]
    val c1 = this[9]
    val c2 = this[10]
    val c3 = this[11]
    val d0 = this[12]
    val d1 = this[13]
    val d2 = this[14]
    val d3 = this[15]
    return listOf(f(listOf(a0, a1, a2, a3)), f(listOf(b0, b1, b2, b3)), f(listOf(c0, c1, c2, c3)), f(listOf(d0, d1, d2, d3)))
}

public fun <I, O> List<I>.arraySplitMapIOFromIArray32(f: (List<I>) -> O): List<O> {
    val a0 = this[0]
    val a1 = this[1]
    val a2 = this[2]
    val a3 = this[3]
    val b0 = this[4]
    val b1 = this[5]
    val b2 = this[6]
    val b3 = this[7]
    val c0 = this[8]
    val c1 = this[9]
    val c2 = this[10]
    val c3 = this[11]
    val d0 = this[12]
    val d1 = this[13]
    val d2 = this[14]
    val d3 = this[15]
    val e0 = this[16]
    val e1 = this[17]
    val e2 = this[18]
    val e3 = this[19]
    val f0 = this[20]
    val f1 = this[21]
    val f2 = this[22]
    val f3 = this[23]
    val g0 = this[24]
    val g1 = this[25]
    val g2 = this[26]
    val g3 = this[27]
    val h0 = this[28]
    val h1 = this[29]
    val h2 = this[30]
    val h3 = this[31]
    return listOf(
        f(listOf(a0, a1, a2, a3)),
        f(listOf(b0, b1, b2, b3)),
        f(listOf(c0, c1, c2, c3)),
        f(listOf(d0, d1, d2, d3)),
        f(listOf(e0, e1, e2, e3)),
        f(listOf(f0, f1, f2, f3)),
        f(listOf(g0, g1, g2, g3)),
        f(listOf(h0, h1, h2, h3)),
    )
}

public fun <I, O> List<I>.arraySplitMapIOFromIArray16IOFromIArray16(f: (List<I>) -> O): List<O> {
    val a0 = this[0]
    val a1 = this[1]
    val a2 = this[2]
    val a3 = this[3]
    val a4 = this[4]
    val a5 = this[5]
    val a6 = this[6]
    val a7 = this[7]
    val b0 = this[8]
    val b1 = this[9]
    val b2 = this[10]
    val b3 = this[11]
    val b4 = this[12]
    val b5 = this[13]
    val b6 = this[14]
    val b7 = this[15]
    return listOf(f(listOf(a0, a1, a2, a3, a4, a5, a6, a7)), f(listOf(b0, b1, b2, b3, b4, b5, b6, b7)))
}

public fun arraySplitMapU8x32ToU32x8(array: UByteArray, f: (UByteArray) -> UInt): UIntArray {
    val a0 = array[0]
    val a1 = array[1]
    val a2 = array[2]
    val a3 = array[3]
    val b0 = array[4]
    val b1 = array[5]
    val b2 = array[6]
    val b3 = array[7]
    val c0 = array[8]
    val c1 = array[9]
    val c2 = array[10]
    val c3 = array[11]
    val d0 = array[12]
    val d1 = array[13]
    val d2 = array[14]
    val d3 = array[15]
    val e0 = array[16]
    val e1 = array[17]
    val e2 = array[18]
    val e3 = array[19]
    val f0 = array[20]
    val f1 = array[21]
    val f2 = array[22]
    val f3 = array[23]
    val g0 = array[24]
    val g1 = array[25]
    val g2 = array[26]
    val g3 = array[27]
    val h0 = array[28]
    val h1 = array[29]
    val h2 = array[30]
    val h3 = array[31]
    return uintArrayOf(f(ubyteArrayOf(a0, a1, a2, a3)), f(ubyteArrayOf(b0, b1, b2, b3)), f(ubyteArrayOf(c0, c1, c2, c3)), f(ubyteArrayOf(d0, d1, d2, d3)), f(ubyteArrayOf(e0, e1, e2, e3)), f(ubyteArrayOf(f0, f1, f2, f3)), f(ubyteArrayOf(g0, g1, g2, g3)), f(ubyteArrayOf(h0, h1, h2, h3)))
}

public fun arraySplitMapU8x12ToU32x3(array: UByteArray, f: (UByteArray) -> UInt): UIntArray {
    val a0 = array[0]
    val a1 = array[1]
    val a2 = array[2]
    val a3 = array[3]
    val b0 = array[4]
    val b1 = array[5]
    val b2 = array[6]
    val b3 = array[7]
    val c0 = array[8]
    val c1 = array[9]
    val c2 = array[10]
    val c3 = array[11]
    return uintArrayOf(f(ubyteArrayOf(a0, a1, a2, a3)), f(ubyteArrayOf(b0, b1, b2, b3)), f(ubyteArrayOf(c0, c1, c2, c3)))
}

public fun arraySplitMapU8x16ToU64x2(array: UByteArray, f: (UByteArray) -> ULong): ULongArray {
    val a0 = array[0]
    val a1 = array[1]
    val a2 = array[2]
    val a3 = array[3]
    val a4 = array[4]
    val a5 = array[5]
    val a6 = array[6]
    val a7 = array[7]
    val b0 = array[8]
    val b1 = array[9]
    val b2 = array[10]
    val b3 = array[11]
    val b4 = array[12]
    val b5 = array[13]
    val b6 = array[14]
    val b7 = array[15]
    return ULongArray(2).also { elems0 ->
        elems0[0] = f(ubyteArrayOf(a0, a1, a2, a3, a4, a5, a6, a7))
        elems0[1] = f(ubyteArrayOf(b0, b1, b2, b3, b4, b5, b6, b7))
    }
}

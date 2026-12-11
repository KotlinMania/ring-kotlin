// port-lint: source polyfill/array_split_map.rs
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

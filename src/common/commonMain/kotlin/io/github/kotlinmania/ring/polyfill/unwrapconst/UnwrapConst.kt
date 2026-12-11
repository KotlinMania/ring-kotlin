// port-lint: source polyfill/unwrap_const.rs
package io.github.kotlinmania.ring.polyfill.unwrapconst

// Copyright 2022 Brian Smith.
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

/**
 * Polyfill for `Option.unwrap()` as a const fn; feature `constOption`.
 * https://github.com/rust-lang/rust/issues/67441.
 * Note(MSRV): Replace this with `x.unwrap()`.
 *
 * `T: Copy` avoids "constant functions cannot evaluate destructors."
 */
public fun <T> unwrapConst(x: T?): T =
    if (x != null) {
        val x1 = x
        x1
    } else {
        error("unwrap_const on `None`")
    }

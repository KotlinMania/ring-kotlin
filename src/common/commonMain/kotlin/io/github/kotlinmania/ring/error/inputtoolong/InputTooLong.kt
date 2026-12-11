// port-lint: source error/input_too_long.rs
package io.github.kotlinmania.ring.error.inputtoolong

// Copyright 2024 Brian Smith.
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
public open class InputTooLongError<T>(
    /**
     * Note that this might not actually be the (exact) length of the input,
     * and its units might be lost. For example, it could be any of the
     * following:
     *
     *    * The length in bytes of the entire input.
     *    * The length in bytes of some *part* of the input.
     *    * A bit length.
     *    * A length in terms of "blocks" or other grouping of input values.
     *    * Some intermediate quantity that was used when checking the input
     *      length.
     *    * Some arbitrary value.
     */
    public var impreciseInputLength: T,
) {
    public companion object {
        public fun <T> new(impreciseInputLength: T): InputTooLongError<T> = InputTooLongError(impreciseInputLength = impreciseInputLength)
    }
}

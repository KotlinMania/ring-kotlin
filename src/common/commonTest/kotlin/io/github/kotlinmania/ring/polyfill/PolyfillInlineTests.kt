// port-lint: tests polyfill.rs
package io.github.kotlinmania.ring.polyfill

import io.github.kotlinmania.rustlang.core.Usize

// Polyfills for functionality that will (hopefully) be added to Rust's
// standard library soon.

public class PolyfillInlineTests {
    @kotlin.test.Test
    public fun testUsizeFromU64Saturated() {
        val USIZE_MAX: ULong = u64FromUsize(Usize.MAX_VALUE)
        check(usizeFromU64Saturated(ULong.MIN_VALUE) == Usize.MIN_VALUE)
        check(usizeFromU64Saturated(USIZE_MAX) == Usize.MAX_VALUE)
        check(usizeFromU64Saturated(USIZE_MAX - 1uL) == Usize.MAX_VALUE - 1u)
        if (!(Usize.BITS == 64u)) {
            run {
                check(usizeFromU64Saturated(USIZE_MAX + 1uL) == Usize.MAX_VALUE)
            }
        }
    }
}

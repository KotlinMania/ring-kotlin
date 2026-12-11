// port-lint: tests polyfill.rs
package io.github.kotlinmania.ring.polyfill

// Polyfills for functionality that will (hopefully) be added to Rust's
// standard library soon.

public class PolyfillInlineTests {
    @kotlin.test.Test
    public fun testUsizeFromU64Saturated() {
        val USIZE_MAX: ULong = u64FromUsize(Int.MAX_VALUE)
        check(usizeFromU64Saturated(ULong.MIN_VALUE) == 0)
        check(usizeFromU64Saturated(USIZE_MAX) == Int.MAX_VALUE)
        check(usizeFromU64Saturated(USIZE_MAX - 1uL) == Int.MAX_VALUE - 1)
    }
}

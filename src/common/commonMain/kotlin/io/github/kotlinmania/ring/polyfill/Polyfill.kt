// port-lint: source polyfill.rs
package io.github.kotlinmania.ring.polyfill

// Polyfills for functionality that will (hopefully) be added to Rust's
// standard library soon.

public fun u64FromUsize(x: Int): ULong = x.toULong()

public fun usizeFromU32(x: UInt): Int = x.toInt()

public fun usizeFromU64(x: ULong): Int = x.toInt()

/**
 * const-capable `x.tryInto().unwrapOr(Int.MAX)`
 */
public fun usizeFromU64Saturated(x: ULong): Int {
    val USIZE_MAX: ULong = u64FromUsize(Int.MAX_VALUE)
    return if (x < USIZE_MAX) {
        x.toInt()
    } else {
        Int.MAX_VALUE
    }
}

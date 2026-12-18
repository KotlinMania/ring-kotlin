// port-lint: source polyfill.rs
package io.github.kotlinmania.ring.polyfill

import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.toUsize

// Polyfills for functionality that will (hopefully) be added to Rust's
// standard library soon.

public fun u64FromUsize(x: Usize): ULong = x.toULong()

public fun usizeFromU32(x: UInt): Usize = x.toUsize()

/**
 * const-capable `x.tryInto().unwrapOr(Usize.MAX)`
 */
public fun usizeFromU64Saturated(x: ULong): Usize {
    val USIZE_MAX: ULong = u64FromUsize(Usize.MAX_VALUE)
    return if (x < USIZE_MAX) {
        x.toUsize()
    } else {
        Usize.MAX_VALUE
    }
}

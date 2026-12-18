// port-lint: source polyfill.rs
package io.github.kotlinmania.ring.polyfill

import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.toUsize

// Polyfills for functionality that will (hopefully) be added to Rust's
// standard library soon.

public fun usizeFromU64(x: ULong): Usize = x.toUsize()

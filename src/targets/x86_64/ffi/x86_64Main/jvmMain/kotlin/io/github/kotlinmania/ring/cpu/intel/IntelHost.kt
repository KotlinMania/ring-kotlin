// port-lint: source cpu/intel.rs
package io.github.kotlinmania.ring.cpu.intel

// Limited to x8664-v2 features.
// Note: Add missing x86-64-v3 features if we find real-world use of x86-64-v3.
// Note: Add all features we use.
public actual val STATIC_DETECTED: UInt =
    0u or
        if (false) {
            Sse41.mask()
        } else {
            0u
        } or
        if (false) {
            Ssse3.mask()
        } else {
            0u
        }

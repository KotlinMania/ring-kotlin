// port-lint: source cpu/arm.rs
package io.github.kotlinmania.ring.cpu.arm

import io.github.kotlinmania.ring.cpu.arm.darwin.FORCE_DYNAMIC_DETECTION

public actual val FORCE_DYNAMIC_DETECTION: UInt
    get() = FORCE_DYNAMIC_DETECTION

public actual fun detectFeatures(): UInt =
    io.github.kotlinmania.ring.cpu.arm.darwin
        .detectFeatures()

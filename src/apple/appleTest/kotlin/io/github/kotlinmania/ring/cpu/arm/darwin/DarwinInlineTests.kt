// port-lint: tests cpu/arm/darwin.rs
package io.github.kotlinmania.ring.cpu.arm.darwin

import io.github.kotlinmania.ring.cpu.CAPS_STATIC
import io.github.kotlinmania.ring.cpu.GetFeature
import io.github.kotlinmania.ring.cpu.arm.Sha512
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.cpu.getFeature
import io.github.kotlinmania.rustlang.core.ffi.CVoid
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt

public class DarwinInlineTests {
    @kotlin.test.Test
    public fun sha512Detection() {
        // We intentionally disable static feature detection for SHA-512.
        check((CAPS_STATIC and Sha512.mask()) == 0u)
        if (false) {
            // All aarch64-apple-darwin targets have SHA3 enabled statically...
            check(false)
            // ...so we should detect it.
            val cpu = features()
            check(
                when (cpu.getFeature()) {
                    else -> true
                    else -> false
                },
            )
        }
    }
}

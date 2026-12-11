// port-lint: source cpu/arm/windows.rs
package io.github.kotlinmania.ring.cpu.arm.windows

import io.github.kotlinmania.ring.cpu.CAPS_STATIC
import io.github.kotlinmania.ring.cpu.arm.Aes
import io.github.kotlinmania.ring.cpu.arm.Neon
import io.github.kotlinmania.ring.cpu.arm.PMull
import io.github.kotlinmania.ring.cpu.arm.Sha256
import io.github.kotlinmania.windowssys.win32.system.threading.IsProcessorFeaturePresent
import io.github.kotlinmania.windowssys.windows.win32.system.threading.PF_ARM_V8_CRYPTO_INSTRUCTIONS_AVAILABLE

public val FORCE_DYNAMIC_DETECTION: UInt = 0u

public fun detectFeatures(): UInt {
    // We do not need to check for the presence of NEON, as Armv8-A always has it
    check((CAPS_STATIC and Neon.mask()) == Neon.mask())
    var features = 0u
    val result = IsProcessorFeaturePresent(PF_ARM_V8_CRYPTO_INSTRUCTIONS_AVAILABLE)
    if (result != 0) {
        // These are all covered by one call in Windows
        features = features or Aes.mask()
        features = features or PMull.mask()
        features = features or Sha256.mask()
    }
    return features
}

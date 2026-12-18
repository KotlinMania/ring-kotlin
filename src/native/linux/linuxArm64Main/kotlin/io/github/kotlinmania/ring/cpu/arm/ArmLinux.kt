// port-lint: source cpu/arm.rs
package io.github.kotlinmania.ring.cpu.arm

import io.github.kotlinmania.ring.cpu.arm.linux.FORCE_DYNAMIC_DETECTION

public actual val FORCE_DYNAMIC_DETECTION: UInt
    get() = FORCE_DYNAMIC_DETECTION

public actual fun detectFeatures(): UInt =
    io.github.kotlinmania.ring.cpu.arm.linux
        .detectFeatures()

// Note(MSRV): There is no "pmull" feature listed from
// `rustc - - print cfg - - target = aarch64 - apple - darwin`. Originally ARMv8 tied
// PMULL detection into AES detection, but later versions split it; see
// https://developer.arm.com/downloads/-/exploration-tools/feature-names-for-a-profile
// "Features introduced prior to 2020." Change this to use "pmull" when
// that is supported.
//
// "sha3" is overloaded for both SHA-3 and SHA-512.
public actual val STATIC_DETECTED: UInt by lazy {
    0u or
        (
            if (true) {
                Neon.mask()
            } else {
                0u
            }
        ) or
        (
            if (false) {
                Aes.mask()
            } else {
                0u
            }
        ) or
        (
            if (false) {
                PMull.mask()
            } else {
                0u
            }
        ) or
        (
            if (false) {
                Sha256.mask()
            } else {
                0u
            }
        ) or
        (
            if (false) {
                Sha512.mask()
            } else {
                0u
            }
        )
}

// port-lint: source cpu/arm/linux.rs
package io.github.kotlinmania.ring.cpu.arm.linux

import io.github.kotlinmania.libc.unix.linuxlike.AT_HWCAP
import io.github.kotlinmania.libc.unix.linuxlike.linux.gnu.b64.aarch64.HWCAP_AES
import io.github.kotlinmania.libc.unix.linuxlike.linux.gnu.b64.aarch64.HWCAP_PMULL
import io.github.kotlinmania.libc.unix.linuxlike.linux.gnu.b64.aarch64.HWCAP_SHA2
import io.github.kotlinmania.libc.unix.linuxlike.linux.gnu.b64.aarch64.HWCAP_SHA512
import io.github.kotlinmania.libc.unix.linuxlike.linux.gnu.getauxval
import io.github.kotlinmania.ring.cpu.CAPS_STATIC
import io.github.kotlinmania.ring.cpu.arm.Aes
import io.github.kotlinmania.ring.cpu.arm.Neon
import io.github.kotlinmania.ring.cpu.arm.PMull
import io.github.kotlinmania.ring.cpu.arm.Sha256
import io.github.kotlinmania.ring.cpu.arm.Sha512

// Work around a bug in LLVM/rustc where `- C targetCpu = cortex - a72`--
// and `- C targetCpu = native` on Cortex-A72 Raspberry PI devices in
// particular--enables crypto features even though not all Cortex-A72
// CPUs have crypto features:
//
// `
// $ rustc --print cfg --target=aarch64-unknown-linux-gnu | grep feature
// targetFeature="neon"
// $ rustc --print cfg --target=aarch64-unknown-linux-gnu -C targetCpu=cortex-a72 | grep feature
// targetFeature="aes"
// targetFeature="crc"
// targetFeature="neon"
// targetFeature="pmuv3"
// targetFeature="sha2"
// `
//
// Note/Note(MSRV https://github.com/llvm/llvm-project/issues/90365): This
// workaround is heavy-handed since it forces extra branches for devices that
// have correctly-modeled feature sets, so it should be removed.
public val FORCE_DYNAMIC_DETECTION: UInt by lazy {
    Neon.mask().inv()
}

public fun detectFeatures(): UInt {
    // We do not need to check for the presence of NEON, as Armv8-A always has it
    check((CAPS_STATIC and Neon.mask()) == Neon.mask())
    var features = 0u
    val caps = getauxval(AT_HWCAP)
    if (caps and HWCAP_AES == HWCAP_AES) {
        features = features or Aes.mask()
    }
    if (caps and HWCAP_PMULL == HWCAP_PMULL) {
        features = features or PMull.mask()
    }
    if (caps and HWCAP_SHA2 == HWCAP_SHA2) {
        features = features or Sha256.mask()
    }
    if (caps and HWCAP_SHA512 == HWCAP_SHA512) {
        features = features or Sha512.mask()
    }
    return features
}

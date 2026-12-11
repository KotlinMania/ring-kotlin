// port-lint: source cpu/arm.rs
package io.github.kotlinmania.ring.cpu.arm

import io.github.kotlinmania.ring.cpu.CAPS_STATIC
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.newAfterFeatureFlagsWrittenAndSyncedUnchecked
import io.github.kotlinmania.ring.polyfill.oncecell.race.OnceNonZeroUsize
import io.github.kotlinmania.ring.polyfill.usizeFromU32
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize

// Note: Support ARM64_32; see
// https://github.com/briansmith/ring/issues/1832#issuecomment-1892928147. This also requires
// replacing all `cfg(targetPointerWidth)` logic for non-pointer/reference things
// (`N0`, `Limb`, `LimbMask`, `cryptoWordT` etc.).
public val ASSUMED_POINTER_SIZE: Int = 8

public val ASSUMED_USIZE_SIZE: Unit = check(sizeOf<Int>(typeLayoutT = PrimitiveLayouts.USIZE32) == ASSUMED_POINTER_SIZE)

public val ASSUMED_REF_SIZE: Unit = check(sizeOf<UByte>(typeLayoutT = PrimitiveLayouts.U8) == ASSUMED_POINTER_SIZE)

// To support big-endian, we'd need to make several changes as described in
// https://github.com/briansmith/ring/issues/1832.
public val ASSUMED_ENDIANNESS: Unit = check(true)

public val FORCE_DYNAMIC_DETECTION: UInt = 0u

public fun detectFeatures(): UInt = 0u

public fun getOrInit(): Features {
    fun init(): NonZeroUsize {
        val detected = detect.detectFeatures()
        val filtered =
            (if (false) {
                Neon.mask().inv()
            } else {
                0u
            }) or
                (if (false) {
                    Neon.mask()
                } else {
                    0u
                })
        val detected1 = detected and filtered.inv()
        val merged = CAPS_STATIC or detected1
        val merged1 = usizeFromU32(merged) or (1 shl (Shift.Initialized.value).toInt())
        return NonZeroUsize.new(merged1).unwrap()
        // Can't fail because we just set a bit.
    }
    // SAFETY: This is the only caller. Any concurrent reading doesn't
    // affect the safety of the writing.
    run<NonZeroUsize> { FEATURES.getOrInit(::init) }
    // SAFETY: We initialized the CPU features as required.
    return newAfterFeatureFlagsWrittenAndSyncedUnchecked()
}

public fun get(cpuFeatures: Features): UInt {
    // SAFETY: Since only `getOrInit()` could have created
    // `_cpu_features`, and it only does so after `FEATURES.getOrInit()`,
    // we know we are reading from `FEATURES` after initializing it.
    //
    // Also, 0 means "no features detected" to users, which is designed to
    // be a safe configuration.
    val features = (FEATURES.get()?.let(NonZeroUsize::get) ?: 0)
    // The truncation is lossless, as we set the value with a u32.
    val features1 = features.toUInt()
    return features1
}

public val FEATURES: OnceNonZeroUsize = OnceNonZeroUsize.new()

// Note(MSRV): There is no "pmull" feature listed from
// `rustc - - print cfg - - target = aarch64 - apple - darwin`. Originally ARMv8 tied
// PMULL detection into AES detection, but later versions split it; see
// https://developer.arm.com/downloads/-/exploration-tools/feature-names-for-a-profile
// "Features introduced prior to 2020." Change this to use "pmull" when
// that is supported.
//
// "sha3" is overloaded for both SHA-3 and SHA-512.
public val STATIC_DETECTED: UInt =
    0u or
        (if (false) {
            Neon.mask()
        } else {
            0u
        }) or
        (if (false) {
            Aes.mask()
        } else {
            0u
        }) or
        (if (false) {
            PMull.mask()
        } else {
            0u
        }) or
        (if (false) {
            Sha256.mask()
        } else {
            0u
        }) or
        (if (false) {
            Sha512.mask()
        } else {
            0u
        })

public val AARCH64_HAS_NEON: Unit = check(((CAPS_STATIC and Neon.mask()) == Neon.mask()) || !true)

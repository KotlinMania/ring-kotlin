// port-lint: source cpu/arm/darwin.rs
package io.github.kotlinmania.ring.cpu.arm.darwin

import io.github.kotlinmania.libc.unix.bsd.apple.sysctlbyname
import io.github.kotlinmania.ring.cpu.CAPS_STATIC
import io.github.kotlinmania.ring.cpu.arm.Aes
import io.github.kotlinmania.ring.cpu.arm.Neon
import io.github.kotlinmania.ring.cpu.arm.PMull
import io.github.kotlinmania.ring.cpu.arm.Sha256
import io.github.kotlinmania.ring.cpu.arm.Sha512
import io.github.kotlinmania.ring.polyfill.cstr.Ref
import io.github.kotlinmania.ring.polyfill.cstr.unwrapConstFromBytesWithNul
import io.github.kotlinmania.rustlang.core.ffi.CVoid
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.sizeOfVal
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.cast
import io.github.kotlinmania.rustlang.core.ptr.constptr.mask
import io.github.kotlinmania.rustlang.core.ptr.constptr.read
import io.github.kotlinmania.rustlang.core.ptr.mutptr.cast
import io.github.kotlinmania.rustlang.core.ptr.mutptr.mask
import io.github.kotlinmania.rustlang.core.ptr.mutptr.read
import io.github.kotlinmania.rustlang.core.slice.asPtr

// `
// $ rustc +1.61.0 --print cfg --target=aarch64-apple-ios | grep -E "neon|aes|sha|pmull"
// targetFeature="aes"
// targetFeature="neon"
// targetFeature="sha2"
// $ rustc +1.61.0 --print cfg --target=aarch64-apple-darwin | grep -E "neon|aes|sha|pmull"
// targetFeature="aes"
// targetFeature="neon"
// targetFeature="sha2"
// targetFeature="sha3"
// `
//
// Note/Note(coverage)/Note(size): aarch64-apple-darwin is statically guaranteed to have "sha3" but
// other aarch64-apple-* targets require dynamic detection. Since we don't have test coverage for
// the other targets yet, we wouldn't have a way of testing the dynamic detection if we statically
// enabled `Sha512` for -darwin. So instead, temporarily, we statically ignore the static
// availability of the feature on -darwin so that it runs the dynamic detection.
public val MIN_STATIC_FEATURES: UInt = Neon.mask() or Aes.mask() or Sha256.mask() or PMull.mask()

public val FORCE_DYNAMIC_DETECTION: UInt = MIN_STATIC_FEATURES.inv()

// MSRV: Enforce 1.61.0 onaarch64-apple-*, in particular) prior to. Earlier
// versions of Rust before did not report the AAarch64 CPU features correctly
// for these targets. Cargo.toml specifies `rust - version` but versions before
// Rust 1.56 don't know about it.
public val AARCH64_APPLE_TARGETS_EXPECTED_FEATURES: Unit = check((CAPS_STATIC and MIN_STATIC_FEATURES) == MIN_STATIC_FEATURES)

// Ensure we don't accidentally allow features statically beyond
// `MIN_STATIC_FEATURES` so that dynamic detection is done uniformly for
// all of these targets.
public val AARCH64_APPLE_DARWIN_TARGETS_EXPECTED_FEATURES: Unit = check(CAPS_STATIC == MIN_STATIC_FEATURES)

public fun detectFeatures(): UInt {
    fun detectFeature(name: Ref): Boolean {
        return withStackFrame { stackFrame ->
            val localStorageL59C8 = stackFrame.alloc(PrimitiveLayouts.I32, 0)
            val len = sizeOfVal(localStorageL59C8.read(), typeLayoutT = PrimitiveLayouts.I32)
            val valuePtr = localStorageL59C8.cast()
            // SAFETY: `valuePtr` is a valid pointer to `value` and `len` is the size of `value`.
            val rc = sysctlbyname(name.asPtr(), valuePtr, len, MutPtr(0L), 0)
            // All the conditions are separated so we can observe them in code coverage.
            if (rc != 0) {
                return false
            }
            check(len == sizeOfVal(localStorageL59C8.read(), typeLayoutT = PrimitiveLayouts.I32))
            if (len != sizeOfVal(localStorageL59C8.read(), typeLayoutT = PrimitiveLayouts.I32)) {
                return false
            }
            return localStorageL59C8.read() != 0
        }
    }

    // We do not need to check for the presence of NEON, as Armv8-A always has it
    check((CAPS_STATIC and Neon.mask()) == Neon.mask())

    // Note(MSRV 1.77): Use c"..." literal.
    val SHA512_NAME: Ref = unwrapConstFromBytesWithNul("hw.optional.armv8_2_sha512\u0000".encodeToByteArray())
    var features = 0u
    if (detectFeature(SHA512_NAME)) {
        features = features or Sha512.mask()
    }
    return features
}

// port-lint: source cpu/intel.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.cpu.intel

import io.github.kotlinmania.cfgif.cfgif.cfgIf
import io.github.kotlinmania.ring.cpu.CAPS_STATIC
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.Shift
import io.github.kotlinmania.ring.cpu.Values
import io.github.kotlinmania.ring.cpu.newAfterFeatureFlagsWrittenAndSyncedUnchecked
import io.github.kotlinmania.ring.polyfill.oncecell.race.OnceNonZeroUsize
import io.github.kotlinmania.ring.polyfill.usizeFromU32
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.alignOf
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.ptr.MutRef
import io.github.kotlinmania.rustlang.core.sync.atomic.AtomicU32
import io.github.kotlinmania.rustlang.core.sync.atomic.Ordering
import io.github.kotlinmania.rustlang.core.sync.atomic.store

// TOOD: Support targets that do not have SSE and SSE2 enabled, such as
// x8664-unknown-linux-none. See
// https://github.com/briansmith/ring/issues/1793#issuecomment-1793243725,
// https://github.com/briansmith/ring/issues/1832,
// https://github.com/briansmith/ring/issues/1833.
public val ASSUMES_SSE2: Unit = check(false && false)

public val ASSUMED_POINTER_SIZE: Int = 8

public val ASSUMED_USIZE_SIZE: Unit = check(sizeOf<Int>(typeLayoutT = PrimitiveLayouts.USIZE32) == ASSUMED_POINTER_SIZE)

public val ASSUMED_REF_SIZE: Unit = check(sizeOf<UByte>(typeLayoutT = PrimitiveLayouts.U8) == ASSUMED_POINTER_SIZE)

public val ASSUMED_ENDIANNESS: Unit = check(true)

public fun getOrInit(): Features {
    fun opensslCpuidSetup(out: UIntArray) = getOrInitExternOpensslCpuidSetup(out)
    run<NonZeroUsize> { FEATURES.getOrInit({
        var cpuid = UIntArray(4) { 0u }
        // SAFETY: We assume that it is safe to execute CPUID and XGETBV.
        run {
            opensslCpuidSetup(cpuid)
        }
        val detected = cpuidToCapsAndSetCFlags(cpuid)
        val merged = CAPS_STATIC or detected
        val merged1 = usizeFromU32(merged) or (1 shl (Shift.Initialized.value).toInt())
        NonZeroUsize.new(merged1).unwrap()
    }) }
    // SAFETY: We initialized the CPU features as required.
    // `INIT.callOnce` has `happens - before` semantics.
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

// Limited to x8664-v2 features.
// Note: Add missing x86-64-v3 features if we find real-world use of x86-64-v3.
// Note: Add all features we use.
public val STATIC_DETECTED: UInt =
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

public val FORCE_DYNAMIC_DETECTION: UInt = 0u

internal fun cpuidToCapsAndSetCFlags(cpuid: UIntArray): UInt {
    fun check(leaf: UInt, bit: UInt): Boolean {
        val shifted = 1 shl bit.toInt()
        return (leaf and shifted) == shifted
    }
    check(alignOf<AtomicU32>(typeLayoutT = NativeHandleTypeLayout<AtomicU32>()) == alignOf<UInt>(typeLayoutT = PrimitiveLayouts.U32))
    fun set(out: MutRef<UInt>, shift: Shift) {
        val out1 = out
        val shifted = 1 shl (shift.toUInt()).toInt()
        check((out1).read() and shifted == 0u)
        (out1).let { targetPlace -> var currentValue = targetPlace.read(); currentValue = currentValue or (shifted); targetPlace.write(currentValue) }
        check((out1).read() and shifted == shifted)
    }

    // AMD: "Collectively the SSE1, [...] are referred to as the legacy SSE
    // instructions. All legacy SSE instructions support 128-bit vector
    // operands."
    // Intel: "11.6.2 Checking for Intel SSE and SSE2 Support"
    // We have to assume the prerequisites for SSE/SSE2 are met since we're
    // already almost definitely using SSE registers if these target features
    // are enabled.
    //
    // These also seem to help ensure CMOV support; There doesn't seem to be
    // a `cfg(targetFeature = "cmov")`. It is likely that removing these
    // assertions will remove the requirement for CMOV. With our without
    // CMOV, it is likely that some of our timing side channel prevention does
    // not work. Presumably the people who delete these are verifying that it
    // all works fine.
    check(false)
    check(false)

    // Sometimes people delete the `_SSE_REQUIRED`/`_SSE2_REQUIRED` const
    // assertions in an attempt to support pre-SSE2 32-bit x86 systems. If they
    // do, hopefully they won't delete these redundant assertions, so that
    // x8664 isn't affected.
    check(false)
    check(false)
    return withStackFrame { stackFrame ->
        val isIntel = check(cpuid[0], 30u)
        // Synthesized by `OpensslCpuidSetup`
        // CPUID leaf 1.
        val leaf1Ecx = cpuid[1]
        // Intel: "Structured Extended Feature Flags Enumeration Leaf"
        val (extendedFeaturesEbx, extendedFeaturesEcx) = Pair(cpuid[2], cpuid[3])
        val localStorageL142C4 = stackFrame.alloc(PrimitiveLayouts.U32, 0u)
        // Intel: "12.7.2 Checking for SSSE3 Support"
        // If/when we support dynamic detection of SSE/SSE2, make this conditional
        // on SSE/SSE2.
        if (check(leaf1Ecx, 9u)) {
            set(localStorageL142C4, Shift.Ssse3)
        }
        // Intel: "12.12.2 Checking for Intel SSE4.1 Support"
        // If/when we support dynamic detection of SSE/SSE2, make this conditional
        // on SSE/SSE2.
        // Note: We don't check for SSE3 and we're not sure if it is compatible for
        // us to do so; does AMD advertise SSE3? Note: address this.
        // Note: We don't condition this on SSSE3 being available. Note: address
        // this.
        if (check(leaf1Ecx, 19u)) {
            set(localStorageL142C4, Shift.Sse41)
        }
        // AMD: "The extended SSE instructions include [...]."
        // Intel: "14.3 DETECTION OF INTEL AVX INSTRUCTIONS"
        // `OpensslCpuidSetup` clears this bit when it detects the OS doesn't
        // support AVX state.
        val avxAvailable = check(leaf1Ecx, 28u)
        if (avxAvailable) {
            set(localStorageL142C4, Shift.Avx)
        }
        if (avxAvailable) {
            // The Intel docs don't seem to document the detection. The instruction
            // definitions of the VEX.256 instructions reference the
            // VAES/VPCLMULQDQ features and the documentation for the extended
            // features gives the values. We combine these into one feature because
            // we never use them independently.
            val vaesAvailable = check(extendedFeaturesEcx, 9u)
            val vclmulAvailable = check(extendedFeaturesEcx, 10u)
            if (vaesAvailable && vclmulAvailable) {
                set(localStorageL142C4, Shift.VAesClmul)
            }
        }
        // "14.7.1 Detection of Intel AVX2 Hardware support"
        // Note: We don't condition AVX2 on AVX. Note: Address this.
        // `OpensslCpuidSetup` clears this bit when it detects the OS doesn't
        // support AVX state.
        if (check(extendedFeaturesEbx, 5u)) {
            val AVX2_AVAILABLE: AtomicU32 = cpuidToCapsAndSetCFlagsExternAVX2_AVAILABLE
            set(localStorageL142C4, Shift.Avx2)
            // SAFETY: The C code only reads `avx2Available`, and its reads are
            // synchronized through the `OnceNonZeroUsize` Acquire/Release
            // semantics as we ensure we have a `cpu.Features` instance before
            // calling into the C code.
            val flag = AVX2_AVAILABLE
            flag.store(1, Ordering.Relaxed)
        }
        // Intel: "12.13.4 Checking for Intel AES-NI Support"
        // If/when we support dynamic detection of SSE/SSE2, revisit this.
        // Note: Clarify "interesting" states like (!SSE && AVX && AES-NI)
        // and AES-NI & !AVX.
        // Each check of `ClMul`, `Aes`, and `Sha` must be paired with a check for
        // an AVX feature (e.g. `Avx`) or an SSE feature (e.g. `Ssse3`), as every
        // use will either be supported by SSE* or AVX* instructions. We then
        // assume that those supporting instructions' prerequisites (e.g. OS
        // support for AVX or SSE state, respectively) are the only prerequisites
        // for these features.
        if (check(leaf1Ecx, 1u)) {
            set(localStorageL142C4, Shift.ClMul)
        }
        if (check(leaf1Ecx, 25u)) {
            set(localStorageL142C4, Shift.Aes)
        }
        // See BoringSSL 69c26de93c82ad98daecaec6e0c8644cdf74b03f before enabling
        // static feature detection for this.
        if (check(extendedFeaturesEbx, 29u)) {
            set(localStorageL142C4, Shift.Sha)
        }
        run {
            if (isIntel) {
                set(localStorageL142C4, Shift.IntelCpu)
            }
            if (check(leaf1Ecx, 22u)) {
                set(localStorageL142C4, Shift.Movbe)
            }
            val adxAvailable = check(extendedFeaturesEbx, 19u)
            if (adxAvailable) {
                set(localStorageL142C4, Shift.Adx)
            }
            // Some 6th Generation (Skylake) CPUs claim to support BMI1 and BMI2
            // when they don't; see erratum "SKD052". The Intel document at
            // https://www.intel.com/content/dam/www/public/us/en/documents/specification-updates/6th-gen-core-u-y-spec-update.pdf
            // contains the footnote "Affects 6th Generation Intel Pentium processor
            // family and Intel Celeron processor family". Further research indicates
            // that Skylake Pentium/Celeron do not implement AVX or ADX. It turns
            // out that we only use BMI1 and BMI2 in combination with ADX and/or
            // AVX.
            //
            // rust `std.arch.isX86FeatureDetected` does a very similar thing
            // but only looks at AVX, not ADX. Note that they reference an older
            // version of the erratum labeled SKL052.
            val believeBmiBits = !isIntel || (adxAvailable || avxAvailable)
            if (check(extendedFeaturesEbx, 3u) && believeBmiBits) {
                set(localStorageL142C4, Shift.Bmi1)
            }
            val bmi2Available = check(extendedFeaturesEbx, 8u) && believeBmiBits
            if (bmi2Available) {
                set(localStorageL142C4, Shift.Bmi2)
            }
            if (adxAvailable && bmi2Available) {
                val ADX_BMI2_AVAILABLE: AtomicU32 = cpuidToCapsAndSetCFlagsExternADX_BMI2_AVAILABLE
                // SAFETY: The C code only reads `adxBmi2Available`, and its
                // reads are synchronized through the `OnceNonZeroUsize`
                // Acquire/Release semantics as we ensure we have a
                // `cpu.Features` instance before calling into the C code.
                val flag1 = ADX_BMI2_AVAILABLE
                flag1.store(1, Ordering.Relaxed)
            }
        }
        return localStorageL142C4.read()
    }
}

public open class IntelCpu(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): IntelCpu = IntelCpu(value)

    public companion object
}

public fun Values.getFeature(): IntelCpu? {
    val MASK: UInt = 1u shl (Shift.IntelCpu.value).toInt()
    return if ((this.values() and MASK) == MASK) {
        IntelCpu(this.cpu())
    } else {
        null
    }
}

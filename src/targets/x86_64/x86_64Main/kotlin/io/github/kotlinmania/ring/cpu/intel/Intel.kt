// port-lint: source cpu/intel.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.cpu.intel

import io.github.kotlinmania.cfgif.cfgif.cfgIf
import io.github.kotlinmania.ring.cpu.CAPS_STATIC
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.Values
import io.github.kotlinmania.ring.cpu.newAfterFeatureFlagsWrittenAndSyncedUnchecked
import io.github.kotlinmania.ring.polyfill.oncecell.race.OnceNonZeroUsize
import io.github.kotlinmania.ring.polyfill.usizeFromU32
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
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
    run<NonZeroUsize> {
        FEATURES.getOrInit({
            var cpuid = UIntArray(4) { 0u }
            // SAFETY: We assume that it is safe to execute CPUID and XGETBV.
            run {
                opensslCpuidSetup(cpuid)
            }
            val detected = cpuidToCapsAndSetCFlags(cpuid)
            val merged = CAPS_STATIC or detected
            val merged1 = usizeFromU32(merged) or (1 shl (14.toUInt()).toInt())
            NonZeroUsize.new(merged1).unwrap()
        })
    }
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
        (out1).let { targetPlace ->
            var currentValue = targetPlace.read()
            currentValue = currentValue or (shifted)
            targetPlace.write(currentValue)
        }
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

public open class VAesClmul(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): VAesClmul = VAesClmul(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<VAesClmul> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "VAesClmul",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    VAesClmul(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<VAesClmul> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (0.toUInt()).toInt()
    }
}

public fun Values.getFeature(): VAesClmul? {
    val MASK: UInt = VAesClmul.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return VAesClmul(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        VAesClmul(this.cpu())
    } else {
        null
    }
}

public open class ClMul(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): ClMul = ClMul(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<ClMul> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "ClMul",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    ClMul(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<ClMul> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (1.toUInt()).toInt()
    }
}

public fun Values.getFeatureClMul(): ClMul? {
    val MASK: UInt = ClMul.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return ClMul(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        ClMul(this.cpu())
    } else {
        null
    }
}

public open class Ssse3(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Ssse3 = Ssse3(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Ssse3> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Ssse3",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Ssse3(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Ssse3> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (2.toUInt()).toInt()
    }
}

public fun Values.getFeatureSsse3(): Ssse3? {
    val MASK: UInt = Ssse3.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return Ssse3(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        Ssse3(this.cpu())
    } else {
        null
    }
}

public open class Sse41(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Sse41 = Sse41(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Sse41> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Sse41",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Sse41(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Sse41> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (3.toUInt()).toInt()
    }
}

public fun Values.getFeatureSse41(): Sse41? {
    val MASK: UInt = Sse41.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return Sse41(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        Sse41(this.cpu())
    } else {
        null
    }
}

public open class Movbe(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Movbe = Movbe(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Movbe> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Movbe",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Movbe(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Movbe> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (4.toUInt()).toInt()
    }
}

public fun Values.getFeatureMovbe(): Movbe? {
    val MASK: UInt = Movbe.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return Movbe(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        Movbe(this.cpu())
    } else {
        null
    }
}

public open class Aes(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Aes = Aes(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Aes> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Aes",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Aes(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Aes> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (5.toUInt()).toInt()
    }
}

public fun Values.getFeatureAes(): Aes? {
    val MASK: UInt = Aes.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return Aes(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        Aes(this.cpu())
    } else {
        null
    }
}

public open class Avx(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Avx = Avx(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Avx> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Avx",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Avx(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Avx> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (6.toUInt()).toInt()
    }
}

public fun Values.getFeatureAvx(): Avx? {
    val MASK: UInt = Avx.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return Avx(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        Avx(this.cpu())
    } else {
        null
    }
}

public open class Bmi1(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Bmi1 = Bmi1(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Bmi1> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Bmi1",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Bmi1(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Bmi1> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (7.toUInt()).toInt()
    }
}

public fun Values.getFeatureBmi1(): Bmi1? {
    val MASK: UInt = Bmi1.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return Bmi1(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        Bmi1(this.cpu())
    } else {
        null
    }
}

public open class Avx2(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Avx2 = Avx2(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Avx2> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Avx2",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Avx2(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Avx2> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (8.toUInt()).toInt()
    }
}

public fun Values.getFeatureAvx2(): Avx2? {
    val MASK: UInt = Avx2.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return Avx2(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        Avx2(this.cpu())
    } else {
        null
    }
}

public open class Bmi2(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Bmi2 = Bmi2(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Bmi2> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Bmi2",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Bmi2(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Bmi2> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (9.toUInt()).toInt()
    }
}

public fun Values.getFeatureBmi2(): Bmi2? {
    val MASK: UInt = Bmi2.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return Bmi2(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        Bmi2(this.cpu())
    } else {
        null
    }
}

public open class Adx(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Adx = Adx(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Adx> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Adx",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Adx(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Adx> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (10.toUInt()).toInt()
    }
}

public fun Values.getFeatureAdx(): Adx? {
    val MASK: UInt = Adx.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return Adx(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        Adx(this.cpu())
    } else {
        null
    }
}

public open class Sha(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Sha = Sha(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Sha> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Sha",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Sha(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Sha> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (11.toUInt()).toInt()
    }
}

public fun Values.getFeatureSha(): Sha? {
    val MASK: UInt = Sha.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return Sha(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        Sha(this.cpu())
    } else {
        null
    }
}

public sealed class Shift(
    public val value: UInt,
) {
    public data object VAesClmul : Shift(0u)
    public data object ClMul : Shift(VAesClmul.value + 1u)
    public data object Ssse3 : Shift(ClMul.value + 1u)
    public data object Sse41 : Shift(Ssse3.value + 1u)
    public data object Movbe : Shift(Sse41.value + 1u)
    public data object Aes : Shift(Movbe.value + 1u)
    public data object Avx : Shift(Aes.value + 1u)
    public data object Bmi1 : Shift(Avx.value + 1u)
    public data object Avx2 : Shift(Bmi1.value + 1u)
    public data object Bmi2 : Shift(Avx2.value + 1u)
    public data object Adx : Shift(Bmi2.value + 1u)
    public data object Sha : Shift(Adx.value + 1u)
    public data object IntelCpu : Shift(Sha.value + 1u)
    public data object Initialized : Shift(IntelCpu.value + 1u)

    public fun toByte(): Byte = value.toByte()

    public fun toUByte(): UByte = value.toUByte()

    public fun toShort(): Short = value.toShort()

    public fun toUShort(): UShort = value.toUShort()

    public fun toInt(): Int = value.toInt()

    public fun toUInt(): UInt = value

    public fun toLong(): Long = value.toLong()

    public fun toULong(): ULong = value.toULong()

    public companion object {
        public fun fromValue(value: UInt): Shift =
            when (value) {
                Shift.VAesClmul.value -> Shift.VAesClmul
                Shift.ClMul.value -> Shift.ClMul
                Shift.Ssse3.value -> Shift.Ssse3
                Shift.Sse41.value -> Shift.Sse41
                Shift.Movbe.value -> Shift.Movbe
                Shift.Aes.value -> Shift.Aes
                Shift.Avx.value -> Shift.Avx
                Shift.Bmi1.value -> Shift.Bmi1
                Shift.Avx2.value -> Shift.Avx2
                Shift.Bmi2.value -> Shift.Bmi2
                Shift.Adx.value -> Shift.Adx
                Shift.Sha.value -> Shift.Sha
                Shift.IntelCpu.value -> Shift.IntelCpu
                Shift.Initialized.value -> Shift.Initialized
                else -> throw IllegalArgumentException("Invalid Shift discriminant: " + value)
            }

        public fun typeLayout(): TypeLayout<Shift> =
            TransparentTypeLayout<Shift, UInt>(PrimitiveLayouts.U32, ::fromValue, { it.value })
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

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<IntelCpu> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "IntelCpu",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    IntelCpu(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<IntelCpu> = TYPE_LAYOUT
    }
}

public fun Values.getFeatureIntelCpu(): IntelCpu? {
    val MASK: UInt = 1u shl (13.toUInt()).toInt()
    return if ((this.values() and MASK) == MASK) {
        IntelCpu(this.cpu())
    } else {
        null
    }
}

internal expect fun getOrInitExternOpensslCpuidSetup(out: UIntArray)

internal expect val cpuidToCapsAndSetCFlagsExternAVX2_AVAILABLE: AtomicU32

internal expect val cpuidToCapsAndSetCFlagsExternADX_BMI2_AVAILABLE: AtomicU32

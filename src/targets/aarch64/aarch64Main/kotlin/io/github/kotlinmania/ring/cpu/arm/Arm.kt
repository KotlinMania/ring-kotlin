// port-lint: source cpu/arm.rs
package io.github.kotlinmania.ring.cpu.arm

import io.github.kotlinmania.ring.cpu.CAPS_STATIC
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.Values
import io.github.kotlinmania.ring.cpu.newAfterFeatureFlagsWrittenAndSyncedUnchecked
import io.github.kotlinmania.ring.polyfill.oncecell.race.OnceNonZeroUsize
import io.github.kotlinmania.ring.polyfill.usizeFromU32
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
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

public open class Neon(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Neon = Neon(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Neon> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Neon",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Neon(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Neon> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (0.toUInt()).toInt()
    }
}

public fun Values.getFeature(): Neon? {
    val MASK: UInt = Neon.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return Neon(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        Neon(this.cpu())
    } else {
        null
    }
}

public open class PMull(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): PMull = PMull(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<PMull> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "PMull",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    PMull(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<PMull> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (1.toUInt()).toInt()
    }
}

public fun Values.getFeaturePMull(): PMull? {
    val MASK: UInt = PMull.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return PMull(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        PMull(this.cpu())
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

        public fun mask(): UInt = 1u shl (2.toUInt()).toInt()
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

public open class Sha256(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Sha256 = Sha256(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Sha256> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Sha256",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Sha256(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Sha256> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (3.toUInt()).toInt()
    }
}

public fun Values.getFeatureSha256(): Sha256? {
    val MASK: UInt = Sha256.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return Sha256(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        Sha256(this.cpu())
    } else {
        null
    }
}

public open class Sha512(
    public var value: Features,
) {
    public var field0: Features
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Sha512 = Sha512(value)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Sha512> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Sha512",
                    fields =
                        listOf(
                            FieldSpec("value", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Sha512(
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Sha512> = TYPE_LAYOUT

        public fun mask(): UInt = 1u shl (4.toUInt()).toInt()
    }
}

public fun Values.getFeatureSha512(): Sha512? {
    val MASK: UInt = Sha512.mask()
    val STATICALLY_DETECTED: Boolean = (CAPS_STATIC and MASK) == MASK
    if (STATICALLY_DETECTED) {
        return Sha512(this.cpu())
    }
    return if ((this.values() and MASK) == MASK) {
        Sha512(this.cpu())
    } else {
        null
    }
}

public sealed class Shift(
    public val value: UInt,
) {
    public data object Neon : Shift(0u)
    public data object PMull : Shift(Neon.value + 1u)
    public data object Aes : Shift(PMull.value + 1u)
    public data object Sha256 : Shift(Aes.value + 1u)
    public data object Sha512 : Shift(Sha256.value + 1u)
    public data object Initialized : Shift(Sha512.value + 1u)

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
                Shift.Neon.value -> Shift.Neon
                Shift.PMull.value -> Shift.PMull
                Shift.Aes.value -> Shift.Aes
                Shift.Sha256.value -> Shift.Sha256
                Shift.Sha512.value -> Shift.Sha512
                Shift.Initialized.value -> Shift.Initialized
                else -> throw IllegalArgumentException("Invalid Shift discriminant: " + value)
            }

        public fun typeLayout(): TypeLayout<Shift> =
            TransparentTypeLayout<Shift, UInt>(PrimitiveLayouts.U32, ::fromValue, { it.value })
    }
}

public fun getOrInit(): Features {
    fun init(): NonZeroUsize {
        val detected = detect.detectFeatures()
        val filtered =
            (
                if (false) {
                    Neon.mask().inv()
                } else {
                    0u
                }
            ) or
                (
                    if (false) {
                        Neon.mask()
                    } else {
                        0u
                    }
                )
        val detected1 = detected and filtered.inv()
        val merged = CAPS_STATIC or detected1
        val merged1 = usizeFromU32(merged) or (1 shl (6.toUInt()).toInt())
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
        (
            if (false) {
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

public val AARCH64_HAS_NEON: Unit = check(((CAPS_STATIC and Neon.mask()) == Neon.mask()) || !true)

// port-lint: source cpu.rs
package io.github.kotlinmania.ring.cpu

import io.github.kotlinmania.ring.cpu.intel.Adx
import io.github.kotlinmania.ring.cpu.intel.Aes
import io.github.kotlinmania.ring.cpu.intel.Avx
import io.github.kotlinmania.ring.cpu.intel.Avx2
import io.github.kotlinmania.ring.cpu.intel.Bmi2
import io.github.kotlinmania.ring.cpu.intel.ClMul
import io.github.kotlinmania.ring.cpu.intel.FORCE_DYNAMIC_DETECTION
import io.github.kotlinmania.ring.cpu.intel.IntelCpu
import io.github.kotlinmania.ring.cpu.intel.Movbe
import io.github.kotlinmania.ring.cpu.intel.STATIC_DETECTED
import io.github.kotlinmania.ring.cpu.intel.Sha
import io.github.kotlinmania.ring.cpu.intel.Sse41
import io.github.kotlinmania.ring.cpu.intel.Ssse3
import io.github.kotlinmania.ring.cpu.intel.VAesClmul
import io.github.kotlinmania.ring.cpu.intel.get
import io.github.kotlinmania.ring.cpu.intel.getFeatureAdx
import io.github.kotlinmania.ring.cpu.intel.getFeatureAes
import io.github.kotlinmania.ring.cpu.intel.getFeatureAvx
import io.github.kotlinmania.ring.cpu.intel.getFeatureAvx2
import io.github.kotlinmania.ring.cpu.intel.getFeatureBmi2
import io.github.kotlinmania.ring.cpu.intel.getFeatureClMul
import io.github.kotlinmania.ring.cpu.intel.getFeatureIntelCpu
import io.github.kotlinmania.ring.cpu.intel.getFeatureMovbe
import io.github.kotlinmania.ring.cpu.intel.getFeatureSha
import io.github.kotlinmania.ring.cpu.intel.getFeatureSsse3
import io.github.kotlinmania.ring.cpu.intel.getFeatureVaesClmul
import io.github.kotlinmania.ring.cpu.intel.getOrInit
import io.github.kotlinmania.ring.polyfill.notsend.NotSend
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout

public fun Values.getFeatureAesSsse3(): Pair<Aes, Ssse3>? =
    run {
        val matchVal = Pair(this.getFeatureAes(), this.getFeatureSsse3())
        when {
            matchVal.first != null && matchVal.second != null -> {
                val a = matchVal.first!!
                val b = matchVal.second!!
                Pair(a, b)
            }
            else -> null
        }
    }

public fun Values.getFeatureAesSsse3ClMulSsse3(): Pair<Pair<Aes, Ssse3>, Pair<ClMul, Ssse3>>? =
    run {
        val matchVal = Pair(this.getFeatureAesSsse3(), this.getFeatureClMulSsse3())
        when {
            matchVal.first != null && matchVal.second != null -> {
                val a = matchVal.first!!
                val b = matchVal.second!!
                Pair(a, b)
            }
            else -> null
        }
    }

public fun Values.getFeatureAvx2VaesClmul(): Pair<Avx2, VAesClmul>? =
    run {
        val matchVal = Pair(this.getFeatureAvx2(), this.getFeatureVaesClmul())
        when {
            matchVal.first != null && matchVal.second != null -> {
                val a = matchVal.first!!
                val b = matchVal.second!!
                Pair(a, b)
            }
            else -> null
        }
    }

public fun Values.getFeatureClMulSsse3(): Pair<ClMul, Ssse3>? =
    run {
        val matchVal = Pair(this.getFeatureClMul(), this.getFeatureSsse3())
        when {
            matchVal.first != null && matchVal.second != null -> {
                val a = matchVal.first!!
                val b = matchVal.second!!
                Pair(a, b)
            }
            else -> null
        }
    }

public fun Values.getFeatureAvx2Bmi2(): Pair<Avx2, Bmi2>? =
    run {
        val matchVal = Pair(this.getFeatureAvx2(), this.getFeatureBmi2())
        when {
            matchVal.first != null && matchVal.second != null -> {
                val a = matchVal.first!!
                val b = matchVal.second!!
                Pair(a, b)
            }
            else -> null
        }
    }

public fun Values.getFeatureAdxBmi2(): Pair<Adx, Bmi2>? =
    run {
        val matchVal = Pair(this.getFeatureAdx(), this.getFeatureBmi2())
        when {
            matchVal.first != null && matchVal.second != null -> {
                val a = matchVal.first!!
                val b = matchVal.second!!
                Pair(a, b)
            }
            else -> null
        }
    }

public fun Values.getFeatureShaSsse3(): Pair<Sha, Ssse3>? =
    run {
        val matchVal = Pair(this.getFeatureSha(), this.getFeatureSsse3())
        when {
            matchVal.first != null && matchVal.second != null -> {
                val a = matchVal.first!!
                val b = matchVal.second!!
                Pair(a, b)
            }
            else -> null
        }
    }

public fun Values.getFeatureAvxIntelCpu(): Pair<Avx, IntelCpu>? =
    run {
        val matchVal = Pair(this.getFeatureAvx(), this.getFeatureIntelCpu())
        when {
            matchVal.first != null && matchVal.second != null -> {
                val a = matchVal.first!!
                val b = matchVal.second!!
                Pair(a, b)
            }
            else -> null
        }
    }

public fun Values.getFeatureClMulAvxMovbe(): Triple<ClMul, Avx, Movbe>? =
    run {
        val matchVal = Triple(this.getFeatureClMul(), this.getFeatureAvx(), this.getFeatureMovbe())
        when {
            matchVal.first != null && matchVal.second != null && matchVal.third != null -> {
                val a = matchVal.first!!
                val b = matchVal.second!!
                val c = matchVal.third!!
                Triple(a, b, c)
            }
            else -> null
        }
    }

public expect fun Features.getFeatureAesSsse3(): Pair<Aes, Ssse3>?

public expect fun Features.getFeatureAvx(): Avx?

public expect fun Features.getFeatureSsse3(): Ssse3?

public expect fun Features.getFeatureAesSsse3ClMulSsse3(): Pair<Pair<Aes, Ssse3>, Pair<ClMul, Ssse3>>?

public expect fun Features.getFeatureAvx2VaesClmul(): Pair<Avx2, VAesClmul>?

public expect fun Features.getFeatureClMulAvxMovbe(): Triple<ClMul, Avx, Movbe>?

public expect fun Features.getFeatureClMulSsse3(): Pair<ClMul, Ssse3>?

public expect fun Features.getFeatureAvx2(): Avx2?

public expect fun Features.getFeatureSse41(): Sse41?

public expect fun Features.getFeatureAvx2Bmi2(): Pair<Avx2, Bmi2>?

public expect fun Features.getFeatureAdxBmi2(): Pair<Adx, Bmi2>?

public expect fun Features.getFeatureShaSsse3(): Pair<Sha, Ssse3>?

public expect fun Features.getFeatureAvxIntelCpu(): Pair<Avx, IntelCpu>?

public expect fun Features.getFeatureAes(): Aes?

public expect fun Features.getFeatureVaesClmul(): VAesClmul?

public expect fun Features.getFeatureClMul(): ClMul?

public expect fun Features.getFeatureMovbe(): Movbe?

public expect fun Features.getFeatureBmi2(): Bmi2?

public expect fun Features.getFeatureAdx(): Adx?

public expect fun Features.getFeatureSha(): Sha?

public expect fun Features.getFeatureIntelCpu(): IntelCpu?

public actual fun features(): Features = getOrInit()

/**
 * A witness indicating that CPU features have been detected and cached.
 *
 * This is a zero-sized type so that it can be "stored" wherever convenient.
 */
public actual open class Features actual constructor(
    public actual var value: NotSend,
) {
    public actual var field0: NotSend
        get() = value
        set(v) {
            value = v
        }

    public actual open fun clone(): Features = Features(value)

    public actual open fun values(): Values = Values(values = get(this), cpu = this)

    public actual companion object {
        public actual val TYPE_LAYOUT: StructTypeLayout<Features> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Features",
                    fields =
                        listOf(
                            FieldSpec("value", NotSend.typeLayout().sizeBytes, NotSend.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Features(
                        (NotSend.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value")),
                    )
                },
                { addr, value ->
                    (NotSend.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("value"), value.value)
                },
            )

        public actual fun typeLayout(): StructTypeLayout<Features> = TYPE_LAYOUT

        // SAFETY: This must only be called after CPU features have been written
        // and synchronized.
        public fun newAfterFeatureFlagsWrittenAndSyncedUnchecked(): Features = Features(NotSend.VALUE)
    }
}

public actual val CAPS_STATIC: UInt by lazy {
    STATIC_DETECTED and FORCE_DYNAMIC_DETECTION.inv()
}

public actual val FORCE_DYNAMIC_DETECTION_HONORED: Unit = check((CAPS_STATIC and FORCE_DYNAMIC_DETECTION) == 0u)

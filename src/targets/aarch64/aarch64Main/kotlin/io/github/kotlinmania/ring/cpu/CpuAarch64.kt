// port-lint: source cpu.rs
package io.github.kotlinmania.ring.cpu

import io.github.kotlinmania.ring.cpu.arm.Aes
import io.github.kotlinmania.ring.cpu.arm.FORCE_DYNAMIC_DETECTION
import io.github.kotlinmania.ring.cpu.arm.Neon
import io.github.kotlinmania.ring.cpu.arm.PMull
import io.github.kotlinmania.ring.cpu.arm.STATIC_DETECTED
import io.github.kotlinmania.ring.cpu.arm.Sha256
import io.github.kotlinmania.ring.cpu.arm.Sha512
import io.github.kotlinmania.ring.cpu.arm.get
import io.github.kotlinmania.ring.cpu.arm.getFeatureAes
import io.github.kotlinmania.ring.cpu.arm.getFeatureNeon
import io.github.kotlinmania.ring.cpu.arm.getFeaturePmull
import io.github.kotlinmania.ring.cpu.arm.getFeatureSha256
import io.github.kotlinmania.ring.cpu.arm.getFeatureSha512
import io.github.kotlinmania.ring.cpu.arm.getOrInit
import io.github.kotlinmania.ring.polyfill.notsend.NotSend
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout

public fun Values.getFeatureAesPmull(): Pair<Aes, PMull>? =
    run {
        val matchVal = Pair(this.getFeatureAes(), this.getFeaturePmull())
        when {
            matchVal.first != null && matchVal.second != null -> {
                val a = matchVal.first!!
                val b = matchVal.second!!
                Pair(a, b)
            }
            else -> null
        }
    }

public fun Features.getFeatureAes(): Aes? = this.values().getFeatureAes()

public fun Features.getFeatureUnit(): Unit? = this.values().getFeatureUnit()

public fun Features.getFeatureNeon(): Neon? = this.values().getFeatureNeon()

public fun Features.getFeatureAesPmull(): Pair<Aes, PMull>? = this.values().getFeatureAesPmull()

public fun Features.getFeaturePmull(): PMull? = this.values().getFeaturePmull()

public fun Features.getFeatureSha256(): Sha256? = this.values().getFeatureSha256()

public fun Features.getFeatureSha512(): Sha512? = this.values().getFeatureSha512()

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

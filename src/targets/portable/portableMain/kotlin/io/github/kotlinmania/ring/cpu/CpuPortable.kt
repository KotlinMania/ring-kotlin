// port-lint: source cpu.rs
package io.github.kotlinmania.ring.cpu

import io.github.kotlinmania.ring.polyfill.notsend.NotSend
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout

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

        public fun newNoFeaturesToDetect(): Features = Features(NotSend.VALUE)
    }
}

public fun getOrInit(): Features = Features.newNoFeaturesToDetect()

public fun get(cpuFeatures: Features): UInt = STATIC_DETECTED

public val STATIC_DETECTED: UInt = 0u

public val FORCE_DYNAMIC_DETECTION: UInt = 0u

public actual val CAPS_STATIC: UInt by lazy {
    STATIC_DETECTED and FORCE_DYNAMIC_DETECTION.inv()
}

public actual val FORCE_DYNAMIC_DETECTION_HONORED: Unit = check((CAPS_STATIC and FORCE_DYNAMIC_DETECTION) == 0u)

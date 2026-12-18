// port-lint: source cpu.rs
package io.github.kotlinmania.ring.cpu

import io.github.kotlinmania.ring.polyfill.notsend.NotSend
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.toUsize

public fun Values.getFeatureUnit(): Unit? = Unit

public expect fun features(): Features

public expect val CAPS_STATIC: UInt

public expect val FORCE_DYNAMIC_DETECTION_HONORED: Unit

/**
 * A witness indicating that CPU features have been detected and cached.
 *
 * This is a zero-sized type so that it can be "stored" wherever convenient.
 */
public expect class Features(
    value: NotSend,
) {
    public var value: NotSend

    public var field0: NotSend

    public fun clone(): Features

    public fun values(): Values

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Features>

        public fun typeLayout(): StructTypeLayout<Features>
    }
}

public open class Values(
    internal var values: UInt,
    internal var cpu: Features,
) {
    public open fun values(): UInt = this.values

    public open fun cpu(): Features = this.cpu

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Values> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Values",
                    fields =
                        listOf(
                            FieldSpec("values", 4L, 4L),
                            FieldSpec("cpu", Features.typeLayout().sizeBytes, Features.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Values(
                        (PrimitiveLayouts.U32).readNative(addr),
                        (Features.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("cpu")),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.U32).writeNative(addr, value.values)
                    (Features.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("cpu"), value.cpu)
                },
            )

        public fun typeLayout(): StructTypeLayout<Values> = TYPE_LAYOUT
    }
}

private val constCheckL186C6: Unit = check(sizeOf<Features>(typeLayoutT = Features.typeLayout()) == 0u.toUsize())

// port-lint: tests polyfill/array_flat_map.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.polyfill.arrayflatmap

import io.github.kotlinmania.ring.polyfill.test.assertIterator
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.iter.traits.exactsize.ExactSizeIterator
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.num.toBeBytes
import io.github.kotlinmania.rustlang.core.slice.iter
import io.github.kotlinmania.rustlang.core.toUsize

public fun interface FnCallback {
    public operator fun invoke(arg0: UShort): UByteArray
}

private val TEST_CASES: List<Triple<List<UShort>, FnCallback, List<UByte>>> = listOf(Triple(listOf(), FnCallback({ value: UShort -> ubyteArrayOf((value.toUInt() shr 8).toUByte(), value.toUInt().toUByte()) }), listOf()), Triple(listOf(0x0102u.toUShort(), 0x0304u.toUShort(), 0x0506u.toUShort()), FnCallback({ value: UShort -> ubyteArrayOf((value.toUInt() shr 8).toUByte(), value.toUInt().toUByte()) }), listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte(), 4u.toUByte(), 5u.toUByte(), 6u.toUByte())), Triple(listOf(0x0102u.toUShort(), 0x0304u.toUShort(), 0x0506u.toUShort()), FnCallback({ value: UShort -> ubyteArrayOf(value.toUInt().toUByte(), (value.toUInt() shr 8).toUByte()) }), listOf(2u.toUByte(), 1u.toUByte(), 4u.toUByte(), 3u.toUByte(), 6u.toUByte(), 5u.toUByte())))

public class ArrayFlatMapInlineTests {
    @kotlin.test.Test
    public fun testArrayFlatMap() {
        ArrayDeque(TEST_CASES).forEach({ (input, f, expected) ->
            val mapped = ArrayFlatMap.new(ArrayDeque(input).iter(), { f(it).asList() }, 2u.toUsize())!!
            assertIterator(mapped, expected, { value: ArrayFlatMap<UByte> ->
                value.clone()
            })
        })
    }

    // Does ArrayFlatMap.new() handle overflow correctly?
    @kotlin.test.Test
    public fun testArrayFlatMapLenOverflow() {
        TestArrayFlatMapLenOverflowScope.run()
    }
}

private object TestArrayFlatMapLenOverflowScope {
    public open class DownwardCounter(
        public var remaining: Usize,
    ) : ExactSizeIterator<DownwardCounter, Usize> {
        public override fun next(): Usize? =
            if (this.remaining > 0u) {
                val result = this.remaining
                this.remaining -= 1u
                result
            } else {
                null
            }

        public override fun sizeHint(): Pair<Usize, Usize?> = Pair(this.remaining, this.remaining)

        public companion object {
            public val TYPE_LAYOUT: StructTypeLayout<DownwardCounter> =
                StructTypeLayout(
                    StructLayout.compute(
                        name = "DownwardCounter",
                        fields =
                            listOf(
                                FieldSpec("remaining", PrimitiveLayouts.USIZE.sizeBytes, PrimitiveLayouts.USIZE.alignBytes),
                            ),
                        repr = ReprKind.RUST,
                    ),
                    { addr ->
                        DownwardCounter(
                            (PrimitiveLayouts.USIZE).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("remaining")),
                        )
                    },
                    { addr, value ->
                        (PrimitiveLayouts.USIZE).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("remaining"), value.remaining)
                    },
                )

            public fun typeLayout(): StructTypeLayout<DownwardCounter> = TYPE_LAYOUT
        }
    }

    public val MAX: Usize = Usize.MAX_VALUE / sizeOf<Usize>(typeLayoutT = PrimitiveLayouts.USIZE)

    public val TEST_CASES: List<Pair<Usize, Boolean>> = listOf(Pair(MAX, true), Pair(MAX + 1u, false))

    internal fun run() {
        ArrayDeque(TEST_CASES).forEach({ (inputLen, isSome) ->
            val inner = DownwardCounter(remaining = inputLen)
            val mapped = ArrayFlatMap.new(inner, { value: Usize -> value.toBeBytes().asList() }, sizeOf<Usize>(typeLayoutT = PrimitiveLayouts.USIZE))
            check((mapped != null) == isSome)
            if (mapped != null) {
                val mapped1 = mapped
                check(mapped1.len() == inputLen * sizeOf<Usize>(typeLayoutT = PrimitiveLayouts.USIZE))
            }
        })
    }
}

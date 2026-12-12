// port-lint: tests polyfill/array_flat_map.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.polyfill.arrayflatmap

import io.github.kotlinmania.ring.polyfill.test.assertIterator
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public fun interface FnCallback {
    public operator fun invoke(arg0: UShort): UByteArray
}

public class ArrayFlatMapInlineTests {
    @kotlin.test.Test
    public fun testArrayFlatMap() {
        val TEST_CASES: List<Triple<List<UShort>, FnCallback, List<UByte>>> = listOf(Triple(listOf(), UShort::toBeBytes, listOf()), Triple(listOf(0x0102u.toUShort(), 0x0304u.toUShort(), 0x0506u.toUShort()), UShort::toBeBytes, listOf(1u.toUByte(), 2u.toUByte(), 3u.toUByte(), 4u.toUByte(), 5u.toUByte(), 6u.toUByte())), Triple(listOf(0x0102u.toUShort(), 0x0304u.toUShort(), 0x0506u.toUShort()), UShort::toLeBytes, listOf(2u.toUByte(), 1u.toUByte(), 4u.toUByte(), 3u.toUByte(), 6u.toUByte(), 5u.toUByte())))
        ArrayDeque(TEST_CASES).forEach({ (input, f, expected) ->
            val mapped = ArrayFlatMap.new(ArrayDeque(input), f)!!
            assertIterator(mapped, expected)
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
        public var remaining: Int,
    ) : Iterable<Int> {
        override fun iterator(): Iterator<Int> =
            object : AbstractIterator<Int>() {
                override fun computeNext() {
                    when (val v = this@DownwardCounter.next()) {
                        null -> done()
                        else -> setNext(v)
                    }
                }
            }

        public open fun next(): Int? =
            if (this.remaining > 0) {
                val result = this.remaining
                this.remaining -= 1
                result
            } else {
                null
            }

        public open fun sizeHint(): Pair<Int, Int?> = Pair(this.remaining, this.remaining)

        public companion object {
            public val TYPE_LAYOUT: StructTypeLayout<DownwardCounter> =
                StructTypeLayout(
                    StructLayout.compute(
                        name = "DownwardCounter",
                        fields =
                            listOf(
                                FieldSpec("remaining", 4L, 4L),
                            ),
                        repr = ReprKind.RUST,
                    ),
                    { addr ->
                        DownwardCounter(
                            (PrimitiveLayouts.USIZE32).readNative(addr),
                        )
                    },
                    { addr, value ->
                        (PrimitiveLayouts.USIZE32).writeNative(addr, value.remaining)
                    },
                )

            public fun typeLayout(): StructTypeLayout<DownwardCounter> = TYPE_LAYOUT
        }
    }

    public val MAX: Int = (UInt.MAX_VALUE / (sizeOf<Int>(typeLayoutT = PrimitiveLayouts.USIZE32).toUInt())).toInt()

    public val TEST_CASES: List<Pair<Int, Boolean>> = listOf(Pair(MAX, true), Pair(MAX + 1, false))

    internal fun run() {
        ArrayDeque(TEST_CASES).forEach({ (inputLen, isSome) ->
            val inner = DownwardCounter(remaining = inputLen)
            val mapped = ArrayFlatMap.new(inner, Int::toBeBytes)
            check(mapped != null == isSome)
            if (mapped != null) {
                val mapped1 = mapped
                check(mapped1.len() == inputLen * sizeOf<Int>(typeLayoutT = PrimitiveLayouts.USIZE32))
            }
        })
    }
}

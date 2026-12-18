// port-lint: tests arithmetic/montgomery.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.ring.arithmetic.MAX_LIMBS
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.wrappingSub
import io.github.kotlinmania.rustlang.core.toUsize

public class MontgomeryInlineTests {
    // Note: wasm
    @kotlin.test.Test
    public fun testMulAddWords() {
        val ZERO: Limb = 0uL
        val MAX: Limb = ZERO.wrappingSub(1uL)
        val TEST_CASES: List<List<Any?>> =
            listOf(
                listOf(listOf(0uL), listOf(0uL), 0uL, 0uL, listOf(0uL)),
                listOf(listOf(MAX), listOf(0uL), MAX, 0uL, listOf(MAX)),
                listOf(listOf(0uL), listOf(MAX), MAX, MAX - 1uL, listOf(1uL)),
                listOf(listOf(MAX), listOf(MAX), MAX, MAX, listOf(0uL)),
                listOf(listOf(0uL, 0uL), listOf(MAX, MAX), MAX, MAX - 1uL, listOf(1uL, MAX)),
                listOf(listOf(1uL, 0uL), listOf(MAX, MAX), MAX, MAX - 1uL, listOf(2uL, MAX)),
                listOf(listOf(MAX, 0uL), listOf(MAX, MAX), MAX, MAX, listOf(0uL, 0uL)),
                listOf(listOf(0uL, 1uL), listOf(MAX, MAX), MAX, MAX, listOf(1uL, 0uL)),
                listOf(listOf(MAX, MAX), listOf(MAX, MAX), MAX, MAX, listOf(0uL, MAX)),
            )
        for ((_, part0) in TEST_CASES.mapIndexed { index, item -> Pair(index.toUsize(), item) }) {
            @Suppress("UNCHECKED_CAST")
            val rInput = part0[0] as List<ULong>

            @Suppress("UNCHECKED_CAST")
            val a = part0[1] as List<ULong>
            val w = part0[2] as ULong
            val expectedRetval = part0[3] as ULong

            @Suppress("UNCHECKED_CAST")
            val expectedR = part0[4] as List<ULong>
            val r = ULongArray(MAX_LIMBS.toIndex()) { 0uL }
            val r2 =
                run {
                    val r1 =
                        run {
                            val array = r
                            object : AbstractMutableList<ULong>() {
                                override val size: Int get() = array.size
                                override fun get(index: Int): ULong = array[index]
                                override fun set(index: Int, element: ULong): ULong = array[index].also { array[index] = element }
                                override fun add(index: Int, element: ULong): Unit = throw UnsupportedOperationException("a slice has a fixed length")
                                override fun removeAt(index: Int): ULong = throw UnsupportedOperationException("a slice has a fixed length")
                            }
                        }.subList(0, rInput.size)
                    run {
                        val srcTmp0 = rInput
                        check(srcTmp0.size == r1.size) { "source slice length (${srcTmp0.size}) does not match destination slice length (${r1.size})" }
                        for (idxTmp0 in srcTmp0.indices) r1[idxTmp0] = srcTmp0[idxTmp0]
                    }
                    r1
                }
            check(r2.size.toUsize() == a.size.toUsize())
            // Sanity check
            val actualRetval =
                withStackFrame { callFrame ->
                    val subSlice0 = callFrame.allocMutPtr(r2)
                    val subSlice1 = callFrame.allocPtr(a)
                    try {
                        limbsMulAddLimb(subSlice0, subSlice1, w, a.size.toUsize())
                    } finally {
                        for (subIdx0 in r2.indices) r2[subIdx0] = PrimitiveLayouts.U64.readNative(subSlice0.rawAddress + subIdx0 * PrimitiveLayouts.U64.strideBytes)
                    }
                }
            check(r2 == expectedR)
            check(actualRetval == expectedRetval)
        }
    }
}

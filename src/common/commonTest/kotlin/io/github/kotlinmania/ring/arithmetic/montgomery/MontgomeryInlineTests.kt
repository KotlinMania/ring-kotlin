// port-lint: tests arithmetic/montgomery.rs
package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.ring.arithmetic.MAX_LIMBS
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.wrappingSub
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.constptr.wrappingSub
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.wrappingSub
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public class MontgomeryInlineTests {
    // Note: wasm
    @kotlin.test.Test
    public fun testMulAddWords() {
        val ZERO: Limb = 0uL
        val MAX: Limb = ZERO.wrappingSub(1uL)
        val TEST_CASES: List<List<Any?>> =
            listOf(
                listOf(listOf(0), listOf(0), 0, 0, listOf(0)),
                listOf(listOf(MAX), listOf(0), MAX, 0, listOf(MAX)),
                listOf(listOf(0), listOf(MAX), MAX, MAX - 1uL, listOf(1)),
                listOf(listOf(MAX), listOf(MAX), MAX, MAX, listOf(0)),
                listOf(listOf(0, 0), listOf(MAX, MAX), MAX, MAX - 1uL, listOf(1, MAX)),
                listOf(listOf(1, 0), listOf(MAX, MAX), MAX, MAX - 1uL, listOf(2, MAX)),
                listOf(listOf(MAX, 0), listOf(MAX, MAX), MAX, MAX, listOf(0, 0)),
                listOf(listOf(0, 1), listOf(MAX, MAX), MAX, MAX, listOf(1, 0)),
                listOf(listOf(MAX, MAX), listOf(MAX, MAX), MAX, MAX, listOf(0, MAX)),
            )
        for ((i, rInput, a, w, expectedRetval, expectedR) in TEST_CASES.mapIndexed { index, item -> Pair(index, item) }) {
            withStackFrame { stackFrame ->
                val localStorageL367C12 = (IntArray(MAX_LIMBS) { 0 }).let { initSlice -> stackFrame.allocSlice(PrimitiveLayouts.I32, initSlice.size) { initSlice[it] } }
                var r = localStorageL367C12
                val localStorageL368C12 =
                    (
                        run {
                            val r1 = ((r).sliceArray(0 until rInput.len()))
                            run {
                                val dstTmp0 = r1
                                val srcTmp0 = rInput
                                for (idxTmp0 in srcTmp0.indices) dstTmp0[idxTmp0] = srcTmp0[idxTmp0]
                            }
                            r1
                        }
                    ).let { initSlice -> stackFrame.allocSlice(PrimitiveLayouts.I32, initSlice.size) { initSlice[it] } }
                var r2 = localStorageL368C12
                check(r2.size == a.len())
                // Sanity check
                val actualRetval = limbsMulAddLimb(localStorageL368C12.asMutPtr(), a.asPtr(), w, a.len().toULong())
                check(r2 == expectedR)
                check(actualRetval == expectedRetval)
            }
        }
    }
}

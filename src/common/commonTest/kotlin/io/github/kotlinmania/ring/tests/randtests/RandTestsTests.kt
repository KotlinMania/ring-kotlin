// port-lint: tests tests/rand_tests.rs
package io.github.kotlinmania.ring.tests.randtests

import io.github.kotlinmania.ring.rand.SystemRandom
import io.github.kotlinmania.ring.testutil.compileTimeAssertClone
import io.github.kotlinmania.ring.testutil.compileTimeAssertSend
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.toUsize

public class RandTestsTests {
    @kotlin.test.Test
    public fun testSystemRandomLengths() {
        val LINUX_LIMIT: Usize = 256u.toUsize()
        val WEB_LIMIT: Usize = 65536u.toUsize()
        // Test that `fill` succeeds for various interesting lengths. `256` and
        // multiples thereof are interesting because that's an edge case for
        // `getrandom` on Linux.
        val lengths =
            listOf(
                0u.toUsize(),
                1u.toUsize(),
                2u.toUsize(),
                3u.toUsize(),
                96u.toUsize(),
                LINUX_LIMIT - 1u,
                LINUX_LIMIT,
                LINUX_LIMIT + 1u,
                LINUX_LIMIT * 2u,
                511u.toUsize(),
                512u.toUsize(),
                513u.toUsize(),
                4096u.toUsize(),
                WEB_LIMIT - 1u,
                WEB_LIMIT,
                WEB_LIMIT + 1u,
                WEB_LIMIT * 2u,
            )
        for (len in lengths) {
            val buf = Vec.fromElem(0u.toUByte(), len, PrimitiveLayouts.U8)
            val rng = SystemRandom.new()
            check(
                rng
                    .fill(
                        run {
                            val lentVec = buf
                            object : AbstractMutableList<UByte>() {
                                override val size: Int get() = lentVec.len().toIndex()
                                override fun get(index: Int): UByte = lentVec.get(index.toUsize())
                                override fun set(index: Int, element: UByte): UByte = lentVec.set(index.toUsize(), element)
                                override fun add(index: Int, element: UByte): Unit = throw UnsupportedOperationException("a slice has a fixed length")
                                override fun removeAt(index: Int): UByte = throw UnsupportedOperationException("a slice has a fixed length")
                            }
                        },
                    ).isOk(),
            )
            // If `len` < 96 then there's a big chance of false positives, but
            // otherwise the likelihood of a false positive is so too low to
            // worry about.
            if (len >= 96u) {
                check(buf.any({ x -> x != 0u.toUByte() }))
            }
        }
    }

    @kotlin.test.Test
    public fun testSystemRandomTraits() {
        compileTimeAssertClone<SystemRandom>()
        compileTimeAssertSend<SystemRandom>()
        check("SystemRandom(())" == (RustAllocString.from("${SystemRandom.new()}")).asStr())
    }
}

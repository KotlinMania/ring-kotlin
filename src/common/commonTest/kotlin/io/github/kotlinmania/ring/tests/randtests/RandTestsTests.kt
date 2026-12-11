// port-lint: tests tests/rand_tests.rs
package io.github.kotlinmania.ring.tests.randtests

import io.github.kotlinmania.ring.rand
import io.github.kotlinmania.ring.rand.SecureRandom
import io.github.kotlinmania.ring.rand.SystemRandom
import io.github.kotlinmania.ring.testutil.compileTimeAssertClone
import io.github.kotlinmania.ring.testutil.compileTimeAssertSend
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec

public class RandTestsTests {
    @kotlin.test.Test
    public fun testSystemRandomLengths() {
        val LINUX_LIMIT: Int = 256
        val WEB_LIMIT: Int = 65536
        // Test that `fill` succeeds for various interesting lengths. `256` and
        // multiples thereof are interesting because that's an edge case for
        // `getrandom` on Linux.
        val lengths = intArrayOf(0, 1, 2, 3, 96, LINUX_LIMIT - 1, LINUX_LIMIT, LINUX_LIMIT + 1, LINUX_LIMIT * 2, 511, 512, 513, 4096, WEB_LIMIT - 1, WEB_LIMIT, WEB_LIMIT + 1, WEB_LIMIT * 2)
        for (len in lengths) {
            val buf = Vec.fromElem(0, len)
            val rng = SystemRandom.new()
            check(rng.fill(buf).isOk())
            // If `len` < 96 then there's a big chance of false positives, but
            // otherwise the likelihood of a false positive is so too low to
            // worry about.
            if (len >= 96) {
                check(buf.any({ x -> x != 0 }))
            }
        }
    }

    @kotlin.test.Test
    public fun testSystemRandomTraits() {
        compileTimeAssertClone<SystemRandom>()
        compileTimeAssertSend<SystemRandom>()
        check("SystemRandom(())" == RustAllocString.from("${SystemRandom.new()}"))
    }
}

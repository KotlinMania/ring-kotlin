// port-lint: tests cpu.rs
package io.github.kotlinmania.ring.cpu

import io.github.kotlinmania.ring.cpu.intel.get

public class CpuX8664InlineTests {
    @kotlin.test.Test
    public fun testStaticIsSubsetOfDynamic() {
        val cpu = features()
        val dynamic = get(cpu)
        check(dynamic and CAPS_STATIC == CAPS_STATIC)
    }
}

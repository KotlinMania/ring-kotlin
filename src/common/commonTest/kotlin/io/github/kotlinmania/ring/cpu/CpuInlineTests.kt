// port-lint: tests cpu.rs
package io.github.kotlinmania.ring.cpu

public class CpuInlineTests {
    @kotlin.test.Test
    public fun testStaticIsSubsetOfDynamic() {
        val cpu = features()
        val dynamic = featureflags.get(cpu)
        check(dynamic and CAPS_STATIC == CAPS_STATIC)
    }
}

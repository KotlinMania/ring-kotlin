// port-lint: tests rsa/public_exponent.rs
package io.github.kotlinmania.ring.rsa.publicexponent

public val PublicExponent.Companion.ALL_CONSTANTS: List<PublicExponent> get() = listOf(PublicExponent.C_3, PublicExponent.C_65537, PublicExponent.MAX)

public class PublicExponentInlineTests {
    @kotlin.test.Test
    public fun testPublicExponentConstants() {
        for (value in ArrayDeque(PublicExponent.ALL_CONSTANTS)) {
            val value1: ULong = value.value.get()
            check(value1 and 1uL == 1uL)
            check(value1 >= PublicExponent.C_3.value.get())
            // The absolute minimum.
            check(value1 <= PublicExponent.MAX.value.get())
        }
    }
}

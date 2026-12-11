// port-lint: tests rsa/public_exponent.rs
package io.github.kotlinmania.ring.rsa.publicexponent

public class PublicExponentInlineTests {
    @kotlin.test.Test
    public fun testPublicExponentConstants() {
        for (value in ArrayDeque(PublicExponent.ALL_CONSTANTS)) {
            val value1: ULong = value.value.into()
            check(value1 and 1uL == 1uL)
            check(value1 >= PublicExponent.v3.value.into())
            // The absolute minimum.
            check(value1 <= PublicExponent.MAX.value.into())
        }
    }
}

// port-lint: source deprecated_constant_time.rs
package io.github.kotlinmania.ring.deprecatedconstanttime

import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.result.Result

public fun verifySlicesAreEqual(a: List<UByte>, b: List<UByte>): Result<Unit, Unspecified> =
    io.github.kotlinmania.ring.bb
        .verifySlicesAreEqual(a, b)

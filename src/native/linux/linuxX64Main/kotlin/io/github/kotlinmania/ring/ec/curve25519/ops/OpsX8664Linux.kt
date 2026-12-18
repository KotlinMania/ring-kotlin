// port-lint: source ec/curve25519/ops.rs
package io.github.kotlinmania.ring.ec.curve25519.ops

import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.getFeatureAdxBmi1Bmi2

// Elliptic curve operations on the birationally equivalent curves Curve25519
// and Edwards25519.

public actual fun hasFe25519Adx(cpu: Features): Boolean =
    run {
        val matchVal = cpu.getFeatureAdxBmi1Bmi2()
        when {
            matchVal != null -> true
            else -> false
        }
    }

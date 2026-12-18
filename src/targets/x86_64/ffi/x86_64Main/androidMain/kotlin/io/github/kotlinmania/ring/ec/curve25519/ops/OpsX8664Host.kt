// port-lint: source ec/curve25519/ops.rs
package io.github.kotlinmania.ring.ec.curve25519.ops

import io.github.kotlinmania.ring.cpu.Features

// Elliptic curve operations on the birationally equivalent curves Curve25519
// and Edwards25519.

public actual fun hasFe25519Adx(cpu: Features): Boolean = false

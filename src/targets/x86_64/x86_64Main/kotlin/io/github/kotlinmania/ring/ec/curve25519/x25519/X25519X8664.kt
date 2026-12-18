// port-lint: source ec/curve25519/x25519.rs
package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.ring.ec.curve25519.scalar.MaskedScalar

// X25519 Key agreement.

public expect fun x25519ScalarMultAdx(out: EncodedPoint, scalar: MaskedScalar, point: EncodedPoint)

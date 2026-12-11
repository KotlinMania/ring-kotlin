// port-lint: source arithmetic.rs
package io.github.kotlinmania.ring.arithmetic

import io.github.kotlinmania.ring.limb.LIMB_BITS

// The minimum number of limbs allowed for any `[Limb]` operation.
//
// Note: Use `256 / LIMB_BITS` so that the limit is independent of limb size.
public val MIN_LIMBS: Int = 4

// The maximum number of limbs allowed for any `[Limb]` operation.
public val MAX_LIMBS: Int = 8192 / LIMB_BITS

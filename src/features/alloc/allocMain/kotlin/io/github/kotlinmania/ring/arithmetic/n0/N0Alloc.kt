// port-lint: source arithmetic/n0.rs
package io.github.kotlinmania.ring.arithmetic.n0

import io.github.kotlinmania.ring.limb.LIMB_BITS
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.toUsize

public val N0.Companion.LIMBS_USED: Usize get() = 64u.toUsize() / LIMB_BITS

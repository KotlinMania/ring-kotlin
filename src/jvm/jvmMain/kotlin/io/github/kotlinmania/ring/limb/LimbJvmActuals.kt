@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.SizeT

public actual fun limbShr(a: Limb, shift: SizeT): Limb =
    throw UnsupportedOperationException("Unsupported C ABI bridge for limbShr")

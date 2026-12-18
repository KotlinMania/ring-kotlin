// port-lint: source arithmetic/constant.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.constant

import io.github.kotlinmania.ring.limb.LeakyLimb
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.char.methods.toAsciiLowercase
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.slice.get
import io.github.kotlinmania.rustlang.core.slice.set
import io.github.kotlinmania.rustlang.core.toUsize

internal fun parseDigit(d: UByte): UByte =
    when (d.toAsciiLowercase()) {
        in 48u.toUByte()..57u.toUByte() -> {
            (d - 48u.toUByte()).toUByte()
        }
        in 97u.toUByte()..102u.toUByte() -> ((d - 97u.toUByte()).toUByte() + 10u.toUByte()).toUByte()
        else -> error("panic")
    }

// Note: this would be nicer as a trait, but currently traits don't support const functions
public fun limbsFromHex(hex: String, limbs: Usize): ULongArray {
    val hex1 = hex.encodeToByteArray().map { it.toUByte() }
    val limbs1 = ULongArray(limbs.toIndex()) { 0uL }
    val limbNibbles = sizeOf<LeakyLimb>(typeLayoutT = PrimitiveLayouts.U64) * 2u
    var i = 0u.toUsize()
    while (i < hex1.size.toUsize()) {
        val char = hex1[hex1.size.toUsize() - 1u - i]
        val value = parseDigit(char)
        limbs1[i / limbNibbles] = limbs1[i / limbNibbles] or ((value.toULong()) shl ((i % limbNibbles) * 4u).toInt())
        i += 1u
    }
    return limbs1
}

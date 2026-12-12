// port-lint: source arithmetic/constant.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.constant

import io.github.kotlinmania.ring.limb.LeakyLimb
import io.github.kotlinmania.rustlang.core.char.methods.toAsciiLowercase
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.sizeOf

internal fun parseDigit(d: UByte): UByte =
    when (d.toAsciiLowercase()) {
        in 48u.toUByte()..57u.toUByte() -> {
            (d - 48u.toUByte()).toUByte()
        }
        in 97u.toUByte()..102u.toUByte() -> (d - 97u.toUByte()).toUByte() + 10u.toUByte()
        else -> error("panic")
    }

// Note: this would be nicer as a trait, but currently traits don't support const functions
public fun limbsFromHex(hex: String, limbs: Int = 0): ULongArray {
    val hex1 = hex.encodeToByteArray().map { it.toUByte() }
    val limbs1 = MutableList(limbs) { 0 }
    val limbNibbles = sizeOf<LeakyLimb>(typeLayoutT = PrimitiveLayouts.U64) * 2
    var i = 0
    while (i < hex1.size) {
        val char = hex1[hex1.size - 1 - i]
        val value = parseDigit(char)
        limbs1[i / limbNibbles] = limbs1[i / limbNibbles] or ((value.toULong()) shl ((i % limbNibbles) * 4))
        i += 1
    }
    return limbs1
}

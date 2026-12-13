@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.bigint.modulus

import io.github.kotlinmania.ring.arithmetic.bigint.modulus.cinterop.ringArithmeticBigintModulusFromExternBnNegInvModRU64
import kotlinx.cinterop.ExperimentalForeignApi

internal actual fun fromExternBnNegInvModRU64(n1: ULong): ULong =
    ringArithmeticBigintModulusFromExternBnNegInvModRU64(n1)

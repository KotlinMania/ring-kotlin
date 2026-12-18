@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.arithmetic.bigint.modulus

import io.github.kotlinmania.ring.withFunctionsCalledByC

// The C wrapper is import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringArithmeticBigintModulusFromExternBnNegInvModRU64")
private external fun wasiRingArithmeticBigintModulusFromExternBnNegInvModRU64(p0: Long): Long

internal actual fun fromExternBnNegInvModRU64(n1: ULong): ULong =
    withFunctionsCalledByC { wasiRingArithmeticBigintModulusFromExternBnNegInvModRU64(n1.toLong()) }.toULong()

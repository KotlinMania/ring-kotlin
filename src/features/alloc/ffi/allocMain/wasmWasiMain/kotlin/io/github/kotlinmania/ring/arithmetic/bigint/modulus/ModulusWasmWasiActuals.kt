@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.arithmetic.bigint.modulus

// The host must provide the C companion wrapper exports in import module ring.
@kotlin.wasm.WasmImport("ring", "ringArithmeticBigintModulusFromExternBnNegInvModRU64")
private external fun wasiRingArithmeticBigintModulusFromExternBnNegInvModRU64(n1: Long): Long

internal actual fun fromExternBnNegInvModRU64(n1: ULong): ULong =
    wasiRingArithmeticBigintModulusFromExternBnNegInvModRU64(n1.toLong()).toULong()

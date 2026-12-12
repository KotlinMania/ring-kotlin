@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.bigint.modulus

private object ArithmeticBigintModulusJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringArithmeticBigintModulusFromExternBnNegInvModRU64(n1: Long): Long
}

internal actual fun fromExternBnNegInvModRU64(n1: ULong): ULong =
    ArithmeticBigintModulusJniBridge.ringArithmeticBigintModulusFromExternBnNegInvModRU64(n1.toLong()).toULong()

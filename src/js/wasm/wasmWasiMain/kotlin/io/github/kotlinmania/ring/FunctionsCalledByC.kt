package io.github.kotlinmania.ring

import io.github.kotlinmania.ring.arithmetic.montgomery.bnMulMontCalledByC

/** What this library's C calls of its Kotlin. */
internal val functionsCalledByC: List<Any> = listOf(::bnMulMontCalledByC)

/**
 * Makes [call], a call to this library's C, in a program that has what the C calls: a program takes in only
 * what its Kotlin names, so the functions are named here.
 */
internal inline fun <T> withFunctionsCalledByC(call: () -> T): T {
    check(functionsCalledByC.isNotEmpty())
    return call()
}

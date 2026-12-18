// port-lint: source bits.rs
package io.github.kotlinmania.ring.bits

import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.num.checkedSub
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

// Bit lengths.

// Lengths measured in bits, where all arithmetic is guaranteed not to
// overflow.
public fun BitLength<Usize>.halfRoundedUp(): BitLength<Usize> {
    val roundUp = this.value and 1u
    return BitLength((this.value / 2u) + roundUp)
}

public fun BitLength<Usize>.trySub1(): Result<BitLength<Usize>, Unspecified> {
    val sum =
        when (val tryResult = (this.value.checkedSub(1u.toUsize())?.let { Result.Ok<Usize, Unspecified>(it) } ?: Result.Err<Usize, Unspecified>(Unspecified()))) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<BitLength<Usize>, Unspecified>(tryResult.errValue())
        }
    return Result.Ok<BitLength<Usize>, Unspecified>(BitLength(sum))
}

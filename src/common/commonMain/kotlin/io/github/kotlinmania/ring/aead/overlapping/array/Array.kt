// port-lint: source aead/overlapping/array.rs
package io.github.kotlinmania.ring.aead.overlapping.array

import io.github.kotlinmania.ring.aead.overlapping.base.Overlapping
import io.github.kotlinmania.ring.error.LenMismatchError
import io.github.kotlinmania.rustlang.core.array.TryFromSliceError
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public open class Array<T>(
    // Invariant: N != 0.
    // Invariant: `self.inOut.len() == N`.
    public var inOut: Overlapping<T>,
) {
    public val n: Int = 0

    public open fun intoUnwrittenOutput(): List<T> =
        this.inOut.intoUnwrittenOutput().tryInto().unwrapOrElse({ param0: TryFromSliceError ->
            error("unreachable")
        })

    public open fun input(): List<T> =
        this.inOut.input().tryInto().unwrapOrElse({ param0: TryFromSliceError ->
            error("unreachable")
        })

    public companion object {
        public fun <T> new(inOut: Overlapping<T>, n: Int = 0): Result<Array<T>, LenMismatchError> {
            if (n == 0 || inOut.len() != n) {
                return Result.Err<Array<T>, LenMismatchError>(LenMismatchError.new(n))
            }
            return Result.Ok<Array<T>, LenMismatchError>(Array(inOut = inOut))
        }
    }
}

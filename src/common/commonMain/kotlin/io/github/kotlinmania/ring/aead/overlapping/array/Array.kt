// port-lint: source aead/overlapping/array.rs
package io.github.kotlinmania.ring.aead.overlapping.array

import io.github.kotlinmania.ring.aead.overlapping.base.Overlapping
import io.github.kotlinmania.ring.error.LenMismatchError
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.array.TryFromSliceError
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

public open class Array<T>(
    // Invariant: N != 0.
    // Invariant: `self.inOut.len() == N`.
    public var inOut: Overlapping<T>,
    public val n: Usize,
) {
    public open fun intoUnwrittenOutput(): MutableList<T> =
        run {
            val slice = this.inOut.intoUnwrittenOutput()
            if (slice.size == n.toIndex()) Result.Ok<MutableList<T>, TryFromSliceError>(slice) else Result.Err<MutableList<T>, TryFromSliceError>(TryFromSliceError(Unit))
        }.unwrapOrElse({ param0: TryFromSliceError ->
            error("unreachable")
        })

    public open fun input(): List<T> =
        run {
            val slice = this.inOut.input()
            if (slice.size == n.toIndex()) Result.Ok<List<T>, TryFromSliceError>(slice) else Result.Err<List<T>, TryFromSliceError>(TryFromSliceError(Unit))
        }.unwrapOrElse({ param0: TryFromSliceError ->
            error("unreachable")
        })

    public companion object {
        public fun <T> new(inOut: Overlapping<T>, n: Usize): Result<Array<T>, LenMismatchError> {
            if (n == 0u.toUsize() || inOut.len() != n) {
                return Result.Err<Array<T>, LenMismatchError>(LenMismatchError.new(n))
            }
            return Result.Ok<Array<T>, LenMismatchError>(Array(inOut = inOut, n = n))
        }
    }
}

// port-lint: source aead/overlapping/partial_block.rs
package io.github.kotlinmania.ring.aead.overlapping.partialblock

import io.github.kotlinmania.ring.aead.overlapping.base.Overlapping
import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

public open class PartialBlock<T>(
    // invariant: `self.inOut.len()<BLOCK_LEN`.
    public var inOut: Overlapping<T>,
    public val blockLen: Usize,
) {
    public open fun overwriteAtStart(padded: List<T>) {
        val len = this.len()
        val output = this.inOut.intoUnwrittenOutput()
        check(output.size.toUsize() <= padded.size.toUsize())
        run {
            val srcTmp0 = ((padded).subList(0, len.toIndex()))
            check(srcTmp0.size == output.size) { "source slice length (${srcTmp0.size}) does not match destination slice length (${output.size})" }
            for (idxTmp0 in srcTmp0.indices) output[idxTmp0] = srcTmp0[idxTmp0]
        }
    }

    public open fun input(): List<T> {
        val r = this.inOut.input()
        // Help the optimizer optimize the caller using the invariant.
        // Note: Does this actually help?
        if (r.size.toUsize() >= blockLen) {
            error("unreachable")
        }
        return r
    }

    public open fun len(): Usize = this.input().size.toUsize()

    public companion object {
        public fun <T> new(inOut: Overlapping<T>, blockLen: Usize): Result<PartialBlock<T>, InputTooLongError<Usize>> {
            val len = inOut.len()
            if (len >= blockLen) {
                return Result.Err<PartialBlock<T>, InputTooLongError<Usize>>(InputTooLongError.new(len))
            }
            return Result.Ok<PartialBlock<T>, InputTooLongError<Usize>>(PartialBlock(inOut = inOut, blockLen = blockLen))
        }
    }
}

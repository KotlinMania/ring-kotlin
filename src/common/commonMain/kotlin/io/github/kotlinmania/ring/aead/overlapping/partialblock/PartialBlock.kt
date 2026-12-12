// port-lint: source aead/overlapping/partial_block.rs
package io.github.kotlinmania.ring.aead.overlapping.partialblock

import io.github.kotlinmania.ring.aead.overlapping.base.Overlapping
import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public open class PartialBlock<T>(
    // invariant: `self.inOut.len()<BLOCK_LEN`.
    public var inOut: Overlapping<T>,
) {
    public val blockLen: Int = 0

    public open fun overwriteAtStart(padded: List<T>) {
        val len = this.len()
        val output = this.inOut.intoUnwrittenOutput()
        check(output.size <= padded.size)
        run {
            val dstTmp0 = output
            val srcTmp0 = ((padded).subList(0, len))
            for (idxTmp0 in srcTmp0.indices) dstTmp0[idxTmp0] = srcTmp0[idxTmp0]
        }
    }

    public open fun input(): List<T> {
        val r = this.inOut.input()
        // Help the optimizer optimize the caller using the invariant.
        // Note: Does this actually help?
        if (r.size >= blockLen) {
            error("unreachable")
        }
        return r
    }

    public open fun len(): Int = this.input().size

    public companion object {
        public fun <T> new(inOut: Overlapping<T>, blockLen: Int = 0): Result<PartialBlock<T>, InputTooLongError<Int>> {
            val len = inOut.len()
            if (len >= blockLen) {
                return Result.Err<PartialBlock<T>, InputTooLongError<Int>>(InputTooLongError.new(len))
            }
            return Result.Ok<PartialBlock<T>, InputTooLongError<Int>>(PartialBlock(inOut = inOut))
        }
    }
}

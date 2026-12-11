// port-lint: source digest/sha2/ffi.rs
package io.github.kotlinmania.ring.digest.sha2.ffi

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

// `unchecked ( T -> f )` means it is safe to call `f` iff we can construct
// a value of type `T`.

public fun <U, Cpu> sha2Ffi(state: List<Wrapping<U>>, data: AsChunks<UByte>, cpu: Cpu, f: (MutPtr, ConstPtr, NonZeroSizeT) -> Unit, blockLen: Int = 0) {
    when (val matchVal = NonZeroUsize.new(data.len())) {
        null -> {}
        else -> {
            val blocks = matchVal
            val data1 = data.asPtr()
            run<Cpu> { cpu }
            // SAFETY:
            // * `blocks` is non-zero.
            // * `data` is non-NULL and points to `blocks` blocks.
            // * The caller asserted that `f` meets this contract if we have
            // an instance of `Cpu`.
            f(state, data1, blocks)
        }
    }
}

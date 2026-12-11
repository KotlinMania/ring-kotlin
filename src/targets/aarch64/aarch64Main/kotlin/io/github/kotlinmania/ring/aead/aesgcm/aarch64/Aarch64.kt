// port-lint: source aead/aes_gcm/aarch64.rs
package io.github.kotlinmania.ring.aead.aesgcm.aarch64

import io.github.kotlinmania.ring.BlockLen
import io.github.kotlinmania.ring.aead.aes.Overlapping
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.aes.hw.Key
import io.github.kotlinmania.ring.aead.gcm.Context
import io.github.kotlinmania.ring.aead.gcm.inner
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.bits.fromBitLengthULong
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.AsChunksMut
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
import io.github.kotlinmania.rustlang.core.result.Result as RustResult

public fun sealWhole(aesKey: Key, auth: Context<io.github.kotlinmania.ring.aead.gcm.clmul.Key>, ctr: Counter, inOut: AsChunksMut<UByte>) {
    val wholeBlockBits = auth.inOutWholeBlockBits()
    val wholeBlockBitsU64: BitLength<ULong> = fromBitLengthULong(wholeBlockBits)
    when (val matchVal = wholeBlockBitsU64.tryInto()) {
        is RustResult.Ok -> {
            val wholeBlockBits1 = matchVal.okValue()
            val (htable, xi) = auth.inner()
            aesGcmEncKernel(inOut.asPtr(), wholeBlockBits1, inOut.asMutPtr(), xi, ctr, aesKey.innerLessSafe(), htable)
        }
        else -> {}
    }
}

public fun openWhole(aesKey: Key, auth: Context<io.github.kotlinmania.ring.aead.gcm.clmul.Key>, inOut: Overlapping, ctr: Counter) {
    // Precondition. Note: Create an overlapping.AsChunks for this.
    check(inOut.len() % BlockLen == 0)
    inOut.withInputOutputLen({ input, output, len ->
        val wholeBlockBits = auth.inOutWholeBlockBits()
        val wholeBlockBitsU64: BitLength<ULong> = fromBitLengthULong(wholeBlockBits)
        when (val matchVal = wholeBlockBitsU64.tryInto()) {
            is RustResult.Ok -> {
                val wholeBlockBits1 = matchVal.okValue()
                val (htable, xi) = auth.inner()
                aesGcmDecKernel(input, wholeBlockBits1, output, xi, ctr, aesKey.innerLessSafe(), htable)
            }
            else -> {}
        }
    })
}

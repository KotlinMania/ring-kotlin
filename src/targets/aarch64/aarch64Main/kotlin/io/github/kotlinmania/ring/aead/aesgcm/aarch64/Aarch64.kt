// port-lint: source aead/aes_gcm/aarch64.rs
package io.github.kotlinmania.ring.aead.aesgcm.aarch64

import io.github.kotlinmania.ring.aead.aes.BLOCK_LEN
import io.github.kotlinmania.ring.aead.aes.Overlapping
import io.github.kotlinmania.ring.aead.aes.ffi.AesKey
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.aes.hw.Key
import io.github.kotlinmania.ring.aead.gcm.Context
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.aead.gcm.inOutWholeBlockBits
import io.github.kotlinmania.ring.aead.gcm.inner
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.bits.fromBitLengthULong
import io.github.kotlinmania.ring.bits.tryFromBitLengthNonZeroU64
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.AsChunksMut
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU64
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

public fun sealWhole(aesKey: Key, auth: Context<io.github.kotlinmania.ring.aead.gcm.clmul.Key>, ctr: Counter, inOut: AsChunksMut<UByte>) {
    val wholeBlockBits = auth.inOutWholeBlockBits()
    val wholeBlockBitsU64: BitLength<ULong> = fromBitLengthULong(wholeBlockBits)
    when (val matchVal = tryFromBitLengthNonZeroU64(wholeBlockBitsU64)) {
        is Result.Ok -> {
            val wholeBlockBits1 = matchVal.okValue()
            fun aesGcmEncKernel(input: ConstPtr, inBits: BitLength<NonZeroU64>, output: MutPtr, xi: Xi, ivec: Counter, key: AesKey, htable: HTable) = sealWholeExternAesGcmEncKernel(input, inBits, output, xi, ivec, key, htable)
            val (htable, xi) = auth.inner()
            withStackFrame { callFrame ->
                val subSlice2 = callFrame.allocMutPtr(inOut.value)
                try {
                    aesGcmEncKernel(inOut.asPtr(), wholeBlockBits1, subSlice2, xi, ctr, aesKey.innerLessSafe(), htable)
                } finally {
                    for (subIdx2 in inOut.value.indices) inOut.value[subIdx2] = PrimitiveLayouts.U8.readNative(subSlice2.rawAddress + subIdx2 * PrimitiveLayouts.U8.strideBytes)
                }
            }
        }
        else -> {}
    }
}

public fun openWhole(aesKey: Key, auth: Context<io.github.kotlinmania.ring.aead.gcm.clmul.Key>, inOut: Overlapping, ctr: Counter) {
    // Precondition. Note: Create an overlapping.AsChunks for this.
    check(inOut.len() % BLOCK_LEN == 0u.toUsize())
    inOut.withInputOutputLen({ input: ConstPtr, output: MutPtr, len: Usize ->
        val wholeBlockBits = auth.inOutWholeBlockBits()
        val wholeBlockBitsU64: BitLength<ULong> = fromBitLengthULong(wholeBlockBits)
        when (val matchVal = tryFromBitLengthNonZeroU64(wholeBlockBitsU64)) {
            is Result.Ok -> {
                val wholeBlockBits1 = matchVal.okValue()
                fun aesGcmDecKernel(input1: ConstPtr, inBits: BitLength<NonZeroU64>, output1: MutPtr, xi: Xi, ivec: Counter, key: AesKey, htable: HTable) = openWholeExternAesGcmDecKernel(input1, inBits, output1, xi, ivec, key, htable)
                val (htable, xi) = auth.inner()
                aesGcmDecKernel(input, wholeBlockBits1, output, xi, ctr, aesKey.innerLessSafe(), htable)
            }
            else -> {}
        }
    })
}

internal expect fun sealWholeExternAesGcmEncKernel(input: ConstPtr, inBits: BitLength<NonZeroU64>, output: MutPtr, xi: Xi, ivec: Counter, key: AesKey, htable: HTable)

internal expect fun openWholeExternAesGcmDecKernel(input1: ConstPtr, inBits: BitLength<NonZeroU64>, output1: MutPtr, xi: Xi, ivec: Counter, key: AesKey, htable: HTable)

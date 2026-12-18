// port-lint: source aead/aes_gcm/vaesclmulavx2.rs
package io.github.kotlinmania.ring.aead.aesgcm.vaesclmulavx2

import io.github.kotlinmania.ring.aead.aes.BLOCK_LEN
import io.github.kotlinmania.ring.aead.aes.Overlapping
import io.github.kotlinmania.ring.aead.aes.ffi.AesKey
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.aes.hw.Key
import io.github.kotlinmania.ring.aead.aes.incrementByLessSafe
import io.github.kotlinmania.ring.aead.gcm.Context
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.aead.gcm.inner
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.AsChunksMut
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.convert.num.tryFrom
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU32
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.toUsize

public fun sealWholeVaesClmulAvx2(aesKey: Key, auth: Context<io.github.kotlinmania.ring.aead.gcm.vclmulavx2.Key>, ctr: Counter, inOut: AsChunksMut<UByte>) {
    fun aesGcmEncUpdateVaesAvx2(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi) = sealWholeVaesClmulAvx2ExternAesGcmEncUpdateVaesAvx2(input, output, len, key, ivec, htable, xi)
    val inOut1 = inOut.asFlattenedMut()
    // Precondition: Since we have a `gcm.Context` then the number of blocks
    // must fit in `UInt`.
    val blocks = UInt.tryFrom(inOut1.size.toUsize() / BLOCK_LEN).unwrap()
    when (val matchVal = NonZeroU32.new(blocks)) {
        null -> {}
        else -> {
            val blocks1 = matchVal
            withStackFrame { stackFrame1 ->
                val aesKey1 = aesKey.innerLessSafe()
                val (htable, xi) = auth.inner()
                val input = stackFrame1.allocPtr(inOut1)
                val output = stackFrame1.allocMutPtr(inOut1)
                val len = inOut1.size.toUsize()
                run {
                    val subSlice1 = output
                    try {
                        aesGcmEncUpdateVaesAvx2(input, subSlice1, len, aesKey1, ctr, htable, xi)
                    } finally {
                        for (subIdx1 in inOut1.indices) inOut1[subIdx1] = PrimitiveLayouts.U8.readNative(subSlice1.rawAddress + subIdx1 * PrimitiveLayouts.U8.strideBytes)
                    }
                }
                ctr.incrementByLessSafe(blocks1)
            }
        }
    }
}

public fun openWholeVaesClmulAvx2(aesKey: Key, auth: Context<io.github.kotlinmania.ring.aead.gcm.vclmulavx2.Key>, inOut: Overlapping, ctr: Counter) {
    fun aesGcmDecUpdateVaesAvx2(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi) = openWholeVaesClmulAvx2ExternAesGcmDecUpdateVaesAvx2(input, output, len, key, ivec, htable, xi)
    // Precondition. Note: Create an overlapping.AsChunks for this.
    check(inOut.len() % BLOCK_LEN == 0u.toUsize())
    // Precondition: Since we have a `gcm.Context` then the number of blocks
    // must fit in `UInt`.
    val blocks = UInt.tryFrom(inOut.len() / BLOCK_LEN).unwrap()
    when (val matchVal = NonZeroU32.new(blocks)) {
        null -> {}
        else -> {
            val blocks1 = matchVal
            val aesKey1 = aesKey.innerLessSafe()
            val (htable, xi) = auth.inner()
            inOut.withInputOutputLen({ input: ConstPtr, output: MutPtr, len: Usize -> aesGcmDecUpdateVaesAvx2(input, output, len, aesKey1, ctr, htable, xi) })
            ctr.incrementByLessSafe(blocks1)
        }
    }
}

internal expect fun sealWholeVaesClmulAvx2ExternAesGcmEncUpdateVaesAvx2(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi)

internal expect fun openWholeVaesClmulAvx2ExternAesGcmDecUpdateVaesAvx2(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi)

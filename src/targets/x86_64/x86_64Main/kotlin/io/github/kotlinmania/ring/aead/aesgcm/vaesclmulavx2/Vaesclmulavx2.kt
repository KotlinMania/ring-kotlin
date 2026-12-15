// port-lint: source aead/aes_gcm/vaesclmulavx2.rs
package io.github.kotlinmania.ring.aead.aesgcm.vaesclmulavx2

import io.github.kotlinmania.ring.BlockLen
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
import io.github.kotlinmania.rustlang.core.convert.num.tryFrom
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU32
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public fun sealWholeVaesClmulAvx2(aesKey: Key, auth: Context<io.github.kotlinmania.ring.aead.gcm.vclmulavx2.Key>, ctr: Counter, inOut: AsChunksMut<UByte>) {
    fun aesGcmEncUpdateVaesAvx2(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi) = sealWholeVaesClmulAvx2ExternAesGcmEncUpdateVaesAvx2(input, output, len, key, ivec, htable, xi)
    val inOut1 = inOut.asFlattenedMut()
    // Precondition: Since we have a `gcm.Context` then the number of blocks
    // must fit in `UInt`.
    val blocks = UInt.tryFrom(inOut1.size / BlockLen).unwrap()
    when (val matchVal = NonZeroU32.new(blocks)) {
        null -> {}
        else -> {
            val blocks1 = matchVal
            val aesKey1 = aesKey.innerLessSafe()
            val (htable, xi) = auth.inner()
            val input = inOut1.asPtr()
            val output = inOut1.asMutPtr()
            val len = inOut1.size
            aesGcmEncUpdateVaesAvx2(input, output, len.toULong(), aesKey1, ctr, htable, xi)
            ctr.incrementByLessSafe(blocks1)
        }
    }
}

public fun openWholeVaesClmulAvx2(aesKey: Key, auth: Context<io.github.kotlinmania.ring.aead.gcm.vclmulavx2.Key>, inOut: Overlapping, ctr: Counter) {
    fun aesGcmDecUpdateVaesAvx2(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi) = openWholeVaesClmulAvx2ExternAesGcmDecUpdateVaesAvx2(input, output, len, key, ivec, htable, xi)
    // Precondition. Note: Create an overlapping.AsChunks for this.
    check(inOut.len() % BlockLen == 0)
    // Precondition: Since we have a `gcm.Context` then the number of blocks
    // must fit in `UInt`.
    val blocks = UInt.tryFrom(inOut.len() / BlockLen).unwrap()
    when (val matchVal = NonZeroU32.new(blocks)) {
        null -> {}
        else -> {
            val blocks1 = matchVal
            val aesKey1 = aesKey.innerLessSafe()
            val (htable, xi) = auth.inner()
            inOut.withInputOutputLen({ input, output, len -> aesGcmDecUpdateVaesAvx2(input, output, len.toULong(), aesKey1, ctr, htable, xi) })
            ctr.incrementByLessSafe(blocks1)
        }
    }
}

internal expect fun sealWholeVaesClmulAvx2ExternAesGcmEncUpdateVaesAvx2(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi)

internal expect fun openWholeVaesClmulAvx2ExternAesGcmDecUpdateVaesAvx2(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi)

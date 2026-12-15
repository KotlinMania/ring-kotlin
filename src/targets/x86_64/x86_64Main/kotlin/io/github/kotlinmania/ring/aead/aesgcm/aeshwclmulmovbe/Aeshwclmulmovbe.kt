// port-lint: source aead/aes_gcm/aeshwclmulmovbe.rs
package io.github.kotlinmania.ring.aead.aesgcm.aeshwclmulmovbe

import io.github.kotlinmania.ring.aead.Aad
import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.aead.aes.Iv
import io.github.kotlinmania.ring.aead.aes.Overlapping
import io.github.kotlinmania.ring.aead.aes.ffi.AesKey
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.aes.hw.Key
import io.github.kotlinmania.ring.aead.aesgcm.openFinish
import io.github.kotlinmania.ring.aead.aesgcm.sealFinish
import io.github.kotlinmania.ring.aead.gcm.Context
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.aead.gcm.inner
import io.github.kotlinmania.ring.aead.gcm.updateBlocks
import io.github.kotlinmania.ring.aead.overlapping.base.IndexError
import io.github.kotlinmania.ring.aead.overlapping.partialblock.PartialBlock
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.polyfill.slice.aschunks.asChunks
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.asChunksMut
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.ops.range.RangeFrom
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.asRef
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.asRef
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asMutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public fun seal(aesKey: Key, gcmKey: io.github.kotlinmania.ring.aead.gcm.clmulavxmovbe.Key, ctr: Counter, tagIv: Iv, aad: Aad<List<UByte>>, inOut: MutableList<UByte>): Result<Tag, Unspecified> {
    fun aesniGcmEncrypt(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi): SizeT = sealExternAesniGcmEncrypt(input, output, len, key, ivec, htable, xi)
    val auth =
        when (val tryResult = Context.new(gcmKey, aad, inOut.size)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
        }
    val (htable, xi) = auth.inner()
    val processed = aesniGcmEncrypt(inOut.asPtr(), inOut.asMutPtr(), inOut.size.toULong(), aesKey.innerLessSafe(), ctr, htable, xi)
    val ramaining =
        when (
            val matchVal =
                run {
                    val rRecv = inOut
                    val rStart = processed.toInt()
                    if (rStart in 0..rRecv.size) rRecv.subList(rStart, rRecv.size) else null
                }
        ) {
            null -> {
                // This can't happen. If it did, then the assembly already
                // caused a buffer overflow.
                error("unreachable")
            }
            else -> {
                val remaining = matchVal
                remaining
            }
        }
    var (whole, remainder) = asChunksMut(ramaining)
    aesKey.ctr32EncryptWithin(Overlapping.from(whole.asFlattenedMut()), ctr)
    auth.updateBlocks(whole.asRef())
    val remainder1 = PartialBlock.new(remainder.into()).unwrapOrElse({ param0: InputTooLongError<Int> -> error("unreachable") })
    return sealFinish(aesKey, auth, remainder1, ctr, tagIv)
}

public fun open(aesKey: Key, gcmKey: io.github.kotlinmania.ring.aead.gcm.clmulavxmovbe.Key, ctr: Counter, tagIv: Iv, aad: Aad<List<UByte>>, inOutSlice: MutableList<UByte>, src: RangeFrom<Int>): Result<Tag, Unspecified> {
    fun aesniGcmDecrypt(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi): SizeT = openExternAesniGcmDecrypt(input, output, len, key, ivec, htable, xi)
    val inOut =
        when (val tryResult = Overlapping.new(inOutSlice, src.clone()).mapErr({ erase<IndexError>(it) })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
        }
    val auth =
        when (val tryResult = Context.new(gcmKey, aad, inOut.len())) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
        }
    val processed =
        inOut.withInputOutputLen({ input, output, len ->
            val (htable, xi) = auth.inner()
            aesniGcmDecrypt(input, output, len.toULong(), aesKey.innerLessSafe(), ctr, htable, xi)
        })
    val inOutSlice1 = (
        run {
            val rRecv = inOutSlice
            val rStart = processed.toInt()
            if (rStart in 0..rRecv.size) rRecv.subList(rStart, rRecv.size) else null
        } ?: error("unreachable")
    )
    // Authenticate any remaining whole blocks.
    val inOut1 =
        Overlapping.new(inOutSlice1, src.clone()).unwrapOrElse({ param0: IndexError ->
            // This can't happen. If it did, then the assembly already
            // overwrote part of the remaining input.
            error("unreachable")
        })
    val (whole, _) = asChunks(inOut1.input())
    auth.updateBlocks(whole)
    val wholeLen = whole.asFlattened().size
    // Decrypt any remaining whole blocks.
    val whole1 =
        when (val tryResult = Overlapping.new(inOutSlice1.subList(0, (src.start + wholeLen)), src.clone()).mapErr({ erase<IndexError>(it) })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
        }
    aesKey.ctr32EncryptWithin(whole1, ctr)
    val inOutSlice2 =
        when (
            val matchVal =
                run {
                    val rRecv = inOutSlice1
                    val rStart = wholeLen
                    if (rStart in 0..rRecv.size) rRecv.subList(rStart, rRecv.size) else null
                }
        ) {
            null -> error("unreachable")
            else -> {
                val partial = matchVal
                partial
            }
        }
    val inOut2 = Overlapping.new(inOutSlice2, src).unwrapOrElse({ param0: IndexError -> error("unreachable") })
    val inOut3 = PartialBlock.new(inOut2).unwrapOrElse({ param0: InputTooLongError<Int> -> error("unreachable") })
    return openFinish(aesKey, auth, inOut3, ctr, tagIv)
}

internal expect fun sealExternAesniGcmEncrypt(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi): SizeT

internal expect fun openExternAesniGcmDecrypt(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi): SizeT

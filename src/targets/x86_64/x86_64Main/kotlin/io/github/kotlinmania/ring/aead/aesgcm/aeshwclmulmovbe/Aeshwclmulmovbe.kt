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
import io.github.kotlinmania.ring.aead.gcm.ffi.BLOCK_LEN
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
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.ops.range.RangeFrom
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

public fun seal(aesKey: Key, gcmKey: io.github.kotlinmania.ring.aead.gcm.clmulavxmovbe.Key, ctr: Counter, tagIv: Iv, aad: Aad<List<UByte>>, inOut: MutableList<UByte>): Result<Tag, Unspecified> {
    fun aesniGcmEncrypt(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi): SizeT = sealExternAesniGcmEncrypt(input, output, len, key, ivec, htable, xi)
    val auth =
        when (val tryResult = Context.new(gcmKey, aad, inOut.size.toUsize())) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
        }
    val (htable, xi) = auth.inner()
    val processed =
        withStackFrame { callFrame ->
            val subSlice0 = callFrame.allocPtr(inOut)
            val subSlice1 = callFrame.allocMutPtr(inOut)
            try {
                aesniGcmEncrypt(subSlice0, subSlice1, inOut.size.toUsize(), aesKey.innerLessSafe(), ctr, htable, xi)
            } finally {
                for (subIdx1 in inOut.indices) inOut[subIdx1] = PrimitiveLayouts.U8.readNative(subSlice1.rawAddress + subIdx1 * PrimitiveLayouts.U8.strideBytes)
            }
        }
    val ramaining =
        when (
            val matchVal =
                run {
                    val rRecv = inOut
                    val rStart = processed
                    val rEnd = rRecv.size.toUsize()
                    if (rStart <= rEnd && rEnd <= rRecv.size.toUsize()) rRecv.subList(rStart.toIndex(), rEnd.toIndex()) else null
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
    var (whole, remainder) = asChunksMut(ramaining, BLOCK_LEN)
    aesKey.ctr32EncryptWithin(Overlapping.from(whole.asFlattenedMut()), ctr)
    auth.updateBlocks(whole.asRef())
    val remainder1 = PartialBlock.new(Overlapping.from(remainder), io.github.kotlinmania.ring.aead.aes.BLOCK_LEN).unwrapOrElse({ param0: InputTooLongError<Usize> -> error("unreachable") })
    return sealFinish(aesKey, auth, remainder1, ctr, tagIv)
}

public fun open(aesKey: Key, gcmKey: io.github.kotlinmania.ring.aead.gcm.clmulavxmovbe.Key, ctr: Counter, tagIv: Iv, aad: Aad<List<UByte>>, inOutSlice: MutableList<UByte>, src: RangeFrom<Usize>): Result<Tag, Unspecified> {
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
        inOut.withInputOutputLen({ input: ConstPtr, output: MutPtr, len: Usize ->
            val (htable, xi) = auth.inner()
            aesniGcmDecrypt(input, output, len, aesKey.innerLessSafe(), ctr, htable, xi)
        })
    val inOutSlice1 = (
        run {
            val rRecv = inOutSlice
            val rStart = processed
            val rEnd = rRecv.size.toUsize()
            if (rStart <= rEnd && rEnd <= rRecv.size.toUsize()) rRecv.subList(rStart.toIndex(), rEnd.toIndex()) else null
        } ?: error("unreachable")
    )
    // Authenticate any remaining whole blocks.
    val inOut1 =
        Overlapping.new(inOutSlice1, src.clone()).unwrapOrElse({ param0: IndexError ->
            // This can't happen. If it did, then the assembly already
            // overwrote part of the remaining input.
            error("unreachable")
        })
    val (whole, _) = asChunks(inOut1.input(), BLOCK_LEN)
    auth.updateBlocks(whole)
    val wholeLen = whole.asFlattened().size.toUsize()
    // Decrypt any remaining whole blocks.
    val whole1 =
        when (val tryResult = Overlapping.new(inOutSlice1.subList(0, (src.start + wholeLen).toIndex()), src.clone()).mapErr({ erase<IndexError>(it) })) {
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
                    val rEnd = rRecv.size.toUsize()
                    if (rStart <= rEnd && rEnd <= rRecv.size.toUsize()) rRecv.subList(rStart.toIndex(), rEnd.toIndex()) else null
                }
        ) {
            null -> error("unreachable")
            else -> {
                val partial = matchVal
                partial
            }
        }
    val inOut2 = Overlapping.new(inOutSlice2, src).unwrapOrElse({ param0: IndexError -> error("unreachable") })
    val inOut3 = PartialBlock.new(inOut2, io.github.kotlinmania.ring.aead.aes.BLOCK_LEN).unwrapOrElse({ param0: InputTooLongError<Usize> -> error("unreachable") })
    return openFinish(aesKey, auth, inOut3, ctr, tagIv)
}

internal expect fun sealExternAesniGcmEncrypt(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi): SizeT

internal expect fun openExternAesniGcmDecrypt(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi): SizeT

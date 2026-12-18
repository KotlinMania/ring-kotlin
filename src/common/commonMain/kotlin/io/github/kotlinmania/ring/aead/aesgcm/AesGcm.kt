// port-lint: source aead/aes_gcm.rs
package io.github.kotlinmania.ring.aead.aesgcm

import io.github.kotlinmania.ring.aead.Aad
import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.aead.aes.BLOCK_LEN
import io.github.kotlinmania.ring.aead.aes.EncryptBlock
import io.github.kotlinmania.ring.aead.aes.EncryptCtr32
import io.github.kotlinmania.ring.aead.aes.Iv
import io.github.kotlinmania.ring.aead.aes.KeyBytes
import io.github.kotlinmania.ring.aead.aes.Overlapping
import io.github.kotlinmania.ring.aead.aes.OverlappingPartialBlock
import io.github.kotlinmania.ring.aead.aes.ZERO_BLOCK
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.gcm.Context
import io.github.kotlinmania.ring.aead.gcm.UpdateBlock
import io.github.kotlinmania.ring.aead.gcm.UpdateBlocks
import io.github.kotlinmania.ring.aead.gcm.ffi.KeyValue
import io.github.kotlinmania.ring.aead.gcm.preFinish
import io.github.kotlinmania.ring.aead.gcm.updateBlock
import io.github.kotlinmania.ring.aead.gcm.updateBlocks
import io.github.kotlinmania.ring.aead.maxInputLen
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.aead.overlapping.base.IndexError
import io.github.kotlinmania.ring.aead.overlapping.partialblock.PartialBlock
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.polyfill.slice.aschunks.asChunks
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.asChunksMut
import io.github.kotlinmania.ring.polyfill.sliceutil.overwriteAtStart
import io.github.kotlinmania.ring.polyfill.usizeFromU64Saturated
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.ops.range.RangeFrom
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.toUsize

public open class Key(
    public var value: DynKey,
) {
    public var field0: DynKey
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Key = Key(value.clone())

    public companion object {
        public fun new(key: KeyBytes, cpuFeatures: Features): Result<Key, Unspecified> {
            return Result.Ok<Key, Unspecified>(
                Key(
                    when (val tryResult = DynKey.new(key, cpuFeatures)) {
                        is Result.Ok<*, *> -> tryResult.okValue()
                        is Result.Err<*, *> -> return Result.Err<Key, Unspecified>(tryResult.errValue())
                    },
                ),
            )
        }
    }
}

public expect sealed class DynKey {
    public fun clone(): DynKey

    public companion object {
        public fun new(key: KeyBytes, cpu: Features): Result<DynKey, Unspecified>

        public fun newFallback(key: KeyBytes): Result<DynKey, Unspecified>
    }
}

public expect fun seal(destructuredArg0: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>): Result<Tag, Unspecified>

public expect fun open(destructuredArg0: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOutSlice: MutableList<UByte>, src: RangeFrom<Usize>): Result<Tag, Unspecified>

internal fun deriveGcmKeyValue(aesKey: EncryptBlock): KeyValue = KeyValue.new(aesKey.encryptBlock(ZERO_BLOCK))

public val CHUNK_BLOCKS: Usize = 3u.toUsize() * 1024u.toUsize() / 16u.toUsize()

internal fun <A, G> sealStrided(structArg0: Combo<A, G>, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, ctr: Counter, tagIv: Iv): Result<Tag, Unspecified> where A : EncryptBlock, A : EncryptCtr32, G : UpdateBlock, G : UpdateBlocks {
    val aesKey = structArg0.aesKey
    val gcmKey = structArg0.gcmKey
    val auth =
        when (val tryResult = Context.new(gcmKey, aad, inOut.size.toUsize())) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
        }
    var (whole, remainder) = asChunksMut(inOut, io.github.kotlinmania.ring.aead.gcm.ffi.BLOCK_LEN)
    for (chunk in whole.chunksMut(CHUNK_BLOCKS)) {
        aesKey.ctr32EncryptWithin(Overlapping.from(chunk.asFlattenedMut()), ctr)
        auth.updateBlocks(chunk.asRef())
    }
    val remainder1 = PartialBlock.new(Overlapping.from(remainder), BLOCK_LEN).unwrapOrElse({ param0: InputTooLongError<Usize> -> error("unreachable") })
    return sealFinish(aesKey, auth, remainder1, ctr, tagIv)
}

internal fun <A : EncryptBlock, G : UpdateBlock> sealFinish(aesKey: A, auth: Context<G>, remainder: OverlappingPartialBlock, ctr: Counter, tagIv: Iv): Result<Tag, Unspecified> {
    val remainderLen = remainder.len()
    if (remainderLen > 0u) {
        val input = ZERO_BLOCK.copyOf()
        overwriteAtStart(input.chunksExactMut((input.size + 1).toUsize()).intoRemainder(), remainder.input())
        val output = aesKey.encryptIvXorBlock(Iv.from(ctr), input)
        output.fill(0u.toUByte(), remainderLen.toIndex(), output.size)
        auth.updateBlock(output)
        remainder.overwriteAtStart(output.toList())
    }
    return Result.Ok<Tag, Unspecified>(finish(aesKey, auth, tagIv))
}

internal fun <A, G> openStrided(structArg0: Combo<A, G>, aad: Aad<List<UByte>>, inOutSlice: MutableList<UByte>, src: RangeFrom<Usize>, ctr: Counter, tagIv: Iv): Result<Tag, Unspecified> where A : EncryptBlock, A : EncryptCtr32, G : UpdateBlock, G : UpdateBlocks {
    val aesKey = structArg0.aesKey
    val gcmKey = structArg0.gcmKey
    val inOut =
        when (val tryResult = Overlapping.new(inOutSlice, src.clone()).mapErr({ erase<IndexError>(it) })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
        }
    val input = inOut.input()
    val inputLen = input.size.toUsize()
    val auth =
        when (val tryResult = Context.new(gcmKey, aad, inputLen)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
        }
    val remainderLen = inputLen % BLOCK_LEN
    val wholeLen = inputLen - remainderLen
    val inPrefixLen = src.start
    run {
        var chunkLen = CHUNK_BLOCKS * BLOCK_LEN
        var output = 0u.toUsize()
        var input1 = inPrefixLen
        while (true) {
            if (wholeLen - output < chunkLen) {
                chunkLen = wholeLen - output
            }
            val ciphertext = ((((inOutSlice).subList(input1.toIndex(), (inOutSlice).size))).subList(0, chunkLen.toIndex()))
            val (ciphertext1, leftover) = asChunks(ciphertext, io.github.kotlinmania.ring.aead.gcm.ffi.BLOCK_LEN)
            check(leftover.size.toUsize() == 0u.toUsize())
            if (ciphertext1.isEmpty()) {
                break
            }
            auth.updateBlocks(ciphertext1)
            val chunk =
                when (val tryResult = Overlapping.new(((inOutSlice).subList(output.toIndex(), (inOutSlice).size)).subList(0, (chunkLen + inPrefixLen).toIndex()), RangeFrom(inPrefixLen)).mapErr({ erase<IndexError>(it) })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
                }
            aesKey.ctr32EncryptWithin(chunk, ctr)
            output += chunkLen
            input1 += chunkLen
        }
    }
    val inOut1 = Overlapping.new(inOutSlice.subList(wholeLen.toIndex(), inOutSlice.size), src).unwrapOrElse({ param0: IndexError -> error("unreachable") })
    val inOut2 = PartialBlock.new(inOut1, BLOCK_LEN).unwrapOrElse({ param0: InputTooLongError<Usize> -> error("unreachable") })
    return openFinish(aesKey, auth, inOut2, ctr, tagIv)
}

internal fun <A : EncryptBlock, G : UpdateBlock> openFinish(aesKey: A, auth: Context<G>, remainder: OverlappingPartialBlock, ctr: Counter, tagIv: Iv): Result<Tag, Unspecified> {
    if (remainder.len() > 0u) {
        val input = ZERO_BLOCK.copyOf()
        overwriteAtStart(input.chunksExactMut((input.size + 1).toUsize()).intoRemainder(), remainder.input())
        auth.updateBlock(input)
        remainder.overwriteAtStart(aesKey.encryptIvXorBlock(Iv.from(ctr), input).toList())
    }
    return Result.Ok<Tag, Unspecified>(finish(aesKey, auth, tagIv))
}

internal fun <A : EncryptBlock, G : UpdateBlock> finish(aesKey: A, gcmCtx: Context<G>, tagIv: Iv): Tag {
    // Finalize the tag and return it.
    return gcmCtx.preFinish({ preTag -> Tag(aesKey.encryptIvXorBlock(tagIv, preTag)) })
}

public val MAX_IN_OUT_LEN: Usize = maxInputLen(BLOCK_LEN, 2u.toUsize())

// [NIST SP800-38D] Section 5.2.1.1. Note that [RFC 5116 Section 5.1] and
// [RFC 5116 Section 5.2] have an off-by-one error in `P_MAX`.
//
// [NIST SP800-38D]:
// http://nvlpubs.nist.gov/nistpubs/Legacy/SP/nistspecialpublication800-38d.pdf
// [RFC 5116 Section 5.1]: https://tools.ietf.org/html/rfc5116#section-5.1
// [RFC 5116 Section 5.2]: https://tools.ietf.org/html/rfc5116#section-5.2
public val MAX_INPUT_LEN_BOUNDED_BY_NIST: Unit = check(MAX_IN_OUT_LEN == usizeFromU64Saturated(((1uL shl 39) - 256uL) / 8uL))

public open class Combo<Aes, Gcm>(
    public var aesKey: Aes,
    public var gcmKey: Gcm,
) {
    public open fun clone(): Combo<Aes, Gcm> = Combo(aesKey, gcmKey)

    public companion object
}

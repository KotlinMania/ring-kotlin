@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha20poly1305

import io.github.kotlinmania.ring.aead.Aad
import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.aead.asRef
import io.github.kotlinmania.ring.aead.chacha.Counter
import io.github.kotlinmania.ring.aead.chacha.Overlapping
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.aead.poly1305.BLOCK_LEN
import io.github.kotlinmania.ring.aead.poly1305.Context
import io.github.kotlinmania.ring.aead.poly1305.KEY_LEN
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.ring.polyfill.slice.aschunks.asChunks
import io.github.kotlinmania.ring.polyfill.sliceutil.overwriteAtStart
import io.github.kotlinmania.ring.polyfill.u64FromUsize
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.slice.splitAtMut
import io.github.kotlinmania.rustlang.core.toUsize

public expect fun seal(key: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, cpu: Features): Result<Tag, InputTooLongError<Usize>>

public expect fun open(key: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOut: Overlapping, cpu: Features): Result<Tag, InputTooLongError<Usize>>

public fun sealFallback(destructuredArg0: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, cpu: Features): Result<Tag, InputTooLongError<Usize>> {
    val chacha20Key = destructuredArg0.value
    val (counter, poly1305Key) =
        when (val tryResult = begin(chacha20Key, nonce, aad, inOut, cpu)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, InputTooLongError<Usize>>(tryResult.errValue())
        }
    val auth = Context.fromKey(poly1305Key, cpu)
    poly1305UpdatePadded16(auth, aad.asRef())
    chacha20Key.encrypt(counter, Overlapping.from(inOut), cpu)
    poly1305UpdatePadded16(auth, inOut)
    return Result.Ok<Tag, InputTooLongError<Usize>>(finish(auth, aad.asRef().size.toUsize(), inOut.size.toUsize()))
}

public fun openFallback(destructuredArg0: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOut: Overlapping, cpu: Features): Result<Tag, InputTooLongError<Usize>> {
    val chacha20Key = destructuredArg0.value
    val (counter, poly1305Key) =
        when (val tryResult = begin(chacha20Key, nonce, aad, inOut.input(), cpu)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, InputTooLongError<Usize>>(tryResult.errValue())
        }
    val auth = Context.fromKey(poly1305Key, cpu)
    poly1305UpdatePadded16(auth, aad.asRef())
    poly1305UpdatePadded16(auth, inOut.input())
    val inOutLen = inOut.len()
    chacha20Key.encrypt(counter, inOut, cpu)
    return Result.Ok<Tag, InputTooLongError<Usize>>(finish(auth, aad.asRef().size.toUsize(), inOutLen))
}

internal fun checkInputLengths(aad: Aad<List<UByte>>, input: List<UByte>): Result<Unit, InputTooLongError<Usize>> {
    // RFC 8439 Section 2.8 says the maximum AAD length is 2**64 - 1, which is
    // never larger than usize.Max, so we don't need an explicit length
    // check.
    u64FromUsize(Usize.MAX_VALUE)
    if (input.size.toUsize() > MAX_IN_OUT_LEN) {
        return Result.Err<Unit, InputTooLongError<Usize>>(InputTooLongError.new(input.size.toUsize()))
    }
    return Result.Ok<Unit, InputTooLongError<Usize>>(Unit)
}

// Also used by chacha20Poly1305Openssh.
public fun begin(key: io.github.kotlinmania.ring.aead.chacha.Key, nonce: Nonce, aad: Aad<List<UByte>>, input: List<UByte>, cpu: Features): Result<Pair<Counter, io.github.kotlinmania.ring.aead.poly1305.Key>, InputTooLongError<Usize>> {
    when (val tryResult = checkInputLengths(aad, input)) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Pair<Counter, io.github.kotlinmania.ring.aead.poly1305.Key>, InputTooLongError<Usize>>(tryResult.errValue())
    }
    val keyBytes = UByteArray(KEY_LEN.toIndex()) { 0u.toUByte() }
    val counter = key.encryptSingleBlockWithCtr0(nonce, keyBytes, cpu, KEY_LEN)
    val poly1305Key =
        io.github.kotlinmania.ring.aead.poly1305.Key
            .new(keyBytes)
    return Result.Ok<Pair<Counter, io.github.kotlinmania.ring.aead.poly1305.Key>, InputTooLongError<Usize>>(Pair(counter, poly1305Key))
}

internal fun finish(auth: Context, aadLen: Usize, inOutLen: Usize): Tag {
    val block = UByteArray(BLOCK_LEN.toIndex()) { 0u.toUByte() }
    val (alen, clen) = block.chunksExactMut((block.size + 1).toUsize()).intoRemainder().splitAtMut(BLOCK_LEN / 2u)
    run {
        val srcTmp0 =
            run {
                val rawBits = u64FromUsize(aadLen)
                ubyteArrayOf(rawBits.toUByte(), (rawBits shr 8).toUByte(), (rawBits shr 16).toUByte(), (rawBits shr 24).toUByte(), (rawBits shr 32).toUByte(), (rawBits shr 40).toUByte(), (rawBits shr 48).toUByte(), (rawBits shr 56).toUByte())
            }
        check(srcTmp0.size == alen.size) { "source slice length (${srcTmp0.size}) does not match destination slice length (${alen.size})" }
        for (idxTmp0 in srcTmp0.indices) alen[idxTmp0] = srcTmp0[idxTmp0]
    }
    run {
        val srcTmp1 =
            run {
                val rawBits = u64FromUsize(inOutLen)
                ubyteArrayOf(rawBits.toUByte(), (rawBits shr 8).toUByte(), (rawBits shr 16).toUByte(), (rawBits shr 24).toUByte(), (rawBits shr 32).toUByte(), (rawBits shr 40).toUByte(), (rawBits shr 48).toUByte(), (rawBits shr 56).toUByte())
            }
        check(srcTmp1.size == clen.size) { "source slice length (${srcTmp1.size}) does not match destination slice length (${clen.size})" }
        for (idxTmp1 in srcTmp1.indices) clen[idxTmp1] = srcTmp1[idxTmp1]
    }
    return auth.finish(block.asList())
}

internal fun poly1305UpdatePadded16(ctx: Context, input: List<UByte>) {
    val (whole, remainder) = asChunks(input, BLOCK_LEN)
    ctx.update(whole)
    if (!remainder.isEmpty()) {
        val block = UByteArray(BLOCK_LEN.toIndex()) { 0u.toUByte() }
        overwriteAtStart(block.chunksExactMut((block.size + 1).toUsize()).intoRemainder(), remainder)
        ctx.updateBlock(block)
    }
}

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
import io.github.kotlinmania.ring.cpu.getFeature
import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.ring.polyfill.slice.aschunks.asChunks
import io.github.kotlinmania.ring.polyfill.sliceutil.overwriteAtStart
import io.github.kotlinmania.ring.polyfill.u64FromUsize
import io.github.kotlinmania.rustlang.core.mem.splitAtMut
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.slice.splitAtMut
import io.github.kotlinmania.rustlang.core.str.len

public fun seal(key: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, cpu: Features): Result<Tag, InputTooLongError<Int>> {
    when (val matchVal = cpu.getFeature()) {
        null -> {}
        else -> {
            val required = matchVal
            return io.github.kotlinmania.ring.aead.chacha20poly1305.integrated
                .seal(key, nonce, aad, inOut, required, cpu.getFeature())
        }
    }
    return sealFallback(key, nonce, aad, inOut, cpu)
}

public fun sealFallback(destructuredArg0: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, cpu: Features): Result<Tag, InputTooLongError<Int>> {
    val chacha20Key = destructuredArg0.value
    val (counter, poly1305Key) =
        when (val tryResult = begin(chacha20Key, nonce, aad, inOut, cpu)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, InputTooLongError<Int>>(tryResult.errValue())
        }
    val auth = Context.fromKey(poly1305Key, cpu)
    poly1305UpdatePadded16(auth, aad.asRef())
    chacha20Key.encrypt(counter, Overlapping.from(inOut), cpu)
    poly1305UpdatePadded16(auth, inOut)
    return Result.Ok<Tag, InputTooLongError<Int>>(finish(auth, aad.asRef().size, inOut.size))
}

public fun open(key: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOut: Overlapping, cpu: Features): Result<Tag, InputTooLongError<Int>> {
    when (val matchVal = cpu.getFeature()) {
        null -> {}
        else -> {
            val required = matchVal
            return io.github.kotlinmania.ring.aead.chacha20poly1305.integrated
                .open(key, nonce, aad, inOut, required, cpu.getFeature())
        }
    }
    return openFallback(key, nonce, aad, inOut, cpu)
}

public fun openFallback(destructuredArg0: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOut: Overlapping, cpu: Features): Result<Tag, InputTooLongError<Int>> {
    val chacha20Key = destructuredArg0.value
    val (counter, poly1305Key) =
        when (val tryResult = begin(chacha20Key, nonce, aad, inOut.input(), cpu)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, InputTooLongError<Int>>(tryResult.errValue())
        }
    val auth = Context.fromKey(poly1305Key, cpu)
    poly1305UpdatePadded16(auth, aad.asRef())
    poly1305UpdatePadded16(auth, inOut.input())
    val inOutLen = inOut.len()
    chacha20Key.encrypt(counter, inOut, cpu)
    return Result.Ok<Tag, InputTooLongError<Int>>(finish(auth, aad.asRef().size, inOutLen))
}

internal fun checkInputLengths(aad: Aad<List<UByte>>, input: List<UByte>): Result<Unit, InputTooLongError<Int>> {
    // RFC 8439 Section 2.8 says the maximum AAD length is 2**64 - 1, which is
    // never larger than usize.Max, so we don't need an explicit length
    // check.
    u64FromUsize(Int.MAX_VALUE)
    if (input.size > MAX_IN_OUT_LEN) {
        return Result.Err<Unit, InputTooLongError<Int>>(InputTooLongError.new(input.size))
    }
    return Result.Ok<Unit, InputTooLongError<Int>>(Unit)
}

// Also used by chacha20Poly1305Openssh.
public fun begin(key: io.github.kotlinmania.ring.aead.chacha.Key, nonce: Nonce, aad: Aad<List<UByte>>, input: List<UByte>, cpu: Features): Result<Pair<Counter, io.github.kotlinmania.ring.aead.poly1305.Key>, InputTooLongError<Int>> {
    when (val tryResult = checkInputLengths(aad, input)) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Pair<Counter, io.github.kotlinmania.ring.aead.poly1305.Key>, InputTooLongError<Int>>(tryResult.errValue())
    }
    val keyBytes = UByteArray((KEY_LEN).toInt()) { 0u.toUByte() }
    val counter = key.encryptSingleBlockWithCtr0(nonce, keyBytes, cpu)
    val poly1305Key =
        io.github.kotlinmania.ring.aead.poly1305.Key
            .new(keyBytes)
    return Result.Ok<Pair<Counter, io.github.kotlinmania.ring.aead.poly1305.Key>, InputTooLongError<Int>>(Pair(counter, poly1305Key))
}

internal fun finish(auth: Context, aadLen: Int, inOutLen: Int): Tag {
    val block = UByteArray((BLOCK_LEN).toInt()) { 0u.toUByte() }
    val (alen, clen) = block.splitAtMut(BLOCK_LEN / 2)
    run {
        val dstTmp0 = alen
        val srcTmp0 = ULong.toLeBytes(u64FromUsize(aadLen))
        for (idxTmp0 in srcTmp0.indices) dstTmp0[idxTmp0] = srcTmp0[idxTmp0]
    }
    run {
        val dstTmp1 = clen
        val srcTmp1 = ULong.toLeBytes(u64FromUsize(inOutLen))
        for (idxTmp1 in srcTmp1.indices) dstTmp1[idxTmp1] = srcTmp1[idxTmp1]
    }
    return auth.finish(block.asList())
}

internal fun poly1305UpdatePadded16(ctx: Context, input: List<UByte>) {
    val (whole, remainder) = asChunks(input)
    ctx.update(whole)
    if (!remainder.isEmpty()) {
        val block = MutableList((BLOCK_LEN).toInt()) { 0u.toUByte() }
        overwriteAtStart(block, remainder)
        ctx.updateBlock(block)
    }
}

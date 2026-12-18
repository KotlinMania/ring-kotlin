// port-lint: source aead/gcm.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm

import io.github.kotlinmania.ring.aead.Aad
import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.aead.aesgcm.MAX_IN_OUT_LEN
import io.github.kotlinmania.ring.aead.asRef
import io.github.kotlinmania.ring.aead.gcm.ffi.BLOCK_LEN
import io.github.kotlinmania.ring.aead.gcm.ffi.Block
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.aead.gcm.ffi.ZERO_BLOCK
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.bits.fromByteLenBitLengthULong
import io.github.kotlinmania.ring.bits.toBeBytes
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.polyfill.notsend.NotSend
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.ring.polyfill.sliceutil.overwriteAtStart
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunks
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.slice.splitAtMut
import io.github.kotlinmania.rustlang.core.toUsize

public open class Context<K> internal constructor(
    public var xi: Xi,
    public var key: K,
    aadLenCtorArg: BitLength<ULong>,
    inOutLenCtorArg: BitLength<ULong>,
    public var notSend: NotSend,
) {
    public var aadLen: BitLength<ULong> = aadLenCtorArg
        internal set

    public var inOutLen: BitLength<ULong> = inOutLenCtorArg
        internal set

    public companion object {
        public operator fun <K> invoke(
            xi: Xi,
            key: K,
            aadLen: BitLength<ULong>,
            inOutLen: BitLength<ULong>,
            notSend: NotSend,
        ): Context<K> =
            Context<K>(
                xi = xi,
                key = key,
                aadLenCtorArg = aadLen,
                inOutLenCtorArg = inOutLen,
                notSend = notSend,
            )

        public fun <K : UpdateBlock> new(key: K, aad: Aad<List<UByte>>, inOutLen: Usize): Result<Context<K>, Unspecified> {
            if (inOutLen > MAX_IN_OUT_LEN) {
                return Result.Err<Context<K>, Unspecified>(Unspecified())
            }
            val inOutLen1 =
                when (val tryResult = fromByteLenBitLengthULong(inOutLen).mapErr({ erase<InputTooLongError<Usize>>(it) })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Context<K>, Unspecified>(tryResult.errValue())
                }
            val aadLen =
                when (val tryResult = fromByteLenBitLengthULong(aad.asRef().size.toUsize()).mapErr({ erase<InputTooLongError<Usize>>(it) })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Context<K>, Unspecified>(tryResult.errValue())
                }
            // NIST SP800-38D Section 5.2.1.1 says that the maximum AAD length is
            // 2**64 - 1 bits, i.e. BitLength<u64>::MAX, so we don't need to do an
            // explicit check here.
            val ctx = Context(xi = Xi(ZERO_BLOCK), key = key, aadLen = aadLen, inOutLen = inOutLen1, notSend = NotSend.VALUE)
            for (ad in aad.value.chunks(BLOCK_LEN)) {
                val block = ZERO_BLOCK.copyOf()
                overwriteAtStart(block.chunksExactMut((block.size + 1).toUsize()).intoRemainder(), ad)
                ctx.updateBlock(block)
            }
            return Result.Ok<Context<K>, Unspecified>(ctx)
        }
    }
}

public fun <K : UpdateBlocks> Context<K>.updateBlocks(input: AsChunks<UByte>) {
    this.key.updateBlocks(this.xi, input)
}

public fun <K : UpdateBlock> Context<K>.updateBlock(a: Block) {
    this.key.updateBlock(this.xi, a)
}

public fun <K : UpdateBlock> Context<K>.preFinish(f: (Block) -> Tag): Tag {
    val block = UByteArray(BLOCK_LEN.toIndex()) { 0u.toUByte() }
    val (alen, clen) = block.chunksExactMut((block.size + 1).toUsize()).intoRemainder().splitAtMut(BLOCK_LEN / 2u)
    run {
        val srcTmp0 = this.aadLen.toBeBytes()
        check(srcTmp0.size == alen.size) { "source slice length (${srcTmp0.size}) does not match destination slice length (${alen.size})" }
        for (idxTmp0 in srcTmp0.indices) alen[idxTmp0] = srcTmp0[idxTmp0]
    }
    run {
        val srcTmp1 = this.inOutLen.toBeBytes()
        check(srcTmp1.size == clen.size) { "source slice length (${srcTmp1.size}) does not match destination slice length (${clen.size})" }
        for (idxTmp1 in srcTmp1.indices) clen[idxTmp1] = srcTmp1[idxTmp1]
    }
    this.updateBlock(block)
    return f(this.xi.value)
}

public interface UpdateBlock {
    public fun updateBlock(xi: Xi, a: Block)
}

public interface UpdateBlocks {
    public fun updateBlocks(xi: Xi, input: AsChunks<UByte>)
}

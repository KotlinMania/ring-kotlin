// port-lint: source aead/aes_gcm.rs
package io.github.kotlinmania.ring.aead.aesgcm

import io.github.kotlinmania.ring.aead.Aad
import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.aead.aes.BLOCK_LEN
import io.github.kotlinmania.ring.aead.aes.EncryptBlock
import io.github.kotlinmania.ring.aead.aes.Iv
import io.github.kotlinmania.ring.aead.aes.KeyBytes
import io.github.kotlinmania.ring.aead.aes.Overlapping
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.aes.increment
import io.github.kotlinmania.ring.aead.aes.one
import io.github.kotlinmania.ring.aead.aesgcm.aarch64.openWhole
import io.github.kotlinmania.ring.aead.aesgcm.aarch64.sealWhole
import io.github.kotlinmania.ring.aead.gcm.Context
import io.github.kotlinmania.ring.aead.gcm.UpdateBlock
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.aead.overlapping.base.IndexError
import io.github.kotlinmania.ring.aead.overlapping.partialblock.PartialBlock
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.arm.Neon
import io.github.kotlinmania.ring.cpu.arm.getFeatureAes
import io.github.kotlinmania.ring.cpu.arm.getFeatureNeon
import io.github.kotlinmania.ring.cpu.arm.getFeaturePmull
import io.github.kotlinmania.ring.cpu.getFeatureUnit
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.AsChunksMut
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.asChunksMut
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.ops.range.RangeFrom
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

public actual sealed class DynKey {
    public class AesHwClMul internal constructor(
        valueCtorArg: Combo<io.github.kotlinmania.ring.aead.aes.hw.Key, io.github.kotlinmania.ring.aead.gcm.clmul.Key>,
    ) : DynKey() {
        public var value: Combo<io.github.kotlinmania.ring.aead.aes.hw.Key, io.github.kotlinmania.ring.aead.gcm.clmul.Key> = valueCtorArg
            internal set

        public operator fun component1(): Combo<io.github.kotlinmania.ring.aead.aes.hw.Key, io.github.kotlinmania.ring.aead.gcm.clmul.Key> = this.value

        public fun copy(value: Combo<io.github.kotlinmania.ring.aead.aes.hw.Key, io.github.kotlinmania.ring.aead.gcm.clmul.Key> = this.value): AesHwClMul = AesHwClMul(valueCtorArg = value)

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is AesHwClMul) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        public companion object {
            public operator fun invoke(
                value: Combo<io.github.kotlinmania.ring.aead.aes.hw.Key, io.github.kotlinmania.ring.aead.gcm.clmul.Key>,
            ): AesHwClMul =
                AesHwClMul(
                    valueCtorArg = value,
                )
        }
    }
    public class Simd internal constructor(
        valueCtorArg: Combo<io.github.kotlinmania.ring.aead.aes.vp.Key, io.github.kotlinmania.ring.aead.gcm.neon.Key>,
    ) : DynKey() {
        public var value: Combo<io.github.kotlinmania.ring.aead.aes.vp.Key, io.github.kotlinmania.ring.aead.gcm.neon.Key> = valueCtorArg
            internal set

        public operator fun component1(): Combo<io.github.kotlinmania.ring.aead.aes.vp.Key, io.github.kotlinmania.ring.aead.gcm.neon.Key> = this.value

        public fun copy(value: Combo<io.github.kotlinmania.ring.aead.aes.vp.Key, io.github.kotlinmania.ring.aead.gcm.neon.Key> = this.value): Simd = Simd(valueCtorArg = value)

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Simd) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        public companion object {
            public operator fun invoke(
                value: Combo<io.github.kotlinmania.ring.aead.aes.vp.Key, io.github.kotlinmania.ring.aead.gcm.neon.Key>,
            ): Simd =
                Simd(
                    valueCtorArg = value,
                )
        }
    }
    public class Fallback internal constructor(
        valueCtorArg: Combo<io.github.kotlinmania.ring.aead.aes.fallback.Key, io.github.kotlinmania.ring.aead.gcm.fallback.Key>,
    ) : DynKey() {
        public var value: Combo<io.github.kotlinmania.ring.aead.aes.fallback.Key, io.github.kotlinmania.ring.aead.gcm.fallback.Key> = valueCtorArg
            internal set

        public operator fun component1(): Combo<io.github.kotlinmania.ring.aead.aes.fallback.Key, io.github.kotlinmania.ring.aead.gcm.fallback.Key> = this.value

        public fun copy(value: Combo<io.github.kotlinmania.ring.aead.aes.fallback.Key, io.github.kotlinmania.ring.aead.gcm.fallback.Key> = this.value): Fallback = Fallback(valueCtorArg = value)

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Fallback) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        public companion object {
            public operator fun invoke(
                value: Combo<io.github.kotlinmania.ring.aead.aes.fallback.Key, io.github.kotlinmania.ring.aead.gcm.fallback.Key>,
            ): Fallback =
                Fallback(
                    valueCtorArg = value,
                )
        }
    }

    public actual open fun clone(): DynKey =
        when (this) {
            is AesHwClMul -> AesHwClMul(this.value.clone())
            is Simd -> Simd(this.value.clone())
            is Fallback -> Fallback(this.value.clone())
        }

    public actual companion object {
        public actual fun new(key: KeyBytes, cpu: Features): Result<DynKey, Unspecified> {
            val cpu1 = cpu.values()
            // x8664 is handled above.
            run {
                val matchVal = Pair(cpu1.getFeatureAes(), cpu1.getFeaturePmull())
                if (matchVal.first != null && matchVal.second != null) {
                    val aes = matchVal.first!!
                    val gcm = matchVal.second!!
                    val aesKey =
                        when (
                            val tryResult =
                                io.github.kotlinmania.ring.aead.aes.hw.Key
                                    .new(key, aes, cpu1.getFeatureUnit())
                        ) {
                            is Result.Ok<*, *> -> tryResult.okValue()
                            is Result.Err<*, *> -> return Result.Err<DynKey, Unspecified>(tryResult.errValue())
                        }
                    val gcmKeyValue = deriveGcmKeyValue(aesKey)
                    val gcmKey =
                        io.github.kotlinmania.ring.aead.gcm.clmul.Key
                            .new(gcmKeyValue, gcm)
                    return Result.Ok<DynKey, Unspecified>(DynKey.AesHwClMul(Combo(aesKey = aesKey, gcmKey = gcmKey)))
                }
                Unit
            }
            when (val matchVal1 = cpu1.getFeatureNeon()) {
                null -> {}
                else -> {
                    val cpu2 = matchVal1
                    return DynKey.newNeon(key, cpu2)
                }
            }
            return DynKey.newFallback(key)
        }

        public fun newNeon(key: KeyBytes, cpu: Neon): Result<DynKey, Unspecified> {
            val aesKey =
                when (
                    val tryResult =
                        io.github.kotlinmania.ring.aead.aes.vp.Key
                            .new(key, cpu)
                ) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<DynKey, Unspecified>(tryResult.errValue())
                }
            val gcmKeyValue = deriveGcmKeyValue(aesKey)
            val gcmKey =
                io.github.kotlinmania.ring.aead.gcm.neon.Key
                    .new(gcmKeyValue, cpu)
            return Result.Ok<DynKey, Unspecified>(DynKey.Simd(Combo(aesKey = aesKey, gcmKey = gcmKey)))
        }

        public actual fun newFallback(key: KeyBytes): Result<DynKey, Unspecified> {
            val aesKey =
                when (
                    val tryResult =
                        io.github.kotlinmania.ring.aead.aes.fallback.Key
                            .new(key)
                ) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<DynKey, Unspecified>(tryResult.errValue())
                }
            val gcmKeyValue = deriveGcmKeyValue(aesKey)
            val gcmKey =
                io.github.kotlinmania.ring.aead.gcm.fallback.Key
                    .new(gcmKeyValue)
            return Result.Ok<DynKey, Unspecified>(DynKey.Fallback(Combo(aesKey = aesKey, gcmKey = gcmKey)))
        }
    }
}

public actual fun seal(destructuredArg0: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>): Result<Tag, Unspecified> {
    val key = destructuredArg0.value
    val ctr = Counter.one(nonce)
    val tagIv = ctr.increment()
    return when (key) {
        is DynKey.AesHwClMul -> {
            val (c) = key
            sealWholePartial(c, aad, inOut, ctr, tagIv, ::sealWhole)
        }
        is DynKey.Simd -> {
            val (c1) = key
            sealStrided(c1, aad, inOut, ctr, tagIv)
        }
        is DynKey.Fallback -> {
            val (c2) = key
            sealStrided(c2, aad, inOut, ctr, tagIv)
        }
    }
}

internal fun <A : EncryptBlock, G : UpdateBlock> sealWholePartial(structArg0: Combo<A, G>, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, ctr: Counter, tagIv: Iv, sealWhole: (A, Context<G>, Counter, AsChunksMut<UByte>) -> Unit): Result<Tag, Unspecified> {
    val aesKey = structArg0.aesKey
    val gcmKey = structArg0.gcmKey
    val auth =
        when (val tryResult = Context.new(gcmKey, aad, inOut.size.toUsize())) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
        }
    val (whole, remainder) = asChunksMut(inOut, BLOCK_LEN)
    sealWhole(aesKey, auth, ctr, whole)
    val remainder1 = PartialBlock.new(Overlapping.from(remainder), BLOCK_LEN).unwrapOrElse({ param0: InputTooLongError<Usize> -> error("unreachable") })
    return sealFinish(aesKey, auth, remainder1, ctr, tagIv)
}

public actual fun open(destructuredArg0: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOutSlice: MutableList<UByte>, src: RangeFrom<Usize>): Result<Tag, Unspecified> {
    val key = destructuredArg0.value
    val ctr = Counter.one(nonce)
    val tagIv = ctr.increment()
    return when (key) {
        is DynKey.AesHwClMul -> {
            val (c) = key
            openWholePartial(c, aad, inOutSlice, src, ctr, tagIv, ::openWhole)
        }
        is DynKey.Simd -> {
            val (c1) = key
            openStrided(c1, aad, inOutSlice, src, ctr, tagIv)
        }
        is DynKey.Fallback -> {
            val (c2) = key
            openStrided(c2, aad, inOutSlice, src, ctr, tagIv)
        }
    }
}

internal fun <A : EncryptBlock, G : UpdateBlock> openWholePartial(structArg0: Combo<A, G>, aad: Aad<List<UByte>>, inOutSlice: MutableList<UByte>, src: RangeFrom<Usize>, ctr: Counter, tagIv: Iv, openWhole: (A, Context<G>, Overlapping, Counter) -> Unit): Result<Tag, Unspecified> {
    val aesKey = structArg0.aesKey
    val gcmKey = structArg0.gcmKey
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
    val remainderLen = inOut.len() % BLOCK_LEN
    val inOutSliceLen = inOutSlice.size.toUsize()
    val wholeInOutSlice = inOutSlice.subList(0, (inOutSliceLen - remainderLen).toIndex())
    val whole = Overlapping.new(wholeInOutSlice, src.clone()).unwrapOrElse({ param0: IndexError -> error("unreachable") })
    val wholeLen = whole.len()
    openWhole(aesKey, auth, whole, ctr)
    val remainder = inOutSlice.subList(wholeLen.toIndex(), inOutSlice.size)
    val remainder1 = Overlapping.new(remainder, src).unwrapOrElse({ param0: IndexError -> error("unreachable") })
    val remainder2 = PartialBlock.new(remainder1, BLOCK_LEN).unwrapOrElse({ param0: InputTooLongError<Usize> -> error("unreachable") })
    return openFinish(aesKey, auth, remainder2, ctr, tagIv)
}

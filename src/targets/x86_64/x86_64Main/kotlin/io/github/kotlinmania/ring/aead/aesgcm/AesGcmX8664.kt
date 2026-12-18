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
import io.github.kotlinmania.ring.aead.aes.vp.RequiredCpuFeatures
import io.github.kotlinmania.ring.aead.aesgcm.vaesclmulavx2.openWholeVaesClmulAvx2
import io.github.kotlinmania.ring.aead.aesgcm.vaesclmulavx2.sealWholeVaesClmulAvx2
import io.github.kotlinmania.ring.aead.gcm.Context
import io.github.kotlinmania.ring.aead.gcm.UpdateBlock
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.aead.overlapping.base.IndexError
import io.github.kotlinmania.ring.aead.overlapping.partialblock.PartialBlock
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.getFeatureAesSsse3ClMulSsse3
import io.github.kotlinmania.ring.cpu.getFeatureAvx2VaesClmul
import io.github.kotlinmania.ring.cpu.getFeatureClMulAvxMovbe
import io.github.kotlinmania.ring.cpu.intel.getFeatureAvx
import io.github.kotlinmania.ring.cpu.intel.getFeatureSsse3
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
    public class VAesClMulAvx2 internal constructor(
        valueCtorArg: Combo<io.github.kotlinmania.ring.aead.aes.hw.Key, io.github.kotlinmania.ring.aead.gcm.vclmulavx2.Key>,
    ) : DynKey() {
        public var value: Combo<io.github.kotlinmania.ring.aead.aes.hw.Key, io.github.kotlinmania.ring.aead.gcm.vclmulavx2.Key> = valueCtorArg
            internal set

        public operator fun component1(): Combo<io.github.kotlinmania.ring.aead.aes.hw.Key, io.github.kotlinmania.ring.aead.gcm.vclmulavx2.Key> = this.value

        public fun copy(value: Combo<io.github.kotlinmania.ring.aead.aes.hw.Key, io.github.kotlinmania.ring.aead.gcm.vclmulavx2.Key> = this.value): VAesClMulAvx2 = VAesClMulAvx2(valueCtorArg = value)

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is VAesClMulAvx2) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        public companion object {
            public operator fun invoke(
                value: Combo<io.github.kotlinmania.ring.aead.aes.hw.Key, io.github.kotlinmania.ring.aead.gcm.vclmulavx2.Key>,
            ): VAesClMulAvx2 =
                VAesClMulAvx2(
                    valueCtorArg = value,
                )
        }
    }
    public class AesHwClMulAvxMovbe internal constructor(
        valueCtorArg: Combo<io.github.kotlinmania.ring.aead.aes.hw.Key, io.github.kotlinmania.ring.aead.gcm.clmulavxmovbe.Key>,
    ) : DynKey() {
        public var value: Combo<io.github.kotlinmania.ring.aead.aes.hw.Key, io.github.kotlinmania.ring.aead.gcm.clmulavxmovbe.Key> = valueCtorArg
            internal set

        public operator fun component1(): Combo<io.github.kotlinmania.ring.aead.aes.hw.Key, io.github.kotlinmania.ring.aead.gcm.clmulavxmovbe.Key> = this.value

        public fun copy(value: Combo<io.github.kotlinmania.ring.aead.aes.hw.Key, io.github.kotlinmania.ring.aead.gcm.clmulavxmovbe.Key> = this.value): AesHwClMulAvxMovbe = AesHwClMulAvxMovbe(valueCtorArg = value)

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is AesHwClMulAvxMovbe) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        public companion object {
            public operator fun invoke(
                value: Combo<io.github.kotlinmania.ring.aead.aes.hw.Key, io.github.kotlinmania.ring.aead.gcm.clmulavxmovbe.Key>,
            ): AesHwClMulAvxMovbe =
                AesHwClMulAvxMovbe(
                    valueCtorArg = value,
                )
        }
    }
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
        valueCtorArg: Combo<io.github.kotlinmania.ring.aead.aes.vp.Key, io.github.kotlinmania.ring.aead.gcm.fallback.Key>,
    ) : DynKey() {
        public var value: Combo<io.github.kotlinmania.ring.aead.aes.vp.Key, io.github.kotlinmania.ring.aead.gcm.fallback.Key> = valueCtorArg
            internal set

        public operator fun component1(): Combo<io.github.kotlinmania.ring.aead.aes.vp.Key, io.github.kotlinmania.ring.aead.gcm.fallback.Key> = this.value

        public fun copy(value: Combo<io.github.kotlinmania.ring.aead.aes.vp.Key, io.github.kotlinmania.ring.aead.gcm.fallback.Key> = this.value): Simd = Simd(valueCtorArg = value)

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Simd) return false
            if (this.value != other.value) return false
            return true
        }

        override fun hashCode(): Int = this.value.hashCode()

        public companion object {
            public operator fun invoke(
                value: Combo<io.github.kotlinmania.ring.aead.aes.vp.Key, io.github.kotlinmania.ring.aead.gcm.fallback.Key>,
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
            is VAesClMulAvx2 -> VAesClMulAvx2(this.value.clone())
            is AesHwClMulAvxMovbe -> AesHwClMulAvxMovbe(this.value.clone())
            is AesHwClMul -> AesHwClMul(this.value.clone())
            is Simd -> Simd(this.value.clone())
            is Fallback -> Fallback(this.value.clone())
        }

    public actual companion object {
        public actual fun new(key: KeyBytes, cpu: Features): Result<DynKey, Unspecified> {
            val cpu1 = cpu.values()
            when (val matchVal = cpu1.getFeatureAesSsse3ClMulSsse3()) {
                null -> {}
                else -> {
                    val aes = matchVal.first
                    val gcm = matchVal.second
                    // 14.3.1 Detection of VEX-Encoded AES and VPCLMULQDQ
                    val aesKey =
                        when (
                            val tryResult =
                                io.github.kotlinmania.ring.aead.aes.hw.Key
                                    .new(key, aes, cpu1.getFeatureAvx())
                        ) {
                            is Result.Ok<*, *> -> tryResult.okValue()
                            is Result.Err<*, *> -> return Result.Err<DynKey, Unspecified>(tryResult.errValue())
                        }
                    val gcmKeyValue = deriveGcmKeyValue(aesKey)
                    val combo =
                        when (val matchVal2 = cpu1.getFeatureAvx2VaesClmul()) {
                            null -> {
                                when (val matchVal1 = cpu1.getFeatureClMulAvxMovbe()) {
                                    null -> {
                                        val gcmKey =
                                            io.github.kotlinmania.ring.aead.gcm.clmul.Key
                                                .new(gcmKeyValue, gcm)
                                        DynKey.AesHwClMul(Combo(aesKey = aesKey, gcmKey = gcmKey))
                                    }
                                    else -> {
                                        val cpu2 = matchVal1
                                        val gcmKey1 =
                                            io.github.kotlinmania.ring.aead.gcm.clmulavxmovbe.Key
                                                .new(gcmKeyValue, cpu2)
                                        DynKey.AesHwClMulAvxMovbe(Combo(aesKey = aesKey, gcmKey = gcmKey1))
                                    }
                                }
                            }
                            else -> {
                                val cpu3 = matchVal2
                                val gcmKey2 =
                                    io.github.kotlinmania.ring.aead.gcm.vclmulavx2.Key
                                        .new(gcmKeyValue, cpu3)
                                DynKey.VAesClMulAvx2(Combo(aesKey = aesKey, gcmKey = gcmKey2))
                            }
                        }
                    return Result.Ok<DynKey, Unspecified>(combo)
                }
            }
            when (val matchVal3 = cpu1.getFeatureSsse3()) {
                null -> {}
                else -> {
                    val cpu4 = matchVal3
                    return DynKey.newSsse3(key, cpu4)
                }
            }
            return DynKey.newFallback(key)
        }

        public fun newSsse3(key: KeyBytes, cpu: RequiredCpuFeatures): Result<DynKey, Unspecified> {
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
                io.github.kotlinmania.ring.aead.gcm.fallback.Key
                    .new(gcmKeyValue)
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
    return when {
        key is DynKey.VAesClMulAvx2 -> {
            val (c) = key
            sealWholePartial(c, aad, inOut, ctr, tagIv, ::sealWholeVaesClmulAvx2)
        }
        key is DynKey.AesHwClMulAvxMovbe -> {
            val aesKey = key.value.aesKey
            val gcmKey = key.value.gcmKey
            io.github.kotlinmania.ring.aead.aesgcm.aeshwclmulmovbe
                .seal(aesKey, gcmKey, ctr, tagIv, aad, inOut)
        }
        key is DynKey.AesHwClMul -> {
            val (c1) = key
            sealStrided(c1, aad, inOut, ctr, tagIv)
        }
        key is DynKey.Simd -> {
            val (c2) = key
            sealStrided(c2, aad, inOut, ctr, tagIv)
        }
        key is DynKey.Fallback -> {
            val (c3) = key
            sealStrided(c3, aad, inOut, ctr, tagIv)
        }
        else -> error("unreachable")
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
    return when {
        key is DynKey.VAesClMulAvx2 -> {
            val (c) = key
            openWholePartial(c, aad, inOutSlice, src, ctr, tagIv, ::openWholeVaesClmulAvx2)
        }
        key is DynKey.AesHwClMulAvxMovbe -> {
            val aesKey = key.value.aesKey
            val gcmKey = key.value.gcmKey
            io.github.kotlinmania.ring.aead.aesgcm.aeshwclmulmovbe
                .open(aesKey, gcmKey, ctr, tagIv, aad, inOutSlice, src)
        }
        key is DynKey.AesHwClMul -> {
            val (c1) = key
            openStrided(c1, aad, inOutSlice, src, ctr, tagIv)
        }
        key is DynKey.Simd -> {
            val (c2) = key
            openStrided(c2, aad, inOutSlice, src, ctr, tagIv)
        }
        key is DynKey.Fallback -> {
            val (c3) = key
            openStrided(c3, aad, inOutSlice, src, ctr, tagIv)
        }
        else -> error("unreachable")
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

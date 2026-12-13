// port-lint: source aead/aes_gcm.rs
package io.github.kotlinmania.ring.aead.aesgcm

import io.github.kotlinmania.ring.aead.Aad
import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.aead.aes.BlockLen
import io.github.kotlinmania.ring.aead.aes.EncryptBlock
import io.github.kotlinmania.ring.aead.aes.EncryptCtr32
import io.github.kotlinmania.ring.aead.aes.Iv
import io.github.kotlinmania.ring.aead.aes.KeyBytes
import io.github.kotlinmania.ring.aead.aes.Overlapping
import io.github.kotlinmania.ring.aead.aes.OverlappingPartialBlock
import io.github.kotlinmania.ring.aead.aes.ZERO_BLOCK
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.aes.increment
import io.github.kotlinmania.ring.aead.aes.one
import io.github.kotlinmania.ring.aead.aes.vp.RequiredCpuFeatures
import io.github.kotlinmania.ring.aead.aesgcm.aarch64.openWhole
import io.github.kotlinmania.ring.aead.aesgcm.aarch64.sealWhole
import io.github.kotlinmania.ring.aead.aesgcm.vaesclmulavx2.openWholeVaesClmulAvx2
import io.github.kotlinmania.ring.aead.aesgcm.vaesclmulavx2.sealWholeVaesClmulAvx2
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
import io.github.kotlinmania.ring.cpu.GetFeature
import io.github.kotlinmania.ring.cpu.arm.Neon
import io.github.kotlinmania.ring.cpu.getFeature
import io.github.kotlinmania.ring.cpu.intel.Aes
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.polyfill.slice.aschunks.asChunks
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.AsChunksMut
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.asChunksMut
import io.github.kotlinmania.ring.polyfill.sliceutil.overwriteAtStart
import io.github.kotlinmania.ring.polyfill.usizeFromU64Saturated
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.mem.get
import io.github.kotlinmania.rustlang.core.ops.range.RangeFrom
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

public open class Key(
    public var value: DynKey,
) {
    public var field0: DynKey
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Key = Key(value)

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

public sealed class DynKey {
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

    public companion object {
        public fun new(key: KeyBytes, cpu: Features): Result<DynKey, Unspecified> {
            val cpu1 = cpu.values()
            when (val matchVal = cpu1.getFeature()) {
                null -> {}
                else -> {
                    val aes = matchVal.first
                    val gcm = matchVal.second
                    // 14.3.1 Detection of VEX-Encoded AES and VPCLMULQDQ
                    val aesKey =
                        when (
                            val tryResult =
                                io.github.kotlinmania.ring.aead.aes.hw.Key
                                    .new(key, aes, cpu1.getFeature())
                        ) {
                            is Result.Ok<*, *> -> tryResult.okValue()
                            is Result.Err<*, *> -> return Result.Err<DynKey, Unspecified>(tryResult.errValue())
                        }
                    val gcmKeyValue = deriveGcmKeyValue(aesKey)
                    val combo =
                        when (val matchVal2 = cpu1.getFeature()) {
                            null -> {
                                when (val matchVal1 = cpu1.getFeature()) {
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
            // x8664 is handled above.
            run {
                val matchVal3 = Pair(cpu1.getFeature(), cpu1.getFeature())
                if (matchVal3.first != null && matchVal3.second != null) {
                    val aes1 = matchVal3.first!!
                    val gcm1 = matchVal3.second!!
                    val aesKey1 =
                        when (
                            val tryResult =
                                io.github.kotlinmania.ring.aead.aes.hw.Key
                                    .new(key, aes1, cpu1.getFeature())
                        ) {
                            is Result.Ok<*, *> -> tryResult.okValue()
                            is Result.Err<*, *> -> return Result.Err<DynKey, Unspecified>(tryResult.errValue())
                        }
                    val gcmKeyValue1 = deriveGcmKeyValue(aesKey1)
                    val gcmKey3 =
                        io.github.kotlinmania.ring.aead.gcm.clmul.Key
                            .new(gcmKeyValue1, gcm1)
                    return Result.Ok<DynKey, Unspecified>(DynKey.AesHwClMul(Combo(aesKey = aesKey1, gcmKey = gcmKey3)))
                } else {
                }
            }
            when (val matchVal4 = cpu1.getFeature()) {
                null -> {}
                else -> {
                    val cpu4 = matchVal4
                    return DynKey.newNeon(key, cpu4)
                }
            }
            when (val matchVal5 = cpu1.getFeature()) {
                null -> {}
                else -> {
                    val cpu5 = matchVal5
                    return DynKey.newSsse3(key, cpu5)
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

        public fun newFallback(key: KeyBytes): Result<DynKey, Unspecified> {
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

internal fun deriveGcmKeyValue(aesKey: EncryptBlock): KeyValue = KeyValue.new(aesKey.encryptBlock(ZERO_BLOCK))

public val CHUNK_BLOCKS: Int = 3 * 1024 / 16

public fun seal(destructuredArg0: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>): Result<Tag, Unspecified> {
    val key = destructuredArg0.value
    val ctr = Counter.one(nonce)
    val tagIv = ctr.increment()
    return when {
        key is DynKey.AesHwClMul -> {
            val (c) = key
            sealWholePartial(c, aad, inOut, ctr, tagIv, ::sealWhole)
        }
        key is DynKey.VAesClMulAvx2 -> {
            val (c1) = key
            sealWholePartial(c1, aad, inOut, ctr, tagIv, ::sealWholeVaesClmulAvx2)
        }
        key is DynKey.AesHwClMulAvxMovbe -> {
            val aesKey = key.value.aesKey
            val gcmKey = key.value.gcmKey
            io.github.kotlinmania.ring.aead.aesgcm.aeshwclmulmovbe
                .seal(aesKey, gcmKey, ctr, tagIv, aad, inOut)
        }
        key is DynKey.AesHwClMul -> {
            val (c2) = key
            sealStrided(c2, aad, inOut, ctr, tagIv)
        }
        key is DynKey.Simd -> {
            val (c3) = key
            sealStrided(c3, aad, inOut, ctr, tagIv)
        }
        key is DynKey.Fallback -> {
            val (c4) = key
            sealStrided(c4, aad, inOut, ctr, tagIv)
        }
        else -> error("unreachable")
    }
}

internal fun <A : EncryptBlock, G : UpdateBlock> sealWholePartial(structArg0: Combo<A, G>, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, ctr: Counter, tagIv: Iv, sealWhole: (A, Context<G>, Counter, AsChunksMut<UByte>) -> Unit): Result<Tag, Unspecified> {
    val aesKey = structArg0.aesKey
    val gcmKey = structArg0.gcmKey
    val auth =
        when (val tryResult = Context.new(gcmKey, aad, inOut.size)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
        }
    val (whole, remainder) = asChunksMut(inOut)
    sealWhole(aesKey, auth, ctr, whole)
    val remainder1 = PartialBlock.new(remainder.into()).unwrapOrElse({ param0: InputTooLongError<Int> -> error("unreachable") })
    return sealFinish(aesKey, auth, remainder1, ctr, tagIv)
}

internal fun <A, G> sealStrided(structArg0: Combo<A, G>, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, ctr: Counter, tagIv: Iv): Result<Tag, Unspecified> where A : EncryptBlock, A : EncryptCtr32, G : UpdateBlock, G : UpdateBlocks {
    val aesKey = structArg0.aesKey
    val gcmKey = structArg0.gcmKey
    val auth =
        when (val tryResult = Context.new(gcmKey, aad, inOut.size)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
        }
    var (whole, remainder) = asChunksMut(inOut)
    for (chunk in whole.chunksMut(CHUNK_BLOCKS)) {
        aesKey.ctr32EncryptWithin(chunk.asFlattenedMut().into(), ctr)
        auth.updateBlocks(chunk.asRef())
    }
    val remainder1 = PartialBlock.new(remainder.into()).unwrapOrElse({ param0: InputTooLongError<Int> -> error("unreachable") })
    return sealFinish(aesKey, auth, remainder1, ctr, tagIv)
}

internal fun <A : EncryptBlock, G : UpdateBlock> sealFinish(aesKey: A, auth: Context<G>, remainder: OverlappingPartialBlock, ctr: Counter, tagIv: Iv): Result<Tag, Unspecified> {
    val remainderLen = remainder.len()
    if (remainderLen > 0) {
        val input = ZERO_BLOCK
        overwriteAtStart(input, remainder.input())
        val output = aesKey.encryptIvXorBlock(Iv.from(ctr), input)
        output[remainderLen until output.size].fill(0)
        auth.updateBlock(output)
        remainder.overwriteAtStart(output)
    }
    return Result.Ok<Tag, Unspecified>(finish(aesKey, auth, tagIv))
}

public fun open(destructuredArg0: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOutSlice: MutableList<UByte>, src: RangeFrom<Int>): Result<Tag, Unspecified> {
    val key = destructuredArg0.value
    val ctr = Counter.one(nonce)
    val tagIv = ctr.increment()
    return when {
        key is DynKey.AesHwClMul -> {
            val (c) = key
            openWholePartial(c, aad, inOutSlice, src, ctr, tagIv, ::openWhole)
        }
        key is DynKey.VAesClMulAvx2 -> {
            val (c1) = key
            openWholePartial(c1, aad, inOutSlice, src, ctr, tagIv, ::openWholeVaesClmulAvx2)
        }
        key is DynKey.AesHwClMulAvxMovbe -> {
            val aesKey = key.value.aesKey
            val gcmKey = key.value.gcmKey
            io.github.kotlinmania.ring.aead.aesgcm.aeshwclmulmovbe
                .open(aesKey, gcmKey, ctr, tagIv, aad, inOutSlice, src)
        }
        key is DynKey.AesHwClMul -> {
            val (c2) = key
            openStrided(c2, aad, inOutSlice, src, ctr, tagIv)
        }
        key is DynKey.Simd -> {
            val (c3) = key
            openStrided(c3, aad, inOutSlice, src, ctr, tagIv)
        }
        key is DynKey.Fallback -> {
            val (c4) = key
            openStrided(c4, aad, inOutSlice, src, ctr, tagIv)
        }
        else -> error("unreachable")
    }
}

internal fun <A : EncryptBlock, G : UpdateBlock> openWholePartial(structArg0: Combo<A, G>, aad: Aad<List<UByte>>, inOutSlice: MutableList<UByte>, src: RangeFrom<Int>, ctr: Counter, tagIv: Iv, openWhole: (A, Context<G>, Overlapping, Counter) -> Unit): Result<Tag, Unspecified> {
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
    val remainderLen = inOut.len() % BlockLen
    val inOutSliceLen = inOutSlice.size
    val wholeInOutSlice = inOutSlice.subList(0, (inOutSliceLen - remainderLen))
    val whole = Overlapping.new(wholeInOutSlice, src.clone()).unwrapOrElse({ param0: IndexError -> error("unreachable") })
    val wholeLen = whole.len()
    openWhole(aesKey, auth, whole, ctr)
    val remainder = inOutSlice.subList(wholeLen, inOutSlice.size)
    val remainder1 = Overlapping.new(remainder, src).unwrapOrElse({ param0: IndexError -> error("unreachable") })
    val remainder2 = PartialBlock.new(remainder1).unwrapOrElse({ param0: InputTooLongError<Int> -> error("unreachable") })
    return openFinish(aesKey, auth, remainder2, ctr, tagIv)
}

internal fun <A, G> openStrided(structArg0: Combo<A, G>, aad: Aad<List<UByte>>, inOutSlice: MutableList<UByte>, src: RangeFrom<Int>, ctr: Counter, tagIv: Iv): Result<Tag, Unspecified> where A : EncryptBlock, A : EncryptCtr32, G : UpdateBlock, G : UpdateBlocks {
    val aesKey = structArg0.aesKey
    val gcmKey = structArg0.gcmKey
    val inOut =
        when (val tryResult = Overlapping.new(inOutSlice, src.clone()).mapErr({ erase<IndexError>(it) })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
        }
    val input = inOut.input()
    val inputLen = input.size
    val auth =
        when (val tryResult = Context.new(gcmKey, aad, inputLen)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
        }
    val remainderLen = inputLen % BlockLen
    val wholeLen = inputLen - remainderLen
    val inPrefixLen = src.start
    run {
        var chunkLen = CHUNK_BLOCKS * BlockLen
        var output = 0
        var input1 = inPrefixLen
        while (true) {
            if (wholeLen - output < chunkLen) {
                chunkLen = wholeLen - output
            }
            val ciphertext = ((((inOutSlice).subList(input1, (inOutSlice).size))).subList(0, chunkLen))
            val (ciphertext1, leftover) = asChunks(ciphertext)
            check(leftover.size == 0)
            if (ciphertext1.isEmpty()) {
                break
            }
            auth.updateBlocks(ciphertext1)
            val chunk =
                when (val tryResult = Overlapping.new(((inOutSlice).subList(output, (inOutSlice).size)).subList(0, (chunkLen + inPrefixLen)), inPrefixLen until Int.MAX_VALUE).mapErr({ erase<IndexError>(it) })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Tag, Unspecified>(tryResult.errValue())
                }
            aesKey.ctr32EncryptWithin(chunk, ctr)
            output += chunkLen
            input1 += chunkLen
        }
    }
    val inOut1 = Overlapping.new(inOutSlice.subList(wholeLen, inOutSlice.size), src).unwrapOrElse({ param0: IndexError -> error("unreachable") })
    val inOut2 = PartialBlock.new(inOut1).unwrapOrElse({ param0: InputTooLongError<Int> -> error("unreachable") })
    return openFinish(aesKey, auth, inOut2, ctr, tagIv)
}

internal fun <A : EncryptBlock, G : UpdateBlock> openFinish(aesKey: A, auth: Context<G>, remainder: OverlappingPartialBlock, ctr: Counter, tagIv: Iv): Result<Tag, Unspecified> {
    if (remainder.len() > 0) {
        val input = ZERO_BLOCK
        overwriteAtStart(input, remainder.input())
        auth.updateBlock(input)
        remainder.overwriteAtStart(aesKey.encryptIvXorBlock(Iv.from(ctr), input))
    }
    return Result.Ok<Tag, Unspecified>(finish(aesKey, auth, tagIv))
}

internal fun <A : EncryptBlock, G : UpdateBlock> finish(aesKey: A, gcmCtx: Context<G>, tagIv: Iv): Tag {
    // Finalize the tag and return it.
    return gcmCtx.preFinish({ preTag -> Tag(aesKey.encryptIvXorBlock(tagIv, preTag)) })
}

// [NIST SP800-38D] Section 5.2.1.1. Note that [RFC 5116 Section 5.1] and
// [RFC 5116 Section 5.2] have an off-by-one error in `P_MAX`.
//
// [NIST SP800-38D]:
// http://nvlpubs.nist.gov/nistpubs/Legacy/SP/nistspecialpublication800-38d.pdf
// [RFC 5116 Section 5.1]: https://tools.ietf.org/html/rfc5116#section-5.1
// [RFC 5116 Section 5.2]: https://tools.ietf.org/html/rfc5116#section-5.2
public val MAX_INPUT_LEN_BOUNDED_BY_NIST: Unit = check(MAX_IN_OUT_LEN == usizeFromU64Saturated(((1uL shl 39) - 256uL) / 8uL))

public val MAX_IN_OUT_LEN: Int = maxInputLen(BlockLen, 2)

public open class Combo<Aes, Gcm>(
    public var aesKey: Aes,
    public var gcmKey: Gcm,
) {
    public open fun clone(): Combo<Aes, Gcm> = Combo(aesKey, gcmKey)

    public companion object
}

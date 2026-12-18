// port-lint: source aead/aes_gcm.rs
package io.github.kotlinmania.ring.aead.aesgcm

import io.github.kotlinmania.ring.aead.Aad
import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.aead.aes.KeyBytes
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.aes.increment
import io.github.kotlinmania.ring.aead.aes.one
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.ops.range.RangeFrom
import io.github.kotlinmania.rustlang.core.result.Result

public actual sealed class DynKey {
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
            is Fallback -> Fallback(this.value.clone())
        }

    public actual companion object {
        public actual fun new(key: KeyBytes, cpu: Features): Result<DynKey, Unspecified> {
            cpu.values()
            return DynKey.newFallback(key)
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
        is DynKey.Fallback -> {
            val (c) = key
            sealStrided(c, aad, inOut, ctr, tagIv)
        }
    }
}

public actual fun open(destructuredArg0: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOutSlice: MutableList<UByte>, src: RangeFrom<Usize>): Result<Tag, Unspecified> {
    val key = destructuredArg0.value
    val ctr = Counter.one(nonce)
    val tagIv = ctr.increment()
    return when (key) {
        is DynKey.Fallback -> {
            val (c) = key
            openStrided(c, aad, inOutSlice, src, ctr, tagIv)
        }
    }
}

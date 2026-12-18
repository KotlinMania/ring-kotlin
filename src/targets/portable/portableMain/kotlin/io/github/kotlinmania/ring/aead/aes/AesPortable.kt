// port-lint: source aead/aes.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.aes

import io.github.kotlinmania.ring.aead.quic.Sample
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.result.Result

public actual sealed class Key {
    public data class Fallback(
        public var value: io.github.kotlinmania.ring.aead.aes.fallback.Key,
    ) : Key()

    public actual open fun clone(): Key =
        when (this) {
            is Fallback -> Fallback(this.value.clone())
        }

    public actual open fun encryptBlock(a: Block): Block =
        when (this) {
            is Key.Fallback -> {
                val (inner) = this
                inner.encryptBlock(a)
            }
        }

    public actual open fun newMask(sample: Sample): UByteArray {
        val sliceVal = this.encryptBlock(sample)
        val b0 = sliceVal[0]
        val b1 = sliceVal[1]
        val b2 = sliceVal[2]
        val b3 = sliceVal[3]
        val b4 = sliceVal[4]
        return ubyteArrayOf(b0, b1, b2, b3, b4)
    }

    public actual companion object {
        public actual fun new(bytes: KeyBytes, cpuFeatures: Features): Result<Key, Unspecified> {
            return Result.Ok<Key, Unspecified>(
                Key.Fallback(
                    when (
                        val tryResult =
                            io.github.kotlinmania.ring.aead.aes.fallback.Key
                                .new(bytes)
                    ) {
                        is Result.Ok<*, *> -> tryResult.okValue()
                        is Result.Err<*, *> -> return Result.Err<Key, Unspecified>(tryResult.errValue())
                    },
                ),
            )
        }
    }
}

// port-lint: source aead/aes.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.aes

import io.github.kotlinmania.ring.aead.quic.Sample
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.getFeatureAesSsse3
import io.github.kotlinmania.ring.cpu.getFeatureAvx
import io.github.kotlinmania.ring.cpu.getFeatureSsse3
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.result.Result

public actual sealed class Key {
    public data class Hw(
        public var value: io.github.kotlinmania.ring.aead.aes.hw.Key,
    ) : Key()
    public data class Vp(
        public var value: io.github.kotlinmania.ring.aead.aes.vp.Key,
    ) : Key()
    public data class Fallback(
        public var value: io.github.kotlinmania.ring.aead.aes.fallback.Key,
    ) : Key()

    public actual open fun clone(): Key =
        when (this) {
            is Hw -> Hw(this.value.clone())
            is Vp -> Vp(this.value.clone())
            is Fallback -> Fallback(this.value.clone())
        }

    public actual open fun encryptBlock(a: Block): Block =
        when (this) {
            is Key.Hw -> {
                val (inner) = this
                inner.encryptBlock(a)
            }
            is Key.Vp -> {
                val (inner1) = this
                inner1.encryptBlock(a)
            }
            is Key.Fallback -> {
                val (inner2) = this
                inner2.encryptBlock(a)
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
            when (val matchVal = cpuFeatures.getFeatureAesSsse3()) {
                null -> {}
                else -> {
                    val hwFeatures = matchVal
                    return Result.Ok<Key, Unspecified>(
                        Key.Hw(
                            when (
                                val tryResult =
                                    io.github.kotlinmania.ring.aead.aes.hw.Key
                                        .new(bytes, hwFeatures, cpuFeatures.getFeatureAvx())
                            ) {
                                is Result.Ok<*, *> -> tryResult.okValue()
                                is Result.Err<*, *> -> return Result.Err<Key, Unspecified>(tryResult.errValue())
                            },
                        ),
                    )
                }
            }
            when (val matchVal1 = cpuFeatures.getFeatureSsse3()) {
                null -> {}
                else -> {
                    val vpFeatures = matchVal1
                    return Result.Ok<Key, Unspecified>(
                        Key.Vp(
                            when (
                                val tryResult =
                                    io.github.kotlinmania.ring.aead.aes.vp.Key
                                        .new(bytes, vpFeatures)
                            ) {
                                is Result.Ok<*, *> -> tryResult.okValue()
                                is Result.Err<*, *> -> return Result.Err<Key, Unspecified>(tryResult.errValue())
                            },
                        ),
                    )
                }
            }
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

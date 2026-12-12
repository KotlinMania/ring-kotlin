// port-lint: source aead/aes.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.aes

import io.github.kotlinmania.cfgif.cfgif.cfgIf
import io.github.kotlinmania.ring.aead.aes.ffi.AesKey
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.aead.overlapping.partialblock.PartialBlock
import io.github.kotlinmania.ring.aead.quic.Sample
import io.github.kotlinmania.ring.bb.xor16
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.getFeature
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.polyfill.unwrapconst.unwrapConst
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU32
import io.github.kotlinmania.rustlang.core.num.wrappingAdd
import io.github.kotlinmania.rustlang.core.result.Result

public typealias Overlapping = io.github.kotlinmania.ring.aead.overlapping.base.Overlapping<UByte>

public typealias OverlappingPartialBlock = PartialBlock<UByte>

public sealed class Key {
    public data class Hw(
        public var value: io.github.kotlinmania.ring.aead.aes.hw.Key,
    ) : Key()
    public data class Vp(
        public var value: io.github.kotlinmania.ring.aead.aes.vp.Key,
    ) : Key()
    public data class Fallback(
        public var value: io.github.kotlinmania.ring.aead.aes.fallback.Key,
    ) : Key()

    public open fun encryptBlock(a: Block): Block =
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

    public open fun newMask(sample: Sample): UByteArray {
        val sliceVal = this.encryptBlock(sample)
        val b0 = sliceVal[0]
        val b1 = sliceVal[1]
        val b2 = sliceVal[2]
        val b3 = sliceVal[3]
        val b4 = sliceVal[4]
        return ubyteArrayOf(b0, b1, b2, b3, b4)
    }

    public companion object {
        public fun new(bytes: KeyBytes, cpuFeatures: Features): Result<Key, Unspecified> {
            when (val matchVal = cpuFeatures.getFeature()) {
                null -> {}
                else -> {
                    val hwFeatures = matchVal
                    return Result.Ok<Key, Unspecified>(
                        Key.Hw(
                            when (
                                val tryResult =
                                    io.github.kotlinmania.ring.aead.aes.hw.Key
                                        .new(bytes, hwFeatures, cpuFeatures.getFeature())
                            ) {
                                is Result.Ok<*, *> -> tryResult.okValue()
                                is Result.Err<*, *> -> return Result.Err<Key, Unspecified>(tryResult.errValue())
                            },
                        ),
                    )
                }
            }
            when (val matchVal1 = cpuFeatures.getFeature()) {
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

public val AES_128_KEY_LEN: Int = 128 / 8

public val AES_256_KEY_LEN: Int = 256 / 8

public sealed class KeyBytes {
    public data class Aes128(
        public var value: UByteArray,
    ) : KeyBytes()
    public data class Aes256(
        public var value: UByteArray,
    ) : KeyBytes()
}

// `Counter` is `ffi.Counter` as its representation is dictated by its use in
// the FFI.
public fun Counter.Companion.one(nonce: Nonce): Counter {
    val value = UByteArray(BLOCK_LEN) { 0u.toUByte() }
    nonce.asRef().copyInto(value, destinationOffset = 0)
    value[BLOCK_LEN - 1] = 1u.toUByte()
    return Counter(value)
}

public fun Counter.increment(): Iv {
    val ONE: NonZeroU32 = unwrapConst(NonZeroU32.new(1u))
    val iv = Iv(this.value)
    this.incrementByLessSafe(ONE)
    return iv
}

public fun Counter.incrementByLessSafe(incrementBy: NonZeroU32) {
    val sliceVal = this.value
    val c0 = sliceVal[sliceVal.size - 4]
    val c1 = sliceVal[sliceVal.size - 3]
    val c2 = sliceVal[sliceVal.size - 2]
    val c3 = sliceVal[sliceVal.size - 1]
    val oldValue: UInt =
        run {
            val bytesTmp0 = ubyteArrayOf(c0, c1, c2, c3)
            ((bytesTmp0[0].toUInt() shl 24) or (bytesTmp0[1].toUInt() shl 16) or (bytesTmp0[2].toUInt() shl 8) or bytesTmp0[3].toUInt())
        }
    val newValue = oldValue.wrappingAdd(incrementBy.get().toUInt())
    ubyteArrayOf(c0, c1, c2, c3) = UInt.toBeBytes(newValue)
}

/**
 * The IV for a single block encryption.
 *
 * Intentionally not `Clone` to ensure each is used only once.
 */
public open class Iv(
    public var value: Block,
) {
    public var field0: Block
        get() = value
        set(v) {
            value = v
        }

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Iv> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Iv",
                    fields =
                        listOf(
                            FieldSpec("value", ((BLOCK_LEN).toLong() * (PrimitiveLayouts.U8).strideBytes), 1L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Iv(
                        (PrimitiveArrayLayouts.uByteArray(BLOCK_LEN)).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uByteArray(BLOCK_LEN)).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Iv> = TYPE_LAYOUT

        public fun from(counter: Counter): Iv = Iv(counter.value)
    }
}

public typealias Block = UByteArray

public val BLOCK_LEN: Int = 16

public val ZERO_BLOCK: Block = UByteArray(BLOCK_LEN) { 0u.toUByte() }

public interface EncryptBlock {
    public fun encryptBlock(block: Block): Block

    public fun encryptIvXorBlock(iv: Iv, block: Block): Block
}

public interface EncryptCtr32 {
    public fun ctr32EncryptWithin(inOut: Overlapping, ctr: Counter)
}

internal fun encryptBlockUsingEncryptIvXorBlock(key: EncryptBlock, block: Block): Block = key.encryptIvXorBlock(Iv(block), ZERO_BLOCK)

internal fun encryptIvXorBlockUsingEncryptBlock(key: EncryptBlock, iv: Iv, block: Block): Block {
    val encryptedIv = key.encryptBlock(iv.value)
    return xor16(encryptedIv, block)
}

internal fun encryptIvXorBlockUsingCtr32(key: EncryptCtr32, iv: Iv, block: Block): Block {
    val ctr = Counter(iv.value)
    // This is OK because we're only encrypting one block.
    key.ctr32EncryptWithin(block.asMut().into(), ctr)
    return block
}

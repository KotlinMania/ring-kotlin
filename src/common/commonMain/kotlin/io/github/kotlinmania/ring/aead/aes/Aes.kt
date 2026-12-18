// port-lint: source aead/aes.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.aes

import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.nonce.NONCE_LEN
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.aead.overlapping.partialblock.PartialBlock
import io.github.kotlinmania.ring.aead.quic.Sample
import io.github.kotlinmania.ring.bb.xor16
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.polyfill.unwrapconst.unwrapConst
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroU32
import io.github.kotlinmania.rustlang.core.num.wrappingAdd
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.slice.get
import io.github.kotlinmania.rustlang.core.slice.set
import io.github.kotlinmania.rustlang.core.toUsize

public typealias Overlapping = io.github.kotlinmania.ring.aead.overlapping.base.Overlapping<UByte>

public typealias OverlappingPartialBlock = PartialBlock<UByte>

public expect sealed class Key {
    public fun clone(): Key

    public fun encryptBlock(a: Block): Block

    public fun newMask(sample: Sample): UByteArray

    public companion object {
        public fun new(bytes: KeyBytes, cpuFeatures: Features): Result<Key, Unspecified>
    }
}

public val AES_128_KEY_LEN: Usize = 128u.toUsize() / 8u.toUsize()

public val AES_256_KEY_LEN: Usize = 256u.toUsize() / 8u.toUsize()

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
    val value = UByteArray(BLOCK_LEN.toIndex()) { 0u.toUByte() }
    run {
        val copyLen0 = value.size
        val copyEnd0 = NONCE_LEN.toIndex()
        val srcTmp0 = nonce.asRef()
        check(0 in 0..copyEnd0 && copyEnd0 <= copyLen0 && srcTmp0.size == copyEnd0 - 0) { "source slice length (${srcTmp0.size}) does not match destination slice length (${copyEnd0 - 0})" }
        srcTmp0.copyInto(value, destinationOffset = 0)
    }
    value[BLOCK_LEN - 1u] = 1u.toUByte()
    return Counter(value)
}

public fun Counter.increment(): Iv {
    val ONE: NonZeroU32 = unwrapConst(NonZeroU32.new(1u))
    val iv = Iv(this.value)
    this.incrementByLessSafe(ONE)
    return iv
}

public fun Counter.incrementByLessSafe(incrementBy: NonZeroU32) {
    val elements = this.value
    val oldValue: UInt =
        run {
            val bytesTmp1 = ubyteArrayOf(elements[elements.size.toUsize() - 4u], elements[elements.size.toUsize() - 3u], elements[elements.size.toUsize() - 2u], elements[elements.size.toUsize() - 1u])
            ((bytesTmp1[0].toUInt() shl 24) or (bytesTmp1[1].toUInt() shl 16) or (bytesTmp1[2].toUInt() shl 8) or bytesTmp1[3].toUInt())
        }
    val newValue = oldValue.wrappingAdd(incrementBy.get())
    run {
        val sliceVal =
            run {
                val rawBits = newValue
                ubyteArrayOf((rawBits shr 24).toUByte(), (rawBits shr 16).toUByte(), (rawBits shr 8).toUByte(), rawBits.toUByte())
            }
        val part0 = sliceVal[0]
        val part1 = sliceVal[1]
        val part2 = sliceVal[2]
        val part3 = sliceVal[3]
        elements[elements.size.toUsize() - 4u] = part0
        elements[elements.size.toUsize() - 3u] = part1
        elements[elements.size.toUsize() - 2u] = part2
        elements[elements.size.toUsize() - 1u] = part3
    }
    this.value = elements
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
                        (PrimitiveArrayLayouts.uByteArray(BLOCK_LEN.toIndex())).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uByteArray(BLOCK_LEN.toIndex())).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Iv> = TYPE_LAYOUT

        public fun from(counter: Counter): Iv = Iv(counter.value)
    }
}

public typealias Block = UByteArray

public val BLOCK_LEN: Usize = 16u.toUsize()

public val ZERO_BLOCK: Block = UByteArray(BLOCK_LEN.toIndex()) { 0u.toUByte() }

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
    val block1 = block.copyOf()
    val ctr = Counter(iv.value)
    // This is OK because we're only encrypting one block.
    key.ctr32EncryptWithin(Overlapping.from(block1.chunksExactMut((block1.size + 1).toUsize()).intoRemainder()), ctr)
    return block1
}

// port-lint: source aead/chacha.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha

import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.aead.quic.Sample
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.polyfill.arraysplitmap.arraySplitMapU8x12ToU32x3
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.allocateNativeCell
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.toUsize

public typealias Overlapping = io.github.kotlinmania.ring.aead.overlapping.base.Overlapping<UByte>

public expect class Key(
    words: UIntArray,
) {
    public var words: UIntArray

    public fun clone(): Key

    public fun encryptSingleBlockWithCtr0(nonce: Nonce, inOut: UByteArray, cpu: Features, n: Usize = inOut.size.toUsize()): Counter

    public fun newMask(sample: Sample): UByteArray

    public fun encrypt(counter: Counter, inOut: Overlapping, cpu: Features)

    public fun wordsLessSafe(): UIntArray

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Key>

        public fun typeLayout(): StructTypeLayout<Key>

        public fun new(value: UByteArray): Key
    }
}

/**
 * Counter || Nonce, all native endian.
 */
public open class Counter internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<UIntArray> = PrimitiveArrayLayouts.uIntArray(4),
) {
    public var field0: UIntArray
        get() = value
        set(v) {
            value = v
        }

    public var value: UIntArray
        get() = fieldLayout.readNative(fieldStorage.rawAddress)
        set(value) {
            fieldLayout.writeNative(fieldStorage.rawAddress, value)
        }

    internal constructor(value: UIntArray, fieldLayout: TypeLayout<UIntArray> = PrimitiveArrayLayouts.uIntArray(4)) : this(allocateNativeCell(value, fieldLayout), fieldLayout)

    public fun pointerLayout(): TypeLayout<Counter> = TransparentTypeLayout(fieldLayout, { ptr, layout -> Counter(ptr, layout) }, { it.value })

    /**
     * This is "less safe" because it hands off management of the counter to
     * the caller.
     */
    public open fun intoWordsLessSafe(): UIntArray = this.value

    public companion object {
        public operator fun invoke(value: UIntArray, fieldLayout: TypeLayout<UIntArray> = PrimitiveArrayLayouts.uIntArray(4)): Counter = Counter(value, fieldLayout)

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<UIntArray> = PrimitiveArrayLayouts.uIntArray(4)): Counter = Counter(fieldStorage, fieldLayout)

        public fun typeLayout(): TypeLayout<Counter> = TransparentTypeLayout(PrimitiveArrayLayouts.uIntArray(4), { ptr, layout -> Counter(ptr, layout) }, { it.value })

        // Nonce-reuse: the caller must only use the first counter (0) for at most
        // a single block.
        public fun zeroOneLessSafe(nonce: Nonce, fieldLayout: TypeLayout<UIntArray> = PrimitiveArrayLayouts.uIntArray(4)): Pair<Counter, Counter> {
            val ctr0 = Counter.fromNonceAndCtr(nonce, 0u, fieldLayout = PrimitiveArrayLayouts.uIntArray(4))
            val sliceVal = ctr0.value
            val n0 = sliceVal[1]
            val n1 = sliceVal[2]
            val n2 = sliceVal[3]
            val ctr1 = Counter(uintArrayOf(1u, n0, n1, n2), fieldLayout = PrimitiveArrayLayouts.uIntArray(4))
            return Pair(ctr0, ctr1)
        }

        public fun fromNonceAndCtr(nonce: Nonce, ctr: UInt, fieldLayout: TypeLayout<UIntArray> = PrimitiveArrayLayouts.uIntArray(4)): Counter {
            val (n0, n1, n2) = arraySplitMapU8x12ToU32x3(nonce.asRef(), { bytes: UByteArray -> ((bytes[3].toUInt() shl 24) or (bytes[2].toUInt() shl 16) or (bytes[1].toUInt() shl 8) or bytes[0].toUInt()) })
            return Counter(uintArrayOf(ctr, n0, n1, n2), fieldLayout = PrimitiveArrayLayouts.uIntArray(4))
        }
    }
}

public val KEY_LEN: Usize = 32u.toUsize()

public val BLOCK_LEN: Usize = 64u.toUsize()

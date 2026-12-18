// port-lint: source aead/gcm/ffi.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.ffi

import io.github.kotlinmania.ring.bb.xor16
import io.github.kotlinmania.ring.polyfill.arraysplitmap.arraySplitMapU8x16ToU64x2
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.allocateNativeCell
import io.github.kotlinmania.rustlang.core.mem.fixedListTypeLayout
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.toUsize

public val BLOCK_LEN: Usize = 16u.toUsize()

public typealias Block = UByteArray

public val ZERO_BLOCK: Block = UByteArray(BLOCK_LEN.toIndex()) { 0u.toUByte() }

public open class KeyValue(
    public var value: ULongArray,
) {
    public var field0: ULongArray
        get() = value
        set(v) {
            value = v
        }

    public open fun intoInner(): ULongArray = this.value

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<KeyValue> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "KeyValue",
                    fields =
                        listOf(
                            FieldSpec("value", 16L, 8L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    KeyValue(
                        (PrimitiveArrayLayouts.uLongArray(2)).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uLongArray(2)).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<KeyValue> = TYPE_LAYOUT

        public fun new(value: Block): KeyValue = KeyValue(arraySplitMapU8x16ToU64x2(value, { bytes: UByteArray -> ((bytes[0].toULong() shl 56) or (bytes[1].toULong() shl 48) or (bytes[2].toULong() shl 40) or (bytes[3].toULong() shl 32) or (bytes[4].toULong() shl 24) or (bytes[5].toULong() shl 16) or (bytes[6].toULong() shl 8) or bytes[7].toULong()) }))
    }
}

public expect class HTable {
    public var htable: List<U128>

    public fun pointerLayout(): TypeLayout<HTable>

    public fun clone(): HTable

    public companion object {
        public operator fun invoke(htable: List<U128>, fieldLayout: TypeLayout<List<U128>> = fixedListTypeLayout(U128.typeLayout(), HTABLE_LEN.toIndex())): HTable

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<List<U128>> = fixedListTypeLayout(U128.typeLayout(), HTABLE_LEN.toIndex())): HTable

        public fun typeLayout(): TypeLayout<HTable>
    }
}

public open class U128(
    public var hi: ULong,
    public var lo: ULong,
) {
    public open fun clone(): U128 = U128(hi, lo)

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<U128> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "U128",
                    fields =
                        listOf(
                            FieldSpec("hi", 8L, 8L),
                            FieldSpec("lo", 8L, 8L),
                        ),
                    repr = ReprKind.C,
                ),
                { addr ->
                    U128(
                        (PrimitiveLayouts.U64).readNative(addr),
                        (PrimitiveLayouts.U64).readNative(addr + 8L),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.U64).writeNative(addr, value.hi)
                    (PrimitiveLayouts.U64).writeNative(addr + 8L, value.lo)
                },
            )

        public fun typeLayout(): StructTypeLayout<U128> = TYPE_LAYOUT
    }
}

public val HTABLE_LEN: Usize = 16u.toUsize()

public open class Xi internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<Block> = PrimitiveArrayLayouts.uByteArray(BLOCK_LEN.toIndex()),
) {
    public var field0: Block
        get() = value
        set(v) {
            value = v
        }

    public var value: Block
        get() = fieldLayout.readNative(fieldStorage.rawAddress)
        set(value) {
            fieldLayout.writeNative(fieldStorage.rawAddress, value)
        }

    internal constructor(value: Block, fieldLayout: TypeLayout<Block> = PrimitiveArrayLayouts.uByteArray(BLOCK_LEN.toIndex())) : this(allocateNativeCell(value, fieldLayout), fieldLayout)

    public fun pointerLayout(): TypeLayout<Xi> = TransparentTypeLayout(fieldLayout, { ptr, layout -> Xi(ptr, layout) }, { it.value })

    public open fun bitxorAssign(a: Block) {
        this.value = xor16(this.value, a)
    }

    public companion object {
        public operator fun invoke(value: Block, fieldLayout: TypeLayout<Block> = PrimitiveArrayLayouts.uByteArray(BLOCK_LEN.toIndex())): Xi = Xi(value, fieldLayout)

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<Block> = PrimitiveArrayLayouts.uByteArray(BLOCK_LEN.toIndex())): Xi = Xi(fieldStorage, fieldLayout)

        public fun typeLayout(): TypeLayout<Xi> = TransparentTypeLayout(PrimitiveArrayLayouts.uByteArray(BLOCK_LEN.toIndex()), { ptr, layout -> Xi(ptr, layout) }, { it.value })
    }
}

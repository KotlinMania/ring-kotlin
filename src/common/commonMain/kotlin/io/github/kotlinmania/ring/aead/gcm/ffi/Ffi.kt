// port-lint: source aead/gcm/ffi.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.ffi

import io.github.kotlinmania.ring.bb.xor16
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.mem.AlignedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.allocateNativeCell
import io.github.kotlinmania.rustlang.core.mem.fixedListTypeLayout
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.slice.asPtr

// SAFETY:
//  * The function `$ name` must meet the contract of the `f` paramweter of
//    `ghash()`.

public fun interface NewInitCallback {
    public operator fun invoke(hTable: HTable, arg1: ULongArray)
}

public fun interface GmultFCallback {
    public operator fun invoke(xi: Xi, hTable: HTable)
}

public fun interface GhashFCallback {
    public operator fun invoke(xi: Xi, htable: HTable, inp: ConstPtr, len: NonZeroSizeT)
}

public val BLOCK_LEN: Int = 16

public typealias Block = UByteArray

public val ZERO_BLOCK: Block = UByteArray(BLOCK_LEN) { 0u.toUByte() }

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

        public fun new(value: Block): KeyValue = KeyValue(value.arraySplitMap(ULong::fromBeBytes))
    }
}

// The alignment is required by some assembly code, such as `ghash - ssse3 - *`.
public open class HTable internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<List<U128>> = NativeHandleTypeLayout(),
) {
    public var htable: List<U128>
        get() = fieldLayout.readNative(fieldStorage.rawAddress)
        set(value) {
            fieldLayout.writeNative(fieldStorage.rawAddress, value)
        }

    internal constructor(htable: List<U128>, fieldLayout: TypeLayout<List<U128>> = NativeHandleTypeLayout()) : this(allocateNativeCell(htable, AlignedTypeLayout(fieldLayout, 16L)), AlignedTypeLayout(fieldLayout, 16L))

    public fun pointerLayout(): TypeLayout<HTable> = TransparentTypeLayout(fieldLayout, { ptr, layout -> HTable(ptr, layout) }, { it.htable })

    public open fun clone(): HTable = HTable(htable, fieldLayout)

    /**
     * SAFETY:
     *   * `f` must read `len` bytes from `inp`; it may assume
     *     that `len` is a (non-zero) multiple of `BLOCK_LEN`.
     *   * `f` may inspect CPU features.
     */
    public open fun gmult(f: GmultFCallback, xi: Xi) {
        f(xi, this)
    }

    public open fun ghash(f: GhashFCallback, xi: Xi, input: AsChunks<UByte>) {
        val input1 = input.asFlattened()
        val inputLen =
            when (val matchVal = NonZeroUsize.new(input1.size)) {
                null -> {
                    return
                }
                else -> {
                    val len = matchVal
                    len
                }
            }
        // SAFETY:
        // * There are `inputLen: NonZeroUsize` bytes available at `input` for
        // `f` to read.
        run {
            f(xi, this, input1.asPtr(), inputLen)
        }
    }

    public companion object {
        public operator fun invoke(htable: List<U128>, fieldLayout: TypeLayout<List<U128>> = NativeHandleTypeLayout()): HTable = HTable(htable, fieldLayout)

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<List<U128>> = NativeHandleTypeLayout()): HTable = HTable(fieldStorage, fieldLayout)

        public fun typeLayout(): TypeLayout<HTable> = TransparentTypeLayout(AlignedTypeLayout(fixedListTypeLayout(U128.typeLayout(), HTABLE_LEN), 16L), { ptr, layout -> HTable(ptr, layout) }, { it.htable })

        public fun new(init: NewInitCallback, value: KeyValue, fieldLayout: TypeLayout<List<U128>> = NativeHandleTypeLayout()): HTable {
            val r =
                HTable(
                    htable =
                        run {
                            val repeatElem0 = U128(hi = 0uL, lo = 0uL)
                            List(HTABLE_LEN) { repeatElem0 }
                        },
                    fieldLayout = fixedListTypeLayout(U128.typeLayout(), HTABLE_LEN),
                )
            init(r, value.value)
            return r
        }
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

public val HTABLE_LEN: Int = 16

public open class Xi internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<Block> = NativeHandleTypeLayout(),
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

    internal constructor(value: Block, fieldLayout: TypeLayout<Block> = NativeHandleTypeLayout()) : this(allocateNativeCell(value, fieldLayout), fieldLayout)

    public fun pointerLayout(): TypeLayout<Xi> = TransparentTypeLayout(fieldLayout, { ptr, layout -> Xi(ptr, layout) }, { it.value })

    public open fun bitxorAssign(a: Block) {
        this.value = xor16(this.value, a)
    }

    public companion object {
        public operator fun invoke(value: Block, fieldLayout: TypeLayout<Block> = NativeHandleTypeLayout()): Xi = Xi(value, fieldLayout)

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<Block> = NativeHandleTypeLayout()): Xi = Xi(fieldStorage, fieldLayout)

        public fun typeLayout(): TypeLayout<Xi> = TransparentTypeLayout(PrimitiveArrayLayouts.uByteArray(BLOCK_LEN), { ptr, layout -> Xi(ptr, layout) }, { it.value })
    }
}

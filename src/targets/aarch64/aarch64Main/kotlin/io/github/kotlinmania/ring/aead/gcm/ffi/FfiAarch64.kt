// port-lint: source aead/gcm/ffi.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.ffi

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.mem.AlignedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.allocateNativeCell
import io.github.kotlinmania.rustlang.core.mem.fixedListTypeLayout
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.toUsize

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

// The alignment is required by some assembly code, such as `ghash - ssse3 - *`.
public actual open class HTable internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<List<U128>> = fixedListTypeLayout(U128.typeLayout(), HTABLE_LEN.toIndex()),
) {
    public actual var htable: List<U128>
        get() = fieldLayout.readNative(fieldStorage.rawAddress)
        set(value) {
            fieldLayout.writeNative(fieldStorage.rawAddress, value)
        }

    internal constructor(htable: List<U128>, fieldLayout: TypeLayout<List<U128>> = fixedListTypeLayout(U128.typeLayout(), HTABLE_LEN.toIndex())) : this(allocateNativeCell(htable, AlignedTypeLayout(fieldLayout, 16L)), AlignedTypeLayout(fieldLayout, 16L))

    public actual fun pointerLayout(): TypeLayout<HTable> = TransparentTypeLayout(fieldLayout, { ptr, layout -> HTable(ptr, layout) }, { it.htable })

    public actual open fun clone(): HTable = HTable(htable, fieldLayout)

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
            when (val matchVal = NonZeroUsize.new(input1.size.toUsize())) {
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
            withStackFrame { callFrame ->
                val subSlice2 = callFrame.allocPtr(input1)
                f(xi, this, subSlice2, inputLen)
            }
        }
    }

    public actual companion object {
        public actual operator fun invoke(htable: List<U128>, fieldLayout: TypeLayout<List<U128>>): HTable = HTable(htable, fieldLayout)

        public actual fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<List<U128>>): HTable = HTable(fieldStorage, fieldLayout)

        public actual fun typeLayout(): TypeLayout<HTable> = TransparentTypeLayout(AlignedTypeLayout(fixedListTypeLayout(U128.typeLayout(), HTABLE_LEN.toIndex()), 16L), { ptr, layout -> HTable(ptr, layout) }, { it.htable })

        public fun new(init: NewInitCallback, value: KeyValue, fieldLayout: TypeLayout<List<U128>> = fixedListTypeLayout(U128.typeLayout(), HTABLE_LEN.toIndex())): HTable {
            val r =
                HTable(
                    htable =
                        run {
                            val repeatElem0 = U128(hi = 0uL, lo = 0uL)
                            List(HTABLE_LEN.toIndex()) { repeatElem0 }
                        },
                    fieldLayout = fixedListTypeLayout(U128.typeLayout(), HTABLE_LEN.toIndex()),
                )
            init(r, value.value)
            return r
        }
    }
}

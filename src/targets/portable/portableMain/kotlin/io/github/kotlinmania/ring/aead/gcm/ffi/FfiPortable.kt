// port-lint: source aead/gcm/ffi.rs
package io.github.kotlinmania.ring.aead.gcm.ffi

import io.github.kotlinmania.rustlang.core.mem.AlignedTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.allocateNativeCell
import io.github.kotlinmania.rustlang.core.mem.fixedListTypeLayout
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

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

    public actual companion object {
        public actual operator fun invoke(htable: List<U128>, fieldLayout: TypeLayout<List<U128>>): HTable = HTable(htable, fieldLayout)

        public actual fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<List<U128>>): HTable = HTable(fieldStorage, fieldLayout)

        public actual fun typeLayout(): TypeLayout<HTable> = TransparentTypeLayout(AlignedTypeLayout(fixedListTypeLayout(U128.typeLayout(), HTABLE_LEN.toIndex()), 16L), { ptr, layout -> HTable(ptr, layout) }, { it.htable })
    }
}

// port-lint: source aead/gcm/clmul.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.clmul

import io.github.kotlinmania.ring.aead.gcm.UpdateBlock
import io.github.kotlinmania.ring.aead.gcm.UpdateBlocks
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.KeyValue
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.cpu.intel.ClMul
import io.github.kotlinmania.ring.cpu.intel.Ssse3
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public fun interface FnCallback {
    public operator fun invoke(hTable: HTable, arg1: ULongArray)
}

public typealias RequiredCpuFeatures = Pair<ClMul, Ssse3>

public open class Key(
    public var hTable: HTable,
) : UpdateBlock,
    UpdateBlocks {
    public open fun clone(): Key = Key(hTable.clone())

    public override fun updateBlock(xi: Xi, a: UByteArray) {
        this.updateBlocks(xi, AsChunks.from((a).asList()))
    }

    public override fun updateBlocks(xi: Xi, input: AsChunks<UByte>) {
        run {
            fun gcmGhashClmul(xi1: Xi, htable: HTable, inp: ConstPtr, len: NonZeroSizeT) = updateBlocksExternGcmGhashClmul(xi1, htable, inp, len)
            (this.hTable).ghash(::gcmGhashClmul, xi, input)
        }
    }

    public companion object {
        public fun new(value: KeyValue, cpu: RequiredCpuFeatures): Key =
            Key(
                hTable =
                    run {
                        fun gcmInitClmul(hTable: HTable, h: ULongArray) = newExternGcmInitClmul(hTable, h)
                        HTable.new(::gcmInitClmul, value)
                    },
            )
    }
}

internal expect fun newExternGcmInitClmul(hTable: HTable, h: ULongArray)

internal expect fun updateBlocksExternGcmGhashClmul(xi1: Xi, htable: HTable, inp: ConstPtr, len: NonZeroSizeT)

// port-lint: source aead/gcm/vclmulavx2.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.vclmulavx2

import io.github.kotlinmania.ring.aead.gcm.UpdateBlock
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.KeyValue
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.cpu.intel.Avx2
import io.github.kotlinmania.ring.cpu.intel.VAesClmul
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public fun interface FnCallback {
    public operator fun invoke(hTable: HTable, arg1: ULongArray)
}

public open class Key(
    public var hTable: HTable,
) : UpdateBlock {
    public open fun clone(): Key = Key(hTable.clone())

    public open fun inner(): HTable = this.hTable

    public override fun updateBlock(xi: Xi, a: UByteArray) {
        val input: AsChunks<UByte> = AsChunks.from((a).asList())
        run {
            fun gcmGhashVpclmulqdqAvx21(xi1: Xi, htable: HTable, inp: ConstPtr, len: NonZeroSizeT) = updateBlockExternGcmGhashVpclmulqdqAvx21(xi1, htable, inp, len)
            (this.hTable).ghash(::gcmGhashVpclmulqdqAvx21, xi, input)
        }
    }

    public companion object {
        public fun new(value: KeyValue, cpu: Pair<Avx2, VAesClmul>): Key =
            Key(
                hTable =
                    run {
                        fun gcmInitVpclmulqdqAvx2(hTable: HTable, h: ULongArray) = newExternGcmInitVpclmulqdqAvx2(hTable, h)
                        HTable.new(::gcmInitVpclmulqdqAvx2, value)
                    },
            )
    }
}

internal expect fun newExternGcmInitVpclmulqdqAvx2(hTable: HTable, h: ULongArray)

internal expect fun updateBlockExternGcmGhashVpclmulqdqAvx21(xi1: Xi, htable: HTable, inp: ConstPtr, len: NonZeroSizeT)

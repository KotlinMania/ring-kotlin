// port-lint: source aead/gcm/clmulavxmovbe.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.clmulavxmovbe

import io.github.kotlinmania.ring.aead.gcm.UpdateBlock
import io.github.kotlinmania.ring.aead.gcm.UpdateBlocks
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.KeyValue
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.cpu.intel.Avx
import io.github.kotlinmania.ring.cpu.intel.ClMul
import io.github.kotlinmania.ring.cpu.intel.Movbe
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public fun interface FnCallback {
    public operator fun invoke(hTable: HTable, arg1: ULongArray)
}

public open class Key(
    public var hTable: HTable,
) : UpdateBlock,
    UpdateBlocks {
    public open fun clone(): Key = Key(hTable.clone())

    public open fun inner(): HTable = this.hTable

    public override fun updateBlock(xi: Xi, a: UByteArray) {
        this.updateBlocks(xi, AsChunks.from((a).asList()))
    }

    public override fun updateBlocks(xi: Xi, input: AsChunks<UByte>) {
        run {
            fun gcmGhashAvx(xi1: Xi, htable: HTable, inp: ConstPtr, len: NonZeroSizeT) = updateBlocksExternGcmGhashAvx(xi1, htable, inp, len)
            this.inner().ghash(::gcmGhashAvx, xi, input)
        }
    }

    public companion object {
        public fun new(value: KeyValue, requiredCpuFeatures: Triple<ClMul, Avx, Movbe>): Key =
            Key(
                hTable =
                    run {
                        fun gcmInitAvx(hTable: HTable, h: ULongArray) = newExternGcmInitAvx(hTable, h)
                        HTable.new(::gcmInitAvx, value)
                    },
            )
    }
}

internal expect fun newExternGcmInitAvx(hTable: HTable, h: ULongArray)

internal expect fun updateBlocksExternGcmGhashAvx(xi1: Xi, htable: HTable, inp: ConstPtr, len: NonZeroSizeT)

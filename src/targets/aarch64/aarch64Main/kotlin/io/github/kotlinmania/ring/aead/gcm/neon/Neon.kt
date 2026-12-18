// port-lint: source aead/gcm/neon.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.neon

import io.github.kotlinmania.ring.aead.gcm.UpdateBlock
import io.github.kotlinmania.ring.aead.gcm.UpdateBlocks
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.KeyValue
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.cpu.arm.Neon
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public fun interface FnCallback {
    public operator fun invoke(hTable: HTable, arg1: ULongArray)
}

public typealias RequiredCpuFeatures = Neon

public open class Key(
    public var hTable: HTable,
) : UpdateBlock,
    UpdateBlocks {
    public open fun clone(): Key = Key(hTable.clone())

    public override fun updateBlock(xi: Xi, a: UByteArray) {
        fun gcmGmultNeon(xi1: Xi, htable: HTable) = updateBlockExternGcmGmultNeon(xi1, htable)
        xi.bitxorAssign(a)
        this.hTable.gmult(::gcmGmultNeon, xi)
    }

    public override fun updateBlocks(xi: Xi, input: AsChunks<UByte>) {
        run {
            fun gcmGhashNeon(xi1: Xi, htable: HTable, inp: ConstPtr, len: NonZeroSizeT) = updateBlocksExternGcmGhashNeon(xi1, htable, inp, len)
            (this.hTable).ghash(::gcmGhashNeon, xi, input)
        }
    }

    public companion object {
        public fun new(value: KeyValue, cpu: RequiredCpuFeatures): Key =
            Key(
                hTable =
                    run {
                        fun gcmInitNeon(hTable: HTable, h: ULongArray) = newExternGcmInitNeon(hTable, h)
                        HTable.new(::gcmInitNeon, value)
                    },
            )
    }
}

internal expect fun newExternGcmInitNeon(hTable: HTable, h: ULongArray)

internal expect fun updateBlockExternGcmGmultNeon(xi1: Xi, htable: HTable)

internal expect fun updateBlocksExternGcmGhashNeon(xi1: Xi, htable: HTable, inp: ConstPtr, len: NonZeroSizeT)

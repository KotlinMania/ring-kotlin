// port-lint: source aead/gcm/neon.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.neon

import io.github.kotlinmania.ring.aead.gcm.UpdateBlock
import io.github.kotlinmania.ring.aead.gcm.UpdateBlocks
import io.github.kotlinmania.ring.aead.gcm.fallback.ghash
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.KeyValue
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.aead.gcm.ffi.htableNew
import io.github.kotlinmania.ring.cpu.arm.Neon
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

public typealias RequiredCpuFeatures = Neon

public open class Key(
    public var hTable: HTable,
) : UpdateBlock,
    UpdateBlocks {
    public open fun clone(): Key = Key(hTable)

    public override fun updateBlock(xi: Xi, a: UByteArray) {
        fun gcmGmultNeon(xi1: Xi, htable: ConstPtr) = updateBlockExternGcmGmultNeon(xi1, htable)
        xi.bitxorAssign(a)
        this.hTable.gmult(::gcmGmultNeon, xi)
    }

    public override fun updateBlocks(xi: Xi, input: AsChunks<UByte>) {
        ghash(gcmGhashNeon, xi, this.hTable, input)
    }

    public companion object {
        public fun new(value: KeyValue, cpu: RequiredCpuFeatures): Key = Key(hTable = htableNew(gcmInitNeon, value))
    }
}

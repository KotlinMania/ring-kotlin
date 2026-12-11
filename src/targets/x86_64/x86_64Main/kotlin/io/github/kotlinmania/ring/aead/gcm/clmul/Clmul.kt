// port-lint: source aead/gcm/clmul.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.clmul

import io.github.kotlinmania.ring.aead.gcm.UpdateBlock
import io.github.kotlinmania.ring.aead.gcm.UpdateBlocks
import io.github.kotlinmania.ring.aead.gcm.fallback.ghash
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.KeyValue
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.aead.gcm.ffi.htableNew
import io.github.kotlinmania.ring.cpu.intel.ClMul
import io.github.kotlinmania.ring.cpu.intel.Ssse3
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks

public typealias RequiredCpuFeatures = Pair<ClMul, Ssse3>

public open class Key(
    public var hTable: HTable,
) : UpdateBlock,
    UpdateBlocks {
    public open fun clone(): Key = Key(hTable)

    public override fun updateBlock(xi: Xi, a: UByteArray) {
        this.updateBlocks(xi, (a).into())
    }

    public override fun updateBlocks(xi: Xi, input: AsChunks<UByte>) {
        ghash(gcmGhashClmul, xi, this.hTable, input)
    }

    public companion object {
        public fun new(value: KeyValue, cpu: RequiredCpuFeatures): Key = Key(hTable = htableNew(gcmInitClmul, value))
    }
}

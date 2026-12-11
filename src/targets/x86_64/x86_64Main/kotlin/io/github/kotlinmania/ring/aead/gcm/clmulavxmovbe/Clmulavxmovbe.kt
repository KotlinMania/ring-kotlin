// port-lint: source aead/gcm/clmulavxmovbe.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.clmulavxmovbe

import io.github.kotlinmania.ring.aead.gcm.UpdateBlock
import io.github.kotlinmania.ring.aead.gcm.UpdateBlocks
import io.github.kotlinmania.ring.aead.gcm.fallback.ghash
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.KeyValue
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.aead.gcm.ffi.htableNew
import io.github.kotlinmania.ring.cpu.intel.Avx
import io.github.kotlinmania.ring.cpu.intel.ClMul
import io.github.kotlinmania.ring.cpu.intel.Movbe
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks

public open class Key(
    public var hTable: HTable,
) : UpdateBlock,
    UpdateBlocks {
    public open fun clone(): Key = Key(hTable)

    public open fun inner(): HTable = this.hTable

    public override fun updateBlock(xi: Xi, a: UByteArray) {
        this.updateBlocks(xi, (a).into())
    }

    public override fun updateBlocks(xi: Xi, input: AsChunks<UByte>) {
        ghash(gcmGhashAvx, xi, this.inner(), input)
    }

    public companion object {
        public fun new(value: KeyValue, requiredCpuFeatures: Triple<ClMul, Avx, Movbe>): Key = Key(hTable = htableNew(gcmInitAvx, value))
    }
}

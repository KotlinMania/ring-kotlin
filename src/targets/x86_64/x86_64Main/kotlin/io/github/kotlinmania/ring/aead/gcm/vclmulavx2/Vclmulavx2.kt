// port-lint: source aead/gcm/vclmulavx2.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.vclmulavx2

import io.github.kotlinmania.ring.aead.gcm.UpdateBlock
import io.github.kotlinmania.ring.aead.gcm.fallback.ghash
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.KeyValue
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.aead.gcm.ffi.htableNew
import io.github.kotlinmania.ring.cpu.intel.Avx2
import io.github.kotlinmania.ring.cpu.intel.VAesClmul
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks

public open class Key(
    public var hTable: HTable,
) : UpdateBlock {
    public open fun clone(): Key = Key(hTable)

    public open fun inner(): HTable = this.hTable

    public override fun updateBlock(xi: Xi, a: UByteArray) {
        val input: AsChunks<UByte> = (a).into()
        ghash(gcmGhashVpclmulqdqAvx21, xi, this.hTable, input)
    }

    public companion object {
        public fun new(value: KeyValue, cpu: Pair<Avx2, VAesClmul>): Key = Key(hTable = htableNew(gcmInitVpclmulqdqAvx2, value))
    }
}

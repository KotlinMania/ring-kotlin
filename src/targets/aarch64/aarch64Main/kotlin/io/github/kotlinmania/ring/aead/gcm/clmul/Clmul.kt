// port-lint: source aead/gcm/clmul.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.gcm.clmul

import io.github.kotlinmania.ring.aead.gcm.UpdateBlock
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.KeyValue
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.cpu.arm.PMull

public fun interface FnCallback {
    public operator fun invoke(hTable: HTable, arg1: ULongArray)
}

public typealias RequiredCpuFeatures = PMull

public open class Key(
    public var hTable: HTable,
) : UpdateBlock {
    public open fun clone(): Key = Key(hTable.clone())

    public open fun inner(): HTable = this.hTable

    public override fun updateBlock(xi: Xi, a: UByteArray) {
        fun gcmGmultClmul(xi1: Xi, htable: HTable) = updateBlockExternGcmGmultClmul(xi1, htable)
        xi.bitxorAssign(a)
        this.hTable.gmult(::gcmGmultClmul, xi)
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

internal expect fun updateBlockExternGcmGmultClmul(xi1: Xi, htable: HTable)

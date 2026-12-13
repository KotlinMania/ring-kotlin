// port-lint: source digest/sha2/sha2_32.rs
package io.github.kotlinmania.ring.digest.sha2.sha232

import io.github.kotlinmania.cfgif.cfgif.cfgIf
import io.github.kotlinmania.ring.BlockLen
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.GetFeature
import io.github.kotlinmania.ring.cpu.arm.Sha256
import io.github.kotlinmania.ring.cpu.getFeature
import io.github.kotlinmania.ring.digest.sha2.ffi.sha2Ffi
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

public val SHA256_BLOCK_LEN: BlockLen = BlockLen.T512

public typealias State32 = List<Wrapping<UInt>>

public fun blockDataOrder32(state: State32, data: AsChunks<UByte>, cpu: Features) {
    when (val matchVal = cpu.getFeature()) {
        null -> {
            run {
                fun sha256BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) = blockDataOrder32ExternSha256BlockDataOrderNohw(state1, data1, num)
                sha2Ffi<UInt, Unit>(state, data, Unit, ::sha256BlockDataOrderNohw, SHA256_BLOCK_LEN.into())
            }
        }
        else -> {
            val cpu1 = matchVal
            run {
                fun sha256BlockDataOrderHw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) = blockDataOrder32ExternSha256BlockDataOrderHw(state1, data1, num)
                sha2Ffi<UInt, Sha256>(state, data, cpu1, ::sha256BlockDataOrderHw, SHA256_BLOCK_LEN.into())
            }
        }
    }
}

internal expect fun blockDataOrder32ExternSha256BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT)

internal expect fun blockDataOrder32ExternSha256BlockDataOrderHw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT)

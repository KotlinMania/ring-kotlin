// port-lint: source digest/sha2/sha2_64.rs
package io.github.kotlinmania.ring.digest.sha2.sha264

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.getFeatureAvxIntelCpu
import io.github.kotlinmania.ring.cpu.intel.Avx
import io.github.kotlinmania.ring.cpu.intel.IntelCpu
import io.github.kotlinmania.ring.digest.sha2.ffi.sha2Ffi
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

public actual fun blockDataOrder64(state: State64, data: AsChunks<UByte>, cpu: Features) {
    when (val matchVal = cpu.getFeatureAvxIntelCpu()) {
        null -> {
            run {
                fun sha512BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) = blockDataOrder64ExternSha512BlockDataOrderNohw(state1, data1, num)
                sha2Ffi<ULong, Unit>(state, data, Unit, ::sha512BlockDataOrderNohw, SHA512_BLOCK_LEN.into())
            }
        }
        else -> {
            val cpu1 = matchVal
            run {
                fun sha512BlockDataOrderAvx(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) = blockDataOrder64ExternSha512BlockDataOrderAvx(state1, data1, num)
                sha2Ffi<ULong, Pair<Avx, IntelCpu>>(state, data, cpu1, ::sha512BlockDataOrderAvx, SHA512_BLOCK_LEN.into())
            }
        }
    }
}

internal expect fun blockDataOrder64ExternSha512BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT)

internal expect fun blockDataOrder64ExternSha512BlockDataOrderAvx(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT)

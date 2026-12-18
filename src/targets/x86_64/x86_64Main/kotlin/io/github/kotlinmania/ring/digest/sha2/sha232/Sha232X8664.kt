// port-lint: source digest/sha2/sha2_32.rs
package io.github.kotlinmania.ring.digest.sha2.sha232

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.getFeatureAvxIntelCpu
import io.github.kotlinmania.ring.cpu.getFeatureShaSsse3
import io.github.kotlinmania.ring.cpu.intel.Avx
import io.github.kotlinmania.ring.cpu.intel.IntelCpu
import io.github.kotlinmania.ring.cpu.intel.Sha
import io.github.kotlinmania.ring.cpu.intel.Ssse3
import io.github.kotlinmania.ring.cpu.intel.getFeatureSsse3
import io.github.kotlinmania.ring.digest.sha2.ffi.sha2Ffi
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

public actual fun blockDataOrder32(state: State32, data: AsChunks<UByte>, cpu: Features) {
    val cpu1 = cpu.values()
    when (val matchVal2 = cpu1.getFeatureShaSsse3()) {
        null -> {
            when (val matchVal1 = cpu1.getFeatureAvxIntelCpu()) {
                null -> {
                    when (val matchVal = cpu1.getFeatureSsse3()) {
                        null -> {
                            run {
                                fun sha256BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) = blockDataOrder32ExternSha256BlockDataOrderNohw(state1, data1, num)
                                sha2Ffi<UInt, Unit>(state, data, Unit, ::sha256BlockDataOrderNohw, SHA256_BLOCK_LEN.into())
                            }
                        }
                        else -> {
                            val cpu2 = matchVal
                            run {
                                fun sha256BlockDataOrderSsse3(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) = blockDataOrder32ExternSha256BlockDataOrderSsse3(state1, data1, num)
                                sha2Ffi<UInt, Ssse3>(state, data, cpu2, ::sha256BlockDataOrderSsse3, SHA256_BLOCK_LEN.into())
                            }
                        }
                    }
                }
                else -> {
                    val cpu3 = matchVal1
                    run {
                        fun sha256BlockDataOrderAvx(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) = blockDataOrder32ExternSha256BlockDataOrderAvx(state1, data1, num)
                        sha2Ffi<UInt, Pair<Avx, IntelCpu>>(state, data, cpu3, ::sha256BlockDataOrderAvx, SHA256_BLOCK_LEN.into())
                    }
                }
            }
        }
        else -> {
            val cpu4 = matchVal2
            run {
                fun sha256BlockDataOrderHw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) = blockDataOrder32ExternSha256BlockDataOrderHw(state1, data1, num)
                sha2Ffi<UInt, Pair<Sha, Ssse3>>(state, data, cpu4, ::sha256BlockDataOrderHw, SHA256_BLOCK_LEN.into())
            }
        }
    }
}

internal expect fun blockDataOrder32ExternSha256BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT)

internal expect fun blockDataOrder32ExternSha256BlockDataOrderSsse3(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT)

internal expect fun blockDataOrder32ExternSha256BlockDataOrderAvx(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT)

internal expect fun blockDataOrder32ExternSha256BlockDataOrderHw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT)

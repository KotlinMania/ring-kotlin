// port-lint: source digest/sha2/sha2_64.rs
package io.github.kotlinmania.ring.digest.sha2.sha264

import io.github.kotlinmania.cfgif.cfgif.cfgIf
import io.github.kotlinmania.ring.BlockLen
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.GetFeature
import io.github.kotlinmania.ring.cpu.arm.Sha512
import io.github.kotlinmania.ring.cpu.getFeature
import io.github.kotlinmania.ring.digest.sha2.ffi.sha2Ffi
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping

public val SHA512_BLOCK_LEN: BlockLen = BlockLen.T1024

public typealias State64 = List<Wrapping<ULong>>

public fun blockDataOrder64(state: State64, data: AsChunks<UByte>, cpu: Features) {
    when (val matchVal = cpu.getFeature()) {
        null -> {
            run {
                sha2Ffi<ULong, Unit>(state, data, Unit, sha512BlockDataOrderNohw, SHA512_BLOCK_LEN.into())
            }
        }
        else -> {
            val cpu1 = matchVal
            run {
                sha2Ffi<ULong, Sha512>(state, data, cpu1, sha512BlockDataOrderHw, SHA512_BLOCK_LEN.into())
            }
        }
    }
}

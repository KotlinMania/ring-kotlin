// port-lint: source digest/sha2/sha2_64.rs
package io.github.kotlinmania.ring.digest.sha2.sha264

import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.digest.sha2.fallback.blockDataOrderWrappingU64
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks

public actual fun blockDataOrder64(state: State64, data: AsChunks<UByte>, cpu: Features) {
    val state1 = state
    // Unneeded.
    run {
        val newValue = blockDataOrderWrappingU64(state1, data, SHA512_BLOCK_LEN.into())
        for (i in newValue.indices) state1[i] = newValue[i]
    }
}

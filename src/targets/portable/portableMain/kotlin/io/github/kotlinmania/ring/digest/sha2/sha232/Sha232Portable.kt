// port-lint: source digest/sha2/sha2_32.rs
package io.github.kotlinmania.ring.digest.sha2.sha232

import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.digest.sha2.fallback.blockDataOrderWrappingU32
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks

public actual fun blockDataOrder32(state: State32, data: AsChunks<UByte>, cpu: Features) {
    val state1 = state
    // Unneeded.
    run {
        val newValue = blockDataOrderWrappingU32(state1, data, SHA256_BLOCK_LEN.into())
        for (i in newValue.indices) state1[i] = newValue[i]
    }
}

// port-lint: source digest/sha2/sha2_32.rs
package io.github.kotlinmania.ring.digest.sha2.sha232

import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.digest.BlockLen
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping

public val SHA256_BLOCK_LEN: BlockLen = BlockLen.T512

public typealias State32 = MutableList<Wrapping<UInt>>

public expect fun blockDataOrder32(state: State32, data: AsChunks<UByte>, cpu: Features)

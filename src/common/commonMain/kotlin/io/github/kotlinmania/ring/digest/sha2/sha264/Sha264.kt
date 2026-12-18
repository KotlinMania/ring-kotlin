// port-lint: source digest/sha2/sha2_64.rs
package io.github.kotlinmania.ring.digest.sha2.sha264

import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.digest.BlockLen
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping

public val SHA512_BLOCK_LEN: BlockLen = BlockLen.T1024

public typealias State64 = MutableList<Wrapping<ULong>>

public expect fun blockDataOrder64(state: State64, data: AsChunks<UByte>, cpu: Features)

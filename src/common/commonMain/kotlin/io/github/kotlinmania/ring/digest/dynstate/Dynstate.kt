// port-lint: source digest/dynstate.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.digest.dynstate

import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.digest.Output
import io.github.kotlinmania.ring.digest.formatOutput
import io.github.kotlinmania.ring.digest.sha1.BLOCK_LEN
import io.github.kotlinmania.ring.digest.sha2.sha232.SHA256_BLOCK_LEN
import io.github.kotlinmania.ring.digest.sha2.sha232.State32
import io.github.kotlinmania.ring.digest.sha2.sha232.blockDataOrder32
import io.github.kotlinmania.ring.digest.sha2.sha264.SHA512_BLOCK_LEN
import io.github.kotlinmania.ring.digest.sha2.sha264.State64
import io.github.kotlinmania.ring.digest.sha2.sha264.blockDataOrder64
import io.github.kotlinmania.ring.polyfill.slice.aschunks.asChunks
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.toUsize

// Invariant: When constructed with `new32` (resp. `new64`), `As32` (resp.
// `As64`) is the active variant.
// Invariant: The active variant never changes after initialization.
public sealed class DynState {
    public data class As64(
        public var value: State64,
    ) : DynState()
    public data class As32(
        public var value: State32,
    ) : DynState()

    public open fun clone(): DynState =
        when (this) {
            is As64 -> As64(this.value.toMutableList())
            is As32 -> As32(this.value.toMutableList())
        }

    public open fun formatOutput(): Output =
        when (this) {
            is DynState.As64 -> {
                val (state) = this
                io.github.kotlinmania.ring.digest
                    .formatOutput(state, { value: ULong -> ubyteArrayOf((value shr 56).toUByte(), (value shr 48).toUByte(), (value shr 40).toUByte(), (value shr 32).toUByte(), (value shr 24).toUByte(), (value shr 16).toUByte(), (value shr 8).toUByte(), value.toUByte()) }, sizeOf<ULong>(typeLayoutT = PrimitiveLayouts.U64))
            }
            is DynState.As32 -> {
                val (state1) = this
                io.github.kotlinmania.ring.digest
                    .formatOutput(state1, { value: UInt -> ubyteArrayOf((value shr 24).toUByte(), (value shr 16).toUByte(), (value shr 8).toUByte(), value.toUByte()) }, sizeOf<UInt>(typeLayoutT = PrimitiveLayouts.U32))
            }
        }

    public companion object {
        public fun new32(initialState: State32): DynState = DynState.As32(initialState)

        public fun new64(initialState: State64): DynState = DynState.As64(initialState)
    }
}

public fun sha1BlockDataOrder(state: DynState, data: List<UByte>, cpuFeatures: Features): Pair<Usize, List<UByte>> {
    val state2 =
        when (state) {
            is DynState.As32 -> {
                val (state1) = state
                state1
            }
            else -> {
                error("unreachable")
            }
        }
    val (fullBlocks, leftover) = asChunks(data, BLOCK_LEN.into())
    io.github.kotlinmania.ring.digest.sha1
        .sha1BlockDataOrder(state2, fullBlocks)
    return Pair(fullBlocks.asFlattened().size.toUsize(), leftover)
}

public fun sha256BlockDataOrder(state: DynState, data: List<UByte>, cpuFeatures: Features): Pair<Usize, List<UByte>> {
    val state2 =
        when (state) {
            is DynState.As32 -> {
                val (state1) = state
                state1
            }
            else -> {
                error("unreachable")
            }
        }
    val (fullBlocks, leftover) = asChunks(data, SHA256_BLOCK_LEN.into())
    blockDataOrder32(state2, fullBlocks, cpuFeatures)
    return Pair(fullBlocks.len() * SHA256_BLOCK_LEN.into(), leftover)
}

public fun sha512BlockDataOrder(state: DynState, data: List<UByte>, cpuFeatures: Features): Pair<Usize, List<UByte>> {
    val state2 =
        when (state) {
            is DynState.As64 -> {
                val (state1) = state
                state1
            }
            else -> {
                error("unreachable")
            }
        }
    val (fullBlocks, leftover) = asChunks(data, SHA512_BLOCK_LEN.into())
    blockDataOrder64(state2, fullBlocks, cpuFeatures)
    return Pair(fullBlocks.len() * SHA512_BLOCK_LEN.into(), leftover)
}

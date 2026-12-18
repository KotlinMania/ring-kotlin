// port-lint: tests digest.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.digest

import io.github.kotlinmania.ring.polyfill.u64FromUsize
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.toUsize

// SHA-2 and the legacy SHA-1 digest algorithm.
//
// If all the data is available in a single contiguous slice then the `digest`
// function should be used. Otherwise, the digest can be calculated in
// multiple steps using `Context`.

internal fun maxInputTest(alg: Algorithm) {
    val context = nearlyFullContext(alg)
    val nextInput = Vec.fromElem(0u.toUByte(), alg.blockLen() - 1u, PrimitiveLayouts.U8)
    context.update(nextInput.asSlice())
    context.finish()
    // no panic
}

internal fun tooLongInputTestBlock(alg: Algorithm) {
    val context = nearlyFullContext(alg)
    val nextInput = Vec.fromElem(0u.toUByte(), alg.blockLen(), PrimitiveLayouts.U8)
    context.update(nextInput.asSlice())
    context.finish()
    // should panic
}

internal fun tooLongInputTestByte(alg: Algorithm) {
    val context = nearlyFullContext(alg)
    val nextInput = Vec.fromElem(0u.toUByte(), alg.blockLen() - 1u, PrimitiveLayouts.U8)
    context.update(nextInput.asSlice())
    context.update(listOf(0u.toUByte()))
    context.finish()
    // should panic
}

internal fun nearlyFullContext(alg: Algorithm): Context {
    // All implementations currently support up to 2^64-1 bits
    // of input; according to the spec, SHA-384 and SHA-512
    // support up to 2^128-1, but that's not implemented yet.
    val maxBytes = 1uL shl (64 - 3).toInt()
    val maxBlocks = maxBytes / u64FromUsize(alg.blockLen())
    val completedBytes = (maxBlocks - 1uL) * u64FromUsize(alg.blockLen())
    return Context(block = BlockContext(state = alg.initialState.clone(), completedBytes = completedBytes, algorithm = alg), pending = UByteArray(MAX_BLOCK_LEN.toIndex()) { 0u.toUByte() }, numPending = 0u.toUsize())
}

public class DigestMaxInputSha1ForLegacyUseOnlyInlineTests {
    @kotlin.test.Test
    public fun maxInputTest() {
        maxInputTest(SHA1_FOR_LEGACY_USE_ONLY)
    }

    @kotlin.test.Test
    public fun tooLongInputTestBlock() {
        kotlin.test.assertFails(block = fun() {
            tooLongInputTestBlock(SHA1_FOR_LEGACY_USE_ONLY)
        })
    }

    @kotlin.test.Test
    public fun tooLongInputTestByte() {
        kotlin.test.assertFails(block = fun() {
            tooLongInputTestByte(SHA1_FOR_LEGACY_USE_ONLY)
        })
    }
}

public class DigestMaxInputSha256InlineTests {
    @kotlin.test.Test
    public fun maxInputTest() {
        maxInputTest(SHA256)
    }

    @kotlin.test.Test
    public fun tooLongInputTestBlock() {
        kotlin.test.assertFails(block = fun() {
            tooLongInputTestBlock(SHA256)
        })
    }

    @kotlin.test.Test
    public fun tooLongInputTestByte() {
        kotlin.test.assertFails(block = fun() {
            tooLongInputTestByte(SHA256)
        })
    }
}

public class DigestMaxInputSha384InlineTests {
    @kotlin.test.Test
    public fun maxInputTest() {
        maxInputTest(SHA384)
    }

    @kotlin.test.Test
    public fun tooLongInputTestBlock() {
        kotlin.test.assertFails(block = fun() {
            tooLongInputTestBlock(SHA384)
        })
    }

    @kotlin.test.Test
    public fun tooLongInputTestByte() {
        kotlin.test.assertFails(block = fun() {
            tooLongInputTestByte(SHA384)
        })
    }
}

public class DigestMaxInputSha512InlineTests {
    @kotlin.test.Test
    public fun maxInputTest() {
        maxInputTest(SHA512)
    }

    @kotlin.test.Test
    public fun tooLongInputTestBlock() {
        kotlin.test.assertFails(block = fun() {
            tooLongInputTestBlock(SHA512)
        })
    }

    @kotlin.test.Test
    public fun tooLongInputTestByte() {
        kotlin.test.assertFails(block = fun() {
            tooLongInputTestByte(SHA512)
        })
    }
}

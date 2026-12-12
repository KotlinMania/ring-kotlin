// port-lint: source aead/poly1305.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.poly1305

import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.aead.poly1305.ffiarmneon.State
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout

/**
 * A Poly1305 key.
 */
public open class Key(
    public var keyAndNonce: UByteArray,
) {
    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Key> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Key",
                    fields =
                        listOf(
                            FieldSpec("keyAndNonce", ((KEY_LEN).toLong() * (PrimitiveLayouts.U8).strideBytes), 1L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Key(
                        (PrimitiveArrayLayouts.uByteArray(KEY_LEN)).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uByteArray(KEY_LEN)).writeNative(addr, value.keyAndNonce)
                },
            )

        public fun typeLayout(): StructTypeLayout<Key> = TYPE_LAYOUT

        public fun new(keyAndNonce: UByteArray): Key = Key(keyAndNonce = keyAndNonce)
    }
}

public val BLOCK_LEN: Int = 16

public val KEY_LEN: Int = 2 * BLOCK_LEN

public sealed class Context {
    public data class Fallback(
        public var value: io.github.kotlinmania.ring.aead.poly1305.ffifallback.State,
    ) : Context()

    public open fun updateBlock(input: UByteArray) {
        this.update(AsChunks.fromRef(input, BLOCK_LEN))
    }

    public open fun update(input: AsChunks<UByte>) {
        this.updateInternal(input.asFlattened())
    }

    public open fun updateInternal(input: List<UByte>) {
        when (this) {
            is Context.Fallback -> {
                val (state) = this
                state.updateInternal(input)
            }
        }
    }

    public open fun finish(input: List<UByte>): Tag {
        this.updateInternal(input)
        return when (this) {
            is Context.Fallback -> {
                val (state) = this
                state.finish()
            }
        }
    }

    public companion object {
        public fun fromKey(key: Key, cpu: Features): Context {
            run<Features> { cpu }
            return io.github.kotlinmania.ring.aead.poly1305.ffifallback.State
                .newContext(key)
        }
    }
}

/**
 * Implements the original, non-IETF padding semantics.
 *
 * This is used by chacha20Poly1305Openssh and the standalone
 * poly1305 test vectors.
 */
public fun sign(key: Key, input: List<UByte>, cpuFeatures: Features): Tag {
    val ctx = Context.fromKey(key, cpuFeatures)
    return ctx.finish(input)
}

// port-lint: source aead/poly1305/ffi_fallback.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.poly1305.ffifallback

import io.github.kotlinmania.ring.aead.TAG_LEN
import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.aead.poly1305.Context
import io.github.kotlinmania.ring.aead.poly1305.Key
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.toUsize

// Note/Note(MSRV): change to `public(super)`.
public open class State(
    public var state: Poly1305StateSt,
) {
    // `input.len % BLOCK_LEN == 0` must be true for every call except the
    // final one.
    public open fun updateInternal(input: List<UByte>) {
        fun cryptoPoly1305Update(state: Poly1305StateSt, input1: ConstPtr, inLen: NonZeroSizeT) = updateInternalExternCryptoPoly1305Update(state, input1, inLen)
        when (val matchVal = NonZeroUsize.new(input.size.toUsize())) {
            null -> {}
            else -> {
                val len = matchVal
                withStackFrame { stackFrame1 ->
                    val input1 = stackFrame1.allocPtr(input)
                    cryptoPoly1305Update(this.state, input1, len)
                }
            }
        }
    }

    public open fun finish(): Tag {
        fun cryptoPoly1305Finish(statep: Poly1305StateSt, mac: UByteArray) = finishExternCryptoPoly1305Finish(statep, mac)
        val tag = Tag(UByteArray(TAG_LEN.toIndex()) { 0u.toUByte() })
        cryptoPoly1305Finish(this.state, tag.value)
        return tag
    }

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<State> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "State",
                    fields =
                        listOf(
                            FieldSpec("state", 128L, 64L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    State(
                        (Poly1305StateSt.typeLayout()).readNative(addr),
                    )
                },
                { addr, value ->
                    (Poly1305StateSt.typeLayout()).writeNative(addr, value.state)
                },
            )

        public fun typeLayout(): StructTypeLayout<State> = TYPE_LAYOUT

        public fun newContext(structArg0: Key): Context {
            val keyAndNonce = structArg0.keyAndNonce
            fun cryptoPoly1305Init(state: Poly1305StateSt, key: UByteArray) = newContextExternCryptoPoly1305Init(state, key)
            val r = State(state = Poly1305StateSt(r0 = 0u, r1 = 0u, r2 = 0u, r3 = 0u, r4 = 0u, s1 = 0u, s2 = 0u, s3 = 0u, s4 = 0u, h0 = 0u, h1 = 0u, h2 = 0u, h3 = 0u, h4 = 0u, key = UByteArray(16) { 0u.toUByte() }))
            cryptoPoly1305Init(r.state, keyAndNonce)
            return Context.Fallback(r)
        }
    }
}

// Keep in sync with `poly1305StateSt` in poly1305.c
public open class Poly1305StateSt(
    public var r0: UInt,
    public var r1: UInt,
    public var r2: UInt,
    public var r3: UInt,
    public var r4: UInt,
    public var s1: UInt,
    public var s2: UInt,
    public var s3: UInt,
    public var s4: UInt,
    public var h0: UInt,
    public var h1: UInt,
    public var h2: UInt,
    public var h3: UInt,
    public var h4: UInt,
    public var key: UByteArray,
) {
    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Poly1305StateSt> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Poly1305StateSt",
                    fields =
                        listOf(
                            FieldSpec("r0", 4L, 4L),
                            FieldSpec("r1", 4L, 4L),
                            FieldSpec("r2", 4L, 4L),
                            FieldSpec("r3", 4L, 4L),
                            FieldSpec("r4", 4L, 4L),
                            FieldSpec("s1", 4L, 4L),
                            FieldSpec("s2", 4L, 4L),
                            FieldSpec("s3", 4L, 4L),
                            FieldSpec("s4", 4L, 4L),
                            FieldSpec("h0", 4L, 4L),
                            FieldSpec("h1", 4L, 4L),
                            FieldSpec("h2", 4L, 4L),
                            FieldSpec("h3", 4L, 4L),
                            FieldSpec("h4", 4L, 4L),
                            FieldSpec("key", 16L, 1L),
                        ),
                    repr = ReprKind.C,
                    explicitAlign = 64L,
                ),
                { addr ->
                    Poly1305StateSt(
                        (PrimitiveLayouts.U32).readNative(addr),
                        (PrimitiveLayouts.U32).readNative(addr + 4L),
                        (PrimitiveLayouts.U32).readNative(addr + 8L),
                        (PrimitiveLayouts.U32).readNative(addr + 12L),
                        (PrimitiveLayouts.U32).readNative(addr + 16L),
                        (PrimitiveLayouts.U32).readNative(addr + 20L),
                        (PrimitiveLayouts.U32).readNative(addr + 24L),
                        (PrimitiveLayouts.U32).readNative(addr + 28L),
                        (PrimitiveLayouts.U32).readNative(addr + 32L),
                        (PrimitiveLayouts.U32).readNative(addr + 36L),
                        (PrimitiveLayouts.U32).readNative(addr + 40L),
                        (PrimitiveLayouts.U32).readNative(addr + 44L),
                        (PrimitiveLayouts.U32).readNative(addr + 48L),
                        (PrimitiveLayouts.U32).readNative(addr + 52L),
                        (PrimitiveArrayLayouts.uByteArray(16)).readNative(addr + 56L),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.U32).writeNative(addr, value.r0)
                    (PrimitiveLayouts.U32).writeNative(addr + 4L, value.r1)
                    (PrimitiveLayouts.U32).writeNative(addr + 8L, value.r2)
                    (PrimitiveLayouts.U32).writeNative(addr + 12L, value.r3)
                    (PrimitiveLayouts.U32).writeNative(addr + 16L, value.r4)
                    (PrimitiveLayouts.U32).writeNative(addr + 20L, value.s1)
                    (PrimitiveLayouts.U32).writeNative(addr + 24L, value.s2)
                    (PrimitiveLayouts.U32).writeNative(addr + 28L, value.s3)
                    (PrimitiveLayouts.U32).writeNative(addr + 32L, value.s4)
                    (PrimitiveLayouts.U32).writeNative(addr + 36L, value.h0)
                    (PrimitiveLayouts.U32).writeNative(addr + 40L, value.h1)
                    (PrimitiveLayouts.U32).writeNative(addr + 44L, value.h2)
                    (PrimitiveLayouts.U32).writeNative(addr + 48L, value.h3)
                    (PrimitiveLayouts.U32).writeNative(addr + 52L, value.h4)
                    (PrimitiveArrayLayouts.uByteArray(16)).writeNative(addr + 56L, value.key)
                },
            )

        public fun typeLayout(): StructTypeLayout<Poly1305StateSt> = TYPE_LAYOUT
    }
}

internal expect fun newContextExternCryptoPoly1305Init(state: Poly1305StateSt, key: UByteArray)

internal expect fun updateInternalExternCryptoPoly1305Update(state: Poly1305StateSt, input1: ConstPtr, inLen: NonZeroSizeT)

internal expect fun finishExternCryptoPoly1305Finish(statep: Poly1305StateSt, mac: UByteArray)

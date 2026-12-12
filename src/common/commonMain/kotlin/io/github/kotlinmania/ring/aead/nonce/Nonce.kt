// port-lint: source aead/nonce.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.nonce

import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.result.Result

/**
 * A nonce for a single AEAD opening or sealing operation.
 *
 * The user must ensure, for a particular key, that each nonce is unique.
 *
 * `Nonce` intentionally doesn't implement `Clone` to ensure that each one is
 * consumed at most once.
 */
public open class Nonce(
    public var value: UByteArray,
) : AsRef<UByteArray> {
    public var field0: UByteArray
        get() = value
        set(v) {
            value = v
        }

    public override fun asRef(): UByteArray = this.value

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Nonce> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Nonce",
                    fields =
                        listOf(
                            FieldSpec("value", ((NONCE_LEN).toLong() * (PrimitiveLayouts.U8).strideBytes), 1L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Nonce(
                        (PrimitiveArrayLayouts.uByteArray(NONCE_LEN)).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uByteArray(NONCE_LEN)).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<Nonce> = TYPE_LAYOUT

        /**
         * Constructs a `Nonce` with the given value, assuming that the value is
         * unique for the scope of the key it is being used with.
         *
         * Fails if `value` isn't `NONCE_LEN` bytes long.
         */
        public fun tryAssumeUniqueForKey(value: List<UByte>): Result<Nonce, Unspecified> {
            val value1: UByteArray =
                when (val tryResult = value.tryInto()) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Nonce, Unspecified>(tryResult.errValue())
                }
            return Result.Ok<Nonce, Unspecified>(Nonce.assumeUniqueForKey(value1))
        }

        /**
         * Constructs a `Nonce` with the given value, assuming that the value is
         * unique for the scope of the key it is being used with.
         */
        public fun assumeUniqueForKey(value: UByteArray): Nonce = Nonce(value)
    }
}

/**
 * All the AEADs we support use 96-bit nonces.
 */
public val NONCE_LEN: Int = 96 / 8

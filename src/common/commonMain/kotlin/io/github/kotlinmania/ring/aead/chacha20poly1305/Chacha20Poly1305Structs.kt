@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha20poly1305

public open class Key(
    public var value: io.github.kotlinmania.ring.aead.chacha.Key,
) {
    public var field0: io.github.kotlinmania.ring.aead.chacha.Key
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): Key = Key(value.clone())

    public companion object {
        public fun new(value: UByteArray): Key =
            Key(
                io.github.kotlinmania.ring.aead.chacha.Key
                    .new(value),
            )
    }
}

// port-lint: source rand.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.rand.sealed

import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.result.Result

public interface SecureRandom {
    /**
     * Fills `dest` with random bytes.
     */
    public fun fillImpl(dest: MutableList<UByte>): Result<Unit, Unspecified>
}

public interface RandomlyConstructable<T> {
    public fun zero(): T

    public fun asMutBytes(): MutableList<UByte>
}

public fun randomlyConstructableZeroUByteArrayn(n: Int = 0): UByteArray = UByteArray(n) { 0u.toUByte() }

public fun UByteArray.asMutBytesFromUByteArrayn(n: Int = 0): MutableList<UByte> = this.toMutableList()

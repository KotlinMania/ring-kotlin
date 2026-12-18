// port-lint: source rand.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.rand

import io.github.kotlinmania.getrandom.getrandom
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.toUsize

// Cryptographic pseudo-random number generation.
//
// *ring* functions that generate random bytes take a `dynamic SecureRandom`
// parameter to make it clear which functions are non-deterministic.

/**
 * A secure random number generator.
 */
public interface SecureRandom {
    /**
     * Fills `dest` with random bytes.
     */
    public fun fill(dest: MutableList<UByte>): Result<Unit, Unspecified> = this.fillImpl(dest)

    /**
     * Fills `dest` with random bytes.
     */
    public fun fillImpl(dest: MutableList<UByte>): Result<Unit, Unspecified>
}

/**
 * A random value constructed from a `SecureRandom` that hasn't been exposed
 * through any safe Rust interface.
 *
 * Intentionally does not implement any traits other than `Sized`.
 */
public open class Random<T>(
    public var value: T,
) {
    public var field0: T
        get() = value
        set(v) {
            value = v
        }

    /**
     * Expose the random value.
     */
    public open fun expose(): T = this.value

    public companion object
}

/**
 * Generate the new random value using `rng`.
 */
public fun <T> generate(rng: SecureRandom, asMutBytesTFn: (T) -> MutableList<UByte>, zeroTFn: () -> T): Result<Random<T>, Unspecified> {
    val r = zeroTFn()
    when (val tryResult = rng.fill(asMutBytesTFn(r))) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<Random<T>, Unspecified>(tryResult.errValue())
    }
    return Result.Ok<Random<T>, Unspecified>(Random(r))
}

public fun randomlyConstructableZeroUByteArrayn(n: Usize): UByteArray = UByteArray(n.toIndex()) { 0u.toUByte() }

public fun UByteArray.asMutBytesFromUByteArrayn(n: Usize): MutableList<UByte> = this.chunksExactMut((this.size + 1).toUsize()).intoRemainder()

/**
 * A type that can be returned by `ring.rand.generate()`.
 */
public interface RandomlyConstructable<T> {
    public fun zero(): T

    public fun asMutBytes(): MutableList<UByte>
}

/**
 * A secure random number generator where the random values come directly
 * from the operating system.
 *
 * "Directly from the operating system" here presently means "whatever the
 * `getrandom` crate does" but that may change in the future. That roughly
 * means calling libc's `getrandom` function or whatever is analogous to that;
 * see the `getrandom` crate's documentation for more info.
 *
 * A single `SystemRandom` may be shared across multiple threads safely.
 *
 * `new()` is guaranteed to always succeed and to have low latency; it won't
 * try to open or read from a file or do similar things. The first call to
 * `fill()` may block a substantial amount of time since any and all
 * initialization is deferred to it. Therefore, it may be a good idea to call
 * `fill()` once at a non-latency-sensitive time to minimize latency for
 * future calls.
 */
public open class SystemRandom(
    public var value: Unit,
) : SecureRandom {
    public var field0: Unit
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): SystemRandom = SystemRandom(value)

    override fun toString(): String = "SystemRandom(())"

    // Use the `getrandom` crate whenever it is using the environment's (operating
    // system's) CSPRNG. Avoid using it on targets where it uses the `rdrand`
    // implementation.
    public override fun fillImpl(dest: MutableList<UByte>): Result<Unit, Unspecified> = getrandom(dest).mapErr({ Unspecified() })

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<SystemRandom> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "SystemRandom",
                    fields =
                        listOf(
                            FieldSpec("value", 0L, 1L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    SystemRandom(
                        (PrimitiveLayouts.UNIT).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveLayouts.UNIT).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<SystemRandom> = TYPE_LAYOUT

        /**
         * Constructs a new `SystemRandom`.
         */
        public fun new(): SystemRandom = SystemRandom(Unit)
    }
}

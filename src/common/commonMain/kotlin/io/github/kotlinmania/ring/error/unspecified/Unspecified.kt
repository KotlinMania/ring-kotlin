// port-lint: source error/unspecified.rs
package io.github.kotlinmania.ring.error.unspecified

import io.github.kotlinmania.rustlang.core.error.Error
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.result.Result

/**
 * An error with absolutely no details.
 *
 * *ring* uses this unit type as the error type in most of its results
 * because (a) usually the specific reasons for a failure are obvious or are
 * not useful to know, and/or (b) providing more details about a failure might
 * provide a dangerous side channel, and/or (c) it greatly simplifies the
 * error handling logic.
 *
 * `Result<T, ring.error.Unspecified>` is mostly equivalent to
 * `Result<T, ()>`. However, `ring.error.Unspecified` implements
 * [std.error.Error] and users of *ring* can implement
 * `From<ring.error.Unspecified>` to map this to their own error types, as
 * described in [“Error Handling” in the Rust Book]:
 *
 * ```kotlin
 * import io.github.kotlinmania.rustlang.core.io.error.Error
 * import io.github.kotlinmania.rustlang.core.result.Result
 * import ring.error.Unspecified
 * import ring.rand
 * import ring.rand.SecureRandom
 * import ring.rand.SystemRandom
 *
 * sealed class Error {
 *     public data object CryptoError : Error()
 *     public data class IOError(public var value: Error) : Error()
 *
 *     public open fun from(arg0: Unspecified): Error {
 *         return Error.CryptoError
 *     }
 * }
 * fun eightRandomBytes(): Result<UByteArray, Error> {
 *     val rng = SystemRandom.new()
 *     val bytes = MutableList(8) { 0 }
 *     // The `From<ring.error.Unspecified>` implementation above makes this
 *     // equivalent to
 *     // `rng.fill(bytes).mapErr(| _ | Error.CryptoError)`.
 *     when (val tryResult = rng.fill(bytes)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<UByteArray, Error>(tryResult.errValue()) }
 *     return Result.Ok<UByteArray, Error>(bytes)
 * }
 * check(eightRandomBytes().isOk())
 * return Result.Ok<Unit, Error>(Unit)
 * ```
 *
 * Experience with using and implementing other crypto libraries like has
 * shown that sophisticated error reporting facilities often cause significant
 * bugs themselves, both within the crypto library and within users of the
 * crypto library. This approach attempts to minimize complexity in the hopes
 * of avoiding such problems. In some cases, this approach may be too extreme,
 * and it may be important for an operation to provide some details about the
 * cause of a failure. Users of *ring* are encouraged to report such cases so
 * that they can be addressed individually.
 *
 * [std.error.Error]: https://doc.rust-lang.org/std/error/trait.Error.html
 * [“Error Handling” in the Rust Book]:
 *     https://doc.rust-lang.org/book/first-edition/error-handling.html#the-from-trait
 */
public open class Unspecified : Error {
    public open fun clone(): Unspecified = Unspecified()

    override fun equals(other: Any?): Boolean = other is Unspecified

    override fun hashCode(): Int = 0

    // This is required for the implementation of `std.error.Error`.
    public open fun fmt(f: StringBuilder): Result<Unit, io.github.kotlinmania.rustlang.core.fmt.Error> =
        run {
            f.append("ring::error::Unspecified")
            Result.Ok<Unit, io.github.kotlinmania.rustlang.core.fmt.Error>(Unit)
        }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Unspecified> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Unspecified",
                    fields = emptyList(),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Unspecified()
                },
                { addr, value ->
                },
            )

        public fun typeLayout(): StructTypeLayout<Unspecified> = TYPE_LAYOUT
    }
}

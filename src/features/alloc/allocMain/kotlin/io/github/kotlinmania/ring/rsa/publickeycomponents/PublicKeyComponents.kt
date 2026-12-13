// port-lint: source rsa/public_key_components.rs
package io.github.kotlinmania.ring.rsa.publickeycomponents

import io.github.kotlinmania.ring.rsa.publickey.PublicKey
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.result.Result

/**
 * RSA public key components.
 *
 * `B` must implement `AsRef<[UByte]>` like `[UByte]` or `Vec<UByte>`.
 */
public open class PublicKeyComponents<B>(
    /**
     * The public modulus, encoded in big-endian bytes without leading zeros.
     */
    public var n: B,
    /**
     * The public exponent, encoded in big-endian bytes without leading zeros.
     */
    public var e: B,
) {
    public open fun clone(): PublicKeyComponents<B> = PublicKeyComponents(n, e)

    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            DebugStruct(f, "PublicKeyComponents")
                .field("n", this.n)
                .field("e", this.e)
                .finish()
            Result.Ok<Unit, Error>(Unit)
        }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public fun <B> from(publicKey: PublicKey): PublicKeyComponents<B> =
            PublicKeyComponents(
                n =
                    publicKey
                        .inner()
                        .n()
                        .beBytes()
                        .collect(),
                e =
                    publicKey
                        .inner()
                        .e()
                        .beBytes()
                        .collect(),
            )
    }
}

// port-lint: source rsa/keypair_components.rs
package io.github.kotlinmania.ring.rsa.keypaircomponents

import io.github.kotlinmania.ring.rsa.publickeycomponents.PublicKeyComponents
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.result.Result

/**
 * RSA key pair components.
 */
public open class KeyPairComponents<Public, Private>(
    /**
     * The public key components.
     */
    public var publicKey: PublicKeyComponents<Public>,
    /**
     * The private exponent.
     */
    public var d: Private,
    /**
     * The first prime factor of `d`.
     */
    public var p: Private,
    /**
     * The second prime factor of `d`.
     */
    public var q: Private,
    /**
     * `p`s public Chinese Remainder Theorem exponent.
     */
    public var dP: Private,
    /**
     * `q`s public Chinese Remainder Theorem exponent.
     */
    public var dQ: Private,
    /**
     * `q * * - 1 mod p`.
     */
    public var qInv: Private,
) {
    public open fun clone(): KeyPairComponents<Public, Private> = KeyPairComponents(publicKey.clone(), d, p, q, dP, dQ, qInv)

    public open fun fmt(f: StringBuilder): Result<Unit, Error> {
        // Non-public components are intentionally skipped
        return run {
            DebugStruct(f, "KeyPairComponents").field("public_key", this.publicKey).finish()
            Result.Ok<Unit, Error>(Unit)
        }
    }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object
}

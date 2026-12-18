// port-lint: source ec/curve25519/ed25519.rs
package io.github.kotlinmania.ring.ec.curve25519.ed25519

import io.github.kotlinmania.ring.digest.Context
import io.github.kotlinmania.ring.digest.Digest
import io.github.kotlinmania.ring.digest.SHA512
import io.github.kotlinmania.ring.ec.curve25519.ops.ELEM_LEN
import io.github.kotlinmania.rustlang.core.Usize

// EdDSA Signatures.

/**
 * The length of an Ed25519 public key.
 */
public val ED25519_PUBLIC_KEY_LEN: Usize = ELEM_LEN

public fun eddsaDigest(signatureR: List<UByte>, publicKey: List<UByte>, msg: List<UByte>): Digest {
    val ctx = Context.new(SHA512)
    ctx.update(signatureR)
    ctx.update(publicKey)
    ctx.update(msg)
    return ctx.finish()
}

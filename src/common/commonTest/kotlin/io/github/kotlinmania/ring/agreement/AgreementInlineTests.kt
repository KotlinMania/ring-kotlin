// port-lint: tests agreement.rs
package io.github.kotlinmania.ring.agreement

// Key Agreement: ECDH, including X25519.
//
// # Example
//
// Note that this example uses X25519, but ECDH using NIST P-256/P-384 is done
// exactly the same way, just substituting
// `agreement.ECDH_P256`/`agreement.ECDH_P384` for `agreement.X25519`.
//
// ```kotlin
// import io.github.kotlinmania.rustlang.core.result.Result
// import ring.agreement
// import ring.rand.SystemRandom
//
// val rng = SystemRandom.new()
// val myPrivateKey = when (val tryResult = ring.agreement.EphemeralPrivateKey.generate(ring.agreement.X25519, rng)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// // Make `myPublicKey` a byte slice containing my public key. In a real
// // application, this would be sent to the peer in an encoded protocol
// // message.
// val myPublicKey = when (val tryResult = myPrivateKey.computePublicKey()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// val peerPublicKeyBytes = run {
//     // In a real application, the peer public key would be parsed out of a
//     // protocol message. Here we just generate one.
//     val peerPrivateKey = when (val tryResult = ring.agreement.EphemeralPrivateKey.generate(ring.agreement.X25519, rng)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
//     when (val tryResult = peerPrivateKey.computePublicKey()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// }
// val peerPublicKey = ring.agreement.UnparsedPublicKey.new(ring.agreement.X25519, peerPublicKeyBytes)
// when (val tryResult = ring.agreement.agreeEphemeral(myPrivateKey, peerPublicKey, { keyMaterial ->})) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// return Result.Ok(Unit)
// ```

/**
 * Do not use.
 */
public fun EphemeralPrivateKey.bytes(): List<UByte> = this.bytesForTest()

public fun EphemeralPrivateKey.bytesForTest(): List<UByte> = this.privateKey.bytesLessSafe()

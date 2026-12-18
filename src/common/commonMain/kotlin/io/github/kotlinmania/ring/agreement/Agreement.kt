// port-lint: source agreement.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.agreement

import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.debug.HexStr
import io.github.kotlinmania.ring.ec.Curve
import io.github.kotlinmania.ring.ec.ELEM_MAX_BYTES
import io.github.kotlinmania.ring.ec.keys.Seed
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.rand.SecureRandom
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.ring.agreement.fmt as fmtOfInstance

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
// import ring.agreement.EphemeralPrivateKey
// import ring.agreement.UnparsedPublicKey
// import ring.agreement.X25519
// import ring.agreement.agreeEphemeral
// import ring.rand
// import ring.rand.SystemRandom
//
// val rng = SystemRandom.new()
// val myPrivateKey = when (val tryResult = EphemeralPrivateKey.generate(X25519, rng)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// // Make `myPublicKey` a byte slice containing my public key. In a real
// // application, this would be sent to the peer in an encoded protocol
// // message.
// val myPublicKey = when (val tryResult = myPrivateKey.computePublicKey()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// val peerPublicKeyBytes = run {
//     // In a real application, the peer public key would be parsed out of a
//     // protocol message. Here we just generate one.
//     val peerPrivateKey = when (val tryResult = EphemeralPrivateKey.generate(X25519, rng)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
//     when (val tryResult = peerPrivateKey.computePublicKey()) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// }
// val peerPublicKey = UnparsedPublicKey.new(X25519, peerPublicKeyBytes)
// when (val tryResult = agreeEphemeral(myPrivateKey, peerPublicKey, { keyMaterial ->})) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// return Result.Ok(Unit)
// ```

public fun interface AlgorithmEcdhCallback {
    public operator fun invoke(out: MutableList<UByte>, privateKey: Seed, peerPublicKey: Input, cpu: Features): Result<Unit, Unspecified>
}

/**
 * A key agreement algorithm.
 */
public open class Algorithm(
    public var curve: Curve,
    public var ecdh: AlgorithmEcdhCallback,
) {
    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            DebugStruct(f, "Algorithm").field("curve", this.curve).finish()
            Result.Ok<Unit, Error>(Unit)
        }

    public open fun eq(other: Algorithm): Boolean = this.curve.id == other.curve.id

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    override fun equals(other: Any?): Boolean =
        when (other) {
            is Algorithm -> this.eq(other)
            else -> false
        }

    public companion object
}

/**
 * An ephemeral private key for use (only) with `agreeEphemeral`. The
 * signature of `agreeEphemeral` ensures that an `EphemeralPrivateKey` can be
 * used for at most one key agreement.
 */
public open class EphemeralPrivateKey(
    public var privateKey: Seed,
    internal var algorithm: Algorithm,
) {
    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            DebugStruct(f, "EphemeralPrivateKey").field("algorithm", this.algorithm).finish()
            Result.Ok<Unit, Error>(Unit)
        }

    /**
     * Computes the public key from the private key.
     */
    public open fun computePublicKey(): Result<PublicKey, Unspecified> {
        // NSA Guide Step 1.
        //
        // Obviously, this only handles the part of Step 1 between the private
        // key generation and the sending of the public key to the peer. `out`
        // is what should be sent to the peer.
        return this.privateKey.computePublicKey(features()).map({ publicKey -> PublicKey(algorithm = this.algorithm, bytes = publicKey) })
    }

    /**
     * The algorithm for the private key.
     */
    public open fun algorithm(): Algorithm = this.algorithm

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        /**
         * Generate a new ephemeral private key for the given algorithm.
         */
        public fun generate(alg: Algorithm, rng: SecureRandom): Result<EphemeralPrivateKey, Unspecified> {
            val cpuFeatures = features()
            // NSA Guide Step 1.
            //
            // This only handles the key generation part of step 1. The rest of
            // step one is done by `computePublicKey()`.
            val privateKey =
                when (val tryResult = Seed.generate(alg.curve, rng, cpuFeatures)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<EphemeralPrivateKey, Unspecified>(tryResult.errValue())
                }
            return Result.Ok<EphemeralPrivateKey, Unspecified>(EphemeralPrivateKey(privateKey = privateKey, algorithm = alg))
        }
    }
}

/**
 * A public key for key agreement.
 */
public open class PublicKey(
    internal var algorithm: Algorithm,
    public var bytes: io.github.kotlinmania.ring.ec.keys.PublicKey,
) : AsRef<List<UByte>> {
    public open fun clone(): PublicKey = PublicKey(algorithm, bytes.clone())

    public override fun asRef(): List<UByte> = this.bytes.asRef()

    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            DebugStruct(f, "PublicKey")
                .field("algorithm", this.algorithm)
                .field("bytes", HexStr(this.asRef()))
                .finish()
            Result.Ok<Unit, Error>(Unit)
        }

    /**
     * The algorithm for the public key.
     */
    public open fun algorithm(): Algorithm = this.algorithm

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object
}

/**
 * An unparsed, possibly malformed, public key for key agreement.
 */
public open class UnparsedPublicKey<B>(
    internal var algorithm: Algorithm,
    internal var bytes: B,
) {
    public open fun clone(): UnparsedPublicKey<B> = UnparsedPublicKey(algorithm, bytes)

    @Suppress("UNCHECKED_CAST")
    override fun toString(): String = StringBuilder().also { (this as UnparsedPublicKey<List<UByte>>).fmtOfInstance(it) }.toString()

    /**
     * The algorithm for the public key.
     */
    public open fun algorithm(): Algorithm = this.algorithm

    /**
     * Note: doc
     */
    public open fun bytes(): B = this.bytes

    public companion object {
        /**
         * Constructs a new `UnparsedPublicKey`.
         */
        public fun <B> new(algorithm: Algorithm, bytes: B): UnparsedPublicKey<B> = UnparsedPublicKey(algorithm = algorithm, bytes = bytes)
    }
}

public fun UnparsedPublicKey<List<UByte>>.asRef(): List<UByte> = this.bytes

public fun UnparsedPublicKey<List<UByte>>.fmt(f: StringBuilder): Result<Unit, Error> =
    run {
        DebugStruct(f, "UnparsedPublicKey")
            .field("algorithm", this.algorithm)
            .field("bytes", HexStr(this.bytes))
            .finish()
        Result.Ok<Unit, Error>(Unit)
    }

/**
 * Performs a key agreement with an ephemeral private key and the given public
 * key.
 *
 * `myPrivateKey` is the ephemeral private key to use. Since it is moved, it
 * will not be usable after calling `agreeEphemeral`, thus guaranteeing that
 * the key is used for only one key agreement.
 *
 * `peerPublicKey` is the peer's public key. `agreeEphemeral` will return
 * `Err(errorValue)` if it does not match `myPrivateKey` algorithm/curve.
 * `agreeEphemeral` verifies that it is encoded in the standard form for the
 * algorithm and that the key is *valid*; see the algorithm's documentation for
 * details on how keys are to be encoded and what constitutes a valid key for
 * that algorithm.
 *
 * After the key agreement is done, `agreeEphemeral` calls `kdf` with the raw
 * key material from the key agreement operation and then returns what `kdf`
 * returns.
 */
public fun <R> agreeEphemeral(myPrivateKey: EphemeralPrivateKey, peerPublicKey: UnparsedPublicKey<List<UByte>>, kdf: (List<UByte>) -> R): Result<R, Unspecified> {
    val peerPublicKey1 = UnparsedPublicKey(algorithm = peerPublicKey.algorithm, bytes = peerPublicKey.bytes)
    return agreeEphemeralInner(myPrivateKey, peerPublicKey1, kdf, features())
}

internal fun <R> agreeEphemeralInner(myPrivateKey: EphemeralPrivateKey, peerPublicKey: UnparsedPublicKey<List<UByte>>, kdf: (List<UByte>) -> R, cpu: Features): Result<R, Unspecified> {
    // NSA Guide Prerequisite 1.
    //
    // The domain parameters are hard-coded. This check verifies that the
    // peer's public key's domain parameters match the domain parameters of
    // this private key.
    if (peerPublicKey.algorithm != myPrivateKey.algorithm) {
        return Result.Err<R, Unspecified>(Unspecified())
    }
    val alg = myPrivateKey.algorithm
    // NSA Guide Prerequisite 2, regarding which KDFs are allowed, is delegated
    // to the caller.
    // NSA Guide Prerequisite 3, "Prior to or during the key-agreement process,
    // each party shall obtain the identifier associated with the other party
    // during the key-agreement scheme," is delegated to the caller.
    // NSA Guide Step 1 is handled by `EphemeralPrivateKey.generate()` and
    // `EphemeralPrivateKey.computePublicKey()`.
    val sharedKey = UByteArray(ELEM_MAX_BYTES.toIndex()) { 0u.toUByte() }
    val sharedKey1 = sharedKey.chunksExactMut((sharedKey.size + 1).toUsize()).intoRemainder().subList(0, alg.curve.elemScalarSeedLen.toIndex())
    // NSA Guide Steps 2, 3, and 4.
    //
    // We have a pretty liberal interpretation of the NIST's spec's "Destroy"
    // that doesn't meet the NSA requirement to "zeroize."
    when (val tryResult = (alg.ecdh)(sharedKey1, myPrivateKey.privateKey, Input.from(peerPublicKey.bytes), cpu)) {
        is Result.Ok<*, *> -> tryResult.okValue()
        is Result.Err<*, *> -> return Result.Err<R, Unspecified>(tryResult.errValue())
    }
    // NSA Guide Steps 5 and 6.
    //
    // Again, we have a pretty liberal interpretation of the NIST's spec's
    // "Destroy" that doesn't meet the NSA requirement to "zeroize."
    return Result.Ok<R, Unspecified>(kdf(sharedKey1))
}

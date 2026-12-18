// port-lint: source rsa/verification.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.rsa.verification

import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.bits.fromByteLenBitLengthUsize
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.digest.digest
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.ring.error.intounspecified.fromUnspecified
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.rsa.PUBLIC_KEY_PUBLIC_MODULUS_MAX_LEN
import io.github.kotlinmania.ring.rsa.RsaParameters
import io.github.kotlinmania.ring.rsa.padding.pkcs1.RSA_PKCS1_SHA1_FOR_LEGACY_USE_ONLY
import io.github.kotlinmania.ring.rsa.padding.pkcs1.RSA_PKCS1_SHA256
import io.github.kotlinmania.ring.rsa.padding.pkcs1.RSA_PKCS1_SHA384
import io.github.kotlinmania.ring.rsa.padding.pkcs1.RSA_PKCS1_SHA512
import io.github.kotlinmania.ring.rsa.padding.pss.RSA_PSS_SHA256
import io.github.kotlinmania.ring.rsa.padding.pss.RSA_PSS_SHA384
import io.github.kotlinmania.ring.rsa.padding.pss.RSA_PSS_SHA512
import io.github.kotlinmania.ring.rsa.parsePublicKey
import io.github.kotlinmania.ring.rsa.publicexponent.PublicExponent
import io.github.kotlinmania.ring.rsa.publickey.Inner
import io.github.kotlinmania.ring.rsa.publickeycomponents.PublicKeyComponents
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input

// Verification of RSA signatures.

public fun RsaParameters.kmVerificationAlgorithmVerify(publicKey: Input, msg: Input, signature: Input): Result<Unit, Unspecified> {
    val (n, e) =
        when (val tryResult = parsePublicKey(publicKey)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
    return verifyRsa(this, Pair(n.bigEndianWithoutLeadingZeroAsInput(), e.bigEndianWithoutLeadingZeroAsInput()), msg, signature, features())
}

/**
 * Verification of signatures using RSA keys of 1024-8192 bits,
 *             PKCS#1.5 padding, and SHA-1.
 *
 * See "`RSA_PKCS1_ *` Details" in
 *             `ring.signature`s module-level documentation for more details.
 *
 * Only available in `alloc` mode.
 */
public val RSA_PKCS1_1024_8192_SHA1_FOR_LEGACY_USE_ONLY: RsaParameters = RsaParameters(paddingAlg = RSA_PKCS1_SHA1_FOR_LEGACY_USE_ONLY, minBits = BitLength.fromBits(1024u.toUsize()))

/**
 * Verification of signatures using RSA keys of 2048-8192 bits,
 *             PKCS#1.5 padding, and SHA-1.
 *
 * See "`RSA_PKCS1_ *` Details" in
 *             `ring.signature`s module-level documentation for more details.
 *
 * Only available in `alloc` mode.
 */
public val RSA_PKCS1_2048_8192_SHA1_FOR_LEGACY_USE_ONLY: RsaParameters = RsaParameters(paddingAlg = RSA_PKCS1_SHA1_FOR_LEGACY_USE_ONLY, minBits = BitLength.fromBits(2048u.toUsize()))

/**
 * Verification of signatures using RSA keys of 1024-8192 bits,
 *             PKCS#1.5 padding, and SHA-256.
 *
 * See "`RSA_PKCS1_ *` Details" in
 *             `ring.signature`s module-level documentation for more details.
 *
 * Only available in `alloc` mode.
 */
public val RSA_PKCS1_1024_8192_SHA256_FOR_LEGACY_USE_ONLY: RsaParameters = RsaParameters(paddingAlg = RSA_PKCS1_SHA256, minBits = BitLength.fromBits(1024u.toUsize()))

/**
 * Verification of signatures using RSA keys of 2048-8192 bits,
 *             PKCS#1.5 padding, and SHA-256.
 *
 * See "`RSA_PKCS1_ *` Details" in
 *             `ring.signature`s module-level documentation for more details.
 *
 * Only available in `alloc` mode.
 */
public val RSA_PKCS1_2048_8192_SHA256: RsaParameters = RsaParameters(paddingAlg = RSA_PKCS1_SHA256, minBits = BitLength.fromBits(2048u.toUsize()))

/**
 * Verification of signatures using RSA keys of 2048-8192 bits,
 *             PKCS#1.5 padding, and SHA-384.
 *
 * See "`RSA_PKCS1_ *` Details" in
 *             `ring.signature`s module-level documentation for more details.
 *
 * Only available in `alloc` mode.
 */
public val RSA_PKCS1_2048_8192_SHA384: RsaParameters = RsaParameters(paddingAlg = RSA_PKCS1_SHA384, minBits = BitLength.fromBits(2048u.toUsize()))

/**
 * Verification of signatures using RSA keys of 2048-8192 bits,
 *             PKCS#1.5 padding, and SHA-512.
 *
 * See "`RSA_PKCS1_ *` Details" in
 *             `ring.signature`s module-level documentation for more details.
 *
 * Only available in `alloc` mode.
 */
public val RSA_PKCS1_2048_8192_SHA512: RsaParameters = RsaParameters(paddingAlg = RSA_PKCS1_SHA512, minBits = BitLength.fromBits(2048u.toUsize()))

/**
 * Verification of signatures using RSA keys of 1024-8192 bits,
 *             PKCS#1.5 padding, and SHA-512.
 *
 * See "`RSA_PKCS1_ *` Details" in
 *             `ring.signature`s module-level documentation for more details.
 *
 * Only available in `alloc` mode.
 */
public val RSA_PKCS1_1024_8192_SHA512_FOR_LEGACY_USE_ONLY: RsaParameters = RsaParameters(paddingAlg = RSA_PKCS1_SHA512, minBits = BitLength.fromBits(1024u.toUsize()))

/**
 * Verification of signatures using RSA keys of 3072-8192 bits,
 *             PKCS#1.5 padding, and SHA-384.
 *
 * See "`RSA_PKCS1_ *` Details" in
 *             `ring.signature`s module-level documentation for more details.
 *
 * Only available in `alloc` mode.
 */
public val RSA_PKCS1_3072_8192_SHA384: RsaParameters = RsaParameters(paddingAlg = RSA_PKCS1_SHA384, minBits = BitLength.fromBits(3072u.toUsize()))

/**
 * Verification of signatures using RSA keys of 2048-8192 bits,
 *             PSS padding, and SHA-256.
 *
 * See "`RSA_PSS_ *` Details" in
 *             `ring.signature`s module-level documentation for more details.
 *
 * Only available in `alloc` mode.
 */
public val RSA_PSS_2048_8192_SHA256: RsaParameters = RsaParameters(paddingAlg = RSA_PSS_SHA256, minBits = BitLength.fromBits(2048u.toUsize()))

/**
 * Verification of signatures using RSA keys of 2048-8192 bits,
 *             PSS padding, and SHA-384.
 *
 * See "`RSA_PSS_ *` Details" in
 *             `ring.signature`s module-level documentation for more details.
 *
 * Only available in `alloc` mode.
 */
public val RSA_PSS_2048_8192_SHA384: RsaParameters = RsaParameters(paddingAlg = RSA_PSS_SHA384, minBits = BitLength.fromBits(2048u.toUsize()))

/**
 * Verification of signatures using RSA keys of 2048-8192 bits,
 *             PSS padding, and SHA-512.
 *
 * See "`RSA_PSS_ *` Details" in
 *             `ring.signature`s module-level documentation for more details.
 *
 * Only available in `alloc` mode.
 */
public val RSA_PSS_2048_8192_SHA512: RsaParameters = RsaParameters(paddingAlg = RSA_PSS_SHA512, minBits = BitLength.fromBits(2048u.toUsize()))

//
// There are a small number of tests that test this directly, but the
// test coverage for this function mostly depends on the test coverage for the
// `signature.VerificationAlgorithm` implementation for `RsaParameters`. If we
// change that, test coverage for `verifyRsa()` will need to be reconsidered.
// (The NIST test vectors were originally in a form that was optimized for
// testing `verifyRsa` directly, but the testing work for RSA PKCS#1
// verification was done during the implementation of
// `signature.VerificationAlgorithm`, before `verifyRsa` was factored out).

/**
 * Verifies that `signature` is a valid signature of `message` using `self`
 * as the public key. `params` determine what algorithm parameters
 * (padding, digest algorithm, key length range, etc.) are used in the
 * verification.
 *
 * When the public key is in DER-encoded PKCS#1 ASN.1 format, it is
 * recommended to use `ring.signature.verify()` with
 * `ring.signature.RSA_PKCS1_ *`, because `ring.signature.verify()`
 * will handle the parsing in that case. Otherwise, this function can be used
 * to pass in the raw bytes for the public key components as
 * `untrusted.Input` arguments.
 */
public fun PublicKeyComponents<List<UByte>>.verify(params: RsaParameters, message: List<UByte>, signature: List<UByte>): Result<Unit, Unspecified> = verifyRsa(params, Pair(Input.from(this.n), Input.from(this.e)), Input.from(message), Input.from(signature), features())

public fun verifyRsa(params: RsaParameters, tupleArg1: Pair<Input, Input>, msg: Input, signature: Input, cpuFeatures: Features): Result<Unit, Unspecified> {
    val (n, e) = tupleArg1
    val maxBits: BitLength<Usize> =
        when (val tryResult = fromByteLenBitLengthUsize(PUBLIC_KEY_PUBLIC_MODULUS_MAX_LEN).mapErr({ erase<InputTooLongError<Usize>>(it) })) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
    // Note: FIPS 186-4 seems to indicate that the minimum
    // exponent value is 2**16 + 1, but it isn't clear if this is just for
    // signing or also for verification. We support exponents of 3 and larger
    // for compatibility with other commonly-used crypto libraries.
    val key =
        when (val tryResult = Inner.fromModulusAndExponent(n, e, params.minBits, maxBits, PublicExponent.C_3, cpuFeatures)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(fromUnspecified(tryResult.errValue()))
        }
    // RFC 8017 Section 5.2.2: RSAVP1.
    val decoded = UByteArray(PUBLIC_KEY_PUBLIC_MODULUS_MAX_LEN.toIndex()) { 0u.toUByte() }
    val decoded1 =
        when (val tryResult = key.exponentiate(signature, decoded, cpuFeatures)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
    // Verify the padded message is correct.
    val mHash = digest(params.paddingAlg.digestAlg(), msg.asSliceLessSafe())
    return Input.from(decoded1).readAll(Unspecified(), { m ->
        params.paddingAlg.verify(mHash, m, key.n().lenBits())
    })
}

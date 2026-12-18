// port-lint: source signature.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.signature

import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.debug.HexStr
import io.github.kotlinmania.ring.ec.SCALAR_MAX_BYTES
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.ring.signature.fmt as fmtOfInstance

// Public key signatures: signing and verification.
//
// Use the `verify` function to verify signatures, passing a reference to the
// algorithm that identifies the algorithm. See the documentation for `verify`
// for examples.
//
// For signature verification, this API treats each combination of parameters
// as a separate algorithm. For example, instead of having a single "RSA"
// algorithm with a verification function that takes a bunch of parameters,
// there are `RSA_PKCS1_2048_8192_SHA256`, `RSA_PKCS1_2048_8192_SHA384`, etc.,
// which encode sets of parameter choices into objects. This is designed to
// reduce the risks of algorithm agility and to provide consistency with ECDSA
// and EdDSA.
//
// Currently this module does not support digesting the message to be signed
// separately from the public key operation, as it is currently being
// optimized for Ed25519 and for the implementation of protocols that do not
// requiring signing large messages. An interface for efficiently supporting
// larger messages may be added later.
//
// # Algorithm Details
//
// ## `ECDSA_ * _ASN1` Details: ASN.1-encoded ECDSA Signatures
//
// The signature is a ASN.1 DER-encoded `Ecdsa - Sig - Value` as described in
// [RFC 3279 Section 2.2.3]. This is the form of ECDSA signature used in
// X.509-related structures and in TLS's `ServerKeyExchange` messages.
//
// The public key is encoding in uncompressed form using the
// Octet-String-to-Elliptic-Curve-Point algorithm in
// [SEC 1: Elliptic Curve Cryptography, Version 2.0].
//
// During verification, the public key is validated using the ECC Partial
// Public-Key Validation Routine from Section 5.6.2.3.3 of
// [NIST Special Publication 800-56A, revision 2] and Appendix A.3 of the
// NSA's [Suite B implementer's guide to FIPS 186-3]. Note that, as explained
// in the NSA guide, ECC Partial Public-Key Validation is equivalent to ECC
// Full Public-Key Validation for prime-order curves like this one.
//
// ## `ECDSA_ * _FIXED` Details: Fixed-length (PKCS#11-style) ECDSA Signatures
//
// The signature is *r*||*s*, where || denotes concatenation, and where both
// *r* and *s* are both big-endian-encoded values that are left-padded to the
// maximum length. A P-256 signature will be 64 bytes long (two 32-byte
// components) and a P-384 signature will be 96 bytes long (two 48-byte
// components). This is the form of ECDSA signature used PKCS#11 and DNSSEC.
//
// The public key is encoding in uncompressed form using the
// Octet-String-to-Elliptic-Curve-Point algorithm in
// [SEC 1: Elliptic Curve Cryptography, Version 2.0].
//
// During verification, the public key is validated using the ECC Partial
// Public-Key Validation Routine from Section 5.6.2.3.3 of
// [NIST Special Publication 800-56A, revision 2] and Appendix A.3 of the
// NSA's [Suite B implementer's guide to FIPS 186-3]. Note that, as explained
// in the NSA guide, ECC Partial Public-Key Validation is equivalent to ECC
// Full Public-Key Validation for prime-order curves like this one.
//
// ## `RSA_PKCS1_ *` Details: RSA PKCS#1 1.5 Signatures
//
// The signature is an RSASSA-PKCS1-v15 signature as described in
// [RFC 3447 Section 8.2].
//
// The public key is encoded as an ASN.1 `RSAPublicKey` as described in
// [RFC 3447 Appendix-A.1.1]. The public key modulus length, rounded *up* to
// the nearest (larger) multiple of 8 bits, must be in the range given in the
// name of the algorithm. The public exponent must be an odd integer of 2-33
// bits, inclusive.
//
// ## `RSA_PSS_ *` Details: RSA PSS Signatures
//
// The signature is an RSASSA-PSS signature as described in
// [RFC 3447 Section 8.1].
//
// The public key is encoded as an ASN.1 `RSAPublicKey` as described in
// [RFC 3447 Appendix-A.1.1]. The public key modulus length, rounded *up* to
// the nearest (larger) multiple of 8 bits, must be in the range given in the
// name of the algorithm. The public exponent must be an odd integer of 2-33
// bits, inclusive.
//
// During verification, signatures will only be accepted if the MGF1 digest
// algorithm is the same as the message digest algorithm and if the salt
// length is the same length as the message digest. This matches the
// requirements in TLS 1.3 and other recent specifications.
//
// During signing, the message digest algorithm will be used as the MGF1
// digest algorithm. The salt will be the same length as the message digest.
// This matches the requirements in TLS 1.3 and other recent specifications.
// Additionally, the entire salt is randomly generated separately for each
// signature using the secure random number generator passed to `sign()`.
//
// [SEC 1: Elliptic Curve Cryptography, Version 2.0]:
//     http://www.secg.org/sec1-v2.pdf
// [NIST Special Publication 800-56A, revision 2]:
//     http://nvlpubs.nist.gov/nistpubs/SpecialPublications/NIST.SP.800-56Ar2.pdf
// [Suite B implementer's guide to FIPS 186-3]:
//     https://github.com/briansmith/ring/blob/main/doc/ecdsa.pdf
// [RFC 3279 Section 2.2.3]:
//     https://tools.ietf.org/html/rfc3279#section-2.2.3
// [RFC 3447 Section 8.2]:
//     https://tools.ietf.org/html/rfc3447#section-7.2
// [RFC 3447 Section 8.1]:
//     https://tools.ietf.org/html/rfc3447#section-8.1
// [RFC 3447 Appendix-A.1.1]:
//     https://tools.ietf.org/html/rfc3447#appendix-A.1.1
//
// # Examples
//
// ## Signing and verifying with Ed25519
//
// ```kotlin
// import io.github.kotlinmania.rustlang.core.result.Result
// import ring.rand
// import ring.rand.SystemRandom
// import ring.signature
// import ring.signature.ED25519
// import ring.signature.Ed25519KeyPair
// import ring.signature.KeyPair
// import ring.signature.UnparsedPublicKey
//
// // Sign the message "hello, world".
// val MESSAGE: List<UByte> = "hello, world".encodeToByteArray().map { it.toUByte() }
// // Generate a key pair in PKCS#8 (v2) format.
// val rng = SystemRandom.new()
// val pkcs8Bytes = when (val tryResult = Ed25519KeyPair.generatePkcs8(rng)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// // Normally the application would store the PKCS#8 file persistently. Later
// // it would read the PKCS#8 file from persistent storage to use it.
// val keyPair = when (val tryResult = Ed25519KeyPair.fromPkcs8(pkcs8Bytes.asRef())) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// val sig = keyPair.sign(MESSAGE)
// // Normally an application would extract the bytes of the signature and
// // send them in a protocol message to the peer(s). Here we just get the
// // public key key directly from the key pair.
// val peerPublicKeyBytes = keyPair.publicKey().asRef()
// // Verify the signature of the message using the public key. Normally the
// // verifier of the message would parse the inputs to this code out of the
// // protocol message(s) sent by the signer.
// val peerPublicKey = UnparsedPublicKey.new(ED25519, peerPublicKeyBytes)
// when (val tryResult = peerPublicKey.verify(MESSAGE, sig.asRef())) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// return Result.Ok(Unit)
// ```
//
// ## Signing and verifying with RSA (PKCS#1 1.5 padding)
//
// By default OpenSSL writes RSA public keys in SubjectPublicKeyInfo format,
// not RSAPublicKey format, and Base64-encodes them (“PEM” format).
//
// To convert the PEM SubjectPublicKeyInfo format (“BEGIN PUBLIC KEY”) to the
// binary RSAPublicKey format needed by `verify()`, use:
//
// ```sh
// openssl rsa -pubin \
//             -in publicKey.pem \
//             -inform PEM \
//             -RsapublicKeyOut \
//             -outform DER \
//             -out publicKey.der
// ```
//
// To extract the RSAPublicKey-formatted public key from an ASN.1 (binary)
// DER-encoded RSAPrivateKey format private key file, use:
//
// ```sh
// openssl rsa -in privateKey.der \
//             -inform DER \
//             -RsapublicKeyOut \
//             -outform DER \
//             -out publicKey.der
// ```
//
// ```kotlin
// import io.github.kotlinmania.rustlang.alloc.io.read.Read
// import io.github.kotlinmania.rustlang.core.io.error.Error
// import io.github.kotlinmania.rustlang.core.result.Result
// import io.github.kotlinmania.rustlang.std.fs.File
// import io.github.kotlinmania.rustlang.std.path.Path
// import ring.rand
// import ring.rand.SystemRandom
// import ring.rsa
// import ring.rsa.KeyPair
// import ring.signature
// import ring.signature.RSA_PKCS1_2048_8192_SHA256
// import ring.signature.RSA_PKCS1_SHA256
// import ring.signature.UnparsedPublicKey
//
// sealed class MyError {
//     public data class IO(public var value: Error) : MyError()
//     public data object BadPrivateKey : MyError()
//     public data object Oom : MyError()
//     public data object BadSignature : MyError()
//
//     final override fun toString(): String =
//         when (this) {
//             is IO -> "IO($value)"
//             BadPrivateKey -> "BadPrivateKey"
//             Oom -> "OOM"
//             BadSignature -> "BadSignature"
//         }
// }
// fun readFile(path: Path): Result<Vec<UByte, Global>, MyError> {
//     var file = when (val tryResult = File.open(path).mapErr({ e -> MyError.IO(e) })) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Vec<UByte, Global>, MyError>(tryResult.errValue()) }
//     val contents: Vec<UByte, Global> = Vec.new<UByte>(PrimitiveLayouts.U8)
//     when (val tryResult = file.readToEnd(contents).mapErr({ e -> MyError.IO(e) })) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Vec<UByte, Global>, MyError>(tryResult.errValue()) }
//     return Result.Ok<Vec<UByte, Global>, MyError>(contents)
// }
// fun signAndVerifyRsa(privateKeyPath: Path, publicKeyPath: Path): Result<Unit, MyError> {
//     // Sign the message "hello, world", using PKCS#1 v1.5 padding and the
//     // SHA256 digest algorithm.
//     val MESSAGE: List<UByte> = "hello, world".encodeToByteArray().map { it.toUByte() }
//     // Create an RSA keypair from the DER-encoded bytes. This example uses
//     // a 2048-bit key, but larger keys are also supported.
//     val privateKeyDer = when (val tryResult = readFile(privateKeyPath)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Unit, MyError>(tryResult.errValue()) }
//     val keyPair = when (val tryResult = KeyPair.fromDer(privateKeyDer).mapErr({ MyError.BadPrivateKey })) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Unit, MyError>(tryResult.errValue()) }
//     val rng = SystemRandom.new()
//     val signature = Vec.fromElem(0, keyPair.public().modulusLen())
//     when (val tryResult = keyPair.sign(RSA_PKCS1_SHA256, rng, MESSAGE, signature).mapErr({ MyError.Oom })) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Unit, MyError>(tryResult.errValue()) }
//     // Verify the signature.
//     val publicKey = UnparsedPublicKey.new(RSA_PKCS1_2048_8192_SHA256, when (val tryResult = readFile(publicKeyPath)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Unit, MyError>(tryResult.errValue()) })
//     return publicKey.verify(MESSAGE, signature).mapErr({ MyError.BadSignature })
// }
// return Result.Ok<Unit, Error>(Unit)
// ```

/**
 * A public key signature returned from a signing operation.
 */
public open class Signature(
    public var value: UByteArray,
    public var len: Usize,
) : AsRef<List<UByte>> {
    public open fun clone(): Signature = Signature(value.copyOf(), len)

    public override fun asRef(): List<UByte> = ((this.value).sliceArray(0 until this.len.toIndex())).asList()

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Signature> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Signature",
                    fields =
                        listOf(
                            FieldSpec("value", ((MAX_LEN).toLong() * (PrimitiveLayouts.U8).strideBytes), 1L),
                            FieldSpec("len", PrimitiveLayouts.USIZE.sizeBytes, PrimitiveLayouts.USIZE.alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Signature(
                        (PrimitiveArrayLayouts.uByteArray(MAX_LEN.toIndex())).readNative(addr),
                        (PrimitiveLayouts.USIZE).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("len")),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uByteArray(MAX_LEN.toIndex())).writeNative(addr, value.value)
                    (PrimitiveLayouts.USIZE).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("len"), value.len)
                },
            )

        public fun typeLayout(): StructTypeLayout<Signature> = TYPE_LAYOUT

        // Panics if `value` is too long.
        public fun new(fill: (UByteArray) -> Usize): Signature {
            val r = Signature(value = UByteArray(MAX_LEN.toIndex()) { 0u.toUByte() }, len = 0u.toUsize())
            r.len = fill(r.value)
            return r
        }
    }
}

/**
 * Key pairs for signing messages (private key and public key).
 */
public interface KeyPair<out PublicKey> {
    /**
     * The public key for the key pair.
     */
    public fun publicKey(): PublicKey
}

/**
 * The longest signature is an ASN.1 P-384 signature where *r* and *s* are of
 * maximum length with the leading high bit set on each. Then each component
 * will have a tag, a one-byte length, and a one-byte “I'm not negative”
 * prefix, and the outer sequence will have a two-byte length.
 */
public val MAX_LEN: Usize = 1u.toUsize() + 2u.toUsize() + (2u.toUsize() * (1u.toUsize() + 1u.toUsize() + 1u.toUsize() + SCALAR_MAX_BYTES))

/**
 * A signature verification algorithm.
 */
public interface VerificationAlgorithm {
    /**
     * Verify the signature `signature` of message `msg` with the public key
     * `publicKey`.
     */
    public fun verify(publicKey: Input, msg: Input, signature: Input): Result<Unit, Unspecified>
}

/**
 * An unparsed, possibly malformed, public key for signature verification.
 */
public open class UnparsedPublicKey<B>(
    public var algorithm: VerificationAlgorithm,
    public var bytes: B,
) {
    public open fun clone(): UnparsedPublicKey<B> = UnparsedPublicKey(algorithm, bytes)

    @Suppress("UNCHECKED_CAST")
    override fun toString(): String = StringBuilder().also { (this as UnparsedPublicKey<List<UByte>>).fmtOfInstance(it) }.toString()

    public companion object {
        /**
         * Construct a new `UnparsedPublicKey`.
         *
         * No validation of `bytes` is done until `verify()` is called.
         */
        public fun <B> new(algorithm: VerificationAlgorithm, bytes: B): UnparsedPublicKey<B> = UnparsedPublicKey(algorithm = algorithm, bytes = bytes)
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
 * Parses the public key and verifies `signature` is a valid signature of
 * `message` using it.
 *
 * See the [signature] module-level documentation for examples.
 */
public fun UnparsedPublicKey<List<UByte>>.verify(message: List<UByte>, signature: List<UByte>): Result<Unit, Unspecified> {
    features()
    return this.algorithm.verify(Input.from(this.bytes), Input.from(message), Input.from(signature))
}

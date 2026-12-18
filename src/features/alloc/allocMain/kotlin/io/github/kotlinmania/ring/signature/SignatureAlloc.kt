// port-lint: source signature.rs
package io.github.kotlinmania.ring.signature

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
// import ring.rand
// import ring.signature
// import ring.signature.KeyPair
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
// import ring.rand
// import ring.rsa
// import ring.signature
// ```

/**
 * An RSA key pair, used for signing.
 */
public typealias RsaKeyPair = io.github.kotlinmania.ring.rsa.keypair.KeyPair

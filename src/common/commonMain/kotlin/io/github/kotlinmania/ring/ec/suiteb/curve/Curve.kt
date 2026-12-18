// port-lint: source ec/suite_b/curve.rs
package io.github.kotlinmania.ring.ec.suiteb.curve

import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.ec.Curve
import io.github.kotlinmania.ring.ec.CurveID
import io.github.kotlinmania.ring.ec.keys.Seed
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.PRIVATE_KEY_OPS
import io.github.kotlinmania.ring.ec.suiteb.privatekey.checkScalarBigEndianBytes
import io.github.kotlinmania.ring.ec.suiteb.privatekey.generatePrivateScalarBytes
import io.github.kotlinmania.ring.ec.suiteb.privatekey.publicFromPrivate
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.rand.SecureRandom
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

// A key agreement algorithm.

/**
 * Public keys are encoding in uncompressed form using the
 * Octet-String-to-Elliptic-Curve-Point algorithm in
 * [SEC 1: Elliptic Curve Cryptography, Version 2.0]. Public keys are
 * validated during key agreement according to
 * [NIST Special Publication 800-56A, revision 2] and Appendix B.3 of
 * the NSA's [Suite B Implementer's Guide to NIST SP 800-56A].
 *
 * [SEC 1: Elliptic Curve Cryptography, Version 2.0]:
 *     http://www.secg.org/sec1-v2.pdf
 * [NIST Special Publication 800-56A, revision 2]:
 *     http://nvlpubs.nist.gov/nistpubs/SpecialPublications/NIST.SP.800-56Ar2.pdf
 * [Suite B Implementer's Guide to NIST SP 800-56A]:
 *     https://github.com/briansmith/ring/blob/main/doc/ecdh.pdf
 */
public val P256: Curve = Curve(publicKeyLen = 1u.toUsize() + (2u.toUsize() * ((256u.toUsize() + 7u.toUsize()) / 8u.toUsize())), elemScalarSeedLen = (256u.toUsize() + 7u.toUsize()) / 8u.toUsize(), id = CurveID.P256, checkPrivateKeyBytes = ::p256CheckPrivateKeyBytes, generatePrivateKey = ::p256GeneratePrivateKey, publicFromPrivate = ::p256PublicFromPrivate)

internal fun p256CheckPrivateKeyBytes(bytes: List<UByte>, cpu: Features): Result<Unit, Unspecified> {
    check(bytes.size.toUsize() == 256u.toUsize() / 8u.toUsize())
    return checkScalarBigEndianBytes(PRIVATE_KEY_OPS, bytes, cpu)
}

internal fun p256GeneratePrivateKey(rng: SecureRandom, out: MutableList<UByte>, cpu: Features): Result<Unit, Unspecified> = generatePrivateScalarBytes(PRIVATE_KEY_OPS, rng, out, cpu)

internal fun p256PublicFromPrivate(publicOut: MutableList<UByte>, privateKey: Seed, cpu: Features): Result<Unit, Unspecified> = publicFromPrivate(PRIVATE_KEY_OPS, publicOut, privateKey, cpu)

/**
 * Public keys are encoding in uncompressed form using the
 * Octet-String-to-Elliptic-Curve-Point algorithm in
 * [SEC 1: Elliptic Curve Cryptography, Version 2.0]. Public keys are
 * validated during key agreement according to
 * [NIST Special Publication 800-56A, revision 2] and Appendix B.3 of
 * the NSA's [Suite B Implementer's Guide to NIST SP 800-56A].
 *
 * [SEC 1: Elliptic Curve Cryptography, Version 2.0]:
 *     http://www.secg.org/sec1-v2.pdf
 * [NIST Special Publication 800-56A, revision 2]:
 *     http://nvlpubs.nist.gov/nistpubs/SpecialPublications/NIST.SP.800-56Ar2.pdf
 * [Suite B Implementer's Guide to NIST SP 800-56A]:
 *     https://github.com/briansmith/ring/blob/main/doc/ecdh.pdf
 */
public val P384: Curve = Curve(publicKeyLen = 1u.toUsize() + (2u.toUsize() * ((384u.toUsize() + 7u.toUsize()) / 8u.toUsize())), elemScalarSeedLen = (384u.toUsize() + 7u.toUsize()) / 8u.toUsize(), id = CurveID.P384, checkPrivateKeyBytes = ::p384CheckPrivateKeyBytes, generatePrivateKey = ::p384GeneratePrivateKey, publicFromPrivate = ::p384PublicFromPrivate)

internal fun p384CheckPrivateKeyBytes(bytes: List<UByte>, cpu: Features): Result<Unit, Unspecified> {
    check(bytes.size.toUsize() == 384u.toUsize() / 8u.toUsize())
    return checkScalarBigEndianBytes(io.github.kotlinmania.ring.ec.suiteb.ops.p384.PRIVATE_KEY_OPS, bytes, cpu)
}

internal fun p384GeneratePrivateKey(rng: SecureRandom, out: MutableList<UByte>, cpu: Features): Result<Unit, Unspecified> = generatePrivateScalarBytes(io.github.kotlinmania.ring.ec.suiteb.ops.p384.PRIVATE_KEY_OPS, rng, out, cpu)

internal fun p384PublicFromPrivate(publicOut: MutableList<UByte>, privateKey: Seed, cpu: Features): Result<Unit, Unspecified> = publicFromPrivate(io.github.kotlinmania.ring.ec.suiteb.ops.p384.PRIVATE_KEY_OPS, publicOut, privateKey, cpu)

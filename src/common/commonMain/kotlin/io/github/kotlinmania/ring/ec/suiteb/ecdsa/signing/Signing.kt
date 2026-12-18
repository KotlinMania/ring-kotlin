// port-lint: source ec/suite_b/ecdsa/signing.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ecdsa.signing

import io.github.kotlinmania.ring.arithmetic.montgomery.R
import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.debug.writeHexTuple
import io.github.kotlinmania.ring.digest.Algorithm
import io.github.kotlinmania.ring.digest.Context
import io.github.kotlinmania.ring.digest.Digest
import io.github.kotlinmania.ring.digest.MAX_BLOCK_LEN
import io.github.kotlinmania.ring.digest.MAX_OUTPUT_LEN
import io.github.kotlinmania.ring.digest.SHA256
import io.github.kotlinmania.ring.digest.SHA384
import io.github.kotlinmania.ring.digest.digest
import io.github.kotlinmania.ring.ec.Curve
import io.github.kotlinmania.ring.ec.SCALAR_MAX_BYTES
import io.github.kotlinmania.ring.ec.keys.KeyPair
import io.github.kotlinmania.ring.ec.keys.Seed
import io.github.kotlinmania.ring.ec.suiteb.curve.P256
import io.github.kotlinmania.ring.ec.suiteb.curve.P384
import io.github.kotlinmania.ring.ec.suiteb.ecdsa.digestscalar.digestScalar
import io.github.kotlinmania.ring.ec.suiteb.keyPairFromBytes
import io.github.kotlinmania.ring.ec.suiteb.keyPairFromPkcs8
import io.github.kotlinmania.ring.ec.suiteb.ops.N
import io.github.kotlinmania.ring.ec.suiteb.ops.PrivateKeyOps
import io.github.kotlinmania.ring.ec.suiteb.ops.PrivateScalarOps
import io.github.kotlinmania.ring.ec.suiteb.ops.Scalar
import io.github.kotlinmania.ring.ec.suiteb.ops.ScalarOps
import io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem
import io.github.kotlinmania.ring.ec.suiteb.ops.elemReducedToScalar
import io.github.kotlinmania.ring.ec.suiteb.ops.elemUnencoded
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.PRIVATE_KEY_OPS
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.PRIVATE_SCALAR_OPS
import io.github.kotlinmania.ring.ec.suiteb.privatekey.affineFromJacobian
import io.github.kotlinmania.ring.ec.suiteb.privatekey.privateKeyAsScalar
import io.github.kotlinmania.ring.ec.suiteb.privatekey.randomScalar
import io.github.kotlinmania.ring.error.keyrejected.KeyRejected
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.io.der.from
import io.github.kotlinmania.ring.limb.bigEndianFromLimbs
import io.github.kotlinmania.ring.pkcs8.Document
import io.github.kotlinmania.ring.pkcs8.Template
import io.github.kotlinmania.ring.pkcs8.wrapKey
import io.github.kotlinmania.ring.rand.SecureRandom
import io.github.kotlinmania.ring.signature.Signature
import io.github.kotlinmania.rustlang.core.Isize
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.ops.range.Range
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.slice.get
import io.github.kotlinmania.rustlang.core.slice.set
import io.github.kotlinmania.rustlang.core.slice.splitAtMut
import io.github.kotlinmania.rustlang.core.toIsize
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input
import kotlin.io.encoding.Base64

// ECDSA Signatures using the P-256 and P-384 curves.

public fun interface EcdsaSigningAlgorithmFormatRsCallback {
    public operator fun invoke(ops: ScalarOps, r: Scalar<Unencoded>, s: Scalar<Unencoded>, out: MutableList<UByte>): Usize
}

/**
 * An ECDSA signing algorithm.
 */
public open class EcdsaSigningAlgorithm(
    public var curve: Curve,
    public var privateScalarOps: PrivateScalarOps,
    public var privateKeyOps: PrivateKeyOps,
    public var digestAlg: Algorithm,
    public var pkcs8Template: Template,
    public var formatRs: EcdsaSigningAlgorithmFormatRsCallback,
    public var id: AlgorithmID,
) {
    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            f.append((this.id).toString())
            Result.Ok<Unit, Error>(Unit)
        }

    public open fun eq(other: EcdsaSigningAlgorithm): Boolean = this.id == other.id

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    override fun equals(other: Any?): Boolean =
        when (other) {
            is EcdsaSigningAlgorithm -> this.eq(other)
            else -> false
        }

    public companion object
}

public sealed class AlgorithmID {
    public data object EcdsaP256Sha256FixedSigning : AlgorithmID()
    public data object EcdsaP384Sha384FixedSigning : AlgorithmID()
    public data object EcdsaP256Sha256Asn1Signing : AlgorithmID()
    public data object EcdsaP384Sha384Asn1Signing : AlgorithmID()

    public fun rustEquals(other: AlgorithmID): Boolean = this == other

    private fun kmDiscriminant(): Int =
        when (this) {
            EcdsaP256Sha256FixedSigning -> 0
            EcdsaP384Sha384FixedSigning -> 1
            EcdsaP256Sha256Asn1Signing -> 2
            EcdsaP384Sha384Asn1Signing -> 3
        }

    public fun toByte(): Byte = kmDiscriminant().toByte()

    public fun toUByte(): UByte = kmDiscriminant().toUByte()

    public fun toShort(): Short = kmDiscriminant().toShort()

    public fun toUShort(): UShort = kmDiscriminant().toUShort()

    public fun toInt(): Int = kmDiscriminant()

    public fun toUInt(): UInt = kmDiscriminant().toUInt()

    public fun toLong(): Long = kmDiscriminant().toLong()

    public fun toULong(): ULong = kmDiscriminant().toULong()

    public fun toIsize(): Isize = kmDiscriminant().toIsize()

    public fun toUsize(): Usize = kmDiscriminant().toUsize()

    final override fun toString(): String =
        when (this) {
            EcdsaP256Sha256FixedSigning -> "ECDSA_P256_SHA256_FIXED_SIGNING"
            EcdsaP384Sha384FixedSigning -> "ECDSA_P384_SHA384_FIXED_SIGNING"
            EcdsaP256Sha256Asn1Signing -> "ECDSA_P256_SHA256_ASN1_SIGNING"
            EcdsaP384Sha384Asn1Signing -> "ECDSA_P384_SHA384_ASN1_SIGNING"
        }
}

/**
 * An ECDSA key pair, used for signing.
 */
public open class EcdsaKeyPair internal constructor(
    dCtorArg: Scalar<R>,
    public var nonceKey: NonceRandomKey,
    public var alg: EcdsaSigningAlgorithm,
    internal var publicKey: PublicKey,
) : io.github.kotlinmania.ring.signature.KeyPair<PublicKey> {
    public var d: Scalar<R> = dCtorArg
        internal set

    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            DebugStruct(f, "EcdsaKeyPair").field("public_key", this.publicKey).finish()
            Result.Ok<Unit, Error>(Unit)
        }

    /**
     * Returns the signature of the `message` using a random nonce generated by `rng`.
     */
    public open fun sign(rng: SecureRandom, message: List<UByte>): Result<Signature, Unspecified> {
        val cpu = features()
        // Step 4 (out of order).
        val h = digest(this.alg.digestAlg, message)
        // Incorporate `h` into the nonce to hedge against faulty RNGs. (This
        // is not an approved random number generator that is mandated in
        // the spec.)
        val nonceRng = NonceRandom(key = this.nonceKey, messageDigest = h, rng = rng)
        return this.signDigest(h, nonceRng, cpu)
    }

    /**
     * Returns the signature of message digest `h` using a "random" nonce
     * generated by `rng`.
     */
    public open fun signDigest(h: Digest, rng: SecureRandom, cpu: Features): Result<Signature, Unspecified> {
        // NSA Suite B Implementer's Guide to ECDSA Section 3.4.1: ECDSA
        // Signature Generation.
        // NSA Guide Prerequisites:
        //
        // Prior to generating an ECDSA signature, the signatory shall
        // obtain:
        //
        // 1. an authentic copy of the domain parameters,
        // 2. a digital signature key pair (d,Q), either generated by a
        // method from Appendix A.1, or obtained from a trusted third
        // party,
        // 3. assurance of the validity of the public key Q (see Appendix
        // A.3), and
        // 4. assurance that he/she/it actually possesses the associated
        // private key d (see [SP800-89] Section 6).
        //
        // The domain parameters are hard-coded into the source code.
        // `EcdsaKeyPair.generatePkcs8()` can be used to meet the second
        // requirement; otherwise, it is up to the user to ensure the key pair
        // was obtained from a trusted private key. The constructors for
        // `EcdsaKeyPair` ensure that #3 and #4 are met subject to the caveats
        // in SP800-89 Section 6.
        val ops = this.alg.privateScalarOps
        val scalarOps = ops.scalarOps
        val cops = scalarOps.common
        val privateKeyOps = this.alg.privateKeyOps
        val q = cops.elemModulus(cpu)
        val n = scalarOps.scalarModulus(cpu)
        for (ignored in 0 until 100) {
            // Note: iteration conut?
            // Step 1.
            val k =
                when (val tryResult = randomScalar(this.alg.privateKeyOps, n, rng)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Signature, Unspecified>(tryResult.errValue())
                }
            val kInv = ops.scalarInvToMont(k, cpu)
            // Step 2.
            val r = privateKeyOps.pointMulBase(k, cpu)
            // Step 3.
            val r1 =
                run {
                    val (x, _) =
                        when (val tryResult = affineFromJacobian(privateKeyOps, q, r)) {
                            is Result.Ok<*, *> -> tryResult.okValue()
                            is Result.Err<*, *> -> return Result.Err<Signature, Unspecified>(tryResult.errValue())
                        }
                    val x1 = q.elemUnencoded(x)
                    n.elemReducedToScalar(x1)
                }
            if (n.isZero(r1)) {
                continue
            }
            // Step 4 is done by the caller.
            // Step 5.
            val e = digestScalar(n, h)
            // Step 6.
            val s: Elem<N, Unencoded> =
                run {
                    val ePlusDr: Elem<N, Unencoded> = scalarOps.scalarProduct(this.d, r1, cpu)
                    n.addAssign(ePlusDr, e)
                    scalarOps.scalarProduct(kInv, ePlusDr, cpu)
                }
            if (n.isZero(s)) {
                continue
            }
            // Step 7 with encoding.
            return Result.Ok<Signature, Unspecified>(
                Signature.new({ sigBytes: UByteArray ->
                    (this.alg.formatRs)(scalarOps, r1, s, sigBytes.chunksExactMut((sigBytes.size + 1).toUsize()).intoRemainder())
                }),
            )
        }
        return Result.Err<Signature, Unspecified>(Unspecified())
    }

    public override fun publicKey(): PublicKey = this.publicKey

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public operator fun invoke(
            d: Scalar<R>,
            nonceKey: NonceRandomKey,
            alg: EcdsaSigningAlgorithm,
            publicKey: PublicKey,
        ): EcdsaKeyPair =
            EcdsaKeyPair(
                dCtorArg = d,
                nonceKey = nonceKey,
                alg = alg,
                publicKey = publicKey,
            )

        /**
         * Generates a new key pair and returns the key pair serialized as a
         * PKCS#8 document.
         *
         * The PKCS#8 document will be a v1 `OneAsymmetricKey` with the public key
         * included in the `ECPrivateKey` structure, as described in
         * [RFC 5958 Section 2] and [RFC 5915]. The `ECPrivateKey` structure will
         * not have a `parameters` field so the generated key is compatible with
         * PKCS#11.
         *
         * [RFC 5915]: https://tools.ietf.org/html/rfc5915
         * [RFC 5958 Section 2]: https://tools.ietf.org/html/rfc5958#section-2
         */
        public fun generatePkcs8(alg: EcdsaSigningAlgorithm, rng: SecureRandom): Result<Document, Unspecified> {
            val cpu = features()
            val privateKey =
                when (val tryResult = Seed.generate(alg.curve, rng, cpu)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Document, Unspecified>(tryResult.errValue())
                }
            val publicKey =
                when (val tryResult = privateKey.computePublicKey(cpu)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Document, Unspecified>(tryResult.errValue())
                }
            return Result.Ok<Document, Unspecified>(wrapKey(alg.pkcs8Template, privateKey.bytesLessSafe(), publicKey.asRef()))
        }

        /**
         * Constructs an ECDSA key pair by parsing an unencrypted PKCS#8 v1
         * id-ecPublicKey `ECPrivateKey` key.
         *
         * The input must be in PKCS#8 v1 format. It must contain the public key in
         * the `ECPrivateKey` structure; `fromPkcs8()` will verify that the public
         * key and the private key are consistent with each other. The algorithm
         * identifier must identify the curve by name; it must not use an
         * "explicit" encoding of the curve. The `parameters` field of the
         * `ECPrivateKey`, if present, must be the same named curve that is in the
         * algorithm identifier in the PKCS#8 header.
         */
        public fun fromPkcs8(alg: EcdsaSigningAlgorithm, pkcs8: List<UByte>, rng: SecureRandom): Result<EcdsaKeyPair, KeyRejected> {
            val keyPair =
                when (val tryResult = keyPairFromPkcs8(alg.curve, alg.pkcs8Template, Input.from(pkcs8), features())) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<EcdsaKeyPair, KeyRejected>(tryResult.errValue())
                }
            return EcdsaKeyPair.new(alg, keyPair, rng)
        }

        /**
         * Constructs an ECDSA key pair from the private key and public key bytes
         *
         * The private key must encoded as a big-endian fixed-length integer. For
         * example, a P-256 private key must be 32 bytes prefixed with leading
         * zeros as needed.
         *
         * The public key is encoding in uncompressed form using the
         * Octet-String-to-Elliptic-Curve-Point algorithm in
         * [SEC 1: Elliptic Curve Cryptography, Version 2.0].
         *
         * This is intended for use by code that deserializes key pairs. It is
         * recommended to use `EcdsaKeyPair.fromPkcs8()` (with a PKCS#8-encoded
         * key) instead.
         *
         * [SEC 1: Elliptic Curve Cryptography, Version 2.0]:
         *     http://www.secg.org/sec1-v2.pdf
         */
        public fun fromPrivateKeyAndPublicKey(alg: EcdsaSigningAlgorithm, privateKey: List<UByte>, publicKey: List<UByte>, rng: SecureRandom): Result<EcdsaKeyPair, KeyRejected> {
            val keyPair =
                when (val tryResult = keyPairFromBytes(alg.curve, Input.from(privateKey), Input.from(publicKey), features())) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<EcdsaKeyPair, KeyRejected>(tryResult.errValue())
                }
            return EcdsaKeyPair.new(alg, keyPair, rng)
        }

        public fun new(alg: EcdsaSigningAlgorithm, keyPair: KeyPair, rng: SecureRandom): Result<EcdsaKeyPair, KeyRejected> {
            val cpu = features()
            val (seed, publicKey) = keyPair.split()
            val n = alg.privateScalarOps.scalarOps.scalarModulus(cpu)
            val d = privateKeyAsScalar(n, seed)
            val d1 = alg.privateScalarOps.toMont(d, cpu)
            val nonceKey =
                when (val tryResult = NonceRandomKey.new(alg, seed, rng)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<EcdsaKeyPair, KeyRejected>(tryResult.errValue())
                }
            return Result.Ok<EcdsaKeyPair, KeyRejected>(EcdsaKeyPair(d = d1, nonceKey = nonceKey, alg = alg, publicKey = PublicKey(publicKey)))
        }
    }
}

/**
 * Generates an ECDSA nonce in a way that attempts to protect against a faulty
 * `SecureRandom`.
 */
public open class NonceRandom(
    public var key: NonceRandomKey,
    public var messageDigest: Digest,
    public var rng: SecureRandom,
) : SecureRandom {
    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            DebugStruct(f, "NonceRandom").finish()
            Result.Ok<Unit, Error>(Unit)
        }

    public override fun fillImpl(dest: MutableList<UByte>): Result<Unit, Unspecified> {
        // Use the same digest algorithm that will be used to digest the
        // message. The digest algorithm's output is exactly the right size;
        // this is checked below.
        //
        // Note(perf): The single iteration will require two digest block
        // operations because the amount of data digested is larger than one
        // block.
        val digestAlg = this.key.value.algorithm()
        val ctx = Context.new(digestAlg)
        // Digest the randomized digest of the private key.
        val key = this.key.value.asRef()
        ctx.update(key)
        // The random value is digested between the key and the message so that
        // the key and the message are not directly digested in the same digest
        // block.
        check(key.size.toUsize() <= digestAlg.blockLen() / 2u)
        run {
            val rand = UByteArray(MAX_BLOCK_LEN.toIndex()) { 0u.toUByte() }
            val rand1 = rand.chunksExactMut((rand.size + 1).toUsize()).intoRemainder().subList(0, (digestAlg.blockLen() - key.size.toUsize()).toIndex())
            check(rand1.size.toUsize() >= dest.size.toUsize())
            when (val tryResult = this.rng.fill(rand1)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
            ctx.update(rand1)
        }
        ctx.update(this.messageDigest.asRef())
        val nonce = ctx.finish()
        // `copyFromSlice()` panics if the lengths differ, so we don't have
        // to separately assert that the lengths are the same.
        run {
            val srcTmp0 = nonce.asRef()
            check(srcTmp0.size == dest.size) { "source slice length (${srcTmp0.size}) does not match destination slice length (${dest.size})" }
            for (idxTmp0 in srcTmp0.indices) dest[idxTmp0] = srcTmp0[idxTmp0]
        }
        return Result.Ok<Unit, Unspecified>(Unit)
    }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object
}

public open class NonceRandomKey(
    public var value: Digest,
) {
    public var field0: Digest
        get() = value
        set(v) {
            value = v
        }

    public companion object {
        public fun new(alg: EcdsaSigningAlgorithm, seed: Seed, rng: SecureRandom): Result<NonceRandomKey, KeyRejected> {
            val rand = UByteArray(MAX_OUTPUT_LEN.toIndex()) { 0u.toUByte() }
            val rand1 = rand.chunksExactMut((rand.size + 1).toUsize()).intoRemainder().subList(0, alg.curve.elemScalarSeedLen.toIndex())
            // Note: `KeyRejected` isn't the right way to model  failure of the RNG,
            // but to fix that we'd need to break the API by changing the result type.
            // Note: Fix the API in the next breaking release.
            when (val tryResult = rng.fill(rand1).mapErr({ param0 -> KeyRejected.rngFailed() })) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<NonceRandomKey, KeyRejected>(tryResult.errValue())
            }
            val ctx = Context.new(alg.digestAlg)
            ctx.update(rand1)
            ctx.update(seed.bytesLessSafe())
            return Result.Ok<NonceRandomKey, KeyRejected>(NonceRandomKey(ctx.finish()))
        }
    }
}

public open class PublicKey(
    public var value: io.github.kotlinmania.ring.ec.keys.PublicKey,
) : AsRef<List<UByte>> {
    public var field0: io.github.kotlinmania.ring.ec.keys.PublicKey
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): PublicKey = PublicKey(value.clone())

    public open fun fmt(f: StringBuilder): Result<Unit, Error> = writeHexTuple(f, "PublicKey", this)

    public override fun asRef(): List<UByte> = this.value.asRef()

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object
}

internal fun formatRsFixed(ops: ScalarOps, r: Scalar<Unencoded>, s: Scalar<Unencoded>, out: MutableList<UByte>): Usize {
    val scalarLen = ops.scalarBytesLen()
    val (rOut, rest) = out.splitAtMut(scalarLen)
    bigEndianFromLimbs(ops.leakLimbs(r), rOut)
    val (sOut, _) = rest.splitAtMut(scalarLen)
    bigEndianFromLimbs(ops.leakLimbs(s), sOut)
    return 2u.toUsize() * scalarLen
}

internal fun formatRsAsn1(ops: ScalarOps, r: Scalar<Unencoded>, s: Scalar<Unencoded>, out: MutableList<UByte>): Usize {
    // This assumes `a` is not zero since neither `r` or `s` is allowed to be
    // zero.
    fun formatIntegerTlv(ops1: ScalarOps, a: Scalar<Unencoded>, out1: MutableList<UByte>): Usize {
        val fixed = UByteArray((SCALAR_MAX_BYTES + 1u).toIndex()) { 0u.toUByte() }
        val fixed1 = fixed.chunksExactMut((fixed.size + 1).toUsize()).intoRemainder().subList(0, (ops1.scalarBytesLen() + 1u).toIndex())
        bigEndianFromLimbs(ops1.leakLimbs(a), fixed1.subList(1, fixed1.size))
        // Since `aFixedOut` is an extra byte long, it is guaranteed to start
        // with a zero.
        check(fixed1[0] == 0u.toUByte())
        // There must be at least one non-zero byte since `a` isn't zero.
        val firstIndex = (fixed1.indexOfFirst({ b -> b != 0u.toUByte() }).takeIf { it >= 0 }?.toUsize())!!
        // If the first byte has its high bit set, it needs to be prefixed with 0x00.
        val firstIndex1 =
            if (fixed1[firstIndex] and 0x80u.toUByte() != 0u.toUByte()) {
                firstIndex - 1u
            } else {
                firstIndex
            }
        val value = ((fixed1).subList(firstIndex1.toIndex(), (fixed1).size))
        out1[0] = UByte.from(io.github.kotlinmania.ring.io.der.Tag.Integer)
        // Lengths less than 128 are encoded in one byte.
        check(value.size.toUsize() < 128u)
        run {
            out1[1] = value.size.toUsize().toUByte()
        }
        run {
            val dstTmp1 = ((out1).subList(2, (out1).size))
            val copyLen1 = dstTmp1.size
            val copyEnd1 = value.size
            val srcTmp1 = value
            check(0 in 0..copyEnd1 && copyEnd1 <= copyLen1 && srcTmp1.size == copyEnd1 - 0) { "source slice length (${srcTmp1.size}) does not match destination slice length (${copyEnd1 - 0})" }
            for (idxTmp1 in srcTmp1.indices) dstTmp1[idxTmp1] = srcTmp1[idxTmp1]
        }
        return 2u.toUsize() + value.size.toUsize()
    }
    out[0] = UByte.from(io.github.kotlinmania.ring.io.der.Tag.Sequence)
    val rTlvLen = formatIntegerTlv(ops, r, out.subList(2, out.size))
    val sTlvLen = formatIntegerTlv(ops, s, ((out).subList(2, (out).size)).subList(rTlvLen.toIndex(), ((out).subList(2, (out).size)).size))
    // Lengths less than 128 are encoded in one byte.
    val valueLen = rTlvLen + sTlvLen
    check(valueLen < 128u)
    run {
        out[1] = valueLen.toUByte()
    }
    return 2u.toUsize() + valueLen
}

public val EC_PUBLIC_KEY_P256_PKCS8_V1_TEMPLATE: Template = Template(bytes = Base64.decode("MIGHAgEAMBMGByqGSM49AgEGCCqGSM49AwEHBG0wawIBAQQgoUQDQgA=").map { it.toUByte() }, algIdRange = Range(start = 8u.toUsize(), end = 27u.toUsize()), curveIdIndex = 9u.toUsize(), privateKeyIndex = 0x24u.toUsize())

/**
 * Signing of fixed-length (PKCS#11 style) ECDSA signatures using the
 * P-256 curve and SHA-256.
 *
 * See "`ECDSA_ * _FIXED` Details" in `ring.signature`s module-level
 * documentation for more details.
 */
public val ECDSA_P256_SHA256_FIXED_SIGNING: EcdsaSigningAlgorithm = EcdsaSigningAlgorithm(curve = P256, privateScalarOps = PRIVATE_SCALAR_OPS, privateKeyOps = PRIVATE_KEY_OPS, digestAlg = SHA256, pkcs8Template = EC_PUBLIC_KEY_P256_PKCS8_V1_TEMPLATE, formatRs = ::formatRsFixed, id = AlgorithmID.EcdsaP256Sha256FixedSigning)

public val EC_PUBLIC_KEY_P384_PKCS8_V1_TEMPLATE: Template = Template(bytes = Base64.decode("MIG2AgEAMBAGByqGSM49AgEGBSuBBAAiBIGeMIGbAgEBBDChZANiAA==").map { it.toUByte() }, algIdRange = Range(start = 8u.toUsize(), end = 24u.toUsize()), curveIdIndex = 9u.toUsize(), privateKeyIndex = 0x23u.toUsize())

/**
 * Signing of fixed-length (PKCS#11 style) ECDSA signatures using the
 * P-384 curve and SHA-384.
 *
 * See "`ECDSA_ * _FIXED` Details" in `ring.signature`s module-level
 * documentation for more details.
 */
public val ECDSA_P384_SHA384_FIXED_SIGNING: EcdsaSigningAlgorithm = EcdsaSigningAlgorithm(curve = P384, privateScalarOps = io.github.kotlinmania.ring.ec.suiteb.ops.p384.PRIVATE_SCALAR_OPS, privateKeyOps = io.github.kotlinmania.ring.ec.suiteb.ops.p384.PRIVATE_KEY_OPS, digestAlg = SHA384, pkcs8Template = EC_PUBLIC_KEY_P384_PKCS8_V1_TEMPLATE, formatRs = ::formatRsFixed, id = AlgorithmID.EcdsaP384Sha384FixedSigning)

/**
 * Signing of ASN.1 DER-encoded ECDSA signatures using the P-256 curve and
 * SHA-256.
 *
 * See "`ECDSA_ * _ASN1` Details" in `ring.signature`s module-level
 * documentation for more details.
 */
public val ECDSA_P256_SHA256_ASN1_SIGNING: EcdsaSigningAlgorithm = EcdsaSigningAlgorithm(curve = P256, privateScalarOps = PRIVATE_SCALAR_OPS, privateKeyOps = PRIVATE_KEY_OPS, digestAlg = SHA256, pkcs8Template = EC_PUBLIC_KEY_P256_PKCS8_V1_TEMPLATE, formatRs = ::formatRsAsn1, id = AlgorithmID.EcdsaP256Sha256Asn1Signing)

/**
 * Signing of ASN.1 DER-encoded ECDSA signatures using the P-384 curve and
 * SHA-384.
 *
 * See "`ECDSA_ * _ASN1` Details" in `ring.signature`s module-level
 * documentation for more details.
 */
public val ECDSA_P384_SHA384_ASN1_SIGNING: EcdsaSigningAlgorithm = EcdsaSigningAlgorithm(curve = P384, privateScalarOps = io.github.kotlinmania.ring.ec.suiteb.ops.p384.PRIVATE_SCALAR_OPS, privateKeyOps = io.github.kotlinmania.ring.ec.suiteb.ops.p384.PRIVATE_KEY_OPS, digestAlg = SHA384, pkcs8Template = EC_PUBLIC_KEY_P384_PKCS8_V1_TEMPLATE, formatRs = ::formatRsAsn1, id = AlgorithmID.EcdsaP384Sha384Asn1Signing)

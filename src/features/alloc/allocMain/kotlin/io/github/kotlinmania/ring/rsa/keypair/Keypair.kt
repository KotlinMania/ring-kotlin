// port-lint: source rsa/keypair.rs
package io.github.kotlinmania.ring.rsa.keypair

import io.github.kotlinmania.ring.arithmetic.LimbSliceError
import io.github.kotlinmania.ring.arithmetic.bigint.Elem
import io.github.kotlinmania.ring.arithmetic.bigint.One
import io.github.kotlinmania.ring.arithmetic.bigint.elemAdd
import io.github.kotlinmania.ring.arithmetic.bigint.elemMul
import io.github.kotlinmania.ring.arithmetic.bigint.elemReduced
import io.github.kotlinmania.ring.arithmetic.bigint.elemReducedOnce
import io.github.kotlinmania.ring.arithmetic.bigint.elemSub
import io.github.kotlinmania.ring.arithmetic.bigint.elemVerifyEqualConsttime
import io.github.kotlinmania.ring.arithmetic.bigint.elemWiden
import io.github.kotlinmania.ring.arithmetic.bigint.fillBeBytes
import io.github.kotlinmania.ring.arithmetic.bigint.fromBeBytesPadded
import io.github.kotlinmania.ring.arithmetic.bigint.modulus.OwnedModulus
import io.github.kotlinmania.ring.arithmetic.bigint.modulusvalue.OwnedModulusValue
import io.github.kotlinmania.ring.arithmetic.bigint.newRR
import io.github.kotlinmania.ring.arithmetic.bigint.newRRR
import io.github.kotlinmania.ring.arithmetic.bigint.privateexponent.PrivateExponent
import io.github.kotlinmania.ring.arithmetic.bigint.verifyInversesConsttime
import io.github.kotlinmania.ring.arithmetic.montgomery.R
import io.github.kotlinmania.ring.arithmetic.montgomery.RR
import io.github.kotlinmania.ring.arithmetic.montgomery.Rrr
import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.bits.compareTo
import io.github.kotlinmania.ring.bits.halfRoundedUp
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.digest.digest
import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.keyrejected.KeyRejected
import io.github.kotlinmania.ring.error.keyrejected.privateModulusLenNotMultipleOf512Bits
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.io.der.nested
import io.github.kotlinmania.ring.io.der.smallNonnegativeInteger
import io.github.kotlinmania.ring.pkcs8.Version
import io.github.kotlinmania.ring.pkcs8.unwrapKey
import io.github.kotlinmania.ring.rand.SecureRandom
import io.github.kotlinmania.ring.rsa.N
import io.github.kotlinmania.ring.rsa.PRIVATE_KEY_PUBLIC_MODULUS_MAX_BITS
import io.github.kotlinmania.ring.rsa.keypaircomponents.KeyPairComponents
import io.github.kotlinmania.ring.rsa.padding.RsaEncoding
import io.github.kotlinmania.ring.rsa.padding.encode
import io.github.kotlinmania.ring.rsa.publicexponent.PublicExponent
import io.github.kotlinmania.ring.rsa.publickey.PublicKey
import io.github.kotlinmania.ring.rsa.publickeycomponents.PublicKeyComponents
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.untrusted.reader.Reader
import kotlin.io.encoding.Base64

/**
 * An RSA key pair, used for signing.
 */
public open class KeyPair internal constructor(
    pCtorArg: PrivateCrtPrime<P>,
    qCtorArg: PrivateCrtPrime<Q>,
    qInvCtorArg: Elem<P, R>,
    internal var public: PublicKey,
) : io.github.kotlinmania.ring.signature.KeyPair<PublicKey> {
    public var p: PrivateCrtPrime<P> = pCtorArg
        internal set

    public var q: PrivateCrtPrime<Q> = qCtorArg
        internal set

    public var qInv: Elem<P, R> = qInvCtorArg
        internal set

    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            DebugStruct(f, "RsaKeyPair").field("public", this.public).finish()
            Result.Ok<Unit, Error>(Unit)
        }

    /**
     * Returns a reference to the public key.
     */
    public open fun public(): PublicKey = this.public

    /**
     * Returns the length in bytes of the key pair's public modulus.
     *
     * A signature has the same length as the public modulus.
     */
    public open fun publicModulusLen(): Usize = this.public().modulusLen()

    public override fun publicKey(): PublicKey = this.public()

    /**
     * Computes the signature of `msg` and writes it into `signature`.
     *
     * `msg` is digested using the digest algorithm from `paddingAlg` and the
     * digest is then padded using the padding algorithm from `paddingAlg`.
     *
     * The signature it written into `signature`; `signature`s length must be
     * exactly the length returned by `public().modulusLen()` or else
     * an error will be returned. On failure, `signature` may contain
     * intermediate results, but won't contain anything that would endanger the
     * private key.
     *
     * `rng` may be used to randomize the padding (e.g. for PSS).
     *
     * Many other crypto libraries have signing functions that takes a
     * precomputed digest as input, instead of the message to digest. This
     * function does *not* take a precomputed digest; instead, `sign`
     * calculates the digest itself.
     */
    public open fun sign(paddingAlg: RsaEncoding, rng: SecureRandom, msg: List<UByte>, signature: MutableList<UByte>): Result<Unit, Unspecified> {
        val cpuFeatures = features()
        if (signature.size.toUsize() != this.public().modulusLen()) {
            return Result.Err<Unit, Unspecified>(Unspecified())
        }
        val mHash = digest(paddingAlg.digestAlg(), msg)
        // Use the output buffer as the scratch space for the signature to
        // reduce the required stack space.
        when (
            val tryResult =
                encode(
                    paddingAlg,
                    mHash,
                    signature,
                    this
                        .public()
                        .inner()
                        .n()
                        .lenBits(),
                    rng,
                )
        ) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
        }
        // RFC 8017 Section 5.1.2: RSADP, using the Chinese Remainder Theorem
        // with Garner's algorithm.
        // Steps 1 and 2.
        val m =
            when (val tryResult = this.privateExponentiate(signature, cpuFeatures)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
        // Step 3.
        m.fillBeBytes(signature)
        return Result.Ok<Unit, Unspecified>(Unit)
    }

    /**
     * Returns base**d (mod n).
     *
     * This does not return or write any intermediate results into any buffers
     * that are provided by the caller so that no intermediate state will be
     * leaked that would endanger the private key.
     *
     * Panics if `inOut` is not `self.public().modulusLen()`.
     */
    public open fun privateExponentiate(base: List<UByte>, cpuFeatures: Features): Result<Elem<N, Unencoded>, Unspecified> {
        check(base.size.toUsize() == this.public().modulusLen())
        // RFC 8017 Section 5.1.2: RSADP, using the Chinese Remainder Theorem
        // with Garner's algorithm.
        val n =
            this.public
                .inner()
                .n()
                .value(cpuFeatures)
        val nOne =
            this.public
                .inner()
                .n()
                .oneRR()
        // Step 1. The value zero is also rejected.
        val base1 =
            when (val tryResult = Elem.fromBeBytesPadded(Input.from(base), n)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Elem<N, Unencoded>, Unspecified>(tryResult.errValue())
            }
        // Step 2
        val c = base1
        // Step 2.b.i.
        val qBits = this.q.modulus.lenBits()
        val m1 =
            when (val tryResult = elemExpConsttime(c, this.p, qBits, cpuFeatures)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Elem<N, Unencoded>, Unspecified>(tryResult.errValue())
            }
        val m2 =
            when (val tryResult = elemExpConsttime(c, this.q, this.p.modulus.lenBits(), cpuFeatures)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Elem<N, Unencoded>, Unspecified>(tryResult.errValue())
            }
        // Step 2.b.ii isn't needed since there are only two primes.
        // Step 2.b.iii.
        val h: Elem<P, Unencoded> =
            run {
                val p = this.p.modulus.modulus(cpuFeatures)
                val m21 = elemReducedOnce(p.allocZero(), m2, p, qBits)
                val m1MinusM2 = elemSub(m1, m21, p)
                elemMul(this.qInv, m1MinusM2, p)
            }
        // Step 2.b.iv. The reduction in the modular multiplication isn't
        // necessary because `h<p` and `p * q == n` implies `h * q<n`.
        // Modular arithmetic is used simply to avoid implementing
        // non-modular arithmetic.
        val pBits = this.p.modulus.lenBits()
        val h1 =
            when (val tryResult = elemWiden(n.allocZero(), h, n, pBits)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Elem<N, Unencoded>, Unspecified>(tryResult.errValue())
            }
        val qModN =
            when (val tryResult = this.q.modulus.toElem(n)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Elem<N, Unencoded>, Unspecified>(tryResult.errValue())
            }
        val qModN1: Elem<N, R> = elemMul(nOne, qModN, n)
        val qTimesH: Elem<N, Unencoded> = elemMul(qModN1, h1, n)
        val m22 =
            when (val tryResult = elemWiden(n.allocZero(), m2, n, qBits)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Elem<N, Unencoded>, Unspecified>(tryResult.errValue())
            }
        val m = elemAdd(m22, qTimesH, n)
        // Step 2.b.v isn't needed since there are only two primes.
        // Verify the result to protect against fault attacks as described
        // in "On the Importance of Checking Cryptographic Protocols for
        // Faults" by Dan Boneh, Richard A. DeMillo, and Richard J. Lipton.
        // This check is cheap assuming `e` is small, which is ensured during
        // `KeyPair` construction. Note that this is the only validation of `e`
        // that is done other than basic checks on its size, oddness, and
        // minimum value, since the relationship of `e` to `d`, `p`, and `q` is
        // not verified during `KeyPair` construction.
        run {
            val verify = n.allocZero()
            val verify1 = this.public.inner().exponentiateElem(verify, m, cpuFeatures)
            when (val tryResult = elemVerifyEqualConsttime(verify1, c)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Elem<N, Unencoded>, Unspecified>(tryResult.errValue())
            }
        }
        // Step 3 will be done by the caller.
        return Result.Ok<Elem<N, Unencoded>, Unspecified>(m)
    }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public operator fun invoke(
            p: PrivateCrtPrime<P>,
            q: PrivateCrtPrime<Q>,
            qInv: Elem<P, R>,
            public: PublicKey,
        ): KeyPair =
            KeyPair(
                pCtorArg = p,
                qCtorArg = q,
                qInvCtorArg = qInv,
                public = public,
            )

        /**
         * Parses an unencrypted PKCS#8-encoded RSA private key.
         *
         * This will generate a 2048-bit RSA private key of the correct form using
         * OpenSSL's command line tool:
         *
         * ```sh
         *    openssl genpkey -algorithm RSA \
         *        -pkeyopt rsaKeygenBits:2048 \
         *        -pkeyopt rsaKeygenPubexp:65537 | \
         *      openssl pkcs8 -topk8 -nocrypt -outform der > rsa-2048-private-key.pk8
         * ```
         *
         * This will generate a 3072-bit RSA private key of the correct form:
         *
         * ```sh
         *    openssl genpkey -algorithm RSA \
         *        -pkeyopt rsaKeygenBits:3072 \
         *        -pkeyopt rsaKeygenPubexp:65537 | \
         *      openssl pkcs8 -topk8 -nocrypt -outform der > rsa-3072-private-key.pk8
         * ```
         *
         * Often, keys generated for use in OpenSSL-based software are stored in
         * the Base64 “PEM” format without the PKCS#8 wrapper. Such keys can be
         * converted to binary PKCS#8 form using the OpenSSL command line tool like
         * this:
         *
         * ```sh
         * openssl pkcs8 -topk8 -nocrypt -outform der \
         *     -in rsa-2048-private-key.pem > rsa-2048-private-key.pk8
         * ```
         *
         * Base64 (“PEM”) PKCS#8-encoded keys can be converted to the binary PKCS#8
         * form like this:
         *
         * ```sh
         * openssl pkcs8 -nocrypt -outform der \
         *     -in rsa-2048-private-key.pem > rsa-2048-private-key.pk8
         * ```
         *
         * See [Self.fromComponents] for more details on how the input is
         * validated.
         *
         * See [RFC 5958] and [RFC 3447 Appendix A.1.2] for more details of the
         * encoding of the key.
         *
         * [NIST SP-800-56B rev. 1]:
         *     http://nvlpubs.nist.gov/nistpubs/SpecialPublications/NIST.SP.800-56Br1.pdf
         *
         * [RFC 3447 Appendix A.1.2]:
         *     https://tools.ietf.org/html/rfc3447#appendix-A.1.2
         *
         * [RFC 5958]:
         *     https://tools.ietf.org/html/rfc5958
         */
        public fun fromPkcs8(pkcs8: List<UByte>): Result<KeyPair, KeyRejected> {
            val RSA_ENCRYPTION: List<UByte> = Base64.decode("BgkqhkiG9w0BAQEFAA==").map { it.toUByte() }
            val (der, _) =
                when (val tryResult = unwrapKey(Input.from(RSA_ENCRYPTION), Version.V1Only, Input.from(pkcs8))) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            return KeyPair.fromDer(der.asSliceLessSafe())
        }

        /**
         * Parses an RSA private key that is not inside a PKCS#8 wrapper.
         *
         * The private key must be encoded as a binary DER-encoded ASN.1
         * `RSAPrivateKey` as described in [RFC 3447 Appendix A.1.2]). In all other
         * respects, this is just like `fromPkcs8()`. See the documentation for
         * `fromPkcs8()` for more details.
         *
         * It is recommended to use `fromPkcs8()` (with a PKCS#8-encoded key)
         * instead.
         *
         * See [Self.fromComponents] for more details on how the input is
         * validated.
         *
         * [RFC 3447 Appendix A.1.2]:
         *     https://tools.ietf.org/html/rfc3447#appendix-A.1.2
         *
         * [NIST SP-800-56B rev. 1]:
         *     http://nvlpubs.nist.gov/nistpubs/SpecialPublications/NIST.SP.800-56Br1.pdf
         */
        public fun fromDer(input: List<UByte>): Result<KeyPair, KeyRejected> =
            Input.from(input).readAll(KeyRejected.invalidEncoding(), { input1 ->
                nested(input1, io.github.kotlinmania.ring.io.der.Tag.Sequence, KeyRejected.invalidEncoding(), { KeyPair.fromDerReader(it) })
            })

        public fun fromDerReader(input: Reader): Result<KeyPair, KeyRejected> {
            fun nonnegativeInteger(input1: Reader): Result<List<UByte>, KeyRejected> =
                io.github.kotlinmania.ring.io.der
                    .nonnegativeInteger(input1)
                    .map({ input2 -> input2.asSliceLessSafe() })
                    .mapErr({ param0 -> KeyRejected.invalidEncoding() })
            val version =
                when (val tryResult = smallNonnegativeInteger(input).mapErr({ param0 -> KeyRejected.invalidEncoding() })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            if (version != 0u.toUByte()) {
                return Result.Err<KeyPair, KeyRejected>(KeyRejected.versionNotSupported())
            }
            val n =
                when (val tryResult = nonnegativeInteger(input)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            val e =
                when (val tryResult = nonnegativeInteger(input)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            val d =
                when (val tryResult = nonnegativeInteger(input)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            val p =
                when (val tryResult = nonnegativeInteger(input)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            val q =
                when (val tryResult = nonnegativeInteger(input)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            val dP =
                when (val tryResult = nonnegativeInteger(input)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            val dQ =
                when (val tryResult = nonnegativeInteger(input)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            val qInv =
                when (val tryResult = nonnegativeInteger(input)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            val components = KeyPairComponents(publicKey = PublicKeyComponents(n = n, e = e), d = d, p = p, q = q, dP = dP, dQ = dQ, qInv = qInv)
            return KeyPair.fromComponents(components)
        }

        /**
         * Constructs an RSA private key from its big-endian-encoded components.
         *
         * Only two-prime (not multi-prime) keys are supported. The public modulus
         * (n) must be at least 2047 bits. The public modulus must be no larger
         * than 4096 bits. It is recommended that the public modulus be exactly
         * 2048 or 3072 bits. The public exponent must be at least 65537 and must
         * be no more than 33 bits long.
         *
         * The private key is validated according to [NIST SP-800-56B rev. 1]
         * section 6.4.1.4.3, crtPkv (Intended Exponent-Creation Method Unknown),
         * with the following exceptions:
         *
         * * Section 6.4.1.2.1, Step 1: Neither a target security level nor an
         *   expected modulus length is provided as a parameter, so checks
         *   regarding these expectations are not done.
         * * Section 6.4.1.2.1, Step 3: Since neither the public key nor the
         *   expected modulus length is provided as a parameter, the consistency
         *   check between these values and the private key's value of n isn't
         *   done.
         * * Section 6.4.1.2.1, Step 5: No primality tests are done, both for
         *   performance reasons and to avoid any side channels that such tests
         *   would provide.
         * * Section 6.4.1.2.1, Step 6, and 6.4.1.4.3, Step 7:
         *   * *ring* has a slightly looser lower bound for the values of `p`
         *     and `q` than what the NIST document specifies. This looser lower
         *     bound matches what most other crypto libraries do. The check might
         *     be tightened to meet NIST's requirements in the future. Similarly,
         *     the check that `p` and `q` are not too close together is skipped
         *     currently, but may be added in the future.
         *   * The validity of the mathematical relationship of `dP`, `dQ`, `e`
         *     and `n` is verified only during signing. Some size checks of `d`,
         *     `dP` and `dQ` are performed at construction, but some NIST checks
         *     are skipped because they would be expensive and/or they would leak
         *     information through side channels. If a preemptive check of the
         *     consistency of `dP`, `dQ`, `e` and `n` with each other is
         *     necessary, that can be done by signing any message with the key
         *     pair.
         *
         *   * `d` is not fully validated, neither at construction nor during
         *     signing. This is OK as far as *ring*'s usage of the key is
         *     concerned because *ring* never uses the value of `d` (*ring* always
         *     uses `p`, `q`, `dP` and `dQ` via the Chinese Remainder Theorem,
         *     instead). However, *ring*'s checks would not be sufficient for
         *     validating a key pair for use by some other system; that other
         *     system must check the value of `d` itself if `d` is to be used.
         */
        public fun fromComponents(components: KeyPairComponents<List<UByte>, List<UByte>>): Result<KeyPair, KeyRejected> {
            val components1 = KeyPairComponents(publicKey = PublicKeyComponents(n = components.publicKey.n, e = components.publicKey.e), d = components.d, p = components.p, q = components.q, dP = components.dP, dQ = components.dQ, qInv = components.qInv)
            return KeyPair.fromComponents(components1, features())
        }

        public fun fromComponents(structArg0: KeyPairComponents<List<UByte>, List<UByte>>, cpuFeatures: Features): Result<KeyPair, KeyRejected> {
            val publicKey = structArg0.publicKey
            val d = structArg0.d
            val p = structArg0.p
            val q = structArg0.q
            val dP = structArg0.dP
            val dQ = structArg0.dQ
            val qInv = structArg0.qInv
            val d1 = Input.from(d)
            val p1 = Input.from(p)
            val q1 = Input.from(q)
            val dP1 = Input.from(dP)
            val dQ1 = Input.from(dQ)
            val qInv1 = Input.from(qInv)
            // Note: Some steps are done out of order, but the NIST steps are worded
            // in such a way that it is clear that NIST intends for them to be done
            // in order. Note: Does this matter at all?
            // 6.4.1.4.3/6.4.1.2.1 - Step 1.
            // Step 1.a is omitted, as explained above.
            // Step 1.b is omitted per above. Instead, we check that the public
            // modulus is 2048 to `PRIVATE_KEY_PUBLIC_MODULUS_MAX_BITS` bits.
            // Note: The maximum limit of 4096 bits is primarily due to lack of
            // testing of larger key sizes; see, in particular,
            // https://www.mail-archive.com/openssl-dev@openssl.org/msg44586.html
            // and
            // https://www.mail-archive.com/openssl-dev@openssl.org/msg44759.html.
            // Also, this limit might help with memory management decisions later.
            // Step 1.c. We validate e >= 65537.
            val n = Input.from(publicKey.n)
            val e = Input.from(publicKey.e)
            val publicKey1 =
                when (val tryResult = PublicKey.fromModulusAndExponent(n, e, BitLength.fromBits(2048u.toUsize()), PRIVATE_KEY_PUBLIC_MODULUS_MAX_BITS, PublicExponent.C_65537, cpuFeatures)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            val nOne = publicKey1.inner().n().oneRR()
            val n1 = publicKey1.inner().n().value(cpuFeatures)
            // 6.4.1.4.3 says to skip 6.4.1.2.1 Step 2.
            // 6.4.1.4.3 Step 3.
            // Step 3.a is done below, out of order.
            // Step 3.b is unneeded since `nBits` is derived here from `n`.
            // 6.4.1.4.3 says to skip 6.4.1.2.1 Step 4. (We don't need to recover
            // the prime factors since they are already given.)
            // 6.4.1.4.3 - Step 5.
            // Steps 5.a and 5.b are omitted, as explained above.
            val nBits = publicKey1.inner().n().lenBits()
            val p2 =
                when (val tryResult = PrivatePrime.new<P>(p1, nBits, cpuFeatures)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            val q2 =
                when (val tryResult = PrivatePrime.new<Q>(q1, nBits, cpuFeatures)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            // Note: Step 5.i
            //
            // 3.b is unneeded since `nBits` is derived here from `n`.
            // 6.4.1.4.3 - Step 3.a (out of order).
            //
            // Verify that p * q == n. We restrict ourselves to modular
            // multiplication. We rely on the fact that we've verified
            // 0 < q < p < n. We check that q and p are close to sqrt(n) and then
            // assume that these preconditions are enough to let us assume that
            // checking p * q == 0 (mod n) is equivalent to checking p * q == n.
            val qModN =
                when (val tryResult = q2.modulus.toElem(n1).mapErr({ param0 -> KeyRejected.inconsistentComponents() })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            val pModN =
                when (val tryResult = p2.modulus.toElem(n1).mapErr({ param0 -> KeyRejected.inconsistentComponents() })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            val pModN1: Elem<N, R> = elemMul(nOne, pModN, n1)
            val pqModN: Elem<N, Unencoded> = elemMul(qModN, pModN1, n1)
            if (!pqModN.isZero()) {
                return Result.Err<KeyPair, KeyRejected>(KeyRejected.inconsistentComponents())
            }
            // 6.4.1.4.3/6.4.1.2.1 - Step 6.
            // Step 6.a, partial.
            //
            // First, validate `2 * * halfNBits<d`. Since 2**halfNBits has a bit
            // length of halfNBits + 1, this check gives us 2**halfNBits <= d,
            // and knowing d is odd makes the inequality strict.
            val d2 =
                when (val tryResult = OwnedModulusValue.fromBeBytes<D>(d1).mapErr({ KeyRejected.invalidComponent() })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            if (!(nBits.halfRoundedUp() < d2.lenBits())) {
                return Result.Err<KeyPair, KeyRejected>(KeyRejected.inconsistentComponents())
            }
            // Note: This check should be `d<LCM(p - 1, q - 1)`, but we don't have
            // a good way of calculating LCM, so it is omitted, as explained above.
            when (val tryResult = d2.verifyLessThan(n1).mapErr({ param0 -> KeyRejected.inconsistentComponents() })) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
            }
            // Step 6.b is omitted as explained above.
            val pm = p2.modulus.modulus(cpuFeatures)
            // 6.4.1.4.3 - Step 7.
            // Step 7.c.
            val qInv2 =
                when (val tryResult = Elem.fromBeBytesPadded(qInv1, pm).mapErr({ param0 -> KeyRejected.invalidComponent() })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            // Steps 7.d and 7.e are omitted per the documentation above, and
            // because we don't (in the long term) have a good way to do modulo
            // with an even modulus.
            // Step 7.f.
            val qInv3: Elem<P, R> = elemMul(p2.oneRR.asRef(), qInv2, pm)
            val qModP = elemReduced(pm.allocZero(), qModN, pm, q2.modulus.lenBits())
            val qModP1: Elem<P, Unencoded> = elemMul(p2.oneRR.asRef(), qModP, pm)
            when (val tryResult = verifyInversesConsttime(qInv3, qModP1, pm).mapErr({ param0 -> KeyRejected.inconsistentComponents() })) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
            }
            // This should never fail since `n` and `e` were validated above.
            val p3 =
                when (val tryResult = PrivateCrtPrime.new<P>(p2, dP1, cpuFeatures)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            val q3 =
                when (val tryResult = PrivateCrtPrime.new<Q>(q2, dQ1, cpuFeatures)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, KeyRejected>(tryResult.errValue())
                }
            return Result.Ok<KeyPair, KeyRejected>(KeyPair(p = p3, q = q3, qInv = qInv3, public = publicKey1))
        }
    }
}

public open class PrivatePrime<M> internal constructor(
    public var modulus: OwnedModulus<M>,
    oneRRCtorArg: One<M, RR>,
) {
    public var oneRR: One<M, RR> = oneRRCtorArg
        internal set

    public companion object {
        public operator fun <M> invoke(
            modulus: OwnedModulus<M>,
            oneRR: One<M, RR>,
        ): PrivatePrime<M> =
            PrivatePrime<M>(
                modulus = modulus,
                oneRRCtorArg = oneRR,
            )

        public fun <M> new(p: Input, nBits: BitLength<Usize>, cpuFeatures: Features): Result<PrivatePrime<M>, KeyRejected> {
            val p1 =
                when (val tryResult = OwnedModulusValue.fromBeBytes<M>(p)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<PrivatePrime<M>, KeyRejected>(tryResult.errValue())
                }
            // 5.c / 5.g:
            //
            // Note: First, stop if `p < (√2) * 2**((nBits/2) - 1)`.
            // Note: First, stop if `q < (√2) * 2**((nBits/2) - 1)`.
            //
            // Second, stop if `p> 2 * * (nBits / 2) - 1`.
            // Second, stop if `q> 2 * * (nBits / 2) - 1`.
            if (p1.lenBits() != nBits.halfRoundedUp()) {
                return Result.Err<PrivatePrime<M>, KeyRejected>(KeyRejected.inconsistentComponents())
            }
            if (p1.lenBits().asBits() % 512u != 0u.toUsize()) {
                return Result.Err<PrivatePrime<M>, KeyRejected>(KeyRejected.privateModulusLenNotMultipleOf512Bits())
            }
            // Note: Step 5.d: Verify GCD(p - 1, e) == 1.
            // Note: Step 5.h: Verify GCD(q - 1, e) == 1.
            // Steps 5.e and 5.f are omitted as explained above.
            val p2 = OwnedModulus.from(p1)
            val pm = p2.modulus(cpuFeatures)
            val oneRR = One.newRR(pm.allocZero(), pm)
            return Result.Ok<PrivatePrime<M>, KeyRejected>(PrivatePrime(modulus = p2, oneRR = oneRR))
        }
    }
}

public open class PrivateCrtPrime<M> internal constructor(
    public var modulus: OwnedModulus<M>,
    oneRRRCtorArg: One<M, Rrr>,
    public var exponent: PrivateExponent,
) {
    public var oneRRR: One<M, Rrr> = oneRRRCtorArg
        internal set

    public companion object {
        public operator fun <M> invoke(
            modulus: OwnedModulus<M>,
            oneRRR: One<M, Rrr>,
            exponent: PrivateExponent,
        ): PrivateCrtPrime<M> =
            PrivateCrtPrime<M>(
                modulus = modulus,
                oneRRRCtorArg = oneRRR,
                exponent = exponent,
            )

        /**
         * Constructs a `PrivateCrtPrime` from the private prime `p` and `dP` where
         * dP == d % (p - 1).
         */
        public fun <M> new(p: PrivatePrime<M>, dP: Input, cpuFeatures: Features): Result<PrivateCrtPrime<M>, KeyRejected> {
            val m = p.modulus.modulus(cpuFeatures)
            // [NIST SP-800-56B rev. 1] 6.4.1.4.3 - Steps 7.a & 7.b.
            val dP1 =
                when (val tryResult = PrivateExponent.fromBeBytesPadded(dP, m).mapErr({ param0 -> KeyRejected.inconsistentComponents() })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<PrivateCrtPrime<M>, KeyRejected>(tryResult.errValue())
                }
            // Note: Steps 7.d and 7.e are omitted. We don't check that
            // `dP == d %(p - 1)` because we don't (in the long term) have a good
            // way to do modulo with an even modulus. Instead we just check that
            // `1 <= dP<p - 1`. We'll check it, to some unknown extent, when we
            // do the private key operation, since we verify that the result of the
            // private key operation using the CRT parameters is consistent with `n`
            // and `e`. Note: Either prove that what we do is sufficient, or make
            // it so.
            val oneRRR = One.newRRR(p.oneRR, m)
            return Result.Ok<PrivateCrtPrime<M>, KeyRejected>(PrivateCrtPrime(modulus = p.modulus, oneRRR = oneRRR, exponent = dP1))
        }
    }
}

internal fun <M> elemExpConsttime(c: Elem<N, Unencoded>, p: PrivateCrtPrime<M>, otherPrimeLenBits: BitLength<Usize>, cpuFeatures: Features): Result<Elem<M, Unencoded>, Unspecified> {
    val m = p.modulus.modulus(cpuFeatures)
    return io.github.kotlinmania.ring.arithmetic.bigint
        .elemExpConsttime(m.allocZero(), c, p.oneRRR, p.exponent, m, otherPrimeLenBits)
        .mapErr({ erase<LimbSliceError>(it) })
}

// Type-level representations of the different moduli used in RSA signing, in
// addition to `N`. See `bigint`s modulue-level documentation.
public open class P(
    public val handle: Long = -1L,
) {
    public val ptr: Long get() = handle
}

public open class Q(
    public val handle: Long = -1L,
) {
    public val ptr: Long get() = handle
}

public open class D(
    public val handle: Long = -1L,
) {
    public val ptr: Long get() = handle
}

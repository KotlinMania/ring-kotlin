// port-lint: source ec/curve25519/ed25519/signing.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.signing

import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.debug.writeHexTuple
import io.github.kotlinmania.ring.digest.Context
import io.github.kotlinmania.ring.digest.SHA512
import io.github.kotlinmania.ring.digest.SHA512_OUTPUT_LEN
import io.github.kotlinmania.ring.digest.digest
import io.github.kotlinmania.ring.ec.curve25519.ed25519.ED25519_PUBLIC_KEY_LEN
import io.github.kotlinmania.ring.ec.curve25519.ed25519.eddsaDigest
import io.github.kotlinmania.ring.ec.curve25519.ops.ELEM_LEN
import io.github.kotlinmania.ring.ec.curve25519.ops.ExtPoint
import io.github.kotlinmania.ring.ec.curve25519.scalar.MaskedScalar
import io.github.kotlinmania.ring.ec.curve25519.scalar.SCALAR_LEN
import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.ring.error.keyrejected.KeyRejected
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.io.der.expectTagAndGetValue
import io.github.kotlinmania.ring.pkcs8.Document
import io.github.kotlinmania.ring.pkcs8.PublicKeyOptions
import io.github.kotlinmania.ring.pkcs8.Template
import io.github.kotlinmania.ring.pkcs8.Version
import io.github.kotlinmania.ring.pkcs8.unwrapKey
import io.github.kotlinmania.ring.pkcs8.wrapKey
import io.github.kotlinmania.ring.rand.SecureRandom
import io.github.kotlinmania.ring.rand.asMutBytesFromUByteArrayn
import io.github.kotlinmania.ring.rand.generate
import io.github.kotlinmania.ring.rand.randomlyConstructableZeroUByteArrayn
import io.github.kotlinmania.ring.signature.KeyPair
import io.github.kotlinmania.ring.signature.Signature
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.array.TryFromSliceError
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.fmt.DebugStruct
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.ops.range.Range
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.slice.splitAt
import io.github.kotlinmania.rustlang.core.slice.splitAtMut
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input
import kotlin.io.encoding.Base64

// EdDSA Signatures.

/**
 * An Ed25519 key pair, for signing.
 */
public open class Ed25519KeyPair(
    // RFC 8032 Section 5.1.6 calls this *s*.
    public var privateScalar: Scalar,
    // RFC 8032 Section 5.1.6 calls this *prefix*.
    public var privatePrefix: Prefix,
    // RFC 8032 Section 5.1.5 calls this *A*.
    internal var publicKey: PublicKey,
) : KeyPair<PublicKey> {
    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            DebugStruct(f, "Ed25519KeyPair").field("public_key", this.publicKey).finish()
            Result.Ok<Unit, Error>(Unit)
        }

    /**
     * Returns the signature of the message `msg`.
     */
    public open fun sign(msg: List<UByte>): Signature {
        val cpuFeatures = features()
        return Signature.new({ signatureBytes: UByteArray ->
            fun x25519ScMuladd(s: UByteArray, a: Scalar, b: Scalar, c: Scalar) = signExternX25519ScMuladd(s, a, b, c)
            val (signatureBytes1, _) = signatureBytes.chunksExactMut((signatureBytes.size + 1).toUsize()).intoRemainder().splitAtMut(ELEM_LEN + SCALAR_LEN)
            val (signatureR, signatureS) = signatureBytes1.splitAtMut(ELEM_LEN)
            val nonce =
                run {
                    val ctx = Context.new(SHA512)
                    ctx.update(this.privatePrefix.asList())
                    ctx.update(msg)
                    ctx.finish()
                }
            val nonce1 = Scalar.fromSha512DigestReduced(nonce)
            val r = ExtPoint.fromScalarmultBase(nonce1, cpuFeatures)
            run {
                val srcTmp0 = r.intoEncodedPoint(cpuFeatures)
                check(srcTmp0.size == signatureR.size) { "source slice length (${srcTmp0.size}) does not match destination slice length (${signatureR.size})" }
                for (idxTmp0 in srcTmp0.indices) signatureR[idxTmp0] = srcTmp0[idxTmp0]
            }
            val hramDigest = eddsaDigest(signatureR, this.publicKey.asRef(), msg)
            val hram = Scalar.fromSha512DigestReduced(hramDigest)
            run {
                run {
                    val subList0 =
                        run {
                            val slice = signatureS
                            check(slice.size == SCALAR_LEN.toIndex())
                            slice
                        }
                    val subSlice0 = subList0.toUByteArray()
                    try {
                        x25519ScMuladd(subSlice0, hram, this.privateScalar, nonce1)
                    } finally {
                        for (subIdx0 in subSlice0.indices) subList0[subIdx0] = subSlice0[subIdx0]
                    }
                }
            }
            SIGNATURE_LEN
        })
    }

    public override fun publicKey(): PublicKey = this.publicKey

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        /**
         * Generates a new key pair and returns the key pair serialized as a
         * PKCS#8 document.
         *
         * The PKCS#8 document will be a v2 `OneAsymmetricKey` with the public key,
         * as described in [RFC 5958 Section 2]; see [RFC 8410 Section 10.3] for an
         * example.
         *
         * [RFC 5958 Section 2]: https://tools.ietf.org/html/rfc5958#section-2
         * [RFC 8410 Section 10.3]: https://tools.ietf.org/html/rfc8410#section-10.3
         */
        public fun generatePkcs8(rng: SecureRandom): Result<Document, Unspecified> {
            val cpuFeatures = features()
            val seed: UByteArray =
                when (val tryResult = generate<UByteArray>(rng, { array -> array.asMutBytesFromUByteArrayn(SEED_LEN) }, { randomlyConstructableZeroUByteArrayn(SEED_LEN) })) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Document, Unspecified>(tryResult.errValue())
                }.expose()
            val keyPair = Ed25519KeyPair.fromSeed(seed, cpuFeatures)
            return Result.Ok<Document, Unspecified>(wrapKey(PKCS8_TEMPLATE, seed.asList(), keyPair.publicKey().asRef()))
        }

        /**
         * Constructs an Ed25519 key pair by parsing an unencrypted PKCS#8 v2
         * Ed25519 private key.
         *
         * `openssl genpkey - algorithm ED25519` generates PKCS# v1 keys, which
         * require the use of `Ed25519KeyPair.fromPkcs8MaybeUnchecked()`
         * instead of `Ed25519KeyPair.fromPkcs8()`.
         *
         * The input must be in PKCS#8 v2 format, and in particular it must contain
         * the public key in addition to the private key. `fromPkcs8()` will
         * verify that the public key and the private key are consistent with each
         * other.
         *
         * Some early implementations of PKCS#8 v2, including earlier versions of
         * *ring* and other implementations, wrapped the public key in the wrong
         * ASN.1 tags. Both that incorrect form and the standardized form are
         * accepted.
         *
         * If you need to parse PKCS#8 v1 files (without the public key) then use
         * `Ed25519KeyPair.fromPkcs8MaybeUnchecked()` instead.
         */
        public fun fromPkcs8(pkcs8: List<UByte>): Result<Ed25519KeyPair, KeyRejected> {
            val version = Version.V2Only(PublicKeyOptions(acceptLegacyEd25519PublicKeyTag = true))
            val (seed, publicKey) =
                when (val tryResult = unwrapPkcs8(version, Input.from(pkcs8))) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Ed25519KeyPair, KeyRejected>(tryResult.errValue())
                }
            return Ed25519KeyPair.fromSeedAndPublicKey(seed.asSliceLessSafe(), publicKey!!.asSliceLessSafe())
        }

        /**
         * Constructs an Ed25519 key pair by parsing an unencrypted PKCS#8 v1 or v2
         * Ed25519 private key.
         *
         * `openssl genpkey - algorithm ED25519` generates PKCS# v1 keys.
         *
         * It is recommended to use `Ed25519KeyPair.fromPkcs8()`, which accepts
         * only PKCS#8 v2 files that contain the public key.
         * `fromPkcs8MaybeUnchecked()` parses PKCS#2 files exactly like
         * `fromPkcs8()`. It also accepts v1 files. PKCS#8 v1 files do not contain
         * the public key, so when a v1 file is parsed the public key will be
         * computed from the private key, and there will be no consistency check
         * between the public key and the private key.
         *
         * Some early implementations of PKCS#8 v2, including earlier versions of
         * *ring* and other implementations, wrapped the public key in the wrong
         * ASN.1 tags. Both that incorrect form and the standardized form are
         * accepted.
         *
         * PKCS#8 v2 files are parsed exactly like `Ed25519KeyPair.fromPkcs8()`.
         */
        public fun fromPkcs8MaybeUnchecked(pkcs8: List<UByte>): Result<Ed25519KeyPair, KeyRejected> {
            val version = Version.V1OrV2(PublicKeyOptions(acceptLegacyEd25519PublicKeyTag = true))
            val (seed, publicKey) =
                when (val tryResult = unwrapPkcs8(version, Input.from(pkcs8))) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Ed25519KeyPair, KeyRejected>(tryResult.errValue())
                }
            return if (publicKey != null) {
                val publicKey1 = publicKey
                Ed25519KeyPair.fromSeedAndPublicKey(seed.asSliceLessSafe(), publicKey1.asSliceLessSafe())
            } else {
                Ed25519KeyPair.fromSeedUnchecked(seed.asSliceLessSafe())
            }
        }

        /**
         * Constructs an Ed25519 key pair from the private key seed `seed` and its
         * public key `publicKey`.
         *
         * It is recommended to use `Ed25519KeyPair.fromPkcs8()` instead.
         *
         * The private and public keys will be verified to be consistent with each
         * other. This helps avoid misuse of the key (e.g. accidentally swapping
         * the private key and public key, or using the wrong private key for the
         * public key). This also detects any corruption of the public or private
         * key.
         */
        public fun fromSeedAndPublicKey(seed: List<UByte>, publicKey: List<UByte>): Result<Ed25519KeyPair, KeyRejected> {
            val pair =
                when (val tryResult = Ed25519KeyPair.fromSeedUnchecked(seed)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Ed25519KeyPair, KeyRejected>(tryResult.errValue())
                }
            // This implicitly verifies that `publicKey` is the right length.
            // Note: This rejects ~18 keys when they are partially reduced, though
            // those keys are virtually impossible to find.
            if (publicKey != pair.publicKey.asRef()) {
                val err =
                    if (publicKey.size.toUsize() !=
                        pair.publicKey
                            .asRef()
                            .size
                            .toUsize()
                    ) {
                        KeyRejected.invalidEncoding()
                    } else {
                        KeyRejected.inconsistentComponents()
                    }
                return Result.Err<Ed25519KeyPair, KeyRejected>(err)
            }
            return Result.Ok<Ed25519KeyPair, KeyRejected>(pair)
        }

        /**
         * Constructs a Ed25519 key pair from the private key seed `seed`.
         *
         * It is recommended to use `Ed25519KeyPair.fromPkcs8()` instead. When
         * that is not practical, it is recommended to use
         * `Ed25519KeyPair.fromSeedAndPublicKey()` instead.
         *
         * Since the public key is not given, the public key will be computed from
         * the private key. It is not possible to detect misuse or corruption of
         * the private key since the public key isn't given as input.
         */
        public fun fromSeedUnchecked(seed: List<UByte>): Result<Ed25519KeyPair, KeyRejected> {
            val seed1 =
                when (
                    val tryResult =
                        run {
                            val slice = seed
                            if (slice.size == SEED_LEN.toIndex()) Result.Ok<UByteArray, TryFromSliceError>(slice.toUByteArray()) else Result.Err<UByteArray, TryFromSliceError>(TryFromSliceError(Unit))
                        }.mapErr({ KeyRejected.invalidEncoding() })
                ) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Ed25519KeyPair, KeyRejected>(tryResult.errValue())
                }
            return Result.Ok<Ed25519KeyPair, KeyRejected>(Ed25519KeyPair.fromSeed(seed1, features()))
        }

        public fun fromSeed(seed: Seed, cpuFeatures: Features): Ed25519KeyPair {
            val h = digest(SHA512, seed.toList())
            val (privateScalar, privatePrefix) = h.asRef().splitAt(SCALAR_LEN)
            val privateScalar1 =
                Scalar.from(
                    MaskedScalar.fromBytesMasked(
                        run {
                            val slice = privateScalar
                            check(slice.size == SCALAR_LEN.toIndex())
                            slice.toUByteArray()
                        },
                    ),
                )
            val a = ExtPoint.fromScalarmultBase(privateScalar1, cpuFeatures)
            return Ed25519KeyPair(
                privateScalar = privateScalar1,
                privatePrefix =
                    run {
                        val slice = privatePrefix
                        check(slice.size == PREFIX_LEN.toIndex())
                        slice.toUByteArray()
                    },
                publicKey = PublicKey(a.intoEncodedPoint(cpuFeatures)),
            )
        }
    }
}

public open class PublicKey(
    public var value: UByteArray,
) : AsRef<List<UByte>> {
    public var field0: UByteArray
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): PublicKey = PublicKey(value.copyOf())

    public override fun asRef(): List<UByte> = this.value.asList()

    public open fun fmt(f: StringBuilder): Result<Unit, Error> = writeHexTuple(f, "PublicKey", this)

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<PublicKey> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "PublicKey",
                    fields =
                        listOf(
                            FieldSpec("value", ((ED25519_PUBLIC_KEY_LEN).toLong() * (PrimitiveLayouts.U8).strideBytes), 1L),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    PublicKey(
                        (PrimitiveArrayLayouts.uByteArray(ED25519_PUBLIC_KEY_LEN.toIndex())).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uByteArray(ED25519_PUBLIC_KEY_LEN.toIndex())).writeNative(addr, value.value)
                },
            )

        public fun typeLayout(): StructTypeLayout<PublicKey> = TYPE_LAYOUT
    }
}

internal fun unwrapPkcs8(version: Version, input: Input): Result<Pair<Input, Input?>, KeyRejected> {
    val (privateKey, publicKey) =
        when (val tryResult = unwrapKey(PKCS8_TEMPLATE, version, input)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Pair<Input, Input?>, KeyRejected>(tryResult.errValue())
        }
    val privateKey1 =
        when (
            val tryResult =
                privateKey
                    .readAll(Unspecified(), { input1 ->
                        expectTagAndGetValue(input1, io.github.kotlinmania.ring.io.der.Tag.OctetString)
                    })
                    .mapErr({ param0 -> KeyRejected.invalidEncoding() })
        ) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Pair<Input, Input?>, KeyRejected>(tryResult.errValue())
        }
    return Result.Ok<Pair<Input, Input?>, KeyRejected>(Pair(privateKey1, publicKey))
}

public typealias Prefix = UByteArray

public val PREFIX_LEN: Usize = SHA512_OUTPUT_LEN - SCALAR_LEN

public val SIGNATURE_LEN: Usize = ELEM_LEN + SCALAR_LEN

public typealias Seed = UByteArray

public val SEED_LEN: Usize = 32u.toUsize()

public val PKCS8_TEMPLATE: Template = Template(bytes = Base64.decode("MFECAQEwBQYDK2VwBCIEIIEhAA==").map { it.toUByte() }, algIdRange = Range(start = 7u.toUsize(), end = 12u.toUsize()), curveIdIndex = 0u.toUsize(), privateKeyIndex = 0x10u.toUsize())

internal expect fun signExternX25519ScMuladd(s: UByteArray, a: Scalar, b: Scalar, c: Scalar)

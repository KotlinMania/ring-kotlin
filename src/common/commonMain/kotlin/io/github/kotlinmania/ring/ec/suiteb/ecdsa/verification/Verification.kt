// port-lint: source ec/suite_b/ecdsa/verification.rs
package io.github.kotlinmania.ring.ec.suiteb.ecdsa.verification

import io.github.kotlinmania.ring.arithmetic.montgomery.R
import io.github.kotlinmania.ring.arithmetic.montgomery.Unencoded
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.digest.Algorithm
import io.github.kotlinmania.ring.digest.SHA256
import io.github.kotlinmania.ring.digest.SHA384
import io.github.kotlinmania.ring.digest.digest
import io.github.kotlinmania.ring.ec.suiteb.ecdsa.digestscalar.digestScalar
import io.github.kotlinmania.ring.ec.suiteb.ops.Elem
import io.github.kotlinmania.ring.ec.suiteb.ops.Modulus
import io.github.kotlinmania.ring.ec.suiteb.ops.N
import io.github.kotlinmania.ring.ec.suiteb.ops.Point
import io.github.kotlinmania.ring.ec.suiteb.ops.PublicScalarOps
import io.github.kotlinmania.ring.ec.suiteb.ops.Q
import io.github.kotlinmania.ring.ec.suiteb.ops.Scalar
import io.github.kotlinmania.ring.ec.suiteb.ops.ScalarOps
import io.github.kotlinmania.ring.ec.suiteb.ops.elemLessThanVartime
import io.github.kotlinmania.ring.ec.suiteb.ops.elemProduct
import io.github.kotlinmania.ring.ec.suiteb.ops.elemUnencoded
import io.github.kotlinmania.ring.ec.suiteb.ops.elemsAreEqual
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.PUBLIC_SCALAR_OPS
import io.github.kotlinmania.ring.ec.suiteb.ops.pointX
import io.github.kotlinmania.ring.ec.suiteb.ops.scalarParseBigEndianVariable
import io.github.kotlinmania.ring.ec.suiteb.publickey.parseUncompressedPoint
import io.github.kotlinmania.ring.ec.suiteb.verifyJacobianPointIsOnTheCurve
import io.github.kotlinmania.ring.error.intounspecified.fromUnspecified
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.io.der.nested
import io.github.kotlinmania.ring.io.der.positiveInteger
import io.github.kotlinmania.ring.limb.AllowZero
import io.github.kotlinmania.ring.signature.VerificationAlgorithm
import io.github.kotlinmania.rustlang.core.Isize
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.fmt.Error
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toIsize
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input
import io.github.kotlinmania.untrusted.reader.Reader

// ECDSA Signatures using the P-256 and P-384 curves.

public fun interface EcdsaVerificationAlgorithmSplitRsCallback {
    public operator fun invoke(ops: ScalarOps, input: Reader): Result<Pair<Input, Input>, Unspecified>
}

public fun interface FnCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr, b: ConstPtr)
}

public fun interface FnCallback1 {
    public operator fun invoke(gScalar: Scalar<Unencoded>, pScalar: Scalar<Unencoded>, pXy: Pair<Elem<R>, Elem<R>>, cpu: Features): Point
}

/**
 * An ECDSA verification algorithm.
 */
public open class EcdsaVerificationAlgorithm(
    public var ops: PublicScalarOps,
    public var digestAlg: Algorithm,
    public var splitRs: EcdsaVerificationAlgorithmSplitRsCallback,
    public var id: AlgorithmID,
) : VerificationAlgorithm {
    public open fun fmt(f: StringBuilder): Result<Unit, Error> =
        run {
            f.append((this.id).toString())
            Result.Ok<Unit, Error>(Unit)
        }

    public override fun verify(publicKey: Input, msg: Input, signature: Input): Result<Unit, Unspecified> {
        val cpu = features()
        val e =
            run {
                // NSA Guide Step 2: "Use the selected hash function to compute H =
                // Hash(M)."
                val h = digest(this.digestAlg, msg.asSliceLessSafe())
                // NSA Guide Step 3: "Convert the bit string H to an integer e as
                // described in Appendix B.2."
                val n = this.ops.scalarOps.scalarModulus(cpu)
                digestScalar(n, h)
            }
        return this.verifyDigest(publicKey, e, signature)
    }

    /**
     * This is intentionally not public.
     */
    public open fun verifyDigest(publicKey: Input, e: Scalar<Unencoded>, signature: Input): Result<Unit, Unspecified> {
        fun sigREqualsX(q: Modulus<Q>, r: Elem<Unencoded>, x: Elem<R>, z2: Elem<R>): Boolean {
            val rJacobian: io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<Q, Unencoded> = q.elemProduct(z2, r)
            val x1 = q.elemUnencoded(x)
            return q.elemsAreEqual(rJacobian, x1).leak()
        }
        val cpu = features()
        // NSA Suite B Implementer's Guide to ECDSA Section 3.4.2.
        val publicKeyOps = this.ops.publicKeyOps
        val scalarOps = this.ops.scalarOps
        val q = publicKeyOps.common.elemModulus(cpu)
        val n = scalarOps.scalarModulus(cpu)
        // NSA Guide Prerequisites:
        //
        // Prior to accepting a verified digital signature as valid the
        // verifier shall have:
        //
        // 1. assurance of the signatory’s claimed identity,
        // 2. an authentic copy of the domain parameters, (q, FR, a, b, SEED,
        // G, n, h),
        // 3. assurance of the validity of the public key, and
        // 4. assurance that the claimed signatory actually possessed the
        // private key that was used to generate the digital signature at
        // the time that the signature was generated.
        //
        // Prerequisites #1 and #4 are outside the scope of what this function
        // can do. Prerequisite #2 is handled implicitly as the domain
        // parameters are hard-coded into the source. Prerequisite #3 is
        // handled by `parseUncompressedPoint`.
        val peerPubKey =
            when (val tryResult = parseUncompressedPoint(publicKeyOps, q, publicKey)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
        val (r, s) =
            when (
                val tryResult =
                    signature.readAll(Unspecified(), { input ->
                        (this.splitRs)(scalarOps, input)
                    })
            ) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
        // NSA Guide Step 1: "If r and s are not both integers in the interval
        // [1, n − 1], output INVALID."
        val r1 =
            when (val tryResult = scalarParseBigEndianVariable(n, AllowZero.No, r)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
        val s1 =
            when (val tryResult = scalarParseBigEndianVariable(n, AllowZero.No, s)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
        // NSA Guide Step 4: "Compute w = s**−1 mod n, using the routine in
        // Appendix B.1."
        val w = this.ops.scalarInvToMontVartime(s1, cpu)
        // NSA Guide Step 5: "Compute u1 = (e * w) mod n, and compute
        // u2 = (r * w) mod n."
        val u1: io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<N, Unencoded> = scalarOps.scalarProduct(e, w, cpu)
        val u2: io.github.kotlinmania.ring.ec.suiteb.ops.elem.Elem<N, Unencoded> = scalarOps.scalarProduct(r1, w, cpu)
        // NSA Guide Step 6: "Compute the elliptic curve point
        // R = (xR, yR) = u1*G + u2*Q, using EC scalar multiplication and EC
        // addition. If R is equal to the point at infinity, output INVALID."
        val product = (this.ops.twinMul)(u1, u2, peerPubKey, cpu)
        // Verify that the point we computed is on the curve; see
        // `verifyAffinePointIsOnTheCurveScaled` for details on why. It
        // would be more secure to do the check on the affine coordinates if we
        // were going to convert to affine form (again, see
        // `verifyAffinePointIsOnTheCurveScaled` for details on why).
        // But, we're going to avoid converting to affine for performance
        // reasons, so we do the verification using the Jacobian coordinates.
        val z2 =
            when (val tryResult = verifyJacobianPointIsOnTheCurve(q, product)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Unit, Unspecified>(tryResult.errValue())
            }
        // NSA Guide Step 7: "Compute v = xR mod n."
        // NSA Guide Step 8: "Compare v and r0. If v = r0, output VALID;
        // otherwise, output INVALID."
        //
        // Instead, we use Greg Maxwell's trick to avoid the inversion mod `q`
        // that would be necessary to compute the affine X coordinate.
        val x = q.pointX(product)
        val r2 = this.ops.scalarAsElem(r1)
        if (sigREqualsX(q, r2, x, z2)) {
            return Result.Ok<Unit, Unspecified>(Unit)
        }
        if (q.elemLessThanVartime(r2, this.ops.qMinusN)) {
            val n1 = Elem.from(this.ops.n())
            q.addAssign(r2, n1)
            if (sigREqualsX(q, r2, x, z2)) {
                return Result.Ok<Unit, Unspecified>(Unit)
            }
        }
        return Result.Err<Unit, Unspecified>(Unspecified())
    }

    override fun toString(): String = StringBuilder().also { this.fmt(it) }.toString()

    public companion object
}

public sealed class AlgorithmID {
    public data object EcdsaP256Sha256Asn1 : AlgorithmID()
    public data object EcdsaP256Sha256Fixed : AlgorithmID()
    public data object EcdsaP256Sha384Asn1 : AlgorithmID()
    public data object EcdsaP384Sha256Asn1 : AlgorithmID()
    public data object EcdsaP384Sha384Asn1 : AlgorithmID()
    public data object EcdsaP384Sha384Fixed : AlgorithmID()

    private fun kmDiscriminant(): Int =
        when (this) {
            EcdsaP256Sha256Asn1 -> 0
            EcdsaP256Sha256Fixed -> 1
            EcdsaP256Sha384Asn1 -> 2
            EcdsaP384Sha256Asn1 -> 3
            EcdsaP384Sha384Asn1 -> 4
            EcdsaP384Sha384Fixed -> 5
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
            EcdsaP256Sha256Asn1 -> "ECDSA_P256_SHA256_ASN1"
            EcdsaP256Sha256Fixed -> "ECDSA_P256_SHA256_FIXED"
            EcdsaP256Sha384Asn1 -> "ECDSA_P256_SHA384_ASN1"
            EcdsaP384Sha256Asn1 -> "ECDSA_P384_SHA256_ASN1"
            EcdsaP384Sha384Asn1 -> "ECDSA_P384_SHA384_ASN1"
            EcdsaP384Sha384Fixed -> "ECDSA_P384_SHA384_FIXED"
        }
}

internal fun splitRsFixed(ops: ScalarOps, input: Reader): Result<Pair<Input, Input>, Unspecified> {
    val scalarLen = ops.scalarBytesLen()
    val r =
        when (val tryResult = input.readBytes(scalarLen)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Pair<Input, Input>, Unspecified>(fromUnspecified(tryResult.errValue()))
        }
    val s =
        when (val tryResult = input.readBytes(scalarLen)) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<Pair<Input, Input>, Unspecified>(fromUnspecified(tryResult.errValue()))
        }
    return Result.Ok<Pair<Input, Input>, Unspecified>(Pair(r, s))
}

internal fun splitRsAsn1(ops: ScalarOps, input: Reader): Result<Pair<Input, Input>, Unspecified> {
    return nested(
        input,
        io.github.kotlinmania.ring.io.der.Tag.Sequence,
        Unspecified(),
        closure@{ input1: Reader ->
            val r =
                when (val tryResult = positiveInteger(input1)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return@closure Result.Err<Pair<Input, Input>, Unspecified>(tryResult.errValue())
                }.bigEndianWithoutLeadingZeroAsInput()
            val s =
                when (val tryResult = positiveInteger(input1)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return@closure Result.Err<Pair<Input, Input>, Unspecified>(tryResult.errValue())
                }.bigEndianWithoutLeadingZeroAsInput()
            Result.Ok<Pair<Input, Input>, Unspecified>(Pair(r, s))
        },
    )
}

/**
 * Verification of fixed-length (PKCS#11 style) ECDSA signatures using the
 * P-256 curve and SHA-256.
 *
 * See "`ECDSA_ * _FIXED` Details" in `ring.signature`s module-level
 * documentation for more details.
 */
public val ECDSA_P256_SHA256_FIXED: EcdsaVerificationAlgorithm = EcdsaVerificationAlgorithm(ops = PUBLIC_SCALAR_OPS, digestAlg = SHA256, splitRs = ::splitRsFixed, id = AlgorithmID.EcdsaP256Sha256Fixed)

/**
 * Verification of fixed-length (PKCS#11 style) ECDSA signatures using the
 * P-384 curve and SHA-384.
 *
 * See "`ECDSA_ * _FIXED` Details" in `ring.signature`s module-level
 * documentation for more details.
 */
public val ECDSA_P384_SHA384_FIXED: EcdsaVerificationAlgorithm = EcdsaVerificationAlgorithm(ops = io.github.kotlinmania.ring.ec.suiteb.ops.p384.PUBLIC_SCALAR_OPS, digestAlg = SHA384, splitRs = ::splitRsFixed, id = AlgorithmID.EcdsaP384Sha384Fixed)

/**
 * Verification of ASN.1 DER-encoded ECDSA signatures using the P-256 curve
 * and SHA-256.
 *
 * See "`ECDSA_ * _ASN1` Details" in `ring.signature`s module-level
 * documentation for more details.
 */
public val ECDSA_P256_SHA256_ASN1: EcdsaVerificationAlgorithm = EcdsaVerificationAlgorithm(ops = PUBLIC_SCALAR_OPS, digestAlg = SHA256, splitRs = ::splitRsAsn1, id = AlgorithmID.EcdsaP256Sha256Asn1)

/**
 * *Not recommended*. Verification of ASN.1 DER-encoded ECDSA signatures using
 * the P-256 curve and SHA-384.
 *
 * In most situations, P-256 should be used only with SHA-256 and P-384
 * should be used only with SHA-384. However, in some cases, particularly TLS
 * on the web, it is necessary to support P-256 with SHA-384 for compatibility
 * with widely-deployed implementations that do not follow these guidelines.
 *
 * See "`ECDSA_ * _ASN1` Details" in `ring.signature`s module-level
 * documentation for more details.
 */
public val ECDSA_P256_SHA384_ASN1: EcdsaVerificationAlgorithm = EcdsaVerificationAlgorithm(ops = PUBLIC_SCALAR_OPS, digestAlg = SHA384, splitRs = ::splitRsAsn1, id = AlgorithmID.EcdsaP256Sha384Asn1)

/**
 * *Not recommended*. Verification of ASN.1 DER-encoded ECDSA signatures using
 * the P-384 curve and SHA-256.
 *
 * In most situations, P-256 should be used only with SHA-256 and P-384
 * should be used only with SHA-384. However, in some cases, particularly TLS
 * on the web, it is necessary to support P-256 with SHA-384 for compatibility
 * with widely-deployed implementations that do not follow these guidelines.
 *
 * See "`ECDSA_ * _ASN1` Details" in `ring.signature`s module-level
 * documentation for more details.
 */
public val ECDSA_P384_SHA256_ASN1: EcdsaVerificationAlgorithm = EcdsaVerificationAlgorithm(ops = io.github.kotlinmania.ring.ec.suiteb.ops.p384.PUBLIC_SCALAR_OPS, digestAlg = SHA256, splitRs = ::splitRsAsn1, id = AlgorithmID.EcdsaP384Sha256Asn1)

/**
 * Verification of ASN.1 DER-encoded ECDSA signatures using the P-384 curve
 * and SHA-384.
 *
 * See "`ECDSA_ * _ASN1` Details" in `ring.signature`s module-level
 * documentation for more details.
 */
public val ECDSA_P384_SHA384_ASN1: EcdsaVerificationAlgorithm = EcdsaVerificationAlgorithm(ops = io.github.kotlinmania.ring.ec.suiteb.ops.p384.PUBLIC_SCALAR_OPS, digestAlg = SHA384, splitRs = ::splitRsAsn1, id = AlgorithmID.EcdsaP384Sha384Asn1)

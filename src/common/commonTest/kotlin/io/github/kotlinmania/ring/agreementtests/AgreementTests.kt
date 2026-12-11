// port-lint: tests tests/agreement_tests.rs
package io.github.kotlinmania.ring.agreementtests

import io.github.kotlinmania.ring.testFile
import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.ops.range.Range
import io.github.kotlinmania.rustlang.core.result.Result

internal fun x25519(privateKey: List<UByte>, publicKey: List<UByte>): Vec<UByte, Global> = x25519(privateKey, publicKey).unwrap()

internal fun h(s: String): Vec<UByte, Global> =
    run {
        val matchVal = test.fromHex(s)
        when (matchVal) { is Result.Ok<*, *> -> {
            val v = matchVal.okValue()
            v
        }; is Result.Err<*, *> -> {
            val msg = matchVal.errValue()
            error("$msg in $s")
        } }
    }

internal fun algFromCurveName(curveName: String): agreement.Algorithm =
    if (curveName == "P-256") {
        agreement.ECDH_P256
    } else if (curveName == "P-384") {
        agreement.ECDH_P384
    } else if (curveName == "X25519") {
        agreement.X25519
    } else {
        error("Unsupported curve: $curveName")
    }

public class AgreementTestsTests {
    @kotlin.test.Test
    public fun agreementTraits() {
        val rng = rand.SystemRandom.new()
        val privateKey = agreement.EphemeralPrivateKey.generate(agreement.ECDH_P256, rng).unwrap()
        test.compileTimeAssertSend<agreement.EphemeralPrivateKey>()
        test.compileTimeAssertSync<agreement.EphemeralPrivateKey>()
        check(RustAllocString.from("$privateKey") == "EphemeralPrivateKey { algorithm: Algorithm { curve: P256 } }")
        privateKey.computePublicKey().unwrap()
        test.compileTimeAssertClone<agreement.PublicKey>()
        test.compileTimeAssertSend<agreement.PublicKey>()
        test.compileTimeAssertSync<agreement.PublicKey>()
        // Verify `PublicKey` implements `Debug`.
        //
        // Note: Test the actual output.
        test.compileTimeAssertClone<agreement.UnparsedPublicKey<List<UByte>>>()
        test.compileTimeAssertCopy<agreement.UnparsedPublicKey<List<UByte>>>()
        test.compileTimeAssertSync<agreement.UnparsedPublicKey<List<UByte>>>()
        test.compileTimeAssertClone<agreement.UnparsedPublicKey<Vec<UByte, Global>>>()
        test.compileTimeAssertSync<agreement.UnparsedPublicKey<Vec<UByte, Global>>>()
        val unparsedPublicKey = agreement.UnparsedPublicKey.new(agreement.X25519, listOf(0x01, 0x02, 0x03))
        check(RustAllocString.from("$unparsedPublicKey") == "UnparsedPublicKey { algorithm: Algorithm { curve: Curve25519 }, bytes: \"010203\" }")
        // Test `AsRef<[UByte]>`
        check(unparsedPublicKey.asRef() == listOf(0x01, 0x02, 0x03))
    }

    @kotlin.test.Test
    public fun agreementAgreeEphemeral() {
        val rng = rand.SystemRandom.new()
        test.run(testFile("agreement_tests.txt"), closure1@{ section, testCase ->
            check(section == "")
            val curveName = testCase.consumeString("Curve")
            val alg = algFromCurveName(curveName)
            val peerPublic = agreement.UnparsedPublicKey.new(alg, testCase.consumeBytes("PeerQ"))
            when (testCase.consumeOptionalString("Error")) {
                null -> {
                    val myPrivate = testCase.consumeBytes("D")
                    val myPrivate1 = run {
                        val rng1 = test.rand.FixedSliceRandom(bytes = myPrivate)
                        when (val tryResult = agreement.EphemeralPrivateKey.generate(alg, rng1)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return@closure1 Result.Err(tryResult.errValue()) }
                    }
                    val myPublic = testCase.consumeBytes("MyQ")
                    val output = testCase.consumeBytes("Output")
                    check(myPrivate1.algorithm() == alg)
                    val computedPublic = myPrivate1.computePublicKey().unwrap()
                    check(computedPublic.asRef() == myPublic)
                    check(myPrivate1.algorithm() == alg)
                    val result =
                        agreement.agreeEphemeral(myPrivate1, peerPublic, { keyMaterial ->
                            check(keyMaterial == output)
                        })
                    check((result).rustEquals(Result.Ok<Unit, Any?>(Unit)))
                }
                else -> {
                    fun kdfNotCalled(arg0: List<UByte>): Result<Unit, Unit> {
                        error("The KDF was called during ECDH when the peer's public key is invalid.")
                    }
                    val dummyPrivateKey = when (val tryResult = agreement.EphemeralPrivateKey.generate(alg, rng)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return@closure1 Result.Err(tryResult.errValue()) }
                    check(agreement.agreeEphemeral(dummyPrivateKey, peerPublic, ::kdfNotCalled).isErr())
                }
            }
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    @kotlin.test.Test
    public fun testAgreementEcdhX25519RfcIterated() {
        fun expectIteratedX25519(expectedResult: String, range: Range<Int>, k: Vec<UByte, Global>, u: Vec<UByte, Global>) {
            var k1 = k
            for (unused in range) {
                val newK = x25519(k1.asSlice(), u.asSlice())
                u.cloneFrom(k1)
                k1 = newK
            }
            check(h(expectedResult) == k1)
        }
        val k = h("0900000000000000000000000000000000000000000000000000000000000000")
        val u = k.clone()
        expectIteratedX25519("422c8e7a6227d7bca1350b3e2bb7279f7897b87bb6854b783c60e80311ae3079", Range(start = 0, end = 1), k, u)
        expectIteratedX25519("684cf59ba83309552800ef566f2f4d3c1c3887c49360e3875f2eb94d99532c51", Range(start = 1, end = 1000), k, u)
        // The spec gives a test vector for 1,000,000 iterations but it takes
        // too long to do 1,000,000 iterations by default right now. This
        // 10,000 iteration vector is self-computed.
        expectIteratedX25519("2c125a20f639d504a7703d2e223c79a79de48c4ee8c23379aa19a62ecd211815", Range(start = 1000, end = 10000), k, u)
        if (false) {
            expectIteratedX25519("7c3911e0ab2586fd864497297e575e6f3bc601c0883c30df5f4dd2d24f665424", Range(start = 10000, end = 1000000), k, u)
        }
    }
}

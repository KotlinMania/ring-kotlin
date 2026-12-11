// port-lint: tests tests/ed25519_tests.rs
package io.github.kotlinmania.ring.ed25519tests

import io.github.kotlinmania.ring.signature.Ed25519KeyPair
import io.github.kotlinmania.ring.testFile
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.error.Error
import io.github.kotlinmania.rustlang.core.mem.get
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
import kotlin.io.encoding.Base64

internal fun testSignatureVerification(publicKey: List<UByte>, msg: List<UByte>, sig: List<UByte>, expectedResult: Result<Unit, Unspecified>) {
    check((expectedResult).rustEquals(signature.UnparsedPublicKey.new(signature.ED25519, publicKey).verify(msg, sig)))
}

public sealed class FromPkcs8Variant {
    public data object Checked : FromPkcs8Variant()
    public data object MaybeUnchecked : FromPkcs8Variant()

    private fun kmDiscriminant(): Int =
        when (this) {
            Checked -> 0
            MaybeUnchecked -> 1
        }

    public fun toByte(): Byte = kmDiscriminant().toByte()

    public fun toUByte(): UByte = kmDiscriminant().toUByte()

    public fun toShort(): Short = kmDiscriminant().toShort()

    public fun toUShort(): UShort = kmDiscriminant().toUShort()

    public fun toInt(): Int = kmDiscriminant()

    public fun toUInt(): UInt = kmDiscriminant().toUInt()

    public fun toLong(): Long = kmDiscriminant().toLong()

    public fun toULong(): ULong = kmDiscriminant().toULong()
}

internal fun testEd25519FromPkcs8(variant: FromPkcs8Variant, f: (List<UByte>) -> Result<Ed25519KeyPair, KeyRejected>) {
    // Just test that we can parse the input.
    test.run(testFile("ed25519_from_pkcs8_tests.txt"), { section, testCase ->
        check(section == "")
        val input = testCase.consumeBytes("Input")
        val expectedError = run {
            val expectedChecked = testCase.consumeString("Result-Checked")
            val expectedMaybeUnchecked = testCase.consumeString("Result-Maybe-Unchecked")
            val expectedResult =
                when (variant) {
                    FromPkcs8Variant.Checked -> expectedChecked
                    FromPkcs8Variant.MaybeUnchecked -> expectedMaybeUnchecked
                }
            if (expectedResult == "OK") {
                null
            } else {
                expectedResult
            }
        }
        val expectedPublic = run {
            val expectedIfNoError = testCase.consumeOptionalBytes("Public")
            if (expectedError == null) {
                expectedIfNoError.unwrap()
            } else {
                null
            }
        }
        run {
            val matchVal = f(input)
            when (matchVal) { is Result.Ok<*, *> -> {
                val keypair = matchVal.okValue()
                check(expectedError == null)
                check(expectedPublic.asDeref() == keypair.publicKey().asRef())
            }; is Result.Err<*, *> -> {
                val actualError = matchVal.errValue()
                check(expectedError == RustAllocString.from("$actualError"))
                check(expectedPublic == null)
            } }
        }
        Result.Ok<Unit, Any?>(Unit)
    })
}

public class Ed25519TestsTests {
    /**
     * Test vectors from BoringSSL.
     */
    @kotlin.test.Test
    public fun testSignatureEd25519() {
        test.run(testFile("ed25519_tests.txt"), { section, testCase ->
            check(section == "")
            val seed = testCase.consumeBytes("SEED")
            check(32 == seed.len())
            val publicKey = testCase.consumeBytes("PUB")
            check(32 == publicKey.len())
            val msg = testCase.consumeBytes("MESSAGE")
            val expectedSig = testCase.consumeBytes("SIG")
            run {
                val keyPair = Ed25519KeyPair.fromSeedAndPublicKey(seed, publicKey).unwrap()
                val actualSig = keyPair.sign(msg)
                check(expectedSig == actualSig.asRef())
            }
            val rng = test.rand.FixedSliceRandom(bytes = seed)
            val pkcs8 = Ed25519KeyPair.generatePkcs8(rng).unwrap()
            val keyPair1 = Ed25519KeyPair.fromPkcs8(pkcs8.asRef()).unwrap()
            check(publicKey == keyPair1.publicKey().asRef())
            val actualSig1 = keyPair1.sign(msg)
            check(expectedSig == actualSig1.asRef())
            testSignatureVerification(publicKey, msg, expectedSig, Result.Ok<Unit, Any?>(Unit))
            var tamperedSig = expectedSig
            tamperedSig[0] = tamperedSig[0] xor 1
            testSignatureVerification(publicKey, msg, tamperedSig, Result.Err(Error.Unspecified))
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    /**
     * Test vectors from BoringSSL.
     */
    @kotlin.test.Test
    public fun testSignatureEd25519Verify() {
        test.run(testFile("ed25519_verify_tests.txt"), { section, testCase ->
            check(section == "")
            val publicKey = testCase.consumeBytes("PUB")
            val msg = testCase.consumeBytes("MESSAGE")
            val sig = testCase.consumeBytes("SIG")
            val expectedResult =
                when (val matchVal = testCase.consumeString("Result")) {
                    "P" -> Result.Ok<Unit, Any?>(Unit)
                    "F" -> Result.Err(Error.Unspecified)
                    else -> {
                        val s = matchVal
                        error("$s is not a valid result")
                    }
                }
            testSignatureVerification(publicKey, msg, sig, expectedResult)
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    @kotlin.test.Test
    public fun testEd25519FromSeedAndPublicKeyMisuse() {
        val PRIVATE_KEY: List<UByte> = Base64.decode("nWGxne/9WmC6hEr0kuwsxERJxWl7MmkZcDusAxyuf2A=").map { it.toUByte() }
        val PUBLIC_KEY: List<UByte> = Base64.decode("11qYAYKxCrfVS/7TyWQHOg7hcvPapiMlrwIaaPcHURo=").map { it.toUByte() }
        check(Ed25519KeyPair.fromSeedAndPublicKey(PRIVATE_KEY, PUBLIC_KEY).isOk())
        // Truncated private key.
        check(Ed25519KeyPair.fromSeedAndPublicKey(((PRIVATE_KEY).subList(0, 31)), PUBLIC_KEY).isErr())
        // Truncated public key.
        check(Ed25519KeyPair.fromSeedAndPublicKey(PRIVATE_KEY, ((PUBLIC_KEY).subList(0, 31))).isErr())
        // Swapped public and private key.
        check(Ed25519KeyPair.fromSeedAndPublicKey(PUBLIC_KEY, PRIVATE_KEY).isErr())
    }

    @kotlin.test.Test
    public fun testEd25519FromPkcs8Unchecked() {
        testEd25519FromPkcs8(FromPkcs8Variant.MaybeUnchecked, Ed25519KeyPair::fromPkcs8MaybeUnchecked)
    }

    @kotlin.test.Test
    public fun testEd25519FromPkcs8() {
        testEd25519FromPkcs8(FromPkcs8Variant.Checked, Ed25519KeyPair::fromPkcs8)
    }

    @kotlin.test.Test
    public fun ed25519TestGeneratePkcs8() {
        val rng = rand.SystemRandom.new()
        val generated = Ed25519KeyPair.generatePkcs8(rng).unwrap()
        val generated1 = generated.asRef()
        Ed25519KeyPair.fromPkcs8(generated1).unwrap()
        // Regression test: Verify we're generating the correct encoding, as
        // `Ed25519KeyPair.fromPkcs8` also accepts our old wrong encoding.
        check(generated1.len() == 19 + 32 + 32)
        check(generated1[0 until 2] == listOf(0x30, 0x51))
    }

    @kotlin.test.Test
    public fun ed25519TestPublicKeyCoverage() {
        val PRIVATE_KEY: List<UByte> = Base64.decode("MFECAQEwBQYDK2VwBCIEIK3BpJ7oyV0+ISBYqk1FhL7ddzXR7+nKfGOiBQ658apJgSEAWAnp/vbc7Fjw8uOw1n6YgKEZV+CDrOhYNcO2yPuva30=").map { it.toUByte() }
        val PUBLIC_KEY: List<UByte> = Base64.decode("WAnp/vbc7Fjw8uOw1n6YgKEZV+CDrOhYNcO2yPuva30=").map { it.toUByte() }
        val PUBLIC_KEY_DEBUG: String = "PublicKey(\"5809e9fef6dcec58f0f2e3b0d67e9880a11957e083ace85835c3b6c8fbaf6b7d\")"
        val keyPair = Ed25519KeyPair.fromPkcs8(PRIVATE_KEY).unwrap()
        // Test `AsRef<[UByte]>`
        check(keyPair.publicKey().asRef() == PUBLIC_KEY)
        // Test `Clone`.
        run<PublicKey> { keyPair.publicKey().clone() }
        // Test `Copy`.
        run<PublicKey> { keyPair.publicKey() }
        // Test `Debug`.
        check(PUBLIC_KEY_DEBUG == RustAllocString.from("${keyPair.publicKey()}"))
        check(RustAllocString.from("Ed25519KeyPair { public_key: ${keyPair.publicKey()} }") == RustAllocString.from("$keyPair"))
    }
}

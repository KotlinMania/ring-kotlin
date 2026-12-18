// port-lint: tests tests/hkdf_tests.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.tests.hkdftests

import io.github.kotlinmania.ring.digest.Algorithm
import io.github.kotlinmania.ring.digest.SHA256
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.hkdf.HKDF_SHA256
import io.github.kotlinmania.ring.hkdf.HKDF_SHA384
import io.github.kotlinmania.ring.hkdf.HKDF_SHA512
import io.github.kotlinmania.ring.hkdf.KeyType
import io.github.kotlinmania.ring.hkdf.Okm
import io.github.kotlinmania.ring.hkdf.Salt
import io.github.kotlinmania.ring.testutil.File
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.toUsize

/**
 * Generic newtype wrapper that lets us implement traits for externally-defined
 * types.
 */
public open class My<T>(
    public var value: T,
) : KeyType {
    public var field0: T
        get() = value
        set(v) {
            value = v
        }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is My<*>) return false
        if (this.value != other.value) return false
        return true
    }

    override fun hashCode(): Int = this.value.hashCode()

    override fun toString(): String = "My($value)"

    public override fun len(): Usize =
        (
            (
                @Suppress("UNCHECKED_CAST")
                (
                    this as My<Usize>
                )
            )
        ).value

    public companion object
}

public fun fromMyVecUByte(okm: Okm<My<Usize>>): My<Vec<UByte, Global>> {
    val r = Vec.fromElem(0u.toUByte(), okm.len().value, PrimitiveLayouts.U8)
    okm
        .fill(
            run {
                val lentVec = r
                object : AbstractMutableList<UByte>() {
                    override val size: Int get() = lentVec.len().toIndex()
                    override fun get(index: Int): UByte = lentVec.get(index.toUsize())
                    override fun set(index: Int, element: UByte): UByte = lentVec.set(index.toUsize(), element)
                    override fun add(index: Int, element: UByte): Unit = throw UnsupportedOperationException("a slice has a fixed length")
                    override fun removeAt(index: Int): UByte = throw UnsupportedOperationException("a slice has a fixed length")
                }
            },
        ).unwrap()
    return My(r)
}

public class HkdfTestsTests {
    @kotlin.test.Test
    public fun hkdfTests() {
        run(
            File(fileName = "hkdf_tests.txt", contents = "# Test Cases from RFC 5869. Note that the parameter L is implied by the length\n# of |OKM| and so it was omitted.\n\n# A.1. Test Case 1 = Basic test case with SHA-256\nHash = SHA256\nIKM = 0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b\nsalt = 000102030405060708090a0b0c\ninfo = f0f1f2f3f4f5f6f7f8f9\nPRK = 077709362c2e32df0ddc3f0dc47bba6390b6c73bb50f9c3122ec844ad7c2b3e5\nOKM = 3cb25f25faacd57a90434f64d0362f2a2d2d0a90cf1a5a4c5db02d56ecc4c5bf34007208d5b887185865\n\n# A.2. Test Case 2 = Test with SHA-256 and longer inputs/outputs\nHash = SHA256\nIKM = 000102030405060708090a0b0c0d0e0f101112131415161718191a1b1c1d1e1f202122232425262728292a2b2c2d2e2f303132333435363738393a3b3c3d3e3f404142434445464748494a4b4c4d4e4f\nsalt = 606162636465666768696a6b6c6d6e6f707172737475767778797a7b7c7d7e7f808182838485868788898a8b8c8d8e8f909192939495969798999a9b9c9d9e9fa0a1a2a3a4a5a6a7a8a9aaabacadaeaf\ninfo = b0b1b2b3b4b5b6b7b8b9babbbcbdbebfc0c1c2c3c4c5c6c7c8c9cacbcccdcecfd0d1d2d3d4d5d6d7d8d9dadbdcdddedfe0e1e2e3e4e5e6e7e8e9eaebecedeeeff0f1f2f3f4f5f6f7f8f9fafbfcfdfeff\nPRK = 06a6b88c5853361a06104c9ceb35b45cef760014904671014a193f40c15fc244\nOKM = b11e398dc80327a1c8e7f78c596a49344f012eda2d4efad8a050cc4c19afa97c59045a99cac7827271cb41c65e590e09da3275600c2f09b8367793a9aca3db71cc30c58179ec3e87c14c01d5c1f3434f1d87\n\n# A.3. Test Case 3 = Test with SHA-256 and zero-length salt/info\nHash = SHA256\nIKM = 0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b\nsalt = \"\"\ninfo = \"\"\nPRK = 19ef24a32c717b167f33a91d6f648bdf96596776afdb6377ac434c1c293ccb04\nOKM = 8da4e775a563c18f715f802a063c5a31b8a11f5c5ee1879ec3454e5f3c738d2d9d201395faa4b61a96c8\n\n# Variants of the above tests.\n\n# Variant of A.1. with zero-length output\nHash = SHA256\nIKM = 0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b\nsalt = 000102030405060708090a0b0c\ninfo = f0f1f2f3f4f5f6f7f8f9\nPRK = 077709362c2e32df0ddc3f0dc47bba6390b6c73bb50f9c3122ec844ad7c2b3e5\nOKM = \"\"\n\n# Variant of A.1. with hash-length output\nHash = SHA256\nIKM = 0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b\nsalt = 000102030405060708090a0b0c\ninfo = f0f1f2f3f4f5f6f7f8f9\nPRK = 077709362c2e32df0ddc3f0dc47bba6390b6c73bb50f9c3122ec844ad7c2b3e5\nOKM = 3cb25f25faacd57a90434f64d0362f2a2d2d0a90cf1a5a4c5db02d56ecc4c5bf\n"),
            closure1@{ section: String, testCase: TestCase ->
                check(section == "")
                val alg =
                    run {
                        val digestAlg =
                            when (val tryResult = (testCase.consumeDigestAlg("Hash")?.let { Result.Ok<Algorithm, Unspecified>(it) } ?: Result.Err<Algorithm, Unspecified>(Unspecified()))) {
                                is Result.Ok<*, *> -> tryResult.okValue()
                                is Result.Err<*, *> -> return@closure1 Result.Err<Unit, Unspecified>(tryResult.errValue())
                            }
                        if (digestAlg == SHA256) {
                            HKDF_SHA256
                        } else {
                            error("unsupported algorithm: $digestAlg")
                        }
                    }
                val secret = testCase.consumeBytes("IKM")
                val salt = testCase.consumeBytes("salt")
                val info = testCase.consumeBytes("info")
                testCase.consumeBytes("PRK")
                val expectedOut = testCase.consumeBytes("OKM")
                val salt1 = Salt.new(alg, salt.asSlice())
                val tupleStructVal =
                    fromMyVecUByte(
                        salt1
                            .extract(secret.asSlice())
                            .expand(listOf(info.asSlice()), My(expectedOut.len()))
                            .unwrap(),
                    )
                val out = tupleStructVal.value
                check(out == expectedOut)
                Result.Ok<Unit, Unspecified>(Unit)
            },
        )
    }

    @kotlin.test.Test
    public fun hkdfOutputLenTests() {
        for (alg in listOf(HKDF_SHA256, HKDF_SHA384, HKDF_SHA512)) {
            val MAX_BLOCKS: Usize = 255u.toUsize()
            val salt = Salt.new(alg, listOf())
            val prk = salt.extract(listOf())
            // Note: enforce minimum length.
            run {
                // Test zero length.
                val okm = prk.expand(listOf("info".encodeToByteArray().map { it.toUByte() }), My(0u.toUsize())).unwrap()
                val result: My<Vec<UByte, Global>> = fromMyVecUByte(okm)
                check(result.value.asSlice() == emptyList<UByte>())
            }
            val maxOutLen = MAX_BLOCKS * alg.hmacAlgorithm().digestAlgorithm().outputLen()
            run {
                // Test maximum length output succeeds.
                val okm1 = prk.expand(listOf("info".encodeToByteArray().map { it.toUByte() }), My(maxOutLen)).unwrap()
                val result1: My<Vec<UByte, Global>> = fromMyVecUByte(okm1)
                check(result1.value.len() == maxOutLen)
            }
            run {
                // Test too-large output fails.
                check(prk.expand(listOf("info".encodeToByteArray().map { it.toUByte() }), My(maxOutLen + 1u)).isErr())
            }
            run {
                // Test length mismatch (smaller).
                val okm2 = prk.expand(listOf("info".encodeToByteArray().map { it.toUByte() }), My(2u.toUsize())).unwrap()
                val buf = UByteArray(1) { 0u.toUByte() }
                check((okm2.fill(buf.chunksExactMut((buf.size + 1).toUsize()).intoRemainder())).rustEquals(Result.Err<Unit, Unspecified>(Unspecified())))
            }
            run {
                // Test length mismatch (larger).
                val okm3 = prk.expand(listOf("info".encodeToByteArray().map { it.toUByte() }), My(2u.toUsize())).unwrap()
                val buf1 = UByteArray(3) { 0u.toUByte() }
                check((okm3.fill(buf1.chunksExactMut((buf1.size + 1).toUsize()).intoRemainder())).rustEquals(Result.Err<Unit, Unspecified>(Unspecified())))
            }
            run {
                // Control for above two tests.
                val okm4 = prk.expand(listOf("info".encodeToByteArray().map { it.toUByte() }), My(2u.toUsize())).unwrap()
                val buf2 = UByteArray(2) { 0u.toUByte() }
                check((okm4.fill(buf2.chunksExactMut((buf2.size + 1).toUsize()).intoRemainder())).rustEquals(Result.Ok<Unit, Unspecified>(Unit)))
            }
        }
    }
}

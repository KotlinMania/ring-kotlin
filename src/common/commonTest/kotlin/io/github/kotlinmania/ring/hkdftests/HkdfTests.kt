// port-lint: tests tests/hkdf_tests.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.hkdftests

import io.github.kotlinmania.ring.testFile
import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.error.Error
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

/**
 * Generic newtype wrapper that lets us implement traits for externally-defined
 * types.
 */
public open class My<T>(
    public var value: T,
) {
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

    override fun toString(): String = "My(value=$value)"

    public companion object
}

public fun My<Int>.len(): Int = this.value

public fun fromMyVecUByte(okm: hkdf.Okm<My<Int>>): My<Vec<UByte, Global>> {
    val r = Vec.fromElem(0u.toUByte(), (okm.len().first).toInt(), PrimitiveLayouts.U8)
    okm.fill(r).unwrap()
    return My(r)
}

public class HkdfTestsTests {
    @kotlin.test.Test
    public fun hkdfTests() {
        test.run(testFile("hkdf_tests.txt"), closure1@{ section, testCase ->
            check(section == "")
            val alg = run {
                val digestAlg = when (val tryResult = testCase.consumeDigestAlg("Hash").okOr(Error.Unspecified)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return@closure1 Result.Err(tryResult.errValue()) }
                if (digestAlg == digest.SHA256) {
                    hkdf.HKDF_SHA256
                } else {
                    error("unsupported algorithm: $digestAlg")
                }
            }
            val secret = testCase.consumeBytes("IKM")
            val salt = testCase.consumeBytes("salt")
            val info = testCase.consumeBytes("info")
            testCase.consumeBytes("PRK")
            val expectedOut = testCase.consumeBytes("OKM")
            val salt1 = hkdf.Salt.new(alg, salt)
            val tupleStructVal = salt1
                .extract(secret)
                .expand(listOf(info), My(expectedOut.len()))
                .unwrap()
                .into()
            val out = tupleStructVal.value
            check(out == expectedOut)
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    @kotlin.test.Test
    public fun hkdfOutputLenTests() {
        for (alg in listOf(hkdf.HKDF_SHA256, hkdf.HKDF_SHA384, hkdf.HKDF_SHA512)) {
            val MAX_BLOCKS: Int = 255
            val salt = hkdf.Salt.new(alg, listOf())
            val prk = salt.extract(listOf())
            // Note: enforce minimum length.
            run {
                // Test zero length.
                val okm = prk.expand(listOf("info".encodeToByteArray()), My(0)).unwrap()
                val result: My<Vec<UByte, Global>> = okm.into()
                check(result.value.asSlice() == emptyList<UByte>())
            }
            val maxOutLen = MAX_BLOCKS * alg.hmacAlgorithm().digestAlgorithm().outputLen()
            run {
                // Test maximum length output succeeds.
                val okm1 = prk.expand(listOf("info".encodeToByteArray()), My(maxOutLen)).unwrap()
                val result1: My<Vec<UByte, Global>> = okm1.into()
                check(result1.value.len() == maxOutLen)
            }
            run {
                // Test too-large output fails.
                check(prk.expand(listOf("info".encodeToByteArray()), My(maxOutLen + 1)).isErr())
            }
            run {
                // Test length mismatch (smaller).
                val okm2 = prk.expand(listOf("info".encodeToByteArray()), My(2)).unwrap()
                val buf = UByteArray(1) { 0u.toUByte() }
                check((okm2.fill(buf)).rustEquals(Result.Err(Error.Unspecified)))
            }
            run {
                // Test length mismatch (larger).
                val okm3 = prk.expand(listOf("info".encodeToByteArray()), My(2)).unwrap()
                val buf1 = UByteArray(3) { 0u.toUByte() }
                check((okm3.fill(buf1)).rustEquals(Result.Err(Error.Unspecified)))
            }
            run {
                // Control for above two tests.
                val okm4 = prk.expand(listOf("info".encodeToByteArray()), My(2)).unwrap()
                val buf2 = UByteArray(2) { 0u.toUByte() }
                check((okm4.fill(buf2)).rustEquals(Result.Ok<Unit, Any?>(Unit)))
            }
        }
    }
}

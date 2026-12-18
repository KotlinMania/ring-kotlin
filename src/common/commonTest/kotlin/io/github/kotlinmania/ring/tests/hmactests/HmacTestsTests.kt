// port-lint: tests tests/hmac_tests.rs
package io.github.kotlinmania.ring.tests.hmactests

import io.github.kotlinmania.ring.digest.SHA1_FOR_LEGACY_USE_ONLY
import io.github.kotlinmania.ring.digest.SHA256
import io.github.kotlinmania.ring.digest.SHA384
import io.github.kotlinmania.ring.digest.SHA512
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.hmac.Algorithm
import io.github.kotlinmania.ring.hmac.Context
import io.github.kotlinmania.ring.hmac.HMAC_SHA1_FOR_LEGACY_USE_ONLY
import io.github.kotlinmania.ring.hmac.HMAC_SHA256
import io.github.kotlinmania.ring.hmac.HMAC_SHA384
import io.github.kotlinmania.ring.hmac.HMAC_SHA512
import io.github.kotlinmania.ring.hmac.Key
import io.github.kotlinmania.ring.hmac.sign
import io.github.kotlinmania.ring.hmac.verify
import io.github.kotlinmania.ring.testutil.File
import io.github.kotlinmania.ring.testutil.TestCase
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

internal fun hmacTestCaseInner(algorithm: Algorithm, keyValue: List<UByte>, input: List<UByte>, output: List<UByte>, isOk: Boolean) {
    val key = Key.new(algorithm, keyValue)
    // One-shot API.
    run {
        val signature = sign(key, input)
        check(isOk == (signature.asRef() == output))
        check(isOk == verify(key, input, output).isOk())
    }
    // Multi-part API, one single part.
    run {
        val sCtx = Context.withKey(key)
        sCtx.update(input)
        val signature1 = sCtx.sign()
        check(isOk == (signature1.asRef() == output))
    }
    // Multi-part API, byte by byte.
    run {
        val ctx = Context.withKey(key)
        for (b in input) {
            ctx.update(listOf(b))
        }
        val signature2 = ctx.sign()
        check(isOk == (signature2.asRef() == output))
    }
}

public class HmacTestsTests {
    @kotlin.test.Test
    public fun hmacTests() {
        run(
            File(fileName = "hmac_tests.txt", contents = "# HMAC tests from NIST test data\n\nHMAC = SHA1\nInput = \"Sample message for keylen=blocklen\"\nKey = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F\nOutput = 5FD596EE78D5553C8FF4E72D266DFD192366DA29\n\nHMAC = SHA1\nInput = \"Sample message for keylen<blocklen\"\nKey = 000102030405060708090A0B0C0D0E0F10111213\nOutput = 4C99FF0CB1B31BD33F8431DBAF4D17FCD356A807\n\n# This is actually keylen>blocklen, but the NIST test vectors have a misleading input.\nHMAC = SHA1\nInput = \"Sample message for keylen=blocklen\"\nKey = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D5E5F60616263\nOutput = 2D51B2F7750E410584662E38F133435F4C4FD42A\n\nHMAC = SHA224\nInput = \"Sample message for keylen=blocklen\"\nKey = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F\nOutput = C7405E3AE058E8CD30B08B4140248581ED174CB34E1224BCC1EFC81B\n\nHMAC = SHA224\nInput = \"Sample message for keylen<blocklen\"\nKey = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B\nOutput = E3D249A8CFB67EF8B7A169E9A0A599714A2CECBA65999A51BEB8FBBE\n\n# This is actually keylen>blocklen, but the NIST test vectors have a misleading input.\nHMAC = SHA224\nInput = \"Sample message for keylen=blocklen\"\nKey = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D5E5F60616263\nOutput = 91C52509E5AF8531601AE6230099D90BEF88AAEFB961F4080ABC014D\n\nHMAC = SHA256\nInput = \"Sample message for keylen=blocklen\"\nKey = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F\nOutput = 8BB9A1DB9806F20DF7F77B82138C7914D174D59E13DC4D0169C9057B133E1D62\n\nHMAC = SHA256\nInput = \"Sample message for keylen<blocklen\"\nKey = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F\nOutput = A28CF43130EE696A98F14A37678B56BCFCBDD9E5CF69717FECF5480F0EBDF790\n\n# This is actually keylen>blocklen, but the NIST test vectors have a misleading input.\nHMAC = SHA256\nInput = \"Sample message for keylen=blocklen\"\nKey = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D5E5F60616263\nOutput = BDCCB6C72DDEADB500AE768386CB38CC41C63DBB0878DDB9C7A38A431B78378D\n\nHMAC = SHA384\nInput = \"Sample message for keylen=blocklen\"\nKey = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D5E5F606162636465666768696A6B6C6D6E6F707172737475767778797A7B7C7D7E7F\nOutput = 63C5DAA5E651847CA897C95814AB830BEDEDC7D25E83EEF9195CD45857A37F448947858F5AF50CC2B1B730DDF29671A9\n\nHMAC = SHA384\nInput = \"Sample message for keylen<blocklen\"\nKey = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F\nOutput = 6EB242BDBB582CA17BEBFA481B1E23211464D2B7F8C20B9FF2201637B93646AF5AE9AC316E98DB45D9CAE773675EEED0\n\n# This is actually keylen>blocklen, but the NIST test vectors have a misleading input.\nHMAC = SHA384\nInput = \"Sample message for keylen=blocklen\"\nKey = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D5E5F606162636465666768696A6B6C6D6E6F707172737475767778797A7B7C7D7E7F808182838485868788898A8B8C8D8E8F909192939495969798999A9B9C9D9E9FA0A1A2A3A4A5A6A7A8A9AAABACADAEAFB0B1B2B3B4B5B6B7B8B9BABBBCBDBEBFC0C1C2C3C4C5C6C7\nOutput = 5B664436DF69B0CA22551231A3F0A3D5B4F97991713CFA84BFF4D0792EFF96C27DCCBBB6F79B65D548B40E8564CEF594\n\nHMAC = SHA512\nInput = \"Sample message for keylen=blocklen\"\nKey = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D5E5F606162636465666768696A6B6C6D6E6F707172737475767778797A7B7C7D7E7F\nOutput = FC25E240658CA785B7A811A8D3F7B4CA48CFA26A8A366BF2CD1F836B05FCB024BD36853081811D6CEA4216EBAD79DA1CFCB95EA4586B8A0CE356596A55FB1347\n\nHMAC = SHA512\nInput = \"Sample message for keylen<blocklen\"\nKey = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F\nOutput = FD44C18BDA0BB0A6CE0E82B031BF2818F6539BD56EC00BDC10A8A2D730B3634DE2545D639B0F2CF710D0692C72A1896F1F211C2B922D1A96C392E07E7EA9FEDC\n\n# This is actually keylen>blocklen, but the NIST test vectors have a misleading input.\nHMAC = SHA512\nInput = \"Sample message for keylen=blocklen\"\nKey = 000102030405060708090A0B0C0D0E0F101112131415161718191A1B1C1D1E1F202122232425262728292A2B2C2D2E2F303132333435363738393A3B3C3D3E3F404142434445464748494A4B4C4D4E4F505152535455565758595A5B5C5D5E5F606162636465666768696A6B6C6D6E6F707172737475767778797A7B7C7D7E7F808182838485868788898A8B8C8D8E8F909192939495969798999A9B9C9D9E9FA0A1A2A3A4A5A6A7A8A9AAABACADAEAFB0B1B2B3B4B5B6B7B8B9BABBBCBDBEBFC0C1C2C3C4C5C6C7\nOutput = D93EC8D2DE1AD2A9957CB9B83F14E76AD6B5E0CCE285079A127D3B14BCCB7AA7286D4AC0D4CE64215F2BC9E6870B33D97438BE4AAA20CDA5C5A912B48B8E27F3\n\n# Additional HMAC tests from OpenSSL.\nHMAC = SHA1\nInput = \"My test data\"\nKey = \"\"\nOutput = 61afdecb95429ef494d61fdee15990cabf0826fc\n\nHMAC = SHA256\nInput = \"My test data\"\nKey = \"\"\nOutput = 2274b195d90ce8e03406f4b526a47e0787a88a65479938f1a5baa3ce0f079776\n\nHMAC = SHA256\nInput = \"My test data\"\nKey = \"123456\"\nOutput = bab53058ae861a7f191abe2d0145cbb123776a6369ee3f9d79ce455667e411dd\n\nHMAC = SHA1\nInput = \"My test data\"\nKey = \"12345\"\nOutput = 7dbe8c764c068e3bcd6e6b0fbcd5e6fc197b15bb\n"),
            closure1@{ section: String, testCase: TestCase ->
                check(section == "")
                val digestAlg = testCase.consumeDigestAlg("HMAC")
                val keyValue = testCase.consumeBytes("Key")
                val input = testCase.consumeBytes("Input")
                val output = testCase.consumeBytes("Output")
                val algorithm =
                    run {
                        val digestAlg2 =
                            when (digestAlg) {
                                null -> {
                                    return@closure1 Result.Ok<Unit, Unspecified>(Unit)
                                }
                                else -> {
                                    val digestAlg1 = digestAlg
                                    digestAlg1
                                }
                            }
                        if (digestAlg2 == SHA1_FOR_LEGACY_USE_ONLY) {
                            HMAC_SHA1_FOR_LEGACY_USE_ONLY
                        } else if (digestAlg2 == SHA256) {
                            HMAC_SHA256
                        } else if (digestAlg2 == SHA384) {
                            HMAC_SHA384
                        } else if (digestAlg2 == SHA512) {
                            HMAC_SHA512
                        } else {
                            error("unreachable")
                        }
                    }
                hmacTestCaseInner(algorithm, (keyValue).asSlice(), (input).asSlice(), (output).asSlice(), true)
                if (input.isEmpty()) {
                    input.push(0u.toUByte())
                } else {
                    input.set(0u.toUsize(), input.get(0u.toUsize()) xor 1u.toUByte())
                }
                hmacTestCaseInner(algorithm, (keyValue).asSlice(), (input).asSlice(), (output).asSlice(), false)
                Result.Ok<Unit, Unspecified>(Unit)
            },
        )
    }

    @kotlin.test.Test
    public fun hmacDebug() {
        val key = Key.new(HMAC_SHA256, List(32) { 0u.toUByte() })
        check("Key { algorithm: SHA256 }" == (RustAllocString.from("$key")).asStr())
        val ctx = Context.withKey(key)
        check("Context { algorithm: SHA256 }" == (RustAllocString.from("$ctx")).asStr())
    }
}

// port-lint: tests tests/rsa_tests.rs
package io.github.kotlinmania.ring.rsatests

import io.github.kotlinmania.ring.io.der
import io.github.kotlinmania.ring.testFile
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.convert.num.tryFrom
import io.github.kotlinmania.rustlang.core.error.Error
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
import io.github.kotlinmania.untrusted.Input
import kotlin.io.encoding.Base64

internal fun testPublicKeyCoverage(key: rsa.PublicKey) {
    // Test `AsRef<[UByte]>`
    val PUBLIC_KEY: List<UByte> = Base64.decode("MIIBCgKCAQEAyKeFAKWiUNuO02yFuNz4PEvhlTEU+qrHYW4Ookki+mt6sB+FWCyBXMO9617UZ2K8U2rMqotycFsAzvMWsuxQj7lpckG540I4QZzM9zOe64sGIUevT1ky9hPZvArnC/bVbUQy6D4TdnWHUxv6ndVlMXQSRL516LySJrn6RLS4oQE1jX6Lt10MckpPEeznd3YmP67+eWEusdcWRud+iYKGa+FADq/DWA0xObQaqnOAGHNy8i41vVWyiElhZciB7RVNWBEkXFLVbMCdSRbU8qULz1rgomN/TPpr+dqvwRPbqDg7bdfabdjbIthRCo0xFZgzCJCaGgMyUXqlXoluFUJJswIDAQAB").map { it.toUByte() }

    // Test `Debug`.
    val PUBLIC_KEY_DEBUG: String = "PublicKey(\"3082010a0282010100c8a78500a5a250db8ed36c85b8dcf83c4be1953114faaac7616e0ea24922fa6b7ab01f85582c815cc3bdeb5ed46762bc536accaa8b72705b00cef316b2ec508fb9697241b9e34238419cccf7339eeb8b062147af4f5932f613d9bc0ae70bf6d56d4432e83e13767587531bfa9dd56531741244be75e8bc9226b9fa44b4b8a101358d7e8bb75d0c724a4f11ece77776263faefe79612eb1d71646e77e8982866be1400eafc3580d3139b41aaa7380187372f22e35bd55b288496165c881ed154d5811245c52d56cc09d4916d4f2a50bcf5ae0a2637f4cfa6bf9daafc113dba8383b6dd7da6dd8db22d8510a8d3115983308909a1a0332517aa55e896e154249b30203010001\")"
    val PUBLIC_KEY_MODULUS_BE_BYTES: List<UByte> = Base64.decode("yKeFAKWiUNuO02yFuNz4PEvhlTEU+qrHYW4Ookki+mt6sB+FWCyBXMO9617UZ2K8U2rMqotycFsAzvMWsuxQj7lpckG540I4QZzM9zOe64sGIUevT1ky9hPZvArnC/bVbUQy6D4TdnWHUxv6ndVlMXQSRL516LySJrn6RLS4oQE1jX6Lt10MckpPEeznd3YmP67+eWEusdcWRud+iYKGa+FADq/DWA0xObQaqnOAGHNy8i41vVWyiElhZciB7RVNWBEkXFLVbMCdSRbU8qULz1rgomN/TPpr+dqvwRPbqDg7bdfabdjbIthRCo0xFZgzCJCaGgMyUXqlXoluFUJJsw==").map { it.toUByte() }
    val C_65537: List<UByte> = listOf(0x01u.toUByte(), 0x00u.toUByte(), 0x01u.toUByte())
    check(key.asRef() == PUBLIC_KEY)
    check(PUBLIC_KEY_DEBUG == RustAllocString.from("$key"))
    val components = rsa.PublicKeyComponents.from(key)
    check(PUBLIC_KEY_MODULUS_BE_BYTES == components.n)
    check(C_65537 == components.e)
}

public class RsaTestsTests {
    @kotlin.test.Test
    public fun rsaFromPkcs8Test() {
        test.run(testFile("rsa_from_pkcs8_tests.txt"), { section, testCase ->
            check(section == "")
            val input = testCase.consumeBytes("Input")
            val error = testCase.consumeOptionalString("Error")
            run {
                val matchVal = Pair(rsa.KeyPair.fromPkcs8(input), error)
                when {
                    matchVal.first is Result.Ok && matchVal.second == null -> {}
                    matchVal.first is Result.Err && matchVal.second == null -> {
                        val e = matchVal.first.errValue()
                        error("Failed with error \"$e\", but expected to succeed")
                    }
                    matchVal.first is Result.Ok && matchVal.second != null -> {
                        val e1 = matchVal.second!!
                        error("Succeeded, but expected error \"$e1\"")
                    }
                    else -> {
                        val actual = matchVal.first.errValue()
                        val expected = matchVal.second!!
                        check(RustAllocString.from("$actual") == expected)
                    }
                }
            }
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    @kotlin.test.Test
    public fun testSignatureRsaPkcs1Sign() {
        val rng = rand.SystemRandom.new()
        test.run(testFile("rsa_pkcs1_sign_tests.txt"), closure1@{ section, testCase ->
            check(section == "")
            val digestName = testCase.consumeString("Digest")
            val alg =
                when (digestName.asRef()) {
                    "SHA256" -> signature.RSA_PKCS1_SHA256
                    "SHA384" -> signature.RSA_PKCS1_SHA384
                    "SHA512" -> signature.RSA_PKCS1_SHA512
                    else -> error("Unsupported digest: $digestName")
                }
            val privateKey = testCase.consumeBytes("Key")
            val msg = testCase.consumeBytes("Msg")
            val expected = testCase.consumeBytes("Sig")
            val result = testCase.consumeString("Result")
            val keyPair = rsa.KeyPair.fromDer(privateKey)
            if (result == "Fail-Invalid-Key") {
                check(keyPair.isErr())
                return@closure1 Result.Ok<Unit, Any?>(Unit)
            }
            val keyPair1 = keyPair.unwrap()
            val actual = Vec.fromElem(0u.toUByte(), (keyPair1.public().modulusLen()).toInt(), PrimitiveLayouts.U8)
            keyPair1.sign(alg, rng, msg, actual.asSlice()).unwrap()
            check((actual.asSlice() == expected) == (result == "Pass"))
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    @kotlin.test.Test
    public fun testSignatureRsaPssSign() {
        test.run(testFile("rsa_pss_sign_tests.txt"), closure3@{ section, testCase ->
            check(section == "")
            val digestName = testCase.consumeString("Digest")
            val alg =
                when (digestName.asRef()) {
                    "SHA256" -> signature.RSA_PSS_SHA256
                    "SHA384" -> signature.RSA_PSS_SHA384
                    "SHA512" -> signature.RSA_PSS_SHA512
                    else -> error("Unsupported digest: $digestName")
                }
            val result = testCase.consumeString("Result")
            val privateKey = testCase.consumeBytes("Key")
            val keyPair = rsa.KeyPair.fromDer(privateKey)
            if (keyPair.isErr() && result == "Fail-Invalid-Key") {
                return@closure3 Result.Ok<Unit, Any?>(Unit)
            }
            val keyPair1 = keyPair.unwrap()
            val msg = testCase.consumeBytes("Msg")
            val salt = testCase.consumeBytes("Salt")
            val expected = testCase.consumeBytes("Sig")
            val rng = test.rand.FixedSliceRandom(bytes = salt)
            val actual = Vec.fromElem(0u.toUByte(), (keyPair1.public().modulusLen()).toInt(), PrimitiveLayouts.U8)
            when (val tryResult = keyPair1.sign(alg, rng, msg, actual.asSlice())) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return@closure3 Result.Err(tryResult.errValue())
            }
            check((actual.asSlice() == expected) == (result == "Pass"))
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    // `KeyPair.sign` requires that the output buffer is the same length as
    // the public key modulus. Test what happens when it isn't the same length.
    @kotlin.test.Test
    public fun testSignatureRsaPkcs1SignOutputBufferLen() {
        // Sign the message "hello, world", using PKCS#1 v1.5 padding and the
        // SHA256 digest algorithm.
        val MESSAGE: List<UByte> = "hello, world".encodeToByteArray().map { it.toUByte() }
        val PRIVATE_KEY_DER: List<UByte> = Base64.decode("MIIEpAIBAAKCAQEAzqgEdTJMHcg0eCeBjaWLrAadNBnGFKbqGsajtRDc1yzFFpVJBen++QjUXhMAat8n1Gen2DwRHRpd8V7yk3ca77kgAypbuYn45PXhsFCT0/Ew+YTAencqNoP03G+yipaBWzISPM3ROVTxnVuLJKED53GjTDKHVcZe1k4ZJP/QTTCyFCzCYvbgBI/vbbxlLyFHnqHEsdZtKPTUbvcYXjkMv6LgI4BYLzGIu5TrvwXTFIegmv8B/LtM1L/R8Kgzs4wRgTyENgu1PH1EgQMcQLrYcTu2uDXLCAmO0VujHuS6coqMjhD3KU4bQWO3ruVyd7/Ygab51D4CxpJao6BD+3+3jQIDJgRFAoIBAAmXY0xHfBoDnUTIELKqo8eGKwuI03CCcuHhX2b8k4lwn4oR8+pqWvfv+i0BwYnFDw1by+P6Jy5Wz8Sk4dOIqdzWXfhiiQJVbItrtqZBcJtaNd0mIsc9RkC/oTWdDnbh8hn44z65vQtZ7BmOsvzKrgNGvYtAHhLjxny2KVacGFouDzWi90FkTBzKXrsTnXeomilT/F4wBIwOYZ8HyNIdHla4rwcZPQ/fP0nNSfLvMTi1E4hi8UcL0tFuNKK553d6bIyNTLlLTotdYWzVOTdT57DzHMfaVZuo6Y2IiRTjNHc7r0mK2I2WMetf4y5TpBRb8LpUi/KwpQxj9nsU45ijSw0CgYEA82ThbvEgF+yVsZIwjAHgh87mGatQpdU3zAGEHckrMLzvDZ8sa71dwQvfW59sNUpPnyEFIMqnK09cNrjTPxAyTFWVYUGJHkW4S0n1nqW/rG/6OJAKylCZr80C9qglfEHOW7LkFTgytcIvkes4n6IDXDz5szdFMcSDyzDOsAclmx0CgYEA2VwJlfq9/LzP5j4PMmL4BoaatXHheT6XI0y7m9S2hyp2lTiZVc9s5yRTRaXfgCH32VGVY6+8Jmf1MR+tCT3iwCzQaRCbYw1o4792f4p4imrderGZ8tj2pAt8GRDZ2rUqyA0NMzqsqzIakwnciE3dTbY3oMERWuPAjvpoP5nrczECgYEA1Pfvn5vpR7qdGzvOWeVgiDmh5GRVPhttET0PY2dYu7RzqJ+ZSYNurUC28xTu46wiRNe283noPzDhd4OtaNUIaJeInAUcJuFVikoiC/wkKZWGBkS116PvUTrGErnGwKICG7a5zefb0h/lhYdGx5Vj6bq30GtDqrQ6Clyvq0UZpmECgYA9sjhvF08uo+9La9FgF0nOLWr6i+NfBRF4Yh8WojrTbroDwHMTY4kkGWnluH7bD8vPGgvW4a7pe64fLZeqvhmxfb59lJLNtooIl/VyNQ6EbGaWYNyXjFBo2lmFJPyooTY1jT5fj2rVz3jZCJyT9HMYkWLOD4xJAqGZArYzs+aSbQKBgQDdyXEYPc80UMQ+Broq8yN57t6y1nhRP7cGt1oAYJgVQEH0sJ5r44XUsl2A7CQciZ5KmGoXsKEh2quRoeT8WhgCpwdN8/s/dmHw4cl3meNtId6TfMQglYXbMKVq8KIo4AEDbteSYl5TaM4QFXSi6XZ/BzOJSfCv3zWM7NGMbW8/VQ==").map { it.toUByte() }
        val rng = rand.SystemRandom.new()
        val keyPair = rsa.KeyPair.fromDer(PRIVATE_KEY_DER).unwrap()
        // When the output buffer is not exactly the right length, `sign()` returns
        // an error (and does not panic or invoke UB). if `sign` doesn't check that
        // the length is correct at the beginning then there are various possible
        // failure points when the output buffer is too small.
        for (len in 0 until keyPair.public().modulusLen() + 1) {
            val signature = Vec.fromElem(0, len)
            check((len == keyPair.public().modulusLen()) == keyPair.sign(signature.RSA_PKCS1_SHA256, rng, MESSAGE, signature).isOk())
        }
    }

    @kotlin.test.Test
    public fun testSignatureRsaPkcs1Verify() {
        val sha1Params = listOf(Pair(signature.RSA_PKCS1_1024_8192_SHA1_FOR_LEGACY_USE_ONLY, 1024), Pair(signature.RSA_PKCS1_2048_8192_SHA1_FOR_LEGACY_USE_ONLY, 2048))
        val sha256Params = listOf(Pair(signature.RSA_PKCS1_1024_8192_SHA256_FOR_LEGACY_USE_ONLY, 1024), Pair(signature.RSA_PKCS1_2048_8192_SHA256, 2048))
        val sha384Params = listOf(Pair(signature.RSA_PKCS1_2048_8192_SHA384, 2048), Pair(signature.RSA_PKCS1_3072_8192_SHA384, 3072))
        val sha512Params = listOf(Pair(signature.RSA_PKCS1_1024_8192_SHA512_FOR_LEGACY_USE_ONLY, 1024), Pair(signature.RSA_PKCS1_2048_8192_SHA512, 2048))
        test.run(testFile("rsa_pkcs1_verify_tests.txt"), { section, testCase ->
            check(section == "")
            val digestName = testCase.consumeString("Digest")
            val params =
                when (digestName.asRef()) {
                    "SHA1" -> sha1Params
                    "SHA256" -> sha256Params
                    "SHA384" -> sha384Params
                    "SHA512" -> sha512Params
                    else -> error("Unsupported digest: $digestName")
                }
            val publicKey = testCase.consumeBytes("Key")
            val keyBits =
                Input.from(publicKey).readAll(Error.Unspecified, { input ->
                    der.nested(input, der.Tag.Sequence, Error.Unspecified, closure5@{ input1 ->
                        val nBytes = when (val tryResult = der.positiveInteger(input1)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return@closure5 Result.Err(tryResult.errValue()) }.bigEndianWithoutLeadingZero()
                        when (val tryResult = der.positiveInteger(input1)) {
                            is Result.Ok<*, *> -> tryResult.okValue()
                            is Result.Err<*, *> -> return@closure5 Result.Err(tryResult.errValue())
                        }
                        val nLeadingZeros = Int.tryFrom(nBytes[0].leadingZeros()).unwrap()
                        check(nLeadingZeros < 8)
                        Result.Ok((nBytes.len() * 8) - nLeadingZeros)
                    })
                }).expect("invalid DER")
            val msg = testCase.consumeBytes("Msg")
            val sig = testCase.consumeBytes("Sig")
            val isValid = testCase.consumeString("Result") == "P"
            for ((alg, minBits) in params) {
                val widthOk = keyBits >= minBits
                val actualResult = signature.UnparsedPublicKey.new(alg, publicKey).verify(msg, sig)
                check(actualResult.isOk() == isValid && widthOk)
            }
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    @kotlin.test.Test
    public fun testSignatureRsaPssVerify() {
        test.run(testFile("rsa_pss_verify_tests.txt"), { section, testCase ->
            check(section == "")
            val digestName = testCase.consumeString("Digest")
            val alg =
                when (digestName.asRef()) {
                    "SHA256" -> signature.RSA_PSS_2048_8192_SHA256
                    "SHA384" -> signature.RSA_PSS_2048_8192_SHA384
                    "SHA512" -> signature.RSA_PSS_2048_8192_SHA512
                    else -> error("Unsupported digest: $digestName")
                }
            val publicKey = testCase.consumeBytes("Key")
            check(Input
                .from(publicKey).readAll(Error.Unspecified, { input -> der.nested(input, der.Tag.Sequence, Error.Unspecified, closure7@{ input1 ->
                    when (val tryResult = der.positiveInteger(input1)) {
                        is Result.Ok<*, *> -> tryResult.okValue()
                        is Result.Err<*, *> -> return@closure7 Result.Err(tryResult.errValue())
                    }
                    when (val tryResult = der.positiveInteger(input1)) {
                        is Result.Ok<*, *> -> tryResult.okValue()
                        is Result.Err<*, *> -> return@closure7 Result.Err(tryResult.errValue())
                    }
                    Result.Ok<Unit, Any?>(Unit)
                }) })
                .isOk())
            val msg = testCase.consumeBytes("Msg")
            val sig = testCase.consumeBytes("Sig")
            val isValid = testCase.consumeString("Result") == "P"
            val actualResult = signature.UnparsedPublicKey.new(alg, publicKey).verify(msg, sig)
            check(actualResult.isOk() == isValid)
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    // Test for `primitive.verify()`. Read public key parts from a file
    // and use them to verify a signature.
    @kotlin.test.Test
    public fun testSignatureRsaPrimitiveVerification() {
        test.run(testFile("rsa_primitive_verify_tests.txt"), { section, testCase ->
            check(section == "")
            val n = testCase.consumeBytes("n")
            val e = testCase.consumeBytes("e")
            val msg = testCase.consumeBytes("Msg")
            val sig = testCase.consumeBytes("Sig")
            val expected = testCase.consumeString("Result")
            val publicKey = signature.RsaPublicKeyComponents(n = n, e = e)
            val result = publicKey.verify(signature.RSA_PKCS1_2048_8192_SHA256, msg, sig)
            check(result.isOk() == (expected == "Pass"))
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    @kotlin.test.Test
    public fun rsaTestKeypairCoverage() {
        val PRIVATE_KEY: List<UByte> = Base64.decode("MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQDIp4UApaJQ247TbIW43Pg8S+GVMRT6qsdhbg6iSSL6a3qwH4VYLIFcw73rXtRnYrxTasyqi3JwWwDO8xay7FCPuWlyQbnjQjhBnMz3M57riwYhR69PWTL2E9m8CucL9tVtRDLoPhN2dYdTG/qd1WUxdBJEvnXovJImufpEtLihATWNfou3XQxySk8R7Od3diY/rv55YS6x1xZG536JgoZr4UAOr8NYDTE5tBqqc4AYc3LyLjW9VbKISWFlyIHtFU1YESRcUtVswJ1JFtTypQvPWuCiY39M+mv52q/BE9uoODtt19pt2Nsi2FEKjTEVmDMIkJoaAzJReqVeiW4VQkmzAgMBAAECggEAI6TukZDa5rY6BwDOOGq4hi2Moy4W5fiUdpBQdS+80PNq1gKjc2hkipATGs67uKnnfoIIXXtsFt1zpU+1ho9IOF/dhXh7hw1qZO1v07IN1xXZPuw3DkdwMBqSoT7mkE+G1mQ5DtyIJJD4OyFLQeJ4mXJfFGspEvD8nXiIJtBbw+3cMzbUJRYwTWfTxIHfkq7uuXUs1zn3hGm1Ku3WIQo/e3+y1eiecSTqJqrGGWLtZjB6689c59RI0leT6jM4tizOIQ3BkUXAetn/HRFbKZRcNFhh0e7+G6QIVTFX/wXHbLZsJWkPzHxNX2USoWqgpnmgiGZSGTbAt/CJ492NeX0K8QKBgQD4W6jcKVAjlu6SKrhVlhO8RdjYs4IC+Mi4/1eyhvCtgtPhrHxWb/5zHPrlYZrt3E5rdhvcshNkcOM9cS1MxwPCnJshs+eWnjXwkl+tWy3ceroc21xAhu9XHrPqNLuyX04YHV/B0Rg23aC+/C8aQmikq30yeLxFpTiz0jQdSDgnFwKBgQDO1BfuiMQBoDRDYfUx3NfwJXcw5AX81U625OU5aOZc5WBC3I/F4W5S5r3D3CbsiunD+JGxxEuR+xFjSinxQkT9hQ/Vjp5PX53wJ1WmGQmM/VyBlSN6htfCR/Y8ra9nuUiV1qphlTrckdy1wY2VreK/RG3QZcFRlrlv+mFWGXaTxQKBgQC/yYCHq3uQUDChPU4mAYPyAvomtdBzXQ0cF0rwuVXIl9vpTNqjoU6cNEfntM0AW/1O7OEtN3LUQHyq6Ogzfwf/VBJUH2p6nGhJA6/Q3jV3Kmrod9kwl0LiQvpqpRhA8WoMIzrcIA0T6WgFtBbnr1rBtxAyVpwFKEa2TmAiMK/0NwKBgDW7gCQmP9W0Sx+eWVcE6symzxpSgwO2XubA/JQ3nnFP3fxA1NExybmb3Hz/utUFGcohz6gBOSjJszC6Wb8l2kqKwRxYGuTAEIYNkgC+zG5mfBvmJPt2AKOmkmAdN06ZIjRbOpRzcoFPG6nUiPXz4M6T9nuHk/ugTri6sYLuxpGJAoGBALI0mlazlyncjdZYq8GNnN8HaQu6uMahky1cgJjnN5LSq8jC03gEhHwyPlFSmjKVXD0En2YyQC5dEZAtFde76EJMAqtU3ZbEDADY/0H1ajcguEPUXBtey/xQ2y5tWgsXtaF0PeIfamGlgC2pAnH72m5MbRKuM5IiUql/qXNlOreq").map { it.toUByte() }
        val keyPair = rsa.KeyPair.fromPkcs8(PRIVATE_KEY).unwrap()
        // Test that `signature.KeyPair.PublicKey` is `rsa.PublicKey`; if it
        // were a separate type then it would need to be tested separately.
        run<rsa.PublicKey> { keyPair.publicKey() }
        testPublicKeyCoverage(keyPair.public())
        // Test clones.
        testPublicKeyCoverage(keyPair.public().clone())
        // Test `Debug`
        check(RustAllocString.from("RsaKeyPair { public: ${keyPair.publicKey()} }") == RustAllocString.from("$keyPair"))
    }
}

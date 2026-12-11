// port-lint: tests tests/signature_tests.rs
package io.github.kotlinmania.ring.signaturetests

import io.github.kotlinmania.rustlang.alloc.string.RustAllocString

public class SignatureTestsTests {
    @kotlin.test.Test
    public fun signatureImplTest() {
        test.compileTimeAssertClone<signature.Signature>()
        test.compileTimeAssertCopy<signature.Signature>()
        test.compileTimeAssertSend<signature.Signature>()
        test.compileTimeAssertSync<signature.Signature>()
        val unparsedPublicKey = signature.UnparsedPublicKey.new(signature.ED25519, listOf(0x01, 0x02, 0x03))
        check(RustAllocString.from("$unparsedPublicKey") == "UnparsedPublicKey { algorithm: ring::signature::ED25519, bytes: \"010203\" }")
        // Test `AsRef<[UByte]>`
        check(unparsedPublicKey.asRef() == listOf(0x01, 0x02, 0x03))
    }
}

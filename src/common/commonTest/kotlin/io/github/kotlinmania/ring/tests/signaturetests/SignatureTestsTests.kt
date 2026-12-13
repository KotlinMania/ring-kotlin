// port-lint: tests tests/signature_tests.rs
package io.github.kotlinmania.ring.tests.signaturetests

import io.github.kotlinmania.ring.signature.Signature
import io.github.kotlinmania.ring.testutil.compileTimeAssertClone
import io.github.kotlinmania.ring.testutil.compileTimeAssertCopy
import io.github.kotlinmania.ring.testutil.compileTimeAssertSend
import io.github.kotlinmania.ring.testutil.compileTimeAssertSync
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString

public class SignatureTestsTests {
    @kotlin.test.Test
    public fun signatureImplTest() {
        compileTimeAssertClone<Signature>()
        compileTimeAssertCopy<Signature>()
        compileTimeAssertSend<Signature>()
        compileTimeAssertSync<Signature>()
        val unparsedPublicKey = Signature.UnparsedPublicKey.new(Signature.ED25519, listOf(0x01, 0x02, 0x03))
        check((RustAllocString.from("$unparsedPublicKey")).asStr() == "UnparsedPublicKey { algorithm: ring::signature::ED25519, bytes: \"010203\" }")
        // Test `AsRef<[UByte]>`
        check(unparsedPublicKey.asRef() == listOf(0x01, 0x02, 0x03))
    }
}

// port-lint: tests tests/signature_tests.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.tests.signaturetests

import io.github.kotlinmania.ring.ec.curve25519.ed25519.verification.ED25519
import io.github.kotlinmania.ring.signature.Signature
import io.github.kotlinmania.ring.signature.UnparsedPublicKey
import io.github.kotlinmania.ring.signature.asRef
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
        val unparsedPublicKey = UnparsedPublicKey.new<List<UByte>>(ED25519, ubyteArrayOf(0x01u.toUByte(), 0x02u.toUByte(), 0x03u.toUByte()).asList())
        check((RustAllocString.from("$unparsedPublicKey")).asStr() == "UnparsedPublicKey { algorithm: ring::signature::ED25519, bytes: \"010203\" }")
        // Test `AsRef<[UByte]>`
        check(unparsedPublicKey.asRef() == listOf(0x01u.toUByte(), 0x02u.toUByte(), 0x03u.toUByte()))
    }
}

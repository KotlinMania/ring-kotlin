// port-lint: tests hmac.rs
package io.github.kotlinmania.ring.hmac

import io.github.kotlinmania.ring.rand.SystemRandom

// HMAC is specified in [RFC 2104].
//
// After a `Key` is constructed, it can be used for multiple signing or
// verification operations. Separating the construction of the key from the
// rest of the HMAC operation allows the per-key precomputation to be done
// only once, instead of it being done in every HMAC operation.
//
// Frequently all the data to be signed in a message is available in a single
// contiguous piece. In that case, the module-level `sign` function can be
// used. Otherwise, if the input is in multiple parts, `Context` should be
// used.
//
// # Examples:
//
// ## Signing a value and verifying it wasn't tampered with
//
// ```kotlin
// import hmac
// import io.github.kotlinmania.rustlang.core.result.Result
// import ring.hmac.HMAC_SHA256
// import ring.rand.SystemRandom
//
// val rng = SystemRandom.new()
// val key = when (val tryResult = ring.hmac.Key.generate(HMAC_SHA256, rng)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// val msg = "hello, world"
// val tag = ring.hmac.sign(key, msg.encodeToByteArray().map { it.toUByte() })
// // [We give access to the message to an untrusted party, and they give it
// // back to us. We need to verify they didn't tamper with it.]
// when (val tryResult = ring.hmac.verify(key, msg.encodeToByteArray().map { it.toUByte() }, tag.asRef())) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// return Result.Ok(Unit)
// ```
//
// ## Using the one-shot API:
//
// ```kotlin
// import hmac
// import io.github.kotlinmania.rustlang.core.result.Result
// import ring.hmac.HMAC_SHA256
// import ring.rand.SystemRandom
// import ring.rand.generate
//
// val msg = "hello, world"
// // The sender generates a secure key value and signs the message with it.
// // Note that in a real protocol, a key agreement protocol would be used to
// // derive `keyValue`.
// val rng = SystemRandom.new()
// val keyValue: UByteArray = when (val tryResult = generate(rng)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }.expose()
// val sKey = ring.hmac.Key.new(HMAC_SHA256, keyValue.asList())
// val tag = ring.hmac.sign(sKey, msg.encodeToByteArray().map { it.toUByte() })
// // The receiver (somehow!) knows the key value, and uses it to verify the
// // integrity of the message.
// val vKey = ring.hmac.Key.new(HMAC_SHA256, keyValue.asList())
// when (val tryResult = ring.hmac.verify(vKey, msg.encodeToByteArray().map { it.toUByte() }, tag.asRef())) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// return Result.Ok(Unit)
// ```
//
// ## Using the multi-part API:
// ```kotlin
// import hmac
// import io.github.kotlinmania.rustlang.core.result.Result
// import ring.hmac.HMAC_SHA384
// import ring.rand.SystemRandom
// import ring.rand.generate
//
// val parts = listOf("hello", ", ", "world")
// // The sender generates a secure key value and signs the message with it.
// // Note that in a real protocol, a key agreement protocol would be used to
// // derive `keyValue`.
// val rng = SystemRandom.new()
// var keyValue: UByteArray = when (val tryResult = generate(rng)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }.expose()
// val sKey = ring.hmac.Key.new(HMAC_SHA384, keyValue.asList())
// var sCtx = ring.hmac.Context.withKey(sKey)
// for (part in parts) {
//     sCtx.update(part.encodeToByteArray().map { it.toUByte() })
// }
// val tag = sCtx.sign()
// // The receiver (somehow!) knows the key value, and uses it to verify the
// // integrity of the message.
// val vKey = ring.hmac.Key.new(HMAC_SHA384, keyValue.asList())
// val msg = Vec.new()
// for (part1 in parts) {
//     msg.extend(part1.encodeToByteArray().map { it.toUByte() })
// }
// when (val tryResult = ring.hmac.verify(vKey, msg.asRef(), tag.asRef())) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err(tryResult.errValue()) }
// return Result.Ok(Unit)
// ```
//
// [RFC 2104]: https://tools.ietf.org/html/rfc2104

public class HmacInlineTests {
    // Make sure that `Key.generate` and `verifyWithOwnKey` aren't
    // completely wacky.
    @kotlin.test.Test
    public fun hmacSigningKeyCoverage() {
        val HELLO_WORLD_GOOD: List<UByte> = "hello, world".encodeToByteArray().map { it.toUByte() }
        val HELLO_WORLD_BAD: List<UByte> = "hello, worle".encodeToByteArray().map { it.toUByte() }
        val rng = SystemRandom.new()
        for (algorithm in listOf(HMAC_SHA1_FOR_LEGACY_USE_ONLY, HMAC_SHA256, HMAC_SHA384, HMAC_SHA512)) {
            val key = Key.generate(algorithm, rng).unwrap()
            val tag = sign(key, HELLO_WORLD_GOOD)
            check(verify(key, HELLO_WORLD_GOOD, tag.asRef()).isOk())
            check(verify(key, HELLO_WORLD_BAD, tag.asRef()).isErr())
        }
    }
}

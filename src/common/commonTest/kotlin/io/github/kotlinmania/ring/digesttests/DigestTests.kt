// port-lint: tests tests/digest_tests.rs
package io.github.kotlinmania.ring.digesttests

import io.github.kotlinmania.ring.testFile
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.alloc.vec.new
import io.github.kotlinmania.rustlang.core.mem.get
import io.github.kotlinmania.rustlang.core.result.Result

// Test some ways in which `Context.update` and/or `Context.finish`
// could go wrong by testing every combination of updating three inputs
// that vary from zero bytes to one byte larger than the block length.
//
// These are not run in dev (debug) builds because they are too slow.

public class DigestTestsTests {
    /**
     * Test vectors from BoringSSL, Go, and other sources.
     */
    @kotlin.test.Test
    public fun digestMisc() {
        test.run(testFile("digest_tests.txt"), { section, testCase ->
            check(section == "")
            val digestAlg = testCase.consumeDigestAlg("Hash").unwrap()
            val input = testCase.consumeBytes("Input")
            val repeat = testCase.consumeUsize("Repeat")
            val expected = testCase.consumeBytes("Output")
            var ctx = digest.Context.new(digestAlg)
            val data = Vec.new()
            for (unused in 0 until repeat) {
                ctx.update(input)
                data.extend(input)
            }
            val actualFromChunks = ctx.finish()
            check(expected == actualFromChunks.asRef())
            val actualFromOneShot = digest.digest(digestAlg, data)
            check(expected == actualFromOneShot.asRef())
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    @kotlin.test.Test
    public fun digestTestIUFSha1() {
        val input = MutableList(((digest.MAX_BLOCK_LEN + 1) * 3).toInt()) { 0 }
        val max = digest.SHA1_FOR_LEGACY_USE_ONLY.blockLen() + 1
        for (i in 0 until (max * 3)) {
            input[i] = (i and 0xff).toUByte()
        }
        for (i1 in 0 until max) {
            for (j in 0 until max) {
                for (k in 0 until max) {
                    val part1 = input[0 until i1]
                    val part2 = input[i1 until (i1 + j)]
                    val part3 = input[(i1 + j) until (i1 + j + k)]
                    val ctx = digest.Context.new(digest.SHA1_FOR_LEGACY_USE_ONLY)
                    ctx.update(part1)
                    ctx.update(part2)
                    ctx.update(part3)
                    val iUF = ctx.finish()
                    val oneShot = digest.digest(digest.SHA1_FOR_LEGACY_USE_ONLY, input[0 until (i1 + j + k)])
                    check(iUF.asRef() == oneShot.asRef())
                }
            }
        }
    }

    @kotlin.test.Test
    public fun digestTestIUFSha256() {
        val input = MutableList(((digest.MAX_BLOCK_LEN + 1) * 3).toInt()) { 0 }
        val max = digest.SHA256.blockLen() + 1
        for (i in 0 until (max * 3)) {
            input[i] = (i and 0xff).toUByte()
        }
        for (i1 in 0 until max) {
            for (j in 0 until max) {
                for (k in 0 until max) {
                    val part1 = input[0 until i1]
                    val part2 = input[i1 until (i1 + j)]
                    val part3 = input[(i1 + j) until (i1 + j + k)]
                    val ctx = digest.Context.new(digest.SHA256)
                    ctx.update(part1)
                    ctx.update(part2)
                    ctx.update(part3)
                    val iUF = ctx.finish()
                    val oneShot = digest.digest(digest.SHA256, input[0 until (i1 + j + k)])
                    check(iUF.asRef() == oneShot.asRef())
                }
            }
        }
    }

    @kotlin.test.Test
    public fun digestTestIUFSha384() {
        val input = MutableList(((digest.MAX_BLOCK_LEN + 1) * 3).toInt()) { 0 }
        val max = digest.SHA384.blockLen() + 1
        for (i in 0 until (max * 3)) {
            input[i] = (i and 0xff).toUByte()
        }
        for (i1 in 0 until max) {
            for (j in 0 until max) {
                for (k in 0 until max) {
                    val part1 = input[0 until i1]
                    val part2 = input[i1 until (i1 + j)]
                    val part3 = input[(i1 + j) until (i1 + j + k)]
                    val ctx = digest.Context.new(digest.SHA384)
                    ctx.update(part1)
                    ctx.update(part2)
                    ctx.update(part3)
                    val iUF = ctx.finish()
                    val oneShot = digest.digest(digest.SHA384, input[0 until (i1 + j + k)])
                    check(iUF.asRef() == oneShot.asRef())
                }
            }
        }
    }

    @kotlin.test.Test
    public fun digestTestIUFSha512() {
        val input = MutableList(((digest.MAX_BLOCK_LEN + 1) * 3).toInt()) { 0 }
        val max = digest.SHA512.blockLen() + 1
        for (i in 0 until (max * 3)) {
            input[i] = (i and 0xff).toUByte()
        }
        for (i1 in 0 until max) {
            for (j in 0 until max) {
                for (k in 0 until max) {
                    val part1 = input[0 until i1]
                    val part2 = input[i1 until (i1 + j)]
                    val part3 = input[(i1 + j) until (i1 + j + k)]
                    val ctx = digest.Context.new(digest.SHA512)
                    ctx.update(part1)
                    ctx.update(part2)
                    ctx.update(part3)
                    val iUF = ctx.finish()
                    val oneShot = digest.digest(digest.SHA512, input[0 until (i1 + j + k)])
                    check(iUF.asRef() == oneShot.asRef())
                }
            }
        }
    }

    @kotlin.test.Test
    public fun testFmtAlgorithm() {
        check("SHA1" == RustAllocString.from("${digest.SHA1_FOR_LEGACY_USE_ONLY}"))
        check("SHA256" == RustAllocString.from("${digest.SHA256}"))
        check("SHA384" == RustAllocString.from("${digest.SHA384}"))
        check("SHA512" == RustAllocString.from("${digest.SHA512}"))
        check("SHA512_256" == RustAllocString.from("${digest.SHA512_256}"))
    }

    @kotlin.test.Test
    public fun digestTestFmt() {
        check("SHA1:b7e23ec29af22b0b4e41da31e868d57226121c84" == RustAllocString.from((digest.digest(digest.SHA1_FOR_LEGACY_USE_ONLY, "hello, world".encodeToByteArray())).toString()))
        check("SHA256:09ca7e4eaa6e8ae9c7d261167129184883644d07dfba7cbfbc4c8a2e08360d5b" == RustAllocString.from((digest.digest(digest.SHA256, "hello, world".encodeToByteArray())).toString()))
        check("SHA384:1fcdb6059ce05172a26bbe2a3ccc88ed5a8cd5fc53edfd9053304d429296a6da23b1cd9e5c9ed3bb34f00418a70cdb7e" == RustAllocString.from((digest.digest(digest.SHA384, "hello, world".encodeToByteArray())).toString()))
        check("SHA512:8710339dcb6814d0d9d2290ef422285c9322b7163951f9a0ca8f883d3305286f44139aa374848e4174f5aada663027e4548637b6d19894aec4fb6c46a139fbf9" == RustAllocString.from((digest.digest(digest.SHA512, "hello, world".encodeToByteArray())).toString()))
        check("SHA512_256:11f2c88c04f0a9c3d0970894ad2472505e0bc6e8c7ec46b5211cd1fa3e253e62" == RustAllocString.from((digest.digest(digest.SHA512_256, "hello, world".encodeToByteArray())).toString()))
    }
}

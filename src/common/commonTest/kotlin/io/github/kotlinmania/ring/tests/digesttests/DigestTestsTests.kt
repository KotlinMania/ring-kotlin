// port-lint: tests tests/digest_tests.rs
package io.github.kotlinmania.ring.tests.digesttests

import io.github.kotlinmania.ring.deprecatedtest.testFile
import io.github.kotlinmania.ring.digest.Context
import io.github.kotlinmania.ring.digest.MAX_BLOCK_LEN
import io.github.kotlinmania.ring.digest.SHA1_FOR_LEGACY_USE_ONLY
import io.github.kotlinmania.ring.digest.SHA256
import io.github.kotlinmania.ring.digest.SHA384
import io.github.kotlinmania.ring.digest.SHA512
import io.github.kotlinmania.ring.digest.SHA512_256
import io.github.kotlinmania.ring.digest.digest
import io.github.kotlinmania.ring.testutil.File
import io.github.kotlinmania.ring.testutil.run
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.alloc.vec.new
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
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
        run(File(fileName = "digest_tests.txt", contents = "# SHA-1 tests from RFC 3174.\n\nHash = SHA1\nInput = \"abc\"\nRepeat = 1\nOutput = a9993e364706816aba3e25717850c26c9cd0d89d\n\nHash = SHA1\nInput = \"abcdbcdecdefdefgefghfghighijhijkijkljklmklmnlmnomnopnopq\"\nRepeat = 1\nOutput = 84983e441c3bd26ebaae4aa1f95129e5e54670f1\n\nHash = SHA1\nInput = \"a\"\nRepeat = 1000000\nOutput = 34aa973cd4c4daa4f61eeb2bdbad27316534016f\n\nHash = SHA1\nInput = \"0123456701234567012345670123456701234567012345670123456701234567\"\nRepeat = 10\nOutput = dea356a2cddd90c7a7ecedc5ebb563934f460452\n\n# SHA-256 tests from NIST.\n\nHash = SHA256\nInput = \"abc\"\nRepeat = 1\nOutput = ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad\n\nHash = SHA256\nInput = \"abcdbcdecdefdefgefghfghighijhijkijkljklmklmnlmnomnopnopq\"\nRepeat = 1\nOutput = 248d6a61d20638b8e5c026930c3e6039a33ce45964ff2167f6ecedd419db06c1\n\n# SHA-384 tests from NIST.\n\nHash = SHA384\nInput = \"abc\"\nRepeat = 1\nOutput = cb00753f45a35e8bb5a03d699ac65007272c32ab0eded1631a8b605a43ff5bed8086072ba1e7cc2358baeca134c825a7\n\nHash = SHA384\nInput = \"abcdefghbcdefghicdefghijdefghijkefghijklfghijklmghijklmnhijklmnoijklmnopjklmnopqklmnopqrlmnopqrsmnopqrstnopqrstu\"\nRepeat = 1\nOutput = 09330c33f71147e83d192fc782cd1b4753111b173b3b05d22fa08086e3b0f712fcc7c71a557e2db966c3e9fa91746039\n\n# SHA-512 tests from NIST\n\nHash = SHA512\nInput = \"abc\"\nRepeat = 1\nOutput = ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f\n\nHash = SHA512\nInput = \"abcdefghbcdefghicdefghijdefghijkefghijklfghijklmghijklmnhijklmnoijklmnopjklmnopqklmnopqrlmnopqrsmnopqrstnopqrstu\"\nRepeat = 1\nOutput = 8e959b75dae313da8cf4f72814fc143f8f7779c6eb9f7fa17299aeadb6889018501d289e4900f7e4331b99dec4b5433ac7d329eeb6dd26545e96e55b874be909\n\n# SHA-512/256 tests from Go.\n\nHash = SHA512_256\nInput = \"\"\nRepeat = 1\nOutput = c672b8d1ef56ed28ab87c3622c5114069bdd3ad7b8f9737498d0c01ecef0967a\n\nHash = SHA512_256\nInput = \"a\"\nRepeat = 1\nOutput = 455e518824bc0601f9fb858ff5c37d417d67c2f8e0df2babe4808858aea830f8\n\nHash = SHA512_256\nInput = \"ab\"\nRepeat = 1\nOutput = 22d4d37ec6370571af7109fb12eae79673d5f7c83e6e677083faa3cfac3b2c14\n\nHash = SHA512_256\nInput = \"abc\"\nRepeat = 1\nOutput = 53048e2681941ef99b2e29b76b4c7dabe4c2d0c634fc6d46e0e2f13107e7af23\n\nHash = SHA512_256\nInput = \"abcd\"\nRepeat = 1\nOutput = d2891c7978be0e24948f37caa415b87cb5cbe2b26b7bad9dc6391b8a6f6ddcc9\n\nHash = SHA512_256\nInput = \"abcde\"\nRepeat = 1\nOutput = de8322b46e78b67d4431997070703e9764e03a1237b896fd8b379ed4576e8363\n\nHash = SHA512_256\nInput = \"abcdef\"\nRepeat = 1\nOutput = e4fdcb11d1ac14e698743acd8805174cea5ddc0d312e3e47f6372032571bad84\n\nHash = SHA512_256\nInput = \"abcdefg\"\nRepeat = 1\nOutput = a8117f680bdceb5d1443617cbdae9255f6900075422326a972fdd2f65ba9bee3\n\nHash = SHA512_256\nInput = \"abcdefgh\"\nRepeat = 1\nOutput = a29b9645d2a02a8b582888d044199787220e316bf2e89d1422d3df26bf545bbe\n\nHash = SHA512_256\nInput = \"abcdefghi\"\nRepeat = 1\nOutput = b955095330f9c8188d11884ec1679dc44c9c5b25ff9bda700416df9cdd39188f\n\nHash = SHA512_256\nInput = \"abcdefghij\"\nRepeat = 1\nOutput = 550762913d51eefbcd1a55068fcfc9b154fd11c1078b996df0d926ea59d2a68d\n\nHash = SHA512_256\nInput = \"Discard medicine more than two years old.\"\nRepeat = 1\nOutput = 690c8ad3916cefd3ad29226d9875965e3ee9ec0d4482eacc248f2ff4aa0d8e5b\n\nHash = SHA512_256\nInput = \"He who has a shady past knows that nice guys finish last.\"\nRepeat = 1\nOutput = 25938ca49f7ef1178ce81620842b65e576245fcaed86026a36b516b80bb86b3b\n\nHash = SHA512_256\nInput = \"I wouldn't marry him with a ten foot pole.\"\nRepeat = 1\nOutput = 698e420c3a7038e53d8e73f4be2b02e03b93464ac1a61ebe69f557079921ef65\n\nHash = SHA512_256\nInput = \"Free! Free!/A trip/to Mars/for 900/empty jars/Burma Shave\"\nRepeat = 1\nOutput = 839b414d7e3900ee243aa3d1f9b6955720e64041f5ab9bedd3eb0a08da5a2ca8\n\nHash = SHA512_256\nInput = \"The days of the digital watch are numbered.  -Tom Stoppard\"\nRepeat = 1\nOutput = 5625ecb9d284e54c00b257b67a8cacb25a78db2845c60ef2d29e43c84f236e8e\n\nHash = SHA512_256\nInput = \"Nepal premier won't resign.\"\nRepeat = 1\nOutput = 9b81d06bca2f985e6ad3249096ff3c0f2a9ec5bb16ef530d738d19d81e7806f2\n\nHash = SHA512_256\nInput = \"For every action there is an equal and opposite government program.\"\nRepeat = 1\nOutput = 08241df8d91edfcd68bb1a1dada6e0ae1475a5c6e7b8f12d8e24ca43a38240a9\n\nHash = SHA512_256\nInput = \"His money is twice tainted: 'taint yours and 'taint mine.\"\nRepeat = 1\nOutput = 4ff74d9213a8117745f5d37b5353a774ec81c5dfe65c4c8986a56fc01f2c551e\n\nHash = SHA512_256\nInput = \"There is no reason for any individual to have a computer in their home. -Ken Olsen, 1977\"\nRepeat = 1\nOutput = b5baf747c307f98849ec881cf0d48605ae4edd386372aea9b26e71db517e650b\n\nHash = SHA512_256\nInput = \"It's a tiny change to the code and not completely disgusting. - Bob Manchek\"\nRepeat = 1\nOutput = 7eef0538ebd7ecf18611d23b0e1cd26a74d65b929a2e374197dc66e755ca4944\n\nHash = SHA512_256\nInput = \"size:  a.out:  bad magic\"\nRepeat = 1\nOutput = d05600964f83f55323104aadab434f32391c029718a7690d08ddb2d7e8708443\n\nHash = SHA512_256\nInput = \"The major problem is with sendmail.  -Mark Horton\"\nRepeat = 1\nOutput = 53ed5f9b5c0b674ac0f3425d9f9a5d462655b07cc90f5d0f692eec093884a607\n\nHash = SHA512_256\nInput = \"Give me a rock, paper and scissors and I will move the world.  CCFestoon\"\nRepeat = 1\nOutput = 5a0147685a44eea2435dbd582724efca7637acd9c428e5e1a05115bc3bc2a0e0\n\nHash = SHA512_256\nInput = \"If the enemy is within range, then so are you.\"\nRepeat = 1\nOutput = 1152c9b27a99dbf4057d21438f4e63dd0cd0977d5ff12317c64d3b97fcac875a\n\nHash = SHA512_256\nInput = \"It's well we cannot hear the screams/That we create in others' dreams.\"\nRepeat = 1\nOutput = 105e890f5d5cf1748d9a7b4cdaf58b69855779deebc2097747c2210a17b2cb51\n\nHash = SHA512_256\nInput = \"You remind me of a TV show, but that's all right: I watch it anyway.\"\nRepeat = 1\nOutput = 74644ead770da1434365cd912656fe1aca2056d3039d39f10eb1151bddb32cf3\n\nHash = SHA512_256\nInput = \"C is as portable as Stonehedge!!\"\nRepeat = 1\nOutput = 50a234625de5587581883dad9ef399460928032a5ea6bd005d7dc7b68d8cc3d6\n\nHash = SHA512_256\nInput = \"Even if I could be Shakespeare, I think I should still choose to be Faraday. - A. Huxley\"\nRepeat = 1\nOutput = a7a3846005f8a9935a0a2d43e7fd56d95132a9a3609bf3296ef80b8218acffa0\n\nHash = SHA512_256\nInput = \"The fugacity of a constituent in a mixture of gases at a given temperature is proportional to its mole fraction.  Lewis-Randall Rule\"\nRepeat = 1\nOutput = 688ff03e367680757aa9906cb1e2ad218c51f4526dc0426ea229a5ba9d002c69\n\nHash = SHA512_256\nInput = \"How can you write a big system without C++?  -Paul Glick\"\nRepeat = 1\nOutput = 3fa46d52094b01021cff5af9a438982b887a5793f624c0a6644149b6b7c3f485\n"), { section, testCase ->
            check(section == "")
            val digestAlg = testCase.consumeDigestAlg("Hash").unwrap()
            val input = testCase.consumeBytes("Input")
            val repeat = testCase.consumeUsize("Repeat")
            val expected = testCase.consumeBytes("Output")
            var ctx = Context.new(digestAlg)
            val data = Vec.new<UByte>(PrimitiveLayouts.U8)
            for (unused in 0 until repeat) {
                ctx.update(input)
                data.extend(input)
            }
            val actualFromChunks = ctx.finish()
            check(expected == actualFromChunks.asRef())
            val actualFromOneShot = digest(digestAlg, data.asSlice())
            check(expected == actualFromOneShot.asRef())
            Result.Ok<Unit, Any?>(Unit)
        })
    }

    @kotlin.test.Test
    public fun digestTestIUFSha1() {
        val input = MutableList(((MAX_BLOCK_LEN + 1) * 3).toInt()) { 0 }
        val max = SHA1_FOR_LEGACY_USE_ONLY.blockLen() + 1
        for (i in 0 until (max * 3)) {
            input[i] = (i and 0xff).toUByte()
        }
        for (i1 in 0 until max) {
            for (j in 0 until max) {
                for (k in 0 until max) {
                    val part1 = input[0 until i1]
                    val part2 = input[i1 until (i1 + j)]
                    val part3 = input[(i1 + j) until (i1 + j + k)]
                    var ctx = Context.new(SHA1_FOR_LEGACY_USE_ONLY)
                    ctx.update(part1)
                    ctx.update(part2)
                    ctx.update(part3)
                    val iUF = ctx.finish()
                    val oneShot = digest(SHA1_FOR_LEGACY_USE_ONLY, input[0 until (i1 + j + k)])
                    check(iUF.asRef() == oneShot.asRef())
                }
            }
        }
    }

    @kotlin.test.Test
    public fun digestTestIUFSha256() {
        val input = MutableList(((MAX_BLOCK_LEN + 1) * 3).toInt()) { 0 }
        val max = SHA256.blockLen() + 1
        for (i in 0 until (max * 3)) {
            input[i] = (i and 0xff).toUByte()
        }
        for (i1 in 0 until max) {
            for (j in 0 until max) {
                for (k in 0 until max) {
                    val part1 = input[0 until i1]
                    val part2 = input[i1 until (i1 + j)]
                    val part3 = input[(i1 + j) until (i1 + j + k)]
                    var ctx = Context.new(SHA256)
                    ctx.update(part1)
                    ctx.update(part2)
                    ctx.update(part3)
                    val iUF = ctx.finish()
                    val oneShot = digest(SHA256, input[0 until (i1 + j + k)])
                    check(iUF.asRef() == oneShot.asRef())
                }
            }
        }
    }

    @kotlin.test.Test
    public fun digestTestIUFSha384() {
        val input = MutableList(((MAX_BLOCK_LEN + 1) * 3).toInt()) { 0 }
        val max = SHA384.blockLen() + 1
        for (i in 0 until (max * 3)) {
            input[i] = (i and 0xff).toUByte()
        }
        for (i1 in 0 until max) {
            for (j in 0 until max) {
                for (k in 0 until max) {
                    val part1 = input[0 until i1]
                    val part2 = input[i1 until (i1 + j)]
                    val part3 = input[(i1 + j) until (i1 + j + k)]
                    var ctx = Context.new(SHA384)
                    ctx.update(part1)
                    ctx.update(part2)
                    ctx.update(part3)
                    val iUF = ctx.finish()
                    val oneShot = digest(SHA384, input[0 until (i1 + j + k)])
                    check(iUF.asRef() == oneShot.asRef())
                }
            }
        }
    }

    @kotlin.test.Test
    public fun digestTestIUFSha512() {
        val input = MutableList(((MAX_BLOCK_LEN + 1) * 3).toInt()) { 0 }
        val max = SHA512.blockLen() + 1
        for (i in 0 until (max * 3)) {
            input[i] = (i and 0xff).toUByte()
        }
        for (i1 in 0 until max) {
            for (j in 0 until max) {
                for (k in 0 until max) {
                    val part1 = input[0 until i1]
                    val part2 = input[i1 until (i1 + j)]
                    val part3 = input[(i1 + j) until (i1 + j + k)]
                    var ctx = Context.new(SHA512)
                    ctx.update(part1)
                    ctx.update(part2)
                    ctx.update(part3)
                    val iUF = ctx.finish()
                    val oneShot = digest(SHA512, input[0 until (i1 + j + k)])
                    check(iUF.asRef() == oneShot.asRef())
                }
            }
        }
    }

    @kotlin.test.Test
    public fun testFmtAlgorithm() {
        check("SHA1" == (RustAllocString.from("$SHA1_FOR_LEGACY_USE_ONLY")).asStr())
        check("SHA256" == (RustAllocString.from("$SHA256")).asStr())
        check("SHA384" == (RustAllocString.from("$SHA384")).asStr())
        check("SHA512" == (RustAllocString.from("$SHA512")).asStr())
        check("SHA512_256" == (RustAllocString.from("$SHA512_256")).asStr())
    }

    @kotlin.test.Test
    public fun digestTestFmt() {
        check("SHA1:b7e23ec29af22b0b4e41da31e868d57226121c84" == (RustAllocString.from((digest(SHA1_FOR_LEGACY_USE_ONLY, "hello, world".encodeToByteArray().map { it.toUByte() })).toString())).asStr())
        check("SHA256:09ca7e4eaa6e8ae9c7d261167129184883644d07dfba7cbfbc4c8a2e08360d5b" == (RustAllocString.from((digest(SHA256, "hello, world".encodeToByteArray().map { it.toUByte() })).toString())).asStr())
        check("SHA384:1fcdb6059ce05172a26bbe2a3ccc88ed5a8cd5fc53edfd9053304d429296a6da23b1cd9e5c9ed3bb34f00418a70cdb7e" == (RustAllocString.from((digest(SHA384, "hello, world".encodeToByteArray().map { it.toUByte() })).toString())).asStr())
        check("SHA512:8710339dcb6814d0d9d2290ef422285c9322b7163951f9a0ca8f883d3305286f44139aa374848e4174f5aada663027e4548637b6d19894aec4fb6c46a139fbf9" == (RustAllocString.from((digest(SHA512, "hello, world".encodeToByteArray().map { it.toUByte() })).toString())).asStr())
        check("SHA512_256:11f2c88c04f0a9c3d0970894ad2472505e0bc6e8c7ec46b5211cd1fa3e253e62" == (RustAllocString.from((digest(SHA512_256, "hello, world".encodeToByteArray().map { it.toUByte() })).toString())).asStr())
    }
}

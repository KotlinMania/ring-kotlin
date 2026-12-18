// port-lint: tests ec/suite_b/ecdh.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ecdh

import io.github.kotlinmania.ring.agreement.Algorithm
import io.github.kotlinmania.ring.agreement.EphemeralPrivateKey
import io.github.kotlinmania.ring.agreement.bytesForTest
import io.github.kotlinmania.ring.ec.Curve
import io.github.kotlinmania.ring.ec.SCALAR_MAX_BYTES
import io.github.kotlinmania.ring.ec.suiteb.curve.P256
import io.github.kotlinmania.ring.ec.suiteb.curve.P384
import io.github.kotlinmania.ring.ec.suiteb.ops.CommonOps
import io.github.kotlinmania.ring.ec.suiteb.ops.nLimbs
import io.github.kotlinmania.ring.ec.suiteb.ops.p256.COMMON_OPS
import io.github.kotlinmania.ring.limb.bigEndianFromLimbs
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.AddressableLocal
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.slice.get
import io.github.kotlinmania.rustlang.core.slice.set
import io.github.kotlinmania.rustlang.core.toUsize

// ECDH key agreement using the P-256 and P-384 curves.
//
// A key agreement algorithm.

public val SUPPORTED_SUITE_B_ALGS: List<List<Any?>> = listOf(listOf("P-256", ECDH_P256, P256, COMMON_OPS), listOf("P-384", ECDH_P384, P384, io.github.kotlinmania.ring.ec.suiteb.ops.p384.COMMON_OPS))

public class EcdhInlineTests {
    @kotlin.test.Test
    public fun testAgreementSuiteBEcdhGenerate() {
        // Generates a string of bytes 0x00...00, which will always result in
        // a scalar value of zero.
        val random00 =
            io.github.kotlinmania.ring.deprecatedtest
                .FixedByteRandom(byte = 0x00u.toUByte())
        // Generates a string of bytes 0xFF...FF, which will be larger than the
        // group order of any curve that is supported.
        val randomFf =
            io.github.kotlinmania.ring.deprecatedtest
                .FixedByteRandom(byte = 0xffu.toUByte())
        for (part0 in ArrayDeque(SUPPORTED_SUITE_B_ALGS)) {
            val alg = part0[1] as Algorithm
            val curve = part0[2] as Curve
            val ops = part0[3] as CommonOps
            // Test that the private key value zero is rejected and that
            // `generate` gives up after a while of only getting zeros.
            check(EphemeralPrivateKey.generate(alg, random00).isErr())
            // Test that the private key value larger than the group order is
            // rejected and that `generate` gives up after a while of only
            // getting values larger than the group order.
            check(EphemeralPrivateKey.generate(alg, randomFf).isErr())
            // Test that a private key value exactly equal to the group order
            // is rejected and that `generate` gives up after a while of only
            // getting that value from the PRNG.
            val nBytes = UByteArray(SCALAR_MAX_BYTES.toIndex()) { 0u.toUByte() }
            val numBytes = curve.elemScalarSeedLen
            run {
                val subSlice1 = nBytes.slice(0 until numBytes.toIndex()).toMutableList()
                try {
                    bigEndianFromLimbs(ops.nLimbs(), subSlice1)
                } finally {
                    for (subIdx1 in subSlice1.indices) nBytes[subIdx1] = subSlice1[subIdx1]
                }
            }
            run {
                val nBytes1 = nBytes.chunksExactMut((nBytes.size + 1).toUsize()).intoRemainder().subList(0, numBytes.toIndex())
                val rng =
                    io.github.kotlinmania.ring.deprecatedtest
                        .FixedSliceRandom(bytes = nBytes1)
                check(EphemeralPrivateKey.generate(alg, rng).isErr())
            }
            // Test that a private key value exactly equal to the group order
            // minus 1 is accepted.
            val nMinus1Bytes = nBytes.copyOf()
            run {
                val nMinus1Bytes1 = nMinus1Bytes.chunksExactMut((nMinus1Bytes.size + 1).toUsize()).intoRemainder().subList(0, numBytes.toIndex())
                nMinus1Bytes1[numBytes - 1u] = (nMinus1Bytes1[numBytes - 1u] - 1u.toUByte()).toUByte()
                val rng1 =
                    io.github.kotlinmania.ring.deprecatedtest
                        .FixedSliceRandom(bytes = nMinus1Bytes1)
                val key = EphemeralPrivateKey.generate(alg, rng1).unwrap()
                check(nMinus1Bytes1 == key.bytesForTest())
            }
            // Test that n + 1 also fails.
            val nPlus1Bytes = nBytes.copyOf()
            run {
                val nPlus1Bytes1 = nPlus1Bytes.chunksExactMut((nPlus1Bytes.size + 1).toUsize()).intoRemainder().subList(0, numBytes.toIndex())
                nPlus1Bytes1[numBytes - 1u] = (nPlus1Bytes1[numBytes - 1u] + 1u.toUByte()).toUByte()
                val rng2 =
                    io.github.kotlinmania.ring.deprecatedtest
                        .FixedSliceRandom(bytes = nPlus1Bytes1)
                check(EphemeralPrivateKey.generate(alg, rng2).isErr())
            }
            // Test recovery from initial RNG failure. The first value will be
            // n, then n + 1, then zero, the next value will be n - 1, which
            // will be accepted.
            run {
                val bytes =
                    listOf(
                        ((nBytes).sliceArray(0 until numBytes.toIndex())).asList(),
                        ((nPlus1Bytes).sliceArray(0 until numBytes.toIndex())).asList(),
                        ((UByteArray(SCALAR_MAX_BYTES.toIndex()) { 0u.toUByte() }).sliceArray(0 until numBytes.toIndex())).asList(),
                        ((nMinus1Bytes).sliceArray(0 until numBytes.toIndex())).asList(),
                    )
                val rng3 =
                    io.github.kotlinmania.ring.deprecatedtest
                        .FixedSliceSequenceRandom(bytes = bytes, current = AddressableLocal<Usize>(0u.toUsize(), PrimitiveLayouts.USIZE))
                val key1 = EphemeralPrivateKey.generate(alg, rng3).unwrap()
                check(((nMinus1Bytes).sliceArray(0 until numBytes.toIndex())).asList() == key1.bytesForTest())
            }
        }
    }
}

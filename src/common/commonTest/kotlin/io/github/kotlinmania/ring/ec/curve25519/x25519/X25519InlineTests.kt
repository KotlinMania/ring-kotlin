// port-lint: tests ec/curve25519/x25519.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.cpu.features
import io.github.kotlinmania.ring.ec.keys.Seed
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.slice.chunksExactMut
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input

// X25519 Key agreement.

public class X25519InlineTests {
    @kotlin.test.Test
    public fun testX25519PublicFromPrivate() {
        TestX25519PublicFromPrivateScope.run()
    }
}

private object TestX25519PublicFromPrivateScope {
    public open class TestVector(
        public var private: UByteArray,
        public var public: UByteArray,
    ) {
        public companion object {
            public val TYPE_LAYOUT: StructTypeLayout<TestVector> =
                StructTypeLayout(
                    StructLayout.compute(
                        name = "TestVector",
                        fields =
                            listOf(
                                FieldSpec("private", 32L, 1L),
                                FieldSpec("public", 32L, 1L),
                            ),
                        repr = ReprKind.RUST,
                    ),
                    { addr ->
                        TestVector(
                            (PrimitiveArrayLayouts.uByteArray(32)).readNative(addr),
                            (PrimitiveArrayLayouts.uByteArray(32)).readNative(addr + 32L),
                        )
                    },
                    { addr, value ->
                        (PrimitiveArrayLayouts.uByteArray(32)).writeNative(addr, value.private)
                        (PrimitiveArrayLayouts.uByteArray(32)).writeNative(addr + 32L, value.public)
                    },
                )

            public fun typeLayout(): StructTypeLayout<TestVector> = TYPE_LAYOUT
        }
    }

    public val TEST_CASES: List<TestVector> = listOf(TestVector(private = ubyteArrayOf(0x77u.toUByte(), 0x07u.toUByte(), 0x6du.toUByte(), 0x0au.toUByte(), 0x73u.toUByte(), 0x18u.toUByte(), 0xa5u.toUByte(), 0x7du.toUByte(), 0x3cu.toUByte(), 0x16u.toUByte(), 0xc1u.toUByte(), 0x72u.toUByte(), 0x51u.toUByte(), 0xb2u.toUByte(), 0x66u.toUByte(), 0x45u.toUByte(), 0xdfu.toUByte(), 0x4cu.toUByte(), 0x2fu.toUByte(), 0x87u.toUByte(), 0xebu.toUByte(), 0xc0u.toUByte(), 0x99u.toUByte(), 0x2au.toUByte(), 0xb1u.toUByte(), 0x77u.toUByte(), 0xfbu.toUByte(), 0xa5u.toUByte(), 0x1du.toUByte(), 0xb9u.toUByte(), 0x2cu.toUByte(), 0x2au.toUByte()), public = ubyteArrayOf(0x85u.toUByte(), 0x20u.toUByte(), 0xf0u.toUByte(), 0x09u.toUByte(), 0x89u.toUByte(), 0x30u.toUByte(), 0xa7u.toUByte(), 0x54u.toUByte(), 0x74u.toUByte(), 0x8bu.toUByte(), 0x7du.toUByte(), 0xdcu.toUByte(), 0xb4u.toUByte(), 0x3eu.toUByte(), 0xf7u.toUByte(), 0x5au.toUByte(), 0x0du.toUByte(), 0xbfu.toUByte(), 0x3au.toUByte(), 0x0du.toUByte(), 0x26u.toUByte(), 0x38u.toUByte(), 0x1au.toUByte(), 0xf4u.toUByte(), 0xebu.toUByte(), 0xa4u.toUByte(), 0xa9u.toUByte(), 0x8eu.toUByte(), 0xaau.toUByte(), 0x9bu.toUByte(), 0x4eu.toUByte(), 0x6au.toUByte())), TestVector(private = ubyteArrayOf(0x5du.toUByte(), 0xabu.toUByte(), 0x08u.toUByte(), 0x7eu.toUByte(), 0x62u.toUByte(), 0x4au.toUByte(), 0x8au.toUByte(), 0x4bu.toUByte(), 0x79u.toUByte(), 0xe1u.toUByte(), 0x7fu.toUByte(), 0x8bu.toUByte(), 0x83u.toUByte(), 0x80u.toUByte(), 0x0eu.toUByte(), 0xe6u.toUByte(), 0x6fu.toUByte(), 0x3bu.toUByte(), 0xb1u.toUByte(), 0x29u.toUByte(), 0x26u.toUByte(), 0x18u.toUByte(), 0xb6u.toUByte(), 0xfdu.toUByte(), 0x1cu.toUByte(), 0x2fu.toUByte(), 0x8bu.toUByte(), 0x27u.toUByte(), 0xffu.toUByte(), 0x88u.toUByte(), 0xe0u.toUByte(), 0xebu.toUByte()), public = ubyteArrayOf(0xdeu.toUByte(), 0x9eu.toUByte(), 0xdbu.toUByte(), 0x7du.toUByte(), 0x7bu.toUByte(), 0x7du.toUByte(), 0xc1u.toUByte(), 0xb4u.toUByte(), 0xd3u.toUByte(), 0x5bu.toUByte(), 0x61u.toUByte(), 0xc2u.toUByte(), 0xecu.toUByte(), 0xe4u.toUByte(), 0x35u.toUByte(), 0x37u.toUByte(), 0x3fu.toUByte(), 0x83u.toUByte(), 0x43u.toUByte(), 0xc8u.toUByte(), 0x5bu.toUByte(), 0x78u.toUByte(), 0x67u.toUByte(), 0x4du.toUByte(), 0xadu.toUByte(), 0xfcu.toUByte(), 0x7eu.toUByte(), 0x14u.toUByte(), 0x6fu.toUByte(), 0x88u.toUByte(), 0x2bu.toUByte(), 0x4fu.toUByte())))

    internal fun run() {
        val cpuFeatures = features()
        for (testCase in TEST_CASES) {
            val seed = Seed.fromBytes(CURVE25519, Input.from(testCase.private.asList()), cpuFeatures).unwrap()
            val output = UByteArray(32) { 0u.toUByte() }
            x25519PublicFromPrivate(output.chunksExactMut((output.size + 1).toUsize()).intoRemainder(), seed, cpuFeatures).unwrap()
            check((output).contentEquals(testCase.public))
        }
    }
}

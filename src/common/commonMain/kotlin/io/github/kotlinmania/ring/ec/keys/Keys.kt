// port-lint: source ec/keys.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.keys

import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.ec.Curve
import io.github.kotlinmania.ring.ec.ELEM_MAX_BYTES
import io.github.kotlinmania.ring.ec.SEED_MAX_BYTES
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.rand.SecureRandom
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.convert.AsRef
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize
import io.github.kotlinmania.untrusted.input.Input

public fun interface FnCallback {
    public operator fun invoke(rng: SecureRandom, arg1: MutableList<UByte>, cpu: Features): Result<Unit, Unspecified>
}

public fun interface FnCallback1 {
    public operator fun invoke(bytes: List<UByte>, cpu: Features): Result<Unit, Unspecified>
}

public fun interface FnCallback2 {
    public operator fun invoke(publicOut: MutableList<UByte>, privateKey: Seed, cpu: Features): Result<Unit, Unspecified>
}

public open class KeyPair(
    public var seed: Seed,
    internal var publicKey: PublicKey,
) {
    public open fun publicKey(): PublicKey = this.publicKey

    public open fun split(): Pair<Seed, PublicKey> = Pair(this.seed, this.publicKey)

    public companion object {
        public fun derive(seed: Seed, cpuFeatures: Features): Result<KeyPair, Unspecified> {
            val publicKey =
                when (val tryResult = seed.computePublicKey(cpuFeatures)) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<KeyPair, Unspecified>(tryResult.errValue())
                }
            return Result.Ok<KeyPair, Unspecified>(KeyPair(seed = seed, publicKey = publicKey))
        }
    }
}

public open class Seed(
    public var bytes: UByteArray,
    public var curve: Curve,
) {
    public open fun bytesLessSafe(): List<UByte> = ((this.bytes).sliceArray(0 until this.curve.elemScalarSeedLen.toIndex())).asList()

    public open fun computePublicKey(cpuFeatures: Features): Result<PublicKey, Unspecified> {
        val publicKey = PublicKey(bytes = UByteArray(PUBLIC_KEY_MAX_LEN.toIndex()) { 0u.toUByte() }, len = this.curve.publicKeyLen)
        when (
            val tryResult =
                run {
                    val subSlice0 = publicKey.bytes.slice(0 until publicKey.len.toIndex()).toMutableList()
                    try {
                        (this.curve.publicFromPrivate)(subSlice0, this, cpuFeatures)
                    } finally {
                        for (subIdx0 in subSlice0.indices) publicKey.bytes[subIdx0] = subSlice0[subIdx0]
                    }
                }
        ) {
            is Result.Ok<*, *> -> tryResult.okValue()
            is Result.Err<*, *> -> return Result.Err<PublicKey, Unspecified>(tryResult.errValue())
        }
        return Result.Ok<PublicKey, Unspecified>(publicKey)
    }

    public companion object {
        public fun generate(curve: Curve, rng: SecureRandom, cpu: Features): Result<Seed, Unspecified> {
            val r = Seed(bytes = UByteArray(SEED_MAX_BYTES.toIndex()) { 0u.toUByte() }, curve = curve)
            when (
                val tryResult =
                    run {
                        val subSlice1 = r.bytes.slice(0 until curve.elemScalarSeedLen.toIndex()).toMutableList()
                        try {
                            (curve.generatePrivateKey)(rng, subSlice1, cpu)
                        } finally {
                            for (subIdx1 in subSlice1.indices) r.bytes[subIdx1] = subSlice1[subIdx1]
                        }
                    }
            ) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Seed, Unspecified>(tryResult.errValue())
            }
            return Result.Ok<Seed, Unspecified>(r)
        }

        public fun fromBytes(curve: Curve, bytes: Input, cpu: Features): Result<Seed, Unspecified> {
            val bytes1 = bytes.asSliceLessSafe()
            if (curve.elemScalarSeedLen != bytes1.size.toUsize()) {
                return Result.Err<Seed, Unspecified>(Unspecified())
            }
            when (val tryResult = (curve.checkPrivateKeyBytes)(bytes1, cpu)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Seed, Unspecified>(tryResult.errValue())
            }
            val r = Seed(bytes = UByteArray(SEED_MAX_BYTES.toIndex()) { 0u.toUByte() }, curve = curve)
            run {
                val copyLen0 = r.bytes.size
                val copyEnd0 = curve.elemScalarSeedLen.toIndex()
                val srcTmp0 = bytes1
                check(0 in 0..copyEnd0 && copyEnd0 <= copyLen0 && srcTmp0.size == copyEnd0 - 0) { "source slice length (${srcTmp0.size}) does not match destination slice length (${copyEnd0 - 0})" }
                for (idxTmp0 in srcTmp0.indices) r.bytes[idxTmp0] = srcTmp0[idxTmp0]
            }
            return Result.Ok<Seed, Unspecified>(r)
        }
    }
}

public open class PublicKey(
    public var bytes: UByteArray,
    public var len: Usize,
) : AsRef<List<UByte>> {
    public open fun clone(): PublicKey = PublicKey(bytes.copyOf(), len)

    public override fun asRef(): List<UByte> = ((this.bytes).sliceArray(0 until this.len.toIndex())).asList()

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<PublicKey> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "PublicKey",
                    fields =
                        listOf(
                            FieldSpec("bytes", ((PUBLIC_KEY_MAX_LEN).toLong() * (PrimitiveLayouts.U8).strideBytes), 1L),
                            FieldSpec("len", PrimitiveLayouts.USIZE.sizeBytes, PrimitiveLayouts.USIZE.alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    PublicKey(
                        (PrimitiveArrayLayouts.uByteArray(PUBLIC_KEY_MAX_LEN.toIndex())).readNative(addr),
                        (PrimitiveLayouts.USIZE).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("len")),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uByteArray(PUBLIC_KEY_MAX_LEN.toIndex())).writeNative(addr, value.bytes)
                    (PrimitiveLayouts.USIZE).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("len"), value.len)
                },
            )

        public fun typeLayout(): StructTypeLayout<PublicKey> = TYPE_LAYOUT
    }
}

/**
 * The maximum length, in bytes, of an encoded public key.
 */
public val PUBLIC_KEY_MAX_LEN: Usize by lazy {
    1u.toUsize() + (2u.toUsize() * ELEM_MAX_BYTES)
}

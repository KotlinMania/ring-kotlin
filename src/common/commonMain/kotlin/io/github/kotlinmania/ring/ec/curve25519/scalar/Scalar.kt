// port-lint: source ec/curve25519/scalar.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.scalar

import io.github.kotlinmania.ring.arithmetic.constant.limbsFromHex
import io.github.kotlinmania.ring.digest.Digest
import io.github.kotlinmania.ring.digest.SHA512_OUTPUT_LEN
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.limb.LIMB_BYTES
import io.github.kotlinmania.ring.limb.verifyLimbsLessThanLimbsLeakBit
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.ring.polyfill.slice.aschunks.asChunks
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.allocateNativeCell
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

public open class Scalar internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex()),
) {
    public var field0: UByteArray
        get() = value
        set(v) {
            value = v
        }

    public var value: UByteArray
        get() = fieldLayout.readNative(fieldStorage.rawAddress)
        set(value) {
            fieldLayout.writeNative(fieldStorage.rawAddress, value)
        }

    internal constructor(value: UByteArray, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex())) : this(allocateNativeCell(value, fieldLayout), fieldLayout)

    public fun pointerLayout(): TypeLayout<Scalar> = TransparentTypeLayout(fieldLayout, { ptr, layout -> Scalar(ptr, layout) }, { it.value })

    public companion object {
        public operator fun invoke(value: UByteArray, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex())): Scalar = Scalar(value, fieldLayout)

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex())): Scalar = Scalar(fieldStorage, fieldLayout)

        public fun typeLayout(): TypeLayout<Scalar> = TransparentTypeLayout(PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex()), { ptr, layout -> Scalar(ptr, layout) }, { it.value })

        // Constructs a `Scalar` from `bytes`, failing if `bytes` encodes a scalar
        // that is not in the range [0, n).
        public fun fromBytesChecked(bytes: UByteArray, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex())): Result<Scalar, Unspecified> {
            val ORDER: ULongArray = limbsFromHex("1000000000000000000000000000000014def9dea2f79cd65812631a5cf5d3ed", SCALAR_LEN / LIMB_BYTES)
            val order = ORDER.copyOf()
            val (limbsAsBytes: AsChunks<UByte>, empty) = asChunks(bytes.toList(), LIMB_BYTES)
            check(empty.isEmpty())
            val limbs: ULongArray =
                ULongArray((SCALAR_LEN / LIMB_BYTES).toIndex()) { at ->
                    val i = at.toUsize()
                    run {
                        val bytesTmp0 = limbsAsBytes[i]
                        ((bytesTmp0[7].toULong() shl 56) or (bytesTmp0[6].toULong() shl 48) or (bytesTmp0[5].toULong() shl 40) or (bytesTmp0[4].toULong() shl 32) or (bytesTmp0[3].toULong() shl 24) or (bytesTmp0[2].toULong() shl 16) or (bytesTmp0[1].toULong() shl 8) or bytesTmp0[0].toULong())
                    }
                }
            when (val tryResult = verifyLimbsLessThanLimbsLeakBit(limbs.asList(), order.asList())) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Scalar, Unspecified>(tryResult.errValue())
            }
            return Result.Ok<Scalar, Unspecified>(Scalar(bytes, fieldLayout = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex())))
        }

        // Constructs a `Scalar` from `digest` reduced modulo n.
        public fun fromSha512DigestReduced(digest: Digest, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex())): Scalar {
            fun x25519ScReduce(s: UnreducedScalar) = fromSha512DigestReducedExternX25519ScReduce(s)
            val unreduced = UByteArray(SHA512_OUTPUT_LEN.toIndex()) { 0u.toUByte() }
            run {
                val srcTmp1 = digest.asRef()
                check(srcTmp1.size == unreduced.size) { "source slice length (${srcTmp1.size}) does not match destination slice length (${unreduced.size})" }
                for (idxTmp1 in srcTmp1.indices) unreduced[idxTmp1] = srcTmp1[idxTmp1]
            }
            x25519ScReduce(unreduced)
            return Scalar((((unreduced).sliceArray(0 until SCALAR_LEN.toIndex()))).copyOf(), fieldLayout = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex()))
        }

        public fun from(destructuredArg0: MaskedScalar, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex())): Scalar {
            val scalar = destructuredArg0.value
            return Scalar(scalar, fieldLayout = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex()))
        }
    }
}

public val SCALAR_LEN: Usize = 32u.toUsize()

public open class MaskedScalar internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex()),
) {
    public var field0: UByteArray
        get() = value
        set(v) {
            value = v
        }

    public var value: UByteArray
        get() = fieldLayout.readNative(fieldStorage.rawAddress)
        set(value) {
            fieldLayout.writeNative(fieldStorage.rawAddress, value)
        }

    internal constructor(value: UByteArray, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex())) : this(allocateNativeCell(value, fieldLayout), fieldLayout)

    public fun pointerLayout(): TypeLayout<MaskedScalar> = TransparentTypeLayout(fieldLayout, { ptr, layout -> MaskedScalar(ptr, layout) }, { it.value })

    public companion object {
        public operator fun invoke(value: UByteArray, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex())): MaskedScalar = MaskedScalar(value, fieldLayout)

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex())): MaskedScalar = MaskedScalar(fieldStorage, fieldLayout)

        public fun typeLayout(): TypeLayout<MaskedScalar> = TransparentTypeLayout(PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex()), { ptr, layout -> MaskedScalar(ptr, layout) }, { it.value })

        public fun fromBytesMasked(bytes: UByteArray, fieldLayout: TypeLayout<UByteArray> = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex())): MaskedScalar {
            fun x25519ScMask(a: UByteArray) = fromBytesMaskedExternX25519ScMask(a)
            val r = MaskedScalar(bytes, fieldLayout = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN.toIndex()))
            run {
                val subSlice0 = r.value
                try {
                    x25519ScMask(subSlice0)
                } finally {
                    r.value = subSlice0
                }
            }
            return r
        }
    }
}

public typealias UnreducedScalar = UByteArray

public val UNREDUCED_SCALAR_LEN: Usize = SCALAR_LEN * 2u

internal expect fun fromSha512DigestReducedExternX25519ScReduce(s: UnreducedScalar)

internal expect fun fromBytesMaskedExternX25519ScMask(a: UByteArray)

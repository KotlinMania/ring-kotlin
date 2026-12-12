// port-lint: source ec/curve25519/scalar.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.scalar

import io.github.kotlinmania.ring.arithmetic.constant.limbsFromHex
import io.github.kotlinmania.ring.digest.Digest
import io.github.kotlinmania.ring.digest.SHA512_OUTPUT_LEN
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.limb.verifyLimbsLessThanLimbsLeakBit
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.ring.polyfill.slice.aschunks.asChunks
import io.github.kotlinmania.rustlang.core.array.fromFn
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.TransparentTypeLayout
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.allocateNativeCell
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.mutptr.asRef
import io.github.kotlinmania.rustlang.core.result.Result

public open class Scalar internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout(),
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

    internal constructor(value: UByteArray, fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout()) : this(allocateNativeCell(value, fieldLayout), fieldLayout)

    public fun pointerLayout(): TypeLayout<Scalar> = TransparentTypeLayout(fieldLayout, { ptr, layout -> Scalar(ptr, layout) }, { it.value })

    public companion object {
        public operator fun invoke(value: UByteArray, fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout()): Scalar = Scalar(value, fieldLayout)

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout()): Scalar = Scalar(fieldStorage, fieldLayout)

        public fun typeLayout(): TypeLayout<Scalar> = TransparentTypeLayout(PrimitiveArrayLayouts.uByteArray(SCALAR_LEN), { ptr, layout -> Scalar(ptr, layout) }, { it.value })

        // Constructs a `Scalar` from `bytes`, failing if `bytes` encodes a scalar
        // that is not in the range [0, n).
        public fun fromBytesChecked(bytes: UByteArray, fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout()): Result<Scalar, Unspecified> {
            val ORDER: ULongArray = limbsFromHex("1000000000000000000000000000000014def9dea2f79cd65812631a5cf5d3ed")
            val order = ORDER.map({ Limb.from(it) })
            val (limbsAsBytes: AsChunks<UByte>, empty) = asChunks(bytes)
            check(empty.isEmpty())
            val limbs: ULongArray = fromFn({ i -> Limb.fromLeBytes(limbsAsBytes[i]) })
            when (val tryResult = verifyLimbsLessThanLimbsLeakBit(limbs, order)) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<Scalar, Unspecified>(tryResult.errValue())
            }
            return Result.Ok<Scalar, Unspecified>(Scalar(bytes, fieldLayout = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN)))
        }

        // Constructs a `Scalar` from `digest` reduced modulo n.
        public fun fromSha512DigestReduced(digest: Digest, fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout()): Scalar {
            fun x25519ScReduce(s: UnreducedScalar) = fromSha512DigestReducedExternX25519ScReduce(s)
            val unreduced = UByteArray((SHA512_OUTPUT_LEN).toInt()) { 0u.toUByte() }
            run {
                val dstTmp0 = unreduced
                val srcTmp0 = digest.asRef()
                for (idxTmp0 in srcTmp0.indices) dstTmp0[idxTmp0] = srcTmp0[idxTmp0]
            }
            x25519ScReduce(unreduced)
            return Scalar((((unreduced).sliceArray(0 until SCALAR_LEN))), fieldLayout = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN))
        }

        public fun from(destructuredArg0: MaskedScalar, fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout()): Scalar {
            val scalar = destructuredArg0.value
            return Scalar(scalar, fieldLayout = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN))
        }
    }
}

public val SCALAR_LEN: Int = 32

public open class MaskedScalar internal constructor(
    public val fieldStorage: MutPtr,
    public val fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout(),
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

    internal constructor(value: UByteArray, fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout()) : this(allocateNativeCell(value, fieldLayout), fieldLayout)

    public fun pointerLayout(): TypeLayout<MaskedScalar> = TransparentTypeLayout(fieldLayout, { ptr, layout -> MaskedScalar(ptr, layout) }, { it.value })

    public companion object {
        public operator fun invoke(value: UByteArray, fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout()): MaskedScalar = MaskedScalar(value, fieldLayout)

        public fun fromFieldStorage(fieldStorage: MutPtr, fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout()): MaskedScalar = MaskedScalar(fieldStorage, fieldLayout)

        public fun typeLayout(): TypeLayout<MaskedScalar> = TransparentTypeLayout(PrimitiveArrayLayouts.uByteArray(SCALAR_LEN), { ptr, layout -> MaskedScalar(ptr, layout) }, { it.value })

        public fun fromBytesMasked(bytes: UByteArray, fieldLayout: TypeLayout<UByteArray> = NativeHandleTypeLayout()): MaskedScalar {
            fun x25519ScMask(a: UByteArray) = fromBytesMaskedExternX25519ScMask(a)
            val r = MaskedScalar(bytes, fieldLayout = PrimitiveArrayLayouts.uByteArray(SCALAR_LEN))
            x25519ScMask(r.value)
            return r
        }
    }
}

public typealias UnreducedScalar = UByteArray

public val UNREDUCED_SCALAR_LEN: Int = SCALAR_LEN * 2

internal expect fun fromSha512DigestReducedExternX25519ScReduce(s: UnreducedScalar)

internal expect fun fromBytesMaskedExternX25519ScMask(a: UByteArray)

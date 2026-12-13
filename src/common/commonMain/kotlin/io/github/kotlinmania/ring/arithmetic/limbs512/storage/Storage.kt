// port-lint: source arithmetic/limbs512/storage.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.limbs512.storage

import io.github.kotlinmania.ring.error.LenMismatchError
import io.github.kotlinmania.ring.limb.LIMB_BITS
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.AsChunksMut
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.asChunksMut
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.alignOf
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.getMut

// Some x8664 assembly is written under the assumption that some of its
// input data and/or temporary storage is aligned to `MOD_EXP_CTIME_ALIGN`
// bytes, which was/is 64 in OpenSSL.
//
// We use this in the non-X86-64 implementation of exponentiation as well,
// with the hope of converging th two implementations into one.
public open class AlignedStorage(
    public var value: ULongArray,
) {
    public var field0: ULongArray
        get() = value
        set(v) {
            value = v
        }

    public val n: Int = 0

    // The result will have every chunk aligned on a 64 byte boundary.
    public open fun alignedChunksMut(numEntries: Int, chunksPerEntry: Int): Result<AsChunksMut<Limb>, LenMismatchError> {
        val totalLimbs = numEntries * chunksPerEntry * LIMBS_PER_CHUNK
        val len = this.value.size
        val flattened =
            when (val tryResult = (this.value.getMut(0 until totalLimbs)?.let { Result.Ok<MutableList<ULong>, LenMismatchError>(it) } ?: Result.Err<MutableList<ULong>, LenMismatchError>(LenMismatchError.new(len)))) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<AsChunksMut<Limb>, LenMismatchError>(tryResult.errValue())
            }
        return run {
            val matchVal = asChunksMut(flattened, n)
            when {
                matchVal.second.isEmpty() -> {
                    val chunks = matchVal.first
                    Result.Ok<AsChunksMut<Limb>, LenMismatchError>(chunks)
                }
                else -> {
                    val r = matchVal.second
                    Result.Err<AsChunksMut<Limb>, LenMismatchError>(LenMismatchError.new(r.size))
                }
            }
        }
    }

    public companion object {
        public fun typeLayout(n: Int = 0): StructTypeLayout<AlignedStorage> {
            val structLayout =
                StructLayout.compute(
                    name = "AlignedStorage",
                    fields =
                        listOf(
                            FieldSpec("value", ((n).toLong() * (PrimitiveLayouts.U64).strideBytes), 8L),
                        ),
                    repr = ReprKind.C,
                    explicitAlign = 64L,
                )
            return StructTypeLayout(
                structLayout,
                { addr ->
                    AlignedStorage(
                        (PrimitiveArrayLayouts.uLongArray((n).toInt())).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uLongArray((n).toInt())).writeNative(addr, value.value)
                },
            )
        }

        public fun zeroed(n: Int = 0): AlignedStorage {
            check(n % LIMBS_PER_CHUNK == 0)
            // Note: const.
            return AlignedStorage(ULongArray(n) { 0uL })
        }
    }
}

public val LIMB_SIZE_DIVIDES_ALIGNMENT: Unit = check(alignOf<AlignedStorage>(typeLayoutT = NativeHandleTypeLayout<AlignedStorage>()) % sizeOf<Limb>(typeLayoutT = PrimitiveLayouts.U64) == 0)

public val LIMBS_PER_CHUNK: Int = 512 / LIMB_BITS

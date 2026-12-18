// port-lint: source arithmetic/limbs512/storage.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.limbs512.storage

import io.github.kotlinmania.ring.error.LenMismatchError
import io.github.kotlinmania.ring.limb.LIMB_BITS
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.AsChunksMut
import io.github.kotlinmania.ring.polyfill.slice.aschunksmut.asChunksMut
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.mem.alignOf
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

// Some x8664 assembly is written under the assumption that some of its
// input data and/or temporary storage is aligned to `MOD_EXP_CTIME_ALIGN`
// bytes, which was/is 64 in OpenSSL.
//
// We use this in the non-X86-64 implementation of exponentiation as well,
// with the hope of converging th two implementations into one.
public open class AlignedStorage(
    public var value: ULongArray,
    public val n: Usize = value.size.toUsize(),
) {
    public var field0: ULongArray
        get() = value
        set(v) {
            value = v
        }

    // The result will have every chunk aligned on a 64 byte boundary.
    public open fun alignedChunksMut(numEntries: Usize, chunksPerEntry: Usize): Result<AsChunksMut<Limb>, LenMismatchError> {
        val totalLimbs = numEntries * chunksPerEntry * LIMBS_PER_CHUNK
        val len = this.value.size.toUsize()
        val flattened =
            when (
                val tryResult = (
                    run {
                        val rRecv =
                            run {
                                val array = this.value
                                object : AbstractMutableList<ULong>() {
                                    override val size: Int get() = array.size
                                    override fun get(index: Int): ULong = array[index]
                                    override fun set(index: Int, element: ULong): ULong = array[index].also { array[index] = element }
                                    override fun add(index: Int, element: ULong): Unit = throw UnsupportedOperationException("a slice has a fixed length")
                                    override fun removeAt(index: Int): ULong = throw UnsupportedOperationException("a slice has a fixed length")
                                }
                            }
                        ; val rStart = 0u.toUsize()
                        val rEnd = totalLimbs
                        if (rStart <= rEnd && rEnd <= rRecv.size.toUsize()) rRecv.subList(rStart.toIndex(), rEnd.toIndex()) else null
                    }?.let { Result.Ok<MutableList<ULong>, LenMismatchError>(it) } ?: Result.Err<MutableList<ULong>, LenMismatchError>(LenMismatchError.new(len))
                )
            ) {
                is Result.Ok<*, *> -> tryResult.okValue()
                is Result.Err<*, *> -> return Result.Err<AsChunksMut<Limb>, LenMismatchError>(tryResult.errValue())
            }
        return run {
            val matchVal = asChunksMut(flattened, LIMBS_PER_CHUNK)
            when {
                matchVal.second.isEmpty() -> {
                    val chunks = matchVal.first
                    Result.Ok<AsChunksMut<Limb>, LenMismatchError>(chunks)
                }
                else -> {
                    val r = matchVal.second
                    Result.Err<AsChunksMut<Limb>, LenMismatchError>(LenMismatchError.new(r.size.toUsize()))
                }
            }
        }
    }

    public companion object {
        public fun typeLayout(n: Usize): StructTypeLayout<AlignedStorage> {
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
                        (PrimitiveArrayLayouts.uLongArray(n.toIndex())).readNative(addr),
                    )
                },
                { addr, value ->
                    (PrimitiveArrayLayouts.uLongArray(n.toIndex())).writeNative(addr, value.value)
                },
            )
        }

        public fun zeroed(n: Usize): AlignedStorage {
            check(n % LIMBS_PER_CHUNK == 0u.toUsize())
            return AlignedStorage(ULongArray(n.toIndex()) { 0uL }, n)
        }
    }
}

public val LIMBS_PER_CHUNK: Usize = 512u.toUsize() / LIMB_BITS

public val LIMB_SIZE_DIVIDES_ALIGNMENT: Unit = check(alignOf<AlignedStorage>(typeLayoutT = AlignedStorage.typeLayout(n = 1u.toUsize())) % sizeOf<Limb>(typeLayoutT = PrimitiveLayouts.U64) == 0u.toUsize())

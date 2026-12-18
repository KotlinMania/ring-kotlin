// port-lint: source digest/sha2/ffi.rs
package io.github.kotlinmania.ring.digest.sha2.ffi

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.polyfill.slice.aschunks.AsChunks
import io.github.kotlinmania.rustlang.core.Isize
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.ffi.primitives.CChar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CDouble
import io.github.kotlinmania.rustlang.core.ffi.primitives.CFloat
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.CLong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CLonglong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CSchar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CShort
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUchar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUint
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUlong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUlonglong
import io.github.kotlinmania.rustlang.core.ffi.primitives.CUshort
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

// `unchecked ( T -> f )` means it is safe to call `f` iff we can construct
// a value of type `T`.

public fun <U, Cpu> sha2Ffi(state: MutableList<Wrapping<U>>, data: AsChunks<UByte>, cpu: Cpu, f: (MutPtr, ConstPtr, NonZeroSizeT) -> Unit, blockLen: Usize) {
    when (val matchVal = NonZeroUsize.new(data.len())) {
        null -> {}
        else -> {
            val blocks = matchVal
            val data1 = data.asPtr()
            run<Cpu> { cpu }
            // SAFETY:
            // * `blocks` is non-zero.
            // * `data` is non-NULL and points to `blocks` blocks.
            // * The caller asserted that `f` meets this contract if we have
            // an instance of `Cpu`.
            withStackFrame { callFrame ->
                val subPlace0 = state.map { it.value }.toMutableList()
                val subSlice0 = callFrame.allocMutPtr(subPlace0)
                try {
                    f(subSlice0, data1, blocks)
                } finally {
                    subPlace0.readBack(subSlice0)
                    for (subAt0 in subPlace0.indices) state[subAt0] = Wrapping(subPlace0[subAt0])
                }
            }
        }
    }
}

/** How the elements of this list are in native memory. A list without elements has none to tell it by, and none to read. */
@Suppress("UNCHECKED_CAST")
private fun <T> List<T>.elementLayout(): TypeLayout<T> {
    val first: Any = this.firstOrNull() ?: return PrimitiveLayouts.U8 as TypeLayout<T>
    val layout =
        when (first) {
            is Boolean -> PrimitiveLayouts.BOOL
            is Byte -> PrimitiveLayouts.I8
            is UByte -> PrimitiveLayouts.U8
            is Short -> PrimitiveLayouts.I16
            is UShort -> PrimitiveLayouts.U16
            is Int -> PrimitiveLayouts.I32
            is UInt -> PrimitiveLayouts.U32
            is Long -> PrimitiveLayouts.I64
            is ULong -> PrimitiveLayouts.U64
            is Isize -> PrimitiveLayouts.ISIZE
            is Usize -> PrimitiveLayouts.USIZE
            is Float -> PrimitiveLayouts.F32
            is Double -> PrimitiveLayouts.F64
            is CChar -> PrimitiveLayouts.C_CHAR
            is CSchar -> PrimitiveLayouts.C_SCHAR
            is CUchar -> PrimitiveLayouts.C_UCHAR
            is CShort -> PrimitiveLayouts.C_SHORT
            is CUshort -> PrimitiveLayouts.C_USHORT
            is CInt -> PrimitiveLayouts.C_INT
            is CUint -> PrimitiveLayouts.C_UINT
            is CLong -> PrimitiveLayouts.C_LONG
            is CUlong -> PrimitiveLayouts.C_ULONG
            is CLonglong -> PrimitiveLayouts.C_LONGLONG
            is CUlonglong -> PrimitiveLayouts.C_ULONGLONG
            is CFloat -> PrimitiveLayouts.C_FLOAT
            is CDouble -> PrimitiveLayouts.C_DOUBLE
            else -> throw UnsupportedOperationException("Cannot read a list of these elements from native memory")
        }
    return layout as TypeLayout<T>
}

/** Reads what was written through [pointer], which was made of the elements of this list. */
private fun <T> MutableList<T>.readBack(pointer: MutPtr) {
    val layout = this.elementLayout()
    for (index in this.indices) this[index] = layout.readNative(pointer.rawAddress + index * layout.strideBytes)
}

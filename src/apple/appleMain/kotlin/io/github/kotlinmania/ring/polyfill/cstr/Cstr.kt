// port-lint: source polyfill/cstr.rs
package io.github.kotlinmania.ring.polyfill.cstr

import io.github.kotlinmania.rustlang.core.ffi.primitives.CChar
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.alignOf
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.cast
import io.github.kotlinmania.rustlang.core.slice.asPtr

// Work around lack of `core.ffi.CStr` prior to Rust 1.64, and the lack of
// `const fun` support for `CStr` in later versions.

// Note(MSRV 1.64): Replace with `core.ffi.CStr`.
public open class Ref(
    public var value: List<UByte>,
) {
    public var field0: List<UByte>
        get() = value
        set(v) {
            value = v
        }

    public open fun asPtr(): ConstPtr {
        check(alignOf<UByte>(typeLayoutT = PrimitiveLayouts.U8) == alignOf<CChar>(typeLayoutT = PrimitiveLayouts.C_CHAR))
        check(sizeOf<UByte>(typeLayoutT = PrimitiveLayouts.U8) == sizeOf<CChar>(typeLayoutT = PrimitiveLayouts.C_CHAR))
        // It is safe to cast a `* const UByte` to a `const cChar` as they are the
        // same size and alignment.
        return this.value.asPtr().cast()
    }

    public companion object {
        // SAFETY: Same as `CStr.fromBytesWithNulUnchecked`.
        public fun fromBytesWithNulUnchecked(value: List<UByte>): Ref = Ref(value)
    }
}

public fun unwrapConstFromBytesWithNul(value: List<UByte>): Ref {
    // Note: We cannot use `unwrapConst` since `Ref`/`CStr` is not `Copy`.
    return when (val matchVal = constFromBytesWithNul(value)) {
        null -> error("const_from_bytes_with_nul failed")
        else -> {
            val r = matchVal
            r
        }
    }
}

// Note(MSRV 1.72): Replace with `CStr.fromBytesWithNul`.
internal fun constFromBytesWithNul(value: List<UByte>): Ref? {
    fun constContains(value1: List<UByte>, needle: UByte): Boolean {
        var value12 = value1
        while (value12.size >= 1) {
            val head = value12[0]
            val tail = value12.subList(1, value12.size)
            if (head == needle) {
                return true
            }
            value12 = tail
        }
        return false
    }
    // Note(MSRV 1.69): Use `core.ffi.CStr.fromBytesUntilNul`
    return when {
        value.size >= 1 && value[value.size - 1] == 0u.toUByte() && !constContains(value.subList(0, value.size - 1), 0u.toUByte()) -> {
            // SAFETY:
            // * `value` is nul-terminated according to the slice pattern.
            // * `value` doesn't contain any interior null, by the guard.
            // Note(MSRV 1.64): Use `CStr.fromBytesWithNulUnchecked`
            Ref.fromBytesWithNulUnchecked(value)
        }
        else -> null
    }
}

// Bad.
public val EMPTY_UNTERMINATED: Unit = check(constFromBytesWithNul("".encodeToByteArray().map { it.toUByte() }) == null)

public val EMPTY_DOUBLE_TERMINATED: Unit = check(constFromBytesWithNul("\u0000\u0000".encodeToByteArray().map { it.toUByte() }) == null)

public val DOUBLE_NUL: Unit = check(constFromBytesWithNul("\u0000\u0000".encodeToByteArray().map { it.toUByte() }) == null)

public val LEADINGL_NUL: Unit = check(constFromBytesWithNul("\u0000a\u0000".encodeToByteArray().map { it.toUByte() }) == null)

public val INTERNAL_NUL_UNTERMINATED: Unit = check(constFromBytesWithNul("\u0000a".encodeToByteArray().map { it.toUByte() }) == null)

// Good.
public val EMPTY_TERMINATED: Unit = check(constFromBytesWithNul("\u0000".encodeToByteArray().map { it.toUByte() }) != null)

public val NONEMPTY: Unit = check(constFromBytesWithNul("asdf\u0000".encodeToByteArray().map { it.toUByte() }) != null)

public val C_1_CHAR: Unit = check(constFromBytesWithNul("a\u0000".encodeToByteArray().map { it.toUByte() }) != null)

@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.bb

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.U128
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutRef
import io.github.kotlinmania.rustlang.core.ptr.constptr.read
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.slice.asPtr

/**
 * Returns `Ok(())` if `a == b` and `Err(error.Unspecified)` otherwise.
 */
public fun verifySlicesAreEqual(a: List<UByte>, b: List<UByte>): Result<Unit, Unspecified> {
    val len = a.size
    // Arbitrary choice.
    if (b.size != len) {
        return Result.Err<Unit, Unspecified>(Unspecified())
    }
    return when (val matchVal = NonZeroUsize.new(len)) {
        null -> Result.Ok<Unit, Unspecified>(Unit)
        else -> {
            val len1 = matchVal
            val a1 = a.asPtr()
            val b1 = b.asPtr()
            // SAFETY: `a` and `b` are valid non-null non-dangling pointers to `len`
            // bytes.
            val result = cryptoMemcmp(a1, b1, len1)
            when (result) {
                0 -> Result.Ok<Unit, Unspecified>(Unit)
                else -> Result.Err<Unit, Unspecified>(Unspecified())
            }
        }
    }
}

public expect fun cryptoMemcmp(a: ConstPtr, b: ConstPtr, len: NonZeroSizeT): CInt

public fun xor16(a: UByteArray, b: UByteArray): UByteArray {
    val a1 = U128.fromLeBytes(a)
    val b1 = U128.fromLeBytes(b)
    val r = a1 xor b1
    return r.toLeBytes()
}

public fun xorAssign(a: Iterable<MutRef<UByte>>, b: UByte) {
    val a1 = a
    a1.forEach({ a2 ->
        (a2).let { targetPlace ->
            var currentValue = targetPlace.read()
            currentValue = currentValue xor (b)
            targetPlace.write(currentValue)
        }
    })
}

/**
 * XORs the first N bytes of `b` into `a`, where N is
 * `core.cmp.min(a.len(), b.len())`.
 */
public fun xorAssignAtStart(a: Iterable<MutRef<UByte>>, b: Iterable<UByte>) {
    val a1 = a
    for (i in 0 until minOf(a1.size, b.size)) {
        val b1 = b[i]
        a1[i] = a1[i] xor (b1)
    }
}

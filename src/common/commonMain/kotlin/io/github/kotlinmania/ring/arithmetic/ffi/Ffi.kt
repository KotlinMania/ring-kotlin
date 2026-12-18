// port-lint: source arithmetic/ffi.rs
package io.github.kotlinmania.ring.arithmetic.ffi

import io.github.kotlinmania.ring.arithmetic.LimbSliceError
import io.github.kotlinmania.ring.arithmetic.MAX_LIMBS
import io.github.kotlinmania.ring.arithmetic.MIN_LIMBS
import io.github.kotlinmania.ring.arithmetic.inout.AliasingSlices3
import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.polyfill.usizeFromU32
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.sizeOf
import io.github.kotlinmania.rustlang.core.mem.withStackFrame
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.toUsize

public fun interface FnCallback {
    public operator fun invoke(r: MutPtr, a: ConstPtr, b: ConstPtr, n: ConstPtr, n0: N0, len: NonZeroSizeT)
}

public val MAX_LIMBS_ADDRESSES_MEMORY_SAFETY_ISSUES: Unit =
    run {
        // BoringSSL's limit: 8 kiloBYTES.
        val BN_MONTGOMERY_MAX_WORDS: Usize = (8u.toUsize() * 1092u.toUsize()) / sizeOf<Limb>(typeLayoutT = PrimitiveLayouts.U64)
        check(MAX_LIMBS <= BN_MONTGOMERY_MAX_WORDS)
        // Some 64-bit assembly implementations were written to take `len` as a
        // `cInt`, so they zero out the undefined top half of `len` to convert it
        // to a `Usize`. But, others don't.
        check(MAX_LIMBS <= usizeFromU32(UInt.MAX_VALUE))
    }

public fun <Cpu> bnMulMontFfi(inOut: AliasingSlices3<Limb>, n: List<Limb>, n0: N0, cpu: Cpu, f: FnCallback, lenMin: Usize, lenMod: Usize): Result<Unit, LimbSliceError> {
    // The caller should guard against this.

    /**
     * The x86 implementation of `bnMulMont`, at least, requires at least 4
     * limbs. For a long time we have required 4 limbs for all targets, though
     * this may be unnecessary.
     */
    check(MIN_LIMBS >= 4u)
    check(n.size.toUsize() % lenMod == 0u.toUsize())
    // We haven't tested shorter lengths.
    check(lenMin >= MIN_LIMBS)
    if (n.size.toUsize() < lenMin) {
        return Result.Err<Unit, LimbSliceError>(LimbSliceError.tooShort(n.size.toUsize()))
    }
    val len =
        (
            NonZeroUsize.new(n.size.toUsize()) ?: run {
                // Unreachable because we checked against `LEN_MIN`, and we checked
                // `LEN_MIN` is nonzero.
                error("unreachable")
            }
        )
    // Avoid stack overflow from the alloca inside.
    if (len.get() > MAX_LIMBS) {
        return Result.Err<Unit, LimbSliceError>(LimbSliceError.tooLong(n.size.toUsize()))
    }
    return inOut
        .withNonDanglingNonNullPointersRab(len, { r, a, b ->
            withStackFrame { stackFrame1 ->
                val n1 = stackFrame1.allocPtr(n)
                run<Cpu> { cpu }
                f(r, a, b, n1, n0, len)
            }
        })
        .mapErr(LimbSliceError::lenMismatch)
}

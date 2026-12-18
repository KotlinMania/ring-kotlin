// port-lint: source aead/chacha/ffi.rs
@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha.ffi

import io.github.kotlinmania.ring.aead.chacha.Counter
import io.github.kotlinmania.ring.aead.chacha.Key
import io.github.kotlinmania.ring.aead.overlapping.base.Overlapping
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

public fun interface FnCallback {
    public operator fun invoke(arg0: MutPtr, arg1: ConstPtr, arg2: SizeT, arg3: UIntArray, arg4: Counter)
}

// Panics if `inOut.len()<MIN_LEN`. The caller should have guarded against
// that so that the assertion gets optimized away.
public fun <Cpu> chacha20Ctr32Ffi(key: Key, counter: Counter, inOut: Overlapping<UByte>, cpu: Cpu, f: FnCallback, minLen: Usize) {
    check(minLen > 0u)
    val inOut1: Overlapping<UByte> = inOut
    inOut1.withInputOutputLen({ input: ConstPtr, output: MutPtr, len: Usize ->
        check(len >= minLen)
        val key1 = key.wordsLessSafe()
        run<Cpu> { cpu }
        f(output, input, len, key1, counter)
    })
}

// port-lint: tests bssl.rs
package io.github.kotlinmania.ring.bssl

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ffi.primitives.toCInt
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.alignOf
import io.github.kotlinmania.rustlang.core.mem.sizeOf

public typealias Underlying = CInt

public class BsslResultInlineTests {
    @kotlin.test.Test
    public fun sizeAndAlignment() {
        check(sizeOf<Int>(typeLayoutT = PrimitiveLayouts.I32) == sizeOf<Underlying>(typeLayoutT = PrimitiveLayouts.C_INT))
        check(alignOf<Int>(typeLayoutT = PrimitiveLayouts.I32) == alignOf<Underlying>(typeLayoutT = PrimitiveLayouts.C_INT))
    }

    @kotlin.test.Test
    public fun semantics() {
        check(fromResultUnspecified(Result(0.toCInt())).isErr())
        check(fromResultUnspecified(Result(1.toCInt())).isOk())
    }
}

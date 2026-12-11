// port-lint: tests bssl.rs
package io.github.kotlinmania.ring.bssl

import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.mem.NativeHandleTypeLayout
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.mem.alignOf
import io.github.kotlinmania.rustlang.core.mem.sizeOf

public typealias Underlying = CInt

public class BsslResultInlineTests {
    @kotlin.test.Test
    public fun sizeAndAlignment() {
        check(sizeOf<Result>(typeLayoutT = NativeHandleTypeLayout<Result>()) == sizeOf<Underlying>(typeLayoutT = PrimitiveLayouts.I32))
        check(alignOf<Result>(typeLayoutT = NativeHandleTypeLayout<Result>()) == alignOf<Underlying>(typeLayoutT = PrimitiveLayouts.I32))
    }

    @kotlin.test.Test
    public fun semantics() {
        check(Result.from(Result(0)).isErr())
        check(Result.from(Result(1)).isOk())
    }
}

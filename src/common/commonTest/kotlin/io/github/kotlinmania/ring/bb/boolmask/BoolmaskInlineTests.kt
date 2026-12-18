// port-lint: tests bb/boolmask.rs
package io.github.kotlinmania.ring.bb.boolmask

public val BoolMask.Companion.TRUE: BoolMask get() = BoolMask(ULong.MAX_VALUE)

public val BoolMask.Companion.FALSE: BoolMask get() = BoolMask(0uL)

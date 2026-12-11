// port-lint: source arithmetic/n0.rs
package io.github.kotlinmania.ring.arithmetic.n0

import io.github.kotlinmania.ring.limb.Limb

public open class N0(
    public var value: List<Limb>,
) {
    public var field0: List<Limb>
        get() = value
        set(v) {
            value = v
        }

    public open fun clone(): N0 = N0(value)

    public companion object {
        public fun precalculated(n0: ULong): N0 = N0(listOf(n0, 0))
    }
}

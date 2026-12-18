// port-lint: source polyfill/once_cell/race.rs
package io.github.kotlinmania.ring.polyfill.oncecell.race

import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize
import io.github.kotlinmania.rustlang.core.result.Result
import io.github.kotlinmania.rustlang.core.sync.atomic.AtomicUsize
import io.github.kotlinmania.rustlang.core.sync.atomic.Ordering
import io.github.kotlinmania.rustlang.core.sync.atomic.compareExchange
import io.github.kotlinmania.rustlang.core.sync.atomic.load
import io.github.kotlinmania.rustlang.core.sync.atomic.new
import io.github.kotlinmania.rustlang.core.toUsize

// Thread-safe, non-blocking, "first one wins" flavor of `OnceCell`.
//
// If two threads race to initialize a type from the `race` module, they
// don't block, execute initialization function together, but only one of
// them stores the result.
//
// This module does not require `std` feature.
//
// # Atomic orderings
//
// All types in this module use `Acquire` and `Release`
// [atomic orderings](Ordering) for all their operations. While this is not
// strictly necessary for types other than `OnceBox`, it is useful for users as
// it allows them to be certain that after `get` or `getOrInit` returns on
// one thread, any side-effects caused by the setter thread prior to them
// calling `set` or `getOrInit` will be made visible to that thread; without
// it, it's possible for it to appear as if they haven't happened yet from the
// getter thread's perspective. This is an acceptable tradeoff to make since
// `Acquire` and `Release` have very little performance overhead on most
// architectures versus `Relaxed`.

/**
 * A thread-safe cell which can be written to only once.
 */
public open class OnceNonZeroUsize(
    public var inner: AtomicUsize,
) {
    /**
     * Gets the underlying value.
     */
    public open fun get(): NonZeroUsize? {
        val value = this.inner.load(Ordering.Acquire)
        return NonZeroUsize.new(value)
    }

    /**
     * Gets the contents of the cell, initializing it with `f` if the cell was
     * empty.
     *
     * If several threads concurrently run `getOrInit`, more than one `f` can
     * be called. However, all threads will return the same value, produced by
     * some `f`.
     */
    public open fun getOrInit(f: () -> NonZeroUsize): NonZeroUsize {
        val value = this.inner.load(Ordering.Acquire)
        return when (val matchVal = NonZeroUsize.new(value)) {
            null -> this.init(f)
            else -> {
                val it = matchVal
                it
            }
        }
    }

    public open fun init(f: () -> NonZeroUsize): NonZeroUsize {
        var value = f().get()
        val exchange = this.inner.compareExchange(0u.toUsize(), value, Ordering.AcqRel, Ordering.Acquire)
        if (exchange is Result.Err) {
            val old = exchange.errValue()
            value = old
        }
        return NonZeroUsize.newUnchecked(value)
    }

    public companion object {
        /**
         * Creates a new empty cell.
         */
        public fun new(): OnceNonZeroUsize = OnceNonZeroUsize(inner = AtomicUsize.new(0u.toUsize()))
    }
}

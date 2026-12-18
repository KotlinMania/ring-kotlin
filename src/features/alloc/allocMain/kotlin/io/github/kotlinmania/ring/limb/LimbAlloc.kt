// port-lint: source limb.rs
package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.rustlang.core.num.wrapping.Wrapping
import io.github.kotlinmania.rustlang.core.toUsize

// Unsigned multi-precision integer arithmetic.
//
// Limbs ordered least-significant-limb to most-significant-limb. The bits
// limbs use the native endianness.

/**
 * Processes `limbs` as a sequence of 5-bit windows, folding the windows from
 * most significant to least significant and returning the accumulated result.
 * The first window will be mapped by `init` to produce the initial value for
 * the accumulator. Then `f` will be called to fold the accumulator and the
 * next window until all windows are processed. When the input's bit length
 * isn't divisible by 5, the window passed to `init` will be partial; all
 * windows passed to `fold` will be full.
 *
 * This is designed to avoid leaking the contents of `limbs` through side
 * channels as long as `init` and `fold` are side-channel free.
 *
 * Panics if `limbs` is empty.
 */
public fun <R> fold5BitWindows(limbs: List<Limb>, init: (Window) -> R, fold: (R, Window) -> R): R {
    open class BitIndex(
        public var value: Wrapping<SizeT>,
    ) {
        public var field0: Wrapping<SizeT>
            get() = value
            set(v) {
                value = v
            }

        public open fun clone(): BitIndex = BitIndex(value)
    }
    val WINDOW_BITS: Wrapping<SizeT> = Wrapping(5u.toUsize())
    fun limbsWindow5SplitWindow(lowerLimb: Limb, higherLimb: Limb, indexWithinWord: BitIndex): Window = fold5BitWindowsExternLimbsWindow5SplitWindow(lowerLimb, higherLimb, indexWithinWord.value.value.toULong())

    fun limbsWindow5UnsplitWindow(limb: Limb, indexWithinWord: BitIndex): Window = fold5BitWindowsExternLimbsWindow5UnsplitWindow(limb, indexWithinWord.value.value.toULong())
    val numLimbs = limbs.size.toUsize()
    val windowLowBit =
        run {
            val numWholeWindows = (numLimbs * LIMB_BITS) / 5u
            var leadingBits = (numLimbs * LIMB_BITS) - (numWholeWindows * 5u)
            if (leadingBits == 0u.toUsize()) {
                leadingBits = WINDOW_BITS.value
            }
            BitIndex(Wrapping(LIMB_BITS - leadingBits))
        }
    val initialValue =
        run {
            val leadingPartialWindow = limbsWindow5SplitWindow(limbs.firstOrNull()!!, 0uL, windowLowBit)
            windowLowBit.value = Wrapping(windowLowBit.value.value - WINDOW_BITS.value)
            init(leadingPartialWindow)
        }
    var lowLimb = (0.toULong())
    return limbs.fold(initialValue, { accInit, currentLimb ->
        var acc = accInit
        val higherLimb = lowLimb
        lowLimb = currentLimb
        if (windowLowBit.value.value > (LIMB_BITS - WINDOW_BITS.value)) {
            val window = limbsWindow5SplitWindow(lowLimb, higherLimb, windowLowBit)
            windowLowBit.value = Wrapping(windowLowBit.value.value - WINDOW_BITS.value)
            acc = fold(acc, window)
        }
        while (windowLowBit.value.value < LIMB_BITS) {
            val window1 = limbsWindow5UnsplitWindow(lowLimb, windowLowBit)
            // The loop exits when this subtraction underflows, causing `windowLowBit` to
            // wrap around to a very large value.
            windowLowBit.value = Wrapping(windowLowBit.value.value - WINDOW_BITS.value)
            acc = fold(acc, window1)
        }
        windowLowBit.value = Wrapping(windowLowBit.value.value + LIMB_BITS)
        // "Fix" the underflow.
        acc
    })
}

internal expect fun fold5BitWindowsExternLimbsWindow5SplitWindow(lowerLimb: Limb, higherLimb: Limb, indexWithinWord: ULong): Window

internal expect fun fold5BitWindowsExternLimbsWindow5UnsplitWindow(limb: Limb, indexWithinWord: ULong): Window

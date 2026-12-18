@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.limb

private object LimbAllocMainJniBridge {
    init {
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringLimbAllocMainFold5BitWindowsExternLimbsWindow5SplitWindow(lowerLimb: Long, higherLimb: Long, indexWithinWord: Long): Long

    @JvmStatic
    external fun ringLimbAllocMainFold5BitWindowsExternLimbsWindow5UnsplitWindow(limb: Long, indexWithinWord: Long): Long
}

internal actual fun fold5BitWindowsExternLimbsWindow5SplitWindow(lowerLimb: Limb, higherLimb: Limb, indexWithinWord: ULong): Window =
    LimbAllocMainJniBridge.ringLimbAllocMainFold5BitWindowsExternLimbsWindow5SplitWindow(lowerLimb.toLong(), higherLimb.toLong(), indexWithinWord.toLong()).toULong()

internal actual fun fold5BitWindowsExternLimbsWindow5UnsplitWindow(limb: Limb, indexWithinWord: ULong): Window =
    LimbAllocMainJniBridge.ringLimbAllocMainFold5BitWindowsExternLimbsWindow5UnsplitWindow(limb.toLong(), indexWithinWord.toLong()).toULong()

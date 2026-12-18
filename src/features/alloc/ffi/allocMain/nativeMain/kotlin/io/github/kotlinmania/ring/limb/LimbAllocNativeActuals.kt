@file:OptIn(ExperimentalForeignApi::class, ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.limb.cinterop.ringLimbAllocMainFold5BitWindowsExternLimbsWindow5SplitWindow
import io.github.kotlinmania.ring.limb.cinterop.ringLimbAllocMainFold5BitWindowsExternLimbsWindow5UnsplitWindow
import kotlinx.cinterop.ExperimentalForeignApi

internal actual fun fold5BitWindowsExternLimbsWindow5SplitWindow(lowerLimb: Limb, higherLimb: Limb, indexWithinWord: ULong): Window =
    ringLimbAllocMainFold5BitWindowsExternLimbsWindow5SplitWindow(lowerLimb, higherLimb, indexWithinWord)

internal actual fun fold5BitWindowsExternLimbsWindow5UnsplitWindow(limb: Limb, indexWithinWord: ULong): Window =
    ringLimbAllocMainFold5BitWindowsExternLimbsWindow5UnsplitWindow(limb, indexWithinWord)

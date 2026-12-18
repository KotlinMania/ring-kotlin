@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.limb

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.slice.get

private object LimbJniBridge {
    init {
        loadNativeLibrary()
    }

    private fun loadNativeLibrary() {
        val osRaw = System.getProperty("os.name", "").lowercase()
        val archRaw = System.getProperty("os.arch", "").lowercase()
        val hostPlatform =
            when {
                osRaw.contains("win") -> "windows"
                osRaw.contains("mac") || osRaw.contains("darwin") -> "macos"
                else -> "linux"
            }
        val hostArch =
            when {
                archRaw == "aarch64" || archRaw == "arm64" -> "aarch64"
                archRaw == "amd64" || archRaw == "x86_64" -> "x86_64"
                else -> archRaw
            }
        val libFileName =
            when (hostPlatform) {
                "windows" -> "ring_jni.dll"
                "macos" -> "libring_jni.dylib"
                else -> "libring_jni.so"
            }
        val pathSep = System.getProperty("path.separator", ":")
        val libPathProp = System.getProperty("java.library.path", "")
        for (dirEntry in libPathProp.split(pathSep)) {
            if (dirEntry.isEmpty()) continue
            val candidate = java.io.File(dirEntry, libFileName)
            if (candidate.isFile) {
                System.load(candidate.absolutePath)
                return
            }
        }
        val preferDebug =
            System.getProperty("kotlinmania.ffi.debug", "").equals("true", ignoreCase = true) ||
                System.getenv("KOTLINMANIA_FFI_DEBUG").let { it == "1" || it.equals("true", ignoreCase = true) }
        val resourcePaths =
            if (preferDebug) {
                listOf(
                    "io/github/kotlinmania/ring/native/$hostPlatform-$hostArch/debug/$libFileName",
                    "io/github/kotlinmania/ring/native/$hostPlatform-$hostArch/$libFileName",
                )
            } else {
                listOf(
                    "io/github/kotlinmania/ring/native/$hostPlatform-$hostArch/$libFileName",
                    "io/github/kotlinmania/ring/native/$hostPlatform-$hostArch/debug/$libFileName",
                )
            }
        val stream =
            resourcePaths.firstNotNullOfOrNull { path ->
                LimbJniBridge::class.java.classLoader?.getResourceAsStream(path)
            }
        if (stream != null) {
            val suffix = "." + libFileName.substringAfterLast('.')
            val extracted =
                java.nio.file.Files
                    .createTempFile("ring_jni-", suffix)
                    .toFile()
            extracted.deleteOnExit()
            stream.use { input ->
                extracted.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            System.load(extracted.absolutePath)
            return
        }
        System.loadLibrary("ring_jni")
    }

    @JvmStatic
    external fun ringLimbLimbsLessThanLimbsExternLimbsLessThan(a1: Long, b1: Long, numLimbs: Long): Long

    @JvmStatic
    external fun ringLimbLimbIsZeroExternLimbIsZero(limb1: Long): Long

    @JvmStatic
    external fun ringLimbLimbsReduceOnceExternLimbsReduceOnce(r1: Long, m1: Long, numLimbs: Long)

    @JvmStatic
    external fun ringLimbLimbsAddAssignModExternLimbsAddMod(r: Long, a1: Long, b1: Long, m1: Long, numLimbs: Long)

    @JvmStatic
    external fun ringLimbLimbsDoubleModExternLimbsShlMod(r1: Long, a: Long, m1: Long, numLimbs: Long)

    @JvmStatic
    external fun ringLimbLimbShr(a: Long, shift: Long): Long
}

internal actual fun limbsLessThanLimbsExternLimbsLessThan(a1: ConstPtr, b1: ConstPtr, numLimbs: NonZeroSizeT): LimbMask =
    LimbMask(LimbJniBridge.ringLimbLimbsLessThanLimbsExternLimbsLessThan(a1.rawAddress, b1.rawAddress, numLimbs.get().toLong()).toULong())

internal actual fun limbIsZeroExternLimbIsZero(limb1: Limb): LimbMask =
    LimbMask(LimbJniBridge.ringLimbLimbIsZeroExternLimbIsZero(limb1.toLong()).toULong())

internal actual fun limbsReduceOnceExternLimbsReduceOnce(r1: MutPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    LimbJniBridge.ringLimbLimbsReduceOnceExternLimbsReduceOnce(r1.rawAddress, m1.rawAddress, numLimbs.get().toLong())
}

internal actual fun limbsAddAssignModExternLimbsAddMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    LimbJniBridge.ringLimbLimbsAddAssignModExternLimbsAddMod(r.rawAddress, a1.rawAddress, b1.rawAddress, m1.rawAddress, numLimbs.get().toLong())
}

internal actual fun limbsDoubleModExternLimbsShlMod(r1: MutPtr, a: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    LimbJniBridge.ringLimbLimbsDoubleModExternLimbsShlMod(r1.rawAddress, a.rawAddress, m1.rawAddress, numLimbs.get().toLong())
}

public actual fun limbShr(a: Limb, shift: SizeT): Limb =
    LimbJniBridge.ringLimbLimbShr(a.toLong(), shift.toLong()).toULong()

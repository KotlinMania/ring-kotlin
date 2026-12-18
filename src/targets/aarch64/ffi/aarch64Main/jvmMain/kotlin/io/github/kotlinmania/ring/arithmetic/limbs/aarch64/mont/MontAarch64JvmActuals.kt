@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.arithmetic.limbs.aarch64.mont

import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object ArithmeticLimbsAarch64MontAarch64mainJniBridge {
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
                ArithmeticLimbsAarch64MontAarch64mainJniBridge::class.java.classLoader?.getResourceAsStream(path)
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
    external fun ringArithmeticLimbsAarch64MontAarch64mainSqrMont5ExternBnSqr8xMont(rp: Long, ap: Long, apAgain: Long, np: Long, n01: Long, num: Long)
}

internal actual fun sqrMont5ExternBnSqr8xMont(rp: MutPtr, ap: ConstPtr, apAgain: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        ArithmeticLimbsAarch64MontAarch64mainJniBridge.ringArithmeticLimbsAarch64MontAarch64mainSqrMont5ExternBnSqr8xMont(rp.rawAddress, ap.rawAddress, apAgain.rawAddress, np.rawAddress, n01Addr, num.get().toLong())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.digest.sha2.sha232

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object DigestSha2Sha232X8664mainJniBridge {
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
                DigestSha2Sha232X8664mainJniBridge::class.java.classLoader?.getResourceAsStream(path)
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
    external fun ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderNohw(state1: Long, data1: Long, num: Long)

    @JvmStatic
    external fun ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderSsse3(state1: Long, data1: Long, num: Long)

    @JvmStatic
    external fun ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderAvx(state1: Long, data1: Long, num: Long)

    @JvmStatic
    external fun ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderHw(state1: Long, data1: Long, num: Long)
}

internal actual fun blockDataOrder32ExternSha256BlockDataOrderNohw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    DigestSha2Sha232X8664mainJniBridge.ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderNohw(state1.rawAddress, data1.rawAddress, num.get().toLong())
}

internal actual fun blockDataOrder32ExternSha256BlockDataOrderSsse3(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    DigestSha2Sha232X8664mainJniBridge.ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderSsse3(state1.rawAddress, data1.rawAddress, num.get().toLong())
}

internal actual fun blockDataOrder32ExternSha256BlockDataOrderAvx(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    DigestSha2Sha232X8664mainJniBridge.ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderAvx(state1.rawAddress, data1.rawAddress, num.get().toLong())
}

internal actual fun blockDataOrder32ExternSha256BlockDataOrderHw(state1: MutPtr, data1: ConstPtr, num: NonZeroSizeT) {
    DigestSha2Sha232X8664mainJniBridge.ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderHw(state1.rawAddress, data1.rawAddress, num.get().toLong())
}

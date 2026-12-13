@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.signing

import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts

private object EcCurve25519Ed25519SigningJniBridge {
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
                EcCurve25519Ed25519SigningJniBridge::class.java.classLoader?.getResourceAsStream(path)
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
    external fun ringEcCurve25519Ed25519SigningSignExternX25519ScMuladd(s: Long, a: Long, b: Long, c: Long)
}

internal actual fun signExternX25519ScMuladd(s: UByteArray, a: Scalar, b: Scalar, c: Scalar) {
    val sLayout = PrimitiveArrayLayouts.uByteArray(s.size)
    val sSize = maxOf(1L, sLayout.sizeBytes)
    val sAlign = maxOf(1L, sLayout.alignBytes)
    var sAddr = 0L
    val aValue = a.value
    val aLayout = PrimitiveArrayLayouts.uByteArray(aValue.size)
    val aSize = maxOf(1L, aLayout.sizeBytes)
    val aAlign = maxOf(1L, aLayout.alignBytes)
    var aAddr = 0L
    val bValue = b.value
    val bLayout = PrimitiveArrayLayouts.uByteArray(bValue.size)
    val bSize = maxOf(1L, bLayout.sizeBytes)
    val bAlign = maxOf(1L, bLayout.alignBytes)
    var bAddr = 0L
    val cValue = c.value
    val cLayout = PrimitiveArrayLayouts.uByteArray(cValue.size)
    val cSize = maxOf(1L, cLayout.sizeBytes)
    val cAlign = maxOf(1L, cLayout.alignBytes)
    var cAddr = 0L
    try {
        sAddr = kmAlloc(sSize, sAlign)
        sLayout.writeNative(sAddr, s)
        aAddr = kmAlloc(aSize, aAlign)
        aLayout.writeNative(aAddr, aValue)
        bAddr = kmAlloc(bSize, bAlign)
        bLayout.writeNative(bAddr, bValue)
        cAddr = kmAlloc(cSize, cAlign)
        cLayout.writeNative(cAddr, cValue)
        EcCurve25519Ed25519SigningJniBridge.ringEcCurve25519Ed25519SigningSignExternX25519ScMuladd(sAddr, aAddr, bAddr, cAddr)
        val sAfter = sLayout.readNative(sAddr)
        sAfter.copyInto(s)
    } finally {
        if (cAddr != 0L) kmDealloc(cAddr, cSize, cAlign)
        if (bAddr != 0L) kmDealloc(bAddr, bSize, bAlign)
        if (aAddr != 0L) kmDealloc(aAddr, aSize, aAlign)
        if (sAddr != 0L) kmDealloc(sAddr, sSize, sAlign)
    }
}

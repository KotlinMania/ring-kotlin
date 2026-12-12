@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

private object EcCurve25519X25519JniBridge {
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
                EcCurve25519X25519JniBridge::class.java.classLoader?.getResourceAsStream(path)
            }
        if (stream != null) {
            val suffix = "." + libFileName.substringAfterLast('.')
            val extracted = java.nio.file.Files.createTempFile("ring_jni-", suffix).toFile()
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
    external fun ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut: Long, privateKey1: Long, useAdx: Int)

    @JvmStatic
    external fun ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(out2: Long, scalar1: Long, point1: Long)

    @JvmStatic
    external fun ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(out2: Long, scalar1: Long, point1: Long)
}

internal actual fun x25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut: PublicKey, privateKey1: ConstPtr, useAdx: CInt) {
    EcCurve25519X25519JniBridge.ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut.rawAddress, privateKey1.rawAddress, useAdx)
}

internal actual fun scalarMultExternX25519ScalarMultGenericMasked(out2: EncodedPoint, scalar1: ConstPtr, point1: ConstPtr) {
    EcCurve25519X25519JniBridge.ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(out2.rawAddress, scalar1.rawAddress, point1.rawAddress)
}

internal actual fun scalarMultExternX25519ScalarMultAdx(out2: EncodedPoint, scalar1: ConstPtr, point1: ConstPtr) {
    EcCurve25519X25519JniBridge.ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(out2.rawAddress, scalar1.rawAddress, point1.rawAddress)
}

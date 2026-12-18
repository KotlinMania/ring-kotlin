@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.ring.ec.curve25519.scalar.MaskedScalar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts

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
    external fun ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut: Long, privateKey1: Long, useAdx: Int)

    @JvmStatic
    external fun ringEcCurve25519X25519X25519ScalarMultGenericMasked(out: Long, scalar: Long, point: Long)
}

internal actual fun x25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut: PublicKey, privateKey1: PrivateKey, useAdx: CInt) {
    val publicKeyOutLayout = PrimitiveArrayLayouts.uByteArray(publicKeyOut.size)
    val publicKeyOutSize = maxOf(1L, publicKeyOutLayout.sizeBytes)
    val publicKeyOutAlign = maxOf(1L, publicKeyOutLayout.alignBytes)
    var publicKeyOutAddr = 0L
    val privateKey1Value = privateKey1.value
    val privateKey1Layout = PrimitiveArrayLayouts.uByteArray(privateKey1Value.size)
    val privateKey1Size = maxOf(1L, privateKey1Layout.sizeBytes)
    val privateKey1Align = maxOf(1L, privateKey1Layout.alignBytes)
    var privateKey1Addr = 0L
    try {
        publicKeyOutAddr = kmAlloc(publicKeyOutSize, publicKeyOutAlign)
        publicKeyOutLayout.writeNative(publicKeyOutAddr, publicKeyOut)
        privateKey1Addr = kmAlloc(privateKey1Size, privateKey1Align)
        privateKey1Layout.writeNative(privateKey1Addr, privateKey1Value)
        EcCurve25519X25519JniBridge.ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOutAddr, privateKey1Addr, useAdx.toInt())
        val publicKeyOutAfter = publicKeyOutLayout.readNative(publicKeyOutAddr)
        publicKeyOutAfter.copyInto(publicKeyOut)
    } finally {
        if (privateKey1Addr != 0L) kmDealloc(privateKey1Addr, privateKey1Size, privateKey1Align)
        if (publicKeyOutAddr != 0L) kmDealloc(publicKeyOutAddr, publicKeyOutSize, publicKeyOutAlign)
    }
}

public actual fun x25519ScalarMultGenericMasked(out: EncodedPoint, scalar: MaskedScalar, point: EncodedPoint) {
    val outLayout = PrimitiveArrayLayouts.uByteArray(out.size)
    val outSize = maxOf(1L, outLayout.sizeBytes)
    val outAlign = maxOf(1L, outLayout.alignBytes)
    var outAddr = 0L
    val scalarValue = scalar.value
    val scalarLayout = PrimitiveArrayLayouts.uByteArray(scalarValue.size)
    val scalarSize = maxOf(1L, scalarLayout.sizeBytes)
    val scalarAlign = maxOf(1L, scalarLayout.alignBytes)
    var scalarAddr = 0L
    val pointLayout = PrimitiveArrayLayouts.uByteArray(point.size)
    val pointSize = maxOf(1L, pointLayout.sizeBytes)
    val pointAlign = maxOf(1L, pointLayout.alignBytes)
    var pointAddr = 0L
    try {
        outAddr = kmAlloc(outSize, outAlign)
        outLayout.writeNative(outAddr, out)
        scalarAddr = kmAlloc(scalarSize, scalarAlign)
        scalarLayout.writeNative(scalarAddr, scalarValue)
        pointAddr = kmAlloc(pointSize, pointAlign)
        pointLayout.writeNative(pointAddr, point)
        EcCurve25519X25519JniBridge.ringEcCurve25519X25519X25519ScalarMultGenericMasked(outAddr, scalarAddr, pointAddr)
        val outAfter = outLayout.readNative(outAddr)
        outAfter.copyInto(out)
    } finally {
        if (pointAddr != 0L) kmDealloc(pointAddr, pointSize, pointAlign)
        if (scalarAddr != 0L) kmDealloc(scalarAddr, scalarSize, scalarAlign)
        if (outAddr != 0L) kmDealloc(outAddr, outSize, outAlign)
    }
}

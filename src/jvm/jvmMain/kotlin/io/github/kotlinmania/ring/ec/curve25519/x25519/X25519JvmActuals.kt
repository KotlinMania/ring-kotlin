@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.ring.ec.curve25519.scalar.MaskedScalar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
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
    external fun ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(out2: Long, scalar1: Long, point1: Long)

    @JvmStatic
    external fun ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(out2: Long, scalar1: Long, point1: Long)
}

internal actual fun x25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut: PublicKey, privateKey1: ConstPtr, useAdx: CInt) {
    val publicKeyOutLayout = PrimitiveArrayLayouts.uByteArray(publicKeyOut.size)
    val publicKeyOutSize = maxOf(1L, publicKeyOutLayout.sizeBytes)
    val publicKeyOutAlign = maxOf(1L, publicKeyOutLayout.alignBytes)
    var publicKeyOutAddr = 0L
    try {
        publicKeyOutAddr = kmAlloc(publicKeyOutSize, publicKeyOutAlign)
        publicKeyOutLayout.writeNative(publicKeyOutAddr, publicKeyOut)
        EcCurve25519X25519JniBridge.ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOutAddr, privateKey1.rawAddress, useAdx)
        val publicKeyOutAfter = publicKeyOutLayout.readNative(publicKeyOutAddr)
        publicKeyOutAfter.copyInto(publicKeyOut)
    } finally {
        if (publicKeyOutAddr != 0L) kmDealloc(publicKeyOutAddr, publicKeyOutSize, publicKeyOutAlign)
    }
}

internal actual fun scalarMultExternX25519ScalarMultGenericMasked(out2: EncodedPoint, scalar1: MaskedScalar, point1: EncodedPoint) {
    val out2Layout = PrimitiveArrayLayouts.uByteArray(out2.size)
    val out2Size = maxOf(1L, out2Layout.sizeBytes)
    val out2Align = maxOf(1L, out2Layout.alignBytes)
    var out2Addr = 0L
    val scalar1Value = scalar1.value
    val scalar1Layout = PrimitiveArrayLayouts.uByteArray(scalar1Value.size)
    val scalar1Size = maxOf(1L, scalar1Layout.sizeBytes)
    val scalar1Align = maxOf(1L, scalar1Layout.alignBytes)
    var scalar1Addr = 0L
    val point1Layout = PrimitiveArrayLayouts.uByteArray(point1.size)
    val point1Size = maxOf(1L, point1Layout.sizeBytes)
    val point1Align = maxOf(1L, point1Layout.alignBytes)
    var point1Addr = 0L
    try {
        out2Addr = kmAlloc(out2Size, out2Align)
        out2Layout.writeNative(out2Addr, out2)
        scalar1Addr = kmAlloc(scalar1Size, scalar1Align)
        scalar1Layout.writeNative(scalar1Addr, scalar1Value)
        point1Addr = kmAlloc(point1Size, point1Align)
        point1Layout.writeNative(point1Addr, point1)
        EcCurve25519X25519JniBridge.ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(out2Addr, scalar1Addr, point1Addr)
        val out2After = out2Layout.readNative(out2Addr)
        out2After.copyInto(out2)
    } finally {
        if (point1Addr != 0L) kmDealloc(point1Addr, point1Size, point1Align)
        if (scalar1Addr != 0L) kmDealloc(scalar1Addr, scalar1Size, scalar1Align)
        if (out2Addr != 0L) kmDealloc(out2Addr, out2Size, out2Align)
    }
}

internal actual fun scalarMultExternX25519ScalarMultAdx(out2: EncodedPoint, scalar1: MaskedScalar, point1: EncodedPoint) {
    val out2Layout = PrimitiveArrayLayouts.uByteArray(out2.size)
    val out2Size = maxOf(1L, out2Layout.sizeBytes)
    val out2Align = maxOf(1L, out2Layout.alignBytes)
    var out2Addr = 0L
    val scalar1Value = scalar1.value
    val scalar1Layout = PrimitiveArrayLayouts.uByteArray(scalar1Value.size)
    val scalar1Size = maxOf(1L, scalar1Layout.sizeBytes)
    val scalar1Align = maxOf(1L, scalar1Layout.alignBytes)
    var scalar1Addr = 0L
    val point1Layout = PrimitiveArrayLayouts.uByteArray(point1.size)
    val point1Size = maxOf(1L, point1Layout.sizeBytes)
    val point1Align = maxOf(1L, point1Layout.alignBytes)
    var point1Addr = 0L
    try {
        out2Addr = kmAlloc(out2Size, out2Align)
        out2Layout.writeNative(out2Addr, out2)
        scalar1Addr = kmAlloc(scalar1Size, scalar1Align)
        scalar1Layout.writeNative(scalar1Addr, scalar1Value)
        point1Addr = kmAlloc(point1Size, point1Align)
        point1Layout.writeNative(point1Addr, point1)
        EcCurve25519X25519JniBridge.ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(out2Addr, scalar1Addr, point1Addr)
        val out2After = out2Layout.readNative(out2Addr)
        out2After.copyInto(out2)
    } finally {
        if (point1Addr != 0L) kmDealloc(point1Addr, point1Size, point1Align)
        if (scalar1Addr != 0L) kmDealloc(scalar1Addr, scalar1Size, scalar1Align)
        if (out2Addr != 0L) kmDealloc(out2Addr, out2Size, out2Align)
    }
}

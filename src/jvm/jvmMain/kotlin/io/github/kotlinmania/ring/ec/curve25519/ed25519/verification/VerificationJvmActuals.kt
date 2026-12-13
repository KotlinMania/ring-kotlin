@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.verification

import io.github.kotlinmania.ring.ec.curve25519.ops.ExtPoint
import io.github.kotlinmania.ring.ec.curve25519.ops.Point
import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts

private object EcCurve25519Ed25519VerificationJniBridge {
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
                EcCurve25519Ed25519VerificationJniBridge::class.java.classLoader?.getResourceAsStream(path)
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
    external fun ringEcCurve25519Ed25519VerificationX25519GeDoubleScalarmultVartime(r: Long, aCoeff: Long, a: Long, bCoeff: Long)
}

public actual fun x25519GeDoubleScalarmultVartime(r: Point, aCoeff: Scalar, a: ExtPoint, bCoeff: Scalar) {
    val rLayout = Point.typeLayout()
    val rSize = maxOf(1L, rLayout.sizeBytes)
    val rAlign = maxOf(1L, rLayout.alignBytes)
    var rAddr = 0L
    val aCoeffValue = aCoeff.value
    val aCoeffLayout = PrimitiveArrayLayouts.uByteArray(aCoeffValue.size)
    val aCoeffSize = maxOf(1L, aCoeffLayout.sizeBytes)
    val aCoeffAlign = maxOf(1L, aCoeffLayout.alignBytes)
    var aCoeffAddr = 0L
    val aLayout = ExtPoint.typeLayout()
    val aSize = maxOf(1L, aLayout.sizeBytes)
    val aAlign = maxOf(1L, aLayout.alignBytes)
    var aAddr = 0L
    val bCoeffValue = bCoeff.value
    val bCoeffLayout = PrimitiveArrayLayouts.uByteArray(bCoeffValue.size)
    val bCoeffSize = maxOf(1L, bCoeffLayout.sizeBytes)
    val bCoeffAlign = maxOf(1L, bCoeffLayout.alignBytes)
    var bCoeffAddr = 0L
    try {
        rAddr = kmAlloc(rSize, rAlign)
        rLayout.writeNative(rAddr, r)
        aCoeffAddr = kmAlloc(aCoeffSize, aCoeffAlign)
        aCoeffLayout.writeNative(aCoeffAddr, aCoeffValue)
        aAddr = kmAlloc(aSize, aAlign)
        aLayout.writeNative(aAddr, a)
        bCoeffAddr = kmAlloc(bCoeffSize, bCoeffAlign)
        bCoeffLayout.writeNative(bCoeffAddr, bCoeffValue)
        EcCurve25519Ed25519VerificationJniBridge.ringEcCurve25519Ed25519VerificationX25519GeDoubleScalarmultVartime(rAddr, aCoeffAddr, aAddr, bCoeffAddr)
        val rAfter = rLayout.readNative(rAddr)
        r.x = rAfter.x
        r.y = rAfter.y
        r.z = rAfter.z
    } finally {
        if (bCoeffAddr != 0L) kmDealloc(bCoeffAddr, bCoeffSize, bCoeffAlign)
        if (aAddr != 0L) kmDealloc(aAddr, aSize, aAlign)
        if (aCoeffAddr != 0L) kmDealloc(aCoeffAddr, aCoeffSize, aCoeffAlign)
        if (rAddr != 0L) kmDealloc(rAddr, rSize, rAlign)
    }
}

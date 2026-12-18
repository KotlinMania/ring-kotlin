@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.bb

import io.github.kotlinmania.ring.bb.boolmask.BoolMask
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmAllocZeroed
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.result.Result

private object BbCommonTestJniBridge {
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
                BbCommonTestJniBridge::class.java.classLoader?.getResourceAsStream(path)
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
    external fun ringBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain(kmRetAddr: Long)

    @JvmStatic
    external fun ringBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dst: Long, src: Long, b: Long)

    @JvmStatic
    external fun ringBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dst: Long, src: Long, b: Long)
}

internal actual fun testConstantTimeExternBsslConstantTimeTestMain(): io.github.kotlinmania.ring.bssl.Result {
    val kmRetLayout =
        io.github.kotlinmania.ring.bssl.Result
            .typeLayout()
    val kmRetSize = maxOf(1L, kmRetLayout.sizeBytes)
    val kmRetAlign = maxOf(1L, kmRetLayout.alignBytes)
    var kmRetAddr = 0L
    try {
        kmRetAddr = kmAllocZeroed(kmRetSize, kmRetAlign)
        BbCommonTestJniBridge.ringBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain(kmRetAddr)
        return io.github.kotlinmania.ring.bssl
            .Result(kmRetLayout.readNative(kmRetAddr).value)
    } finally {
        if (kmRetAddr != 0L) kmDealloc(kmRetAddr, kmRetSize, kmRetAlign)
    }
}

internal actual fun constantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dst: UByteArray, src: UByteArray, b: BoolMask) {
    val dstLayout = PrimitiveArrayLayouts.uByteArray(dst.size)
    val dstSize = maxOf(1L, dstLayout.sizeBytes)
    val dstAlign = maxOf(1L, dstLayout.alignBytes)
    var dstAddr = 0L
    val srcLayout = PrimitiveArrayLayouts.uByteArray(src.size)
    val srcSize = maxOf(1L, srcLayout.sizeBytes)
    val srcAlign = maxOf(1L, srcLayout.alignBytes)
    var srcAddr = 0L
    try {
        dstAddr = kmAlloc(dstSize, dstAlign)
        dstLayout.writeNative(dstAddr, dst)
        srcAddr = kmAlloc(srcSize, srcAlign)
        srcLayout.writeNative(srcAddr, src)
        BbCommonTestJniBridge.ringBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dstAddr, srcAddr, b.value.toLong())
        val dstAfter = dstLayout.readNative(dstAddr)
        dstAfter.copyInto(dst)
    } finally {
        if (srcAddr != 0L) kmDealloc(srcAddr, srcSize, srcAlign)
        if (dstAddr != 0L) kmDealloc(dstAddr, dstSize, dstAlign)
    }
}

internal actual fun constantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dst: UByteArray, src: UByteArray, b: BoolMask) {
    val dstLayout = PrimitiveArrayLayouts.uByteArray(dst.size)
    val dstSize = maxOf(1L, dstLayout.sizeBytes)
    val dstAlign = maxOf(1L, dstLayout.alignBytes)
    var dstAddr = 0L
    val srcLayout = PrimitiveArrayLayouts.uByteArray(src.size)
    val srcSize = maxOf(1L, srcLayout.sizeBytes)
    val srcAlign = maxOf(1L, srcLayout.alignBytes)
    var srcAddr = 0L
    try {
        dstAddr = kmAlloc(dstSize, dstAlign)
        dstLayout.writeNative(dstAddr, dst)
        srcAddr = kmAlloc(srcSize, srcAlign)
        srcLayout.writeNative(srcAddr, src)
        BbCommonTestJniBridge.ringBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dstAddr, srcAddr, b.value.toLong())
        val dstAfter = dstLayout.readNative(dstAddr)
        dstAfter.copyInto(dst)
    } finally {
        if (srcAddr != 0L) kmDealloc(srcAddr, srcSize, srcAlign)
        if (dstAddr != 0L) kmDealloc(dstAddr, dstSize, dstAlign)
    }
}

@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.poly1305.ffifallback

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

private object AeadPoly1305FfiFallbackJniBridge {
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
                AeadPoly1305FfiFallbackJniBridge::class.java.classLoader?.getResourceAsStream(path)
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
    external fun ringAeadPoly1305FfiFallbackNewContextExternCryptoPoly1305Init(state: Long, key: Long)

    @JvmStatic
    external fun ringAeadPoly1305FfiFallbackUpdateInternalExternCryptoPoly1305Update(state: Long, input1: Long, inLen: Long)

    @JvmStatic
    external fun ringAeadPoly1305FfiFallbackFinishExternCryptoPoly1305Finish(statep: Long, mac: Long)
}

internal actual fun newContextExternCryptoPoly1305Init(state: Poly1305StateSt, key: UByteArray) {
    val stateLayout = Poly1305StateSt.TYPE_LAYOUT
    val stateSize = maxOf(1L, stateLayout.sizeBytes)
    val stateAlign = maxOf(1L, stateLayout.alignBytes)
    var stateAddr = 0L
    val keyLayout = PrimitiveArrayLayouts.uByteArray(key.size)
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    try {
        stateAddr = kmAlloc(stateSize, stateAlign)
        stateLayout.writeNative(stateAddr, state)
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        AeadPoly1305FfiFallbackJniBridge.ringAeadPoly1305FfiFallbackNewContextExternCryptoPoly1305Init(stateAddr, keyAddr)
        val stateAfter = stateLayout.readNative(stateAddr)
        state.r0 = stateAfter.r0
        state.r1 = stateAfter.r1
        state.r2 = stateAfter.r2
        state.r3 = stateAfter.r3
        state.r4 = stateAfter.r4
        state.s1 = stateAfter.s1
        state.s2 = stateAfter.s2
        state.s3 = stateAfter.s3
        state.s4 = stateAfter.s4
        state.h0 = stateAfter.h0
        state.h1 = stateAfter.h1
        state.h2 = stateAfter.h2
        state.h3 = stateAfter.h3
        state.h4 = stateAfter.h4
        state.key = stateAfter.key
    } finally {
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
        if (stateAddr != 0L) kmDealloc(stateAddr, stateSize, stateAlign)
    }
}

internal actual fun updateInternalExternCryptoPoly1305Update(state: Poly1305StateSt, input1: ConstPtr, inLen: NonZeroSizeT) {
    val stateLayout = Poly1305StateSt.TYPE_LAYOUT
    val stateSize = maxOf(1L, stateLayout.sizeBytes)
    val stateAlign = maxOf(1L, stateLayout.alignBytes)
    var stateAddr = 0L
    try {
        stateAddr = kmAlloc(stateSize, stateAlign)
        stateLayout.writeNative(stateAddr, state)
        AeadPoly1305FfiFallbackJniBridge.ringAeadPoly1305FfiFallbackUpdateInternalExternCryptoPoly1305Update(stateAddr, input1.rawAddress, inLen.get().toLong())
        val stateAfter = stateLayout.readNative(stateAddr)
        state.r0 = stateAfter.r0
        state.r1 = stateAfter.r1
        state.r2 = stateAfter.r2
        state.r3 = stateAfter.r3
        state.r4 = stateAfter.r4
        state.s1 = stateAfter.s1
        state.s2 = stateAfter.s2
        state.s3 = stateAfter.s3
        state.s4 = stateAfter.s4
        state.h0 = stateAfter.h0
        state.h1 = stateAfter.h1
        state.h2 = stateAfter.h2
        state.h3 = stateAfter.h3
        state.h4 = stateAfter.h4
        state.key = stateAfter.key
    } finally {
        if (stateAddr != 0L) kmDealloc(stateAddr, stateSize, stateAlign)
    }
}

internal actual fun finishExternCryptoPoly1305Finish(statep: Poly1305StateSt, mac: UByteArray) {
    val statepLayout = Poly1305StateSt.TYPE_LAYOUT
    val statepSize = maxOf(1L, statepLayout.sizeBytes)
    val statepAlign = maxOf(1L, statepLayout.alignBytes)
    var statepAddr = 0L
    val macLayout = PrimitiveArrayLayouts.uByteArray(mac.size)
    val macSize = maxOf(1L, macLayout.sizeBytes)
    val macAlign = maxOf(1L, macLayout.alignBytes)
    var macAddr = 0L
    try {
        statepAddr = kmAlloc(statepSize, statepAlign)
        statepLayout.writeNative(statepAddr, statep)
        macAddr = kmAlloc(macSize, macAlign)
        macLayout.writeNative(macAddr, mac)
        AeadPoly1305FfiFallbackJniBridge.ringAeadPoly1305FfiFallbackFinishExternCryptoPoly1305Finish(statepAddr, macAddr)
        val statepAfter = statepLayout.readNative(statepAddr)
        statep.r0 = statepAfter.r0
        statep.r1 = statepAfter.r1
        statep.r2 = statepAfter.r2
        statep.r3 = statepAfter.r3
        statep.r4 = statepAfter.r4
        statep.s1 = statepAfter.s1
        statep.s2 = statepAfter.s2
        statep.s3 = statepAfter.s3
        statep.s4 = statepAfter.s4
        statep.h0 = statepAfter.h0
        statep.h1 = statepAfter.h1
        statep.h2 = statepAfter.h2
        statep.h3 = statepAfter.h3
        statep.h4 = statepAfter.h4
        statep.key = statepAfter.key
        val macAfter = macLayout.readNative(macAddr)
        macAfter.copyInto(mac)
    } finally {
        if (macAddr != 0L) kmDealloc(macAddr, macSize, macAlign)
        if (statepAddr != 0L) kmDealloc(statepAddr, statepSize, statepAlign)
    }
}

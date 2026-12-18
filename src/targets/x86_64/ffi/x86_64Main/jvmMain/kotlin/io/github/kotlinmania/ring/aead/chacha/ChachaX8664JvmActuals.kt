@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha

import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object AeadChachaX8664mainJniBridge {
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
                AeadChachaX8664mainJniBridge::class.java.classLoader?.getResourceAsStream(path)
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
    external fun ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Avx2(out: Long, input: Long, inLen: Long, key: Long, counter1: Long)

    @JvmStatic
    external fun ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Ssse34x(out: Long, input: Long, inLen: Long, key: Long, counter1: Long)

    @JvmStatic
    external fun ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Nohw(out: Long, input: Long, inLen: Long, key: Long, counter1: Long)
}

internal actual fun encryptExternChaCha20Ctr32Avx2(out: MutPtr, input: ConstPtr, inLen: SizeT, key: UIntArray, counter1: Counter) {
    val keyLayout = PrimitiveArrayLayouts.uIntArray(key.size)
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    val counter1Value = counter1.value
    val counter1Layout = PrimitiveArrayLayouts.uIntArray(counter1Value.size)
    val counter1Size = maxOf(1L, counter1Layout.sizeBytes)
    val counter1Align = maxOf(1L, counter1Layout.alignBytes)
    var counter1Addr = 0L
    try {
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        counter1Addr = kmAlloc(counter1Size, counter1Align)
        counter1Layout.writeNative(counter1Addr, counter1Value)
        AeadChachaX8664mainJniBridge.ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Avx2(out.rawAddress, input.rawAddress, inLen.toLong(), keyAddr, counter1Addr)
    } finally {
        if (counter1Addr != 0L) kmDealloc(counter1Addr, counter1Size, counter1Align)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

internal actual fun encryptExternChaCha20Ctr32Ssse34x(out: MutPtr, input: ConstPtr, inLen: SizeT, key: UIntArray, counter1: Counter) {
    val keyLayout = PrimitiveArrayLayouts.uIntArray(key.size)
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    val counter1Value = counter1.value
    val counter1Layout = PrimitiveArrayLayouts.uIntArray(counter1Value.size)
    val counter1Size = maxOf(1L, counter1Layout.sizeBytes)
    val counter1Align = maxOf(1L, counter1Layout.alignBytes)
    var counter1Addr = 0L
    try {
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        counter1Addr = kmAlloc(counter1Size, counter1Align)
        counter1Layout.writeNative(counter1Addr, counter1Value)
        AeadChachaX8664mainJniBridge.ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Ssse34x(out.rawAddress, input.rawAddress, inLen.toLong(), keyAddr, counter1Addr)
    } finally {
        if (counter1Addr != 0L) kmDealloc(counter1Addr, counter1Size, counter1Align)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

internal actual fun encryptExternChaCha20Ctr32Nohw(out: MutPtr, input: ConstPtr, inLen: SizeT, key: UIntArray, counter1: Counter) {
    val keyLayout = PrimitiveArrayLayouts.uIntArray(key.size)
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    val counter1Value = counter1.value
    val counter1Layout = PrimitiveArrayLayouts.uIntArray(counter1Value.size)
    val counter1Size = maxOf(1L, counter1Layout.sizeBytes)
    val counter1Align = maxOf(1L, counter1Layout.alignBytes)
    var counter1Addr = 0L
    try {
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        counter1Addr = kmAlloc(counter1Size, counter1Align)
        counter1Layout.writeNative(counter1Addr, counter1Value)
        AeadChachaX8664mainJniBridge.ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Nohw(out.rawAddress, input.rawAddress, inLen.toLong(), keyAddr, counter1Addr)
    } finally {
        if (counter1Addr != 0L) kmDealloc(counter1Addr, counter1Size, counter1Align)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

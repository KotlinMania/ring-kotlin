@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.aes.fallback

import io.github.kotlinmania.ring.aead.aes.Block
import io.github.kotlinmania.ring.aead.aes.ffi.AesKey
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.mem.PrimitiveLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object AeadAesFallbackJniBridge {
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
                AeadAesFallbackJniBridge::class.java.classLoader?.getResourceAsStream(path)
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
    external fun ringAeadAesFallbackNewExternAesNohwSetEncryptKey(userKey: Long, bits: Long, key: Long): Int

    @JvmStatic
    external fun ringAeadAesFallbackEncryptBlockExternAesNohwEncrypt(a: Long, r: Long, key: Long)

    @JvmStatic
    external fun ringAeadAesFallbackCtr32EncryptWithinExternAesNohwCtr32EncryptBlocks(input: Long, output: Long, blocks: Long, key: Long, ivec: Long)
}

internal actual fun newExternAesNohwSetEncryptKey(userKey: ConstPtr, bits: BitLength<CInt>, key: MutPtr): CInt {
    val bitsLayout = BitLength.typeLayout<CInt>(PrimitiveLayouts.I32)
    val bitsSize = maxOf(1L, bitsLayout.sizeBytes)
    val bitsAlign = maxOf(1L, bitsLayout.alignBytes)
    var bitsAddr = 0L
    try {
        bitsAddr = kmAlloc(bitsSize, bitsAlign)
        bitsLayout.writeNative(bitsAddr, bits)
        val kmResult = AeadAesFallbackJniBridge.ringAeadAesFallbackNewExternAesNohwSetEncryptKey(userKey.rawAddress, bitsAddr, key.rawAddress)
        return kmResult
    } finally {
        if (bitsAddr != 0L) kmDealloc(bitsAddr, bitsSize, bitsAlign)
    }
}

internal actual fun encryptBlockExternAesNohwEncrypt(a: Block, r: MutPtr, key: AesKey) {
    val aLayout = PrimitiveArrayLayouts.uByteArray(a.size)
    val aSize = maxOf(1L, aLayout.sizeBytes)
    val aAlign = maxOf(1L, aLayout.alignBytes)
    var aAddr = 0L
    val keyLayout = AesKey.typeLayout()
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    try {
        aAddr = kmAlloc(aSize, aAlign)
        aLayout.writeNative(aAddr, a)
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        AeadAesFallbackJniBridge.ringAeadAesFallbackEncryptBlockExternAesNohwEncrypt(aAddr, r.rawAddress, keyAddr)
    } finally {
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
        if (aAddr != 0L) kmDealloc(aAddr, aSize, aAlign)
    }
}

internal actual fun ctr32EncryptWithinExternAesNohwCtr32EncryptBlocks(input: ConstPtr, output: MutPtr, blocks: NonZeroSizeT, key: AesKey, ivec: Counter) {
    val keyLayout = AesKey.typeLayout()
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    val ivecValue = ivec.value
    val ivecLayout = PrimitiveArrayLayouts.uByteArray(ivecValue.size)
    val ivecSize = maxOf(1L, ivecLayout.sizeBytes)
    val ivecAlign = maxOf(1L, ivecLayout.alignBytes)
    var ivecAddr = 0L
    try {
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        ivecAddr = kmAlloc(ivecSize, ivecAlign)
        ivecLayout.writeNative(ivecAddr, ivecValue)
        AeadAesFallbackJniBridge.ringAeadAesFallbackCtr32EncryptWithinExternAesNohwCtr32EncryptBlocks(input.rawAddress, output.rawAddress, blocks.get().toLong(), keyAddr, ivecAddr)
    } finally {
        if (ivecAddr != 0L) kmDealloc(ivecAddr, ivecSize, ivecAlign)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

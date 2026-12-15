@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.aesgcm.vaesclmulavx2

import io.github.kotlinmania.ring.aead.aes.ffi.AesKey
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.ptr.constptr.len
import io.github.kotlinmania.rustlang.core.ptr.mutptr.len
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len

private object AeadAesgcmVaesclmulavx2X8664mainJniBridge {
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
                AeadAesgcmVaesclmulavx2X8664mainJniBridge::class.java.classLoader?.getResourceAsStream(path)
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
    external fun ringAeadAesgcmVaesclmulavx2X8664mainSealWholeVaesClmulAvx2ExternAesGcmEncUpdateVaesAvx2(input: Long, output: Long, len: Long, key: Long, ivec: Long, htable: Long, xi: Long)

    @JvmStatic
    external fun ringAeadAesgcmVaesclmulavx2X8664mainOpenWholeVaesClmulAvx2ExternAesGcmDecUpdateVaesAvx2(input: Long, output: Long, len: Long, key: Long, ivec: Long, htable: Long, xi: Long)
}

internal actual fun sealWholeVaesClmulAvx2ExternAesGcmEncUpdateVaesAvx2(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi) {
    val keyLayout = AesKey.typeLayout()
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    val ivecValue = ivec.value
    val ivecLayout = PrimitiveArrayLayouts.uByteArray(ivecValue.size)
    val ivecSize = maxOf(1L, ivecLayout.sizeBytes)
    val ivecAlign = maxOf(1L, ivecLayout.alignBytes)
    var ivecAddr = 0L
    val htableLayout = HTable.typeLayout()
    val htableSize = maxOf(1L, htableLayout.sizeBytes)
    val htableAlign = maxOf(1L, htableLayout.alignBytes)
    var htableAddr = 0L
    val xiValue = xi.value
    val xiLayout = PrimitiveArrayLayouts.uByteArray(xiValue.size)
    val xiSize = maxOf(1L, xiLayout.sizeBytes)
    val xiAlign = maxOf(1L, xiLayout.alignBytes)
    var xiAddr = 0L
    try {
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        ivecAddr = kmAlloc(ivecSize, ivecAlign)
        ivecLayout.writeNative(ivecAddr, ivecValue)
        htableAddr = kmAlloc(htableSize, htableAlign)
        htableLayout.writeNative(htableAddr, htable)
        xiAddr = kmAlloc(xiSize, xiAlign)
        xiLayout.writeNative(xiAddr, xiValue)
        AeadAesgcmVaesclmulavx2X8664mainJniBridge.ringAeadAesgcmVaesclmulavx2X8664mainSealWholeVaesClmulAvx2ExternAesGcmEncUpdateVaesAvx2(input.rawAddress, output.rawAddress, len.toLong(), keyAddr, ivecAddr, htableAddr, xiAddr)
        val xiAfter = xiLayout.readNative(xiAddr)
        xi.value = xiAfter
    } finally {
        if (xiAddr != 0L) kmDealloc(xiAddr, xiSize, xiAlign)
        if (htableAddr != 0L) kmDealloc(htableAddr, htableSize, htableAlign)
        if (ivecAddr != 0L) kmDealloc(ivecAddr, ivecSize, ivecAlign)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

internal actual fun openWholeVaesClmulAvx2ExternAesGcmDecUpdateVaesAvx2(input: ConstPtr, output: MutPtr, len: SizeT, key: AesKey, ivec: Counter, htable: HTable, xi: Xi) {
    val keyLayout = AesKey.typeLayout()
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    val ivecValue = ivec.value
    val ivecLayout = PrimitiveArrayLayouts.uByteArray(ivecValue.size)
    val ivecSize = maxOf(1L, ivecLayout.sizeBytes)
    val ivecAlign = maxOf(1L, ivecLayout.alignBytes)
    var ivecAddr = 0L
    val htableLayout = HTable.typeLayout()
    val htableSize = maxOf(1L, htableLayout.sizeBytes)
    val htableAlign = maxOf(1L, htableLayout.alignBytes)
    var htableAddr = 0L
    val xiValue = xi.value
    val xiLayout = PrimitiveArrayLayouts.uByteArray(xiValue.size)
    val xiSize = maxOf(1L, xiLayout.sizeBytes)
    val xiAlign = maxOf(1L, xiLayout.alignBytes)
    var xiAddr = 0L
    try {
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        ivecAddr = kmAlloc(ivecSize, ivecAlign)
        ivecLayout.writeNative(ivecAddr, ivecValue)
        htableAddr = kmAlloc(htableSize, htableAlign)
        htableLayout.writeNative(htableAddr, htable)
        xiAddr = kmAlloc(xiSize, xiAlign)
        xiLayout.writeNative(xiAddr, xiValue)
        AeadAesgcmVaesclmulavx2X8664mainJniBridge.ringAeadAesgcmVaesclmulavx2X8664mainOpenWholeVaesClmulAvx2ExternAesGcmDecUpdateVaesAvx2(input.rawAddress, output.rawAddress, len.toLong(), keyAddr, ivecAddr, htableAddr, xiAddr)
        val ivecAfter = ivecLayout.readNative(ivecAddr)
        ivec.value = ivecAfter
        val xiAfter = xiLayout.readNative(xiAddr)
        xi.value = xiAfter
    } finally {
        if (xiAddr != 0L) kmDealloc(xiAddr, xiSize, xiAlign)
        if (htableAddr != 0L) kmDealloc(htableAddr, htableSize, htableAlign)
        if (ivecAddr != 0L) kmDealloc(ivecAddr, ivecSize, ivecAlign)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

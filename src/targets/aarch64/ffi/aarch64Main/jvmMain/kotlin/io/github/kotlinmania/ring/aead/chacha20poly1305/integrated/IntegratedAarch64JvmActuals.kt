@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha20poly1305.integrated

import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object AeadChacha20poly1305IntegratedAarch64mainJniBridge {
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
                AeadChacha20poly1305IntegratedAarch64mainJniBridge::class.java.classLoader?.getResourceAsStream(path)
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
    external fun ringAeadChacha20poly1305IntegratedAarch64mainSealExternChacha20Poly1305Seal(outCiphertext: Long, plaintext: Long, plaintextLen: Long, ad: Long, adLen: Long, data: Long)

    @JvmStatic
    external fun ringAeadChacha20poly1305IntegratedAarch64mainOpenExternChacha20Poly1305Open(outPlaintext: Long, ciphertext: Long, plaintextLen: Long, ad1: Long, adLen1: Long, data1: Long)
}

internal actual fun <SealDataIn> sealExternChacha20Poly1305Seal(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: Usize, ad: ConstPtr, adLen: Usize, data: InOut<SealDataIn>, typeLayoutSealDataIn: TypeLayout<SealDataIn>) {
    val dataLayout = InOut.typeLayout<SealDataIn>(typeLayoutSealDataIn)
    val dataSize = maxOf(1L, dataLayout.sizeBytes)
    val dataAlign = maxOf(1L, dataLayout.alignBytes)
    var dataAddr = 0L
    try {
        dataAddr = kmAlloc(dataSize, dataAlign)
        dataLayout.writeNative(dataAddr, data)
        AeadChacha20poly1305IntegratedAarch64mainJniBridge.ringAeadChacha20poly1305IntegratedAarch64mainSealExternChacha20Poly1305Seal(outCiphertext.rawAddress, plaintext.rawAddress, plaintextLen.toLong(), ad.rawAddress, adLen.toLong(), dataAddr)
        val dataAfter = dataLayout.readNative(dataAddr)
        data.input = dataAfter.input
        data.out = dataAfter.out
    } finally {
        if (dataAddr != 0L) kmDealloc(dataAddr, dataSize, dataAlign)
    }
}

internal actual fun <OpenDataIn> openExternChacha20Poly1305Open(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: Usize, ad1: ConstPtr, adLen1: Usize, data1: InOut<OpenDataIn>, typeLayoutOpenDataIn: TypeLayout<OpenDataIn>) {
    val data1Layout = InOut.typeLayout<OpenDataIn>(typeLayoutOpenDataIn)
    val data1Size = maxOf(1L, data1Layout.sizeBytes)
    val data1Align = maxOf(1L, data1Layout.alignBytes)
    var data1Addr = 0L
    try {
        data1Addr = kmAlloc(data1Size, data1Align)
        data1Layout.writeNative(data1Addr, data1)
        AeadChacha20poly1305IntegratedAarch64mainJniBridge.ringAeadChacha20poly1305IntegratedAarch64mainOpenExternChacha20Poly1305Open(outPlaintext.rawAddress, ciphertext.rawAddress, plaintextLen.toLong(), ad1.rawAddress, adLen1.toLong(), data1Addr)
        val data1After = data1Layout.readNative(data1Addr)
        data1.input = data1After.input
        data1.out = data1After.out
    } finally {
        if (data1Addr != 0L) kmDealloc(data1Addr, data1Size, data1Align)
    }
}

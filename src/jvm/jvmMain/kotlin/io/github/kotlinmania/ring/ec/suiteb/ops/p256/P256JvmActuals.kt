@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops.p256

import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object EcSuitebOpsP256JniBridge {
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
                EcSuitebOpsP256JniBridge::class.java.classLoader?.getResourceAsStream(path)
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
    external fun ringEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase(r: Long, gScalar1: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime(r: Long, gScalar1: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256P256MulMont(r: Long, a: Long, b: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256P256SqrMont(r: Long, a: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256P256PointAdd(r: Long, a: Long, b: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256P256PointMul(r: Long, pScalar: Long, pX: Long, pY: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256P256ScalarMulMont(r: Long, a: Long, b: Long)

    @JvmStatic
    external fun ringEcSuitebOpsP256P256ScalarSqrRepMont(r: Long, a: Long, rep: Long)
}

internal actual fun p256PointMulBaseImplExternP256PointMulBase(r: MutPtr, gScalar1: ConstPtr) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase(r.rawAddress, gScalar1.rawAddress)
}

internal actual fun pointMulBaseVartimeExternP256PointMulBaseVartime(r: MutPtr, gScalar1: ConstPtr) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime(r.rawAddress, gScalar1.rawAddress)
}

public actual fun p256MulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256P256MulMont(r.rawAddress, a.rawAddress, b.rawAddress)
}

public actual fun p256SqrMont(r: MutPtr, a: ConstPtr) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256P256SqrMont(r.rawAddress, a.rawAddress)
}

public actual fun p256PointAdd(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256P256PointAdd(r.rawAddress, a.rawAddress, b.rawAddress)
}

public actual fun p256PointMul(r: MutPtr, pScalar: ConstPtr, pX: ConstPtr, pY: ConstPtr) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256P256PointMul(r.rawAddress, pScalar.rawAddress, pX.rawAddress, pY.rawAddress)
}

public actual fun p256ScalarMulMont(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256P256ScalarMulMont(r.rawAddress, a.rawAddress, b.rawAddress)
}

public actual fun p256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord) {
    EcSuitebOpsP256JniBridge.ringEcSuitebOpsP256P256ScalarSqrRepMont(r.rawAddress, a.rawAddress, rep.toLong())
}

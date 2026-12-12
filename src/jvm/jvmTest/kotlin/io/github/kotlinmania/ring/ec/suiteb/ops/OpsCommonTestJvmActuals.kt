@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.suiteb.ops

import io.github.kotlinmania.ring.bb.leaky.LeakyWord
import io.github.kotlinmania.ring.testutil.File
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private object EcSuitebOpsCommonTestJniBridge {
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
                EcSuitebOpsCommonTestJniBridge::class.java.classLoader?.getResourceAsStream(path)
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
    external fun ringEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(r: Long, a: Long, b: Long)

    @JvmStatic
    external fun ringEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(r: Long, a: Long)

    @JvmStatic
    external fun ringEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(r: Long, a: Long)

    @JvmStatic
    external fun ringEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(r: Long, a: Long, rep: Long)

    @JvmStatic
    external fun ringEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(r: Long, a: Long, b: Long)

    @JvmStatic
    external fun ringEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(r: Long, a: Long)

    @JvmStatic
    external fun ringEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(r: Long, a: Long)
}

internal actual fun p384ElemSubTestExternP384ElemSub(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    EcSuitebOpsCommonTestJniBridge.ringEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub(r.rawAddress, a.rawAddress, b.rawAddress)
}

internal actual fun p384ElemDivBy2TestExternP384ElemDivBy2(r: MutPtr, a: ConstPtr) {
    EcSuitebOpsCommonTestJniBridge.ringEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2(r.rawAddress, a.rawAddress)
}

internal actual fun p384ElemNegTestExternP384ElemNeg(r: MutPtr, a: ConstPtr) {
    EcSuitebOpsCommonTestJniBridge.ringEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg(r.rawAddress, a.rawAddress)
}

internal actual fun p256ScalarSquareTestExternP256ScalarSqrRepMont(r: MutPtr, a: ConstPtr, rep: LeakyWord) {
    EcSuitebOpsCommonTestJniBridge.ringEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont(r.rawAddress, a.rawAddress, rep.toLong())
}

internal actual fun p256PointSumMixedTestExternP256PointAddAffine(r: MutPtr, a: ConstPtr, b: ConstPtr) {
    EcSuitebOpsCommonTestJniBridge.ringEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine(r.rawAddress, a.rawAddress, b.rawAddress)
}

internal actual fun p256PointDoubleTestExternP256PointDouble(r: MutPtr, a: ConstPtr) {
    EcSuitebOpsCommonTestJniBridge.ringEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble(r.rawAddress, a.rawAddress)
}

internal actual fun p384PointDoubleTestExternP384PointDouble(r: MutPtr, a: ConstPtr) {
    EcSuitebOpsCommonTestJniBridge.ringEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble(r.rawAddress, a.rawAddress)
}

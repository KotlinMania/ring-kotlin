@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.ops

import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmAllocZeroed
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.result.Result

private object EcCurve25519OpsJniBridge {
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
                EcCurve25519OpsJniBridge::class.java.classLoader?.getResourceAsStream(path)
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
    external fun ringEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(h: Long, a: Long, hasFe25519Adx: Int)

    @JvmStatic
    external fun ringEcCurve25519OpsX25519FeInvert(out: Long, z: Long)

    @JvmStatic
    external fun ringEcCurve25519OpsX25519FeIsnegative(elem: Long): Byte

    @JvmStatic
    external fun ringEcCurve25519OpsX25519FeMulTtt(h: Long, f: Long, g: Long)

    @JvmStatic
    external fun ringEcCurve25519OpsX25519FeNeg(f: Long)

    @JvmStatic
    external fun ringEcCurve25519OpsX25519FeTobytes(bytes: Long, elem: Long)

    @JvmStatic
    external fun ringEcCurve25519OpsX25519GeFrombytesVartime(h: Long, s: Long, kmRetAddr: Long)
}

internal actual fun fromScalarmultBaseExternX25519GeScalarmultBase(h: ExtPoint, a: Scalar, hasFe25519Adx: CInt) {
    val hLayout = ExtPoint.TYPE_LAYOUT
    val hSize = maxOf(1L, hLayout.sizeBytes)
    val hAlign = maxOf(1L, hLayout.alignBytes)
    var hAddr = 0L
    val aValue = a.value
    val aLayout = PrimitiveArrayLayouts.uByteArray(aValue.size)
    val aSize = maxOf(1L, aLayout.sizeBytes)
    val aAlign = maxOf(1L, aLayout.alignBytes)
    var aAddr = 0L
    try {
        hAddr = kmAlloc(hSize, hAlign)
        hLayout.writeNative(hAddr, h)
        aAddr = kmAlloc(aSize, aAlign)
        aLayout.writeNative(aAddr, aValue)
        EcCurve25519OpsJniBridge.ringEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(hAddr, aAddr, hasFe25519Adx.toInt())
        val hAfter = hLayout.readNative(hAddr)
        h.x = hAfter.x
        h.y = hAfter.y
        h.z = hAfter.z
        h.t = hAfter.t
    } finally {
        if (aAddr != 0L) kmDealloc(aAddr, aSize, aAlign)
        if (hAddr != 0L) kmDealloc(hAddr, hSize, hAlign)
    }
}

public actual fun x25519FeInvert(out: Elem<T>, z: Elem<T>) {
    val outLayout = Elem.typeLayout<T>()
    val outSize = maxOf(1L, outLayout.sizeBytes)
    val outAlign = maxOf(1L, outLayout.alignBytes)
    var outAddr = 0L
    val zLayout = Elem.typeLayout<T>()
    val zSize = maxOf(1L, zLayout.sizeBytes)
    val zAlign = maxOf(1L, zLayout.alignBytes)
    var zAddr = 0L
    try {
        outAddr = kmAlloc(outSize, outAlign)
        outLayout.writeNative(outAddr, out)
        zAddr = kmAlloc(zSize, zAlign)
        zLayout.writeNative(zAddr, z)
        EcCurve25519OpsJniBridge.ringEcCurve25519OpsX25519FeInvert(outAddr, zAddr)
        val outAfter = outLayout.readNative(outAddr)
        out.limbs = outAfter.limbs
        out.encoding = outAfter.encoding
    } finally {
        if (zAddr != 0L) kmDealloc(zAddr, zSize, zAlign)
        if (outAddr != 0L) kmDealloc(outAddr, outSize, outAlign)
    }
}

public actual fun x25519FeIsnegative(elem: Elem<T>): UByte {
    val elemLayout = Elem.typeLayout<T>()
    val elemSize = maxOf(1L, elemLayout.sizeBytes)
    val elemAlign = maxOf(1L, elemLayout.alignBytes)
    var elemAddr = 0L
    try {
        elemAddr = kmAlloc(elemSize, elemAlign)
        elemLayout.writeNative(elemAddr, elem)
        val kmResult = EcCurve25519OpsJniBridge.ringEcCurve25519OpsX25519FeIsnegative(elemAddr).toUByte()
        return kmResult
    } finally {
        if (elemAddr != 0L) kmDealloc(elemAddr, elemSize, elemAlign)
    }
}

public actual fun x25519FeMulTtt(h: Elem<T>, f: Elem<T>, g: Elem<T>) {
    val hLayout = Elem.typeLayout<T>()
    val hSize = maxOf(1L, hLayout.sizeBytes)
    val hAlign = maxOf(1L, hLayout.alignBytes)
    var hAddr = 0L
    val fLayout = Elem.typeLayout<T>()
    val fSize = maxOf(1L, fLayout.sizeBytes)
    val fAlign = maxOf(1L, fLayout.alignBytes)
    var fAddr = 0L
    val gLayout = Elem.typeLayout<T>()
    val gSize = maxOf(1L, gLayout.sizeBytes)
    val gAlign = maxOf(1L, gLayout.alignBytes)
    var gAddr = 0L
    try {
        hAddr = kmAlloc(hSize, hAlign)
        hLayout.writeNative(hAddr, h)
        fAddr = kmAlloc(fSize, fAlign)
        fLayout.writeNative(fAddr, f)
        gAddr = kmAlloc(gSize, gAlign)
        gLayout.writeNative(gAddr, g)
        EcCurve25519OpsJniBridge.ringEcCurve25519OpsX25519FeMulTtt(hAddr, fAddr, gAddr)
        val hAfter = hLayout.readNative(hAddr)
        h.limbs = hAfter.limbs
        h.encoding = hAfter.encoding
    } finally {
        if (gAddr != 0L) kmDealloc(gAddr, gSize, gAlign)
        if (fAddr != 0L) kmDealloc(fAddr, fSize, fAlign)
        if (hAddr != 0L) kmDealloc(hAddr, hSize, hAlign)
    }
}

public actual fun x25519FeNeg(f: Elem<T>) {
    val fLayout = Elem.typeLayout<T>()
    val fSize = maxOf(1L, fLayout.sizeBytes)
    val fAlign = maxOf(1L, fLayout.alignBytes)
    var fAddr = 0L
    try {
        fAddr = kmAlloc(fSize, fAlign)
        fLayout.writeNative(fAddr, f)
        EcCurve25519OpsJniBridge.ringEcCurve25519OpsX25519FeNeg(fAddr)
        val fAfter = fLayout.readNative(fAddr)
        f.limbs = fAfter.limbs
        f.encoding = fAfter.encoding
    } finally {
        if (fAddr != 0L) kmDealloc(fAddr, fSize, fAlign)
    }
}

public actual fun x25519FeTobytes(bytes: EncodedPoint, elem: Elem<T>) {
    val bytesLayout = PrimitiveArrayLayouts.uByteArray(bytes.size)
    val bytesSize = maxOf(1L, bytesLayout.sizeBytes)
    val bytesAlign = maxOf(1L, bytesLayout.alignBytes)
    var bytesAddr = 0L
    val elemLayout = Elem.typeLayout<T>()
    val elemSize = maxOf(1L, elemLayout.sizeBytes)
    val elemAlign = maxOf(1L, elemLayout.alignBytes)
    var elemAddr = 0L
    try {
        bytesAddr = kmAlloc(bytesSize, bytesAlign)
        bytesLayout.writeNative(bytesAddr, bytes)
        elemAddr = kmAlloc(elemSize, elemAlign)
        elemLayout.writeNative(elemAddr, elem)
        EcCurve25519OpsJniBridge.ringEcCurve25519OpsX25519FeTobytes(bytesAddr, elemAddr)
        val bytesAfter = bytesLayout.readNative(bytesAddr)
        bytesAfter.copyInto(bytes)
    } finally {
        if (elemAddr != 0L) kmDealloc(elemAddr, elemSize, elemAlign)
        if (bytesAddr != 0L) kmDealloc(bytesAddr, bytesSize, bytesAlign)
    }
}

public actual fun x25519GeFrombytesVartime(h: ExtPoint, s: EncodedPoint): io.github.kotlinmania.ring.bssl.Result {
    val hLayout = ExtPoint.TYPE_LAYOUT
    val hSize = maxOf(1L, hLayout.sizeBytes)
    val hAlign = maxOf(1L, hLayout.alignBytes)
    var hAddr = 0L
    val sLayout = PrimitiveArrayLayouts.uByteArray(s.size)
    val sSize = maxOf(1L, sLayout.sizeBytes)
    val sAlign = maxOf(1L, sLayout.alignBytes)
    var sAddr = 0L
    val kmRetLayout =
        io.github.kotlinmania.ring.bssl.Result
            .typeLayout()
    val kmRetSize = maxOf(1L, kmRetLayout.sizeBytes)
    val kmRetAlign = maxOf(1L, kmRetLayout.alignBytes)
    var kmRetAddr = 0L
    try {
        hAddr = kmAlloc(hSize, hAlign)
        hLayout.writeNative(hAddr, h)
        sAddr = kmAlloc(sSize, sAlign)
        sLayout.writeNative(sAddr, s)
        kmRetAddr = kmAllocZeroed(kmRetSize, kmRetAlign)
        EcCurve25519OpsJniBridge.ringEcCurve25519OpsX25519GeFrombytesVartime(hAddr, sAddr, kmRetAddr)
        val hAfter = hLayout.readNative(hAddr)
        h.x = hAfter.x
        h.y = hAfter.y
        h.z = hAfter.z
        h.t = hAfter.t
        return io.github.kotlinmania.ring.bssl
            .Result(kmRetLayout.readNative(kmRetAddr).value)
    } finally {
        if (kmRetAddr != 0L) kmDealloc(kmRetAddr, kmRetSize, kmRetAlign)
        if (sAddr != 0L) kmDealloc(sAddr, sSize, sAlign)
        if (hAddr != 0L) kmDealloc(hAddr, hSize, hAlign)
    }
}

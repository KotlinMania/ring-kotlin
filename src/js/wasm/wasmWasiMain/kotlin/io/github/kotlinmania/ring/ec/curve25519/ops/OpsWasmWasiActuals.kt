@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.ops

import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.ring.withFunctionsCalledByC
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmAllocZeroed
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.result.Result

// The C wrapper is import module ring, over this module's linear memory.
@kotlin.wasm.WasmImport("ring", "ringEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase")
private external fun wasiRingEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(p0: Int, p1: Int, p2: Int)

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
        withFunctionsCalledByC { wasiRingEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(hAddr.toInt(), aAddr.toInt(), hasFe25519Adx.toInt()) }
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

@kotlin.wasm.WasmImport("ring", "ringEcCurve25519OpsX25519FeInvert")
private external fun wasiRingEcCurve25519OpsX25519FeInvert(p0: Int, p1: Int)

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
        withFunctionsCalledByC { wasiRingEcCurve25519OpsX25519FeInvert(outAddr.toInt(), zAddr.toInt()) }
        val outAfter = outLayout.readNative(outAddr)
        out.limbs = outAfter.limbs
        out.encoding = outAfter.encoding
    } finally {
        if (zAddr != 0L) kmDealloc(zAddr, zSize, zAlign)
        if (outAddr != 0L) kmDealloc(outAddr, outSize, outAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringEcCurve25519OpsX25519FeIsnegative")
private external fun wasiRingEcCurve25519OpsX25519FeIsnegative(p0: Int): Int

public actual fun x25519FeIsnegative(elem: Elem<T>): UByte {
    val elemLayout = Elem.typeLayout<T>()
    val elemSize = maxOf(1L, elemLayout.sizeBytes)
    val elemAlign = maxOf(1L, elemLayout.alignBytes)
    var elemAddr = 0L
    try {
        elemAddr = kmAlloc(elemSize, elemAlign)
        elemLayout.writeNative(elemAddr, elem)
        val kmResult = withFunctionsCalledByC { wasiRingEcCurve25519OpsX25519FeIsnegative(elemAddr.toInt()) }.toUByte()
        return kmResult
    } finally {
        if (elemAddr != 0L) kmDealloc(elemAddr, elemSize, elemAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringEcCurve25519OpsX25519FeMulTtt")
private external fun wasiRingEcCurve25519OpsX25519FeMulTtt(p0: Int, p1: Int, p2: Int)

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
        withFunctionsCalledByC { wasiRingEcCurve25519OpsX25519FeMulTtt(hAddr.toInt(), fAddr.toInt(), gAddr.toInt()) }
        val hAfter = hLayout.readNative(hAddr)
        h.limbs = hAfter.limbs
        h.encoding = hAfter.encoding
    } finally {
        if (gAddr != 0L) kmDealloc(gAddr, gSize, gAlign)
        if (fAddr != 0L) kmDealloc(fAddr, fSize, fAlign)
        if (hAddr != 0L) kmDealloc(hAddr, hSize, hAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringEcCurve25519OpsX25519FeNeg")
private external fun wasiRingEcCurve25519OpsX25519FeNeg(p0: Int)

public actual fun x25519FeNeg(f: Elem<T>) {
    val fLayout = Elem.typeLayout<T>()
    val fSize = maxOf(1L, fLayout.sizeBytes)
    val fAlign = maxOf(1L, fLayout.alignBytes)
    var fAddr = 0L
    try {
        fAddr = kmAlloc(fSize, fAlign)
        fLayout.writeNative(fAddr, f)
        withFunctionsCalledByC { wasiRingEcCurve25519OpsX25519FeNeg(fAddr.toInt()) }
        val fAfter = fLayout.readNative(fAddr)
        f.limbs = fAfter.limbs
        f.encoding = fAfter.encoding
    } finally {
        if (fAddr != 0L) kmDealloc(fAddr, fSize, fAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringEcCurve25519OpsX25519FeTobytes")
private external fun wasiRingEcCurve25519OpsX25519FeTobytes(p0: Int, p1: Int)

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
        withFunctionsCalledByC { wasiRingEcCurve25519OpsX25519FeTobytes(bytesAddr.toInt(), elemAddr.toInt()) }
        val bytesAfter = bytesLayout.readNative(bytesAddr)
        bytesAfter.copyInto(bytes)
    } finally {
        if (elemAddr != 0L) kmDealloc(elemAddr, elemSize, elemAlign)
        if (bytesAddr != 0L) kmDealloc(bytesAddr, bytesSize, bytesAlign)
    }
}

@kotlin.wasm.WasmImport("ring", "ringEcCurve25519OpsX25519GeFrombytesVartime")
private external fun wasiRingEcCurve25519OpsX25519GeFrombytesVartime(p0: Int, p1: Int, p2: Int)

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
        withFunctionsCalledByC { wasiRingEcCurve25519OpsX25519GeFrombytesVartime(hAddr.toInt(), sAddr.toInt(), kmRetAddr.toInt()) }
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

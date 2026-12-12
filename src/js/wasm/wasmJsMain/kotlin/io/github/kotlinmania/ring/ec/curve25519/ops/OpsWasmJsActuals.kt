@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.ops

import io.github.kotlinmania.ring.bssl.Result
import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts

@JsFun("() => { if (typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_ring = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_ring = null; return false; } try { globalThis.__km_napi_ring = req('@kotlinmania/ring-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_ring = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_ring = null; return false; }")
private external fun initEcCurve25519OpsNapiAddon(): Boolean

private val ecCurve25519OpsNapiAvailable: Boolean = initEcCurve25519OpsNapiAddon()

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(p0, p1, p2)")
private external fun wasmRingEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(p0: String, p1: String, p2: Int)

@JsFun("(p0, p1) => globalThis.__km_napi_ring.ringEcCurve25519OpsX25519FeInvert(p0, p1)")
private external fun wasmRingEcCurve25519OpsX25519FeInvert(p0: String, p1: String)

@JsFun("(p0) => globalThis.__km_napi_ring.ringEcCurve25519OpsX25519FeIsnegative(p0)")
private external fun wasmRingEcCurve25519OpsX25519FeIsnegative(p0: String): Int

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcCurve25519OpsX25519FeMulTtt(p0, p1, p2)")
private external fun wasmRingEcCurve25519OpsX25519FeMulTtt(p0: String, p1: String, p2: String)

@JsFun("(p0) => globalThis.__km_napi_ring.ringEcCurve25519OpsX25519FeNeg(p0)")
private external fun wasmRingEcCurve25519OpsX25519FeNeg(p0: String)

@JsFun("(p0, p1) => globalThis.__km_napi_ring.ringEcCurve25519OpsX25519FeTobytes(p0, p1)")
private external fun wasmRingEcCurve25519OpsX25519FeTobytes(p0: String, p1: String)

@JsFun("(p0, p1) => globalThis.__km_napi_ring.ringEcCurve25519OpsX25519GeFrombytesVartime(p0, p1)")
private external fun wasmRingEcCurve25519OpsX25519GeFrombytesVartime(p0: String, p1: String): Int

internal actual fun fromScalarmultBaseExternX25519GeScalarmultBase(h: ExtPoint, a: Scalar, hasFe25519Adx: CInt) {
    if (!(ecCurve25519OpsNapiAvailable)) throw UnsupportedOperationException("Native FFI addon is not available")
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
        wasmRingEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(hAddr.toString(), aAddr.toString(), hasFe25519Adx)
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
    if (!(ecCurve25519OpsNapiAvailable)) throw UnsupportedOperationException("Native FFI addon is not available")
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
        wasmRingEcCurve25519OpsX25519FeInvert(outAddr.toString(), zAddr.toString())
        val outAfter = outLayout.readNative(outAddr)
        out.limbs = outAfter.limbs
        out.encoding = outAfter.encoding
    } finally {
        if (zAddr != 0L) kmDealloc(zAddr, zSize, zAlign)
        if (outAddr != 0L) kmDealloc(outAddr, outSize, outAlign)
    }
}

public actual fun x25519FeIsnegative(elem: Elem<T>): UByte {
    if (!(ecCurve25519OpsNapiAvailable)) throw UnsupportedOperationException("Native FFI addon is not available")
    val elemLayout = Elem.typeLayout<T>()
    val elemSize = maxOf(1L, elemLayout.sizeBytes)
    val elemAlign = maxOf(1L, elemLayout.alignBytes)
    var elemAddr = 0L
    try {
        elemAddr = kmAlloc(elemSize, elemAlign)
        elemLayout.writeNative(elemAddr, elem)
        val kmResult = wasmRingEcCurve25519OpsX25519FeIsnegative(elemAddr.toString()).toUByte()
        return kmResult
    } finally {
        if (elemAddr != 0L) kmDealloc(elemAddr, elemSize, elemAlign)
    }
}

public actual fun x25519FeMulTtt(h: Elem<T>, f: Elem<T>, g: Elem<T>) {
    if (!(ecCurve25519OpsNapiAvailable)) throw UnsupportedOperationException("Native FFI addon is not available")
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
        wasmRingEcCurve25519OpsX25519FeMulTtt(hAddr.toString(), fAddr.toString(), gAddr.toString())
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
    if (!(ecCurve25519OpsNapiAvailable)) throw UnsupportedOperationException("Native FFI addon is not available")
    val fLayout = Elem.typeLayout<T>()
    val fSize = maxOf(1L, fLayout.sizeBytes)
    val fAlign = maxOf(1L, fLayout.alignBytes)
    var fAddr = 0L
    try {
        fAddr = kmAlloc(fSize, fAlign)
        fLayout.writeNative(fAddr, f)
        wasmRingEcCurve25519OpsX25519FeNeg(fAddr.toString())
        val fAfter = fLayout.readNative(fAddr)
        f.limbs = fAfter.limbs
        f.encoding = fAfter.encoding
    } finally {
        if (fAddr != 0L) kmDealloc(fAddr, fSize, fAlign)
    }
}

public actual fun x25519FeTobytes(bytes: EncodedPoint, elem: Elem<T>) {
    if (!(ecCurve25519OpsNapiAvailable)) throw UnsupportedOperationException("Native FFI addon is not available")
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
        wasmRingEcCurve25519OpsX25519FeTobytes(bytesAddr.toString(), elemAddr.toString())
        val bytesAfter = bytesLayout.readNative(bytesAddr)
        bytesAfter.copyInto(bytes)
    } finally {
        if (elemAddr != 0L) kmDealloc(elemAddr, elemSize, elemAlign)
        if (bytesAddr != 0L) kmDealloc(bytesAddr, bytesSize, bytesAlign)
    }
}

public actual fun x25519GeFrombytesVartime(h: ExtPoint, s: EncodedPoint): Result {
    if (!(ecCurve25519OpsNapiAvailable)) throw UnsupportedOperationException("Native FFI addon is not available")
    val hLayout = ExtPoint.TYPE_LAYOUT
    val hSize = maxOf(1L, hLayout.sizeBytes)
    val hAlign = maxOf(1L, hLayout.alignBytes)
    var hAddr = 0L
    val sLayout = PrimitiveArrayLayouts.uByteArray(s.size)
    val sSize = maxOf(1L, sLayout.sizeBytes)
    val sAlign = maxOf(1L, sLayout.alignBytes)
    var sAddr = 0L
    try {
        hAddr = kmAlloc(hSize, hAlign)
        hLayout.writeNative(hAddr, h)
        sAddr = kmAlloc(sSize, sAlign)
        sLayout.writeNative(sAddr, s)
        val kmResult = Result(wasmRingEcCurve25519OpsX25519GeFrombytesVartime(hAddr.toString(), sAddr.toString()))
        val hAfter = hLayout.readNative(hAddr)
        h.x = hAfter.x
        h.y = hAfter.y
        h.z = hAfter.z
        h.t = hAfter.t
        return kmResult
    } finally {
        if (sAddr != 0L) kmDealloc(sAddr, sSize, sAlign)
        if (hAddr != 0L) kmDealloc(hAddr, hSize, hAlign)
    }
}

@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.ops

import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmAllocZeroed
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.result.Result

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} try { var nested = req('@kotlinmania/ring-native-bindings/node-ring/index.js'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = nested; return nested; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadEcCurve25519OpsNapiAddon(): JsAny?

private val ecCurve25519OpsNapiAddon: JsAny? = loadEcCurve25519OpsNapiAddon()

@JsFun("(addon, p0, p1, p2) => addon.ringEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(p0, p1, p2)")
private external fun wasmRingEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(addon: JsAny?, p0: String, p1: String, p2: Int)

@JsFun("(addon, p0, p1) => addon.ringEcCurve25519OpsX25519FeInvert(p0, p1)")
private external fun wasmRingEcCurve25519OpsX25519FeInvert(addon: JsAny?, p0: String, p1: String)

@JsFun("(addon, p0) => addon.ringEcCurve25519OpsX25519FeIsnegative(p0)")
private external fun wasmRingEcCurve25519OpsX25519FeIsnegative(addon: JsAny?, p0: String): Int

@JsFun("(addon, p0, p1, p2) => addon.ringEcCurve25519OpsX25519FeMulTtt(p0, p1, p2)")
private external fun wasmRingEcCurve25519OpsX25519FeMulTtt(addon: JsAny?, p0: String, p1: String, p2: String)

@JsFun("(addon, p0) => addon.ringEcCurve25519OpsX25519FeNeg(p0)")
private external fun wasmRingEcCurve25519OpsX25519FeNeg(addon: JsAny?, p0: String)

@JsFun("(addon, p0, p1) => addon.ringEcCurve25519OpsX25519FeTobytes(p0, p1)")
private external fun wasmRingEcCurve25519OpsX25519FeTobytes(addon: JsAny?, p0: String, p1: String)

@JsFun("(addon, p0, p1, p2) => addon.ringEcCurve25519OpsX25519GeFrombytesVartime(p0, p1, p2)")
private external fun wasmRingEcCurve25519OpsX25519GeFrombytesVartime(addon: JsAny?, p0: String, p1: String, p2: String)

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
        wasmRingEcCurve25519OpsFromScalarmultBaseExternX25519GeScalarmultBase(ecCurve25519OpsNapiAddon, hAddr.toString(), aAddr.toString(), hasFe25519Adx.toInt())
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
        wasmRingEcCurve25519OpsX25519FeInvert(ecCurve25519OpsNapiAddon, outAddr.toString(), zAddr.toString())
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
        val kmResult = wasmRingEcCurve25519OpsX25519FeIsnegative(ecCurve25519OpsNapiAddon, elemAddr.toString()).toUByte()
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
        wasmRingEcCurve25519OpsX25519FeMulTtt(ecCurve25519OpsNapiAddon, hAddr.toString(), fAddr.toString(), gAddr.toString())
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
        wasmRingEcCurve25519OpsX25519FeNeg(ecCurve25519OpsNapiAddon, fAddr.toString())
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
        wasmRingEcCurve25519OpsX25519FeTobytes(ecCurve25519OpsNapiAddon, bytesAddr.toString(), elemAddr.toString())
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
        wasmRingEcCurve25519OpsX25519GeFrombytesVartime(ecCurve25519OpsNapiAddon, hAddr.toString(), sAddr.toString(), kmRetAddr.toString())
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

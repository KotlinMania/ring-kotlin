@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.ring.ec.curve25519.scalar.MaskedScalar
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr

@JsFun("() => { if (typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_ring = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_ring = null; return false; } try { globalThis.__km_napi_ring = req('@kotlinmania/ring-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_ring = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_ring = null; return false; }")
private external fun initEcCurve25519X25519NapiAddon(): Boolean

private val ecCurve25519X25519NapiAvailable: Boolean = initEcCurve25519X25519NapiAddon()

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(p0, p1, p2)")
private external fun wasmRingEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(p0: String, p1: String, p2: Int)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(p0, p1, p2)")
private external fun wasmRingEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(p0: String, p1: String, p2: String)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(p0, p1, p2)")
private external fun wasmRingEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(p0: String, p1: String, p2: String)

internal actual fun x25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOut: PublicKey, privateKey1: ConstPtr, useAdx: CInt) {
    if (!(ecCurve25519X25519NapiAvailable)) throw UnsupportedOperationException("Native FFI addon is not available")
    val publicKeyOutLayout = PrimitiveArrayLayouts.uByteArray(publicKeyOut.size)
    val publicKeyOutSize = maxOf(1L, publicKeyOutLayout.sizeBytes)
    val publicKeyOutAlign = maxOf(1L, publicKeyOutLayout.alignBytes)
    var publicKeyOutAddr = 0L
    try {
        publicKeyOutAddr = kmAlloc(publicKeyOutSize, publicKeyOutAlign)
        publicKeyOutLayout.writeNative(publicKeyOutAddr, publicKeyOut)
        wasmRingEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked(publicKeyOutAddr.toString(), privateKey1.rawAddress.toString(), useAdx)
        val publicKeyOutAfter = publicKeyOutLayout.readNative(publicKeyOutAddr)
        publicKeyOutAfter.copyInto(publicKeyOut)
    } finally {
        if (publicKeyOutAddr != 0L) kmDealloc(publicKeyOutAddr, publicKeyOutSize, publicKeyOutAlign)
    }
}

internal actual fun scalarMultExternX25519ScalarMultGenericMasked(out2: EncodedPoint, scalar1: MaskedScalar, point1: EncodedPoint) {
    if (!(ecCurve25519X25519NapiAvailable)) throw UnsupportedOperationException("Native FFI addon is not available")
    val out2Layout = PrimitiveArrayLayouts.uByteArray(out2.size)
    val out2Size = maxOf(1L, out2Layout.sizeBytes)
    val out2Align = maxOf(1L, out2Layout.alignBytes)
    var out2Addr = 0L
    val scalar1Value = scalar1.value
    val scalar1Layout = PrimitiveArrayLayouts.uByteArray(scalar1Value.size)
    val scalar1Size = maxOf(1L, scalar1Layout.sizeBytes)
    val scalar1Align = maxOf(1L, scalar1Layout.alignBytes)
    var scalar1Addr = 0L
    val point1Layout = PrimitiveArrayLayouts.uByteArray(point1.size)
    val point1Size = maxOf(1L, point1Layout.sizeBytes)
    val point1Align = maxOf(1L, point1Layout.alignBytes)
    var point1Addr = 0L
    try {
        out2Addr = kmAlloc(out2Size, out2Align)
        out2Layout.writeNative(out2Addr, out2)
        scalar1Addr = kmAlloc(scalar1Size, scalar1Align)
        scalar1Layout.writeNative(scalar1Addr, scalar1Value)
        point1Addr = kmAlloc(point1Size, point1Align)
        point1Layout.writeNative(point1Addr, point1)
        wasmRingEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked(out2Addr.toString(), scalar1Addr.toString(), point1Addr.toString())
        val out2After = out2Layout.readNative(out2Addr)
        out2After.copyInto(out2)
    } finally {
        if (point1Addr != 0L) kmDealloc(point1Addr, point1Size, point1Align)
        if (scalar1Addr != 0L) kmDealloc(scalar1Addr, scalar1Size, scalar1Align)
        if (out2Addr != 0L) kmDealloc(out2Addr, out2Size, out2Align)
    }
}

internal actual fun scalarMultExternX25519ScalarMultAdx(out2: EncodedPoint, scalar1: MaskedScalar, point1: EncodedPoint) {
    if (!(ecCurve25519X25519NapiAvailable)) throw UnsupportedOperationException("Native FFI addon is not available")
    val out2Layout = PrimitiveArrayLayouts.uByteArray(out2.size)
    val out2Size = maxOf(1L, out2Layout.sizeBytes)
    val out2Align = maxOf(1L, out2Layout.alignBytes)
    var out2Addr = 0L
    val scalar1Value = scalar1.value
    val scalar1Layout = PrimitiveArrayLayouts.uByteArray(scalar1Value.size)
    val scalar1Size = maxOf(1L, scalar1Layout.sizeBytes)
    val scalar1Align = maxOf(1L, scalar1Layout.alignBytes)
    var scalar1Addr = 0L
    val point1Layout = PrimitiveArrayLayouts.uByteArray(point1.size)
    val point1Size = maxOf(1L, point1Layout.sizeBytes)
    val point1Align = maxOf(1L, point1Layout.alignBytes)
    var point1Addr = 0L
    try {
        out2Addr = kmAlloc(out2Size, out2Align)
        out2Layout.writeNative(out2Addr, out2)
        scalar1Addr = kmAlloc(scalar1Size, scalar1Align)
        scalar1Layout.writeNative(scalar1Addr, scalar1Value)
        point1Addr = kmAlloc(point1Size, point1Align)
        point1Layout.writeNative(point1Addr, point1)
        wasmRingEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx(out2Addr.toString(), scalar1Addr.toString(), point1Addr.toString())
        val out2After = out2Layout.readNative(out2Addr)
        out2After.copyInto(out2)
    } finally {
        if (point1Addr != 0L) kmDealloc(point1Addr, point1Size, point1Align)
        if (scalar1Addr != 0L) kmDealloc(scalar1Addr, scalar1Size, scalar1Align)
        if (out2Addr != 0L) kmDealloc(out2Addr, out2Size, out2Align)
    }
}

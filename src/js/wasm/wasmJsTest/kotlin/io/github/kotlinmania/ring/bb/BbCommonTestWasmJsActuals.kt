@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.bb

import io.github.kotlinmania.ring.bb.boolmask.BoolMask
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.result.Result

@JsFun("() => { if (typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_ring = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_ring = null; return false; } try { globalThis.__km_napi_ring = req('@kotlinmania/ring-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_ring = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_ring = null; return false; }")
private external fun initBbCommonTestNapiAddon(): Boolean

private val bbCommonTestNapiAvailable: Boolean = initBbCommonTestNapiAddon()

@JsFun("() => globalThis.__km_napi_ring.ringBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain()")
private external fun wasmRingBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain(): Int

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(p0, p1, p2)")
private external fun wasmRingBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(p0: String, p1: String, p2: String)

@JsFun("(p0, p1, p2) => globalThis.__km_napi_ring.ringBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(p0, p1, p2)")
private external fun wasmRingBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(p0: String, p1: String, p2: String)

internal actual fun testConstantTimeExternBsslConstantTimeTestMain(): io.github.kotlinmania.ring.bssl.Result =
    if (bbCommonTestNapiAvailable) Result(wasmRingBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain()) else throw UnsupportedOperationException("Native FFI addon is not available")

internal actual fun constantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dst: UByteArray, src: UByteArray, b: BoolMask) {
    if (!(bbCommonTestNapiAvailable)) throw UnsupportedOperationException("Native FFI addon is not available")
    val dstLayout = PrimitiveArrayLayouts.uByteArray(dst.size)
    val dstSize = maxOf(1L, dstLayout.sizeBytes)
    val dstAlign = maxOf(1L, dstLayout.alignBytes)
    var dstAddr = 0L
    val srcLayout = PrimitiveArrayLayouts.uByteArray(src.size)
    val srcSize = maxOf(1L, srcLayout.sizeBytes)
    val srcAlign = maxOf(1L, srcLayout.alignBytes)
    var srcAddr = 0L
    try {
        dstAddr = kmAlloc(dstSize, dstAlign)
        dstLayout.writeNative(dstAddr, dst)
        srcAddr = kmAlloc(srcSize, srcAlign)
        srcLayout.writeNative(srcAddr, src)
        wasmRingBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dstAddr.toString(), srcAddr.toString(), b.value.toLong().toString())
        val dstAfter = dstLayout.readNative(dstAddr)
        dstAfter.copyInto(dst)
    } finally {
        if (srcAddr != 0L) kmDealloc(srcAddr, srcSize, srcAlign)
        if (dstAddr != 0L) kmDealloc(dstAddr, dstSize, dstAlign)
    }
}

internal actual fun constantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dst: UByteArray, src: UByteArray, b: BoolMask) {
    if (!(bbCommonTestNapiAvailable)) throw UnsupportedOperationException("Native FFI addon is not available")
    val dstLayout = PrimitiveArrayLayouts.uByteArray(dst.size)
    val dstSize = maxOf(1L, dstLayout.sizeBytes)
    val dstAlign = maxOf(1L, dstLayout.alignBytes)
    var dstAddr = 0L
    val srcLayout = PrimitiveArrayLayouts.uByteArray(src.size)
    val srcSize = maxOf(1L, srcLayout.sizeBytes)
    val srcAlign = maxOf(1L, srcLayout.alignBytes)
    var srcAddr = 0L
    try {
        dstAddr = kmAlloc(dstSize, dstAlign)
        dstLayout.writeNative(dstAddr, dst)
        srcAddr = kmAlloc(srcSize, srcAlign)
        srcLayout.writeNative(srcAddr, src)
        wasmRingBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dstAddr.toString(), srcAddr.toString(), b.value.toLong().toString())
        val dstAfter = dstLayout.readNative(dstAddr)
        dstAfter.copyInto(dst)
    } finally {
        if (srcAddr != 0L) kmDealloc(srcAddr, srcSize, srcAlign)
        if (dstAddr != 0L) kmDealloc(dstAddr, dstSize, dstAlign)
    }
}

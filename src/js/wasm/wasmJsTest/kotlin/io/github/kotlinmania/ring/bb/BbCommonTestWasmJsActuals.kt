@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.bb

import io.github.kotlinmania.ring.bb.boolmask.BoolMask
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmAllocZeroed
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.result.Result

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} try { var nested = req('@kotlinmania/ring-native-bindings/node-ring/index.js'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = nested; return nested; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadBbCommonTestNapiAddon(): JsAny?

private val bbCommonTestNapiAddon: JsAny? = loadBbCommonTestNapiAddon()

@JsFun("(addon, p0) => addon.ringBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain(p0)")
private external fun wasmRingBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain(addon: JsAny?, p0: String)

@JsFun("(addon, p0, p1, p2) => addon.ringBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(p0, p1, p2)")
private external fun wasmRingBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(addon: JsAny?, p0: String, p1: String, p2: String)

@JsFun("(addon, p0, p1, p2) => addon.ringBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(p0, p1, p2)")
private external fun wasmRingBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(addon: JsAny?, p0: String, p1: String, p2: String)

internal actual fun testConstantTimeExternBsslConstantTimeTestMain(): io.github.kotlinmania.ring.bssl.Result {
    val kmRetLayout =
        io.github.kotlinmania.ring.bssl.Result
            .typeLayout()
    val kmRetSize = maxOf(1L, kmRetLayout.sizeBytes)
    val kmRetAlign = maxOf(1L, kmRetLayout.alignBytes)
    var kmRetAddr = 0L
    try {
        kmRetAddr = kmAllocZeroed(kmRetSize, kmRetAlign)
        wasmRingBbCommonTestTestConstantTimeExternBsslConstantTimeTestMain(bbCommonTestNapiAddon, kmRetAddr.toString())
        return io.github.kotlinmania.ring.bssl
            .Result(kmRetLayout.readNative(kmRetAddr).value)
    } finally {
        if (kmRetAddr != 0L) kmDealloc(kmRetAddr, kmRetSize, kmRetAlign)
    }
}

internal actual fun constantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(dst: UByteArray, src: UByteArray, b: BoolMask) {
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
        wasmRingBbCommonTestConstantTimeConditionalMemcpyExternBsslConstantTimeTestConditionalMemcpy(bbCommonTestNapiAddon, dstAddr.toString(), srcAddr.toString(), b.value.toLong().toString())
        val dstAfter = dstLayout.readNative(dstAddr)
        dstAfter.copyInto(dst)
    } finally {
        if (srcAddr != 0L) kmDealloc(srcAddr, srcSize, srcAlign)
        if (dstAddr != 0L) kmDealloc(dstAddr, dstSize, dstAlign)
    }
}

internal actual fun constantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(dst: UByteArray, src: UByteArray, b: BoolMask) {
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
        wasmRingBbCommonTestConstantTimeConditionalMemxorExternBsslConstantTimeTestConditionalMemxor(bbCommonTestNapiAddon, dstAddr.toString(), srcAddr.toString(), b.value.toLong().toString())
        val dstAfter = dstLayout.readNative(dstAddr)
        dstAfter.copyInto(dst)
    } finally {
        if (srcAddr != 0L) kmDealloc(srcAddr, srcSize, srcAlign)
        if (dstAddr != 0L) kmDealloc(dstAddr, dstSize, dstAlign)
    }
}

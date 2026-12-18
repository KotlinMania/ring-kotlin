@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.ec.curve25519.x25519

import io.github.kotlinmania.ring.ec.curve25519.ops.EncodedPoint
import io.github.kotlinmania.ring.ec.curve25519.scalar.MaskedScalar
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts

private val ecCurve25519X25519X8664mainNapiAddon: dynamic =
    js("(function() { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} try { var nested = req('@kotlinmania/ring-native-bindings/node-ring/index.js'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = nested; return nested; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; })()")

public actual fun x25519ScalarMultAdx(out: EncodedPoint, scalar: MaskedScalar, point: EncodedPoint) {
    val outLayout = PrimitiveArrayLayouts.uByteArray(out.size)
    val outSize = maxOf(1L, outLayout.sizeBytes)
    val outAlign = maxOf(1L, outLayout.alignBytes)
    var outAddr = 0L
    val scalarValue = scalar.value
    val scalarLayout = PrimitiveArrayLayouts.uByteArray(scalarValue.size)
    val scalarSize = maxOf(1L, scalarLayout.sizeBytes)
    val scalarAlign = maxOf(1L, scalarLayout.alignBytes)
    var scalarAddr = 0L
    val pointLayout = PrimitiveArrayLayouts.uByteArray(point.size)
    val pointSize = maxOf(1L, pointLayout.sizeBytes)
    val pointAlign = maxOf(1L, pointLayout.alignBytes)
    var pointAddr = 0L
    try {
        outAddr = kmAlloc(outSize, outAlign)
        outLayout.writeNative(outAddr, out)
        scalarAddr = kmAlloc(scalarSize, scalarAlign)
        scalarLayout.writeNative(scalarAddr, scalarValue)
        pointAddr = kmAlloc(pointSize, pointAlign)
        pointLayout.writeNative(pointAddr, point)
        ecCurve25519X25519X8664mainNapiAddon.ringEcCurve25519X25519X8664mainX25519ScalarMultAdx(outAddr.toString(), scalarAddr.toString(), pointAddr.toString())
        val outAfter = outLayout.readNative(outAddr)
        outAfter.copyInto(out)
    } finally {
        if (pointAddr != 0L) kmDealloc(pointAddr, pointSize, pointAlign)
        if (scalarAddr != 0L) kmDealloc(scalarAddr, scalarSize, scalarAlign)
        if (outAddr != 0L) kmDealloc(outAddr, outSize, outAlign)
    }
}

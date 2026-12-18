@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.ec.curve25519.ed25519.verification

import io.github.kotlinmania.ring.ec.curve25519.ops.ExtPoint
import io.github.kotlinmania.ring.ec.curve25519.ops.Point
import io.github.kotlinmania.ring.ec.curve25519.scalar.Scalar
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} try { var nested = req('@kotlinmania/ring-native-bindings/node-ring/index.js'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = nested; return nested; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadEcCurve25519Ed25519VerificationNapiAddon(): JsAny?

private val ecCurve25519Ed25519VerificationNapiAddon: JsAny? = loadEcCurve25519Ed25519VerificationNapiAddon()

@JsFun("(addon, p0, p1, p2, p3) => addon.ringEcCurve25519Ed25519VerificationX25519GeDoubleScalarmultVartime(p0, p1, p2, p3)")
private external fun wasmRingEcCurve25519Ed25519VerificationX25519GeDoubleScalarmultVartime(addon: JsAny?, p0: String, p1: String, p2: String, p3: String)

public actual fun x25519GeDoubleScalarmultVartime(r: Point, aCoeff: Scalar, a: ExtPoint, bCoeff: Scalar) {
    val rLayout = Point.typeLayout()
    val rSize = maxOf(1L, rLayout.sizeBytes)
    val rAlign = maxOf(1L, rLayout.alignBytes)
    var rAddr = 0L
    val aCoeffValue = aCoeff.value
    val aCoeffLayout = PrimitiveArrayLayouts.uByteArray(aCoeffValue.size)
    val aCoeffSize = maxOf(1L, aCoeffLayout.sizeBytes)
    val aCoeffAlign = maxOf(1L, aCoeffLayout.alignBytes)
    var aCoeffAddr = 0L
    val aLayout = ExtPoint.typeLayout()
    val aSize = maxOf(1L, aLayout.sizeBytes)
    val aAlign = maxOf(1L, aLayout.alignBytes)
    var aAddr = 0L
    val bCoeffValue = bCoeff.value
    val bCoeffLayout = PrimitiveArrayLayouts.uByteArray(bCoeffValue.size)
    val bCoeffSize = maxOf(1L, bCoeffLayout.sizeBytes)
    val bCoeffAlign = maxOf(1L, bCoeffLayout.alignBytes)
    var bCoeffAddr = 0L
    try {
        rAddr = kmAlloc(rSize, rAlign)
        rLayout.writeNative(rAddr, r)
        aCoeffAddr = kmAlloc(aCoeffSize, aCoeffAlign)
        aCoeffLayout.writeNative(aCoeffAddr, aCoeffValue)
        aAddr = kmAlloc(aSize, aAlign)
        aLayout.writeNative(aAddr, a)
        bCoeffAddr = kmAlloc(bCoeffSize, bCoeffAlign)
        bCoeffLayout.writeNative(bCoeffAddr, bCoeffValue)
        wasmRingEcCurve25519Ed25519VerificationX25519GeDoubleScalarmultVartime(ecCurve25519Ed25519VerificationNapiAddon, rAddr.toString(), aCoeffAddr.toString(), aAddr.toString(), bCoeffAddr.toString())
        val rAfter = rLayout.readNative(rAddr)
        r.x = rAfter.x
        r.y = rAfter.y
        r.z = rAfter.z
    } finally {
        if (bCoeffAddr != 0L) kmDealloc(bCoeffAddr, bCoeffSize, bCoeffAlign)
        if (aAddr != 0L) kmDealloc(aAddr, aSize, aAlign)
        if (aCoeffAddr != 0L) kmDealloc(aCoeffAddr, aCoeffSize, aCoeffAlign)
        if (rAddr != 0L) kmDealloc(rAddr, rSize, rAlign)
    }
}

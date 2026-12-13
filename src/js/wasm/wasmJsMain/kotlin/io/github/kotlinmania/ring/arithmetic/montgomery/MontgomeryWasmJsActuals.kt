@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.arithmetic.montgomery

import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadArithmeticMontgomeryNapiAddon(): JsAny?

private val arithmeticMontgomeryNapiAddon: JsAny? = loadArithmeticMontgomeryNapiAddon()

@JsFun("(addon, p0, p1, p2, p3, p4, p5) => addon.ringArithmeticMontgomeryLimbsMulMontExternBnMul4xMont(p0, p1, p2, p3, p4, p5)")
private external fun wasmRingArithmeticMontgomeryLimbsMulMontExternBnMul4xMont(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String, p5: String)

@JsFun("(addon, p0, p1, p2, p3, p4, p5) => addon.ringArithmeticMontgomeryLimbsMulMontExternBnMulMontNohw(p0, p1, p2, p3, p4, p5)")
private external fun wasmRingArithmeticMontgomeryLimbsMulMontExternBnMulMontNohw(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String, p5: String)

@JsFun("(addon, p0, p1, p2, p3, p4, p5, p6) => addon.ringArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(p0, p1, p2, p3, p4, p5, p6)")
private external fun wasmRingArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String, p5: String, p6: String): Int

@JsFun("(addon, p0, p1, p2, p3) => addon.ringArithmeticMontgomeryLimbsMulAddLimb(p0, p1, p2, p3)")
private external fun wasmRingArithmeticMontgomeryLimbsMulAddLimb(addon: JsAny?, p0: String, p1: String, p2: String, p3: String): String

internal actual fun limbsMulMontExternBnMul4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n1: ConstPtr, n01: N0, len: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasmRingArithmeticMontgomeryLimbsMulMontExternBnMul4xMont(arithmeticMontgomeryNapiAddon, r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString(), n1.rawAddress.toString(), n01Addr.toString(), len.get().toLong().toString())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun limbsMulMontExternBnMulMontNohw(r: MutPtr, a: ConstPtr, b: ConstPtr, n1: ConstPtr, n01: N0, len: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasmRingArithmeticMontgomeryLimbsMulMontExternBnMulMontNohw(arithmeticMontgomeryNapiAddon, r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString(), n1.rawAddress.toString(), n01Addr.toString(), len.get().toLong().toString())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun limbsFromMontInPlaceExternBnFromMontgomeryInPlace(r1: MutPtr, numR: SizeT, a: MutPtr, numA: SizeT, n: ConstPtr, numN: SizeT, n01: N0): io.github.kotlinmania.ring.bssl.Result {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        val kmResult = Result(wasmRingArithmeticMontgomeryLimbsFromMontInPlaceExternBnFromMontgomeryInPlace(arithmeticMontgomeryNapiAddon, r1.rawAddress.toString(), numR.toLong().toString(), a.rawAddress.toString(), numA.toLong().toString(), n.rawAddress.toString(), numN.toLong().toString(), n01Addr.toString()))
        return kmResult
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

public actual fun limbsMulAddLimb(r: MutPtr, a: ConstPtr, b: Limb, numLimbs: SizeT): Limb =
    wasmRingArithmeticMontgomeryLimbsMulAddLimb(arithmeticMontgomeryNapiAddon, r.rawAddress.toString(), a.rawAddress.toString(), b.toLong().toString(), numLimbs.toLong().toString()).toULong()

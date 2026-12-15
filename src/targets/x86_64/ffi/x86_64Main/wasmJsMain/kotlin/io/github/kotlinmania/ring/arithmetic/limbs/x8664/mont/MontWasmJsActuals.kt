@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.arithmetic.limbs.x8664.mont

import io.github.kotlinmania.ring.arithmetic.n0.N0
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.limb.LeakyWindow
import io.github.kotlinmania.ring.limb.Limb
import io.github.kotlinmania.ring.limb.Window
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadArithmeticLimbsX8664MontX8664mainNapiAddon(): JsAny?

private val arithmeticLimbsX8664MontX8664mainNapiAddon: JsAny? = loadArithmeticLimbsX8664MontX8664mainNapiAddon()

@JsFun("(addon, p0, p1, p2, p3, p4, p5) => addon.ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont(p0, p1, p2, p3, p4, p5)")
private external fun wasmRingArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String, p5: String)

@JsFun("(addon, p0, p1, p2, p3, p4, p5) => addon.ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont(p0, p1, p2, p3, p4, p5)")
private external fun wasmRingArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String, p5: String)

@JsFun("(addon, p0, p1, p2, p3, p4, p5) => addon.ringArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont(p0, p1, p2, p3, p4, p5)")
private external fun wasmRingArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String, p5: String)

@JsFun("(addon, p0, p1, p2, p3) => addon.ringArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5(p0, p1, p2, p3)")
private external fun wasmRingArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5(addon: JsAny?, p0: String, p1: String, p2: String, p3: String)

@JsFun("(addon, p0, p1, p2, p3) => addon.ringArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5(p0, p1, p2, p3)")
private external fun wasmRingArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5(addon: JsAny?, p0: String, p1: String, p2: String, p3: String)

@JsFun("(addon, p0, p1, p2, p3, p4, p5, p6) => addon.ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5(p0, p1, p2, p3, p4, p5, p6)")
private external fun wasmRingArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String, p5: String, p6: String)

@JsFun("(addon, p0, p1, p2, p3, p4, p5, p6) => addon.ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5(p0, p1, p2, p3, p4, p5, p6)")
private external fun wasmRingArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String, p5: String, p6: String)

@JsFun("(addon, p0, p1, p2, p3, p4, p5, p6) => addon.ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw(p0, p1, p2, p3, p4, p5, p6)")
private external fun wasmRingArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String, p5: String, p6: String)

@JsFun("(addon, p0, p1, p2, p3, p4, p5, p6) => addon.ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5(p0, p1, p2, p3, p4, p5, p6)")
private external fun wasmRingArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String, p5: String, p6: String)

internal actual fun mulMont54xExternBnMulx4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n2: ConstPtr, n01: N0, len: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasmRingArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont(arithmeticLimbsX8664MontX8664mainNapiAddon, r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString(), n2.rawAddress.toString(), n01Addr.toString(), len.get().toLong().toString())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun mulMont54xExternBnMul4xMont(r: MutPtr, a: ConstPtr, b: ConstPtr, n2: ConstPtr, n01: N0, len: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasmRingArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont(arithmeticLimbsX8664MontX8664mainNapiAddon, r.rawAddress.toString(), a.rawAddress.toString(), b.rawAddress.toString(), n2.rawAddress.toString(), n01Addr.toString(), len.get().toLong().toString())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun sqrMont5ExternBnSqr8xMont(rp: MutPtr, ap: ConstPtr, mulxAdxCapable: Limb, np: ConstPtr, n01: N0, num: NonZeroSizeT) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasmRingArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont(arithmeticLimbsX8664MontX8664mainNapiAddon, rp.rawAddress.toString(), ap.rawAddress.toString(), mulxAdxCapable.toLong().toString(), np.rawAddress.toString(), n01Addr.toString(), num.get().toLong().toString())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun scatter5ExternBnScatter5(inp: ConstPtr, num: NonZeroSizeT, table1: MutPtr, power1: LeakyWindow) {
    wasmRingArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5(arithmeticLimbsX8664MontX8664mainNapiAddon, inp.rawAddress.toString(), num.get().toLong().toString(), table1.rawAddress.toString(), power1.toLong().toString())
}

internal actual fun gather5ExternBnGather5(out: MutPtr, num: NonZeroSizeT, table1: ConstPtr, power1: Window) {
    wasmRingArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5(arithmeticLimbsX8664MontX8664mainNapiAddon, out.rawAddress.toString(), num.get().toLong().toString(), table1.rawAddress.toString(), power1.toLong().toString())
}

internal actual fun mulMontGather5AmmExternBnMul4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasmRingArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5(arithmeticLimbsX8664MontX8664mainNapiAddon, rp.rawAddress.toString(), ap.rawAddress.toString(), table1.rawAddress.toString(), np.rawAddress.toString(), n01Addr.toString(), num.get().toLong().toString(), power1.toLong().toString())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun mulMontGather5AmmExternBnMulx4xMontGather5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasmRingArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5(arithmeticLimbsX8664MontX8664mainNapiAddon, rp.rawAddress.toString(), ap.rawAddress.toString(), table1.rawAddress.toString(), np.rawAddress.toString(), n01Addr.toString(), num.get().toLong().toString(), power1.toLong().toString())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun power5AmmExternBnPower5Nohw(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasmRingArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw(arithmeticLimbsX8664MontX8664mainNapiAddon, rp.rawAddress.toString(), ap.rawAddress.toString(), table1.rawAddress.toString(), np.rawAddress.toString(), n01Addr.toString(), num.get().toLong().toString(), power1.toLong().toString())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

internal actual fun power5AmmExternBnPowerx5(rp: MutPtr, ap: ConstPtr, table1: ConstPtr, np: ConstPtr, n01: N0, num: NonZeroSizeT, power1: Window) {
    val n01Value = n01.value
    val n01Layout = PrimitiveArrayLayouts.uLongArray(n01Value.size)
    val n01Size = maxOf(1L, n01Layout.sizeBytes)
    val n01Align = maxOf(1L, n01Layout.alignBytes)
    var n01Addr = 0L
    try {
        n01Addr = kmAlloc(n01Size, n01Align)
        n01Layout.writeNative(n01Addr, n01Value)
        wasmRingArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5(arithmeticLimbsX8664MontX8664mainNapiAddon, rp.rawAddress.toString(), ap.rawAddress.toString(), table1.rawAddress.toString(), np.rawAddress.toString(), n01Addr.toString(), num.get().toLong().toString(), power1.toLong().toString())
    } finally {
        if (n01Addr != 0L) kmDealloc(n01Addr, n01Size, n01Align)
    }
}

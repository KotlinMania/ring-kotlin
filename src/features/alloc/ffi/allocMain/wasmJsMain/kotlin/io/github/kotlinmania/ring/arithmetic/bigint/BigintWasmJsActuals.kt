@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.arithmetic.bigint

import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.ring.limb.Window
import io.github.kotlinmania.rustlang.core.mem.get
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result

@JsFun("() => { if (typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring !== null; if (typeof process === 'undefined' || !process.versions || !process.versions.node) { globalThis.__km_napi_ring = null; return false; } var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) { globalThis.__km_napi_ring = null; return false; } try { globalThis.__km_napi_ring = req('@kotlinmania/ring-native-bindings'); return true; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { globalThis.__km_napi_ring = req(c); return true; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } globalThis.__km_napi_ring = null; return false; }")
private external fun initArithmeticBigintNapiAddon(): Boolean

private val arithmeticBigintNapiAvailable: Boolean = initArithmeticBigintNapiAddon()

@JsFun("(p0, p1, p2, p3, p4) => globalThis.__km_napi_ring.ringArithmeticBigintElemSubExternLimbsSubMod(p0, p1, p2, p3, p4)")
private external fun wasmRingArithmeticBigintElemSubExternLimbsSubMod(p0: String, p1: String, p2: String, p3: String, p4: String)

@JsFun("(p0, p1, p2, p3) => globalThis.__km_napi_ring.ringArithmeticBigintGatherExternLimbsSelect51232(p0, p1, p2, p3)")
private external fun wasmRingArithmeticBigintGatherExternLimbsSelect51232(p0: String, p1: String, p2: String, p3: String): Int

internal actual fun elemSubExternLimbsSubMod(r: MutPtr, a1: ConstPtr, b1: ConstPtr, m1: ConstPtr, numLimbs: NonZeroSizeT) {
    if (arithmeticBigintNapiAvailable) {
        wasmRingArithmeticBigintElemSubExternLimbsSubMod(r.rawAddress.toString(), a1.rawAddress.toString(), b1.rawAddress.toString(), m1.rawAddress.toString(), numLimbs.get().toLong().toString())
    } else {
        throw UnsupportedOperationException("Native FFI addon is not available")
    }
}

internal actual fun gatherExternLimbsSelect51232(r: MutPtr, table1: ConstPtr, numLimbs: SizeT, i1: Window): io.github.kotlinmania.ring.bssl.Result =
    if (arithmeticBigintNapiAvailable) Result(wasmRingArithmeticBigintGatherExternLimbsSelect51232(r.rawAddress.toString(), table1.rawAddress.toString(), numLimbs.toLong().toString(), i1.toLong().toString())) else throw UnsupportedOperationException("Native FFI addon is not available")

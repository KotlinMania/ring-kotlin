@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.cpu.intel

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.sync.atomic.AtomicU32

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadCpuIntelX8664mainNapiAddon(): JsAny?

private val cpuIntelX8664mainNapiAddon: JsAny? = loadCpuIntelX8664mainNapiAddon()

@JsFun("(addon) => addon.ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternAVX2AVAILABLE()")
private external fun wasmRingCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternAVX2AVAILABLE(addon: JsAny?): String

@JsFun("(addon) => addon.ringCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternADXBMI2AVAILABLE()")
private external fun wasmRingCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternADXBMI2AVAILABLE(addon: JsAny?): String

@JsFun("(addon, p0) => addon.ringCpuIntelX8664mainGetOrInitExternOpensslCpuidSetup(p0)")
private external fun wasmRingCpuIntelX8664mainGetOrInitExternOpensslCpuidSetup(addon: JsAny?, p0: String)

internal actual val cpuidToCapsAndSetCFlagsExternAVX2_AVAILABLE: AtomicU32
    get() = AtomicU32.TYPE_LAYOUT.readNative(wasmRingCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternAVX2AVAILABLE(cpuIntelX8664mainNapiAddon).toLong())

internal actual val cpuidToCapsAndSetCFlagsExternADX_BMI2_AVAILABLE: AtomicU32
    get() = AtomicU32.TYPE_LAYOUT.readNative(wasmRingCpuIntelX8664mainGetCpuidToCapsAndSetCFlagsExternADXBMI2AVAILABLE(cpuIntelX8664mainNapiAddon).toLong())

internal actual fun getOrInitExternOpensslCpuidSetup(out: UIntArray) {
    val outLayout = PrimitiveArrayLayouts.uIntArray(out.size)
    val outSize = maxOf(1L, outLayout.sizeBytes)
    val outAlign = maxOf(1L, outLayout.alignBytes)
    var outAddr = 0L
    try {
        outAddr = kmAlloc(outSize, outAlign)
        outLayout.writeNative(outAddr, out)
        wasmRingCpuIntelX8664mainGetOrInitExternOpensslCpuidSetup(cpuIntelX8664mainNapiAddon, outAddr.toString())
        val outAfter = outLayout.readNative(outAddr)
        outAfter.copyInto(out)
    } finally {
        if (outAddr != 0L) kmDealloc(outAddr, outSize, outAlign)
    }
}

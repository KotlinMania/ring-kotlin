@file:OptIn(ExperimentalUnsignedTypes::class, ExperimentalWasmJsInterop::class)

package io.github.kotlinmania.ring.aead.chacha20poly1305.integrated

import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.TypeLayout
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

@JsFun("() => { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; }")
private external fun loadAeadChacha20poly1305IntegratedAarch64mainNapiAddon(): JsAny?

private val aeadChacha20poly1305IntegratedAarch64mainNapiAddon: JsAny? = loadAeadChacha20poly1305IntegratedAarch64mainNapiAddon()

@JsFun("(addon, p0, p1, p2, p3, p4, p5) => addon.ringAeadChacha20poly1305IntegratedAarch64mainSealExternChacha20Poly1305Seal(p0, p1, p2, p3, p4, p5)")
private external fun wasmRingAeadChacha20poly1305IntegratedAarch64mainSealExternChacha20Poly1305Seal(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String, p5: String)

@JsFun("(addon, p0, p1, p2, p3, p4, p5) => addon.ringAeadChacha20poly1305IntegratedAarch64mainOpenExternChacha20Poly1305Open(p0, p1, p2, p3, p4, p5)")
private external fun wasmRingAeadChacha20poly1305IntegratedAarch64mainOpenExternChacha20Poly1305Open(addon: JsAny?, p0: String, p1: String, p2: String, p3: String, p4: String, p5: String)

internal actual fun <SealDataIn> sealExternChacha20Poly1305Seal(outCiphertext: MutPtr, plaintext: ConstPtr, plaintextLen: ULong, ad: ConstPtr, adLen: ULong, data: InOut<SealDataIn>, typeLayoutSealDataIn: TypeLayout<SealDataIn>) {
    val dataLayout = InOut.typeLayout<SealDataIn>(typeLayoutSealDataIn)
    val dataSize = maxOf(1L, dataLayout.sizeBytes)
    val dataAlign = maxOf(1L, dataLayout.alignBytes)
    var dataAddr = 0L
    try {
        dataAddr = kmAlloc(dataSize, dataAlign)
        dataLayout.writeNative(dataAddr, data)
        wasmRingAeadChacha20poly1305IntegratedAarch64mainSealExternChacha20Poly1305Seal(aeadChacha20poly1305IntegratedAarch64mainNapiAddon, outCiphertext.rawAddress.toString(), plaintext.rawAddress.toString(), plaintextLen.toLong().toString(), ad.rawAddress.toString(), adLen.toLong().toString(), dataAddr.toString())
        val dataAfter = dataLayout.readNative(dataAddr)
        data.input = dataAfter.input
        data.out = dataAfter.out
    } finally {
        if (dataAddr != 0L) kmDealloc(dataAddr, dataSize, dataAlign)
    }
}

internal actual fun <OpenDataIn> openExternChacha20Poly1305Open(outPlaintext: MutPtr, ciphertext: ConstPtr, plaintextLen: ULong, ad1: ConstPtr, adLen1: ULong, data1: InOut<OpenDataIn>, typeLayoutOpenDataIn: TypeLayout<OpenDataIn>) {
    val data1Layout = InOut.typeLayout<OpenDataIn>(typeLayoutOpenDataIn)
    val data1Size = maxOf(1L, data1Layout.sizeBytes)
    val data1Align = maxOf(1L, data1Layout.alignBytes)
    var data1Addr = 0L
    try {
        data1Addr = kmAlloc(data1Size, data1Align)
        data1Layout.writeNative(data1Addr, data1)
        wasmRingAeadChacha20poly1305IntegratedAarch64mainOpenExternChacha20Poly1305Open(aeadChacha20poly1305IntegratedAarch64mainNapiAddon, outPlaintext.rawAddress.toString(), ciphertext.rawAddress.toString(), plaintextLen.toLong().toString(), ad1.rawAddress.toString(), adLen1.toLong().toString(), data1Addr.toString())
        val data1After = data1Layout.readNative(data1Addr)
        data1.input = data1After.input
        data1.out = data1After.out
    } finally {
        if (data1Addr != 0L) kmDealloc(data1Addr, data1Size, data1Align)
    }
}

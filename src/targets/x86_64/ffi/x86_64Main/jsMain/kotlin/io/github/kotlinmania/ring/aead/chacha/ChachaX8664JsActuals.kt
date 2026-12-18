@file:OptIn(ExperimentalUnsignedTypes::class)

package io.github.kotlinmania.ring.aead.chacha

import io.github.kotlinmania.ring.c.SizeT
import io.github.kotlinmania.rustlang.core.intrinsics.kmAlloc
import io.github.kotlinmania.rustlang.core.intrinsics.kmDealloc
import io.github.kotlinmania.rustlang.core.mem.PrimitiveArrayLayouts
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr

private val aeadChachaX8664mainNapiAddon: dynamic =
    js("(function() { if (typeof globalThis !== 'undefined' && typeof globalThis.__km_napi_ring !== 'undefined') return globalThis.__km_napi_ring; if (typeof process === 'undefined' || !process.versions || !process.versions.node) return null; var mod = process.getBuiltinModule ? process.getBuiltinModule('module') : (process.mainModule && process.mainModule.constructor); var req = (mod && mod.createRequire) ? mod.createRequire((process.cwd ? process.cwd() : '.') + '/package.json') : (process.mainModule ? process.mainModule.require : null); if (!req) return null; try { var pkg = req('@kotlinmania/ring-native-bindings'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = pkg; return pkg; } catch (_) {} try { var nested = req('@kotlinmania/ring-native-bindings/node-ring/index.js'); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = nested; return nested; } catch (_) {} var fs = req('fs'); var path = req('path'); var dir = process.cwd ? process.cwd() : '.'; var rels = ['node-ring/index.js', 'kotlin/node-ring/index.js', 'src/js/node-ring/dist/index.js', 'ring_native.node', 'build/node-ffi/ring_native.node', 'build/node-ffi/release/ring_native.node', 'build/node-ffi/debug/ring_native.node', 'src/js/node-ring/build/Release/ring_native.node', 'src/js/node-ring/build/Debug/ring_native.node', 'src/js/node-ring/dist/build/Release/ring_native.node', 'src/js/node-ring/dist/build/Debug/ring_native.node']; for (var d = 0; d < 8; d++) { for (var i = 0; i < rels.length; i++) { var c = path.resolve(dir, rels[i]); if (fs.existsSync(c)) { var loaded = req(c); if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = loaded; return loaded; } } var parent = path.dirname(dir); if (parent === dir) break; dir = parent; } if (typeof globalThis !== 'undefined') globalThis.__km_napi_ring = null; return null; })()")

internal actual fun encryptExternChaCha20Ctr32Avx2(out: MutPtr, input: ConstPtr, inLen: SizeT, key: UIntArray, counter1: Counter) {
    val keyLayout = PrimitiveArrayLayouts.uIntArray(key.size)
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    val counter1Value = counter1.value
    val counter1Layout = PrimitiveArrayLayouts.uIntArray(counter1Value.size)
    val counter1Size = maxOf(1L, counter1Layout.sizeBytes)
    val counter1Align = maxOf(1L, counter1Layout.alignBytes)
    var counter1Addr = 0L
    try {
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        counter1Addr = kmAlloc(counter1Size, counter1Align)
        counter1Layout.writeNative(counter1Addr, counter1Value)
        aeadChachaX8664mainNapiAddon.ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Avx2(out.rawAddress.toString(), input.rawAddress.toString(), inLen.toLong().toString(), keyAddr.toString(), counter1Addr.toString())
    } finally {
        if (counter1Addr != 0L) kmDealloc(counter1Addr, counter1Size, counter1Align)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

internal actual fun encryptExternChaCha20Ctr32Ssse34x(out: MutPtr, input: ConstPtr, inLen: SizeT, key: UIntArray, counter1: Counter) {
    val keyLayout = PrimitiveArrayLayouts.uIntArray(key.size)
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    val counter1Value = counter1.value
    val counter1Layout = PrimitiveArrayLayouts.uIntArray(counter1Value.size)
    val counter1Size = maxOf(1L, counter1Layout.sizeBytes)
    val counter1Align = maxOf(1L, counter1Layout.alignBytes)
    var counter1Addr = 0L
    try {
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        counter1Addr = kmAlloc(counter1Size, counter1Align)
        counter1Layout.writeNative(counter1Addr, counter1Value)
        aeadChachaX8664mainNapiAddon.ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Ssse34x(out.rawAddress.toString(), input.rawAddress.toString(), inLen.toLong().toString(), keyAddr.toString(), counter1Addr.toString())
    } finally {
        if (counter1Addr != 0L) kmDealloc(counter1Addr, counter1Size, counter1Align)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

internal actual fun encryptExternChaCha20Ctr32Nohw(out: MutPtr, input: ConstPtr, inLen: SizeT, key: UIntArray, counter1: Counter) {
    val keyLayout = PrimitiveArrayLayouts.uIntArray(key.size)
    val keySize = maxOf(1L, keyLayout.sizeBytes)
    val keyAlign = maxOf(1L, keyLayout.alignBytes)
    var keyAddr = 0L
    val counter1Value = counter1.value
    val counter1Layout = PrimitiveArrayLayouts.uIntArray(counter1Value.size)
    val counter1Size = maxOf(1L, counter1Layout.sizeBytes)
    val counter1Align = maxOf(1L, counter1Layout.alignBytes)
    var counter1Addr = 0L
    try {
        keyAddr = kmAlloc(keySize, keyAlign)
        keyLayout.writeNative(keyAddr, key)
        counter1Addr = kmAlloc(counter1Size, counter1Align)
        counter1Layout.writeNative(counter1Addr, counter1Value)
        aeadChachaX8664mainNapiAddon.ringAeadChachaX8664mainEncryptExternChaCha20Ctr32Nohw(out.rawAddress.toString(), input.rawAddress.toString(), inLen.toLong().toString(), keyAddr.toString(), counter1Addr.toString())
    } finally {
        if (counter1Addr != 0L) kmDealloc(counter1Addr, counter1Size, counter1Align)
        if (keyAddr != 0L) kmDealloc(keyAddr, keySize, keyAlign)
    }
}

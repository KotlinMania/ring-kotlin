// port-lint: source aead/aes/vp.rs
package io.github.kotlinmania.ring.aead.aes.vp

import io.github.kotlinmania.ring.aead.aes.BLOCK_LEN
import io.github.kotlinmania.ring.aead.aes.Block
import io.github.kotlinmania.ring.aead.aes.EncryptBlock
import io.github.kotlinmania.ring.aead.aes.EncryptCtr32
import io.github.kotlinmania.ring.aead.aes.Iv
import io.github.kotlinmania.ring.aead.aes.KeyBytes
import io.github.kotlinmania.ring.aead.aes.Overlapping
import io.github.kotlinmania.ring.aead.aes.encryptBlockUsingEncryptIvXorBlock
import io.github.kotlinmania.ring.aead.aes.encryptIvXorBlockUsingCtr32
import io.github.kotlinmania.ring.aead.aes.ffi.AesKey
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.c.NonZeroSizeT
import io.github.kotlinmania.ring.cpu.intel.Ssse3
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.ffi.primitives.CInt
import io.github.kotlinmania.rustlang.core.mem.FieldSpec
import io.github.kotlinmania.rustlang.core.mem.ReprKind
import io.github.kotlinmania.rustlang.core.mem.StructLayout
import io.github.kotlinmania.rustlang.core.mem.StructTypeLayout
import io.github.kotlinmania.rustlang.core.ptr.ConstPtr
import io.github.kotlinmania.rustlang.core.ptr.MutPtr
import io.github.kotlinmania.rustlang.core.result.Result

public fun interface FnCallback {
    public operator fun invoke(arg0: ConstPtr, arg1: BitLength<CInt>, arg2: MutPtr): CInt
}

public typealias RequiredCpuFeatures = Ssse3

public open class Key(
    public var inner: AesKey,
) : EncryptBlock,
    EncryptCtr32 {
    public open fun clone(): Key = Key(inner)

    public override fun encryptBlock(block: Block): Block = encryptBlockUsingEncryptIvXorBlock(this, block)

    public override fun encryptIvXorBlock(iv: Iv, block: Block): Block = encryptIvXorBlockUsingCtr32(this, iv, block)

    public override fun ctr32EncryptWithin(inOut: Overlapping, ctr: Counter) {
        run {
            fun vpaesCtr32EncryptBlocks(input: ConstPtr, output: MutPtr, blocks: NonZeroSizeT, key: AesKey, ivec: Counter) = ctr32EncryptWithinExternVpaesCtr32EncryptBlocks(input, output, blocks, key, ivec)
            this.inner.ctr32EncryptBlocks(::vpaesCtr32EncryptBlocks, inOut, ctr)
        }
    }

    public companion object {
        public val TYPE_LAYOUT: StructTypeLayout<Key> =
            StructTypeLayout(
                StructLayout.compute(
                    name = "Key",
                    fields =
                        listOf(
                            FieldSpec("inner", AesKey.typeLayout().sizeBytes, AesKey.typeLayout().alignBytes),
                        ),
                    repr = ReprKind.RUST,
                ),
                { addr ->
                    Key(
                        (AesKey.typeLayout()).readNative(addr + TYPE_LAYOUT.structLayout.offsetOf("inner")),
                    )
                },
                { addr, value ->
                    (AesKey.typeLayout()).writeNative(addr + TYPE_LAYOUT.structLayout.offsetOf("inner"), value.inner)
                },
            )

        public fun typeLayout(): StructTypeLayout<Key> = TYPE_LAYOUT

        public fun new(bytes: KeyBytes, cpu: RequiredCpuFeatures): Result<Key, Unspecified> {
            val inner =
                when (
                    val tryResult =
                        run {
                            fun vpaesSetEncryptKey(userKey: ConstPtr, bits: BitLength<CInt>, key: MutPtr): CInt = newExternVpaesSetEncryptKey(userKey, bits, key)
                            AesKey.new(::vpaesSetEncryptKey, bytes)
                        }
                ) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Key, Unspecified>(tryResult.errValue())
                }
            return Result.Ok<Key, Unspecified>(Key(inner = inner))
        }
    }
}

internal expect fun newExternVpaesSetEncryptKey(userKey: ConstPtr, bits: BitLength<CInt>, key: MutPtr): CInt

internal expect fun ctr32EncryptWithinExternVpaesCtr32EncryptBlocks(input: ConstPtr, output: MutPtr, blocks: NonZeroSizeT, key: AesKey, ivec: Counter)

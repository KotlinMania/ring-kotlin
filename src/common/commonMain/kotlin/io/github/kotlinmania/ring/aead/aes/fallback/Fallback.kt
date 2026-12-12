// port-lint: source aead/aes/fallback.rs
package io.github.kotlinmania.ring.aead.aes.fallback

import io.github.kotlinmania.ring.aead.aes.BLOCK_LEN
import io.github.kotlinmania.ring.aead.aes.Block
import io.github.kotlinmania.ring.aead.aes.EncryptBlock
import io.github.kotlinmania.ring.aead.aes.EncryptCtr32
import io.github.kotlinmania.ring.aead.aes.Iv
import io.github.kotlinmania.ring.aead.aes.KeyBytes
import io.github.kotlinmania.ring.aead.aes.Overlapping
import io.github.kotlinmania.ring.aead.aes.encryptIvXorBlockUsingEncryptBlock
import io.github.kotlinmania.ring.aead.aes.ffi.AesKey
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.c.NonZeroSizeT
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

public fun interface FnCallback1 {
    public operator fun invoke(arg0: Block, arg1: MutPtr, arg2: AesKey)
}

public open class Key(
    public var inner: AesKey,
) : EncryptBlock,
    EncryptCtr32 {
    public open fun clone(): Key = Key(inner)

    public override fun encryptBlock(block: Block): Block =
        run {
            fun aesNohwEncrypt(a: Block, r: MutPtr, key: AesKey) = encryptBlockExternAesNohwEncrypt(a, r, key)
            this.inner.encryptBlock(::aesNohwEncrypt, block)
        }

    public override fun encryptIvXorBlock(iv: Iv, block: Block): Block = encryptIvXorBlockUsingEncryptBlock(this, iv, block)

    public override fun ctr32EncryptWithin(inOut: Overlapping, ctr: Counter) {
        run {
            fun aesNohwCtr32EncryptBlocks(input: ConstPtr, output: MutPtr, blocks: NonZeroSizeT, key: AesKey, ivec: Counter) = ctr32EncryptWithinExternAesNohwCtr32EncryptBlocks(input, output, blocks, key, ivec)
            this.inner.ctr32EncryptBlocks(::aesNohwCtr32EncryptBlocks, inOut, ctr)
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

        public fun new(bytes: KeyBytes): Result<Key, Unspecified> {
            val inner =
                when (
                    val tryResult =
                        run {
                            fun aesNohwSetEncryptKey(userKey: ConstPtr, bits: BitLength<CInt>, key: MutPtr): CInt = newExternAesNohwSetEncryptKey(userKey, bits, key)
                            AesKey.new(::aesNohwSetEncryptKey, bytes)
                        }
                ) {
                    is Result.Ok<*, *> -> tryResult.okValue()
                    is Result.Err<*, *> -> return Result.Err<Key, Unspecified>(tryResult.errValue())
                }
            return Result.Ok<Key, Unspecified>(Key(inner = inner))
        }
    }
}

internal expect fun newExternAesNohwSetEncryptKey(userKey: ConstPtr, bits: BitLength<CInt>, key: MutPtr): CInt

internal expect fun encryptBlockExternAesNohwEncrypt(a: Block, r: MutPtr, key: AesKey)

internal expect fun ctr32EncryptWithinExternAesNohwCtr32EncryptBlocks(input: ConstPtr, output: MutPtr, blocks: NonZeroSizeT, key: AesKey, ivec: Counter)

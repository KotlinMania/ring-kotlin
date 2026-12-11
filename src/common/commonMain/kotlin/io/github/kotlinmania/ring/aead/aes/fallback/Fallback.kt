// port-lint: source aead/aes/fallback.rs
package io.github.kotlinmania.ring.aead.aes.fallback

import io.github.kotlinmania.ring.aead.aes.Block
import io.github.kotlinmania.ring.aead.aes.EncryptBlock
import io.github.kotlinmania.ring.aead.aes.EncryptCtr32
import io.github.kotlinmania.ring.aead.aes.Iv
import io.github.kotlinmania.ring.aead.aes.KeyBytes
import io.github.kotlinmania.ring.aead.aes.Overlapping
import io.github.kotlinmania.ring.aead.aes.encryptIvXorBlockUsingEncryptBlock
import io.github.kotlinmania.ring.aead.aes.ffi.AesKey
import io.github.kotlinmania.ring.aead.aes.ffi.Counter
import io.github.kotlinmania.ring.aead.aes.ffi.ctr32EncryptBlocks
import io.github.kotlinmania.ring.aead.aes.ffi.setEncryptKey
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.result.Result

public open class Key(
    public var inner: AesKey,
) : EncryptBlock,
    EncryptCtr32 {
    public open fun clone(): Key = Key(inner)

    public override fun encryptBlock(block: Block): Block = io.github.kotlinmania.ring.aead.aes.ffi.encryptBlock(aesNohwEncrypt, block, this.inner)

    public override fun encryptIvXorBlock(iv: Iv, block: Block): Block = encryptIvXorBlockUsingEncryptBlock(this, iv, block)

    public override fun ctr32EncryptWithin(inOut: Overlapping, ctr: Counter) {
        ctr32EncryptBlocks(aesNohwCtr32EncryptBlocks, inOut, this.inner, ctr)
    }

    public companion object {
        public fun new(bytes: KeyBytes): Result<Key, Unspecified> {
            val inner = when (val tryResult = setEncryptKey(aesNohwSetEncryptKey, bytes)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Key, Unspecified>(tryResult.errValue()) }
            return Result.Ok<Key, Unspecified>(Key(inner = inner))
        }
    }
}

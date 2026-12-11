// port-lint: source aead/aes/vp.rs
package io.github.kotlinmania.ring.aead.aes.vp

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
import io.github.kotlinmania.ring.aead.aes.ffi.ctr32EncryptBlocks
import io.github.kotlinmania.ring.aead.aes.ffi.setEncryptKey
import io.github.kotlinmania.ring.cpu.intel.Ssse3
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.result.Result

public typealias RequiredCpuFeatures = Ssse3

public open class Key(
    public var inner: AesKey,
) : EncryptBlock,
    EncryptCtr32 {
    public open fun clone(): Key = Key(inner)

    public override fun encryptBlock(block: Block): Block = encryptBlockUsingEncryptIvXorBlock(this, block)

    public override fun encryptIvXorBlock(iv: Iv, block: Block): Block = encryptIvXorBlockUsingCtr32(this, iv, block)

    public override fun ctr32EncryptWithin(inOut: Overlapping, ctr: Counter) {
        ctr32EncryptBlocks(vpaesCtr32EncryptBlocks, inOut, this.inner, ctr)
    }

    public companion object {
        public fun new(bytes: KeyBytes, cpu: RequiredCpuFeatures): Result<Key, Unspecified> {
            val inner = when (val tryResult = setEncryptKey(vpaesSetEncryptKey, bytes)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Key, Unspecified>(tryResult.errValue()) }
            return Result.Ok<Key, Unspecified>(Key(inner = inner))
        }
    }
}

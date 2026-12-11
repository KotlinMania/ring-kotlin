// port-lint: source aead/aes/hw.rs
package io.github.kotlinmania.ring.aead.aes.hw

import io.github.kotlinmania.cfgif.cfgif.cfgIf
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
import io.github.kotlinmania.ring.cpu.intel.Aes
import io.github.kotlinmania.ring.cpu.intel.Avx
import io.github.kotlinmania.ring.cpu.intel.Ssse3
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.result.Result

// Some functions seem to have been written to require only SSE/SSE2
// but there seem to be no SSSE3-less CPUs with AES-NI, and we don't
// have feature detection for SSE2.
public typealias RequiredCpuFeatures = Pair<Aes, Ssse3>

public typealias OptionalCpuFeatures = Avx

public open class Key(
    public var inner: AesKey,
) : EncryptBlock,
    EncryptCtr32 {
    public open fun clone(): Key = Key(inner)

    public open fun innerLessSafe(): AesKey = this.inner

    public override fun encryptBlock(block: Block): Block = encryptBlockUsingEncryptIvXorBlock(this, block)

    public override fun encryptIvXorBlock(iv: Iv, block: Block): Block = encryptIvXorBlockUsingCtr32(this, iv, block)

    public override fun ctr32EncryptWithin(inOut: Overlapping, ctr: Counter) {
        ctr32EncryptBlocks(aesHwCtr32EncryptBlocks, inOut, this.inner, ctr)
    }

    public companion object {
        public fun new(bytes: KeyBytes, tupleArg1: RequiredCpuFeatures, optionalCpuFeatures: OptionalCpuFeatures?): Result<Key, Unspecified> {
            // Ssse3 is required, but upstream only uses this if there is also Avx;
            // presumably the base version is faster on pre-AVX CPUs.
            val inner =
                if (true) {
                    when (val tryResult = setEncryptKey(aesHwSetEncryptKeyAlt, bytes)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Key, Unspecified>(tryResult.errValue()) }
                } else {
                    when (val tryResult = setEncryptKey(aesHwSetEncryptKeyBase, bytes)) { is Result.Ok<*, *> -> tryResult.okValue(); is Result.Err<*, *> -> return Result.Err<Key, Unspecified>(tryResult.errValue()) }
                }
            return Result.Ok<Key, Unspecified>(Key(inner = inner))
        }
    }
}

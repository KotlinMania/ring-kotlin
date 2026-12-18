package io.github.kotlinmania.ring.aead.chacha20poly1305

import io.github.kotlinmania.ring.aead.Aad
import io.github.kotlinmania.ring.aead.Tag
import io.github.kotlinmania.ring.aead.chacha.Overlapping
import io.github.kotlinmania.ring.aead.nonce.Nonce
import io.github.kotlinmania.ring.cpu.Features
import io.github.kotlinmania.ring.cpu.getFeatureNeon
import io.github.kotlinmania.ring.cpu.getFeatureUnit
import io.github.kotlinmania.ring.error.inputtoolong.InputTooLongError
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.result.Result

public actual fun seal(key: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOut: MutableList<UByte>, cpu: Features): Result<Tag, InputTooLongError<Usize>> {
    when (val matchVal = cpu.getFeatureNeon()) {
        null -> {}
        else -> {
            val required = matchVal
            return io.github.kotlinmania.ring.aead.chacha20poly1305.integrated
                .seal(key, nonce, aad, inOut, required, cpu.getFeatureUnit())
        }
    }
    return sealFallback(key, nonce, aad, inOut, cpu)
}

public actual fun open(key: Key, nonce: Nonce, aad: Aad<List<UByte>>, inOut: Overlapping, cpu: Features): Result<Tag, InputTooLongError<Usize>> {
    when (val matchVal = cpu.getFeatureNeon()) {
        null -> {}
        else -> {
            val required = matchVal
            return io.github.kotlinmania.ring.aead.chacha20poly1305.integrated
                .open(key, nonce, aad, inOut, required, cpu.getFeatureUnit())
        }
    }
    return openFallback(key, nonce, aad, inOut, cpu)
}

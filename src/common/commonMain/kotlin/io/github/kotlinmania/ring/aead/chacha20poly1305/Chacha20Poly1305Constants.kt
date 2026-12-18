package io.github.kotlinmania.ring.aead.chacha20poly1305

import io.github.kotlinmania.ring.aead.chacha.KEY_LEN
import io.github.kotlinmania.ring.aead.maxInputLen
import io.github.kotlinmania.ring.polyfill.usizeFromU64Saturated
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.toUsize

public val KEY_LEN: Usize
    get() = KEY_LEN

public val MAX_IN_OUT_LEN: Usize = maxInputLen(64u.toUsize(), 1u.toUsize())

// https://tools.ietf.org/html/rfc8439#section-2.8
public val MAX_IN_OUT_LEN_BOUNDED_BY_RFC: Unit = check(MAX_IN_OUT_LEN == usizeFromU64Saturated(274877906880uL))

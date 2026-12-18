// port-lint: source aead/gcm.rs
package io.github.kotlinmania.ring.aead.gcm

import io.github.kotlinmania.ring.aead.gcm.clmul.Key
import io.github.kotlinmania.ring.aead.gcm.ffi.BLOCK_LEN
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi
import io.github.kotlinmania.ring.bits.BitLength
import io.github.kotlinmania.ring.polyfill.usizeFromU64
import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.toUsize

public fun <K> Context<K>.inOutWholeBlockBits(): BitLength<Usize> {
    val WHOLE_BLOCK_BITS_MASK: Usize = (0x7Fu.toUsize()).inv()
    check(WHOLE_BLOCK_BITS_MASK == ((BLOCK_LEN * 8u) - 1u).inv())
    return BitLength.fromBits(usizeFromU64(this.inOutLen.asBits()) and WHOLE_BLOCK_BITS_MASK)
}

/**
 * Access to `inner` for the integrated AES-GCM implementations only.
 */
public fun Context<Key>.inner(): Pair<HTable, Xi> = Pair(this.key.inner(), this.xi)

// port-lint: source aead/gcm.rs
package io.github.kotlinmania.ring.aead.gcm

import io.github.kotlinmania.ring.aead.gcm.clmulavxmovbe.Key
import io.github.kotlinmania.ring.aead.gcm.ffi.HTable
import io.github.kotlinmania.ring.aead.gcm.ffi.Xi

/**
 * Access to `inner` for the integrated AES-GCM implementations only.
 */
public fun Context<Key>.inner(): Pair<HTable, Xi> = Pair(this.key.inner(), this.xi)

/**
 * Access to `inner` for the integrated AES-GCM implementations only.
 */
public fun Context<io.github.kotlinmania.ring.aead.gcm.vclmulavx2.Key>.inner(overload2: Unit = Unit): Pair<HTable, Xi> = Pair(this.key.inner(), this.xi)

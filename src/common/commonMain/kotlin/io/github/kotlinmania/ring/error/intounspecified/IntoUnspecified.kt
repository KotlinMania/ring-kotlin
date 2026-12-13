// port-lint: source error/into_unspecified.rs
package io.github.kotlinmania.ring.error.intounspecified

import io.github.kotlinmania.ring.error.erase
import io.github.kotlinmania.ring.error.keyrejected.KeyRejected
import io.github.kotlinmania.ring.error.unspecified.Unspecified
import io.github.kotlinmania.rustlang.core.array.TryFromSliceError
import io.github.kotlinmania.untrusted.reader.EndOfInput

public fun fromUnspecified(source: EndOfInput): Unspecified = erase(source)

public fun fromUnspecified(source: TryFromSliceError): Unspecified = erase(source)

public fun fromUnspecified(source: KeyRejected): Unspecified = erase(source)

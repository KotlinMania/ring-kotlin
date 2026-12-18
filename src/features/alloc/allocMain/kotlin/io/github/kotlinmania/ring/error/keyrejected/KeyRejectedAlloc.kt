// port-lint: source error/key_rejected.rs
package io.github.kotlinmania.ring.error.keyrejected

// Error reporting.

public fun KeyRejected.Companion.tooSmall(): KeyRejected = KeyRejected("TooSmall")

public fun KeyRejected.Companion.tooLarge(): KeyRejected = KeyRejected("TooLarge")

public fun KeyRejected.Companion.privateModulusLenNotMultipleOf512Bits(): KeyRejected = KeyRejected("PrivateModulusLenNotMultipleOf512Bits")

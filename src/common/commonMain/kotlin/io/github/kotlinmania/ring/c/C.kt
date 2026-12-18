// port-lint: source c.rs
package io.github.kotlinmania.ring.c

import io.github.kotlinmania.rustlang.core.Usize
import io.github.kotlinmania.rustlang.core.num.nonzero.NonZeroUsize

// C types.
//
// Avoid using the `libc` crate to get C types since `libc` doesn't support
// all the targets we need to support. It turns out that the few types we need
// are all uniformly defined on the platforms we care about. This will
// probably change if/when we support 16-bit platforms or platforms where
// `Usize` and `uintptrT` are different sizes.
//
// Note(MSRV, feature(cSizeT)): Use `core.( ffi.cSizeT )`.
// Note(MSRV-1.79): Use `NonZero<cSizeT>`.

public typealias SizeT = Usize

public typealias NonZeroSizeT = NonZeroUsize

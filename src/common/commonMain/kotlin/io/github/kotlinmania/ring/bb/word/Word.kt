// port-lint: source bb/word.rs
package io.github.kotlinmania.ring.bb.word

import io.github.kotlinmania.ring.bb.leaky.LeakyWord

/**
 * A native word that may hold a secret.
 *
 * Note: Currently this is a type alias of `LeakyWord` so it doesn't enforce,
 * except by convention, the prevention of leaks. This is a temporary state to
 * support the refactorings that will
 *
 * Note: This isn't the native word size on targets where a pointer isn't the
 * same size as a native word. Note: Fix this.
 *
 * Note: Over time, we'll evolve Word into a newtype with an API that minimizes
 * leaks and makes all leaks explicit, like so:
 */
public typealias Word = LeakyWord

// Note:
// @repr(transparent)
// pub(crate) struct Word(LeakyWord);
//
// impl Word (
// pub fn leakWord(self) -> LeakyWord ( self.0 )
// )
//
// impl From<LeakyWord> for Word (
// fn from(w: LeakyWord) -> Self (
// // Note: Use a stronger `blackBox`.
// Self(core.hint.blackBox(w))
// )
// )
//

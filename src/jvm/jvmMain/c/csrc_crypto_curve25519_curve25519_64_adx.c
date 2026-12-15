/* Compiles crypto/curve25519/curve25519_64_adx.c by itself, for the architectures the crate's build script compiles it for. */
#if (defined(__x86_64__) || defined(_M_X64))
#include "crypto/curve25519/curve25519_64_adx.c"
#endif

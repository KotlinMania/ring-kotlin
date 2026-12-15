/* Compiles crypto/curve25519/asm/x25519-asm-arm.S by itself, for the architectures the crate's build script compiles it for. */
#if (defined(__arm__) || defined(_M_ARM))
#include "crypto/curve25519/asm/x25519-asm-arm.S"
#endif

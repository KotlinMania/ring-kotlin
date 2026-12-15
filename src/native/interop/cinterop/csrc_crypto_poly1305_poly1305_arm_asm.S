/* Compiles crypto/poly1305/poly1305_arm_asm.S by itself, for the architectures the crate's build script compiles it for. */
#if (defined(__arm__) || defined(_M_ARM))
#include "crypto/poly1305/poly1305_arm_asm.S"
#endif

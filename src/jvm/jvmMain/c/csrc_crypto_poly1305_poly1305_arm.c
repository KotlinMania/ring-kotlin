/* Compiles crypto/poly1305/poly1305_arm.c by itself, for the architectures the crate's build script compiles it for. */
#if (defined(__arm__) || defined(_M_ARM))
#include "crypto/poly1305/poly1305_arm.c"
#endif

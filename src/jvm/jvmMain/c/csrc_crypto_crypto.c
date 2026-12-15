/* Compiles crypto/crypto.c by itself, for the architectures the crate's build script compiles it for. */
#if (defined(__arm__) || defined(_M_ARM)) || (defined(__i386__) || defined(_M_IX86)) || (defined(__x86_64__) || defined(_M_X64))
#include "crypto/crypto.c"
#endif

/* Compiles crypto/fipsmodule/ec/p256-nistz.c by itself, for the architectures the crate's build script compiles it for. */
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__x86_64__) || defined(_M_X64))
#include "crypto/fipsmodule/ec/p256-nistz.c"
#endif

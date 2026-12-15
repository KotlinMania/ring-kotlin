/* Compiles crypto/cpu_intel.c by itself, for the architectures the crate's build script compiles it for. */
#if (defined(__i386__) || defined(_M_IX86)) || (defined(__x86_64__) || defined(_M_X64))
#include "crypto/cpu_intel.c"
#endif

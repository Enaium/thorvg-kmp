/*
 * Kotlin/Native links Linux executables against its bundled glibc 2.19 sysroot,
 * while Ubuntu 24.04 compiles ThorVG with glibc 2.38+ headers. Those headers
 * rewrite strtol/strtoul to the __isoc23_* symbols, which do not exist in the
 * older linker sysroot. Include this header before <stdlib.h> for Linux ThorVG
 * builds to keep the legacy symbols. The only difference is C23 "0b" parsing.
 *
 * glibc 2.38-2.39 called the switch __GLIBC_USE_C2X_STRTOL; 2.40 renamed it
 * to __GLIBC_USE_C23_STRTOL.
 */
#include <features.h>
#undef __GLIBC_USE_C2X_STRTOL
#define __GLIBC_USE_C2X_STRTOL 0
#undef __GLIBC_USE_C23_STRTOL
#define __GLIBC_USE_C23_STRTOL 0

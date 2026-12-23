#ifndef SYSTEM_MONITOR_ABI_H
#define SYSTEM_MONITOR_ABI_H

#include <stdint.h>

#if defined(_WIN32)
  #if defined(SYSTEM_MONITOR_NATIVE_BUILD)
    #define SM_API __declspec(dllexport)
  #else
    #define SM_API __declspec(dllimport)
  #endif
#else
  #define SM_API __attribute__((visibility("default")))
#endif

#ifdef __cplusplus
extern "C" {
#endif

#define SM_ABI_VERSION 1u
#define SM_SNAPSHOT_CPU_VALID 0x00000001u

typedef struct sm_system_snapshot {
    uint32_t struct_size;
    uint32_t abi_version;
    uint64_t total_memory_bytes;
    uint64_t available_memory_bytes;
    uint64_t uptime_ms;
    uint32_t logical_cpu_count;
    uint32_t cpu_usage_basis_points;
    uint32_t flags;
    char operating_system[24];
    char architecture[16];
    char kernel_release[64];
} sm_system_snapshot;

/* Read-only snapshot through native OS/kernel interfaces. No elevated privileges. */
SM_API int32_t sm_get_snapshot(sm_system_snapshot *output, uint32_t output_size);

#ifdef __cplusplus
}
#endif

#endif

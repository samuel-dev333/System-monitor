#include "system_monitor_abi.h"

#include <stddef.h>

int main(void) {
    sm_system_snapshot snapshot = {0};
    if (sm_get_snapshot(&snapshot, (uint32_t)sizeof(snapshot)) != 0) return 1;
    if (snapshot.abi_version != SM_ABI_VERSION) return 2;
    if (snapshot.operating_system[0] == '\0') return 3;
    if (snapshot.logical_cpu_count == 0 || snapshot.total_memory_bytes == 0) return 4;
    if (snapshot.available_memory_bytes > snapshot.total_memory_bytes) return 5;
    if ((snapshot.flags & SM_SNAPSHOT_CPU_VALID) != 0U && snapshot.cpu_usage_basis_points > 10000U) return 6;
    if (sm_get_snapshot(NULL, (uint32_t)sizeof(snapshot)) != -1) return 7;
    if (sm_get_snapshot(&snapshot, (uint32_t)sizeof(snapshot) - 1U) != -1) return 8;
    return 0;
}

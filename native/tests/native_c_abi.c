#include "system_monitor_abi.h"

int main(void) {
    sm_system_snapshot snapshot = {0};
    if (sm_get_snapshot(&snapshot, (uint32_t)sizeof(snapshot)) != 0) return 1;
    if (snapshot.abi_version != SM_ABI_VERSION) return 2;
    if (snapshot.operating_system[0] == '\0') return 3;
    if (snapshot.logical_cpu_count == 0 || snapshot.total_memory_bytes == 0) return 4;
    return 0;
}

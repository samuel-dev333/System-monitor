#include "system_info.h"
#include "system_monitor_abi.h"

namespace system_monitor {
SystemInfo get_system_info() {
    sm_system_snapshot snapshot{};
    SystemInfo info{};
    if (sm_get_snapshot(&snapshot, static_cast<std::uint32_t>(sizeof(snapshot))) != 0) {
        info.operating_system = "unknown";
        info.architecture = "unknown";
        info.kernel_release = "unknown";
        return info;
    }
    info.operating_system = snapshot.operating_system;
    info.architecture = snapshot.architecture;
    info.kernel_release = snapshot.kernel_release;
    info.total_memory_bytes = snapshot.total_memory_bytes;
    info.available_memory_bytes = snapshot.available_memory_bytes;
    info.uptime_ms = snapshot.uptime_ms;
    info.logical_cpu_count = snapshot.logical_cpu_count;
    info.cpu_usage_basis_points = snapshot.cpu_usage_basis_points;
    info.cpu_usage_valid = (snapshot.flags & SM_SNAPSHOT_CPU_VALID) != 0U;
    return info;
}
}

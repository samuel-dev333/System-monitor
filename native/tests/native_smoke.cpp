#include "system_info.h"
#include "system_monitor_abi.h"

int main() {
    sm_system_snapshot snapshot{};
    if (sm_get_snapshot(&snapshot, static_cast<std::uint32_t>(sizeof(snapshot))) != 0) return 1;
    if (snapshot.abi_version != SM_ABI_VERSION || snapshot.struct_size != sizeof(snapshot)) return 2;
    if (snapshot.operating_system[0] == '\0' || snapshot.architecture[0] == '\0') return 3;
    if (snapshot.logical_cpu_count == 0 || snapshot.total_memory_bytes == 0) return 4;
    const auto info = system_monitor::get_system_info();
    return (info.operating_system.empty() || info.architecture.empty() || info.total_memory_bytes == 0) ? 5 : 0;
}

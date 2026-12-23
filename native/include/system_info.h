#pragma once

#include <cstdint>
#include <string>

namespace system_monitor {
struct SystemInfo {
    std::string operating_system;
    std::string architecture;
    std::string kernel_release;
    std::uint64_t total_memory_bytes{};
    std::uint64_t available_memory_bytes{};
    std::uint64_t uptime_ms{};
    std::uint32_t logical_cpu_count{};
    std::uint32_t cpu_usage_basis_points{};
    bool cpu_usage_valid{};
};

// C++ facade over the stable C ABI; no managed-runtime translation layer.
SystemInfo get_system_info();
}

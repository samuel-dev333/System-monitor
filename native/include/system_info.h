#pragma once

#include <string>

namespace system_monitor {
struct SystemInfo {
    std::string operating_system;
    std::string architecture;
    std::string kernel_release;
};

// Returns basic platform metadata without elevated privileges or system changes.
SystemInfo get_system_info();
}

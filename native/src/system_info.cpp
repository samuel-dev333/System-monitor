#include "system_info.h"

#include <cstdlib>
#include <string>

#if defined(_WIN32)
#include <windows.h>
#elif defined(__APPLE__)
#include <sys/utsname.h>
#else
#include <sys/utsname.h>
#endif

namespace system_monitor {
SystemInfo get_system_info() {
    SystemInfo info{};

#if defined(_WIN32)
    info.operating_system = "Windows";
    SYSTEM_INFO system_info{};
    GetNativeSystemInfo(&system_info);
    switch (system_info.wProcessorArchitecture) {
        case PROCESSOR_ARCHITECTURE_AMD64: info.architecture = "x86_64"; break;
        case PROCESSOR_ARCHITECTURE_ARM64: info.architecture = "ARM64"; break;
        case PROCESSOR_ARCHITECTURE_INTEL: info.architecture = "x86"; break;
        default: info.architecture = "unknown"; break;
    }
    info.kernel_release = "Windows";
#else
    struct utsname data {};
    if (uname(&data) == 0) {
        info.operating_system = data.sysname;
        info.architecture = data.machine;
        info.kernel_release = data.release;
    } else {
        info.operating_system = "unknown";
        info.architecture = "unknown";
        info.kernel_release = "unknown";
    }
#endif
    return info;
}
}

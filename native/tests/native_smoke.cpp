#include "system_info.h"

int main() {
    const auto info = system_monitor::get_system_info();
    return (info.operating_system.empty() || info.architecture.empty()) ? 1 : 0;
}

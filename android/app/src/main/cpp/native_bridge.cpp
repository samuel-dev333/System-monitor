#include <jni.h>
#include "system_monitor_abi.h"

#include <cstdio>

extern "C" JNIEXPORT jstring JNICALL
Java_dev_samuel_systemmonitor_NativeBridge_getNativeSystemInfo(JNIEnv* environment, jobject) {
    sm_system_snapshot snapshot{};
    if (sm_get_snapshot(&snapshot, static_cast<uint32_t>(sizeof(snapshot))) != 0) {
        return environment->NewStringUTF("Native snapshot unavailable");
    }
    char result[512];
    const double cpu = static_cast<double>(snapshot.cpu_usage_basis_points) / 100.0;
    const unsigned long long used = snapshot.total_memory_bytes >= snapshot.available_memory_bytes
        ? snapshot.total_memory_bytes - snapshot.available_memory_bytes : 0ULL;
    std::snprintf(result, sizeof(result),
        "%s · %s · CPU %s%.2f%% · RAM %.2f/%.2f GB · %u cores · uptime %llu min · kernel %s",
        snapshot.operating_system, snapshot.architecture,
        (snapshot.flags & SM_SNAPSHOT_CPU_VALID) ? "" : "n/a ", cpu,
        static_cast<double>(used) / 1073741824.0,
        static_cast<double>(snapshot.total_memory_bytes) / 1073741824.0,
        snapshot.logical_cpu_count,
        static_cast<unsigned long long>(snapshot.uptime_ms / 60000ULL),
        snapshot.kernel_release);
    return environment->NewStringUTF(result);
}

#define _POSIX_C_SOURCE 200809L
#include "system_monitor_abi.h"

#include <stdio.h>
#include <string.h>

static void copy_text(char *destination, size_t capacity, const char *source) {
    if (capacity == 0) return;
    if (source == NULL) source = "unknown";
    size_t length = strlen(source);
    if (length >= capacity) length = capacity - 1;
    memcpy(destination, source, length);
    destination[length] = '\0';
}

#if defined(_WIN32)
#include <windows.h>

static ULONGLONG previous_total = 0;
static ULONGLONG previous_idle = 0;
static int previous_cpu_valid = 0;

int32_t sm_get_snapshot(sm_system_snapshot *output, uint32_t output_size) {
    if (output == NULL || output_size < (uint32_t)sizeof(*output)) return -1;
    memset(output, 0, sizeof(*output));
    output->struct_size = (uint32_t)sizeof(*output);
    output->abi_version = SM_ABI_VERSION;
    copy_text(output->operating_system, sizeof(output->operating_system), "Windows");

    SYSTEM_INFO system_info;
    GetNativeSystemInfo(&system_info);
    output->logical_cpu_count = system_info.dwNumberOfProcessors;
    switch (system_info.wProcessorArchitecture) {
        case PROCESSOR_ARCHITECTURE_AMD64: copy_text(output->architecture, sizeof(output->architecture), "x86_64"); break;
        case PROCESSOR_ARCHITECTURE_ARM64: copy_text(output->architecture, sizeof(output->architecture), "arm64"); break;
        case PROCESSOR_ARCHITECTURE_INTEL: copy_text(output->architecture, sizeof(output->architecture), "x86"); break;
        default: copy_text(output->architecture, sizeof(output->architecture), "unknown"); break;
    }
    copy_text(output->kernel_release, sizeof(output->kernel_release), "Windows NT kernel");
    output->uptime_ms = (uint64_t)GetTickCount64();

    MEMORYSTATUSEX memory;
    memset(&memory, 0, sizeof(memory));
    memory.dwLength = sizeof(memory);
    if (GlobalMemoryStatusEx(&memory)) {
        output->total_memory_bytes = (uint64_t)memory.ullTotalPhys;
        output->available_memory_bytes = (uint64_t)memory.ullAvailPhys;
    }

    FILETIME idle_time, kernel_time, user_time;
    if (GetSystemTimes(&idle_time, &kernel_time, &user_time)) {
        ULARGE_INTEGER idle, kernel, user;
        idle.LowPart = idle_time.dwLowDateTime; idle.HighPart = idle_time.dwHighDateTime;
        kernel.LowPart = kernel_time.dwLowDateTime; kernel.HighPart = kernel_time.dwHighDateTime;
        user.LowPart = user_time.dwLowDateTime; user.HighPart = user_time.dwHighDateTime;
        const ULONGLONG total = kernel.QuadPart + user.QuadPart;
        if (previous_cpu_valid && total > previous_total && idle.QuadPart >= previous_idle) {
            const ULONGLONG total_delta = total - previous_total;
            const ULONGLONG idle_delta = idle.QuadPart - previous_idle;
            const ULONGLONG busy_delta = total_delta > idle_delta ? total_delta - idle_delta : 0;
            output->cpu_usage_basis_points = (uint32_t)((busy_delta * 10000ULL) / total_delta);
            output->flags |= SM_SNAPSHOT_CPU_VALID;
        }
        previous_total = total;
        previous_idle = idle.QuadPart;
        previous_cpu_valid = 1;
    }
    return 0;
}

#else
#include <sys/sysinfo.h>
#include <sys/utsname.h>
#include <unistd.h>

static unsigned long long previous_cpu_total = 0;
static unsigned long long previous_cpu_idle = 0;
static int previous_cpu_valid = 0;

static void read_cpu_usage(sm_system_snapshot *output) {
    FILE *stream = fopen("/proc/stat", "r");
    if (stream == NULL) return;
    char line[512];
    unsigned long long user = 0, nice = 0, system = 0, idle = 0;
    unsigned long long iowait = 0, irq = 0, softirq = 0, steal = 0;
    if (fgets(line, sizeof(line), stream) != NULL &&
        sscanf(line, "cpu %llu %llu %llu %llu %llu %llu %llu %llu",
               &user, &nice, &system, &idle, &iowait, &irq, &softirq, &steal) >= 4) {
        const unsigned long long total = user + nice + system + idle + iowait + irq + softirq + steal;
        const unsigned long long idle_total = idle + iowait;
        if (previous_cpu_valid && total > previous_cpu_total && idle_total >= previous_cpu_idle) {
            const unsigned long long total_delta = total - previous_cpu_total;
            const unsigned long long idle_delta = idle_total - previous_cpu_idle;
            const unsigned long long busy_delta = total_delta > idle_delta ? total_delta - idle_delta : 0;
            output->cpu_usage_basis_points = (uint32_t)((busy_delta * 10000ULL) / total_delta);
            output->flags |= SM_SNAPSHOT_CPU_VALID;
        }
        previous_cpu_total = total;
        previous_cpu_idle = idle_total;
        previous_cpu_valid = 1;
    }
    fclose(stream);
}

static uint64_t read_available_memory(uint64_t fallback) {
    FILE *stream = fopen("/proc/meminfo", "r");
    if (stream == NULL) return fallback;
    char line[256];
    unsigned long long kib = 0;
    while (fgets(line, sizeof(line), stream) != NULL) {
        if (sscanf(line, "MemAvailable: %llu kB", &kib) == 1) {
            fclose(stream);
            return (uint64_t)kib * 1024ULL;
        }
    }
    fclose(stream);
    return fallback;
}

int32_t sm_get_snapshot(sm_system_snapshot *output, uint32_t output_size) {
    if (output == NULL || output_size < (uint32_t)sizeof(*output)) return -1;
    memset(output, 0, sizeof(*output));
    output->struct_size = (uint32_t)sizeof(*output);
    output->abi_version = SM_ABI_VERSION;

    struct utsname identity;
    if (uname(&identity) == 0) {
        copy_text(output->operating_system, sizeof(output->operating_system), identity.sysname);
        copy_text(output->architecture, sizeof(output->architecture), identity.machine);
        copy_text(output->kernel_release, sizeof(output->kernel_release), identity.release);
    } else {
        copy_text(output->operating_system, sizeof(output->operating_system), "unknown");
        copy_text(output->architecture, sizeof(output->architecture), "unknown");
        copy_text(output->kernel_release, sizeof(output->kernel_release), "unknown");
    }

    struct sysinfo memory;
    if (sysinfo(&memory) == 0) {
        const uint64_t unit = memory.mem_unit == 0 ? 1ULL : (uint64_t)memory.mem_unit;
        output->total_memory_bytes = (uint64_t)memory.totalram * unit;
        output->available_memory_bytes = read_available_memory((uint64_t)memory.freeram * unit);
        output->uptime_ms = (uint64_t)memory.uptime * 1000ULL;
    }
    const long cpu_count = sysconf(_SC_NPROCESSORS_ONLN);
    output->logical_cpu_count = cpu_count > 0 ? (uint32_t)cpu_count : 0U;
    read_cpu_usage(output);
    return 0;
}
#endif

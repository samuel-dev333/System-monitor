#!/bin/sh
# System Monitor: portable, read-only host summary.
# No elevated privileges or system modifications are required.

set -u

print_value() {
    label=$1
    value=$2
    printf '%-16s %s\n' "$label" "$value"
}

printf '%s\n' "SYSTEM MONITOR — SHELL REPORT"
printf '%s\n' "=============================="

print_value "OS:" "$(uname -s 2>/dev/null || printf 'unavailable')"
print_value "Kernel:" "$(uname -r 2>/dev/null || printf 'unavailable')"
print_value "Architecture:" "$(uname -m 2>/dev/null || printf 'unavailable')"

if command -v uptime >/dev/null 2>&1; then
    print_value "Uptime:" "$(uptime 2>/dev/null || printf 'unavailable')"
else
    print_value "Uptime:" "unavailable"
fi

printf '\n%s\n' "Storage:"
if command -v df >/dev/null 2>&1; then
    df -h . 2>/dev/null || printf '%s\n' "Storage information unavailable."
else
    printf '%s\n' "df utility unavailable."
fi

printf '\n%s\n' "Memory:"
if [ -r /proc/meminfo ]; then
    # Display only a small, non-sensitive subset of Linux memory counters.
    awk '/^(MemTotal|MemAvailable|SwapTotal|SwapFree):/ { print }' /proc/meminfo
elif command -v vm_stat >/dev/null 2>&1; then
    vm_stat 2>/dev/null || printf '%s\n' "Memory information unavailable."
elif command -v free >/dev/null 2>&1; then
    free -h 2>/dev/null || printf '%s\n' "Memory information unavailable."
else
    printf '%s\n' "Memory counters unavailable on this system."
fi

printf '\n%s\n' "Report completed. No system settings were changed."

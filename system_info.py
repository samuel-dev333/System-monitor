import json
import os
import platform
import subprocess
import time

import psutil


_cpu_previous = None


def read_cpu():
    global _cpu_previous

    try:
        with open("/proc/stat", "r") as file:
            line = file.readline()

        values = [int(value) for value in line.split()[1:]]
        if len(values) < 4:
            return None

        idle = values[3] + (values[4] if len(values) > 4 else 0)
        total = sum(values)

        current = (idle, total)

        if _cpu_previous is None:
            _cpu_previous = current
            return None

        previous_idle, previous_total = _cpu_previous
        _cpu_previous = current

        total_delta = total - previous_total
        idle_delta = idle - previous_idle

        if total_delta <= 0:
            return None

        return round(
            100 * (1 - idle_delta / total_delta), 1
        )

    except (OSError, ValueError, IndexError):
        return None


def get_battery():
    try:
        result = subprocess.run(
            ["termux-battery-status"],
            capture_output=True,
            text=True,
            timeout=3
        )

        if result.returncode == 0:
            data = json.loads(result.stdout)

            return {
                "percentage": data.get("percentage"),
                "status": data.get("status"),
                "health": data.get("health"),
                "plugged": data.get("plugged")
            }

    except Exception:
        pass

    return None


def get_process_info():
    try:
        processes = []

        for process in psutil.process_iter(
            ["pid", "name", "username"]
        ):
            try:
                item = process.info
                processes.append({
                    "pid": item.get("pid"),
                    "name": item.get("name") or "Desconhecido",
                    "user": item.get("username")
                })
            except (psutil.AccessDenied, psutil.NoSuchProcess):
                continue

        return {
            "available": True,
            "count": len(processes),
            "items": processes[:20]
        }

    except Exception:
        return {
            "available": False,
            "count": None,
            "items": []
        }


def get_system_info():
    try:
        memory = psutil.virtual_memory()
    except Exception:
        memory = None

    try:
        disk = psutil.disk_usage("/")
    except Exception:
        disk = None

    try:
        battery = get_battery()
    except Exception:
        battery = None

    try:
        release = platform.release()
    except Exception:
        release = None

    return {
        "system": platform.system(),
        "release": release,
        "architecture": platform.machine(),
        "cpu": read_cpu(),
        "cores": psutil.cpu_count(),
        "ram_total": round(memory.total / 1024**3, 2)
            if memory else None,
        "ram_used": round(memory.used / 1024**3, 2)
            if memory else None,
        "ram_percent": memory.percent if memory else None,
        "disk_percent": disk.percent if disk else None,
        "battery": battery,
        "processes": get_process_info()
    }


if __name__ == "__main__":
    while True:
        os.system("clear")
        print("SAMUEL SYSTEM MONITOR 0.3.0")
        print("=" * 40)
        print(json.dumps(
            get_system_info(),
            indent=2,
            ensure_ascii=False
        ))
        time.sleep(2)

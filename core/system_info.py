"""Cross-platform system metrics used by the local dashboard."""
import json
import platform
import subprocess
import psutil

_cpu_previous = None

def read_cpu():
    global _cpu_previous
    try:
        if platform.system() == "Linux":
            with open("/proc/stat", "r", encoding="utf-8") as stream:
                values = [int(value) for value in stream.readline().split()[1:]]
            if len(values) < 4: return None
            idle = values[3] + (values[4] if len(values) > 4 else 0)
            total = sum(values)
            current = (idle, total)
            if _cpu_previous is None:
                _cpu_previous = current
                return psutil.cpu_percent(interval=0.15)
            old_idle, old_total = _cpu_previous
            _cpu_previous = current
            delta = total - old_total
            return round(100 * (1 - (idle - old_idle) / delta), 1) if delta > 0 else None
        return psutil.cpu_percent(interval=0.15)
    except (OSError, ValueError, IndexError): return None

def get_battery():
    try:
        battery = psutil.sensors_battery()
        if battery is not None:
            return {"percentage": round(battery.percent, 1),
                    "status": "charging" if battery.power_plugged else "discharging",
                    "health": None, "plugged": battery.power_plugged}
    except (AttributeError, OSError): pass
    try:
        result = subprocess.run(["termux-battery-status"], capture_output=True, text=True, timeout=3, check=False)
        if result.returncode == 0:
            data = json.loads(result.stdout)
            return {key: data.get(key) for key in ("percentage", "status", "health", "plugged")}
    except (OSError, subprocess.SubprocessError, json.JSONDecodeError): pass
    return None

def get_process_info():
    processes = []
    try:
        for process in psutil.process_iter(["pid", "name", "username"]):
            try:
                item = process.info
                processes.append({"pid": item.get("pid"), "name": item.get("name") or "Desconhecido",
                                  "user": item.get("username")})
            except (psutil.AccessDenied, psutil.NoSuchProcess): continue
        return {"available": True, "count": len(processes), "items": processes[:20]}
    except Exception: return {"available": False, "count": None, "items": []}

def get_system_info():
    try: memory = psutil.virtual_memory()
    except Exception: memory = None
    try: disk = psutil.disk_usage("/")
    except Exception: disk = None
    return {
        "system": platform.system(), "release": platform.release(), "architecture": platform.machine(),
        "cpu": read_cpu(), "cores": psutil.cpu_count(),
        "ram_total": round(memory.total / 1024**3, 2) if memory else None,
        "ram_used": round(memory.used / 1024**3, 2) if memory else None,
        "ram_percent": memory.percent if memory else None,
        "disk_percent": disk.percent if disk else None, "battery": get_battery(),
        "processes": get_process_info()
    }

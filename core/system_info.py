"""Cross-platform system metrics used by the local dashboard."""
import json
import platform
import subprocess
from pathlib import Path

import psutil

_cpu_previous = None


def read_cpu():
    try:
        return psutil.cpu_percent(interval=0.15)
    except (OSError, RuntimeError):
        return None


def read_cpu_per_core():
    try:
        values = psutil.cpu_percent(interval=0.15, percpu=True)
        return [round(value, 1) for value in values]
    except (OSError, RuntimeError):
        return []


def get_gpu_info():
    """Return adapter identity and memory only where the OS exposes it safely."""
    system = platform.system()
    adapters = []
    if system == "Linux":
        for device in sorted(Path("/sys/class/drm").glob("card[0-9]*/device")):
            try:
                vendor = (device / "vendor").read_text().strip()
                product = (device / "device").read_text().strip()
                item = {"name": f"GPU PCI {vendor}:{product}", "memory_total_mb": None,
                        "memory_used_mb": None, "source": "sysfs"}
                total = device / "mem_info_vram_total"
                used = device / "mem_info_vram_used"
                if total.exists():
                    item["memory_total_mb"] = round(int(total.read_text()) / 1048576, 1)
                if used.exists():
                    item["memory_used_mb"] = round(int(used.read_text()) / 1048576, 1)
                adapters.append(item)
            except (OSError, ValueError):
                continue
    elif system == "Windows":
        try:
            import wmi
            for controller in wmi.WMI().Win32_VideoController():
                try:
                    memory = int(controller.AdapterRAM or 0)
                except (TypeError, ValueError, OverflowError):
                    memory = 0
                adapters.append({
                    "name": controller.Name or "GPU desconhecida",
                    "memory_total_mb": round(memory / 1048576, 1) if memory > 0 else None,
                    "memory_used_mb": None,
                    "source": "WMI"
                })
        except (ImportError, OSError, Exception):
            pass
    return {"available": bool(adapters), "adapters": adapters}


def get_battery():
    try:
        battery = psutil.sensors_battery()
        if battery is not None:
            return {"percentage": round(battery.percent, 1),
                    "status": "charging" if battery.power_plugged else "discharging",
                    "health": None, "plugged": battery.power_plugged}
    except (AttributeError, OSError):
        pass
    try:
        result = subprocess.run(["termux-battery-status"], capture_output=True, text=True, timeout=3, check=False)
        if result.returncode == 0:
            data = json.loads(result.stdout)
            return {key: data.get(key) for key in ("percentage", "status", "health", "plugged")}
    except (OSError, subprocess.SubprocessError, json.JSONDecodeError):
        pass
    return None


def get_process_info():
    processes = []
    try:
        for process in psutil.process_iter(["pid", "name", "username"]):
            try:
                item = process.info
                processes.append({"pid": item.get("pid"), "name": item.get("name") or "Desconhecido",
                                  "user": item.get("username")})
            except (psutil.AccessDenied, psutil.NoSuchProcess):
                continue
        return {"available": True, "count": len(processes), "items": processes[:20]}
    except Exception:
        return {"available": False, "count": None, "items": []}


def get_system_info():
    try:
        memory = psutil.virtual_memory()
    except Exception:
        memory = None
    try:
        disk = psutil.disk_usage("/")
    except Exception:
        disk = None
    return {
        "system": platform.system(), "release": platform.release(), "architecture": platform.machine(),
        "cpu": read_cpu(), "cpu_per_core": read_cpu_per_core(), "cores": psutil.cpu_count(),
        "ram_total": round(memory.total / 1024**3, 2) if memory else None,
        "ram_used": round(memory.used / 1024**3, 2) if memory else None,
        "ram_available": round(memory.available / 1024**3, 2) if memory else None,
        "ram_percent": memory.percent if memory else None,
        "disk_percent": disk.percent if disk else None, "battery": get_battery(),
        "gpu": get_gpu_info(), "processes": get_process_info()
    }

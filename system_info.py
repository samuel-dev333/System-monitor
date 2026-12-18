"""Compatibility imports for existing scripts."""
from core.system_info import get_battery, get_process_info, get_system_info, read_cpu
__all__ = ["get_battery", "get_process_info", "get_system_info", "read_cpu"]
if __name__ == "__main__":
    import json, time
    while True:
        print(json.dumps(get_system_info(), indent=2, ensure_ascii=False))
        time.sleep(2)

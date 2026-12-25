"""Safe, bounded adapter for optional Lua 5.4 metric presentation extensions."""
from __future__ import annotations

import math
import shutil
import subprocess
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
EXTENSION = ROOT / "extensions" / "lua" / "system_monitor.lua"
HOST = ROOT / "scripts" / "lua" / "host.lua"


def render_system_summary(
    cpu_percent: float | None,
    memory_used_mb: int,
    memory_total_mb: int,
    interpreter: str | None = None,
) -> str:
    """Run the bundled Lua formatter with validated numeric arguments only."""
    if memory_used_mb < 0 or memory_total_mb < 0 or memory_used_mb > memory_total_mb:
        raise ValueError("memory values must satisfy 0 <= used <= total")
    if cpu_percent is not None and (
        not math.isfinite(cpu_percent) or cpu_percent < 0 or cpu_percent > 100
    ):
        raise ValueError("CPU percentage must be between 0 and 100")

    executable = interpreter or shutil.which("lua5.4") or shutil.which("lua")
    if not executable:
        raise RuntimeError("Lua 5.4 is not installed; optional Lua extensions are unavailable")

    cpu_arg = "na" if cpu_percent is None else str(float(cpu_percent))
    command = [
        executable,
        str(HOST),
        str(EXTENSION),
        cpu_arg,
        str(int(memory_used_mb)),
        str(int(memory_total_mb)),
    ]
    result = subprocess.run(
        command,
        cwd=ROOT,
        check=False,
        capture_output=True,
        text=True,
        timeout=2,
    )
    if result.returncode != 0:
        raise RuntimeError(f"Lua extension failed: {result.stderr.strip()[:500]}")
    output = result.stdout.strip()
    if not output:
        raise RuntimeError("Lua extension returned an empty summary")
    return output

"""Native Qt desktop entry point for Samuel System Monitor."""
from __future__ import annotations

import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
if str(ROOT) not in sys.path:
    sys.path.insert(0, str(ROOT))

from PySide6.QtWidgets import QApplication
from desktop.window import SystemMonitorWindow


def main() -> int:
    app = QApplication(sys.argv)
    app.setApplicationName("Samuel System Monitor")
    app.setOrganizationName("Samuel-Dev333")
    window = SystemMonitorWindow()
    window.show()
    return app.exec()


if __name__ == "__main__":
    raise SystemExit(main())

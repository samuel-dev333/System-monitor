"""Native PySide6 system-monitor window; no browser or HTTP server."""
from __future__ import annotations

from PySide6.QtCore import QTimer
from PySide6.QtWidgets import QGridLayout, QLabel, QMainWindow, QPushButton, QVBoxLayout, QWidget

from core.system_info import get_system_info


class SystemMonitorWindow(QMainWindow):
    def __init__(self, refresh_interval_ms: int = 1500) -> None:
        super().__init__()
        self.setWindowTitle("Samuel System Monitor")
        self.setMinimumSize(420, 300)

        root = QWidget(self)
        layout = QVBoxLayout(root)
        self.summary = QLabel("Coletando informações do sistema…")
        self.summary.setWordWrap(True)
        layout.addWidget(self.summary)

        self.metrics: dict[str, QLabel] = {}
        grid = QGridLayout()
        for row, (key, title) in enumerate((
            ("cpu", "CPU"), ("ram", "Memória RAM"),
            ("disk", "Armazenamento"), ("battery", "Bateria"),
        )):
            grid.addWidget(QLabel(title), row, 0)
            value = QLabel("Indisponível")
            value.setObjectName(f"metric_{key}")
            grid.addWidget(value, row, 1)
            self.metrics[key] = value
        layout.addLayout(grid)

        refresh = QPushButton("Atualizar agora")
        refresh.clicked.connect(self.refresh_metrics)
        layout.addWidget(refresh)
        self.setCentralWidget(root)

        self.timer = QTimer(self)
        self.timer.setInterval(max(500, refresh_interval_ms))
        self.timer.timeout.connect(self.refresh_metrics)
        self.refresh_metrics()
        self.timer.start()

    def refresh_metrics(self) -> None:
        data = get_system_info()
        self.summary.setText(
            f"{data.get('system', 'Sistema')} {data.get('release', '')} · "
            f"{data.get('architecture', 'Arquitetura desconhecida')} · "
            f"{data.get('cores') or '—'} núcleos"
        )
        cpu = data.get("cpu")
        self.metrics["cpu"].setText(f"{cpu:.1f}%" if isinstance(cpu, (int, float)) else "Indisponível")
        ram_percent = data.get("ram_percent")
        ram_used, ram_total = data.get("ram_used"), data.get("ram_total")
        self.metrics["ram"].setText(
            f"{ram_used:.2f} / {ram_total:.2f} GB ({ram_percent:.1f}%)"
            if all(isinstance(v, (int, float)) for v in (ram_used, ram_total, ram_percent))
            else "Indisponível"
        )
        disk = data.get("disk_percent")
        self.metrics["disk"].setText(f"{disk:.1f}% usado" if isinstance(disk, (int, float)) else "Indisponível")
        battery = data.get("battery")
        percentage = battery.get("percentage") if isinstance(battery, dict) else None
        self.metrics["battery"].setText(f"{percentage}%" if isinstance(percentage, (int, float)) else "Não disponível neste dispositivo")

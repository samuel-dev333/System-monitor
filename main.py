import json
import sys
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import urlparse

from core.system_info import get_system_info

ROOT = Path(getattr(sys, "_MEIPASS", Path(__file__).resolve().parent))


class MonitorHandler(BaseHTTPRequestHandler):
    def send_content(self, content, content_type, status=200):
        self.send_response(status)
        self.send_header("Content-Type", content_type)
        self.send_header("Cache-Control", "no-store")
        self.send_header("X-Content-Type-Options", "nosniff")
        self.end_headers()
        self.wfile.write(content)

    def do_GET(self):
        path = urlparse(self.path).path
        if path == "/api/system":
            try:
                self.send_content(json.dumps(get_system_info()).encode("utf-8"),
                                  "application/json; charset=utf-8")
            except Exception:
                self.send_content(b'{"error":"Falha ao obter dados do sistema"}',
                                  "application/json; charset=utf-8", 500)
            return
        routes = {"/": ("index.html", "text/html; charset=utf-8"),
                  "/style.css": ("style.css", "text/css; charset=utf-8"),
                  "/app.js": ("app.js", "application/javascript; charset=utf-8")}
        route = routes.get(path)
        if route is None:
            self.send_error(404)
            return
        try:
            filename, content_type = route
            self.send_content((ROOT / filename).read_bytes(), content_type)
        except OSError:
            self.send_error(404)

    def log_message(self, format, *args):
        print("[HTTP]", format % args)


if __name__ == "__main__":
    server = ThreadingHTTPServer(("127.0.0.1", 8765), MonitorHandler)
    print("System Monitor v0.5.5 — http://127.0.0.1:8765")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        print("\nEncerrando servidor...")
    finally:
        server.server_close()

import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from core.system_info import get_system_info

ROOT = Path(__file__).parent
WEB = ROOT / "frontend"

class MonitorHandler(BaseHTTPRequestHandler):

    def send_content(self, content, content_type):
        self.send_response(200)
        self.send_header("Content-Type", content_type)
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(content)

    def do_GET(self):
        if self.path == "/api/system":
            try:
                data = get_system_info()
                content = json.dumps(data).encode()
                self.send_content(content, "application/json")
            except Exception as error:
                self.send_error(500, str(error))
            return

        routes = {
            "/": ("index.html", "text/html; charset=utf-8"),
            "/style.css": ("css/style.css", "text/css"),
            "/app.js": ("js/app.js", "application/javascript")
        }

        route = routes.get(self.path)

        if not route:
            self.send_error(404)
            return

        filename, content_type = route

        try:
            content = (WEB / filename).read_bytes()
            self.send_content(content, content_type)
        except OSError:
            self.send_error(404)

    def log_message(self, format, *args):
        print("[HTTP]", format % args)

if __name__ == "__main__":
    server = ThreadingHTTPServer(
        ("127.0.0.1", 8765),
        MonitorHandler
    )

    print("SAMUEL SYSTEM MONITOR 0.2.0")
    print("http://127.0.0.1:8765")
    print("Servidor local iniciado.")

    try:
        server.serve_forever()
    except KeyboardInterrupt:
        print("\nEncerrando servidor...")
        server.server_close()

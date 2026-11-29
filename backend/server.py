"""Loopback-only Gemini adapter. Connect an Android device with adb reverse."""
import json
import os
from http.server import BaseHTTPRequestHandler, HTTPServer
from urllib.error import URLError
from urllib.request import Request, urlopen

ATTITUDES = ("Non-judging", "Patience", "Acceptance", "Beginner's mind", "Trust",
             "Non-striving", "Letting go", "Gratitude", "Generosity")
LANGUAGES = {"en": "English", "pt": "Portuguese", "es": "Spanish"}
MODEL = "gemini-3.5-flash"


def reflect(payload, key, transport=urlopen):
    if not isinstance(payload, dict):
        return 400, {}
    number, language = payload.get("id"), payload.get("language")
    if type(number) is not int or not 1 <= number <= 9 or not isinstance(language, str) or language not in LANGUAGES:
        return 400, {}
    if not key:
        return 503, {}
    prompt = (f"Write a gentle mindfulness reflection about {ATTITUDES[number - 1]} "
              f"in {LANGUAGES[language]}. At most two short sentences in plain text. "
              "Offer a concrete observation without medical advice.")
    body = {"contents": [{"parts": [{"text": prompt}]}]}
    request = Request(f"https://generativelanguage.googleapis.com/v1beta/models/{MODEL}:generateContent",
                      data=json.dumps(body).encode(), headers={"Content-Type": "application/json", "x-goog-api-key": key})
    try:
        with transport(request, timeout=60) as response:
            parts = json.load(response)["candidates"][0]["content"]["parts"]
            text = " ".join(p["text"].strip() for p in parts if not p.get("thought") and p.get("text")).strip()
            if not text:
                return 502, {}
            return 200, {"text": text}
    except (URLError, OSError, KeyError, ValueError, IndexError, TypeError):
        return 502, {}


class Handler(BaseHTTPRequestHandler):
    def do_POST(self):
        if self.path != "/reflection":
            self.send_error(404)
            return
        # An Android native client sends no Origin. Reject browser requests.
        if self.headers.get("Origin") or self.headers.get_content_type() != "application/json":
            self.send_error(403)
            return
        try:
            length = int(self.headers.get("Content-Length", "0"))
            if not 0 < length <= 256:
                raise ValueError()
            status, data = reflect(json.loads(self.rfile.read(length)), os.getenv("MINDFULDAYS_GEMINI_KEY"))
        except (ValueError, UnicodeError):
            status, data = 400, {}
        body = json.dumps(data).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def log_message(self, fmt, *args):
        pass


if __name__ == "__main__":
    HTTPServer(("127.0.0.1", 8787), Handler).serve_forever()

"""Secure local client for the JARVIS Android Control Bridge.

Keep the pairing token private. The bridge listens only on Android loopback.
This module does not change the existing Groq or Edge TTS implementation.
"""
from __future__ import annotations

import json
import os
import urllib.request
import urllib.error


class JarvisBridge:
    def __init__(self, token: str | None = None, host: str = "127.0.0.1", port: int = 8765):
        self.token = token or os.environ.get("JARVIS_BRIDGE_TOKEN", "")
        if not self.token:
            raise ValueError("Set JARVIS_BRIDGE_TOKEN to the pairing token shown in the Android app.")
        if host != "127.0.0.1":
            raise ValueError("For safety, JARVIS bridge client only supports 127.0.0.1.")
        self.url = f"http://{host}:{port}/command"

    def command(self, action: str, **params):
        payload = json.dumps({"action": action, **params}).encode("utf-8")
        request = urllib.request.Request(
            self.url,
            data=payload,
            headers={
                "Content-Type": "application/json",
                "Authorization": f"Bearer {self.token}",
            },
            method="POST",
        )
        try:
            with urllib.request.urlopen(request, timeout=6) as response:
                return json.loads(response.read().decode("utf-8"))
        except urllib.error.HTTPError as exc:
            detail = exc.read().decode("utf-8", errors="replace")
            raise RuntimeError(f"JARVIS bridge HTTP {exc.code}: {detail}") from exc
        except OSError as exc:
            raise RuntimeError("JARVIS bridge is not running. Open the companion app and start the local bridge.") from exc

    def status(self):
        return self.command("status")

    def back(self):
        return self.command("back")

    def home(self):
        return self.command("home")

    def tap(self, x: int, y: int):
        return self.command("tap", x=x, y=y)

    def swipe(self, x1: int, y1: int, x2: int, y2: int):
        return self.command("swipe", x1=x1, y1=y1, x2=x2, y2=y2)

    def click_text(self, text: str):
        return self.command("click_text", text=text)

    def type_text(self, text: str):
        return self.command("type_text", text=text)

    def launch_app(self, package: str):
        return self.command("launch_app", **{"package": package})


if __name__ == "__main__":
    bridge = JarvisBridge()
    print(json.dumps(bridge.status(), ensure_ascii=False, indent=2))

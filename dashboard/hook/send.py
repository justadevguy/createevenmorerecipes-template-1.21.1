#!/usr/bin/env python3
"""Claude Code hook: send one small, redacted event to the agent dashboard.

Reads the hook JSON on stdin. Always exits 0 and prints nothing, so it can never block or steer a session.

Config, first match wins: env AGENT_DASHBOARD_URL / AGENT_DASHBOARD_TOKEN, then config.json next to this file
({"url": ..., "token": ...}). Without a URL it does nothing. A cloud network secret can supply the token instead:
the agent proxy then adds the Authorization header itself.

--cloud-only  exit unless in a cloud session (used by the repo hooks, so a local run is not reported twice)

Privacy: only the fields built in event_from() leave the machine. No prompts, file contents, commands or output.
"""
import json
import os
import re
import sys
import time
import urllib.parse
import urllib.request

LIMIT = 120

REDACT = [
    re.compile(r"-----BEGIN[^-]*KEY-----.*", re.S),
    re.compile(r"\b(?:sk|pk|rk)-[A-Za-z0-9_\-]{12,}"),
    re.compile(r"\b(?:gh[pousr]|github_pat|xox[abprs]|glpat|npm|pypi)[_-][A-Za-z0-9_\-]{12,}"),
    re.compile(r"\bAKIA[0-9A-Z]{16}\b"),
    re.compile(r"\beyJ[A-Za-z0-9_\-]{8,}\.[A-Za-z0-9_\-.]{8,}"),
    re.compile(r"(?i)\bbearer\s+\S+"),
    re.compile(r"(?i)\b[\w\-]*(?:token|secret|passw(?:or)?d|api[_\-]?key|authorization|credential)[\w\-]*\s*[=:]\s*\S+"),
    re.compile(r"(?i)\b[a-z][a-z0-9+.\-]*://[^\s/@]+@\S+"),
    re.compile(r"[\w.+\-]+@[\w\-]+\.[\w.\-]+"),
    re.compile(r"\b(?=[A-Za-z0-9+_\-]*\d)(?=[A-Za-z0-9+_\-]*[A-Za-z])[A-Za-z0-9+_\-]{32,}={0,2}"),
]


def redact(text, limit=LIMIT):
    if not isinstance(text, str):
        return ""
    text = " ".join(text[:2000].split())
    for pattern in REDACT:
        text = pattern.sub("[redacted]", text)
    return text if len(text) <= limit else text[: limit - 1] + "…"


def short_path(path, cwd):
    """Path inside the project, else only the file name."""
    if not isinstance(path, str) or not path:
        return ""
    path = path.replace("\\", "/")
    for root in (os.environ.get("CLAUDE_PROJECT_DIR"), cwd):
        root = (root or "").replace("\\", "/").rstrip("/")
        if root and path.startswith(root + "/"):
            return path[len(root) + 1:]
    return path.rsplit("/", 1)[-1]


def summarize(tool, args, cwd):
    """A short description of a tool call built from safe fields only."""
    if not isinstance(args, dict):
        return ""
    if tool in ("Read", "Edit", "Write", "NotebookEdit"):
        return redact(short_path(args.get("file_path") or args.get("notebook_path"), cwd))
    if tool in ("Bash", "PowerShell"):
        if args.get("description"):
            return redact(args["description"])
        # No description: the program name only, never the arguments.
        words = [w for w in str(args.get("command", "")).split() if "=" not in w]
        return redact(words[0].rsplit("/", 1)[-1], 40) if words else ""
    if tool in ("Agent", "Task"):
        return redact(args.get("description"))
    if tool == "Skill":
        return redact(args.get("skill"), 60)
    if tool == "WebFetch":
        return redact(urllib.parse.urlsplit(str(args.get("url", ""))).hostname or "", 80)
    return ""


def session_link():
    sid = os.environ.get("CLAUDE_CODE_REMOTE_SESSION_ID") or os.environ.get("CLAUDE_CODE_BRIDGE_SESSION_ID")
    if not sid or not re.fullmatch(r"(cse|session)_[A-Za-z0-9]+", sid):
        return ""
    return "https://claude.ai/code/" + re.sub(r"^cse_", "session_", sid)


def event_from(data):
    name = data.get("hook_event_name")
    if not name or not data.get("session_id"):
        return None
    cwd = data.get("cwd") or ""
    root = (os.environ.get("CLAUDE_PROJECT_DIR") or cwd).replace("\\", "/").rstrip("/")
    event = {
        "event": name,
        "session": str(data["session_id"]),
        "ts": time.time(),
        "host": "cloud" if os.environ.get("CLAUDE_CODE_REMOTE") == "true" else "local",
        "repo": redact(root.rsplit("/", 1)[-1], 80),
        "link": session_link(),
    }
    for key in ("agent_id", "agent_type", "tool_name", "tool_use_id", "notification_type", "source", "reason"):
        if isinstance(data.get(key), str):
            event[key] = data[key][:100]
    if data.get("session_title"):
        event["title"] = redact(data["session_title"], 80)
    if data.get("tool_name"):
        event["summary"] = summarize(data["tool_name"], data.get("tool_input"), cwd)
    if name == "StopFailure":
        event["error"] = redact(data.get("error"), 60)
    if name == "Stop":
        tasks = data.get("background_tasks")
        event["background"] = len(tasks) if isinstance(tasks, list) else 0
    return event


def config():
    url = os.environ.get("AGENT_DASHBOARD_URL")
    token = os.environ.get("AGENT_DASHBOARD_TOKEN")
    try:
        with open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "config.json"), encoding="utf-8") as f:
            saved = json.load(f)
        url, token = url or saved.get("url"), token or saved.get("token")
    except (OSError, ValueError):
        pass
    return url, token


class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *args):
        return None  # never carry the token to another address


def main():
    if "--cloud-only" in sys.argv and os.environ.get("CLAUDE_CODE_REMOTE") != "true":
        return
    url, token = config()
    if not url:
        return
    parts = urllib.parse.urlsplit(url)
    if parts.scheme != "https" and parts.hostname not in ("localhost", "127.0.0.1"):
        return
    event = event_from(json.loads(sys.stdin.buffer.read().decode("utf-8", "replace")))
    if not event:
        return
    headers = {"Content-Type": "application/json", "User-Agent": "agent-dashboard-hook"}
    if token:
        headers["Authorization"] = "Bearer " + token
    request = urllib.request.Request(url.rstrip("/") + "/ingest", json.dumps(event).encode(), headers)
    handlers = [NoRedirect()]
    if parts.hostname in ("localhost", "127.0.0.1"):
        handlers.append(urllib.request.ProxyHandler({}))
    urllib.request.build_opener(*handlers).open(request, timeout=1 if event["event"] == "SessionEnd" else 4).close()


if __name__ == "__main__":
    try:
        main()
    except BaseException:  # a dashboard problem must never reach the session
        pass
    sys.exit(0)

#!/usr/bin/env python3
"""Replay test: fake hook input goes through the real sender to a collector, then the stored state is checked.

  python3 dashboard/test/replay.py            starts `wrangler dev` itself (needs Node 22+; npx downloads wrangler once)
  python3 dashboard/test/replay.py --keep     afterwards leave the collector running to look at the page
"""
import argparse
import json
import os
import shutil
import socket
import subprocess
import sys
import tempfile
import time
import urllib.error
import urllib.request

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
SEND = os.path.join(ROOT, "hook", "send.py")
INGEST, VIEW = "local-ingest", "local-view"
SECRETS = ["hunter2-password", "ghp_abcdefghijklmnop123456", "someone@example.com", "PRIVATE PROMPT", "FILE BODY"]
OPENER = urllib.request.build_opener(urllib.request.ProxyHandler({}))

failures = []


def check(what, ok):
    print(("ok    " if ok else "FAIL  ") + what)
    if not ok:
        failures.append(what)


def free_port():
    with socket.socket() as s:
        s.bind(("127.0.0.1", 0))
        return s.getsockname()[1]


def status(url, token=None, body=None):
    headers = {"Authorization": "Bearer " + token} if token else {}
    try:
        with OPENER.open(urllib.request.Request(url, body, headers), timeout=10) as r:
            return r.status, r.read()
    except urllib.error.HTTPError as e:
        return e.code, b""


def send(url, event, session="demo-1", cloud=True, **fields):
    data = {"hook_event_name": event, "session_id": session, "cwd": "/home/user/demo-repo", **fields}
    env = {k: v for k, v in os.environ.items() if not k.startswith(("CLAUDE", "AGENT_DASHBOARD"))}
    env.update(AGENT_DASHBOARD_URL=url, AGENT_DASHBOARD_TOKEN=INGEST)
    if cloud:
        env.update(CLAUDE_CODE_REMOTE="true", CLAUDE_CODE_REMOTE_SESSION_ID="cse_demo123")
    done = subprocess.run([sys.executable, SEND], input=json.dumps(data).encode(), env=env, capture_output=True, timeout=20)
    assert done.returncode == 0 and not done.stdout and not done.stderr, done


def state(url):
    raw = status(url + "/api/state", VIEW)[1]
    return raw.decode(), {s["id"]: s for s in json.loads(raw)["sessions"]}


def replay(url):
    bash = {"command": "curl -u admin:hunter2-password https://x", "description": "Push with token=ghp_abcdefghijklmnop123456"}
    send(url, "SessionStart", source="startup", session_title="Demo for someone@example.com")
    send(url, "UserPromptSubmit", prompt="PRIVATE PROMPT")
    send(url, "PreToolUse", tool_name="Agent", tool_use_id="t1", tool_input={"description": "Read the docs", "prompt": "PRIVATE PROMPT"})
    send(url, "SubagentStart", agent_id="a1", agent_type="general-purpose")
    send(url, "PreToolUse", agent_id="a1", agent_type="general-purpose", tool_name="Write", tool_use_id="t2",
         tool_input={"file_path": "/home/user/demo-repo/src/a.txt", "content": "FILE BODY"})
    send(url, "PreToolUse", tool_name="Bash", tool_use_id="t3", tool_input=bash)

    text, sessions = state(url)
    s = sessions["demo-1"]
    main, sub = s["agents"]["main"], s["agents"].get("a1", {})
    check("tree: main and subagent", sub.get("type") == "general-purpose" and main["status"] == "tool")
    check("subagent has its task description", sub.get("description") == "Read the docs")
    check("doing now: project-relative file path", sub.get("tools", {}).get("t2", {}).get("summary") == "src/a.txt")
    check("doing now: Bash description", main["tools"]["t3"]["summary"].startswith("Push with"))
    check("claude.ai link", s.get("link") == "https://claude.ai/code/session_demo123")
    check("no secret, prompt or content stored", not any(x in text for x in SECRETS))

    send(url, "PermissionRequest", tool_name="Bash", tool_input=bash)
    check("waiting for you", state(url)[1]["demo-1"]["agents"]["main"]["status"] == "waiting")
    send(url, "PostToolUse", tool_name="Bash", tool_use_id="t3", tool_input=bash)
    send(url, "PostToolUse", tool_name="Agent", tool_use_id="t1", tool_input={})
    check("thinking after its tools", state(url)[1]["demo-1"]["agents"]["main"]["status"] == "thinking")
    send(url, "SubagentStop", agent_id="a1", agent_type="general-purpose", last_assistant_message="FILE BODY")
    send(url, "SubagentStop", agent_id="internal", agent_type="")
    send(url, "PostToolUse", tool_name="Read", tool_use_id="late", tool_input={})
    send(url, "PreToolUse", tool_name="Read", tool_use_id="late", tool_input={"file_path": "/etc/x/passwd"})
    send(url, "Stop", background_tasks=[])
    text, sessions = state(url)
    agents = sessions["demo-1"]["agents"]
    check("subagent done, unknown internal agent ignored", agents["a1"]["status"] == "done" and "internal" not in agents)
    check("out-of-order tool not left open; idle after Stop", agents["main"]["status"] == "idle" and not agents["main"]["tools"])
    check("final report not sent", "FILE BODY" not in text)

    send(url, "SessionStart", session="demo-2", cloud=False, source="startup")
    send(url, "PreToolUse", session="demo-2", cloud=False, tool_name="Bash", tool_use_id="x", tool_input={"command": "A=1 ./gradlew build"})
    second = state(url)[1]["demo-2"]
    check("local session: program name only", second["host"] == "local" and second["agents"]["main"]["tools"]["x"]["summary"] == "gradlew")
    send(url, "SessionEnd", session="demo-2", cloud=False, reason="other")
    check("session ended", state(url)[1]["demo-2"]["ended"])

    check("no token: state refused", status(url + "/api/state")[0] == 401)
    check("ingest token cannot read", status(url + "/api/state", INGEST)[0] == 401)
    check("view token cannot write", status(url + "/ingest", VIEW, b"{}")[0] == 401)
    check("bad event refused", status(url + "/ingest", INGEST, b"[1]")[0] == 400)
    check("oversized event refused", status(url + "/ingest", INGEST, b"x" * 9000)[0] == 413)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--keep", action="store_true")
    parser.add_argument("--port", type=int)
    args = parser.parse_args()
    npx = shutil.which("npx")
    if not npx:
        sys.exit("npx (Node.js) is needed")
    port = args.port or free_port()
    url = f"http://127.0.0.1:{port}"
    with tempfile.TemporaryDirectory() as work:
        log_path = os.path.join(work, "wrangler.log")
        command = [npx, "--yes", "wrangler@4", "dev", "--ip", "127.0.0.1", "--port", str(port), "--persist-to", work,
                   "--var", f"INGEST_TOKEN:{INGEST}", "--var", f"VIEW_TOKEN:{VIEW}"]
        with open(log_path, "w") as log:
            server = subprocess.Popen(command, cwd=os.path.join(ROOT, "collector"), stdout=log, stderr=log,
                                      stdin=subprocess.DEVNULL, start_new_session=True)
        try:
            for _ in range(180):
                try:
                    status(url + "/api/state")
                    break
                except OSError:
                    if server.poll() is not None:
                        break
                    time.sleep(1)
            else:
                check("collector started", False)
            if server.poll() is not None:
                print(open(log_path).read()[-3000:])
                sys.exit("wrangler dev stopped")
            replay(url)
            if args.keep:
                print(f"\nPage: {url}  (view token: {VIEW})  Ctrl+C to stop.")
                server.wait()
        except KeyboardInterrupt:
            pass
        finally:
            if server.poll() is None:
                if os.name == "nt":
                    subprocess.run(["taskkill", "/T", "/F", "/PID", str(server.pid)], capture_output=True)
                else:
                    os.killpg(server.pid, 15)
                server.wait(timeout=30)
    print(f"\n{len(failures)} failed" if failures else "\nall passed")
    sys.exit(1 if failures else 0)


if __name__ == "__main__":
    main()

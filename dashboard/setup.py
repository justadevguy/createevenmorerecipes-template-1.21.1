#!/usr/bin/env python3
"""Install the dashboard hooks.

  python3 dashboard/setup.py --url https://<your-worker-address>    this computer, every project (asks for the token)
  python3 dashboard/setup.py --remove                               undo that
  python3 dashboard/setup.py --repo                                 rewrite this repo's cloud hooks in .claude/settings.json

Other hooks and settings are kept. The token is stored in ~/.claude/agent-dashboard/config.json, never in the repo.
"""
import argparse
import getpass
import json
import os
import shutil
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
MARK = "dashboard/"  # every command this script writes contains it
TOOL_EVENTS = ["PreToolUse", "PostToolUse", "PostToolUseFailure", "PermissionRequest"]
EVENTS = ["SessionStart", "UserPromptSubmit", *TOOL_EVENTS, "Notification", "SubagentStart", "SubagentStop",
          "Stop", "StopFailure", "SessionEnd"]


def ours(handler):
    command = str(handler.get("command", "")).replace("\\", "/")
    return MARK in command.replace("agent-dashboard/", MARK) and "send.py" in command


def strip(settings):
    hooks = settings.get("hooks", {})
    for event in list(hooks):
        groups = []
        for group in hooks[event]:
            kept = [h for h in group.get("hooks", []) if not ours(h)]
            if kept:
                groups.append({**group, "hooks": kept})
        if groups:
            hooks[event] = groups
        else:
            del hooks[event]
    if not hooks:
        settings.pop("hooks", None)


def add(settings, command):
    hooks = settings.setdefault("hooks", {})
    for event in EVENTS:
        handler = {"type": "command", "command": command, "timeout": 10}
        if event != "SessionEnd":  # an async hook could be killed while the session closes
            handler["async"] = True
        group = {"hooks": [handler]}
        if event in TOOL_EVENTS:
            group = {"matcher": "*", **group}
        hooks.setdefault(event, []).append(group)


def edit(path, command):
    settings = {}
    if os.path.exists(path):
        with open(path, encoding="utf-8") as f:
            settings = json.load(f)  # a broken file stops here, unchanged
        shutil.copyfile(path, path + ".bak") if command != "repo" else None
    strip(settings)
    if command:
        add(settings, command)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        json.dump(settings, f, indent=2)
        f.write("\n")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--url")
    parser.add_argument("--remove", action="store_true")
    parser.add_argument("--repo", action="store_true")
    args = parser.parse_args()

    if args.repo:
        path = os.path.join(os.path.dirname(HERE), ".claude", "settings.json")
        with open(path, encoding="utf-8") as f:
            settings = json.load(f)
        strip(settings)
        add(settings, 'python3 "${CLAUDE_PROJECT_DIR:-.}/dashboard/hook/send.py" --cloud-only')
        with open(path, "w", encoding="utf-8", newline="\n") as f:
            json.dump(settings, f, indent=2)
            f.write("\n")
        print("Wrote cloud hooks to .claude/settings.json")
        return

    home = os.environ.get("CLAUDE_CONFIG_DIR") or os.path.join(os.path.expanduser("~"), ".claude")
    target = os.path.join(home, "agent-dashboard")
    settings_path = os.path.join(home, "settings.json")
    if args.remove:
        if os.path.exists(settings_path):
            edit(settings_path, "")
        shutil.rmtree(target, ignore_errors=True)
        print("Removed the dashboard hooks.")
        return
    if not args.url:
        parser.error("give --url, --remove or --repo")
    if not args.url.startswith(("https://", "http://localhost", "http://127.0.0.1")):
        parser.error("the URL must be https (or localhost)")
    token = os.environ.get("AGENT_DASHBOARD_TOKEN") or getpass.getpass("Ingest token: ").strip()
    if not token:
        parser.error("no token given")

    os.makedirs(target, exist_ok=True)
    shutil.copyfile(os.path.join(HERE, "hook", "send.py"), os.path.join(target, "send.py"))
    config = os.path.join(target, "config.json")
    with open(os.open(config, os.O_WRONLY | os.O_CREAT | os.O_TRUNC, 0o600), "w", encoding="utf-8") as f:
        json.dump({"url": args.url.rstrip("/"), "token": token}, f)
    script = os.path.join(target, "send.py").replace("\\", "/")
    python = sys.executable.replace("\\", "/")
    edit(settings_path, f'"{python}" "{script}"')
    print(f"Installed. Hooks are in {settings_path} (old file kept as settings.json.bak). New sessions report to the dashboard.")


if __name__ == "__main__":
    main()

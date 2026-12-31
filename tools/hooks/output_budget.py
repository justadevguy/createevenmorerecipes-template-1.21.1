#!/usr/bin/env python3
"""PostToolUse hook: tell the model once when a chat has printed 100 KB of Bash and Read output, and again at 200 KB.

Every printed byte is written to the prompt cache once and read again by each later request. Build chats printed about 200 KB before
their first edit, two thirds of it Java source (measured 2026-12-24, 8 chats). A reminder only: it never blocks a call.
The running total is kept per chat (and per subagent) in the temp folder. Any problem exits 0 silently. Standard library only.
Wired up in .claude/settings.json; documented in guide/testing.md ("Batching hooks").
"""
import json
import re
import sys
import tempfile
from pathlib import Path

STEPS = (100_000, 200_000)  # characters


def main():
    data = json.load(sys.stdin)
    who = re.sub(r"[^\w-]", "", "%s-%s" % (data.get("session_id", ""), data.get("agent_id") or "main"))
    out = data.get("tool_response")
    size = len(out if isinstance(out, str) else json.dumps(out, ensure_ascii=False)) if out else 0
    folder = Path(tempfile.gettempdir()) / "cemr-output-budget"
    folder.mkdir(exist_ok=True)
    state = folder / who
    before = int(state.read_text()) if state.is_file() else 0
    state.write_text(str(before + size))
    if any(before < step <= before + size for step in STEPS):
        print(json.dumps({"hookSpecificOutput": {
            "hookEventName": "PostToolUse",
            "additionalContext": "This chat has printed %d KB of tool output, and every later request reads it again. From here print only what "
                                 "the next edit needs: `java_src.py <Class> -s REGEX`, `grep_ctx.py`, `guide_section.py`. Still check a "
                                 "signature you are not sure of." % ((before + size) // 1000)}}))


if __name__ == "__main__":
    try:
        main()
    except Exception:
        pass

#!/usr/bin/env python3
"""Measure where tokens go in this repo (stdlib only; backs the /optimize skill, token area).

Usage (repo root):
    python3 tools/token_audit.py [context|files|guides|sessions|batching|window|all] [-n N] [--sessions K] [--full] [--with-self]
    python3 tools/token_audit.py record | history [-n N]
    python3 tools/token_audit.py batching [--since ISO_DATETIME] [--sessions K]
    python3 tools/token_audit.py window [--sessions K]
    python3 tools/token_audit.py cost [--sessions K] [--saved LABEL:cached=2.4M,input=60k,output=8k ...]

    context   what every session pays up front: CLAUDE.md, MEMORY.md, skill descriptions, settings, and the MEASURED size of the
              first request (median of the newest 3 sessions, then of the last 12) split into the pieces the transcript records (system prompt, skill
              list, connector instructions, ...) and the rest (tool definitions, which transcripts do not record)
              and the trend of that size, chat by chat
    files     biggest tracked text files, and whether a tool (lang_find, java_outline, deny rule, ...) already covers them
    guides    guide files by size, with the ones that are big and not split / have no contents block
    sessions  cadence of all saved and local chats (sessions per day and per week: multiply a per-session saving by these), then the
              last K transcripts (default 12): turns per session, model mix and cache-read volume, the tool results that cost
              the most in USD (one cache write by the next request + a cache read by each later one), whole-file reads of big
              files (Read, and cat / sed -n in Bash; with --full also files read 3+ times and noisy commands); failed calls (why,
              result tokens, requests in which every call failed); output tokens by kind (thinking, reply text, tool) and the
              calls whose text cost the most
    batching  only the batching habit, in sessions started from --since on (default: the commit that added tools/ctx.py, i.e. the
              "Batch calls" reminder), against the recorded baseline (92% single-call / 7% multi-call, 53 requests per
              session): tool calls per request, requests per session, a verdict, "batchable candidates" (consecutive requests whose
              calls did not need each other's results: session, turn, calls, saved cache-read tokens), the tools most often called
              alone, ctx.py use and sessions that open with serial lookups
    record    save one line of numbers per chat found on this machine to tools/token_history.jsonl (cloud machines are wiped, their
              transcripts with them). /finish runs it; rerunning updates the lines of chats that grew. The repo is public: numbers
              and the effort level only, never prompts, paths, commands or model names
    history   the saved chats plus the ones on this machine, one row each. `batching` and the context trend use them too
    window    auto-compact window per model: peak context per session (p50/p90/p95/max) from the last K transcripts (default
              300), the `autoCompactWindow` set in settings (per model, else top-level, else the ~400k auto default), how
              many sessions came within 10% of it, and a replay of the sessions with each smaller window (50k steps, below the
              largest peak): compactions and net USD, best case. Read-only: never edits settings
    cost      what the last K transcripts (default 30) cost per token family at the rates in tools/token_prices.json:
              cached input (cache reads), input (fresh + cache writes) and output, per model; per session and per request
              averages (what turns "N requests saved" into tokens); what the cache writes were (start, growth, rebuilds); a check of our USD against
              Claude Code's own cost record (OK or DRIFT); the effective $/MTok of each family at your model mix.
              `--saved LABEL:cached=..,input=..,output=..` (repeatable; k / M suffixes) converts estimated saved tokens into
              dollars at those effective rates, one row per label. Read-only
    all       everything (default; does not include batching, window, cost, record, history)

    --full     sessions: also list files read 3+ times and noisy Bash commands (they mostly repeat the USD ranking)
    --with-self  sessions, batching, window, cost: count chats that worked on this audit tool too (left out by default: they skew every ranking)

A session here is one chat, not one file: /clear starts a new one, and a cloud container's main transcript also keeps copies of
all its chats; load_chats() splits the files and counts each request once. Subagents have their own files
(<session>/subagents/agent-*.jsonl); load_agents() hands them to their chat, and `sessions`, `cost` and the history price them apart.

Token counts are estimates, good enough to rank, not to bill. Tool results (and the files they print): bytes / 2.4, fitted 2026-12-24 to
how much the context really grew over 176 requests (R2 0.996). Everything else (files, guides, starting context): bytes / 4, which runs low.
"""

import argparse
import base64
import glob
import json
import os
import re
import shlex
import struct
import subprocess
import sys
from collections import Counter, defaultdict
from datetime import date, datetime, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
HOME = Path.home()
TEXT_EXT = {".java", ".json", ".py", ".md", ".toml", ".properties", ".gradle", ".mcmeta", ".txt", ".yml", ".yaml", ".sh", ".cfg", ".nbt.json"}
FLAG_TOKENS = 6000  # a whole-file Read past this many tokens is flagged


RESULT_BYTES = 2.4  # bytes per token of a tool result, measured (module docstring)


def toks(n_bytes):
    return n_bytes // 4


def result_toks(n_bytes):
    return int(n_bytes / RESULT_BYTES)


def fmt(t):
    if t >= 1_000_000:
        return f"{t / 1_000_000:.1f}M"
    return f"{t / 1000:.1f}k" if t >= 1000 else str(t)


def git_files():
    out = subprocess.run(["git", "ls-files", "-z"], cwd=ROOT, capture_output=True).stdout.decode("utf-8", "replace")
    return [p for p in out.split("\0") if p]


def main_checkout():
    """The main checkout (first `git worktree list` entry): chats run from worktrees, but their transcripts live under the main path."""
    try:
        out = subprocess.run(["git", "worktree", "list", "--porcelain"], cwd=ROOT, capture_output=True, text=True).stdout
        first = out.split("\n")[0]
        if first.startswith("worktree "):
            return Path(first[9:])
    except OSError:
        pass
    return ROOT


def project_memory_dir():
    slug = "-" + str(main_checkout()).strip("/").replace("/", "-").replace(".", "-")
    return HOME / ".claude" / "projects" / slug


def section(title):
    print(f"\n== {title} ==")


# ---------------------------------------------------------------- context
def audit_start(k=12):
    """What the first request of a session really carried, and which recorded pieces explain it."""
    chats = [s for s in load_chats(k, results=False) if not s["continued"]]
    firsts = [(s, next(r["ctx"] for r in s["seq"] if r)) for s in chats]
    firsts = [(s, c) for s, c in firsts if c]
    if not firsts:
        print("  Measured first request: no transcripts here")
        return
    sizes = sorted(c for _, c in firsts)
    s, ctx = firsts[0]
    now = sorted(c for _, c in firsts[:3])
    print(f"\n  MEASURED first request, newest {len(now)} sessions: median {fmt(quantile(now, .5))} tokens (use this one for savings estimates);"
          f" last {len(firsts)}: median {fmt(quantile(sizes, .5))}, min {fmt(sizes[0])}, max {fmt(sizes[-1])}")
    trend = [r for r in all_rows() if r["start_ctx"]][-10:]
    if len(trend) > 1:
        print("  Trend, oldest to newest chat: " + " > ".join(fmt(r["start_ctx"]) for r in trend)
              + f"  (newest {pct(trend[-1]['start_ctx'] - trend[0]['start_ctx'], trend[0]['start_ctx']):+.0f}% against the oldest shown)")
    print(f"  Newest session ({s['sid']}): {fmt(ctx)}, of which the transcript records (estimates):")
    known = 0
    tools = {lab[len(TOOL_PART):]: toks(c) for lab, c in s["parts"].items() if lab.startswith(TOOL_PART)}
    parts = Counter({lab: c for lab, c in s["parts"].items() if not lab.startswith(TOOL_PART)})
    if tools:
        parts["tool definitions"] = 4 * sum(tools.values())
    for label, chars in parts.most_common():
        if toks(chars):
            known += toks(chars)
            print(f"    {fmt(toks(chars)):>7}  {label}")
    print(f"    {fmt(max(0, ctx - known)):>7}  not recorded: {'estimate error (JSON and code run under 4 bytes per token)' if tools else 'mostly tool definitions, plus estimate error'}")
    if tools:
        used = Counter(c[1] for x in load_chats(k) for r in x["seq"] if r for c in r["calls"])
        groups = defaultdict(list)
        for name in tools:
            groups["__".join(name.split("__")[:2]) if name.startswith("mcp__") else "built-in"].append(name)
        print(f"  Tool definitions by server ({len(tools)} tools; unused in the last {k} sessions = candidates for `permissions.deny` in .claude/settings.json):")
        for g, names in sorted(groups.items(), key=lambda kv: -sum(tools[x] for x in kv[1])):
            idle = sorted((x for x in names if not used[x]), key=lambda x: -tools[x])
            print(f"    {fmt(sum(tools[x] for x in names)):>7}  {g}: {len(names)} tools, {len(idle)} unused ({fmt(sum(tools[x] for x in idle))})"
                  + (": " + ", ".join(x.split("__")[-1] for x in idle[:8]) if idle else ""))


def audit_context(n):
    section("ALWAYS-LOADED CONTEXT (paid by every session and every subagent)")
    rows = []
    for label, p in [
        ("CLAUDE.md", ROOT / "CLAUDE.md"),
        ("CLAUDE.local.md", ROOT / "CLAUDE.local.md"),
        ("~/.claude/CLAUDE.md", HOME / ".claude" / "CLAUDE.md"),
        ("MEMORY.md (index)", project_memory_dir() / "memory" / "MEMORY.md"),
    ]:
        if p.exists():
            rows.append((label, p.stat().st_size))
    for r, b in rows:
        print(f"  {r:<28}{fmt(toks(b)):>8} tokens  ({b} B)")
    print(f"  {'TOTAL (repo files)':<28}{fmt(toks(sum(b for _, b in rows))):>8} tokens")
    audit_start()
    claude = ROOT / "CLAUDE.md"
    if claude.exists():
        text = claude.read_text(encoding="utf-8")
        parts = re.split(r"(?m)^(?=#{1,3} )", text)
        print("\n  CLAUDE.md by section (largest first; look for text a guide already holds):")
        for t, s in sorted(((p.splitlines()[0][:60] if p.strip() else "(top)", len(p.encode())) for p in parts), key=lambda x: -x[1])[:n]:
            print(f"    {fmt(toks(s)):>6}  {t}")
        longlines = [(len(l), i + 1) for i, l in enumerate(text.splitlines()) if len(l) > 600]
        if longlines:
            print("  CLAUDE.md lines over 600 chars (lists that belong in guide/rules.md):", ", ".join(f"L{i}({c})" for c, i in sorted(longlines, reverse=True)[:8]))
    mem = project_memory_dir() / "memory"
    if mem.exists():
        files = sorted(mem.glob("*.md"), key=lambda p: -p.stat().st_size)
        idx = mem / "MEMORY.md"
        lines = idx.read_text(encoding="utf-8").splitlines() if idx.exists() else []
        print(f"\n  Memory: {len(files) - 1} topic files, index has {len(lines)} lines "
              f"(index is loaded every session; the topic files only when recalled).")
        for l in lines:
            if len(l) > 220:
                print(f"    long index line ({len(l)} chars): {l[:70]}...")
        stale = [p.name for p in files if p.name != "MEMORY.md" and p.stat().st_size > 6000]
        if stale:
            print("    topic files over 6 KB (shrink or move finished plans to archive/):", ", ".join(stale))
    print("\n  Skill descriptions (listed in every session):")
    total = 0
    for base in (HOME / ".claude" / "skills", ROOT / ".claude" / "skills"):
        for sk in sorted(base.glob("*/SKILL.md")) if base.exists() else []:
            m = re.search(r"(?m)^description:\s*(.+)$", sk.read_text(encoding="utf-8"))
            d = len(m.group(1)) if m else 0
            total += d
            print(f"    {fmt(toks(d)):>6}  {sk.parent.name} ({'user' if base.parent.parent == HOME else 'project'})")
    print(f"    {fmt(toks(total)):>6}  total (descriptions only; the body loads when invoked)")
    for sj in (ROOT / ".claude" / "settings.json", ROOT / ".claude" / "settings.local.json"):
        if sj.exists():
            try:
                cfg = json.loads(sj.read_text(encoding="utf-8"))
            except ValueError:
                continue
            deny = cfg.get("permissions", {}).get("deny", [])
            print(f"\n  {sj.name}: {len(deny)} deny rules ({sum(1 for d in deny if d.startswith('Read('))} Read denials).")
    print("\n  Worktrees: .claude/worktrees is "
          + ("present (a Grep/Glob from the repo root can walk into it: keep it excluded)" if (ROOT / ".claude" / "worktrees").exists() else "absent"))


# ---------------------------------------------------------------- files
COVER = [  # (path regex, what already covers it)
    (r"lang/en_us\.json$", "tools/lang_find.py / lang_add.py + deny rule"),
    (r"guide/.*\.md$", "tools/guide_find.py / guide_section.py"),
    (r"/tags/.*\.json$", "tools/tag_find.py / tag_add.py"),
    (r"\.java$", "tools/java_outline.py (read a line range)"),
    (r"(^|/)tools/.*\.py$", "tools/py_outline.py (outline, then read a line range)"),
    (r"/ponder/.*\.java$", "tools/java_outline.py; scenes are generated/lang via gen_ponder_lang.py"),
]


def deny_reads():
    """Paths named by `Read(./path)` deny rules in .claude/settings*.json."""
    out = set()
    for sj in (ROOT / ".claude").glob("settings*.json"):
        try:
            deny = json.loads(sj.read_text(encoding="utf-8")).get("permissions", {}).get("deny", [])
        except (OSError, ValueError):
            continue
        out |= {d[5:-1].removeprefix("./") for d in deny if d.startswith("Read(") and d.endswith(")")}
    return out


def hook_blocked():
    """The files tools/hooks/batch_guard.py refuses to print: [regex]."""
    sys.path.insert(0, str(ROOT / "tools" / "hooks"))
    try:
        from batch_guard import BIG_FILES
    except ImportError:
        return []
    return [rx for rx, _ in BIG_FILES]


def covered(path):
    denied = path in deny_reads()
    for rx, what in COVER:
        if re.search(rx, path):
            return what + (" + deny rule" if denied and "deny rule" not in what else "")
    if any(rx.search(path) for rx in hook_blocked()):
        return "batch_guard hook blocks it (generated: read its script via tools/which_gen.py)"
    return "deny rule (generated: read its script via tools/which_gen.py)" if denied else ""


def audit_files(n):
    section("BIGGEST TRACKED TEXT FILES (whole-file Read cost; > 6k tokens is a flag)")
    rows = []
    for p in git_files():
        if Path(p).suffix not in TEXT_EXT and not p.endswith(".json"):
            continue
        f = ROOT / p
        try:
            rows.append((f.stat().st_size, p))
        except OSError:
            pass
    rows.sort(reverse=True)
    print(f"  {'tokens':>7}  {'':<3} path  [coverage]")
    for size, p in rows[:n]:
        cov = covered(p)
        flag = "!!" if (toks(size) > FLAG_TOKENS and not cov) else "  "
        print(f"  {fmt(toks(size)):>7}  {flag}  {p}  [{cov or 'NO TOOL'}]")
    tot = Counter()
    cnt = Counter()
    for size, p in rows:
        top = "/".join(Path(p).parts[:4]) if p.startswith("src/main/resources") else "/".join(Path(p).parts[:2])
        tot[top] += size
        cnt[top] += 1
    print("\n  By area (tokens of text; a stray unscoped Grep/Glob walks all of it):")
    for k, v in tot.most_common(8):
        print(f"    {fmt(toks(v)):>7}  {cnt[k]:>5} files  {k}")
    # grep traps: dirs of thousands of tiny generated JSONs
    gen = Counter()
    for _, p in rows:
        if "/recipe/" in p or "/models/" in p or "/blockstates/" in p or "/loot_table/" in p:
            gen[str(Path(p).parent)] += 1
    print("\n  Dirs with >150 generated JSON files (always scope Grep/Glob to a subdir or use tools/reg_find.py):")
    for d, c in gen.most_common(6):
        if c > 150:
            print(f"    {c:>5}  {d}")
    big_java = [(sum(1 for _ in open(ROOT / p, encoding="utf-8", errors="replace")), p) for _, p in rows if p.endswith(".java")]
    big_java.sort(reverse=True)
    print("\n  Java files over 800 lines (read with tools/java_outline.py + offset/limit, or split):")
    for c, p in big_java[:8]:
        if c > 800:
            print(f"    {c:>5} lines  {p}")


# ---------------------------------------------------------------- guides
def audit_guides(n):
    section("GUIDES (the cost is whole-file reads; sections + guide_section.py avoid it)")
    rows = []
    for p in sorted((ROOT / "guide").rglob("*.md")):
        if "archive" in p.parts:
            continue
        text = p.read_text(encoding="utf-8", errors="replace")
        rows.append((p.stat().st_size, str(p.relative_to(ROOT)), "<!-- contents" in text.lower() or "<!-- toc" in text.lower() or "## contents" in text.lower() or "contents" in text[:1500].lower()))
    rows.sort(reverse=True)
    print(f"  {'tokens':>7}  toc  path")
    for size, p, toc in rows[:n]:
        flag = "  <- no contents block" if toks(size) > 6000 and not toc else ""
        print(f"  {fmt(toks(size)):>7}  {'yes' if toc else 'no ':<3}  {p}{flag}")
    print(f"  total guide: {fmt(toks(sum(r[0] for r in rows)))} tokens in {len(rows)} files")
    arch = ROOT / "guide" / "archive"
    if arch.exists():
        print(f"  guide/archive: {fmt(toks(sum(f.stat().st_size for f in arch.rglob('*') if f.is_file())))} tokens (should stay out of guide_find and out of Greps)")
    done = [r for r in rows if re.search(r"_plan\.md$", r[1])]
    if done:
        print("  *_plan.md guides at the top level (finished ones belong in guide/archive/):", ", ".join(Path(r[1]).name for r in done))


# ---------------------------------------------------------------- sessions
def result_text(content):
    if isinstance(content, str):
        return content
    if isinstance(content, list):
        return "".join(b.get("text", "") for b in content if isinstance(b, dict))
    return ""


def result_tokens(content):
    """Estimated tokens of a tool result: text bytes / 2.4, images width x height / 750 (measured on a transcript; PNG only, else 1500)."""
    n = result_toks(len(result_text(content).encode("utf-8", "replace")))
    for b in content if isinstance(content, list) else []:
        if isinstance(b, dict) and b.get("type") == "image":
            head = base64.b64decode(((b.get("source") or {}).get("data") or "")[:64])
            w, h = struct.unpack(">II", head[16:24]) if head[:4] == b"\x89PNG" and len(head) >= 24 else (1500, 750)
            n += w * h // 750
    return n


HEREDOC = re.compile(r"<<-?\s*(['\"]?)(\w+)\1([^\n]*)\n.*?(?:\n\s*\2(?=\n|$)|\Z)", re.S)


def bash_reads(cmd):
    """[(path, start line or None, end line)] of the files a Bash command prints with `cat` or `sed -n A,Bp` (None = the whole
    file). Follows `cd` and plain NAME=value; skips writes and heredocs. A `cat` piped onwards is skipped: its size is unknown."""
    try:
        lx = shlex.shlex(HEREDOC.sub(r"<<\2 \3\n", cmd).replace("\n", " ; "), posix=True, punctuation_chars=";&|<>()")
        lx.whitespace_split, lx.commenters = True, ""
        words = list(lx)
    except ValueError:
        return []
    segs, seg = [], []
    for w in words + [";"]:
        if w and set(w) <= set(";&|()") and w != "&":
            segs.append((seg, w == "|"))
            seg = []
        else:
            seg.append(w)
    env, cwd, out = {}, ROOT, []
    for seg, piped in segs:
        seg = [re.sub(r"\$\{?(\w+)\}?", lambda m: env.get(m.group(1), m.group(0)), w) for w in seg]
        while seg and re.match(r"\w+=", seg[0]):
            k, _, v = seg.pop(0).partition("=")
            env[k] = v
        if len(seg) > 1 and seg[0] == "cd":
            cwd = cwd / seg[1]
        if not seg or seg[0] not in ("cat", "sed") or piped:
            continue
        redirect = next((i for i, w in enumerate(seg) if set(w) & set("<>")), None)
        if redirect is not None:
            if ">" in seg[redirect] and seg[redirect - 1] != "2" or "<<" in seg[redirect]:
                continue  # writes a file
            seg = seg[:redirect - 1 if seg[redirect - 1] == "2" else redirect]
        args = [w for w in seg[1:] if not w.startswith(("-", "#"))]
        spans = [(None, None)]
        if seg[0] == "sed":
            if "-n" not in seg or not args:
                continue
            spans = [(int(x), int(y or x)) for x, y in re.findall(r"(\d+)(?:,(\d+))?p", args.pop(0))]
        for a in args:
            for f in sorted(glob.glob(str(cwd / a))) or [str(cwd / a)]:
                out += [(f, x, y) for x, y in spans]
    return out


FILE_INFO = {}


def file_info(path):
    """(path relative to the repo, tokens, lines) of a file as it is now; a relative path from an unknown folder is found by its end."""
    if path not in FILE_INFO:
        rel = path.replace(str(ROOT) + "/", "")
        f = Path(path)
        if not f.is_file():
            FILE_INFO.setdefault("", git_files())
            hits = [p for p in FILE_INFO[""] if p.endswith("/" + rel)]
            rel, f = (hits[0], ROOT / hits[0]) if len(hits) == 1 else (rel, None)
        data = f.read_bytes() if f else b""
        FILE_INFO[path] = (rel, result_toks(len(data)), data.count(b"\n") + 1)
    return FILE_INFO[path]


def file_reads(name, inp, size):
    """[(path, tokens, whole file?)] a call read. Several files in one Bash result share its size by the weight of what was printed."""
    if name == "Read":
        return [(inp.get("file_path", "?").replace(str(ROOT) + "/", ""), size, not inp.get("offset") and not inp.get("limit"))]
    got = {}
    for path, a, b in bash_reads(inp.get("command") or "") if name == "Bash" else []:
        rel, t, lines = file_info(path)
        part = 1.0 if a is None else max(0, min(b, lines) - a + 1) / lines
        w, p = got.get(rel, (0, 0))
        got[rel] = (w + t * part, p + part)
    scale = min(1.0, size / max(sum(w for w, _ in got.values()), 1))  # never more than the result really held
    return [(rel, int(w * scale), p >= 0.95) for rel, (w, p) in got.items()]


SCRIPT_PATH = re.compile(r"""['"]([\w./$~{}-]*[\w}-]\.(?:java|py|json|jsonl|md|sh|toml|properties|png|txt|yml))['"]""")
SCRIPT_WRITES = re.compile(r"write_text|write_bytes|\.save\(|json\.dump\(|open\([^)\n]*['\"][wa]b?['\"]")


def heredoc_key(cmd):
    """Group name of an inline Python script (`python3 - <<'EOF'`): what it edits or reads, or None when cmd is not one."""
    m = re.search(r"python3? (?:-I )?-[^\n]*<<-?\s*['\"]?\w+['\"]?[^\n]*\n(.*)", cmd, re.S)
    if not m:
        return None
    files = list(dict.fromkeys(re.sub(r"^.*/(?=[^/]+/[^/]+$)", "", p) for p in SCRIPT_PATH.findall(m.group(1))))
    verb = "writes" if SCRIPT_WRITES.search(m.group(1)) else "reads"
    if not files:
        return f"python3 inline script ({verb}, no file named)"
    return f"python3 inline script {verb} {', '.join(files[:2])}" + (f" +{len(files) - 2}" if len(files) > 2 else "")


def key_of(name, inp):
    if name == "Read":
        return f"Read {inp.get('file_path', '?').replace(str(ROOT) + '/', '')}" + (" (range)" if inp.get("offset") or inp.get("limit") else "")
    if name == "Bash":
        inline = heredoc_key(inp.get("command") or "")
        if inline:
            return "Bash " + inline
        cmd = (inp.get("command") or "").strip().split("\n")[0]
        cmd = re.sub(r"^cd [^&;]+(&&|;)\s*", "", cmd)
        return "Bash " + cmd[:90]
    if name in ("Grep", "Glob"):
        return f"{name} {inp.get('pattern', '')[:50]} in {inp.get('path', '.')}"
    return name


READ_ONLY_PY = re.compile(r"^python3 tools/(ctx|guide_find|guide_section|java_outline|py_outline|which_gen|reg_find|tag_find|lang_find|token_audit|check_\w+)\.py\b")
READ_ONLY_CMD = {"ls", "cat", "head", "tail", "wc", "grep", "rg", "find", "pwd", "echo", "stat", "file", "du", "tree", "diff"}
READ_ONLY_GIT = {"status", "diff", "log", "show", "branch", "rev-parse", "ls-files", "grep", "worktree list", "remote", "blame"}
BATCH_TOOLS = {"Read", "Grep", "Glob", "Bash", "Edit", "Write"}


def call_kind(name, inp):
    """'read' (no side effects), 'write' (changes files / state) or None (not mergeable: Agent, Skill, questions, ...)."""
    if name in ("Read", "Grep", "Glob"):
        return "read"
    if name in ("Edit", "Write"):
        return "write"
    if name != "Bash" or inp.get("run_in_background"):
        return None
    cmd = re.sub(r"^cd [^&;]+(&&|;)\s*", "", (inp.get("command") or "").strip())
    segs = [x.strip() for x in re.split(r"&&|;|\|\|", cmd) if x.strip()]
    for sg in segs:
        sg = re.sub(r"\|.*$", "", sg).strip()  # a pipe into tail / head / grep is still a read
        if ">" in sg.replace("2>&1", "").replace("2>/dev/null", ""):
            return "write"
        w = sg.split()
        if not w:
            continue
        if w[0] == "git":
            if " ".join(w[1:3]) in READ_ONLY_GIT or w[1:2] and w[1] in READ_ONLY_GIT:
                continue
            return "write"
        if w[0] in READ_ONLY_CMD or READ_ONLY_PY.match(sg):
            continue
        return "write"
    return "read"


def call_tokens(name, inp):
    """Distinctive strings a call names; if one shows up in an earlier result of the same group, the call needed that result."""
    toks_ = set()
    for f in ("file_path", "path"):
        v = inp.get(f)
        if v:
            toks_.add(v.replace(str(ROOT) + "/", ""))
            toks_.add(os.path.basename(v))
    if name == "Bash":
        for w in (inp.get("command") or "").split():
            w = w.strip("'\"")
            if len(w) >= 6 and not w.startswith("-") and ("/" in w or "." in w):
                toks_.add(w)
    return {t for t in toks_ if len(t) >= 6}


def call_label(name, inp):
    if name == "Bash":
        cmd = re.sub(r"^cd [^&;]+(&&|;)\s*", "", (inp.get("command") or "").strip())
        w = cmd.split()
        if w[:1] == ["python3"] and len(w) > 1:
            return "Bash python3 heredoc" if w[1] == "-" else "Bash " + os.path.basename(w[1])
        if w[:1] == ["cat"] and ">" in w:
            return "Bash cat > (write file)"
        return "Bash " + " ".join(w[:2])
    return name


def mergeable(req, group):
    """Could every call of `req` have been sent in the same message as the calls of `group` (no call needs another's result)?"""
    gcalls = [c for r in group for c in r["calls"]]
    gtext = "".join(r["results"].get(c[0], "") for r in group for c in r["calls"])
    gpaths = {c[2].get("file_path") for c in gcalls if c[1] in ("Edit", "Write", "Read") and c[2].get("file_path")}
    gwrites = [c for c in gcalls if call_kind(c[1], c[2]) == "write"]
    gkeys = {key_of(c[1], c[2]) for c in gcalls}
    for _, name, inp in req["calls"]:
        kind = call_kind(name, inp)
        if kind is None or name not in BATCH_TOOLS:
            return False
        if name in ("Bash", "Read", "Grep", "Glob") and key_of(name, inp) in gkeys:
            return False  # the same call again is a re-run after a fix, not a missed batch
        if any(t in gtext for t in call_tokens(name, inp)):
            return False  # it names something the earlier results printed
        if name in ("Read", "Edit", "Write") and inp.get("file_path") in {c[2].get("file_path") for c in gwrites}:
            return False
        if name in ("Edit", "Write") and inp.get("file_path") in gpaths:
            return False  # edit after reading / editing the same file
        if name == "Bash" and gwrites:
            return False  # a command may check or build what an earlier call changed
        if kind == "write" and name == "Bash" and any(call_kind(c[1], c[2]) == "write" for c in gcalls):
            return False
    for _, name, inp in (c for r in group for c in r["calls"]):
        if call_kind(name, inp) is None:
            return False
    return True


def find_batchable(seq):
    """seq: requests in order (dict with calls, results, cache), None where the user typed. Returns runs of consecutive requests
    that could have been one message, as lists of requests (len >= 2)."""
    runs, group = [], None
    for r in seq + [None]:
        if r is None or not r["calls"]:
            if group and len(group) >= 2:
                runs.append(group)
            group = None
            continue
        if group and mergeable(r, group):
            group.append(r)
        else:
            if group and len(group) >= 2:
                runs.append(group)
            group = [r]
    return runs


def audit_cadence(with_self=False):
    """How often chats happen (what turns a per-session saving into a per-day / per-week one): the start day of every chat in
    the saved history or on this machine. Chats about this tool are left out, as in the rest of the report."""
    rows = [r for r in all_rows() if with_self or not r.get("self")]
    if not rows:
        return
    days = Counter(r["start"][:10] for r in rows)
    ordered = sorted(days)
    d0, d1 = date.fromisoformat(ordered[0]), date.fromisoformat(ordered[-1])
    span, n = (d1 - d0).days + 1, len(rows)
    last7 = sum(v for k, v in days.items() if (d1 - date.fromisoformat(k)).days < 7)
    week = f"~{round(7 * n / span)} per week (last 7 days: {last7})" if span >= 7 else f"per week: TOO EARLY, under 7 days of data ({last7} so far)"
    print(f"  Cadence: {n} sessions over {span} days ({d0} to {d1}, {len(days)} active days)")
    print(f"    {n / span:.1f} per calendar day, {n / len(days):.1f} per active day, {week}")
    print("    use these to turn a per-session saving into a per-day and per-week one (too early: give the per-session saving only)\n")


def audit_batchable(runs_all, turns_total, reads_total, n):
    """Consecutive requests whose calls did not need each other's results: one message would have saved the later requests."""
    if not runs_all:
        print("\n  Batchable candidates: none found")
        return
    saved = sum(len(r) - 1 for _, r in runs_all)
    cache = sum(q["cache"] for _, r in runs_all for q in r[1:])
    print(f"\n  Batchable candidates (heuristic: consecutive requests whose calls name nothing the earlier results printed, with no edit/build dependency):")
    print(f"    {len(runs_all)} runs, {saved} requests could have been merged = {100 * saved // max(turns_total, 1)}% of all requests,"
          f" ~{fmt(cache)} cache-read tokens ({100 * cache // max(reads_total, 1)}% of the total). An upper bound: the model often chose the next call after seeing a result.")
    kinds = Counter()
    for _, r in runs_all:
        labs = [call_label(c[1], c[2]) for q in r for c in q["calls"]]
        kinds[" + ".join(sorted(set(labs)))[:80]] += len(r) - 1
    print("    Most common mixes (requests saved):")
    for k, v in kinds.most_common(min(n, 8)):
        print(f"      {v:>3}  {k}")
    print("    Biggest runs (session, first turn, requests saved, calls):")
    for sid, r in sorted(runs_all, key=lambda x: -sum(q["cache"] for q in x[1][1:]))[:n]:
        calls = [key_of(c[1], c[2]) for q in r for c in q["calls"]]
        shown = "; ".join(x[:60] for x in calls[:4]) + (f"; +{len(calls) - 4} more" if len(calls) > 4 else "")
        print(f"      {sid} turn {r[0]['turn']:>3}  save {len(r) - 1} ({fmt(sum(q['cache'] for q in r[1:]))} cache-read)  {shown}")

TS_FULL = re.compile(r'"timestamp"\s*:\s*"([^"]+)"')
BASELINE_SINGLE, BASELINE_MULTI, BASELINE_TURNS = 92, 7, 53  # measured 2026-12-19 before the "Batch calls" reminder (memory: batching-baseline)


TOOL_PART = "tool: "  # prefix of the per-tool entries in a chat's `parts`


def start_parts(o):
    """[(label, chars)] of the starting context one transcript line records (attachments and typed text before the first request)."""
    if o.get("type") == "user":
        c = (o.get("message") or {}).get("content")
        return [("first message + skill bodies", len(c if isinstance(c, str) else result_text(c)))]
    a = o.get("attachment") or {}
    kind = a.get("type")
    size = lambda v: len(v) if isinstance(v, str) else sum(len(x) if isinstance(x, str) else len(json.dumps(x, ensure_ascii=False)) for x in v or [])
    if kind == "instructions":
        return [("CLAUDE.md / memory files", sum(len(f.get("content") or "") for f in a.get("files") or []))]
    field = {"prompt_snapshot": ("system prompt", "systemPrompt"), "skill_listing": ("skill list (all skills)", "content"),
             "deferred_tools_delta": ("deferred tool names", "addedLines"), "deferred_tools_record": ("deferred tool schemas loaded", "entries"),
             "mcp_instructions_delta": ("connector (MCP) instructions", "addedBlocks"), "agent_listing_delta": ("agent types", "addedLines")}.get(kind)
    parts = [(field[0], size(a.get(field[1])))] if field else []
    if kind == "prompt_snapshot":
        parts += [(TOOL_PART + tool.get("name", "?"), len(json.dumps(tool, ensure_ascii=False))) for tool in a.get("tools") or []]
    return parts


def transcripts():
    return sorted(glob.glob(str(project_memory_dir() / "*.jsonl")), key=os.path.getmtime, reverse=True)


def is_clear(o):
    c = (o.get("message") or {}).get("content")
    return o.get("type") == "user" and isinstance(c, str) and c.lstrip().startswith("<command-name>/clear<")


def load_chats(k, results=True, with_self=True):
    """The newest k chats, newest first. A chat is NOT a file: /clear starts a new chat (own session id, own transcript), and a
    cloud container's main transcript also keeps a copy of every such chat, so files are split at the session id and /clear,
    and a line (uuid) or request (message id) found in several files counts once.
    A chat is {sid, start (ISO UTC), seq (requests in order, None where the user typed), turns, cache, parts (Counter: characters
    of the recorded starting context), continued (its first requests belong to another chat)}. A request is {calls: [(id, name,
    input)], results {id: text, cut at 30k characters; empty when results=False}, sizes {id: tokens}, errors {id: first line},
    text (characters of reply text), usage, model, effort, side, cache, ctx, turn (place in seq), no (request number)}.
    Claude Code writes one line per content block, so one API request = one message id.
    with_self=False: chats about this tool do not count towards k; they are returned too, for pick_chats() to drop and count."""
    chats, owner, lines = {}, {}, set()
    for f in transcripts():
        if sum(1 for c in chats.values() if c["turns"] and (with_self or not about_audit(c))) >= k:
            break
        clear = ""
        with open(f, encoding="utf-8", errors="replace") as fh:
            for line in fh:
                try:
                    o = json.loads(line)
                except ValueError:
                    continue
                t = o.get("type")
                if t not in ("user", "assistant", "attachment"):
                    continue
                if is_clear(o):
                    clear = o.get("timestamp") or o.get("uuid") or ""
                uid = o.get("uuid")
                if uid in lines:
                    continue
                if uid:
                    lines.add(uid)
                key = (o.get("sessionId") or os.path.basename(f), clear)
                chat = chats.get(key)
                if chat is None:
                    chat = chats[key] = {"sid": key[0][:8], "start": "", "seq": [], "turns": 0, "cache": 0, "parts": Counter(),
                                         "continued": False, "byid": {}, "callreq": {}}
                msg = o.get("message") or {}
                c = msg.get("content")
                if not chat["turns"] and t != "assistant":
                    for label, n in start_parts(o):
                        chat["parts"][label] += n
                elif t == "attachment" and (o.get("attachment") or {}).get("type") == "prompt_snapshot" and not any(
                        lab.startswith(TOOL_PART) for lab in chat["parts"]):
                    for label, n in start_parts(o):  # the tool definitions are recorded only after the first request
                        if label.startswith(TOOL_PART):
                            chat["parts"][label] += n
                if t == "assistant" and isinstance(c, list):
                    model = str(msg.get("model", ""))
                    if model and not model.startswith("claude"):
                        continue  # <synthetic> placeholder, not an API request
                    mid = msg.get("id") or uid
                    if owner.setdefault(mid, key) != key:
                        chat["continued"] = chat["continued"] or not chat["turns"]
                        continue
                    req = chat["byid"].get(mid)
                    if req is None:
                        u = msg.get("usage") or {}
                        read = u.get("cache_read_input_tokens") or 0
                        chat["turns"] += 1
                        chat["cache"] += read
                        chat["start"] = chat["start"] or o.get("timestamp") or ""
                        req = chat["byid"][mid] = {
                            "calls": [], "results": {}, "sizes": {}, "errors": {}, "text": 0, "usage": u, "model": model, "effort": str(o.get("effort") or "?"),
                            "side": bool(o.get("isSidechain")), "cache": read, "turn": len(chat["seq"]) + 1, "no": chat["turns"],
                            "ctx": (u.get("input_tokens") or 0) + read + (u.get("cache_creation_input_tokens") or 0)}
                        chat["seq"].append(req)
                    for b in c:
                        if b.get("type") == "tool_use":
                            req["calls"].append((b["id"], b["name"], b.get("input") or {}))
                            chat["callreq"][b["id"]] = req
                        elif b.get("type") == "text":
                            req["text"] += len(b.get("text") or "")
                elif t == "user" and isinstance(c, list):
                    if not any(b.get("type") == "tool_result" for b in c):
                        chat["seq"].append(None)
                    for b in c:
                        i = b.get("tool_use_id")
                        if b.get("type") == "tool_result" and i in chat["callreq"]:
                            req, rt = chat["callreq"][i], result_text(b.get("content"))
                            req["sizes"][i] = result_tokens(b.get("content"))
                            if results:
                                req["results"][i] = rt[:30000]
                            if b.get("is_error"):
                                req["errors"][i] = " ".join(rt[:300].split())
    out = sorted((c for c in chats.values() if c["turns"]), key=lambda c: c["start"], reverse=True)
    return out[:k] if with_self else out


def load_agents(chats):
    """Give every chat `agents`: the requests of the subagents it started ({model, usage, ctx, agent}). Their files name the
    session, not the chat, so one goes to the newest chat of that session that began before it."""
    by_sid, seen = defaultdict(list), set()
    for c in chats:
        c["agents"] = []
        by_sid[c["sid"]].append(c)
    for f in glob.glob(str(project_memory_dir() / "*" / "subagents" / "**" / "*.jsonl"), recursive=True):
        with open(f, encoding="utf-8", errors="replace") as fh:
            for line in fh:
                if '"assistant"' not in line:
                    continue
                try:
                    o = json.loads(line)
                except ValueError:
                    continue
                msg = o.get("message") or {}
                mid, u = msg.get("id"), msg.get("usage") or {}
                if o.get("type") != "assistant" or mid in seen or not str(msg.get("model", "")).startswith("claude"):
                    continue
                seen.add(mid)
                own = [c for c in by_sid.get((o.get("sessionId") or "")[:8], []) if c["start"] <= (o.get("timestamp") or "")]
                if own:
                    max(own, key=lambda c: c["start"])["agents"].append({
                        "model": msg["model"], "usage": u, "agent": o.get("agentId") or os.path.basename(f),
                        "ctx": sum(u.get(x) or 0 for x in ("input_tokens", "cache_read_input_tokens", "cache_creation_input_tokens"))})
    return chats


def about_audit(s):
    """True for a chat that worked on this tool: a third of its tool requests name token_audit."""
    if s.get("audit", (0,))[0] == s["turns"]:  # load_chats() asks again after every file
        return s["audit"][1]
    wc = [r for r in requests_of([s]) if r["calls"]]
    s["audit"] = (s["turns"], 3 * sum(1 for r in wc if any("token_audit" in json.dumps(c[2]) for c in r["calls"])) >= max(len(wc), 1))
    return s["audit"][1]


def pick_chats(k, with_self, results=True):
    """The newest k chats with their subagents; without with_self, the newest k that did not work on this tool."""
    chats = load_agents(load_chats(k, results, with_self))
    if with_self:
        return chats
    kept = [s for s in chats if not about_audit(s)][:k]
    seen = [s for s in chats if len(kept) < k or s["start"] >= kept[-1]["start"]]
    if len(kept) < len(seen):
        print(f"  Left out {len(seen) - len(kept)} of the newest {len(seen)} chats: they worked on this audit tool (--with-self counts them)")
    return kept


def agent_cost(chats, prices):
    """(agents, requests, USD) of the subagents of these chats."""
    rs = [r for s in chats for r in s["agents"]]
    return (len({r["agent"] for r in rs}), len(rs),
            sum(sum(request_cost(prices[r["model"]], r["usage"])[1].values()) for r in rs if r["model"] in prices))


HISTORY_FILE = ROOT / "tools" / "token_history.jsonl"


def chat_row(s, prices):
    """The numbers of one chat that go into the history. The repo is public: numbers only (plus the short session id as the key)."""
    reqs, b = requests_of([s]), batching_stats([s])
    tok, cost = Counter(), 0.0
    for r in reqs:
        if r["model"] in prices:
            t, c, _ = request_cost(prices[r["model"]], r["usage"])
            tok.update(t)
            cost += sum(c.values())
    agents, sub_requests, sub_usd = agent_cost([s], prices)
    return {"chat": s["sid"], "start": s["start"][:19], "requests": len(reqs), "start_ctx": 0 if s["continued"] else reqs[0]["ctx"],
            "peak_ctx": max(r["ctx"] for r in reqs), "cached": tok["cached"], "input": tok["input"], "output": tok["output"],
            "thinking": sum(thinking_tokens(r["usage"]) for r in reqs), "effort": effort_of(reqs), "usd": round(cost, 4), "tool_requests": b["with_calls"], "multi": b["multi"], "mergeable": b["saved"],
            "failed_calls": sum(len(r["errors"]) for r in reqs), "agents": agents, "agent_requests": sub_requests, "agent_usd": round(sub_usd, 4),
            "self": about_audit(s)}


def saved_rows():
    """The lines of the history file. A git merge can leave two lines for one chat: the one with more requests wins."""
    rows = {}
    if HISTORY_FILE.exists():
        for line in HISTORY_FILE.read_text(encoding="utf-8").splitlines():
            try:
                r = json.loads(line)
                key = (r["chat"], r["start"])
            except (ValueError, KeyError, TypeError):
                continue
            if key not in rows or r["requests"] >= rows[key]["requests"]:
                rows[key] = r
    return rows


def all_rows(chats=None):
    """Saved chats and the chats on this machine, oldest first."""
    rows, prices = saved_rows(), load_prices()[1]
    for s in load_agents(load_chats(1000)) if chats is None else chats:
        r = chat_row(s, prices)
        old = rows.get((r["chat"], r["start"]))
        if not old or r["requests"] >= old["requests"]:
            rows[(r["chat"], r["start"])] = r
    return sorted(rows.values(), key=lambda r: (r["start"], r["chat"]))


def record():
    before, rows = saved_rows(), all_rows()
    if not rows:
        print("token history: no chats to record")
        return
    HISTORY_FILE.write_text("".join(json.dumps(r) + "\n" for r in rows), encoding="utf-8", newline="\n")
    changed = sum(1 for r in rows if (r["chat"], r["start"]) in before and before[(r["chat"], r["start"])] != r)
    print(f"token history: {len(rows)} chats ({len(rows) - len(before)} new, {changed} updated) in {HISTORY_FILE.relative_to(ROOT)}")


def same_rate_usd(r, prices):
    """USD of a history row at one fixed rate card (the first in the price file), so chats on different models compare. Input is
    priced as 1-hour cache writes, which nearly all of it is. Subagents are not in it."""
    p = next(iter(prices.values()))
    return (r["cached"] * p["cache_read"] + r["input"] * p["cache_write_1h"] + r["output"] * p["output"]) / 1e6


def audit_history(n):
    rows, prices = all_rows(), load_prices()[1]
    section(f"HISTORY ({len(rows)} chats: {len(saved_rows())} saved in {HISTORY_FILE.relative_to(ROOT)}, the rest only on this machine)")
    print(f"  {'start (UTC)':17}{'about':>6}{'requests':>9}{'start ctx':>11}{'peak ctx':>10}{'cached':>9}{'input':>9}{'output':>9}{'thinking':>9}{'effort':>12}{'USD':>8}{'same rate':>11}{'multi %':>9}{'failed':>8}{'agents':>8}{'their USD':>11}")
    for r in rows[-n:]:
        about = {True: "audit", False: ""}.get(r.get("self"), "?")
        same = usd(same_rate_usd(r, prices)) if prices else "?"
        print(f"  {r['start'][:16]:17}{about:>6}{r['requests']:>9}{fmt(r['start_ctx']):>11}{fmt(r['peak_ctx']):>10}{fmt(r['cached']):>9}{fmt(r['input']):>9}"
              f"{fmt(r['output']):>9}{fmt(r['thinking']) if 'thinking' in r else '?':>9}{r.get('effort', '?'):>12}{usd(r['usd']):>8}{same:>11}{pct(r['multi'], r['tool_requests']):>9.0f}{r['failed_calls']:>8}{r['agents']:>8}{usd(r['agent_usd']):>11}")
    if len(rows) > n:
        print(f"  ({len(rows) - n} older chats not shown: -n)")
    print("  about: audit = a chat about this tool, left out of sessions, batching, window and cost; ? = saved before that was recorded")
    print("  thinking: part of output; effort: the level(s) the chat ran at, most used first")
    print("  same rate: every chat priced at one rate card, so a change is token use and not a different model (USD is the real price)")


def effort_of(reqs):
    """The effort level(s) of these requests, most used first: `medium`, or `medium+low` when it changed; `?` = not recorded."""
    return "+".join(e for e, _ in Counter(r["effort"] for r in reqs).most_common()) or "?"


def thinking_tokens(u):
    return (u.get("output_tokens_details") or {}).get("thinking_tokens") or 0


def requests_of(chats):
    return [r for s in chats for r in s["seq"] if r]


APP_CALLS = {"WrapUp"}  # the app asks for these as a call of their own: a request with nothing else is no missed batching


def batch_calls(r):
    """The calls of a request that count for batching."""
    return [c for c in r["calls"] if c[1] not in APP_CALLS]


def batching_stats(sess):
    reqs = requests_of(sess)
    wc = [r for r in reqs if batch_calls(r)]
    single = sum(1 for r in wc if len(batch_calls(r)) == 1)
    runs = [(s["sid"], run) for s in sess for run in find_batchable(s["seq"])]
    return {"n": len(sess), "turns": len(reqs), "with_calls": len(wc), "single": single, "multi": len(wc) - single,
            "cache": sum(s["cache"] for s in sess), "runs": runs, "saved": sum(len(r) - 1 for _, r in runs)}


def pct(a, b):
    return 100 * a / b if b else 0.0


def default_since():
    """UTC time of the commit that added tools/ctx.py (the reminder was reworded in the same push), else of the first 'Batch calls' commit."""
    for cmd in (["git", "log", "--diff-filter=A", "--format=%cI", "--", "tools/ctx.py"], ["git", "log", "-S", "Batch calls", "--format=%cI", "--", "CLAUDE.md"]):
        out = subprocess.run(cmd, cwd=ROOT, capture_output=True, text=True).stdout.split()
        if out:
            return datetime.fromisoformat(out[-1]).astimezone(timezone.utc).strftime("%Y-%m-%dT%H:%M:%S")
    return None


def audit_batching(n, since, after_cap, with_self=False):
    section("BATCHING (tool calls per request, against the baseline before the reminder)")
    since = since or default_since()
    if not since:
        print("  no --since given and no commit found")
        return
    chats = pick_chats(after_cap, with_self)
    after = [s for s in chats if s["start"][:19] >= since[:19]]
    rows = [r for r in all_rows() if r["start"] >= since[:19] and (with_self or not r.get("self"))]
    print(f"  sessions from {since}Z (UTC); override with --since YYYY-MM-DDTHH:MM:SS")
    if not rows:
        print("  no sessions started after that moment yet")
        return
    a = batching_stats(after)
    t = Counter()
    for r in rows:
        t.update({k: r[k] for k in ("requests", "tool_requests", "multi", "mergeable", "cached")})
    print(f"  {len(rows)} sessions: {len(after)} with a transcript on this machine, {len(rows) - len(after)} from the saved history")
    print(f"\n  {'':22}{'now':>10}{'baseline*':>11}")
    ma = pct(t["multi"], t["tool_requests"])
    table = [("sessions", len(rows), ""),
             ("requests per session", round(t["requests"] / len(rows)), BASELINE_TURNS),
             ("single-call requests %", round(100 - ma, 1), BASELINE_SINGLE),
             ("multi-call requests %", round(ma, 1), BASELINE_MULTI),
             ("mergeable requests %", round(pct(t["mergeable"], t["requests"]), 1), ""),
             ("cache-read per session", fmt(t["cached"] // len(rows)), "8.8M")]
    for lab, x, z in table:
        print(f"  {lab:22}{x:>10}{z:>11}")
    print("  * recorded 2026-12-19 on the 25 sessions before the reminder (memory: batching-baseline); 'mergeable' is an upper bound")
    need = 15
    if len(rows) < need:
        verdict = f"too early: {len(rows)} sessions since the reminder, wait for about {need} (about {need - len(rows)} more) before judging"
    elif ma >= BASELINE_MULTI + 3:
        verdict = f"working: multi-call share {ma:.1f}% vs {BASELINE_MULTI}% before (keep the CLAUDE.md line)"
    elif ma <= BASELINE_MULTI - 3:
        verdict = f"worse: multi-call share {ma:.1f}% vs {BASELINE_MULTI}% before (check what changed: more dependent work, a different task mix?)"
    else:
        verdict = f"no clear effect: {ma:.1f}% vs {BASELINE_MULTI}% before (within 3 points; reword with a concrete example, or drop the line)"
    print(f"  Verdict: {verdict}")

    if not after:
        return
    # weak spots in the after group (these need the transcripts)
    solo = Counter(call_label(*batch_calls(r)[0][1:]) for r in requests_of(after) if len(batch_calls(r)) == 1)
    print("\n  Tools most often called alone (one call in the request), count:")
    print("    " + ", ".join(f"{k} {v}" for k, v in solo.most_common(n)))
    def used(needle):
        return sum(1 for s in after if any(needle in (c[2].get("command") or "") for r in s["seq"] if r for c in r["calls"] if c[1] == "Bash"))
    print("\n  Batching helpers used (sessions of %d): " % a["n"] + ", ".join(f"{t} {used(t)}" for t in ("tools/ctx.py", "tools/grep_ctx.py", "tools/precommit.py")))
    serial, opening = 0, []
    for s in after:
        firsts = [r for r in s["seq"] if r and r["calls"]][:3]
        if len(firsts) == 3 and all(len(r["calls"]) == 1 and call_kind(r["calls"][0][1], r["calls"][0][2]) == "read" for r in firsts):
            serial += 1
            opening.append((s["sid"], "; ".join(key_of(r["calls"][0][1], r["calls"][0][2])[:45] for r in firsts)))
    print(f"  Sessions whose first 3 tool requests were all single read-only calls (the lookups ctx.py or one message should cover): {serial} of {a['n']}")
    for sid, txt in opening[:n]:
        print(f"      {sid}  {txt}")
    never = [s for s in after if s["turns"] >= 20 and not any(len(r["calls"]) > 1 for r in s["seq"] if r)]
    print(f"  Sessions with 20+ requests and not one multi-call request: {len(never)} of {a['n']}" + (f" ({', '.join(s['sid'] for s in never[:6])})" if never else ""))
    audit_batchable(a["runs"], a["turns"], a["cache"], n)


def failure_kind(text):
    if "batch_guard" in text:
        return "blocked by batch_guard"
    if "hook error" in text[:200]:
        return "blocked by another hook"
    m = re.match(r"Exit code (\d+)", text)
    if m:
        return f"exit code {m.group(1)}"
    if re.search(r"doesn't want|permission|denied", text[:200], re.I):
        return "permission refused"
    return "tool error"


def keep_cost(prices, later, size):
    """USD of `size` tokens that join the context: the next request writes them to the cache, every request after it reads them.
    `later` = the requests after the one that produced them; (0 when the chat ended there, or the model has no price)."""
    total = 0.0
    for j, r in enumerate(later):
        p = prices.get(r["model"])
        if p:
            c = p["long"] if p.get("long") and r["ctx"] > p.get("long_over", 0) else p
            hour = (r["usage"].get("cache_creation") or {}).get("ephemeral_1h_input_tokens")
            total += size * (c["cache_read"] if j else c["cache_write_1h" if hour else "cache_write_5m"]) / 1e6
    return total


def audit_failures(chats, n):
    """Failed tool calls: how many, why, what their results weigh, and the requests that achieved nothing else."""
    kinds, keys = defaultdict(lambda: [0, 0, 0]), Counter()  # kind -> calls, result tokens, USD
    prices = load_prices()[1]
    calls = failed = wasted = wasted_ctx = wasted_out = 0
    for s in chats:
        reqs = requests_of([s])
        for r in reqs:
            later = reqs[r["no"]:]
            calls += len(r["calls"])
            failed += len(r["errors"])
            if r["calls"] and len(r["errors"]) == len(r["calls"]):
                wasted += 1
                wasted_ctx += r["ctx"]
                wasted_out += r["usage"].get("output_tokens") or 0
            for i, name, inp in r["calls"]:
                if i in r["errors"]:
                    kind = failure_kind(r["errors"][i])
                    e, size = kinds[kind], r["sizes"].get(i, 0)
                    e[0] += 1
                    e[1] += size
                    e[2] += keep_cost(prices, later, size)
                    keys[(kind, call_label(name, inp))] += 1
    print(f"\n  Failed calls: {failed} of {calls} tool calls ({pct(failed, calls):.0f}%); in {wasted} requests every call failed"
          f" (those requests re-read {fmt(wasted_ctx)} context tokens and wrote {fmt(wasted_out)} output tokens)")
    for kind, (c, size, cost) in sorted(kinds.items(), key=lambda kv: -kv[1][0]):
        top = ", ".join(f"{label} {v}" for (kd, label), v in keys.most_common() if kd == kind)
        print(f"    {c:>4}x  {kind}: results {fmt(size)} = {usd(cost)}  ({top[:150]})")
    if any(k.startswith("exit code") for k in kinds):
        print("    (an exit code is not always a mistake: grep without a match and a check that finds something also exit 1)")


def output_key(name, inp):
    p = inp.get("file_path") or inp.get("notebook_path")
    if p and name != "Read":
        return f"{name} {p.replace(str(ROOT) + '/', '')}"
    return key_of(name, inp)


def audit_output(chats, n):
    """Where output tokens go. The transcript has them per request (thinking apart); within a request the rest is shared out over
    the reply text and the calls by their length. A call's USD = its output tokens + keeping its text in the context."""
    by_kind, by_key, total = Counter(), defaultdict(lambda: [0, 0, 0.0]), 0
    prices = load_prices()[1]
    for r, later in ((r, reqs[r["no"]:]) for reqs in (requests_of([s]) for s in chats) for r in reqs):
        out = r["usage"].get("output_tokens") or 0
        think = min(out, thinking_tokens(r["usage"]))
        total += out
        by_kind["thinking"] += think
        parts = [("reply text", None, r["text"])] + [(name, output_key(name, inp), len(json.dumps(inp, ensure_ascii=False))) for _, name, inp in r["calls"]]
        chars = sum(p[2] for p in parts)
        if not chars:
            by_kind["not attributed"] += out - think
            continue
        out_rate = request_cost(prices[r["model"]], r["usage"])[1]["output"] / out if out and r["model"] in prices else 0
        for name, key, size in parts:
            share = (out - think) * size / chars
            by_kind[name] += share
            if key:
                by_key[key][0] += share
                by_key[key][1] += 1
                by_key[key][2] += share * out_rate + keep_cost(prices, later, share)
    if not total:
        return
    print(f"\n  Output tokens: {fmt(total)} in total, {fmt(total // len(chats))} per session (the dearest family per token; `cost` prices it)")
    print("    by kind: " + ", ".join(f"{k} {fmt(int(v))} ({100 * v / total:.0f}%)" for k, v in by_kind.most_common(8) if v >= 1))
    print("    biggest calls by what was written in them (USD: output + cache write + later cache reads; tokens, calls):")
    for key, (v, c, cost) in sorted(by_key.items(), key=lambda kv: (-kv[1][2], -kv[1][0]))[:n]:
        print(f"    {usd(cost):>7} {fmt(int(v)):>7} {c:>3}x  {key}")


def audit_sessions(n, k, full=False, with_self=False):
    section(f"TRANSCRIPTS (last {k} sessions of this project)")
    chats = pick_chats(k, with_self)
    if not chats:
        print("  no chats to report from", project_memory_dir())
        return
    audit_cadence(with_self)
    models = defaultdict(lambda: [0, 0])  # turns, cache-read tokens
    batch = Counter()  # tool calls in one request: 1, or 2 and more
    by_tool = Counter()
    by_key = defaultdict(lambda: [0, 0, 0])  # tokens, calls, USD
    prices = load_prices()[1]
    reads = defaultdict(list)
    whole_big = []
    total = 0
    turns_total = sum(s["turns"] for s in chats)
    for s in chats:
        reqs = requests_of([s])
        for r in reqs:
            later = reqs[r["no"]:]
            models[r["model"]][0] += 1
            models[r["model"]][1] += r["cache"]
            if batch_calls(r):
                batch[min(len(batch_calls(r)), 2)] += 1
            for i, name, inp in r["calls"]:
                if i not in r["sizes"]:
                    continue
                size = r["sizes"][i]
                by_tool[name] += size
                total += size
                e = by_key[key_of(name, inp)]
                e[0] += size
                e[1] += 1
                e[2] += keep_cost(prices, later, size)
                for p, t, whole in file_reads(name, inp, size):
                    reads[p].append(t)
                    if whole and t > FLAG_TOKENS:
                        whole_big.append((t, p, s["sid"]))
    print(f"  {len(chats)} sessions, {turns_total} model requests = turns ({turns_total // len(chats)} per session), {fmt(total)} tokens of tool results.")
    reads_total = sum(v[1] for v in models.values())
    if reads_total:
        mix = ", ".join(f"{m} {v[0]} turns ({100 * v[0] // max(turns_total, 1)}%, cache-read {100 * v[1] // reads_total}%)"
                        for m, v in sorted(models.items(), key=lambda kv: -kv[1][1]))
        print(f"  Models: {mix}")
        levels = Counter((r["model"], r["effort"]) for r in requests_of(chats))
        print("  Effort: " + ", ".join(f"{m} {e} {v} turns" for (m, e), v in levels.most_common()))
        print(f"  Cache-read tokens (every turn re-reads the whole context): {fmt(reads_total)} in total, {fmt(reads_total // len(chats))} per session,"
              f" {fmt(reads_total // max(turns_total, 1))} per turn on average")
        print("  (a saving of S context tokens is re-read on each later turn: S x turns of the session in cache-read tokens)")
    agents, sub_requests, sub_usd = agent_cost(chats, prices)
    print(f"  Subagents: {agents} started, {sub_requests} requests, {usd(sub_usd)} (not part of the figures around this line)" if agents else "  Subagents: none started")
    with_calls = sum(batch.values())
    if with_calls:
        print(f"  Tool calls per request: {100 * batch[1] // with_calls}% of the requests that call a tool make exactly one call, "
              f"{100 * batch[2] // with_calls}% make two or more (independent calls in one message share one request;"
              " each extra request re-reads the whole context)")
    audit_failures(chats, n)
    audit_output(chats, n)
    print("\n  Tool results by tool:")
    for name, v in by_tool.most_common(8):
        print(f"    {fmt(v):>8}  {name}")
    print("\n  Biggest tool results by USD (one cache write + a cache read by every later request; tokens, calls):")
    missing = {r["model"] for r in requests_of(chats)} - set(prices)
    if missing:
        print("    no price for " + ", ".join(sorted(missing)) + ": their requests count as $0 (add them to tools/token_prices.json)")
    for key, (t, c, cost) in sorted(by_key.items(), key=lambda kv: (-kv[1][2], -kv[1][0]))[:n]:
        print(f"    {usd(cost):>7} {fmt(t):>7} {c:>3}x  {key}")
    if whole_big:
        print("\n  Whole-file reads over 6k tokens, Read or Bash (use java_outline / guide_section / offset+limit):")
        for size, p, sid in sorted(whole_big, reverse=True)[:n]:
            print(f"    {fmt(size):>7}  {p}  (session {sid})")
    rep = [(len(v), sum(v), p) for p, v in reads.items() if len(v) >= 3]
    if rep and full:
        print("\n  Files read 3+ times across the sampled sessions, Read or Bash (reads, tokens; candidates for a CLAUDE.md pointer or a tool):")
        for c, s, p in sorted(rep, reverse=True)[:n]:
            print(f"    {c:>3}x {fmt(s):>7}  {p}")
    noisy = [(t, c, key) for key, (t, c, _) in by_key.items() if key.startswith("Bash") and t / max(c, 1) > 2500]
    if noisy and full:
        print("\n  Bash commands averaging >2.5k tokens of output (wrap in a quiet tool or add | tail / -q):")
        for t, c, key in sorted(noisy, reverse=True)[:n]:
            print(f"    {fmt(t):>7} {c:>3}x  {key}")


COMPACT_AUTO = 400_000  # documented default window on native 1M models (compacts near 367k)
COMPACT_SUMMARY = 10_000  # assumed size of the summary a compaction leaves; the always-loaded context on top of it is measured
COMPACT_STEP = 50_000  # candidate windows are the multiples of this from half a step above the largest restart size to the largest peak


def compact_saving(ctxs, w, price):
    """(compactions, net USD) had one chat (context of each request, in order) compacted at `w`: every request after a compaction
    carries less, minus writing the summary (output) and caching it. Files that must be read again afterwards are not counted."""
    restart = ctxs[0] + COMPACT_SUMMARY
    if w <= restart:
        return 0, 0.0
    done = saved = 0
    for c in ctxs:
        done = max(done, (c - restart) // (w - restart) if c > w else 0)
        saved += min(done * (w - restart), max(c - restart, 0))
    return done, (saved * price["cache_read"] - done * COMPACT_SUMMARY * (price["output"] + price["cache_write_1h"])) / 1e6


def compact_settings():
    """(top-level autoCompactWindow or None, {model: autoCompactWindow}) from ~/.claude and the repo's .claude settings files."""
    top, per = None, {}
    for f in [HOME / ".claude" / "settings.json", ROOT / ".claude" / "settings.json", ROOT / ".claude" / "settings.local.json"]:
        try:
            j = json.loads(f.read_text(encoding="utf-8"))
        except (OSError, ValueError):
            continue
        if isinstance(j.get("autoCompactWindow"), int):
            top = j["autoCompactWindow"]
        for m, v in (j.get("modelSettings") or {}).items():
            if isinstance(v, dict) and isinstance(v.get("autoCompactWindow"), int):
                per[m] = v["autoCompactWindow"]
    return top, per


def quantile(xs, q):
    return xs[max(0, min(len(xs) - 1, int(round(q * (len(xs) - 1)))))]


def audit_window(k, with_self=False):
    section(f"AUTO-COMPACT WINDOW (last {k} sessions of this project)")
    chats = pick_chats(k, with_self, results=False)
    if not chats:
        print("  no transcripts found at", project_memory_dir())
        return
    ctxs = defaultdict(list)  # model -> the contexts of each session's requests, in order
    for s in chats:
        by_model = defaultdict(list)
        for r in s["seq"]:
            if r and r["ctx"] and not r["side"]:
                by_model[r["model"]].append(r["ctx"])
        for m, c in by_model.items():
            ctxs[m].append(c)
    prices = load_prices()[1]
    top, per = compact_settings()
    print("  Peak context of a session = the most tokens one request carried (a session that compacted peaks near its window).")
    print(f"  Set in settings: top-level {fmt(top) if top else 'none'}; per model "
          + (", ".join(f"{m} {fmt(v)}" for m, v in sorted(per.items())) or "none") + f". Default when unset: auto, about {fmt(COMPACT_AUTO)}.")
    for m, runs in sorted(ctxs.items(), key=lambda kv: -len(kv[1])):
        if len(runs) < 5:
            print(f"\n  {m}: {len(runs)} sessions, too few to judge (5 needed)")
            continue
        ps = sorted(max(c) for c in runs)
        win = per.get(m, top)
        eff = win or COMPACT_AUTO
        hit = sum(1 for p in ps if p >= 0.9 * eff)
        p95 = quantile(ps, 0.95)
        share = 100 * hit // len(ps)
        print(f"\n  {m}: {len(ps)} sessions; peak p50 {fmt(quantile(ps, .5))}, p90 {fmt(quantile(ps, .9))}, p95 {fmt(p95)}, max {fmt(ps[-1])}")
        print(f"    window now: {fmt(win) if win else 'auto (~' + fmt(COMPACT_AUTO) + ')'}; {hit} sessions ({share}%) came within 10% of it")
        best = (0.0, None)
        if m not in prices:
            print("    no price for this model in tools/token_prices.json: candidate windows not simulated")
        else:
            reads = sum(sum(c) for c in runs) * prices[m]["cache_read"] / 1e6
            first = (max(c[0] for c in runs) + COMPACT_SUMMARY + COMPACT_STEP // 2) // COMPACT_STEP + 1  # half a step of room to work in
            cands = [w for w in range(first * COMPACT_STEP, ps[-1], COMPACT_STEP) if w < eff]
            print(f"    candidate windows below the largest peak: net USD over these sessions (context reads cost {usd(reads)}; a compaction = a"
                  f" {fmt(COMPACT_SUMMARY)} summary written and cached; files read again afterwards are NOT counted, so this is the best case)")
            if not cands:
                print("      none: the sessions start too large or peak too low for a smaller window")
            for w in cands:
                sims = [compact_saving(c, w, prices[m]) for c in runs]
                net = sum(x[1] for x in sims)
                print(f"      {fmt(w):>6}: {sum(1 for x in sims if x[0]):>3} sessions compact, {sum(x[0] for x in sims):>3} times, net "
                      + (f"saves {usd(net)}" if net >= 0 else f"COSTS {usd(-net)}"))
                best = max(best, (net, w), key=lambda x: x[0])
        sug = int(round(p95 / COMPACT_STEP)) * COMPACT_STEP
        if share > 25 and sug > eff:
            print(f"    verdict: {share}% of sessions reach the window; raising it to about {fmt(sug)} (p95 rounded to 50k) would keep more context"
                  " per session (costs more cache reads, loses less detail).")
        elif best[1] and best[0] >= 0.1 * reads:
            print(f"    verdict: {fmt(best[1])} would save at best {usd(best[0])} ({100 * best[0] / reads:.0f}% of the context reads). Trade-off:"
                  " compacting mid-feature loses exact file contents.")
        else:
            print("    verdict: leave it, no smaller window saves 10% of the context reads.")


PRICES_FILE = ROOT / "tools" / "token_prices.json"
FAMILIES = (("cached", "cached input"), ("input", "input"), ("output", "output"))


def load_prices():
    """(meta dict, {model: rate card}) from tools/token_prices.json; ({}, {}) when missing or broken."""
    try:
        j = json.loads(PRICES_FILE.read_text(encoding="utf-8"))
    except (OSError, ValueError):
        return {}, {}
    return j, j.get("models", {})


def request_cost(p, u):
    """One request's usage dict -> ({family: tokens}, {family: USD}, fresh input tokens).
    cached = cache reads; input = fresh input + cache writes (each at its own rate: 5-minute and 1-hour); output = output tokens."""
    fresh, read, wtot = u.get("input_tokens", 0), u.get("cache_read_input_tokens", 0), u.get("cache_creation_input_tokens", 0)
    cc = u.get("cache_creation") or {}
    w5, w1 = cc.get("ephemeral_5m_input_tokens"), cc.get("ephemeral_1h_input_tokens")
    w5, w1 = (wtot, 0) if w5 is None and w1 is None else (w5 or 0, w1 or 0)  # no split recorded: assume the 5-minute rate
    out = u.get("output_tokens", 0)
    c = p["long"] if p.get("long") and fresh + read + wtot > p.get("long_over", 0) else p
    m = 1e6
    return ({"cached": read, "input": fresh + w5 + w1, "output": out},
            {"cached": read * c["cache_read"] / m, "input": (fresh * c["input"] + w5 * c["cache_write_5m"] + w1 * c["cache_write_1h"]) / m,
             "output": out * c["output"] / m},
            fresh)


def usd(x):
    return f"${x:,.2f}" if abs(x) >= 1 else f"${x:.3f}"


def parse_tokens(s):
    m = re.fullmatch(r"\s*([0-9]*\.?[0-9]+)\s*([kKmM]?)\s*", s)
    if not m:
        raise ValueError(f"bad token count {s!r} (use 500000, 500k or 2.4M)")
    return float(m.group(1)) * {"": 1, "k": 1e3, "m": 1e6}[m.group(2).lower()]


def audit_cache_writes(chats, prices):
    """What the cache writes were: the start of a chat, growth (new results, output, reminders), or a rebuild (the request read back
    under half of the context the one before it carried: another model, an expired cache or a compaction)."""
    kinds, results, output = {k: [0, 0, 0.0] for k in ("start", "growth", "rebuild")}, 0, 0
    why = Counter()
    for s in chats:
        prev = None
        for r in requests_of([s]):
            u, p = r["usage"], prices.get(r["model"])
            if u and p:
                kind = "start" if prev is None else "rebuild" if r["cache"] < 0.5 * prev["ctx"] else "growth"
                e, w = kinds[kind], u.get("cache_creation_input_tokens") or 0
                e[0] += 1
                e[1] += w
                e[2] += request_cost(p, dict(u, input_tokens=0))[1]["input"]
                if kind == "rebuild":
                    why["model switch" if r["model"] != prev["model"] else "expired cache or compaction"] += 1
                elif kind == "growth":
                    results += sum(prev["sizes"].values())
                    output += prev["usage"].get("output_tokens") or 0
            prev = r
    note = {"start": "the first request of a chat: always-loaded context the cache did not hold yet",
            "growth": f"new context: about {fmt(results)} of tool results and {fmt(output)} of output; the rest is reminders, typed text, skills and estimate error",
            "rebuild": "the cache was lost: " + (", ".join(f"{k} {v}" for k, v in why.items()) or "never happened")}
    print("\n  Cache writes (nearly all of the input column), by cause:")
    for kind, (c, w, cost) in kinds.items():
        print(f"    {kind:<8}{c:>5} requests {fmt(w):>8} {usd(cost):>8}  {note[kind]}")


COST_GAP = (-12, 2)  # percent: ours runs a little low (background calls are not in the transcripts; 1.5-9% seen 2026-12-24)


def audit_cost_check(prices):
    """Our USD against the running total Claude Code itself saves (`cost-state` lines), over every chat on this machine that has one.
    A line names its session and when that run began, and a container's main transcript holds copies under its own session id: a
    run belongs to the first chat of any of its sessions that began after it. A chat with several runs keeps the last."""
    total, sids = {}, defaultdict(set)
    for f in transcripts():
        with open(f, encoding="utf-8", errors="replace") as fh:
            for line in fh:
                if '"cost-state"' not in line:
                    continue
                try:
                    o = json.loads(line)
                except ValueError:
                    continue
                if o.get("type") == "cost-state" and o.get("startTime") and o.get("totalCostUSD"):
                    total[o["startTime"]] = max(total.get(o["startTime"], 0), o["totalCostUSD"])
                    sids[o["startTime"]].add((o.get("sessionId") or "")[:8])
    chats, theirs = sorted(load_agents(load_chats(1000, results=False)), key=lambda s: s["start"]), {}
    for t in sorted(total):
        began = datetime.fromtimestamp(t / 1000, timezone.utc).strftime("%Y-%m-%dT%H:%M:%S")
        own = next((i for i, s in enumerate(chats) if s["sid"] in sids[t] and s["start"][:19] >= began), None)
        if own is not None:
            theirs[own] = total[t]
    if not theirs:
        print("\n  Check against Claude Code's own cost record: no record on this machine")
        return
    ours = {}
    for i in theirs:
        row = chat_row(chats[i], prices)
        ours[i] = row["usd"] + row["agent_usd"]
    a, b = sum(ours.values()), sum(theirs.values())
    gap = 100 * (a - b) / b
    each = sorted(100 * (ours[i] - theirs[i]) / theirs[i] for i in theirs)
    ok = COST_GAP[0] <= gap <= COST_GAP[1]
    print(f"\n  Check against Claude Code's own cost record ({len(theirs)} chats, audit chats too): ours {usd(a)}, theirs {usd(b)} = {gap:+.1f}%"
          f" (single chats {each[0]:+.1f}% to {each[-1]:+.1f}%): " + ("OK, a little low is normal (background calls are not in the transcripts)" if ok
          else f"DRIFT, expected {COST_GAP[0]}% to +{COST_GAP[1]}%: check tools/token_prices.json and how requests are counted"))


def audit_cost(k, saved, with_self=False):
    section(f"COST BY TOKEN FAMILY (last {k} sessions, USD at first-party API rates)")
    meta, prices = load_prices()
    if not prices:
        print(f"  {PRICES_FILE.relative_to(ROOT)} missing or unreadable: cannot price anything")
        return
    age = (date.today() - date.fromisoformat(meta["as_of"])).days if meta.get("as_of") else None
    print(f"  Rates: {PRICES_FILE.relative_to(ROOT)}, as of {meta.get('as_of', '?')}" + (f" ({age} days old" + ("; REFRESH: prices may have changed)" if age > 90 else ")") if age is not None else ""))
    chats = pick_chats(k, with_self, results=False)
    if not chats:
        print("  no transcripts found at", project_memory_dir())
        return
    per = defaultdict(lambda: {"req": 0, "tok": Counter(), "usd": Counter(), "fresh": 0})
    unpriced = Counter()
    for r in requests_of(chats):
        m = r["model"]
        if not r["usage"]:
            continue
        if m not in prices:
            unpriced[m] += 1
            continue
        tok, cost, fresh = request_cost(prices[m], r["usage"])
        e = per[m]
        e["req"] += 1
        e["fresh"] += fresh
        e["tok"].update(tok)
        e["usd"].update(cost)
    agents, sub_requests, sub_usd = agent_cost(chats, prices)
    if agents:
        print(f"  Subagents, NOT in the table below: {agents} started, {sub_requests} requests, {usd(sub_usd)}")
    if unpriced:
        print("  NOT PRICED (add them to token_prices.json; left out of every number below): " + ", ".join(f"{m} x{n}" for m, n in unpriced.items()))
    if not per:
        print("  no priced requests in the sample")
        return
    tot_tok, tot_usd, reqs, fresh_all = Counter(), Counter(), 0, 0
    print(f"\n  {'model':<20}{'requests':>9}   " + "   ".join(f"{lab:^17}" for _, lab in FAMILIES) + f"   {'total':>9}")
    print(f"  {'':<20}{'':>9}   " + "   ".join(f"{'tokens':>8} {'USD':>8}" for _ in FAMILIES))
    for m, e in sorted(per.items(), key=lambda kv: -sum(kv[1]["usd"].values())):
        print(f"  {m:<20}{e['req']:>9}   " + "   ".join(f"{fmt(e['tok'][f]):>8} {usd(e['usd'][f]):>8}" for f, _ in FAMILIES) + f"   {usd(sum(e['usd'].values())):>9}")
        tot_tok.update(e["tok"])
        tot_usd.update(e["usd"])
        reqs += e["req"]
        fresh_all += e["fresh"]
    print(f"  {'TOTAL':<20}{reqs:>9}   " + "   ".join(f"{fmt(tot_tok[f]):>8} {usd(tot_usd[f]):>8}" for f, _ in FAMILIES) + f"   {usd(sum(tot_usd.values())):>9}")
    n = len(chats)
    print(f"\n  Per session ({n} sessions): {reqs // n} requests, " + ", ".join(f"{lab} {fmt(tot_tok[f] // n)} = {usd(tot_usd[f] / n)}" for f, lab in FAMILIES)
          + f"; {usd(sum(tot_usd.values()) / n)} in all")
    print("  Per request (average): " + ", ".join(f"{lab} {fmt(tot_tok[f] // max(reqs, 1))}" for f, lab in FAMILIES)
          + f"  (input = {fmt(fresh_all // max(reqs, 1))} fresh + {fmt((tot_tok['input'] - fresh_all) // max(reqs, 1))} written to cache)")
    audit_cache_writes(chats, prices)
    audit_cost_check(prices)
    rate = {f: (tot_usd[f] / tot_tok[f] * 1e6 if tot_tok[f] else 0.0) for f, _ in FAMILIES}
    print("\n  Effective rate at this model mix, USD per million tokens: " + ", ".join(f"{lab} {rate[f]:.3f}" for f, lab in FAMILIES)
          + "\n    (a saved token is worth this much; input blends fresh reads and cache writes at their own rates)")
    print("  How the families move: a CLAUDE.md / memory / skill-description cut of S tokens = S input once (the cache write) + S x (requests per session - 1)"
          " cached input; a tool result of R tokens avoided = R input + R x later requests cached input;"
          " a request avoided = one average request's cached input + input + output (above), plus the output of its calls.")
    if saved:
        print("\n  Saved-token estimates converted at those rates:")
        print(f"  {'label':<22}" + "   ".join(f"{lab:^17}" for _, lab in FAMILIES) + f"   {'total USD':>10}")
        for item in saved:
            label, _, body = item.partition(":")
            if not body:
                label, body = "saved", item
            vals = {f: 0.0 for f, _ in FAMILIES}
            for part in body.split(","):
                key, _, v = part.partition("=")
                key = {"cache": "cached", "cached": "cached", "input": "input", "in": "input", "output": "output", "out": "output"}.get(key.strip().lower())
                if key is None or not v:
                    raise SystemExit(f"bad --saved entry {item!r}: use LABEL:cached=2.4M,input=60k,output=8k")
                vals[key] += parse_tokens(v)
            total = sum(vals[f] * rate[f] / 1e6 for f, _ in FAMILIES)
            print(f"  {label:<22}" + "   ".join(f"{fmt(int(vals[f])):>8} {usd(vals[f] * rate[f] / 1e6):>8}" for f, _ in FAMILIES) + f"   {usd(total):>10}")


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("what", nargs="?", default="all", choices=["context", "files", "guides", "sessions", "batching", "window", "cost", "record", "history", "all"])
    ap.add_argument("-n", type=int, default=12, help="rows per list")
    ap.add_argument("--sessions", type=int, default=12, help="transcripts to scan (batching: cap on sessions after --since, default 200)")
    ap.add_argument("--since", help="batching: count sessions from this moment, UTC ISO (default: when tools/ctx.py was added)")
    ap.add_argument("--saved", nargs="+", metavar="LABEL:cached=N,input=N,output=N", help="cost: convert estimated saved tokens (k / M suffixes) into USD, one row per entry")
    ap.add_argument("--full", action="store_true", help="sessions: also list files read 3+ times and noisy Bash commands")
    ap.add_argument("--with-self", action="store_true", help="sessions, batching, window, cost: also count chats that worked on this audit tool")
    a = ap.parse_args()
    if a.what == "record":
        record()
    if a.what == "history":
        audit_history(a.n)
    if a.what in ("context", "all"):
        audit_context(a.n)
    if a.what in ("files", "all"):
        audit_files(a.n)
    if a.what in ("guides", "all"):
        audit_guides(a.n)
    if a.what in ("sessions", "all"):
        audit_sessions(a.n, a.sessions, a.full, a.with_self)
    if a.what == "batching":
        audit_batching(a.n, a.since, a.sessions if "--sessions" in sys.argv else 200, a.with_self)
    if a.what == "window":
        audit_window(a.sessions if "--sessions" in sys.argv else 300, a.with_self)
    if a.what == "cost":
        audit_cost(a.sessions if "--sessions" in sys.argv else 30, a.saved, a.with_self)
    return 0


if __name__ == "__main__":
    sys.exit(main())

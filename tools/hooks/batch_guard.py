#!/usr/bin/env python3
"""PreToolUse hook: steer tool calls toward the token-saving batched forms (CLAUDE.md "Batch calls").

Reads the hook JSON on stdin and, for a call it wants to redirect, prints a PreToolUse "deny" decision whose reason
tells the model what to do instead. Anything else exits 0 silently (allowed). Standard library only.

Rules (Bash command, or Read/Edit/Write file_path):
  1. A lone `git add` / `git commit` / `git push` (no `&&`, `;` or pipe)        -> chain them in one call, or use /finish
  2. A lone `grep -n ...` / `sed -n 'A,Bp' ...` on a file                      -> tools/grep_ctx.py REGEX PATH [-C N]
  3. Raw `./gradlew build|compileJava|classes|jar`                             -> tools/build_quiet.py [task]
  4. Reading/editing en_us.json, fabrication/yields.json, mineable/pickaxe.json -> lang_find/lang_add, the generator, tag_find/tag_add
  5. `cat` / `sed -n` / `head` / `tail` / `grep -v` printing more than 8 KB of .java / .md / .py text or saved tool output in one
     command (loops and pipes into head, tail, grep -v included), or a Read of over 20 KB of it -> java_src.py, outline + Read a range,
     guide_section.py, plan_section.py
  6. Cloud sessions only: a push to `main`, `git worktree add`, tools/finish_merge.sh -> the session branch and tools/cloud_finish.sh
The text of a here-document does not count (rule 6 aside): a script may name any file.
Escape hatch: put `#single` anywhere in a Bash command to skip rules 1-3 when one lone call is really what is needed (and rule 6
when the user asked for exactly that). For rule 5 it only raises the limit to 20 KB: it was on 37% of all commands and those printed
53% of all output (measured 2026-12-24, 8 chats).
Wired up in .claude/settings.json; documented in guide/testing.md ("Batching hooks").
"""
import glob
import json
import os
import re
import shlex
import sys
from pathlib import Path

BIG_FILES = [
    (re.compile(r"createevenmorerecipes/lang/en_us\.json$"),
     "en_us.json is 3.8 MB: search with `python3 tools/lang_find.py <regex>`, add keys with `python3 tools/lang_add.py KEY=VALUE ...`."),
    (re.compile(r"fabrication/yields\.json$"),
     "yields.json is generated: read the generator script instead (`python3 tools/which_gen.py yields.json`)."),
    (re.compile(r"mineable/pickaxe\.json$"),
     "pickaxe.json is huge: use `python3 tools/tag_find.py <id>` / `python3 tools/tag_add.py <tag> <id> ...`."),
]
BIG_CMD = re.compile(r"\b(cat|head|tail|less|more|sed|awk|nl|bat)\b[^|;&\n]*(en_us\.json|fabrication/yields\.json|mineable/pickaxe\.json)")

CAT_LIMIT = 8000  # bytes, about 3.5k tokens (source runs near 2.2 bytes per token): what one command may leave in the context
SINGLE_LIMIT = 20000  # the same limit for a command with #single
READ_LIMIT = 20000  # a Read without offset/limit of a file larger than this
CAT_TYPES = (".java", ".md", ".py")
SAVED_OUTPUT = "/tool-results/"  # where Claude Code saves an output too big to show: reading it whole undoes that
CAT_SPLIT = re.compile(r"""((?:'[^']*'|"(?:\\.|[^"\\])*"|\\.|(?!&&|\|\||;|\n).)+)""", re.S)  # one shell step; separators inside quotes don't split

GIT_LONE = re.compile(r"^\s*git\s+(add|commit|push)\b")
GREP_N = re.compile(r"^\s*grep\s+(?:-\S*\s+)*-\S*n\S*\s")
SED_N = re.compile(r"^\s*sed\s+-n\s+['\"]?\d+(,\d+)?p")
GRADLE_RAW = re.compile(r"(^|[\s;&|])(\./)?gradlew\s+(?:-\S+\s+)*(build|compileJava|classes|jar)\b")
CLOUD_ONLY = re.compile(r"(?:^|&&|\|\||[;|(\n])\s*(?:git\s+(?:-\S+\s+(?:[^-\s]\S*\s+)?)*push\b[^;&|\n]*[\s:]main(?=\s|$|[;&|)])"
                        r"|git\s+(?:-\S+\s+(?:[^-\s]\S*\s+)?)*worktree\s+add\b|(?:bash\s+)?(?:\S*/)?finish_merge\.sh\s)")
CHAINED = re.compile(r"&&|;|\|\||\||\n")


def deny(reason):
    print(json.dumps({"hookSpecificOutput": {
        "hookEventName": "PreToolUse",
        "permissionDecision": "deny",
        "permissionDecisionReason": reason}}))
    sys.exit(0)


def strip_heredocs(cmd):
    """The command without the text of its here-documents: a script that only names a file prints nothing. A here-document fed to a
    shell stays, its lines are commands."""
    out, lines, i = [], cmd.split("\n"), 0
    while i < len(lines):
        line = lines[i]
        out.append(line)
        i += 1
        if re.search(r"(?:^|[;&|(]\s*)(?:ba|z)?sh\b[^;&|]*<<", line):
            continue
        for _, tag in re.findall(r"(?<!<)<<-?\s*(['\"]?)([A-Za-z_]\w*)\1", line):
            end = next((j for j in range(i, len(lines)) if lines[j].strip() == tag), None)
            if end is not None:
                i = end + 1
    return "\n".join(out)


def sed_lines(script, lines):
    """The lines `sed -n script` prints, for scripts made of `A,Bp` parts whose addresses are numbers, `$` or /regex/."""
    def at(addr, text, n):
        if addr == "$":
            return n == len(lines)
        if addr.isdigit():
            return n == int(addr)
        try:
            return re.search(addr[1:-1].replace("\\/", "/"), text) is not None
        except re.error:
            return False
    one = r"(\d+|\$|/(?:\\.|[^/\\])+/)"
    keep = set()
    for first, last in re.findall(r"(?:^|[;\n])\s*" + one + r"(?:," + one + r")?\s*p", script):
        inside = False
        for n, raw in enumerate(lines, 1):
            text = raw.decode("utf-8", "replace").rstrip("\n")
            if inside:
                keep.add(n)
                inside = not (n >= int(last) if last.isdigit() else at(last, text, n))
            elif at(first, text, n):
                keep.add(n)
                inside = bool(last) and not (last.isdigit() and int(last) <= n)
    return [lines[n - 1] for n in sorted(keep)]


def head_tail(words, lines):
    """What `head` / `tail` leave of `lines`; None for a form this does not understand."""
    m = re.search(r"\s-(?:n\s*)?(\+?)(\d+)(?=\s|$)", " " + " ".join(words[1:]))
    if not m and any(w.startswith("-") for w in words[1:]):
        return None
    n = int(m.group(2)) if m else 10
    if words[0] == "head":
        return lines[:n]
    return lines[max(n - 1, 0):] if m and m.group(1) else lines[-n:] if n else []


def printed_lines(words, path):
    """The lines of `path` that one cat / sed -n / head / tail / grep -v prints; none for a form this does not understand."""
    with open(path, "rb") as fh:
        lines = fh.read().splitlines(True)
    if words[0] in ("cat", "grep"):
        return lines
    if words[0] == "sed":
        return sed_lines(next((w for w in words[1:] if not w.startswith("-")), ""), lines) if "-n" in words else []
    return head_tail(words, lines) or []


def is_filter_out(words):
    """`grep -v`: prints nearly the whole file. Not `-c`, `-l` or `-q`, which print next to nothing."""
    flags = "".join(w[1:] for w in words[1:] if re.match(r"-[A-Za-z]+$", w))
    return words[0] == "grep" and "v" in flags and not set(flags) & set("clqL")


def braces(word):
    m = re.search(r"\{([^{}]*,[^{}]*)\}", word)
    return [w for part in m.group(1).split(",") for w in braces(word[:m.start()] + part + word[m.end():])] if m else [word]


def cat_bytes(cmd, cwd):
    """Bytes of source and notes that the command's cat, sed -n, head, tail and grep -v print. Follows `cd`, `VAR=path`, `for` loops,
    globs and pipes into head, tail or grep -v; any other pipe, a redirection and a path it cannot resolve count as nothing."""
    env = {"HOME": str(Path.home())}
    here = Path(cwd or ".")

    def expand(text):
        return os.path.expanduser(re.sub(r"\$\{?(\w+)\}?", lambda m: env.get(m.group(1), m.group(0)), text))

    total = 0
    for seg in CAT_SPLIT.findall(cmd):
        seg = re.sub(r"2>\s*(/dev/null|&1)", "", seg)
        seg = re.sub(r"^\s*(?:do|then|else)\s+", "", seg)
        try:
            lexer = shlex.shlex(seg, posix=True, punctuation_chars="|<>")
            lexer.whitespace_split = True
            words = list(lexer)
        except ValueError:
            continue
        if not words:
            continue
        stages = [[]]
        for w in words:
            if w == "|":
                stages.append([])
            else:
                stages[-1].append(w)
        first = stages[0]
        if words[0] == "cd" and len(words) > 1:
            here = here / expand(words[1])
        elif words[0] == "for" and len(words) > 3 and words[2] == "in":
            env[words[1]] = " ".join(expand(w) for w in words[3:])
        elif len(words) == 1 and re.match(r"\w+=", words[0]):
            name, value = words[0].split("=", 1)
            env[name] = expand(value)
        elif first and (first[0] in ("cat", "sed", "head", "tail") or is_filter_out(first)) \
                and not any(set(w) <= set("<>") for w in words if w) and all(stages):
            lines = []
            for word in first[1:]:
                for name in (n for w in expand(word).split() for n in braces(w)):
                    for path in glob.glob(str(here / name)):
                        if (path.endswith(CAT_TYPES) or SAVED_OUTPUT in path) and os.path.isfile(path):
                            lines += printed_lines(first, path)
            for stage in stages[1:]:
                if stage[0] in ("head", "tail"):
                    lines = head_tail(stage, lines) or []
                elif not is_filter_out(stage):
                    lines = []
            total += sum(map(len, lines))
    return total


def read_bytes(path, offset, limit):
    with open(path, "rb") as fh:
        lines = fh.read().splitlines(True)
    start = max(int(offset or 1) - 1, 0)
    return sum(map(len, lines[start:start + int(limit)] if limit else lines[start:]))


def check_bash(raw, cwd=None):
    cmd = strip_heredocs(raw)
    m = BIG_CMD.search(cmd)
    if m:
        name = m.group(2)
        for rx, msg in BIG_FILES:
            # BIG_FILES patterns end in the file name; test them against the (possibly shorter) name seen in the command
            if name.endswith(rx.pattern.replace("\\", "").rstrip("$").split("/")[-1]):
                deny("Blocked by batch_guard: " + msg)
    single = "#single" in cmd
    size, limit = cat_bytes(cmd, cwd), SINGLE_LIMIT if single else CAT_LIMIT
    if size > limit:
        deny(f"Blocked by batch_guard: this command would keep {size / 1000:.1f} KB of source in the context for the rest of the session "
             f"(limit {limit // 1000} KB). Print only the methods you need: `java_src.py <Class> -s REGEX`, `java_outline.py` / `py_outline.py` then a line range, "
             "`grep_ctx.py`, `guide_section.py` for guides, `plan_section.py <plan> [N]` for plans."
             + ("" if single else f" If all of it is needed, `#single` raises the limit to {SINGLE_LIMIT // 1000} KB."))
    if single:
        return
    if GRADLE_RAW.search(cmd) and "build_quiet" not in cmd:
        deny("Blocked by batch_guard: use `python3 tools/build_quiet.py [task]` (prints OK or only the javac errors; full log in "
             "build/quiet-build.log). If you really need the raw Gradle output, add `#single` to the command.")
    if os.environ.get("CLAUDE_CODE_REMOTE") == "true" and CLOUD_ONLY.search(raw):
        deny("Blocked by batch_guard: this is a cloud session (guide/cloud.md). Work on the session branch without a worktree and publish "
             "with `tools/cloud_finish.sh \"<title>\" <body file>` (pushes the branch, opens the PR and merges it). "
             "Only if the user asked for exactly this, add `#single`.")
    if not CHAINED.search(cmd.strip()):
        if GIT_LONE.search(cmd):
            deny("Blocked by batch_guard: a lone git step costs a full context re-send per call. Chain the steps in ONE Bash call "
                 "(`git add <paths> && git commit -m ... && git push`), or run /finish. For a single deliberate step add `#single`.")
        if GREP_N.search(cmd) or SED_N.search(cmd):
            deny("Blocked by batch_guard: use `python3 tools/grep_ctx.py REGEX PATH [-C N]` (match + context in one call) instead of "
                 "`grep -n` then `sed -n`. For one deliberate lookup add `#single`.")


def main():
    try:
        data = json.load(sys.stdin)
    except Exception:
        return
    tool = data.get("tool_name", "")
    inp = data.get("tool_input") or {}
    if tool == "Bash":
        check_bash(inp.get("command", "") or "", data.get("cwd"))
    elif tool in ("Read", "Edit", "Write", "NotebookEdit"):
        path = inp.get("file_path", "") or ""
        for rx, msg in BIG_FILES:
            if rx.search(path):
                deny("Blocked by batch_guard: " + msg)
        if tool == "Read" and (path.endswith(CAT_TYPES) or SAVED_OUTPUT in path) and os.path.isfile(path):
            size = read_bytes(path, inp.get("offset"), inp.get("limit"))
            if size > READ_LIMIT:
                deny(f"Blocked by batch_guard: this Read keeps {size // 1000} KB in the context for the rest of the session. "
                     "Use `java_src.py <Class> -s REGEX`, or line ranges from `java_outline.py` / `py_outline.py` (`guide_section.py` for guides) and Read "
                     "with offset and limit. A saved tool output: search it with grep, or rerun the command so that it prints less.")


if __name__ == "__main__":
    main()

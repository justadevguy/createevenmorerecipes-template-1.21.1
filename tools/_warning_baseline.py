"""The accepted long-standing warnings (tools/check_warnings.json): check_all.py fails on any warning that is not in it.

The file maps a finding id to {subject: count}. The subject is the finding's key, else its file, else its message without numbers.
Used by check_all.py only; `python3 tools/check_all.py --accept-warnings` rewrites the file after a full look at the warnings."""

import json
import re
from collections import Counter

from _check_common import TOOLS

FILE = TOOLS / "check_warnings.json"
# Not the code's fault: depends on what this machine has (Create's sources jar is only downloaded by tools/cloud_setup.sh).
MACHINE = {"tab-blockitem"}


def subject(finding):
    return finding.key or finding.file or re.sub(r"\d+", "#", finding.msg)


def _load():
    return json.loads(FILE.read_text()) if FILE.exists() else {}


def count(findings):
    """{finding id: Counter of subjects} of the warnings in `findings` (already without the allowed ones)."""
    out = {}
    for f in findings:
        if f.level == "WARNING" and f.check not in MACHINE:
            out.setdefault(f.check, Counter())[subject(f)] += 1
    return out


def compare(findings):
    """The warnings of `findings` that are not in the file (or occur more often than it says)."""
    accepted, seen, new = _load(), {}, []
    for f in findings:
        if f.level != "WARNING" or f.check in MACHINE:
            continue
        counter = seen.setdefault(f.check, Counter())
        counter[subject(f)] += 1
        if counter[subject(f)] > accepted.get(f.check, {}).get(subject(f), 0):
            new.append(f)
    return new


def stale(findings, prefixes):
    """How many accepted warnings of the checks that ran (their finding id prefixes) no longer occur."""
    now = count(findings)
    return sum(max(0, n - now.get(check, {}).get(subj, 0)) for check, subjects in _load().items()
               if check.startswith(tuple(prefixes)) for subj, n in subjects.items())


def accept(findings):
    data = {check: dict(sorted(c.items())) for check, c in sorted(count(findings).items())}
    FILE.write_text(json.dumps(data, indent=1, ensure_ascii=False) + "\n")
    return sum(sum(c.values()) for c in data.values())

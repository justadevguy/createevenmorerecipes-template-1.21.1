#!/usr/bin/env python3
"""Parses every JSON file under src/main/resources and rejects what Minecraft would reject or silently mangle.

Usage (repo root, standard library only):  python3 tools/check_json.py [--only s] [--changed] [--no-warn]

Errors:
  json-parse      the file is not valid JSON (the game drops the whole recipe / model / lang file)
  json-duplicate  an object with the same key twice (the parser keeps the last one and the first is lost without a
                  warning: the usual result of a hand-edited lang file or tag)
  json-encoding   not UTF-8, or starts with a BOM
"""

import json
import sys

from _check_common import RES, cli, rel

NAME = "check_json"
PREFIXES = ("json",)  # finding ids this check emits (stale-allowlist detection)


def duplicate_keys(pairs):
    seen, dups = {}, []
    for k, v in pairs:
        if k in seen:
            dups.append(k)
        seen[k] = v
    if dups:
        raise DuplicateKeys(dups)
    return seen


class DuplicateKeys(ValueError):
    def __init__(self, keys):
        super().__init__(", ".join(sorted(set(keys))))
        self.keys = keys


def run(ctx):
    for path in ctx.json_files():
        raw = path.read_bytes()
        if raw.startswith(b"\xef\xbb\xbf"):
            ctx.error("json-encoding", "starts with a UTF-8 BOM", file=path)
            raw = raw[3:]
        try:
            text = raw.decode("utf-8")
        except UnicodeDecodeError as e:
            ctx.error("json-encoding", "not UTF-8: %s" % e, file=path)
            continue
        try:
            json.loads(text, object_pairs_hook=duplicate_keys)
        except DuplicateKeys as e:
            ctx.error("json-duplicate", "duplicate key(s): %s" % str(e)[:300], file=path)
        except ValueError as e:
            ctx.error("json-parse", "not valid JSON: %s" % e, file=path)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

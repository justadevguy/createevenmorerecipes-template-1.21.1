#!/usr/bin/env python3
"""Parses every JSON file under src/main/resources and rejects what Minecraft would reject or silently mangle.

Usage (repo root, standard library only):  python3 tools/check_json.py [--only s] [--changed] [--no-warn]

Errors:
  json-parse      the file is not valid JSON (the game drops the whole recipe / model / lang file)
  json-duplicate  an object with the same key twice (the parser keeps the last one and the first is lost without a
                  warning: the usual result of a hand-edited lang file or tag)
  json-encoding   not UTF-8, or starts with a BOM
"""

import sys

from _check_common import cli

NAME = "check_json"
PREFIXES = ("json",)  # finding ids this check emits (stale-allowlist detection)


def run(ctx):
    for path in ctx.json_files():
        for check, msg in ctx.json_problems(path):  # found while Ctx parsed the file, so nothing is read twice
            ctx.error(check, msg, file=path)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

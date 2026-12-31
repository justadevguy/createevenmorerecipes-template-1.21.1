#!/usr/bin/env python3
"""Checks the lang file (assets/createevenmorerecipes/lang/en_us.json) against the data, the models and the Java code.

Usage (repo root, standard library only):  python3 tools/check_lang.py [--only s] [--changed] [--no-warn]

(check_assets.py already checks that the file parses, that no value has a bare %, and that every item model has a name.)

Errors:
  lang-key      an advancement `translate` key (title, description) missing from lang; an advancement `parent` that has
                no file; a Java string literal naming a complete `createevenmorerecipes.*` / `*.createevenmorerecipes.*`
                lang key that does not exist
  lang-tooltip  `<id>.tooltip.conditionN` without `behaviourN` (or the reverse), N not 1..k, or conditions without
                `.tooltip.summary` (Create's shift-tooltip shows nothing or garbage)
  lang-format   mixed `%s` and `%1$s` placeholders in one value, `%d` / `%f` (the game only formats %s), a non-string value
  lang-args     `Component.translatable("key", ...)` passes more or fewer values than the text has `%s`: with fewer the game
                shows the raw `%s` (keys built at run time are not seen)
Warnings:
  lang-orphan   an `item.` / `block.` key for an id with no item model or blockstate (a stale key after a rename)
  lang-space    a value that is empty or has a doubled space inside
"""

import json
import re
import sys

from _check_common import ASSETS, DATA, MOD, cli, rel

NAME = "check_lang"
PREFIXES = ("lang-",)  # finding ids this check emits (stale-allowlist detection)

KEY_LITERAL = re.compile(r'"((?:[a-z_]+\.)?createevenmorerecipes\.[a-z0-9_.]*[a-z0-9_])"')


TRANSLATABLE = re.compile(r'Component\.translatable\(\s*"([a-z0-9_.]+)"\s*([,)])')


def count_args(text, pos):
    """Arguments from `pos` to the bracket that closes the call; None when they cannot be counted (an array passed on)."""
    depth, commas, start, quote = 1, 0, pos, False
    while pos < len(text):
        c = text[pos]
        if quote:
            if c == "\\":
                pos += 1
            elif c == '"':
                quote = False
        elif c == '"':
            quote = True
        elif c in "([{":
            depth += 1
        elif c in ")]}":
            depth -= 1
            if depth == 0:
                only = text[start:pos].strip()
                return None if not commas and (only in ("args", "arguments") or only.startswith("new Object[]")) else commas + 1
        elif c == "," and depth == 1:
            commas += 1
        pos += 1
    return None


def advancement_keys(node):
    if isinstance(node, dict):
        for k, v in node.items():
            if k == "translate" and isinstance(v, str):
                yield v
            else:
                yield from advancement_keys(v)
    elif isinstance(node, list):
        for v in node:
            yield from advancement_keys(v)


def run(ctx):
    lang = ctx.lang()

    # Advancements: titles, descriptions, parents.
    adv_dir = DATA / "advancement"
    adv_ids = {p.relative_to(adv_dir).with_suffix("").as_posix() for p in adv_dir.rglob("*.json")}
    for p in sorted(adv_dir.rglob("*.json")):
        data = ctx.load(p)
        if not isinstance(data, dict):
            continue
        for key in advancement_keys(data.get("display", {})):
            if key not in lang:
                ctx.error("lang-key", "advancement text %s is not in lang" % key, file=p)
        parent = data.get("parent")
        if isinstance(parent, str) and parent.startswith(MOD + ":") and parent[len(MOD) + 1:] not in adv_ids:
            ctx.error("lang-key", "parent %s has no advancement file" % parent, file=p)

    # Complete lang keys named in Java.
    for path, text in ctx.java_files().items():
        for m in KEY_LITERAL.finditer(text):
            key = m.group(1)
            if key in lang:
                continue
            # A partial key (a prefix a loop extends) ends right before a `" +` or `.formatted(`; skip those.
            tail = text[m.end():m.end() + 12]
            if re.match(r"\s*\+", tail) or ".formatted" in text[m.end():m.end() + 14]:
                continue
            ctx.error("lang-key", "Java names lang key %s, which does not exist" % key, file=path)

    # The values a Java call passes against the %s in the text.
    for path, text in ctx.java_files().items():
        for m in TRANSLATABLE.finditer(text):
            value = lang.get(m.group(1))
            if not isinstance(value, str):
                continue
            given = 0 if m.group(2) == ")" else count_args(text, m.end())
            plain = value.replace("%%", "")
            wanted = max([plain.count("%s")] + [int(n) for n in re.findall(r"%(\d+)\$s", plain)])
            if given is not None and given != wanted:
                ctx.error("lang-args", "%s takes %d value(s) but Java passes %d (%s): %r" % (
                    m.group(1), wanted, given, "the game shows the raw %s" if given < wanted else "one is never shown", value[:60]),
                    file=path, key=m.group(1))

    # Create's tooltip layout.
    stems = {}
    for key in lang:
        m = re.fullmatch(r"(.*\.tooltip)\.(summary|condition(\d+)|behaviour(\d+))", key)
        if m:
            entry = stems.setdefault(m.group(1), {"summary": False, "condition": set(), "behaviour": set()})
            if m.group(2) == "summary":
                entry["summary"] = True
            elif m.group(3):
                entry["condition"].add(int(m.group(3)))
            else:
                entry["behaviour"].add(int(m.group(4)))
    for stem, e in sorted(stems.items()):
        if e["condition"] != e["behaviour"]:
            ctx.error("lang-tooltip", "%s: conditions %s but behaviours %s" % (stem, sorted(e["condition"]), sorted(e["behaviour"])),
                      file=ASSETS / "lang/en_us.json", key=stem)
        n = len(e["condition"])
        if e["condition"] and e["condition"] != set(range(1, n + 1)):
            ctx.error("lang-tooltip", "%s: condition numbers %s are not 1..%d" % (stem, sorted(e["condition"]), n),
                      file=ASSETS / "lang/en_us.json", key=stem)
        if e["condition"] and not e["summary"]:
            ctx.error("lang-tooltip", "%s has conditions but no .summary" % stem, file=ASSETS / "lang/en_us.json", key=stem)

    # Values.
    for key, value in lang.items():
        if not isinstance(value, str):
            ctx.error("lang-format", "%s is not a string" % key, file=ASSETS / "lang/en_us.json", key=key)
            continue
        if re.search(r"(?<!%)%[-#+ 0,(]*\d*[df]", re.sub(r"%%", "", value)):
            ctx.error("lang-format", "%s uses %%d / %%f (the game only formats %%s)" % key, file=ASSETS / "lang/en_us.json", key=key)
        if re.search(r"(?<!%)%s", value) and re.search(r"%\d+\$s", value):
            ctx.error("lang-format", "%s mixes %%s and %%1$s" % key, file=ASSETS / "lang/en_us.json", key=key)
        if value == "" or "  " in value.strip():  # leading / trailing spaces are deliberate (fragments joined in code)
            ctx.warn("lang-space", "%s has an empty value or stray spaces: %r" % (key, value[:40]), file=ASSETS / "lang/en_us.json", key=key)

    # Stale name keys.
    for key in lang:
        m = re.fullmatch(r"(item|block)\.%s\.([a-z0-9_]+)" % MOD, key)
        if not m:
            continue
        kind, ident = m.groups()
        if not (ctx.own_item_exists(ident) or ident in ctx.fluids() or ident in ctx.java_literals()):
            ctx.warn("lang-orphan", "%s: no item model, blockstate or Java literal for %s" % (key, ident),
                     file=ASSETS / "lang/en_us.json", key=key)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

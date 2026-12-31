#!/usr/bin/env python3
"""Finds blocks whose model is not a full cube but whose registration lacks `.noOcclusion()`, standard library only.

Usage (repo root):  python3 tools/check_occlusion.py [--only s] [--changed] [--no-warn]

Without `.noOcclusion()` the game treats the block as an opaque cube: neighbouring faces next to it are culled, so a
smaller model (Hot Blast Stove, a pipe, a slab-like machine) shows a hole through which the sky / void is visible.

Errors:
  occ-missing  a blockstate whose models (parents followed) have no element covering the whole 16x16x16 cube, for a block
               registered with `BlockKit.block` / `registerBlock` / `registerSimpleBlock` / `register` whose Properties do not contain
               `noOcclusion`, `ofFullCopy` / `ofLegacyCopy` / `copy(` (copies from another block), `forceSolidOff` or `Properties.of`
               built by a helper (a call such as `props(...)`). Blocks whose Block class calls `noOcclusion()` itself are fine.
Fix: add `.noOcclusion()` (and `.isViewBlocking((s, l, p) -> false)` etc. only if needed); if the model really is a cube
shape drawn with several elements, add the block to `occ-missing` in tools/check_allow.json.
"""

import re
import sys

from _check_common import ASSETS, JAVA, cli

NAME = "check_occlusion"
PREFIXES = ("occ-",)
MODELS = ASSETS / "models"
REG = re.compile(r'(?:registerBlock|BlockKit\s*\.\s*block|registerSimpleBlock|BLOCKS\s*\.\s*register)\(\s*"([a-z0-9_]+)"')


def model_path(ref):
    ref = ref.split(":", 1)[-1] if ref.startswith("createevenmorerecipes:") else ref
    return None if ":" in ref else MODELS / (ref + ".json")


def is_full(ctx, ref, seen=()):
    """True when the model has a full-cube element, or cannot be judged (vanilla / missing / no elements)."""
    path = model_path(ref)
    if path is None or not path.exists() or ref in seen:
        return True
    data = ctx.load(path)
    if not isinstance(data, dict):
        return True
    elements = data.get("elements")
    if elements is None:
        return is_full(ctx, data["parent"], seen + (ref,)) if "parent" in data else True
    for e in elements:
        if list(map(float, e.get("from", []))) == [0, 0, 0] and list(map(float, e.get("to", []))) == [16, 16, 16]:
            return True
    return not elements


def state_models(data):
    out = []
    for v in (data.get("variants") or {}).values():
        for m in (v if isinstance(v, list) else [v]):
            out.append(m["model"])
    for part in data.get("multipart") or []:
        a = part.get("apply")
        for m in (a if isinstance(a, list) else [a]):
            out.append(m["model"])
    return out


def statements(text):
    """name -> registration statement text (up to the closing `;`)."""
    out = {}
    for m in REG.finditer(text):
        end = text.find(";", m.end())
        out[m.group(1)] = text[m.start():end if end > 0 else len(text)]
    return out


PROPS_DECL = re.compile(r"static\s+(?:final\s+)?(?:[\w.]+\.)?Properties\s+(\w+)\b")
MEMBER_START = re.compile(r"\n    (?:@\w+\s+)?(?:private |public |protected )?(?:static |final )")


def occluding_helpers(texts):
    """Names of every static helper / constant returning Properties (any file) whose body mentions noOcclusion (up to the
    next member). One pass over the sources; helper_ok then only looks names up."""
    ok = set()
    for text in texts:
        for d in PROPS_DECL.finditer(text):
            body = text[d.end():d.end() + 900]
            nxt = MEMBER_START.search(body)
            if "noOcclusion" in (body[:nxt.start()] if nxt else body):
                ok.add(d.group(1))
    return ok


def helper_ok(ok_names, stmt):
    """True when a static helper method or constant (any file) used by the statement, returning / holding Properties,
    mentions noOcclusion in its body."""
    names = set(re.findall(r"\b([a-z][A-Za-z0-9_]*)\(", stmt)) | set(re.findall(r"\b([A-Z][A-Z0-9_]{2,})\b", stmt))
    return not names.isdisjoint(ok_names)


def run(ctx):
    regs = {}
    files = ctx.java_files()
    ok_names = occluding_helpers(files.values())
    for f, text in files.items():
        for name, stmt in statements(text).items():
            regs[name] = (f, stmt, text)
    for bs in sorted((ASSETS / "blockstates").glob("*.json")):
        name = bs.stem
        if name not in regs:
            continue
        data = ctx.load(bs)
        if not isinstance(data, dict):
            continue
        models = state_models(data)
        if not models or any(is_full(ctx, m) for m in models):
            continue
        f, stmt, text = regs[name]
        if re.search(r"noOcclusion|forceSolidOff", stmt):
            continue
        if helper_ok(ok_names, stmt):
            continue
        cls = re.search(r"(?:registerBlock|BlockKit\s*\.\s*block)\(\s*\"[a-z0-9_]+\"\s*,\s*([A-Za-z0-9_]+)::new", stmt)
        if cls:
            src = next((t for j, t in files.items() if j.endswith("/" + cls.group(1) + ".java")), None)
            if src and "noOcclusion" in src:
                continue
        ctx.error("occ-missing", "%s: model is not a full cube but the registration has no .noOcclusion() "
                  "(neighbouring faces get culled: sky shows through)" % name, file=f, key=name)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

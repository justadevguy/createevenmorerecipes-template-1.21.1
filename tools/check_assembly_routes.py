#!/usr/bin/env python3
"""Checks that two sequenced assemblies never start the same way, standard library only.

Usage (repo root):  python3 tools/check_assembly_routes.py [--only s] [--changed] [--no-warn]

Create picks the sequenced assembly of an item at its FIRST step: the first recipe whose base ingredient accepts the item
and whose first step accepts the held item / fluid / tool wins, and the half-built item then remembers that recipe. Two
recipes for overlapping base ingredients that open with the same step therefore hide each other: the player who wants the
Steel route is silently put on the Gold Wire route (this shipped in Hardware: the Parallel and Logistics Mechanism routes
opened like their originals).

Errors:
  asm-first-step   two own `create:sequenced_assembly` recipes whose base ingredients overlap (the same item or tag, or an
                   item inside the other's own tag) open with the same step (same type and, for deploying and filling,
                   an overlapping ingredient). Give one of them a different first step (reorder its sequence).
Not seen: overlaps through a tag of another mod (`c:...`) against a different tag or item, and Create's own recipes.
"""

import json
import sys

from _check_common import DATA, MOD, cli

NAME = "check_assembly_routes"
PREFIXES = ("asm-",)

_tag_cache = {}


def tag_items(tag):
    """Item ids of one of our own item tags (nested `#tag` entries followed), or None for a tag we do not own."""
    if not tag.startswith(MOD + ":"):
        return None
    if tag in _tag_cache:
        return _tag_cache[tag]
    _tag_cache[tag] = set()  # cycle guard
    path = DATA / "tags" / "item" / (tag[len(MOD) + 1:] + ".json")
    if not path.exists():
        _tag_cache[tag] = None
        return None
    items = set()
    for entry in json.loads(path.read_text(encoding="utf-8")).get("values", []):
        entry = entry["id"] if isinstance(entry, dict) else entry
        if entry.startswith("#"):
            inner = tag_items(entry[1:])
            if inner is None:
                _tag_cache[tag] = None
                return None
            items |= inner
        else:
            items.add(entry)
    _tag_cache[tag] = items
    return items


def key_of(ing):
    """('item', id) / ('tag', id) / ('fluid', id) / ('other', json) of one ingredient."""
    if not isinstance(ing, dict):
        return ("other", json.dumps(ing, sort_keys=True))
    if "item" in ing:
        return ("item", ing["item"])
    if "tag" in ing:
        return ("tag", ing["tag"])
    if "fluid" in ing:
        return ("fluid", ing["fluid"])
    if "fluid_tag" in ing:
        return ("fluid_tag", ing["fluid_tag"])
    return ("other", json.dumps(ing, sort_keys=True))


def overlap(a, b):
    """True when ingredients `a` and `b` can accept the same thing (conservative: an unknown tag only matches itself)."""
    ka, kb = key_of(a), key_of(b)
    if ka == kb:
        return True
    for x, y in ((ka, kb), (kb, ka)):
        if x[0] == "item" and y[0] == "tag":
            items = tag_items(y[1])
            if items and x[1] in items:
                return True
    if ka[0] == "tag" and kb[0] == "tag":
        ia, ib = tag_items(ka[1]), tag_items(kb[1])
        return bool(ia and ib and ia & ib)
    return False


def first_step(recipe):
    """(type, held ingredient or None) of the recipe's first step."""
    step = recipe["sequence"][0]
    ingredients = step.get("ingredients", [])
    return step["type"], ingredients[1] if len(ingredients) > 1 else None


def same_step(a, b):
    (ta, ia), (tb, ib) = first_step(a), first_step(b)
    if ta != tb:
        return False
    return ia is None or ib is None or overlap(ia, ib)


def run(ctx):
    recipes = [(path, data) for path, data in ctx.recipes()
               if data.get("type") == "create:sequenced_assembly" and data.get("sequence")]
    for i, (pa, a) in enumerate(recipes):
        for pb, b in recipes[i + 1:]:
            if overlap(a.get("ingredient"), b.get("ingredient")) and same_step(a, b):
                ctx.error("asm-first-step", "%s and %s both open with the same step (%s): Create picks one of them for every item "
                          "and the other is unreachable; give one a different first step (reorder its sequence)"
                          % (pa, pb, first_step(a)[0].split(":")[-1]), file=pa, key=pa)


if __name__ == "__main__":
    sys.exit(cli(NAME, run))

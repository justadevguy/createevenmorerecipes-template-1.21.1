"""Helpers shared by the Frontier + Workshop expansion generators (`tools/frontier2/gen_f2_*.py`): the Culinary helpers (JSON writing,
tag appending, the lang block) plus recipe and advancement builders."""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "culinary"))
from culinary_common import ASSETS, DATA, LANG, MOD, MODID_DATA, append_tag, asset, item_tag, mod, write_json, write_lang  # noqa: E402,F401

RECIPES = MODID_DATA / "recipe"


def item(i):
    """Ingredient JSON for an item id ('x:y'), a tag ('#x:y') or a bare mod id."""
    if i.startswith("#"):
        return {"tag": i[1:]}
    return {"item": i if ":" in i else mod(i)}


def fluid(i, amount):
    return {"type": "neoforge:single", "fluid": i if ":" in i else mod(i), "amount": amount}


def result(i, count=1):
    r = {"id": i if ":" in i else mod(i)}
    if count != 1:
        r["count"] = count
    return r


def fresult(i, amount):
    return {"id": i if ":" in i else mod(i), "amount": amount}


def recipe(path, data):
    write_json(RECIPES / (path + ".json"), data)


def processing(rtype, path, ingredients, results, time=None, heat=None):
    """A Create-style processing recipe; `ingredients` already in JSON form (a count is a repeated entry)."""
    data = {"type": rtype, "ingredients": ingredients, "results": results}
    if heat:
        data["heat_requirement"] = heat
    if time:
        data["processing_time"] = time
    recipe(path, data)


def jid(i):
    """Full id of an item or block."""
    return i if ":" in i else mod(i)


def build_advancements(tree, background=None):
    """Writes `advancement/frontier2/<id>.json` for every entry of `tree` and returns their lang keys.
    Entry: (id, parent or None, kind "own" (any item) | "place" (any block) | "all" (hold every item) | "stack" (a full stack of any
    item), items (str or list; the first is the icon), frame, title, description).
    The root (parent None) gets `background`."""
    out = MODID_DATA / "advancement/frontier2"
    out.mkdir(parents=True, exist_ok=True)
    lang = {}
    for adv_id, parent, kind, items, frame, title, desc in tree:
        items = items if isinstance(items, list) else [items]
        crit = {}
        for i in items:
            if kind == "stack":
                crit[i] = {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": jid(i), "count": {"min": 64}}]}}
            elif kind == "place":
                crit[i] = {"trigger": "minecraft:placed_block", "conditions": {"location": [
                    {"condition": "minecraft:block_state_property", "block": jid(i)}]}}
            else:
                crit[i] = {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": jid(i)}]}}
        data = {
            "display": {
                "icon": {"id": jid(items[0])},
                "title": {"translate": "advancements.%s.frontier2.%s.title" % (MOD, adv_id)},
                "description": {"translate": "advancements.%s.frontier2.%s.description" % (MOD, adv_id)},
                "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False,
            },
            "criteria": crit,
            "requirements": [[c] for c in crit] if kind == "all" else [list(crit)],
        }
        if parent:
            data["parent"] = "%s:frontier2/%s" % (MOD, parent)
        elif background:
            data["display"]["background"] = background
        (out / ("%s.json" % adv_id)).write_text(json.dumps(data, indent=2) + "\n")
        lang["advancements.%s.frontier2.%s.title" % (MOD, adv_id)] = title
        lang["advancements.%s.frontier2.%s.description" % (MOD, adv_id)] = desc
    return lang

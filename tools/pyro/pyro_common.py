"""Helpers shared by the Pyro update generators (`tools/pyro/gen_pyro_<chat>.py`): the Frontier 2 helpers (JSON writing, tag appending,
recipe builders) plus an advancement builder for the `pyro/` tree and a merge for the furnace fuel data map."""

import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent / "frontier2"))
from f2_common import (ASSETS, DATA, LANG, MOD, MODID_DATA, append_tag, asset, fluid, fresult, item, jid, mod, processing,  # noqa: E402,F401
                       recipe, result, write_json, write_lang)

FURNACE_FUELS = DATA / "neoforge/data_maps/item/furnace_fuels.json"


def merge_fuels(burn_times):
    """Sets `{item id: burn ticks}` in the NeoForge furnace fuel data map (existing entries stay, ours are replaced in place)."""
    data = json.loads(FURNACE_FUELS.read_text(encoding="utf-8"))
    for ident, ticks in burn_times.items():
        data["values"][jid(ident)] = {"burn_time": ticks}
    write_json(FURNACE_FUELS, data)


def build_advancements(tree, background=None):
    """Writes `advancement/pyro/<id>.json` for every entry of `tree` and returns their lang keys.
    Entry: (id, parent or None, kind "own" (any item) | "place" (any block) | "all" (hold every item), items (str or list; the first
    is the icon), frame, title, description). The root (parent None) gets `background`."""
    out = MODID_DATA / "advancement/pyro"
    out.mkdir(parents=True, exist_ok=True)
    lang = {}
    for adv_id, parent, kind, items, frame, title, desc in tree:
        items = items if isinstance(items, list) else [items]
        crit = {}
        for i in items:
            if kind == "place":
                crit[i] = {"trigger": "minecraft:placed_block", "conditions": {"location": [
                    {"condition": "minecraft:block_state_property", "block": jid(i)}]}}
            else:
                crit[i] = {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": jid(i)}]}}
        data = {
            "display": {
                "icon": {"id": jid(items[0])},
                "title": {"translate": "advancements.%s.pyro.%s.title" % (MOD, adv_id)},
                "description": {"translate": "advancements.%s.pyro.%s.description" % (MOD, adv_id)},
                "frame": frame, "show_toast": True, "announce_to_chat": True, "hidden": False,
            },
            "criteria": crit,
            "requirements": [[c] for c in crit] if kind == "all" else [list(crit)],
        }
        if parent:
            data["parent"] = "%s:pyro/%s" % (MOD, parent)
        elif background:
            data["display"]["background"] = background
        (out / ("%s.json" % adv_id)).write_text(json.dumps(data, indent=2) + "\n")
        lang["advancements.%s.pyro.%s.title" % (MOD, adv_id)] = title
        lang["advancements.%s.pyro.%s.description" % (MOD, adv_id)] = desc
    return lang

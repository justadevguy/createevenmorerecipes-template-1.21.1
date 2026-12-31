#!/usr/bin/env python3
"""Generates the Control Room (Oil Expansion chat 10): assets, recipe, loot, tags, lang, advancement. Never hand-edit
them. Usage (from the repo root, needs Pillow): python3 tools/fluids/gen_scale.py

The Java is fluids/scale/. The rest of chat 10 is table entries: machines_table, items_table, fluids_table, towers_table
and multiblocks_table (the Catalytic Cracker's Spent Catalyst: tools/oilworks/gen_ow_units.py).
"""

import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g
from gen_drilling import STEEL
from gen_heavy import TEX, banded, tex

K = g.MOD + ".control_room."
UID = "control_room"
LANG = {
    "block.%s.%s" % (g.MOD, UID): "Control Room",
    K + "linked": "Linked, %s machines on this Control Room",
    K + "unlinked": "Unlinked, %s machines left",
    K + "full": "A Control Room watches at most %s machines",
    K + "nothing": "Nothing linked",
    K + "line": "%s: %s",
    K + "state.running": "Running",
    K + "state.starved": "Starved",
    K + "state.blocked": "Blocked",
    K + "state.needs": "Missing heat, power or catalyst",
    K + "state.paused": "Paused",
    K + "state.gone": "Gone",
}


def blended_distilling():
    """The Distillation Column gets 15% more out of Blended Crude than out of Crude Oil."""
    folder = g.RECIPES / "distilling/fluids"
    recipe = json.loads((folder / "crude_oil.json").read_text(encoding="utf-8"))
    recipe["ingredients"] = [g.fluid("blended_crude", 1000)]
    for result in recipe["results"]:
        if "amount" in result:
            result["amount"] = int(result["amount"] * 1.15)
    g.write_json(g.RECIPES / "distilling/oil_expansion/blended_crude.json", recipe)


def main():
    blended_distilling()
    banded(STEEL, UID, (60, 200, 120)).save(g.ASSETS / "textures" / TEX / "scale_control_room.png")
    g.write_model("block/%s/block" % UID, {
        "parent": "minecraft:block/block",
        "textures": {"all": tex("scale_control_room"), "particle": tex("scale_control_room")},
        "elements": [g.box(a, b, "#all") for a, b in
                     (((0, 0, 0), (16, 6, 16)), ((2, 6, 2), (14, 13, 14)), ((0, 13, 0), (16, 16, 16)))]})
    g.cube_blockstate(UID)
    g.block_item(UID)
    g.loot(UID)
    g.tag("minecraft:block/mineable/pickaxe", [UID])
    g.shaped("crafting/oil_expansion/" + UID, ["PEP", "GMG", "PPP"],
             {"P": "#%s:gated/plates/steel" % g.MOD, "E": "create:display_link", "G": "minecraft:glass",
              "M": "create:precision_mechanism"}, UID)
    lang = dict(LANG)
    lang.update(g.tooltip("block.%s.%s" % (g.MOD, UID), "Shows which step of a _line_ is starved or blocked.",
                          ("Used on a machine", "Links it, up to _16_ machines, before the room is placed."),
                          ("With goggles", "Lists each machine and its _state_.")))
    lang.update(g.info(UID, "Use the Control Room item on up to 16 machines, then place it within 64 blocks (sneak to "
                            "place against a machine). Goggles and a Display Link list what each one is doing; a "
                            "comparator reads how many need attention."))
    lang.update(g.advancement("oil_expansion/mission_control", UID, "oil_expansion/crumbs", "Mission Control",
                              "Build a Control Room"))
    g.lang(lang)


if __name__ == "__main__":
    main()

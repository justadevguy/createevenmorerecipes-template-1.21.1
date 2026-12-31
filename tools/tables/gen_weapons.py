"""Weapons and tools from weapons_table.py: run `python3 tools/tables/gen_weapons.py` after editing the table."""
import json
import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
sys.path.insert(0, str(HERE))
import genlib as g
import item_hooks
from tables_common import Owned
from weapons_table import SETS
from icons_table import SHAPES
import icons

M = g.MOD
JAVA = g.ROOT / "src/main/java/com/more_recipes/even_more_recipes/weaponkit/GeneratedWeapons.java"
KEYS = {"names", "set", "name", "material", "pieces", "durability", "speed", "bonus", "enchant", "colours", "mines", "fireproof",
        "stick", "craft", "on_hit", "about", "hooks"}
HITS = {"effect": "sii", "knockback": "n", "fire": "i", "chill": "i", "lifesteal": "n", "bonus": "sn"}
# piece -> (recipe pattern: M material, S stick), item tags
PIECES = {"hammer": ([" M ", " S ", " S "], ["swords"]), "shield": (["MSM", "MMM", " M "], []),
          "scythe": (["MMM", " SM", "S  "], ["swords"]), "flail": (["MM ", "MS ", "  S"], ["swords"]),
          "sword": (["M", "M", "S"], ["swords"]), "cleaver": (["MM", "MM", " S"], ["swords"]), "dagger": (["M", "S"], ["swords"]),
          "pickaxe": (["MMM", " S ", " S "], ["pickaxes"]), "axe": (["MM", "MS", " S"], ["axes"]),
          "shovel": (["M", "S", "S"], ["shovels"]), "hoe": (["MM", " S", " S"], ["hoes"])}
# 16x16 art: the head's pixels as (x, y); the handle is drawn under it from the lower left
HEADS = {
    "hammer": [(x, y) for x in range(16) for y in range(16) if -3 <= x - y - 6 <= 3 and 11 <= x + y <= 17 and x >= 6],
    # a ball of four flukes on a chain above the grip
    "flail": [(x, y) for x in range(9, 15) for y in range(1, 7) if abs(x - 11.5) + abs(y - 3.5) <= 3.5] + [(8, 7), (9, 6)],
    "sword": [(x, y) for x in range(16) for y in range(16) if 0 <= x + y - 14 <= 2 and x >= 6 and y <= 9],
    "cleaver": [(x, y) for x in range(16) for y in range(16) if -3 <= x + y - 14 <= 2 and x - y >= -2 and x >= 6 and y <= 8],
    "scythe": [(x, 2) for x in range(5, 13)] + [(x, 3) for x in range(3, 13)] + [(x, 4) for x in (2, 3, 4, 5, 6, 11, 12)]
    + [(2, 5), (3, 5), (1, 5), (1, 6), (1, 7)],
    "dagger": [(x, y) for x in range(16) for y in range(16) if 0 <= x + y - 14 <= 2 and 6 <= x <= 11],
    "pickaxe": [(x, 2) for x in range(6, 10)] + [(x, 3) for x in range(4, 13)] + [(x, 4) for x in range(10, 13)]
    + [(x, y) for x in (12, 13) for y in range(5, 10)] + [(11, 5), (12, 10)],
    "axe": [(x, y) for x in range(7, 14) for y in range(1, 8) if x - y >= 2 and x + y <= 17 and x + y >= 10],
    "shovel": [(x, y) for x in range(9, 15) for y in range(1, 7) if 13 <= x + y <= 17 and 5 <= x - y <= 11],
    "hoe": [(6, 3), (7, 2), (8, 2), (9, 2), (10, 2), (11, 2), (11, 3), (12, 3), (7, 3), (8, 3), (9, 3), (10, 3), (12, 4)],
}
HANDLE = {"hammer": 9, "dagger": 5, "sword": 5, "cleaver": 6, "scythe": 10, "flail": 6}


def art(piece, dark, light):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    wood, edge = (112, 80, 44), (68, 46, 24)
    length = HANDLE.get(piece, 10)
    for i in range(length):
        x, y = 2 + i, 13 - i
        g.rect(img, x, y, x + 1, y + 1, wood)
        g.rect(img, x + 1, y, x + 2, y + 1, edge)
    if piece in HANDLE:  # the crossguard
        cx, cy = 2 + length - 1, 13 - length + 1
        for d in (-2, -1, 0, 1, 2):
            g.rect(img, cx + d, cy + d, cx + d + 1, cy + d + 1, g.shade(dark, 0.8))
    head = set(HEADS[piece])
    middle = tuple((a + b) // 2 for a, b in zip(dark, light))
    for x, y in head:
        colour = light if (x, y - 1) not in head or (x - 1, y) not in head else dark if (x + 1, y) not in head \
            or (x, y + 1) not in head else middle
        g.rect(img, x, y, x + 1, y + 1, colour)
    return img


def check(s):
    name = s.get("set")
    if set(s) - KEYS:
        sys.exit("%s: unknown keys %s" % (name, sorted(set(s) - KEYS)))
    if not s["pieces"] or any(p.split(":")[-1] not in PIECES or ":" in p and (p.split(":")[0] not in SHAPES or p.endswith(":shield"))
                              for p in s["pieces"]):
        sys.exit('%s: pieces are %s, or "shape:piece" with a shape of icons_table.py' % (name, sorted(PIECES)))
    for hit in s.get("on_hit", []):
        types = HITS.get(hit[0])
        if types is None or len(hit) - 1 != len(types) or not all(
                isinstance(a, str) if t == "s" else isinstance(a, int if t == "i" else (int, float))
                for a, t in zip(hit[1:], types)):
            sys.exit("%s: bad on_hit %r (see weapons_table.py)" % (name, hit))


def write_shield(owned, s, uid):
    """A plate and a grip as a block model, raised by the "blocking" override (the property: WeaponKit on the client)."""
    dark, light = s["colours"]
    img = Image.new("RGBA", (16, 16), (*dark, 255))
    g.rect(img, 1, 1, 15, 15, light)
    g.rect(img, 2, 2, 14, 14, tuple((a + b) // 2 for a, b in zip(dark, light)))
    g.rect(img, 6, 6, 10, 10, light)
    for x in (3, 12):
        for y in (3, 12):
            g.rect(img, x, y, x + 1, y + 1, dark)
    g.save_texture("item/" + uid, img)
    owned.file(g.ASSETS / ("textures/item/%s.png" % uid))
    face = {"texture": "#plate", "uv": [0, 0, 16, 16]}
    elements = [{"from": [2, -3, 7], "to": [14, 19, 8], "faces": {d: face for d in ("north", "south", "east", "west", "up", "down")}},
                {"from": [7, 5, 8], "to": [9, 11, 12], "faces": {d: {"texture": "#plate", "uv": [0, 0, 2, 2]}
                                                             for d in ("north", "south", "east", "west", "up", "down")}}]
    hold = {"thirdperson_righthand": {"rotation": [0, 90, 0], "translation": [3, 1, 1], "scale": [0.8, 0.8, 0.8]},
            "thirdperson_lefthand": {"rotation": [0, 90, 0], "translation": [-3, 1, -1], "scale": [0.8, 0.8, 0.8]},
            "firstperson_righthand": {"rotation": [0, 180, 5], "translation": [-5, 0, -4], "scale": [0.8, 0.8, 0.8]},
            "firstperson_lefthand": {"rotation": [0, 180, 5], "translation": [5, 0, -4], "scale": [0.8, 0.8, 0.8]},
            "gui": {"rotation": [15, 155, -5], "translation": [0, 0, 0], "scale": [0.65, 0.65, 0.65]},
            "ground": {"translation": [0, 3, 0], "scale": [0.4, 0.4, 0.4]}, "fixed": {"rotation": [0, 180, 0], "scale": [0.7, 0.7, 0.7]}}
    raised = dict(hold, thirdperson_righthand={"rotation": [45, 135, 0], "translation": [3, 4, 0], "scale": [0.8, 0.8, 0.8]},
                  thirdperson_lefthand={"rotation": [45, 135, 0], "translation": [-3, 4, 0], "scale": [0.8, 0.8, 0.8]},
                  firstperson_righthand={"rotation": [0, 180, -5], "translation": [-9, 2, -5], "scale": [0.8, 0.8, 0.8]},
                  firstperson_lefthand={"rotation": [0, 180, -5], "translation": [9, 2, -5], "scale": [0.8, 0.8, 0.8]})
    textures = {"plate": "%s:item/%s" % (M, uid), "particle": "%s:item/%s" % (M, uid)}
    for name, display, extra in ((uid, hold, {"overrides": [{"predicate": {"minecraft:blocking": 1},
                                  "model": "%s:item/%s_blocking" % (M, uid)}]}), (uid + "_blocking", raised, {})):
        model = g.ASSETS / ("models/item/%s.json" % name)
        g.write_json(model, {"textures": textures, "gui_light": "front", "elements": elements, "display": display, **extra})
        owned.file(model)


def write_set(owned, s):
    check(s)
    material = s["material"] if s["material"].startswith("#") else g.ref(s["material"])
    for spec in s["pieces"]:
        piece, like = spec.split(":")[0], spec.split(":")[-1]
        uid = "%s_%s" % (s["set"], piece)
        owned.new(uid, (s, spec), "item.%s.%s" % (M, uid))
        if piece == "shield":
            write_shield(owned, s, uid)
        else:
            g.save_texture("item/" + uid, icons.shape(piece, *s["colours"]) if ":" in spec else art(piece, *s["colours"]))
        owned.file(g.ASSETS / ("textures/item/%s.png" % uid))
        model = g.ASSETS / ("models/item/%s.json" % uid)
        if piece != "shield":
            g.write_json(model, {"parent": "minecraft:item/handheld", "textures": {"layer0": "%s:item/%s" % (M, uid)}})
            owned.file(model)
        pattern, tags = PIECES[like]
        if s.get("craft", True):
            path = "crafting/weapons/" + uid
            g.shaped(path, pattern, {"M": material, "S": s.get("stick", "minecraft:stick")}, "%s:%s" % (M, uid),
                     category="equipment")
            owned.file(g.RECIPES / (path + ".json"))
        for tag in tags:
            owned.tag("minecraft:item/" + tag, uid)
        key = "item.%s.%s" % (M, uid)
        owned.lang({key: s.get("names", {}).get(piece) or "%s %s" % (s["name"], piece.capitalize()), **g.tooltip(key, s["about"]), **g.info(uid, s["about"])})


def java_value(v):
    return json.dumps(v) if isinstance(v, str) else repr(v)


def java_line(s):
    material = s["material"] if s["material"].startswith("#") else g.ref(s["material"])
    hits = ", ".join("WeaponSpec.h(%s)" % ", ".join(java_value(v) for v in hit) for hit in s.get("on_hit", []))
    return ('        new WeaponSpec("%s", "%s", %d, %sF, %sF, %d, "%s", %s,\n            List.of(%s),\n            List.of(%s))' % (
        s["set"], material, s["durability"], float(s["speed"]), float(s["bonus"]), s["enchant"], s.get("mines", "diamond"),
        "true" if s.get("fireproof") else "false", ", ".join('"%s"' % p for p in s["pieces"]), hits))


def main():
    owned = Owned(HERE / "generated_weapons.json", __file__)
    for s in SETS:
        write_set(owned, s)
    lines = ",\n".join(java_line(s) for s in SETS)
    JAVA.write_text("package com.more_recipes.even_more_recipes.weaponkit;\n\nimport java.util.List;\n\n"
                    "/** Written by tools/tables/gen_weapons.py from weapons_table.py; do not edit. */\n"
                    "final class GeneratedWeapons {\n    static final List<WeaponSpec> SETS = List.of(%s);\n\n"
                    "    private GeneratedWeapons() {\n    }\n}\n" % ("\n" + lines if SETS else ""), encoding="utf-8")
    gone = owned.finish()
    print("%d sets, %d removed" % (len(SETS), gone))
    item_hooks.main()


if __name__ == "__main__":
    main()

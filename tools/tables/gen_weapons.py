"""Weapons and tools from weapons_table.py: run `python3 tools/tables/gen_weapons.py` after editing the table."""
import json
import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
sys.path.insert(0, str(HERE))
import genlib as g
from tables_common import Owned
from weapons_table import SETS

M = g.MOD
JAVA = g.ROOT / "src/main/java/com/more_recipes/even_more_recipes/weaponkit/GeneratedWeapons.java"
KEYS = {"set", "name", "material", "pieces", "durability", "speed", "bonus", "enchant", "colours", "mines", "fireproof",
        "stick", "craft", "on_hit", "about"}
HITS = {"effect": "sii", "knockback": "n", "fire": "i", "lifesteal": "n", "bonus": "sn"}
# piece -> (recipe pattern: M material, S stick), item tags
PIECES = {"sword": (["M", "M", "S"], ["swords"]), "cleaver": (["MM", "MM", " S"], ["swords"]), "dagger": (["M", "S"], ["swords"]),
          "pickaxe": (["MMM", " S ", " S "], ["pickaxes"]), "axe": (["MM", "MS", " S"], ["axes"]),
          "shovel": (["M", "S", "S"], ["shovels"]), "hoe": (["MM", " S", " S"], ["hoes"])}
# 16x16 art: the head's pixels as (x, y); the handle is drawn under it from the lower left
HEADS = {
    "sword": [(x, y) for x in range(16) for y in range(16) if 0 <= x + y - 14 <= 2 and x >= 6 and y <= 9],
    "cleaver": [(x, y) for x in range(16) for y in range(16) if -3 <= x + y - 14 <= 2 and x - y >= -2 and x >= 6 and y <= 8],
    "dagger": [(x, y) for x in range(16) for y in range(16) if 0 <= x + y - 14 <= 2 and 6 <= x <= 11],
    "pickaxe": [(x, 2) for x in range(6, 10)] + [(x, 3) for x in range(4, 13)] + [(x, 4) for x in range(10, 13)]
    + [(x, y) for x in (12, 13) for y in range(5, 10)] + [(11, 5), (12, 10)],
    "axe": [(x, y) for x in range(7, 14) for y in range(1, 8) if x - y >= 2 and x + y <= 17 and x + y >= 10],
    "shovel": [(x, y) for x in range(9, 15) for y in range(1, 7) if 13 <= x + y <= 17 and 5 <= x - y <= 11],
    "hoe": [(6, 3), (7, 2), (8, 2), (9, 2), (10, 2), (11, 2), (11, 3), (12, 3), (7, 3), (8, 3), (9, 3), (10, 3), (12, 4)],
}
HANDLE = {"dagger": 5, "sword": 5, "cleaver": 6}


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
    if not s["pieces"] or set(s["pieces"]) - set(PIECES):
        sys.exit("%s: pieces are %s" % (name, sorted(PIECES)))
    for hit in s.get("on_hit", []):
        types = HITS.get(hit[0])
        if types is None or len(hit) - 1 != len(types) or not all(
                isinstance(a, str) if t == "s" else isinstance(a, int if t == "i" else (int, float))
                for a, t in zip(hit[1:], types)):
            sys.exit("%s: bad on_hit %r (see weapons_table.py)" % (name, hit))


def write_set(owned, s):
    check(s)
    material = s["material"] if s["material"].startswith("#") else g.ref(s["material"])
    for piece in s["pieces"]:
        uid = "%s_%s" % (s["set"], piece)
        owned.new(uid, (s, piece), "item.%s.%s" % (M, uid))
        g.save_texture("item/" + uid, art(piece, *s["colours"]))
        owned.file(g.ASSETS / ("textures/item/%s.png" % uid))
        model = g.ASSETS / ("models/item/%s.json" % uid)
        g.write_json(model, {"parent": "minecraft:item/handheld", "textures": {"layer0": "%s:item/%s" % (M, uid)}})
        owned.file(model)
        pattern, tags = PIECES[piece]
        if s.get("craft", True):
            path = "crafting/weapons/" + uid
            g.shaped(path, pattern, {"M": material, "S": s.get("stick", "minecraft:stick")}, "%s:%s" % (M, uid),
                     category="equipment")
            owned.file(g.RECIPES / (path + ".json"))
        for tag in tags:
            owned.tag("minecraft:item/" + tag, uid)
        key = "item.%s.%s" % (M, uid)
        owned.lang({key: "%s %s" % (s["name"], piece.capitalize()), **g.tooltip(key, s["about"]), **g.info(uid, s["about"])})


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


if __name__ == "__main__":
    main()

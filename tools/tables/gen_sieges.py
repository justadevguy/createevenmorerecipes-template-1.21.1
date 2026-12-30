"""Writes what tools/tables/sieges_table.py lists: see its docstring."""
import json
import sys

from PIL import Image, ImageDraw

from tables_common import HERE, Owned, g
from sieges_table import SIEGES

M = g.MOD
JAVA = g.JAVA / "siege/GeneratedSieges.java"
KEYS = {"id", "name", "siege", "about", "bar", "horn", "banner", "craft", "break_", "rest", "waves", "reward"}
BARS = ("red", "purple", "white", "yellow", "green", "blue", "pink")


def reward(entries):
    pools = []
    for item, low, high, *chance in entries:
        pool = {"rolls": 1, "entries": [{"type": "minecraft:item", "name": g.ref(item), "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": low, "max": high}}]}]}
        if chance:
            pool["conditions"] = [{"condition": "minecraft:random_chance", "chance": chance[0]}]
        pools.append(pool)
    return {"type": "minecraft:chest", "pools": pools}


def banner(cloth, trim):
    """A war banner icon: a pole on the left, cloth with a trimmed hem and a swallow tail."""
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    draw.line((3, 1, 3, 15), fill=(92, 62, 36, 255))
    draw.point((3, 0), fill=(*trim, 255))
    draw.polygon([(4, 2), (13, 2), (13, 12), (11, 10), (9, 12), (4, 10)], fill=(*cloth, 255))
    draw.line((4, 2, 13, 2), fill=(*trim, 255))
    draw.rectangle((7, 5, 9, 7), fill=(*trim, 255))
    return image


def write(owned, e):
    uid = e.get("id")
    where = "sieges_table.py: %s" % uid
    if set(e) - KEYS or any(k not in e for k in ("id", "name", "siege", "about", "waves", "reward")) or ("horn" in e) == ("banner" in e):
        sys.exit("%s: needs id, name, siege, about, horn or banner, waves, reward; takes %s" % (where, ", ".join(sorted(KEYS))))
    if e.get("bar", "red") not in BARS:
        sys.exit("%s: bar is one of %s" % (where, ", ".join(BARS)))
    key = "item.%s.%s" % (M, uid)
    owned.new(uid, e, key)
    texture = g.ASSETS / ("textures/item/%s.png" % uid)
    if "banner" in e:
        g.save_texture("item/" + uid, banner(*e["banner"]))
    else:
        dark, light = e["horn"]
        g.save_texture("item/" + uid, g.recolour(g.minecraft_texture("item/goat_horn").convert("RGBA"), [(0.0, dark), (1.0, light)]))
    g.flat_item(uid)
    table = g.DATA / ("loot_table/siege/%s.json" % uid)
    g.write_json(table, reward(e["reward"]))
    owned.file(texture, g.ASSETS / ("models/item/%s.json" % uid), table)
    if "craft" in e:
        g.shaped("crafting/sieges/" + uid, e["craft"][0], e["craft"][1], uid)
        owned.file(g.RECIPES / ("crafting/sieges/%s.json" % uid))
    owned.lang({key: e["name"], "%s.siege.%s" % (M, uid): e["siege"], **g.tooltip(key, e["about"]), **g.info(uid, e["about"])})
    waves = ",\n".join("            List.of(%s)" % ", ".join("new SiegeSpec.Squad(%s, %d)" % (json.dumps(mob), n)
                                                             for mob, n in wave) for wave in e["waves"])
    return '        new SiegeSpec("%s", BossEvent.BossBarColor.%s, %d, %d, List.of(\n%s))' % (
        uid, e.get("bar", "red").upper(), e.get("break_", 20) * 20, e.get("rest", 60) * 1200, waves)


def main():
    owned = Owned(HERE / "generated_sieges.json", __file__)
    rows = ",\n".join([write(owned, e) for e in SIEGES])
    JAVA.write_text("package com.more_recipes.even_more_recipes.siege;\n\nimport java.util.List;\n"
                    "import net.minecraft.world.BossEvent;\n\n"
                    "/** Written by tools/tables/gen_sieges.py from sieges_table.py; do not edit. */\n"
                    "public final class GeneratedSieges {\n    public static final List<SiegeSpec> SIEGES = List.of(\n%s);\n\n"
                    "    private GeneratedSieges() {\n    }\n}\n" % rows, encoding="utf-8")
    gone = owned.finish()
    print("%d sieges, %d removed" % (len(SIEGES), gone))


if __name__ == "__main__":
    main()

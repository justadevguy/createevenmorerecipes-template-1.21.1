#!/usr/bin/env python3
"""Writes the finds of treasure_table.py (format there): lines of util/GeneratedTreasure, one loot modifier (util/FindLootModifier) for each
place, and the sifting recipes through tools/workshop/gen_sifter_recipes.py."""

import sys
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE), str(HERE.parent / "workshop")]
from tables_common import Owned, check_keys, check_trades, fill_marks, g, load, names, said, title, trade_code, trade_words  # noqa: E402
from treasure_table import SPARES, TREASURE  # noqa: E402
from workshop_common import CLIENT_JAR  # noqa: E402

JAVA = g.JAVA / "util/GeneratedTreasure.java"
TEX = "item/treasure/"
FOLDERS = {"chest": "chests", "dig": "archaeology", "fish": "gameplay/fishing", "mob": "entities", "block": "blocks"}
LOOT_LIST = g.RES_DATA / "neoforge/loot_modifiers/global_loot_modifiers.json"


def check(e, vanilla, groups):
    uid = e["id"]
    check_keys(e, {"id", "rarity", "look", "found", "info"}, {"trades", "stack", "name"})
    if e["rarity"] not in ("common", "uncommon", "rare", "epic"):
        sys.exit("%s: rarity is common, uncommon, rare or epic" % uid)
    if not e["found"] and not any(t[2] == "sells" for t in e.get("trades", ())):
        sys.exit("%s: nothing gives it" % uid)
    for kind, where, chance, *most in e["found"]:
        if kind not in FOLDERS and kind != "sift" or not 0 < chance <= 1 or len(most) > 1 or most and (kind in ("dig", "fish", "sift") or most[0] < 1):
            sys.exit('%s: bad "found" entry %r' % (uid, (kind, where, chance, *most)))
        if kind == "sift":
            if where not in groups:
                sys.exit("%s: sifting groups are %s" % (uid, " ".join(groups)))
            continue
        ns, path = table_id(kind, where).split(":")
        name = "data/%s/loot_table/%s.json" % (ns, path)
        if not (g.RES_DATA.parent / name).exists() and (ns == g.MOD or ns == "minecraft" and vanilla and name not in vanilla):
            sys.exit("%s: there is no loot table %s:%s" % (uid, ns, path))
    check_trades(uid, e.get("trades", ()))


def table_id(kind, where):
    ns, _, path = where.rpartition(":")
    return "%s:%s/%s" % (ns or "minecraft", FOLDERS[kind], path)


def modifier(uid, kind, where, chance, most=1):
    conditions = [{"condition": "neoforge:loot_table_id", "loot_table_id": table_id(kind, where)},
                  {"condition": "minecraft:random_chance", "chance": chance}]
    if kind == "mob":
        conditions.insert(1, {"condition": "minecraft:killed_by_player"})
    return {"type": g.ref("find"), "conditions": conditions, "item": g.ref(uid), "max": most, "replace": kind in ("dig", "fish")}


def place(kind, where, chance, known):
    name = title(where.split(":")[-1].split("/")[-1])
    spot = {"chest": "in %s chests" % name, "dig": "brushing suspicious blocks (%s)" % name, "fish": "fishing (%s)" % name,
            "mob": "from a %s killed by a player" % name, "block": "breaking " + said(where if ":" in where else "minecraft:" + where, known),
            "sift": "sifting %s with a metal mesh" % name}[kind]
    return "%s (%s%%)" % (spot, ("%.2f" % (chance * 100)).rstrip("0").rstrip("."))


def spare(e, owned, rows, vanilla, known):
    """An item that exists already: its loot, trades and JEI page."""
    check_keys({**e, "id": e["item"]}, {"id", "item", "info", "found"}, {"trades"})
    item, uid = e["item"], e["item"].replace(":", "_")
    key = "%s.info.other.%s" % (g.MOD, item.replace(":", "."))
    owned.new(uid, e, key)
    for n, (kind, where, chance, *most) in enumerate(e["found"]):
        if kind not in ("chest", "mob", "block") or not 0 < chance <= 1:
            sys.exit('%s: bad "found" entry %r' % (item, (kind, where, chance)))
        ns, path = table_id(kind, where).split(":")
        if vanilla and ns == "minecraft" and "data/minecraft/loot_table/%s.json" % path not in vanilla:
            sys.exit("%s: there is no loot table %s:%s" % (item, ns, path))
        name = "find/%s_%d" % (uid, n)
        path = g.DATA / ("loot_modifiers/%s.json" % name)
        g.write_json(path, modifier(item, kind, where, chance, *most))
        owned.file(path)
        owned.json(LOOT_LIST, "entries", g.ref(name))
    rows += trade_code(check_trades(item, e.get("trades", ())), item, item)
    places = "; ".join(place(kind, where, chance, known) for kind, where, chance, *_ in e["found"])
    where = " ".join(filter(None, (places and "Found: " + places + ".", trade_words(e.get("trades", ())))))
    owned.lang({key: "%s %s" % (e["info"], where)})


def main():
    owned, rows, known = Owned(HERE / "generated_treasure.json", __file__, g.TOOLS / "art.py"), [], names()
    vanilla = set(zipfile.ZipFile(CLIENT_JAR).namelist()) if (TREASURE or SPARES) and CLIENT_JAR.exists() else set()
    sifter = load("workshop/gen_sifter_recipes.py")
    for e in TREASURE:
        check(e, vanilla, sifter.GROUPS)
        uid, key = e["id"], "item.%s.%s" % (g.MOD, e["id"])
        owned.new(uid, e, key)
        rows.append('        find("%s", Rarity.%s, %d);' % (uid, e["rarity"].upper(), e.get("stack", 64)))
        rows += trade_code(e.get("trades", ()), uid, uid)
        g.save_texture(TEX + uid, g.item_shape(*e["look"]))
        g.flat_item(uid, "%s:%s%s" % (g.MOD, TEX, uid))
        owned.file(g.ASSETS / ("textures/%s%s.png" % (TEX, uid)), g.ASSETS / ("models/item/%s.json" % uid))
        for n, found in enumerate(f for f in e["found"] if f[0] != "sift"):
            name = "find/%s_%d" % (uid, n)
            path = g.DATA / ("loot_modifiers/%s.json" % name)
            g.write_json(path, modifier(uid, *found))
            owned.file(path)
            owned.json(LOOT_LIST, "entries", g.ref(name))
        places = "; ".join(place(kind, where, chance, known) for kind, where, chance, *_ in e["found"])
        where = " ".join(filter(None, (places and places[0].upper() + places[1:] + ".", trade_words(e.get("trades", ())))))
        owned.lang({key: e.get("name", title(uid)), **g.tooltip(key, e["info"], ("Where to find it", where)),
                    **g.info(uid, "%s Where to find it: %s" % (e["info"], where))})
    for e in SPARES:
        spare(e, owned, rows, vanilla, known)
    fill_marks(JAVA, rows)
    if owned.changed():
        sifter.main()  # before finish(): when it stops on a rule, the next run tries again
    print("%d finds, %d spares, %d removed" % (len(TREASURE), len(SPARES), owned.finish()))


if __name__ == "__main__":
    main()

"""Player machines and guns from owned_table.py: run `python3 tools/tables/gen_owned.py` after editing the table."""
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
sys.path.insert(0, str(HERE))
import acts
import blockart
import boxmodel
import genlib as g
from owned_table import OWNED
from tables_common import Owned

M = g.MOD
JAVA = g.JAVA / "ownedkit/GeneratedOwned.java"
KEYS = {"id", "name", "about", "kind", "craft"}
MOBILE = {"cubes", "colors", "size", "health", "armor", "damage", "speed", "repair", "every", "does", "range", "all", "beam", "fly", "only"}
GUN = {"boxes", "art", "lobbed", "reload", "ammo"}
AMMO = {"does", "radius", "particle"}


def check(e):
    where = "owned_table.py: %s" % e.get("id")
    for key in ("id", "name", "about", "kind"):
        if key not in e:
            acts.fail(where, "needs %r" % key)
    if e["kind"] not in ("walker", "guard", "hover", "turret", "gun"):
        acts.fail(where, "kind is walker, guard, hover, turret or gun")
    gun = e["kind"] == "gun"
    bad = set(e) - KEYS - (GUN if gun else MOBILE)
    if bad:
        acts.fail(where, "a %s takes no %s" % (e["kind"], ", ".join(sorted(bad))))
    for key in ("boxes", "ammo") if gun else ("cubes", "colors", "size", "health"):
        if key not in e:
            acts.fail(where, "a %s needs %r" % (e["kind"], key))
    for item, round_ in e.get("ammo", {}).items():
        if ":" not in g.ref(item) or set(round_) - AMMO or "does" not in round_:
            acts.fail(where, "ammo %s takes does, radius and particle" % item)
    return where


def write(owned, e):
    where = check(e)
    uid, gun = e["id"], e["kind"] == "gun"
    key = "%s.%s.%s" % ("block" if gun else "item", M, uid)
    owned.new(uid, e, key)
    lang, base = {}, "%s.owned.%s" % (M, uid)
    does = acts.java(where, e.get("does", []), lang, base)
    item_model = g.ASSETS / ("models/item/%s.json" % uid)
    model_java, ammo, boxes = "null", [], ""
    if gun:
        art = blockart.textures(owned, uid, e.get("art"))
        block_model = g.ASSETS / ("models/block/%s.json" % uid)
        g.write_json(block_model, blockart.model(e["boxes"], art))
        state = g.ASSETS / ("blockstates/%s.json" % uid)
        g.write_json(state, {"variants": blockart.turns("%s:block/%s" % (M, uid), True)})
        g.write_json(item_model, {"parent": "%s:block/%s" % (M, uid)})
        g.loot(uid)
        g.tag("minecraft:block/mineable/pickaxe", [uid])
        owned.tag("minecraft:block/mineable/pickaxe", uid)
        owned.file(block_model, state, item_model, g.DATA / ("loot_table/blocks/%s.json" % uid))
        boxes = ", ".join("{%s}" % ", ".join(str(v) for v in (*low, *high)) for low, high, _ in e["boxes"])
        for item, round_ in e["ammo"].items():
            ammo.append('Map.entry("%s", new OwnedSpec.Ammo(%sD, "%s", %s))' % (
                g.ref(item), float(round_.get("radius", 3)), round_.get("particle", "minecraft:explosion"),
                acts.java(where, round_["does"], lang, base)))
    else:
        g.save_texture("entity/owned/" + uid, boxmodel.paint(where, uid, e["cubes"], e["colors"]))
        g.save_texture("item/" + uid, boxmodel.icon(e["cubes"], e["colors"]))
        g.flat_item(uid)
        owned.file(g.ASSETS / ("textures/entity/owned/%s.png" % uid), g.ASSETS / ("textures/item/%s.png" % uid), item_model)
        model_java = boxmodel.java(where, e["cubes"])
    if "craft" in e:
        pattern, keys = e["craft"]
        g.shaped("crafting/owned/" + uid, pattern, keys, uid)
        owned.file(g.RECIPES / ("crafting/owned/%s.json" % uid))
    owned.lang({key: e["name"], **lang, **g.tooltip(key, e["about"]), **g.info(uid, e["about"]),
                **({} if gun else {"entity.%s.%s" % (M, uid): e["name"]})})
    size = e.get("size", (1, 1))
    ticks = lambda seconds: int(round(seconds * 20))
    return ('        new OwnedSpec("%s", "%s", %sF, %sF, %sD, %sD, %sD, %sD, %sD, %d, %s, "%s", "%s", %sD,\n            %s,\n'
            '            %s,\n            %s, %d, Map.ofEntries(%s), new double[][] {%s}, "%s")' % (
                uid, e["kind"], float(size[0]), float(size[1]), float(e.get("health", 1)), float(e.get("armor", 0)),
                float(e.get("damage", 0)), float(e.get("speed", 0.3 if e["kind"] in ("walker", "guard") else 0)), float(e.get("range", 16)),
                ticks(e.get("every", 0)), str(bool(e.get("all"))).lower(), e.get("beam", ""),
                g.ref(e.get("repair", "minecraft:iron_ingot")), float(e.get("fly", 2.6)), does, model_java,
                str(bool(e.get("lobbed"))).lower(), ticks(e.get("reload", 2)), ", ".join(ammo), boxes, e.get("only", "").lstrip("#")))


def main():
    owned = Owned(HERE / "generated_owned.json", __file__, HERE / "acts.py", HERE / "boxmodel.py", HERE / "blockart.py")
    rows = [write(owned, e) for e in OWNED]
    used = [name for name in ("Act", "BoxSpec") if any(name + "." in r or "new %s(" % name in r for r in rows)]
    imports = {"Act": "acts.Act", "BoxSpec": "mobkit.BoxSpec"}
    head = "".join("import com.more_recipes.even_more_recipes.%s;\n" % imports[n] for n in used)
    g.lang({"entity.%s.kit_shell" % M: "Round"})  # the hand gun messages are gen_arsenal.py's war_gun.* keys
    JAVA.write_text("package com.more_recipes.even_more_recipes.ownedkit;\n\n" + head + "import java.util.List;\n"
                    + ("import java.util.Map;\n" if rows else "") + "\n"
                    "/** Written by tools/tables/gen_owned.py from owned_table.py; do not edit. */\n"
                    "public final class GeneratedOwned {\n    public static final List<OwnedSpec> OWNED = List.of(%s);\n\n"
                    "    private GeneratedOwned() {\n    }\n}\n" % ("\n" + ",\n".join(rows) if rows else ""), encoding="utf-8")
    gone = owned.finish()
    print("%d owned, %d removed" % (len(OWNED), gone))


if __name__ == "__main__":
    main()

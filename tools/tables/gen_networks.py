#!/usr/bin/env python3
"""Writes the conduit networks of networks_table.py (format there): blocks of netkit."""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
from networks_table import NETWORKS  # noqa: E402
from tables_common import METALS, TURN, Owned, check_keys, g, one, title, write_text  # noqa: E402
from tables_common import ponder  # noqa: E402
import art  # noqa: E402  (tools/art.py; tables_common puts tools/ on the path)

JAVA = g.ROOT / "src/main/java/com/more_recipes/even_more_recipes/netkit/GeneratedNetworks.java"
METALS = {**METALS, "brass": (206, 166, 82)}
CORE = ((5, 5, 5), (11, 11, 11))
ARM = ((5, 5, 0), (11, 11, 5))  # towards north; TURN makes the other five
FLANGE = ((3, 3, 0), (13, 13, 3))
PORT_CORE = ((4, 4, 4), (12, 12, 12))
NECK = ((5, 5, 3), (11, 11, 4))


def carries(e):
    """(Carries, rate, words)"""
    value = e["carries"]
    if value == "redstone":
        return "REDSTONE", 0, "Carries the strongest redstone signal of its taking ports to its giving ports."
    kind, rate = value
    if kind not in ("items", "fluid") or not 1 <= rate <= 10000:
        sys.exit('%s: carries is ("items", n), ("fluid", mB a tick) or "redstone"' % e["id"])
    return kind.upper(), rate, ("Moves up to %d items every 8 ticks from each taking port." % rate if kind == "items"
                                else "Moves up to %d mB a tick from each taking port." % rate)


def texture(owned, uid, part, image):
    g.save_texture("block/networks/%s_%s" % (uid, part), image)
    owned.file(g.ASSETS / ("textures/block/networks/%s_%s.png" % (uid, part)))
    return "%s:block/networks/%s_%s" % (g.MOD, uid, part)


def model(owned, path, textures, boxes):
    g.write_model(path, {"parent": "minecraft:block/block", "textures": {**textures, "particle": next(iter(textures.values()))},
                         "elements": [g.box(low, high, tex) for (low, high), tex in boxes]})
    owned.file(g.ASSETS / ("models/%s.json" % path))
    return "%s:%s" % (g.MOD, path)


def block(owned, uid, parts, item, variants=False):
    g.write_json(g.ASSETS / ("blockstates/%s.json" % uid), {"variants" if variants else "multipart": parts})
    g.write_json(g.ASSETS / ("models/item/%s.json" % uid), {"parent": item})
    g.loot(uid)
    owned.file(g.ASSETS / ("blockstates/%s.json" % uid), g.ASSETS / ("models/item/%s.json" % uid), g.DATA / ("loot_table/blocks/%s.json" % uid))
    owned.tag("minecraft:block/mineable/pickaxe", uid)


def cubes(owned, uid, prop, levels, metal, accent):
    """A full block whose casing brightens with the value of `prop`; `levels`: {value: brightness}. Returns the first model."""
    made = {}
    for value, bright in levels.items():
        skin = texture(owned, uid, value, art.casing(metal, art.shade(accent, bright), False))
        path = "block/networks/%s/%s" % (uid, value)
        g.write_model(path, {"parent": "minecraft:block/cube_all", "textures": {"all": skin}})
        owned.file(g.ASSETS / ("models/%s.json" % path))
        made[value] = "%s:%s" % (g.MOD, path)
    first = next(iter(made.values()))
    block(owned, uid, {"%s=%s" % (prop, value): {"model": model_id} for value, model_id in made.items()}, first, True)


def assets(owned, e):
    uid, port, metal, accent = e["id"], e.get("port"), METALS[e["look"][0]], e["look"][1]
    if e["carries"] == "cold":
        cubes(owned, uid, "cold", {"none": 0.5, "chilled": 0.9, "frozen": 1.15, "cryogenic": 1.35, "absolute": 1.6}, metal, accent)
        return
    skin = {"pipe": texture(owned, uid, "pipe", art.ribbed(metal, accent, False)),
            "joint": texture(owned, uid, "joint", art.casing(metal, accent, False)),
            "in": texture(owned, uid, "in", art.casing(metal, art.shade(accent, 0.6), False)),
            "out": texture(owned, uid, "out", art.casing(metal, art.shade(accent, 1.5), False))}
    pipe = {"pipe": skin["pipe"], "joint": skin["joint"]}
    base = "block/networks/%s/" % uid
    core = model(owned, base + "core", pipe, [(CORE, "#joint")])
    arm = model(owned, base + "arm", pipe, [(ARM, "#pipe")])
    arms = [{"when": {side: "true"}, "apply": {"model": arm, **turn}} for side, turn in TURN.items()]
    item = model(owned, base + "item", pipe, [(CORE, "#joint"), (ARM, "#pipe"), (((5, 5, 11), (11, 11, 16)), "#pipe")])
    block(owned, uid, [{"apply": {"model": core}}] + arms, item)
    if e["carries"] == "heat":
        cubes(owned, port, "blaze", {"none": 0.5, "smouldering": 0.8, "fading": 0.9, "kindled": 1.3, "seething": 1.7}, metal, accent)
        return
    ends = {}
    for mode in ("in", "out"):
        ends[mode] = model(owned, base + "port_" + mode, {**pipe, "flange": skin[mode]},
                           [(FLANGE, "#flange"), (NECK, "#pipe"), (PORT_CORE, "#joint")])
    faces = [{"when": {"facing": side, "out": value}, "apply": {"model": ends[mode], **turn}}
             for side, turn in TURN.items() for value, mode in (("false", "in"), ("true", "out"))]
    block(owned, port, faces + arms, ends["in"])


def row(e):
    colour = "MapColor." + e.get("map", "METAL")
    if e["carries"] == "heat":
        return 'NetKit.heat("%s", "%s", %d, %d, %s);' % (e["id"], e["port"], e["reach"], superheat(e), colour)
    if e["carries"] == "cold":
        return 'NetKit.cold("%s", %d, %s);' % (e["id"], e["reach"], colour)
    only = ', "%s"' % e["only"] if "only" in e else ""
    return 'NetKit.network("%s", "%s", new NetSpec(NetSpec.Carries.%s, %d, %d%s), %s);' % (
        e["id"], e["port"], *carries(e)[:2], e["reach"], only, colour)


def superheat(e):
    return e.get("superheat", e["reach"] // 2)


def thermal(owned, e, name, key):
    """Names, tooltips and JEI pages of a heat or cold line."""
    uid, reach = e["id"], e["reach"]
    if e["carries"] == "cold":
        owned.lang({key: name, **g.tooltip(key, e["info"], ("Beside a cold source", "Carries its cold up to _%d blocks_." % reach)),
                    **g.info(uid, "%s Beside a Cold Plate or another cold source, it carries that level of cold up to %d blocks; machines "
                                  "beside it are cooled." % (e["info"], reach))})
        return
    port, port_name = e["port"], e.get("port_name", title(e["port"]))
    port_key = "block.%s.%s" % (g.MOD, port)
    line = "Carries a burner's heat over _%d pieces_; superheat over %d." % (reach, superheat(e))
    how = "Run the conduit from above a burner to below the %s, and put the basin or machine on top of that." % port_name
    owned.lang({key: name, port_key: port_name, **g.tooltip(key, e["info"], ("Between a burner and a vent", line)),
                **g.tooltip(port_key, e["info"], ("At the end of %s" % name, "Heats what stands on it like the burner does.")),
                **g.info(uid, "%s %s %s" % (e["info"], line.replace("_", ""), how)),
                **g.info(port, "Gives the heat of the burner at the other end of its %s line to what stands on it. %s" % (name, how))})


def java():
    rows = "".join("        %s\n" % row(e) for e in NETWORKS)
    head = "import net.minecraft.world.level.material.MapColor;\n\n" if rows else ""
    return """package com.more_recipes.even_more_recipes.netkit;

%s/** Generated by tools/tables/gen_networks.py: never edit by hand, add an entry to tools/tables/networks_table.py instead. */
public final class GeneratedNetworks {

    private GeneratedNetworks() {}

    /** Registers everything; called once by {@link NetKit#init}. */
    static void init() {
%s    }
}
""" % (head, rows)


def main():
    owned = Owned(HERE / "generated_networks.json", __file__, g.TOOLS / "art.py")
    for e in NETWORKS:
        cold = e.get("carries") == "cold"
        ends = set() if cold else {"port", "port_craft"}
        check_keys(e, {"id", "carries", "reach", "look", "craft", "info"} | ends, {"name", "map", "ponder"}
                   | (set() if cold else {"port_name"}) | ({"superheat"} if e.get("carries") == "heat" else set())
                   | ({"only"} if isinstance(e.get("carries"), tuple) and e["carries"][0] == "fluid" else set()))
        uid, port = e["id"], e.get("port")
        most = {"heat": 64, "cold": 32}.get(e["carries"], 256) if isinstance(e["carries"], str) else 256
        if e["look"][0] not in METALS or not 1 <= e["reach"] <= most or uid == port:
            sys.exit("%s: metals are %s; reach is 1 to %d; the port has its own id" % (uid, " ".join(METALS), most))
        key, port_key = "block.%s.%s" % (g.MOD, uid), "block.%s.%s" % (g.MOD, port)
        owned.new(uid, e, key)
        assets(owned, e)
        for made, recipe in ((uid, e["craft"]),) + (() if cold else ((port, e["port_craft"]),)):
            pattern, keys, *count = recipe
            g.shaped("crafting/networks/" + made, pattern, {k: one(v) for k, v in keys.items()}, made, *count)
            owned.file(g.RECIPES / ("crafting/networks/%s.json" % made))
        if e["carries"] in ("heat", "cold"):
            thermal(owned, e, e.get("name", title(uid)), key)
            continue
        words = carries(e)[2]
        name, port_name = e.get("name", title(uid)), e.get("port_name", title(port))
        owned.lang({key: name, port_key: port_name,
                    **g.tooltip(key, e["info"], ("Joined to ports", "%s Followed over at most %d pieces." % (words, e["reach"]))),
                    **g.tooltip(port_key, e["info"], ("Placed against a block", "Takes from it."),
                                ("When wrenched", "Gives to it instead, or takes again.")),
                    **g.info(uid, "%s %s Followed over at most %d pieces; its ports end it." % (e["info"], words, e["reach"])),
                    **g.info(port, "Placed against a block, takes from it for its %s network. A wrench turns it into a giving port. A "
                                   "redstone signal stops a taking item or fluid port." % name)})
    write_text(JAVA, java())
    gone = owned.finish()
    print("%d networks, %d removed" % (len(NETWORKS), gone))
    ponder()


if __name__ == "__main__":
    main()

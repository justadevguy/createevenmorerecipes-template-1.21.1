#!/usr/bin/env python3
"""Writes the power sources of generators_table.py (format there) on workshop/generator/GeneratorKit."""

import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
from generators_table import GENERATORS  # noqa: E402
from tables_common import METALS, Owned, check_fluid, check_keys, g, names, one, shown, title, write_text  # noqa: E402
import art  # noqa: E402  (tools/art.py; tables_common puts tools/ on the path)

JAVA = g.ROOT / "src/main/java/com/more_recipes/even_more_recipes/workshop/generator/GeneratedGenerators.java"
TEX = "block/generators/"
FACTOR = 4  # GeneratorSpec.COMPRESSED_FACTOR
BODY = [((0, 0, 0), (16, 4, 16), "#side"), ((1, 4, 2), (15, 14, 15), "#drum"), ((0, 14, 0), (16, 16, 16), "#side"),
        ((3, 4, 0), (13, 14, 2), "#front")]


def fuels(e):
    return e["fuel"] if isinstance(e["fuel"], list) else [e["fuel"]]


FREE = {"heat": "runsOnHeat", "wind": "runsOnWind", "water": "runsOnWater", "submerged": "runsSubmerged"}


def rotor(metal, accent, lit):
    """Eight blades round a hub: the front of a wind or water engine."""
    img = art.casing(metal, accent, False)
    for y in range(3, 13):
        for x in range(3, 13):
            dx, dy = x - 7.5, y - 7.5
            if dx * dx + dy * dy > 27:
                continue
            blade = dx * dy == 0 or abs(dx) < 1 or abs(dy) < 1 or abs(abs(dx) - abs(dy)) < 0.6
            hub = dx * dx + dy * dy < 3
            img.putpixel((x, y), (art.shade(metal, 0.7) if hub else (accent if lit else art.shade(accent, 0.7)) if blade else (28, 28, 32)) + (255,))
    return img


def front(metal, accent, lit):
    """A fire door: a dark window behind three bars, glowing when it runs."""
    img = art.casing(metal, accent, False)
    for y in range(4, 12):
        for x in range(4, 12):
            glow = ((255, 190, 80), (240, 130, 40), (200, 80, 30))[(x * 3 + y * 5) % 3] if lit else (28, 26, 28)
            img.putpixel((x, y), (art.shade(metal, 0.5) if x in (5, 8, 10) else glow) + (255,))
    return img


def assets(owned, e, name, compressed):
    metal, accent = METALS[e["look"][0]], e["look"][1]
    face = rotor if {"wind", "water", "submerged"} & set(f for f in fuels(e) if isinstance(f, str)) else front
    images = {"side": art.casing(metal, accent, compressed), "drum": art.ribbed(metal, accent, compressed),
              "front": face(metal, accent, False), "front_lit": face(metal, accent, True)}
    for part, img in images.items():
        g.save_texture("%s%s_%s" % (TEX, name, part), img)
        owned.file(g.ASSETS / ("textures/%s%s_%s.png" % (TEX, name, part)))
    for model in ("block", "lit"):
        ref = {p: "%s:%s%s_%s" % (g.MOD, TEX, name, "front_lit" if p == "front" and model == "lit" else p) for p in ("side", "drum", "front")}
        g.write_model("block/%s/%s" % (name, model), {"parent": "minecraft:block/block", "textures": {**ref, "particle": ref["side"]},
                                                      "elements": [g.box(*b) for b in BODY]})
        owned.file(g.ASSETS / ("models/block/%s/%s.json" % (name, model)))
    g.write_json(g.ASSETS / ("blockstates/%s.json" % name), {"variants": {
        "facing=%s,lit=%s" % (side, lit): {"model": "%s:block/%s/%s" % (g.MOD, name, "lit" if lit == "true" else "block"), **({"y": y} if y else {})}
        for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)) for lit in ("false", "true")}})
    g.block_item(name)
    g.loot(name)
    owned.file(g.ASSETS / ("blockstates/%s.json" % name), g.ASSETS / ("models/item/%s.json" % name),
               g.DATA / ("loot_table/blocks/%s.json" % name))
    owned.tag("minecraft:block/mineable/pickaxe", name)


def crafting(owned, e):
    uid, metal = e["id"], e["look"][0]
    pattern, key = e["craft"]
    g.shaped("crafting/generators/" + uid, pattern, {k: one(v) for k, v in key.items()}, uid)
    g.shaped("crafting/generators/compressed_" + uid, ["GMG", "SBS", "GSG"], {
        "G": g.metal_gear(metal), "M": one(e.get("mechanism", g.metal_mechanism(metal))), "S": metal + "_sheet_block",
        "B": uid}, "compressed_" + uid)
    owned.file(*(g.RECIPES / ("crafting/generators/%s%s.json" % (p, uid)) for p in ("", "compressed_")))


def spec(e):
    out = "GeneratorSpec.of(%d, %g)" % (e["rpm"], e["su"])
    for fuel in fuels(e):
        if fuel in FREE:
            out += ".%s()" % FREE[fuel]
        elif fuel[0] == "any":
            out += ".burnsAnyFuel(%d)" % fuel[1]
        elif fuel[0] == "fluid":
            out += '.burnsFluid("%s", %d)' % (ref(fuel[1]), fuel[2])
        else:
            out += '.burnsItem("%s", %d)' % (ref(fuel[0]), fuel[1])
    if "exhaust" in e:
        out += '.givesExhaust("%s", %d)' % (ref(e["exhaust"][0]), e["exhaust"][1])
    if "ash" in e:
        out += '.leavesAsh("%s", %gf)' % (ref(e["ash"][0]), e["ash"][1])
    return out + (".withTank(%d)" % e["tank"] if "tank" in e else "")


def ref(name):
    return "#" + g.ref(name[1:]) if name.startswith("#") else g.ref(name)


def info(e, factor, known):
    said = []
    for fuel in fuels(e):
        if fuel == "heat":
            said.append("the heat of a burner below (superheated: twice the speed)")
        elif fuel == "wind":
            said.append("wind under open sky (nothing below Y 64, faster up high, in rain and in storms)")
        elif fuel == "submerged":
            said.append("being under water, on at least four of its five other sides (flowing water, oceans and rivers: full speed, else half)")
        elif fuel == "water":
            said.append("water below it (flowing: full speed, still: half)")
        elif fuel[0] == "any":
            said.append("any furnace fuel, for 1/%d of its burn time" % (fuel[1] * factor))
        elif fuel[0] == "fluid":
            said.append("%s a second" % shown((fuel[1], fuel[2] * factor), known))
        else:
            said.append("%s (%g seconds each)" % (shown(fuel[0], known), fuel[1] / factor / 20))
    return ("%s Runs on %s. Gives %s SU at %d RPM (%g SU per RPM), from the shaft at the back. A redstone signal stops it.%s"
            % (e["info"], " or ".join(said), format(int(e["su"] * factor * e["rpm"]), ","), e["rpm"], e["su"] * factor, left_over(e, factor, known)))


def left_over(e, factor, known):
    out = ""
    if "exhaust" in e:
        out += " It gives %s a second while it burns: pipe it off, a full tank stops it." % shown((e["exhaust"][0], e["exhaust"][1] * factor), known)
    if "ash" in e:
        out += " It leaves %s after %d%%%% of the items it burns: take it out, 64 of them stop it." % (shown(e["ash"][0], known), round(e["ash"][1] * 100))
    return out


def java():
    rows = "".join('        GeneratorKit.generator("%s", %s, MapColor.%s);\n' % (e["id"], spec(e), e.get("map", "METAL")) for e in GENERATORS)
    return """package com.more_recipes.even_more_recipes.workshop.generator;
%s
/** Generated by tools/tables/gen_generators.py: never edit by hand, add an entry to tools/tables/generators_table.py instead. */
public final class GeneratedGenerators {

    private GeneratedGenerators() {}

    /** Registers everything; called once by the mod constructor. */
    public static void init() {
%s    }
}
""" % ("\nimport net.minecraft.world.level.material.MapColor;\n" if rows else "", rows)


def main():
    owned = Owned(HERE / "generated_generators.json", __file__, g.TOOLS / "art.py")
    labels = {"block.%s.%s" % (g.MOD, e["id"]): e.get("name", title(e["id"])) for e in GENERATORS}
    known = {**names(), **labels}
    for e in GENERATORS:
        check_keys(e, {"id", "rpm", "su", "fuel", "look", "craft", "info"}, {"name", "tank", "mechanism", "map", "exhaust", "ash", "ponder"})
        uid, key = e["id"], "block.%s.%s" % (g.MOD, e["id"])
        if e["look"][0] not in METALS:
            sys.exit("%s: metals are %s" % (uid, " ".join(METALS)))
        free = [f for f in fuels(e) if isinstance(f, str)]
        if len(free) > 1 or set(free) - set(FREE):
            sys.exit('%s: one of "heat", "wind", "water" at most' % uid)
        burned = [f for f in fuels(e) if not isinstance(f, str)]
        if "exhaust" in e and not burned or "ash" in e and all(f[0] == "fluid" for f in burned):
            sys.exit("%s: exhaust comes from a burned fuel, ash from a burned item" % uid)
        for fuel in fuels(e):
            if fuel[0] == "fluid":
                check_fluid(e["id"], ref(fuel[1]))
        owned.new(uid, e, key)
        for name, factor in ((uid, 1), ("compressed_" + uid, FACTOR)):
            assets(owned, e, name, factor > 1)
            owned.lang({"block.%s.%s" % (g.MOD, name): ("Compressed " if factor > 1 else "") + labels[key], **g.info(name, info(e, factor, known))})
        crafting(owned, e)
    write_text(JAVA, java())
    changed = owned.changed()
    print("%d generators, %d removed" % (len(GENERATORS), owned.finish()))
    if changed:  # after finish(): the scenes read the names it wrote
        subprocess.run([sys.executable, str(HERE / "gen_machine_ponder.py")], check=True)


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Writes the belt and logistics sets of transport_sets_table.py (format there) with the functions of tools/transport/gen_transport.py."""

import re
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
from tables_common import Owned, check_keys, files_named, fill_marks, g, load, names, stops, title  # noqa: E402
from transport_sets_table import SETS  # noqa: E402

JAVA = g.ROOT / "src/main/java/com/more_recipes/even_more_recipes/transport/TransportTier.java"
STATS = ("chuteMotion", "chuteExtract", "funnelCooldown", "funnelAmount", "tunnelTimer", "beltSpeed", "vaultWidth", "vaultLength",
         "vaultSlots", "depotStacks", "depotSpeed")
FLOATS = {"chuteMotion", "beltSpeed", "depotSpeed"}
PARTS = ("chute", "filtered_chute", "funnel", "belt_funnel", "tunnel", "vault", "depot", "belt_connector")
BLOCKS = PARTS[:-1]
FILES = "|".join([*PARTS, "andesite_casing", "filtered_funnel"])  # names after "<id>_" of the files gen_transport.py writes


def name_of(s):
    return s.get("name", title(s["id"]))


def stats(s):
    row = re.search(r'\b%s\("%s", "[^"]*", ([^)]*)\)' % (s["like"].upper(), s["like"]), JAVA.read_text(encoding="utf-8"))
    if not row:
        sys.exit("%s: no set called %r to be like" % (s["id"], s["like"]))
    out = dict(zip(STATS, (float(v.strip().rstrip("f")) for v in row.group(1).split(",")[:len(STATS)])))
    if set(s.get("stats", {})) - set(STATS):
        sys.exit("%s: stats are %s" % (s["id"], " ".join(STATS)))
    return {**out, **s.get("stats", {})}


def settle(speed):
    """TransportTier.depotSettleTicks."""
    diff, ticks = 0.5, 0
    while diff >= 1 / 16:
        diff -= diff * min(1, speed / 4)
        ticks += 1
    return ticks


def lang(s, known):
    """The Titanium set's texts with this set's name and numbers."""
    n = stats(s)
    numbers = {
        "chute": [(r"_\d+(\.\d+)?x as fast_", "_%gx as fast_" % n["chuteMotion"]), (r"_\d+ items_", "_%d items_" % n["chuteExtract"])],
        "filtered_chute": [(r"_x\d+(\.\d+)?_", "_x%g_" % n["chuteMotion"]), (r"up to _\d+_", "up to _%d_" % n["chuteExtract"])],
        "funnel": [(r"_\d+ items_", "_%d items_" % n["funnelAmount"]), (r"_\d+ tick_", "_%d tick_" % n["funnelCooldown"])],
        "tunnel": [(r"_\d+ ticks_", "_%d ticks_" % n["tunnelTimer"])],
        "belt_connector": [(r"_\d+(\.\d+)?x as fast_", "_%gx as fast_" % n["beltSpeed"])],
        "vault": [(r"_\d+x\d+x\d+_", "_%dx%dx%d_" % (n["vaultWidth"], n["vaultWidth"], n["vaultLength"])),
                  (r"_\d+ stacks_", "_%d stacks_" % n["vaultSlots"])],
        "depot": [(r"_\d+ stacks_", "_%d stacks_" % (8 + 2 * n["depotStacks"])), (r"_\d+ ticks_", "_%d ticks_" % settle(n["depotSpeed"]))]}
    out = {}
    for part in PARTS:
        key = "%s.%s.titanium_%s" % ("item" if part == "belt_connector" else "block", g.MOD, part)
        for k, v in known.items():
            if k == key or k.startswith(key + "."):
                for pattern, new in numbers.get(part, []) if k.endswith("summary") else []:
                    v, found = re.subn(pattern, new, v, count=1)
                    if not found:
                        sys.exit("the Titanium text changed, no %r in %s" % (pattern, k))
                out[k.replace(".titanium_", ".%s_" % s["id"])] = v.replace("Titanium", name_of(s)).replace("titanium", name_of(s).lower())
    return out


def row(s):
    n = stats(s)
    numbers = ", ".join("%gf" % n[k] if k in FLOATS else "%d" % n[k] for k in STATS)
    return '    %s("%s", "%s", %s,\n        MapColor.%s, %gf, DyeColor.%s),' % (
        s["id"].upper(), s["id"], name_of(s), numbers, s.get("map", "METAL"), s.get("hardness", 5), s.get("dye", "LIGHT_GRAY"))


def main():
    owned, known = Owned(HERE / "generated_transport_sets.json", __file__), names()
    if SETS:
        old = load("transport/gen_transport.py")
        old.TIERS = {s["id"]: stops(s["ramp"]) for s in SETS}
        old.VAULT_KINDS = dict(old.TIERS)
    for s in SETS:
        check_keys(s, {"id", "ramp", "like"}, {"name", "stats", "map", "hardness", "dye"})
        if not (g.DATA / ("tags/item/gated/plates/%s.json" % s["id"])).exists():
            sys.exit("%s: gated/plates/%s is missing: the metal comes first (metals_table.py)" % (s["id"], s["id"]))
    if SETS:
        for make in ("make_textures", "make_chutes", "make_filtered_chutes", "make_funnels", "make_tunnels", "make_belt_connectors",
                     "make_vaults", "make_depots", "make_loot_and_recipes"):
            getattr(old, make)()
    for s in SETS:
        owned.new(s["id"], s, "block.%s.%s_vault" % (g.MOD, s["id"]))
        owned.file(*files_named(r"%s_(?:%s)(?:_.*)?" % (s["id"], FILES)))
        for part in BLOCKS:
            owned.tag("minecraft:block/mineable/pickaxe", "%s_%s" % (s["id"], part))
            owned.tag("minecraft:block/needs_iron_tool", "%s_%s" % (s["id"], part))
        owned.lang(lang(s, known))
    fill_marks(JAVA, [row(s) for s in SETS])
    print("%d transport sets, %d removed" % (len(SETS), owned.finish()))


if __name__ == "__main__":
    main()

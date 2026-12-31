#!/usr/bin/env python3
"""Writes the pipe, pump and tank sets of fluid_sets_table.py (format there): FluidTier constants, GeneratedFluidSets.java, assets, data, lang.
The assets are copies of the Titanium set (the newest plain design) with Steel's textures recoloured."""

import re
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
from fluid_sets_table import SETS  # noqa: E402
from tables_common import Owned, check_keys, fill_marks, g, load, names, stops, title, write_text  # noqa: E402

PACKAGE = g.ROOT / "src/main/java/com/more_recipes/even_more_recipes/tiered_fluids"
PARTS = ("fluid_tank", "steam_engine", "fluid_pipe", "encased_fluid_pipe", "glass_fluid_pipe", "mechanical_pump", "smart_fluid_pipe",
         "fluid_valve", "smart_mechanical_pump")
NEEDED = {"id", "grade", "ramp", "from", "metal"}
OPTIONAL = {"name", "mechanism", "corrosion", "max_temp", "ultra", "engine", "compressed"}

galv = load("frontier/gen_galvanized_fluid_textures.py")


def tiers(s):
    return ("", "compressed_") if s.get("compressed", True) else ("",)


def parts(s):
    return [p for p in PARTS if p != "steam_engine" or s.get("engine", True)]


def recoloured(text, s):
    return text.replace("titanium_", s["id"] + "_").replace("Titanium", s.get("name", title(s["id"])))


def copy(owned, s, src, dst):
    write_text(dst, recoloured(src.read_text(encoding="utf-8"), s))
    owned.file(dst)


def textures(owned, s):
    galv.RAMP = stops(s["ramp"])
    tex = g.ASSETS / "textures/block"
    for pre in tiers(s):
        pairs = [(src, tex / ("%s%s_%s" % (pre, s["id"], folder)) / src.name)
                 for folder in ("fluid_tank", "fluid_pipe") + (("steam_engine",) if s.get("engine", True) else ())
                 for src in sorted((tex / ("%ssteel_%s" % (pre, folder))).glob("*.png"))]
        pairs.append((tex / ("smart_pump/%ssteel_pump.png" % pre), tex / ("smart_pump/%s%s_pump.png" % (pre, s["id"]))))
        galv.recolour_set(pairs)
        owned.file(*(dst for _, dst in pairs))


def assets(owned, s):
    for pre in tiers(s):
        for part in parts(s):
            src, dst = "%stitanium_%s" % (pre, part), "%s%s_%s" % (pre, s["id"], part)
            for rel in ("blockstates/%s.json", "models/item/%s.json"):  # encased and glass pipes are no items
                if (g.ASSETS / (rel % src)).exists():
                    copy(owned, s, g.ASSETS / (rel % src), g.ASSETS / (rel % dst))
            copy(owned, s, g.DATA / ("loot_table/blocks/%s.json" % src), g.DATA / ("loot_table/blocks/%s.json" % dst))
            models = g.ASSETS / "models/block"
            for file in sorted((models / src).rglob("*.json")):
                copy(owned, s, file, models / dst / file.relative_to(models / src))
            for tag in ("mineable/pickaxe", "needs_iron_tool"):
                owned.tag("minecraft:block/" + tag, dst)
        owned.tag("item/smart_mechanical_pumps", "%s%s_smart_mechanical_pump" % (pre, s["id"]))


def recipes(owned, s):
    uid, metal, mechanism = s["id"], s["metal"], s.get("mechanism", g.metal_mechanism(s["metal"]))
    plate, bolt, block = "#%s:gated/plates/%s" % (g.MOD, metal), g.metal_gear(metal, "bolts"), metal + "_sheet_block"
    base = "crafting/fluid_sets/%s/" % uid

    def shapeless(name, ins, out, count=1):
        g.shapeless(base + name, ins, out, count)
        owned.file(g.RECIPES / (base + name + ".json"))

    def pipes(name, pipe, centre, out):
        g.shaped(base + name, ["PPP", "PSP", "PPP"], {"P": pipe, "S": centre}, out, 8)
        owned.file(g.RECIPES / (base + name + ".json"))

    def upgrade(pre, old, sheet, suffix):
        """The whole set of one tier from the set below it."""
        new = "%s%s_" % (pre, uid)
        for part in parts(s):
            if part in ("fluid_tank", "steam_engine", "mechanical_pump", "fluid_valve", "smart_mechanical_pump"):
                shapeless(new + part + suffix, [old + part, sheet, mechanism, bolt, bolt], new + part)
        shapeless(new + "smart_fluid_pipe" + suffix, [old + "smart_fluid_pipe", sheet, mechanism], new + "smart_fluid_pipe")
        pipes(new + "fluid_pipe" + suffix, old + "fluid_pipe", sheet, new + "fluid_pipe")

    old = s["from"] + "_"
    upgrade("", old, plate, "")
    for pre in tiers(s):
        new = "%s%s_" % (pre, uid)
        shapeless(new + "smart_mechanical_pump_combined", [new + "mechanical_pump", new + "smart_fluid_pipe"], new + "smart_mechanical_pump")
    if "compressed_" in tiers(s):
        new = "compressed_%s_" % uid
        g.shaped(base + new + "fluid_tank", ["MS ", "BBB", "RS "], {"S": block, "B": "#c:barrels/wooden", "M": mechanism, "R": bolt},
                 new + "fluid_tank")
        owned.file(g.RECIPES / (base + new + "fluid_tank.json"))
        for part in parts(s):
            if part in ("steam_engine", "mechanical_pump", "smart_fluid_pipe", "fluid_valve", "smart_mechanical_pump"):
                shapeless(new + part, ["%s_%s" % (uid, part), block], new + part)
        pipes(new + "fluid_pipe", uid + "_fluid_pipe", block, new + "fluid_pipe")
        if (g.ASSETS / ("blockstates/compressed_%sfluid_tank.json" % old)).exists():
            upgrade("compressed_", "compressed_" + old, block, "_from_compressed_" + s["from"])


def lang(s, known):
    pattern = re.compile(r"block\.%s\.(%s)titanium_(%s)(\.|$)" % (g.MOD, "|".join(tiers(s)), "|".join(parts(s))))
    out = {recoloured(k, s): recoloured(v, s) for k, v in known.items() if pattern.match(k)}
    name, grade = s.get("name", title(s["id"])), s["grade"]
    text = ("%s pipes, pumps, valves%s: %gx the tank size and pump pressure of Create's." % (
        name, ", tanks and Steam Engine" if s.get("engine", True) else " and tanks", grade))
    if "compressed_" in tiers(s):
        text += " The Compressed set is %gx." % (grade * 10)
    text += {0: " Any acid rusts them.", 2: " They resist mild and strong acids, not superacids.",
             3: " They resist every acid, superacids too."}[s.get("corrosion", 2)]
    if s.get("max_temp"):
        text += " They melt in a fluid hotter than %d K." % s["max_temp"]
    text += " Each block is made from the %s one." % title(s["from"])
    for pre in tiers(s):
        out.update(g.info("%s%s_fluid_tank" % (pre, s["id"]), text))
    return out


def java():
    tier_rows, material_rows, sets = [], [], []
    for s in SETS:
        const = s["id"].upper()
        heat = ", %d" % s["max_temp"] if s.get("max_temp") else ""
        material_rows.append("        %s(%g, Blocks.IRON_BLOCK, %s, %d%s)," % (const, s["grade"], str(bool(s.get("ultra"))).lower(),
                                                                                 s.get("corrosion", 2), heat))
        for pre in tiers(s):
            tier = pre.upper() + const
            tier_rows.append('    %s("%s%s_", Material.%s, %s%s),' % (tier, pre, s["id"], const, "true" if pre else "false",
                                                                      "" if s.get("engine", True) else ", false"))
            sets.append("    public static final FluidSet %s = create(FluidTier.%s);" % (tier, tier))
    fill_marks(PACKAGE / "FluidTier.java", tier_rows, material_rows)
    write_text(PACKAGE / "GeneratedFluidSets.java", """package com.more_recipes.even_more_recipes.tiered_fluids;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.level.ItemLike;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

/** Generated by tools/tables/gen_fluid_sets.py: never edit by hand, add an entry to tools/tables/fluid_sets_table.py instead. */
public final class GeneratedFluidSets {
    private static final List<FluidSet> ALL = new ArrayList<>();
%s
    private GeneratedFluidSets() {}

    private static FluidSet create(FluidTier tier) {
        FluidSet set = new FluidSet(tier, CreateEvenMoreRecipes.BLOCKS, CreateEvenMoreRecipes.ITEMS, CreateEvenMoreRecipes.BLOCK_ENTITY_TYPES);
        ALL.add(set);
        return set;
    }

    /** Loading the class registers everything above. */
    public static void init() {}

    public static List<ItemLike> tabItems() {
        List<ItemLike> items = new ArrayList<>();
        ALL.forEach(set -> items.addAll(set.items()));
        return items;
    }
}
""" % ("\n" + "\n".join(sets) + "\n" if sets else ""))


def check(s):
    uid = s.get("id")
    check_keys(s, NEEDED, OPTIONAL)
    if s.get("corrosion", 2) not in (0, 2, 3):
        sys.exit("%s: corrosion is 0, 2 or 3" % uid)
    for part in ("fluid_tank", "smart_mechanical_pump") + (("steam_engine",) if s.get("engine", True) else ()):
        if s["from"] != uid and not (g.ASSETS / ("blockstates/%s_%s.json" % (s["from"], part))).exists():
            sys.exit("%s: there is no %s_%s to upgrade from (another \"from\", or \"engine\": False)" % (uid, s["from"], part))
    for path in ("data/createevenmorerecipes/tags/item/gated/plates/%s.json", "data/createevenmorerecipes/tags/item/gated/" + g.PARTS.get(s["metal"], "bolts") + "/%s.json",
                 "assets/createevenmorerecipes/blockstates/%s_sheet_block.json"):
        if not (g.ROOT / "src/main/resources" / (path % s["metal"])).exists():
            sys.exit("%s: %s is missing: \"metal\" needs its sheet, bolt and sheet block first" % (uid, path % s["metal"]))


def main():
    owned, known = Owned(HERE / "generated_fluid_sets.json", __file__), names()
    for s in SETS:
        check(s)
        owned.new(s["id"], s, "block.%s.%s_fluid_tank" % (g.MOD, s["id"]))
        textures(owned, s)
        assets(owned, s)
        recipes(owned, s)
        owned.lang(lang(s, known))
    java()
    print("%d fluid sets, %d removed" % (len(SETS), owned.finish()))


if __name__ == "__main__":
    main()

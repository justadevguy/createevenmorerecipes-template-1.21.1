"""The decor blocks of a metal of metals_table.py with "blocks": True (gen_metals.py calls this): casing, encased shaft and cogwheels,
plating (slab, stairs, wall), grating, catwalk (stairs), bars, door and lamp. Java: util/MetalBlocks, listed in
util/GeneratedMetalSets. Textures are the Steel ones in the metal's ramp, models and blockstates copies of Steel's and Cast Iron's."""

import re

from tables_common import g, load, stops, write_text

JAVA = g.JAVA / "util/GeneratedMetalSets.java"
TEX = g.ASSETS / "textures"
# suffix: shown name. The door is an item tag / lang "item".
NAMES = {"casing": "Casing", "encased_shaft": "Encased Shaft", "encased_cogwheel": "Encased Cogwheel",
         "encased_large_cogwheel": "Encased Large Cogwheel", "plating": "Plating", "plating_slab": "Plating Slab",
         "plating_stairs": "Plating Stairs", "plating_wall": "Plating Wall", "grating": "Grating", "catwalk": "Catwalk",
         "catwalk_stairs": "Catwalk Stairs", "bars": "Bars", "door": "Door", "lamp": "Lamp"}


def textures(owned, uid, ramp):
    recolour = load("titanium/gen_titanium_assets.py").recolour_file
    for src, dst in (
            ("block/steel_casing", "block/%s_casing"), ("block/steel_casing_connected", "block/%s_casing_connected"),
            ("block/steel_casing_end", "block/%s_casing_end"), ("block/steel_casing_opening", "block/%s_casing_opening"),
            ("block/steel_encased_cogwheel_side", "block/%s_encased_cogwheel_side"),
            ("block/steel_encased_cogwheel_side_connected", "block/%s_encased_cogwheel_side_connected"),
            ("block/steel_decor/steel_catwalk", "block/%s_decor/%s_catwalk"),
            ("block/steel_decor/steel_catwalk_plate", "block/%s_decor/%s_catwalk_plate"),
            ("block/steel_decor/steel_grating", "block/%s_decor/%s_grating"),
            ("block/infrastructure/steel_plating", "block/infrastructure/%s_plating"),
            ("block/infrastructure/steel_bars", "block/infrastructure/%s_bars"),
            ("block/infrastructure/steel_door_bottom", "block/infrastructure/%s_door_bottom"),
            ("block/infrastructure/steel_door_top", "block/infrastructure/%s_door_top"),
            ("item/infrastructure/steel_door", "item/infrastructure/%s_door")):
        dst = dst.replace("%s", uid) + ".png"
        recolour(src + ".png", dst, ramp=stops(ramp), grey_only="casing" in dst or "door" in dst)
        owned.file(TEX / dst)
    lamp = g.plate(tuple(int(ramp[len(ramp) // 2][i:i + 2], 16) for i in (0, 2, 4)))
    g.rect(lamp, 3, 3, 13, 13, (250, 240, 190))
    g.rect(lamp, 5, 5, 11, 11, (255, 253, 232))
    g.save_texture("block/%s_decor/%s_lamp" % (uid, uid), lamp)
    owned.file(TEX / ("block/%s_decor/%s_lamp.png" % (uid, uid)))


def copy(owned, source, target, uid, prefix):
    """A Steel or Cast Iron JSON file with every `<prefix>` at the start of a word turned into `<uid>_`."""
    text = re.sub(r"(?<![A-Za-z])%s" % prefix, uid + "_", source.read_text(encoding="utf-8"))
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(text, encoding="utf-8")
    owned.file(target)


def assets(owned, uid):
    models = g.ASSETS / "models/block"
    for prefix, suffixes, folder in (("cast_iron_", ("casing", "encased_shaft", "encased_cogwheel", "encased_large_cogwheel"), ""),
                                     ("steel_", ("plating", "plating_slab", "plating_stairs", "plating_wall", "bars", "door"),
                                      "infrastructure"),
                                     ("steel_", ("catwalk", "catwalk_stairs", "grating"), "")):
        for suffix in suffixes:
            for kind in ("blockstates", "models/item"):
                copy(owned, g.ASSETS / kind / (prefix + suffix + ".json"), g.ASSETS / kind / ("%s_%s.json" % (uid, suffix)), uid, prefix)
            copy(owned, g.DATA / ("loot_table/blocks/%s%s.json" % (prefix, suffix)),
                 g.DATA / ("loot_table/blocks/%s_%s.json" % (uid, suffix)), uid, prefix)
        # the block models: <prefix><suffix>*.json of exactly these families (not e.g. cast_iron_encased_fluid_pipe)
        family = re.compile(r"%s(%s)(_(top|bottom|top_bottom|inner|outer|side|side_tall|post|post_ends|cap|cap_alt|side_alt|inventory|"
                            r"left|right|left_open|right_open|bottom_left|bottom_left_open|bottom_right|bottom_right_open|top_left|"
                            r"top_left_open|top_right|top_right_open|slab_top|stairs_inner|stairs_outer|wall_inventory|wall_post|"
                            r"wall_side|wall_side_tall))*$" % (prefix, "|".join(suffixes)))
        for path in sorted((models / folder).glob(prefix + "*.json")):
            if family.match(path.stem):
                copy(owned, path, models / folder / path.name.replace(prefix, uid + "_", 1), uid, prefix)
    lamp = uid + "_lamp"
    g.write_json(g.ASSETS / ("blockstates/%s.json" % lamp), {"variants": {"": {"model": g.ref("block/" + lamp)}}})
    g.write_json(models / (lamp + ".json"), {"parent": "minecraft:block/cube_all",
                                             "textures": {"all": g.ref("block/%s_decor/%s" % (uid, lamp))}})
    g.block_item(lamp, g.ref("block/" + lamp))
    g.loot(lamp)
    owned.file(g.ASSETS / ("blockstates/%s.json" % lamp), models / (lamp + ".json"), g.ASSETS / ("models/item/%s.json" % lamp),
               g.DATA / ("loot_table/blocks/%s.json" % lamp))


def recipes(owned, uid):
    def gated(form):
        return "#%s:gated/%s/%s" % (g.MOD, form, uid)

    def own(suffix):
        return "%s_%s" % (uid, suffix)

    folder = "crafting/metal_blocks/"
    written = []

    def shaped(suffix, pattern, key, count):
        g.shaped(folder + own(suffix), pattern, key, own(suffix), count, "building")
        written.append(folder + own(suffix))

    def cut(name, source, suffix, count):
        g.stonecutting("stonecutting/metal_blocks/" + name, source, own(suffix), count)
        written.append("stonecutting/metal_blocks/" + name)

    plate, plating = gated("plates"), own("plating")
    g.write_json(g.RECIPES / ("item_application/%s.json" % own("casing")), {
        "type": "create:item_application", "ingredients": [g.ing("create:andesite_casing"), g.ing(plate)],
        "results": [g.out(own("casing"))]})
    written.append("item_application/" + own("casing"))
    shaped("plating", ["PB", "BP"], {"P": plate, "B": own("bolts")}, 4)
    shaped("plating_slab", ["###"], {"#": plating}, 6)
    shaped("plating_stairs", ["#  ", "## ", "###"], {"#": plating}, 4)
    shaped("plating_wall", ["###", "###"], {"#": plating}, 6)
    shaped("bars", ["###", "###"], {"#": gated("ingots")}, 16)
    shaped("door", ["##", "##", "##"], {"#": plate}, 3)
    shaped("catwalk", ["###"], {"#": plate}, 6)
    shaped("catwalk_stairs", ["#  ", "## ", "###"], {"#": own("catwalk")}, 4)
    shaped("grating", ["SB", "BS"], {"S": plate, "B": "minecraft:iron_bars"}, 4)
    shaped("lamp", ["RPR", "PGP", "RPR"], {"R": gated("rods"), "P": plate, "G": "minecraft:glowstone"}, 4)
    cut(own("plating_slab"), plating, "plating_slab", 2)
    cut(own("plating_stairs"), plating, "plating_stairs", 1)
    cut(own("plating_wall"), plating, "plating_wall", 1)
    cut(own("catwalk_from_sheet"), plate, "catwalk", 2)
    cut(own("catwalk_stairs_from_catwalk"), own("catwalk"), "catwalk_stairs", 1)
    cut(own("grating_from_sheet"), plate, "grating", 2)
    owned.file(*(g.RECIPES / (path + ".json") for path in written))


def blocks(owned, m, name):
    uid = m["id"]
    textures(owned, uid, m["ramp"])
    assets(owned, uid)
    recipes(owned, uid)
    ids = ["%s_%s" % (uid, suffix) for suffix in NAMES]
    for block in ids:
        owned.tag("minecraft:block/mineable/pickaxe", block)
        owned.tag("minecraft:block/needs_iron_tool", block)
    for kind in ("block", "item"):
        owned.tag("create:%s/casing" % kind, uid + "_casing")
    for tag, suffixes in (("doors", ["door"]), ("walls", ["plating_wall"]), ("slabs", ["plating_slab"]),
                          ("stairs", ["plating_stairs", "catwalk_stairs"])):
        for suffix in suffixes:
            owned.tag("minecraft:block/" + tag, "%s_%s" % (uid, suffix))
    owned.lang({"%s.%s.%s_%s" % ("item" if suffix == "door" else "block", g.MOD, uid, suffix): "%s %s" % (name, shown)
                for suffix, shown in NAMES.items()})
    owned.lang(g.info(uid + "_casing", "%s Casing: an Andesite Casing and a %s Sheet, applied with Create's casing application. It encases "
                      "shafts and cogwheels, and the set has plating, grating, catwalks, bars, a door and a lamp." % (name, name)))


def java(metals):
    rows = "".join('        MetalBlocks.set("%s", MapColor.%s, %gf, %gf);\n' % (
        m["id"], m.get("map", "METAL"), m.get("hardness", 5.5), m.get("resistance", 7)) for m in metals if m.get("blocks"))
    write_text(JAVA, """package com.more_recipes.even_more_recipes.util;

%s/** Generated by tools/tables/gen_metals.py: never edit by hand, put "blocks": True on a metal in tools/tables/metals_table.py. */
public final class GeneratedMetalSets {

    private GeneratedMetalSets() {}

    /** Registers every set. */
    public static void init() {
%s    }
}
""" % ("import net.minecraft.world.level.material.MapColor;\n\n" if rows else "", rows))

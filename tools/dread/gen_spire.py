"""Dread Trials II chat 2: art, models, loot, recipe and text of the Dread Seal, the Dread Gauntlet, the Dread Monitor and the
Spire Chart. Run after editing: python3 tools/dread/gen_spire.py. Java: src/.../dread/DreadSpire.java. The Spire and its
shrines are entries of tools/tables/structures_table.py; the Gauntlet's hall is in gen_sanctum.py."""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g

M = g.MOD
PURPLE = [(0.0, (24, 6, 40)), (0.4, (84, 26, 128)), (0.75, (156, 72, 216)), (1.0, (232, 190, 255))]


def tint(name, source, ramp=PURPLE):
    g.save_texture("block/dread/" + name, g.recolour(g.minecraft_texture("block/" + source), ramp))
    return "%s:block/dread/%s" % (M, name)


def box(a, b, texture):
    return {"from": list(a), "to": list(b), "faces": {d: {"texture": "#" + texture} for d in
                                                     ("down", "up", "north", "south", "west", "east")}}


def block(name, textures, elements, loot=False):
    g.write_json(g.ASSETS / ("models/block/%s.json" % name), {"parent": "minecraft:block/block",
                 "textures": dict(textures, particle=textures[next(iter(textures))]), "elements": elements})
    g.write_json(g.ASSETS / ("blockstates/%s.json" % name), {"variants": {"": {"model": "%s:block/%s" % (M, name)}}})
    g.block_item(name, "%s:block/%s" % (M, name))
    if loot:
        g.loot(name)
    else:  # like the war drum: it cannot be broken off its spot and drops nothing
        g.write_json(g.DATA / ("loot_table/blocks/%s.json" % name), {"type": "minecraft:block", "pools": []})


stone = tint("seal_stone", "polished_blackstone")
rune = tint("seal_rune", "crying_obsidian")
metal = tint("seal_metal", "iron_block")
screen = tint("monitor_screen", "sculk")

block("dread_seal", {"stone": stone, "rune": rune}, [box((1, 0, 1), (15, 3, 15), "stone"), box((3, 3, 3), (13, 5, 13), "rune"),
                                                     box((6, 5, 6), (10, 9, 10), "rune")])
block("dread_gauntlet", {"stone": stone, "metal": metal, "rune": rune}, [
    box((2, 0, 2), (14, 4, 14), "stone"), box((7, 4, 7), (9, 14, 9), "metal"), box((5, 12, 6), (11, 16, 10), "rune")])
block("dread_monitor", {"metal": metal, "screen": screen, "stone": stone}, [
    box((3, 0, 3), (13, 2, 13), "stone"), box((7, 2, 7), (9, 6, 9), "metal"), box((1, 6, 6), (15, 15, 10), "metal"),
    box((2, 7, 5), (14, 14, 6), "screen"), box((2, 7, 10), (14, 14, 11), "screen")], loot=True)
g.tag("minecraft:block/mineable/pickaxe", ["dread_monitor", "dread_seal", "dread_gauntlet", "dread_waygate"])
block("dread_waygate", {"stone": stone, "rune": rune, "screen": screen}, [
    box((0, 0, 5), (3, 16, 11), "stone"), box((13, 0, 5), (16, 16, 11), "stone"), box((3, 13, 5), (13, 16, 11), "rune"),
    box((3, 0, 7), (13, 13, 9), "screen")])

g.save_texture("item/spire_chart", g.recolour(g.minecraft_texture("item/filled_map"), PURPLE))
g.flat_item("spire_chart", "%s:item/spire_chart" % M)
g.save_texture("item/rift_chart", g.recolour(g.minecraft_texture("item/filled_map"),
                                              [(0.0, (8, 30, 34)), (0.5, (40, 120, 130)), (1.0, (200, 250, 250))]))
g.flat_item("rift_chart", "%s:item/rift_chart" % M)
# Dread Trials III chat 3: charts to the surface incursions
for chart, stops in (("gatehouse_chart", [(0.0, (24, 8, 36)), (0.5, (112, 60, 150)), (1.0, (244, 214, 150))]),
                     ("incursion_chart", [(0.0, (30, 8, 24)), (0.5, (150, 50, 90)), (1.0, (250, 214, 230))]),
                     ("bastion_chart", [(0.0, (10, 8, 18)), (0.5, (78, 70, 120)), (1.0, (220, 190, 110))])):
    g.save_texture("item/" + chart, g.recolour(g.minecraft_texture("item/filled_map"), stops))
    g.flat_item(chart, "%s:item/%s" % (M, chart))
g.write_json(g.DATA / "tags/worldgen/structure/dread_bastion.json", {"values": [M + ":dread_bastion"]})
g.write_json(g.DATA / "tags/worldgen/structure/dread_gatehouse.json", {"values": [M + ":dread_gatehouse"]})
g.write_json(g.DATA / "tags/worldgen/structure/dread_incursion.json", {"values": [M + ":dread_camp", M + ":dread_watch"]})
g.write_json(g.DATA / "tags/worldgen/structure/dread_rift.json", {"values": [M + ":dread_rift"]})
g.write_json(g.DATA / "tags/worldgen/structure/dread_spire.json", {"values": [M + ":dread_spire"]})

g.shaped("crafting/dread_monitor", [" S ", "IGI", " L "],
         {"S": "dreadite_shard", "I": "minecraft:iron_ingot", "G": "minecraft:glass_pane", "L": "dread_lantern"}, "dread_monitor")


def item(name, weight, count=(1, 1), functions=()):
    entry = {"type": "minecraft:item", "name": name if ":" in name else M + ":" + name, "weight": weight}
    fns = list(functions)
    if count != (1, 1):
        fns.append({"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": count[0], "max": count[1]}})
    if fns:
        entry["functions"] = fns
    return entry


# paid once per player at rounds 5, 10, 15 and 20
g.write_json(g.DATA / "loot_table/dread/gauntlet_milestone.json", {"type": "minecraft:chest", "pools": [
    {"rolls": 3, "entries": [item("minecraft:diamond", 4, (1, 3)), item("minecraft:golden_apple", 3, (1, 2)),
                             item("minecraft:experience_bottle", 4, (6, 12)), item("dreadite_shard", 2, (1, 2)),
                             item("dread_ward", 2, (1, 2))]},
    {"rolls": 1, "entries": [item("sigil_" + n, 1) for n in
                             ("embers", "frost", "leech", "storm", "bulwark", "vigor", "swiftness", "delving")]}]})

K = "%s." % M
text = {
    "block.%s.dread_waygate" % M: "Dread Waygate",
    "block.%s.dread_waygate.tooltip.summary" % M: "Right-click to step into the nearest _Dread Sanctum_. A second gate there leads back.",
    K + "dread.waygate.none": "The gate finds no Sanctum to open onto",
    "block.%s.dread_seal" % M: "Dread Seal",
    "block.%s.dread_gauntlet" % M: "Dread Gauntlet",
    "block.%s.dread_monitor" % M: "Dread Monitor",
    "block.%s.dread_monitor.tooltip.summary" % M: "Reads the nearest _Dread Gauntlet_, your best score and your pacts.",
    "item.%s.bastion_chart" % M: "Bastion Chart",
    K + "dread.bastion_chart.none": "The chart finds no Bastion near here",
    K + "dread.bastion_chart.map": "Bastion Map",
    "item.%s.gatehouse_chart" % M: "Gatehouse Chart",
    K + "dread.gatehouse_chart.none": "The chart finds no Gatehouse near here",
    K + "dread.gatehouse_chart.map": "Gatehouse Map",
    "item.%s.incursion_chart" % M: "Incursion Chart",
    K + "dread.incursion_chart.none": "The chart finds no incursion near here",
    K + "dread.incursion_chart.map": "Incursion Map",
    "item.%s.rift_chart" % M: "Rift Chart",
    K + "dread.rift_chart.none": "The chart finds no Rift near here",
    K + "dread.rift_chart.map": "Rift Map",
    "item.%s.spire_chart" % M: "Spire Chart",
    K + "dread.spire_chart.none": "The chart finds no Spire near here",
    K + "dread.spire_chart.map": "Spire Map",
    K + "dread.gauntlet.round": "Dread Gauntlet: round %s",
    K + "dread.gauntlet.milestone": "Round %s cleared: the Gauntlet pays you",
    K + "dread.gauntlet.over": "The Gauntlet ends: %s rounds cleared",
    K + "dread.monitor.none": "No Gauntlet near",
    K + "dread.monitor.round": "Round %s, %s foes left",
    K + "dread.monitor.resting": "Gauntlet resting (last: %s rounds)",
    K + "dread.monitor.best": "%s's best: %s rounds",
    K + "display_source.dread_monitor": "Dread Monitor",
    K + "display_source.dread_monitor.mode": "Shows",
    K + "display_source.dread_monitor.mode.status": "Gauntlet and pacts",
}
text.update(g.info("dread_gauntlet", "An endless arena in the new wing of the Dread Sanctum. Use it to start: rounds grow "
                   "harder, more so under a Dread Omen. Every fifth round up to the twentieth pays you once. Its foes drop nothing."))
text.update(g.info("dread_waygate", "Stands in a Dread Gatehouse. Right-click it to reach the nearest Dread Sanctum, old worlds "
                   "included; the gate it sets there takes you back. The first use can take a moment."))
text.update(g.info("dread_monitor", "Use it near a Dread Gauntlet to read the round, your best score and your pacts, or read "
                   "it with a Display Link."))
text.update(g.info("dread_seal", "A boss of the Dread Spire waits under it: use it to call them. The Sovereign's takes a "
                   "Dread Key, handed back if you leave."))
text.update(g.info("spire_chart", "Found in Dread Shrines. Use it for a map to the nearest Dread Spire, a tower of six floors "
                   "with the Chain Warden halfway and the Dread Sovereign at the top."))
text.update(g.info("rift_chart", "Found in the Dread Spire and its shrines. Use it for a map to the nearest Dread Rift, a "
                   "chasm deep underground with the Ascended Guardian at its end."))
g.lang(text)

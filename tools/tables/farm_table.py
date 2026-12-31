"""Farm and animal area machines, one entry each: run tools/tables/gen_farm.py after editing. An entry gives the machine with its
Compressed and Supercompressed versions: code, art, crafting, names and JEI page. Shaft below; reach grows with speed and goggles show
it, as on the other farm machines (guide/systems/nature.md).

An entry is a dict:
  id      "wool_comber"
  works   one of
            ("animals", ["minecraft:sheep"], ["minecraft:string"])   every adult in reach gives these, once every `every` ticks
            ("raiders", ["minecraft:pillager"], ["omen_essence"], ["4x omen_essence"])   as "animals", and a raid captain
                                                                    gives the third list instead
            ("harvest", "#minecraft:crops")     blocks or a "#tag": ripe ones (highest "age") give their drops and start over
            ("stalks", "minecraft:sugar_cane")  cuts what stands on its own kind, the lowest block stays
            ("plant", "minecraft:farmland")     plants the seeds put into it on free spots above this soil
  look    (shape, accent RGB); shapes: press drum hood hopper tank tower bed
  metal   cast_iron | bronze | steel | titanium | carbon_steel | blazesteel | cryosteel: plates, gears, sheet block, casing colour (the
                    Supercompressed upgrade metal is art.SUPER_LINE)
  craft   (top, centre) of the plain recipe CTC/PMP/CKC (C plate, P centre, M mechanism, K shaft), or (pattern, key)
  info    what it does, in a sentence
Optional:
  ponder  False: no Ponder scene (write your own in scenes_table.py); without it one is written
  every   "animals": ticks before an animal gives again (3000)
  feed    "animals": an item used up each time ("minecraft:wheat")
  name, mechanism (default "thermal_mechanism"), map (MapColor constant, default METAL)

Example:
  {"id": "wool_comber", "works": ("animals", ["minecraft:sheep"], ["minecraft:string"]), "every": 2400, "look": ("hopper", (210, 200, 170)),
   "metal": "steel", "craft": ("minecraft:iron_bars", "create:brass_ingot"), "info": "Combs loose fibre off sheep."},
"""

FARMS = [
    # Bad Omen chat 1
    {"id": "omen_collector", "works": ("raiders", ["minecraft:pillager", "minecraft:vindicator", "minecraft:evoker", "minecraft:illusioner"],
                                      ["omen_essence"], ["4x omen_essence"]), "every": 2400, "look": ("hood", (116, 70, 148)), "metal": "bronze",
     "craft": (["PHP", "PMP", "CKC"], {"P": "#c:plates/brass", "H": "minecraft:amethyst_shard", "M": "create:precision_mechanism",
                                       "C": "create:andesite_casing", "K": "create:shaft"}),
     "info": "Draws Omen Essence out of illagers in reach without hurting them. Raid captains give four times as much."},
]

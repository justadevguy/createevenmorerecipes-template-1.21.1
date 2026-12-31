"""Ponder structures of the Culinary II update (read by tools/gen_ponder_structures.py).

Scenes: culinary/ponder/scenes/Culinary2FarmScenes, Culinary2KitchenScenes and Culinary2DiningScenes (ids `culinary2/<name>`), files
`ponder/culinary2/<name>.nbt`. Same conventions as `ponder/culinary.py` (machines on a motor set into the plate, a Blaze Burner against
the back of a heated machine, everything shown piece by piece by the scene).

farm: ten crops on farmland (x 1-10, z 1-2: the back row ripe, the front row young), farmland (x 1-7, z 4) with the three berry bushes
  (x 1-3) and the four herbs (x 4-7) at y = 2, a planks wall (10, 1-2, 4) with a Large Spice Rack (10, 2, 5), four farm decor blocks
  at z = 7 (Compost Bin 1, Produce Crate 2, Garden Trough 3, Herb Planter 5).
orchard: grass at (3, 1, 3) and (9, 1, 3) with a lemon tree and a peach tree (log trunk y 2-4, fruiting leaves y 4-6, ripe leaves mixed,
  (4, 5, 4) always ripe); four saplings on dirt (5-8, 1, 6) at y = 2; Fruit Crate (1, 1, 6), Orchard Ladder (4, 1, 4), Picking Basket (11, 1, 6).
pressing: Cold Press (2, 1, 3), Culturing Crock (8, 1, 3).
meat: Butcher's Block (2, 1, 3), Sausage Stuffer (7, 1, 3), BBQ Smoker (12, 1, 3) with a burner (12, 1, 2).
wok: Wok Station (2, 1, 3), Soup Pot (7, 1, 3), Griddle (12, 1, 3), each with a burner at z = 2.
world: back row (z = 2) Tortilla Press (2), Tandoor Oven (7) and Steamer (12) with burners at z = 1 for the last two; front row (z = 6)
  Sushi Counter (2) and Sandwich Station (7).
feasts: a planks table (x 1-13, y 1, z 3) with the six Feasts on it at y = 2 (x 2, 4, 6, 8, 10, 12).
plant: Dairy & Cannery Plant, the Food Factory scene's layout (controller (3, 1, 1), shell x 1-5, y 1-4, z 1-5, four hatches, a Kinetic
  Input Port on top).
dishwasher: Dishwasher (2, 1, 3) with a water tank (4, 1, 3) piped in at (3, 1, 3); Refrigerator (8, 1, 3) with a Cold Plate (8, 1, 2), a
  pipe (8, 1, 1) and a coolant tank (8, 1, 0); kitchen decor at z = 6: Stove (11), Range Hood above it (11, 2, 6), Prep Counter (13) with a
  Hanging Pot Rack above it (13, 2, 6).
twins: Wok Station (2, 1, 2) and Compressed Wok Station (6, 1, 2) with burners at z = 1; Butcher's Block (2, 1, 6) and Compressed
  Butcher's Block (6, 1, 6).
"""

from gen_ponder_structures import Structure, burner, motor, ours, pipe, tank
from ponder.culinary import cold_plate_rig, machine
from ponder.multiblocks import hatch, put_shell

CROPS2_ROW = ["soybean", "ginger", "sesame", "bell_pepper", "eggplant", "cabbage", "spinach", "zucchini", "sweet_potato", "peanut"]
BUSHES = ["strawberry_bush", "blueberry_bush", "raspberry_bush", "basil_bush", "mint_bush", "rosemary_bush", "thyme_bush"]


def farm():
    s = Structure("culinary2/farm", 13, 4, 9)
    for i, crop in enumerate(CROPS2_ROW):
        x = i + 1
        for z, age in ((1, 3), (2, 1)):
            s.put(x, 1, z, "minecraft:farmland", moisture=7)
            s.put(x, 2, z, ours(crop + "_plant"), age=age)
    for i, bush in enumerate(BUSHES):
        s.put(i + 1, 1, 4, "minecraft:farmland", moisture=7)
        s.put(i + 1, 2, 4, ours(bush), age=3 if i % 2 == 0 else 2)
    for y in (1, 2):
        s.put(10, y, 4, "minecraft:oak_planks")
    s.put(10, 2, 5, ours("large_spice_rack"), facing="south")
    for x, piece in ((1, "compost_bin"), (2, "produce_crate"), (3, "garden_trough"), (5, "herb_planter")):
        s.put(x, 1, 7, ours(piece))
    return s


def tree(s, cx, cz, leaves):
    """A small fruit tree: a log trunk (y 2-4) on grass and a blob of fruiting leaves (y 4-6)."""
    s.put(cx, 1, cz, "minecraft:grass_block")
    for y in (2, 3, 4):
        s.put(cx, y, cz, "minecraft:oak_log", axis="y")
    for y, radius in ((4, 2), (5, 2), (6, 1)):
        for dx in range(-radius, radius + 1):
            for dz in range(-radius, radius + 1):
                if (dx, dz) == (0, 0) and y <= 5:
                    continue
                if radius == 2 and abs(dx) == 2 and abs(dz) == 2:
                    continue
                if radius == 1 and abs(dx) + abs(dz) == 2:
                    continue
                x, z = cx + dx, cz + dz
                ripe = (x * 5 + z * 3 + y) % 3 == 0 or (x, y, z) == (4, 5, 4)
                s.put(x, y, z, ours(leaves), ripe=ripe, distance=1, persistent=True)


def orchard():
    s = Structure("culinary2/orchard", 13, 8, 8)
    tree(s, 3, 3, "lemon_leaves")
    tree(s, 9, 3, "peach_leaves")
    for i, name in enumerate(("lemon", "orange", "olive", "peach")):
        s.put(5 + i, 1, 6, "minecraft:dirt")
        s.put(5 + i, 2, 6, ours(name + "_sapling"), stage=0)
    s.put(1, 1, 6, ours("fruit_crate"))
    s.put(4, 1, 4, ours("orchard_ladder"))
    s.put(11, 1, 6, ours("picking_basket"))
    return s


def pressing():
    s = Structure("culinary2/pressing", 11, 4, 7)
    machine(s, 2, 3, "cold_press")
    machine(s, 8, 3, "culturing_crock")
    return s


def meat():
    s = Structure("culinary2/meat", 15, 4, 7)
    machine(s, 2, 3, "butchers_block")
    machine(s, 7, 3, "sausage_stuffer")
    machine(s, 12, 3, "bbq_smoker", burner_behind=True)
    return s


def wok():
    s = Structure("culinary2/wok", 15, 4, 7)
    machine(s, 2, 3, "wok_station", burner_behind=True)
    machine(s, 7, 3, "soup_pot", burner_behind=True)
    machine(s, 12, 3, "griddle", burner_behind=True)
    return s


def world():
    s = Structure("culinary2/world", 15, 4, 9)
    machine(s, 2, 2, "tortilla_press")
    machine(s, 7, 2, "tandoor_oven", burner_behind=True)
    machine(s, 12, 2, "steamer", burner_behind=True)
    machine(s, 2, 6, "sushi_counter")
    machine(s, 7, 6, "sandwich_station")
    return s


def feasts():
    s = Structure("culinary2/feasts", 15, 4, 7)
    for x in range(1, 14):
        s.put(x, 1, 3, "minecraft:spruce_planks")
    for x, feast in zip((2, 4, 6, 8, 10, 12), ("roast_turkey", "pot_roast", "paella_pan", "hot_pot", "fondue_set", "sushi_boat")):
        s.put(x, 2, 3, ours(feast), servings=6)
    return s


def plant():
    s = Structure("culinary2/plant", 7, 8, 8)
    put_shell(s, 3, 1, 1, 5, 4, 5, "dairy_plant_casing", "dairy_cannery_plant_controller")
    burner(s, 3, 0, 1, "south")
    hatch(s, 2, 2, 1, "gm_item_input_hatch", "steel")
    hatch(s, 2, 3, 1, "gm_fluid_input_hatch", "steel")
    hatch(s, 4, 2, 1, "gm_item_output_hatch", "steel")
    hatch(s, 4, 3, 1, "gm_fluid_output_hatch", "steel")
    s.put(3, 4, 3, ours("gm_kinetic_input_port"), axis="y", tier="steel")
    s.put(3, 5, 3, "create:shaft", axis="y")
    motor(s, 3, 6, 3, "down")
    return s


def dishwasher():
    s = Structure("culinary2/dishwasher", 16, 4, 9)
    machine(s, 2, 3, "dishwasher")
    pipe(s, 3, 1, 3, "west", "east")
    tank(s, 4, 1, 3)
    s.put(8, 1, 3, ours("refrigerator"), facing="south")
    cold_plate_rig(s, 8, 3)
    s.put(11, 1, 6, ours("stove"), facing="south")
    s.put(11, 2, 6, ours("range_hood"), facing="south")
    s.put(13, 1, 6, ours("prep_counter"))
    s.put(13, 2, 6, ours("hanging_pot_rack"))
    return s


def twins():
    s = Structure("culinary2/twins", 9, 4, 9)
    machine(s, 2, 2, "wok_station", burner_behind=True)
    machine(s, 6, 2, "compressed_wok_station", burner_behind=True)
    machine(s, 2, 6, "butchers_block")
    machine(s, 6, 6, "compressed_butchers_block")
    return s


STRUCTURES = [farm, orchard, pressing, meat, wok, world, feasts, plant, dishwasher, twins]

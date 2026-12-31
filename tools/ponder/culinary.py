"""Ponder structures of the Culinary update (read by tools/gen_ponder_structures.py).

Scenes: culinary/ponder/scenes/CulinaryScenes and CulinaryBarScenes (ids `culinary/<name>`), files `ponder/culinary/<name>.nbt`.
Every scene shows its finished build piece by piece; states the blocks only reach on the server (a running recipe, heat, a
filled tank) are set by the scene. Kitchen machines are shaft-driven from below: a motor set into the plate (y = 0) under each
one, as in the Pressure Cooker scene; a heated machine has its Blaze Burner against its back (north, the machines face south).

crops: a 7 x 5 field (x 1-7, z 1-5) of farmland at y = 1 with a ripe-or-young mix of the ten crops at y = 2 and a Crop Harvester
  (4, 1, 3) on a motor; farmland (9, 1, 1-3) with a Tea Bush (9, 2, 1) and a Grape Trellis (9, 2, 3); a Spice Rack (9, 2, 6) on a
  planks wall (9, 1-2, 5).
bakery: Proofing Cabinet (2, 1, 3), Brick Oven (6, 1, 3) with a burner (6, 1, 2), Noodle Press (10, 1, 3).
fryer_plating: Deep Fryer (2, 1, 3) with a burner (2, 1, 2) and an oil tank (4, 1, 3) piped in at (3, 1, 3); Plating Station (8, 1, 3).
sweets_dairy: Confectionery Kettle (2, 1, 3) with a burner (2, 1, 2); Ice Cream Churn (7, 1, 3) with a Cold Plate (7, 1, 2), a pipe
  (7, 1, 1) and a coolant tank (7, 1, 0); Cheese Cave (12, 1, 3).
preserves: Pickling Crock (2, 1, 3) with a water tank (4, 1, 3) piped in at (3, 1, 3); Canning Line (8, 1, 3) with a burner (8, 1, 2).
tea_coffee: back row (z = 2) Withering Rack (2, 1, 2) and Tea Press (7, 1, 2) with a burner (7, 1, 1); front row (z = 6) Coffee Roaster
  (2, 1, 6) with a burner (2, 1, 5) and Espresso Machine (7, 1, 6) with a burner (7, 1, 5).
bar: Cocktail Shaker (2, 1, 3) with a Beverage Tap (3, 1, 3) on its east face; Soda Fountain (8, 1, 3) with a Cold Plate (8, 1, 2), a
  pipe (8, 1, 1), a coolant tank (8, 1, 0) and a Beverage Tap (9, 1, 3).
food_factory: Food Factory (Steel tier, 5 x 4 x 5): controller (3, 1, 1) facing north over a Blaze Burner (3, 0, 1) set into the plate,
  shell x 1-5, y 1-4, z 1-5, an item input hatch (2, 2, 1), a fluid input hatch (2, 3, 1), an item output hatch (4, 2, 1), a fluid
  output hatch (4, 3, 1) and a Kinetic Input Port on top (3, 4, 3) turned by a shaft (3, 5, 3) and a motor (3, 6, 3).
twins_pantry: Brick Oven (2, 1, 2) and Compressed Brick Oven (6, 1, 2), each with a burner at z = 1; Pantry Cabinet (10, 1, 2) and Food
  Display Case (12, 1, 2); a dining row at z = 5: Dining Table (2), Dining Chair (3), Bar Stool (5), Bistro Table (6), Plate Setting
  (8), Bakery Counter (10), Market Stall (12), Striped Awning (13).
"""

from gen_ponder_structures import Structure, burner, motor, ours, pipe, tank
from ponder.multiblocks import hatch, put_shell


def machine(s, x, z, block, burner_behind=False, y=1):
    """A kitchen machine facing south on a motor set into the plate, with a Blaze Burner against its back when asked."""
    motor(s, x, y - 1, z, "up")
    s.put(x, y, z, ours(block), facing="south")
    if burner_behind:
        burner(s, x, y, z - 1, "south")


def cold_plate_rig(s, x, z):
    """A Cold Plate at (x, 1, z - 1) behind a machine, fed by a pipe (x, 1, z - 2) from a tank (x, 1, z - 3)."""
    s.put(x, 1, z - 1, ours("cold_plate"), cold="none")
    pipe(s, x, 1, z - 2, "north", "south")
    tank(s, x, 1, z - 3)


CROP_ROW = ["tomato", "corn", "chili", "cucumber", "lettuce", "rice", "onion", "garlic", "vanilla", "pepper"]


def crops():
    s = Structure("culinary/crops", 11, 4, 8)
    for z in range(1, 6):
        for x in range(1, 8):
            if (x, z) == (4, 3):
                continue
            s.put(x, 1, z, "minecraft:farmland", moisture=7)
            crop = CROP_ROW[(x * 3 + z * 7) % len(CROP_ROW)]
            s.put(x, 2, z, ours(crop + "_plant"), age=1 if (x + z) % 4 == 0 else 3)
    motor(s, 4, 0, 3, "up")
    s.put(4, 1, 3, ours("crop_harvester"))
    for z in (1, 2, 3):
        s.put(9, 1, z, "minecraft:farmland", moisture=7)
    s.put(9, 2, 1, ours("tea_bush"), age=3)
    s.put(9, 2, 3, ours("grape_trellis"), age=3)
    for y in (1, 2):
        s.put(9, y, 5, "minecraft:oak_planks")
    s.put(9, 2, 6, ours("spice_rack"), facing="south")
    return s


def bakery():
    s = Structure("culinary/bakery", 13, 4, 7)
    machine(s, 2, 3, "proofing_cabinet")
    machine(s, 6, 3, "brick_oven", burner_behind=True)
    machine(s, 10, 3, "noodle_press")
    return s


def fryer_plating():
    s = Structure("culinary/fryer_plating", 11, 4, 7)
    machine(s, 2, 3, "deep_fryer", burner_behind=True)
    pipe(s, 3, 1, 3, "west", "east")
    tank(s, 4, 1, 3)
    machine(s, 8, 3, "plating_station")
    return s


def sweets_dairy():
    s = Structure("culinary/sweets_dairy", 15, 4, 7)
    machine(s, 2, 3, "confectionery_kettle", burner_behind=True)
    machine(s, 7, 3, "ice_cream_churn")
    cold_plate_rig(s, 7, 3)
    machine(s, 12, 3, "cheese_cave")
    return s


def preserves():
    s = Structure("culinary/preserves", 11, 4, 7)
    machine(s, 2, 3, "pickling_crock")
    pipe(s, 3, 1, 3, "west", "east")
    tank(s, 4, 1, 3)
    machine(s, 8, 3, "canning_line", burner_behind=True)
    return s


def syrup():
    s = Structure("culinary/syrup", 9, 4, 7)
    machine(s, 2, 3, "syrup_vat", burner_behind=True)
    pipe(s, 3, 1, 3, "west", "east")
    tank(s, 4, 1, 3)
    s.put(6, 1, 3, ours("gulab_jamun_bowl"), fill="0")
    return s


def tea_coffee():
    s = Structure("culinary/tea_coffee", 11, 4, 9)
    machine(s, 2, 2, "withering_rack")
    machine(s, 7, 2, "tea_press", burner_behind=True)
    machine(s, 2, 6, "coffee_roaster", burner_behind=True)
    machine(s, 7, 6, "espresso_machine", burner_behind=True)
    return s


def bar():
    s = Structure("culinary/bar", 13, 4, 7)
    machine(s, 2, 3, "cocktail_shaker")
    s.put(3, 1, 3, ours("beverage_tap"), facing="east")
    machine(s, 8, 3, "soda_fountain")
    cold_plate_rig(s, 8, 3)
    s.put(9, 1, 3, ours("beverage_tap"), facing="east")
    return s


def food_factory():
    s = Structure("culinary/food_factory", 7, 8, 8)
    put_shell(s, 3, 1, 1, 5, 4, 5, "food_factory_casing", "food_factory_controller")
    burner(s, 3, 0, 1, "south")
    hatch(s, 2, 2, 1, "gm_item_input_hatch", "steel")
    hatch(s, 2, 3, 1, "gm_fluid_input_hatch", "steel")
    hatch(s, 4, 2, 1, "gm_item_output_hatch", "steel")
    hatch(s, 4, 3, 1, "gm_fluid_output_hatch", "steel")
    s.put(3, 4, 3, ours("gm_kinetic_input_port"), axis="y", tier="steel")
    s.put(3, 5, 3, "create:shaft", axis="y")
    motor(s, 3, 6, 3, "down")
    return s


def twins_pantry():
    s = Structure("culinary/twins_pantry", 15, 4, 8)
    machine(s, 2, 2, "brick_oven", burner_behind=True)
    machine(s, 6, 2, "compressed_brick_oven", burner_behind=True)
    s.put(10, 1, 2, ours("pantry_cabinet"), facing="south")
    s.put(12, 1, 2, ours("food_display_case"))
    s.put(2, 1, 5, ours("dining_table"))
    s.put(3, 1, 5, ours("dining_chair"), facing="west")
    s.put(5, 1, 5, ours("bar_stool"))
    s.put(6, 1, 5, ours("bistro_table"))
    s.put(8, 1, 5, ours("plate_setting"))
    s.put(10, 1, 5, ours("bakery_counter"), facing="south")
    s.put(12, 1, 5, ours("market_stall"), facing="south")
    s.put(13, 1, 5, ours("striped_awning"), facing="south")
    return s


STRUCTURES = [crops, bakery, fryer_plating, sweets_dairy, preserves, syrup, tea_coffee, bar, food_factory, twins_pantry]

"""Dread (purple) trials: the tinted spawner and vault models, the effect and bottle art, the loot tables and the text.
Run after editing: python3 tools/dread/gen_dread.py. Java: src/.../dread/. The key, recipe and advancements are table lines."""
import json
import sys
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g
from workshop.workshop_common import CLIENT_JAR

M = g.MOD
JAR = zipfile.ZipFile(CLIENT_JAR)


NAMES = {n[len("assets/minecraft/"):] for n in JAR.namelist() if n.startswith("assets/minecraft/")}


def vanilla(path):
    return json.loads(JAR.read("assets/minecraft/" + path))


# ---- Blocks: vanilla's ominous geometry and textures with a tint index (the purple comes from DreadClient) ------------
def tinted_parent(name, source):
    model = vanilla("models/block/%s.json" % source)
    for element in model["elements"]:
        for face in element["faces"].values():
            face["tintindex"] = 0
    model.pop("parent", None)
    model["parent"] = "minecraft:block/block"
    model.setdefault("textures", {"particle": "#side"})
    model["render_type"] = "minecraft:cutout_mipped"
    g.write_json(g.ASSETS / ("models/block/dread/%s.json" % name), model)
    return "%s:block/dread/%s" % (M, name)


def block(block_id, vanilla_id, parent, inventory):
    state = vanilla("blockstates/%s.json" % vanilla_id)
    models = {}
    for variant in state["variants"].values():
        source = variant["model"].split("/")[-1]
        if not source.endswith("_ominous"):
            source += "_ominous" if "models/block/%s_ominous.json" % source in NAMES else "_inactive_ominous"
        if source not in models:
            textures = vanilla("models/block/%s.json" % source)["textures"]
            textures.setdefault("particle", textures["side"])
            g.write_json(g.ASSETS / ("models/block/dread/%s.json" % source.replace("_ominous", "").replace(vanilla_id, block_id)),
                         {"parent": parent, "textures": textures})
            models[source] = "%s:block/dread/%s" % (M, source.replace("_ominous", "").replace(vanilla_id, block_id))
        variant["model"] = models[source]
    g.write_json(g.ASSETS / ("blockstates/%s.json" % block_id), state)
    g.write_json(g.ASSETS / ("models/item/%s.json" % block_id), {"parent": models[inventory]})


spawner_parent = tinted_parent("spawner_template", "cube_bottom_top_inner_faces")
vault_parent = tinted_parent("vault_template", "template_vault")
block("dread_trial_spawner", "trial_spawner", spawner_parent, "trial_spawner_active_ominous")
block("dread_vault", "vault", vault_parent, "vault_ominous")

# ---- Art -------------------------------------------------------------------------------------------------------------
PURPLE = [(0.0, (24, 6, 40)), (0.4, (84, 26, 128)), (0.75, (156, 72, 216)), (1.0, (232, 190, 255))]
g.save_texture("item/bottle_of_dread", g.recolour(g.minecraft_texture("item/ominous_bottle_amplifier_0") if
               "assets/minecraft/textures/item/ominous_bottle_amplifier_0.png" in JAR.namelist()
               else g.minecraft_texture("item/ominous_bottle"), PURPLE))
g.flat_item("bottle_of_dread", "%s:item/bottle_of_dread" % M)
g.save_texture("mob_effect/dread_omen", g.recolour(g.minecraft_texture("mob_effect/trial_omen"), PURPLE))


g.save_texture("item/dread_chart", g.recolour(g.minecraft_texture("item/map"), PURPLE))
g.flat_item("dread_chart", "%s:item/dread_chart" % M)
g.save_texture("entity/dread_guardian", g.recolour(g.minecraft_texture("entity/skeleton/wither_skeleton"), PURPLE))
g.write_json(g.ASSETS / "models/item/dread_guardian_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})
for tool in ("sword", "pickaxe", "axe", "shovel", "hoe"):
    g.save_texture("item/dreadite_" + tool, g.recolour(g.minecraft_texture("item/netherite_" + tool), PURPLE))
    g.write_json(g.ASSETS / ("models/item/dreadite_%s.json" % tool),
                 {"parent": "minecraft:item/handheld", "textures": {"layer0": "%s:item/dreadite_%s" % (M, tool)}})
    g.tag("minecraft:item/%ss" % tool, ["dreadite_" + tool])
g.save_texture("item/dread_ward", g.recolour(g.minecraft_texture("item/echo_shard"), PURPLE))
g.flat_item("dread_ward", "%s:item/dread_ward" % M)
g.shapeless("crafting/dread_chart", ["minecraft:ominous_trial_key", "minecraft:map"], "dread_chart")

# ---- Loot ------------------------------------------------------------------------------------------------------------
def item(name, weight=1, count=None, functions=()):
    entry = {"type": "minecraft:item", "name": name if ":" in name else "%s:%s" % (M, name), "weight": weight}
    functions = list(functions)
    if count:
        functions.append({"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": count[0], "max": count[1]}})
    if functions:
        entry["functions"] = functions
    return entry


def table(name, kind, *pools):
    data = {"pools": [{"rolls": rolls, "entries": entries} for rolls, entries in pools]}
    if kind:
        data = {"type": kind, **data}
    g.write_json(g.DATA / ("loot_table/dread/%s.json" % name), data)


def enchanted(levels):
    return {"function": "minecraft:enchant_with_levels", "levels": levels, "options": "#minecraft:on_random_loot"}


def rounds(ammo, weight, count):
    return item("tacz:ammo", weight, count, functions=[{"function": "minecraft:set_components",
                                                       "components": {"minecraft:custom_data": {"AmmoId": "%s:%s" % (M, ammo)}}}])


table("spawner_reward", "minecraft:chest", (1, [
    item("dread_ward", 3, (1, 2)),
    item("dread_key", 4), item("minecraft:emerald", 3, (3, 8)), item("minecraft:golden_carrot", 3, (2, 5)),
    item("minecraft:diamond", 2, (1, 2)), item("minecraft:ominous_bottle", 1), item("dread_chart", 1)]))

table("vault", "minecraft:vault", ({"type": "minecraft:uniform", "min": 3, "max": 5}, [
    item("minecraft:diamond", 4, (2, 4)), item("minecraft:emerald_block", 3, (1, 3)), item("minecraft:golden_apple", 3, (1, 3)),
    item("minecraft:book", 3, functions=[enchanted(30)]), item("minecraft:diamond_sword", 1, functions=[enchanted(30)]),
    item("minecraft:diamond_pickaxe", 1, functions=[enchanted(30)]), item("minecraft:diamond_chestplate", 1, functions=[enchanted(30)]),
    item("minecraft:enchanted_golden_apple", 1), item("minecraft:heavy_core", 1)]),
    # Dreadite for the tools, armor and guns, and rounds for the guns
    (1, [item("dreadite_shard", 1, (2, 4))]),
    (1, [rounds("dread_30_06", 1, (8, 16)), rounds("dread_12g", 1, (8, 16)), item("dread_ward", 1, (1, 3)),
         {"type": "minecraft:empty", "weight": 2}]),
    (1, [item("minecraft:totem_of_undying", 1), {"type": "minecraft:empty", "weight": 4}]),
    # Machine parts and upgrades found only here (fittings_table.py, upgrades_table.py), and the trophies
    (1, [item(part, 2) for part in ("dread_rotor", "dread_catalyst", "dread_gearset", "dread_lens")]
     + [{"type": "minecraft:empty", "weight": 4}]),
    (1, [item("champion_sigil", 2), item("sanctum_idol", 1), {"type": "minecraft:empty", "weight": 9}]))

table("guardian", "minecraft:entity", (1, [item("guardian_skull")]), (1, [item("dread_key", count=(2, 3))]),
      (1, [item("dreadite_shard", count=(6, 10))]),
      (2, [item(part) for part in ("dread_rotor", "dread_catalyst", "dread_gearset", "dread_lens")]))
g.write_json(g.DATA / "loot_table/entities/dread_guardian.json",
             json.loads((g.DATA / "loot_table/dread/guardian.json").read_text()))
(g.DATA / "loot_table/dread/guardian.json").unlink()

table("sanctum_chest", "minecraft:chest", ({"type": "minecraft:uniform", "min": 4, "max": 7}, [
    item("minecraft:emerald", 4, (2, 6)), item("minecraft:golden_apple", 2, (1, 2)), item("minecraft:ominous_bottle", 2),
    item("minecraft:ominous_trial_key", 1), item("minecraft:arrow", 3, (6, 16)), item("minecraft:golden_carrot", 3, (3, 7)),
    item("minecraft:book", 2, functions=[enchanted(30)]), item("minecraft:amethyst_shard", 3, (2, 6))]))


def potion(effect, ticks, amplifier=0):
    return {"type": "minecraft:item", "name": "minecraft:lingering_potion", "functions": [{
        "function": "minecraft:set_components", "components": {"minecraft:potion_contents": {
            "custom_color": 0x8A2BE2, "custom_effects": [{"id": "minecraft:" + effect, "duration": ticks, "amplifier": amplifier}]}}}]}


# The purple hazards the ominous item spawner drops during a Dread fight
table("hazards", "minecraft:chest", (1, [
    potion("wither", 200), potion("poison", 300), potion("slowness", 300, 1), potion("weakness", 300), potion("darkness", 200)]))


def slot(*entries):
    return (1, list(entries))


def protected(name, weight):
    return item(name, weight, functions=[{"function": "minecraft:set_enchantments",
                                          "enchantments": {"minecraft:protection": 2}}])


ARMOR = [slot(protected("minecraft:iron_%s" % p, 3), protected("minecraft:diamond_%s" % p, 1), {"type": "minecraft:empty", "weight": 2})
         for p in ("helmet", "chestplate", "leggings", "boots")]
table("equipment", "minecraft:equipment", *ARMOR)
table("equipment_melee", "minecraft:equipment", *ARMOR, slot(
    item("minecraft:iron_axe", 1, functions=[enchanted(15)]), item("minecraft:diamond_sword", 1, functions=[enchanted(15)])))
table("equipment_ranged", "minecraft:equipment", *ARMOR, slot(item("minecraft:bow", 1, functions=[enchanted(25)])))

# ---- Text ------------------------------------------------------------------------------------------------------------
text = {
    "item.%s.bottle_of_dread" % M: "Bottle of Dread",
    "block.%s.dread_trial_spawner" % M: "Dread Trial Spawner",
    "block.%s.dread_vault" % M: "Dread Vault",
    "effect.%s.dread_omen" % M: "Dread Omen",
    "%s.dread.champion" % M: "Champion %s",
}
text.update({"item.%s.dreadite_%s" % (M, t): "Dreadite " + t.title() for t in ("sword", "pickaxe", "axe", "shovel", "hoe")})
text["item.%s.dread_ward" % M] = "Dread Ward"
text.update(g.info("dread_ward", "Right-click a Dread mob to strip one of its modifiers. One Ward is used up."))
text.update(g.info("dreadite_sword", "A Dreadite blade: its hits wither for 3 seconds."))
for tool in ("pickaxe", "axe", "shovel", "hoe"):
    text.update(g.info("dreadite_" + tool, "Mines anything netherite can, faster, with 2400 uses. Repaired with Dreadite Ingots."))
for name in ("shielded", "explosive", "swift", "vampiric", "splitting"):
    text["%s.dread.modifier.%s" % (M, name)] = name.title()
text.update(g.info("bottle_of_dread", "Drink it for the Dread Omen (30 minutes). A trial spawner within 14 blocks of you turns purple: "
                   "a Dread trial, with half again as many mobs plus two, better gear, a random modifier on every mob, "
                   "purple hazard clouds and one champion with a boss bar. After its cooldown the spawner turns back. "
                   "Carried into a village, the Omen instead starts the hardest raid, with the whole Evoker's Court."))
text.update(g.info("dread_key", "Each Dread champion drops one, and the Dread spawner's reward can be one. Hold it near an ominous vault "
                   "to turn it into a Dread Vault. Each player opens a Dread Vault once."))
text.update(g.info("dread_trial_spawner", "A trial spawner under the Dread Omen. Its mobs can be Shielded (blocks 3 hits), Explosive, "
                   "Swift, Vampiric (heals from its hits) or Splitting. The champion has two of these, four times the health "
                   "and a guaranteed Dread Key."))
text.update(g.info("dread_vault", "An ominous vault turns into a Dread Vault while a player holding a Dread Key is within 8 blocks. "
                   "Each player can open it once."))
text.update({
    "item.%s.dread_chart" % M: "Dread Chart",
    "item.%s.dread_guardian_spawn_egg" % M: "Dread Guardian Spawn Egg",
    "entity.%s.dread_guardian" % M: "Dread Guardian",
    "%s.dread.chart.map" % M: "Sanctum Map",
    "%s.dread.chart.none" % M: "No Dread Sanctum within reach",
})
text.update(g.info("dread_chart", "An Ominous Trial Key and an empty Map. Use it for a map to the nearest Dread Sanctum, a buried hall "
                   "with four Dread spawners, two Dread vaults and the Dread Guardian."))
text.update(g.info("guardian_skull", "Dropped by the Dread Guardian of a Dread Sanctum. It has 300 health, slams everyone within 6 blocks "
                   "every 6 seconds and calls three skeletons at two thirds and one third of its health."))
g.lang(text)

# Like the vanilla spawner and vault, breaking one gives nothing
for name in ("dread_trial_spawner", "dread_vault"):
    g.write_json(g.DATA / ("loot_table/blocks/%s.json" % name), {"type": "minecraft:block", "pools": []})
g.tag("minecraft:block/mineable/pickaxe", ["dread_trial_spawner", "dread_vault"])

"""Dread (purple) trials: the tinted spawner and vault models, the effect and bottle art, the loot tables and the text.
Run after editing: python3 tools/dread/gen_dread.py. Java: src/.../dread/. The key, recipe and advancements are table lines."""
import json
import sys
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g
from dread.sigils import SIGILS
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
# Omen II and III: the same bottle, hotter
for level, ramp in ((2, [(0.0, (40, 4, 46)), (0.4, (132, 24, 122)), (0.75, (220, 72, 190)), (1.0, (255, 200, 240))]),
                    (3, [(0.0, (48, 4, 14)), (0.4, (150, 20, 50)), (0.75, (236, 76, 100)), (1.0, (255, 214, 214))])):
    g.save_texture("item/bottle_of_dread_%d" % level, g.recolour(g.minecraft_texture("item/ominous_bottle"), ramp))
    g.flat_item("bottle_of_dread_%d" % level, "%s:item/bottle_of_dread_%d" % (M, level))
g.shapeless("crafting/bottle_of_dread_2", ["%s:bottle_of_dread" % M, "%s:dread_key" % M, "%s:dread_key" % M], "bottle_of_dread_2")
g.shapeless("crafting/bottle_of_dread_3", ["%s:bottle_of_dread_2" % M, "%s:dreadite_shard" % M, "%s:dreadite_shard" % M,
                                          "minecraft:echo_shard"], "bottle_of_dread_3")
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

# The stronger wards: what each does, its art (a recoloured vanilla item) and what it is made of
WARDS = {
    "greater": ("Greater Dread Ward", "nether_star", "Right-click a Dread mob to strip every modifier from it.",
                ["%s:dread_ward" % M, "%s:champion_sigil" % M, "%s:dreadite_shard" % M, "%s:dreadite_shard" % M]),
    "wide": ("Wide Dread Ward", "heart_of_the_sea", "Right-click a Dread mob: it and every Dread mob within 8 blocks of it lose one modifier.",
             ["%s:dread_ward" % M, "%s:dread_ward" % M, "minecraft:popped_chorus_fruit", "%s:dreadite_shard" % M]),
    "binding": ("Binding Dread Ward", "amethyst_shard", "Right-click a Dread mob to strip one modifier and hold it fast for 6 seconds.",
                ["%s:dread_ward" % M, "minecraft:chain", "minecraft:chain", "%s:dreadite_shard" % M]),
}
for kind, (_, art, _, needs) in WARDS.items():
    ward = "dread_ward_%s" % kind
    g.save_texture("item/" + ward, g.recolour(g.minecraft_texture("item/" + art), PURPLE))
    g.flat_item(ward, "%s:item/%s" % (M, ward))
    g.shapeless("dread/" + ward, needs, "%s:%s" % (M, ward))

# The Dread Codex: a vanilla written book whose pages are our text
CODEX = [
    "Dread begins with a Bottle of Dread, brewed from the spoils of an ominous trial. Carry the Omen into a trial chamber: spawners and vaults turn purple.",
    "Champions lead each wave. They drop Dread Keys, and now and then a gun attachment. A Dread Ward strips a modifier.",
    "Omen II and III make harder waves. A Dread Altar takes pacts: a curse on you, a better vault if you hold it through 6 Dread kills.",
    "The Dread Chart leads to the Sanctum: the Guardian, the endless Gauntlet, and a Monitor that keeps score.",
    "Shrines give Spire Charts. Climb the Spire past the Chain Warden. The Sovereign waits at the top, for a Dread Key.",
    "Rift Charts lead below, to the Ascended Guardian. A Rift Heart makes relics, a sentry, a wisp and Dreadite Wings.",
    "Sigils fit Dreadite gear at a Sigil Anvil. Trophies sit on a Dread Plinth, and the Freight Office pays bounties for them.",
]
g.write_json(g.RECIPES / "dread/dread_codex.json", {
    "type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": [{"item": "minecraft:book"}, {"item": "%s:dread_ward" % M}],
    "result": {"count": 1, "id": "minecraft:written_book", "components": {"minecraft:written_book_content": {
        "title": "Dread Codex", "author": "The Wardens", "resolved": True,
        "pages": [json.dumps({"translate": "%s.dread.codex.%d" % (M, i + 1)}) for i in range(len(CODEX))]}}}})
g.shapeless("crafting/dread_chart", ["minecraft:ominous_trial_key", "minecraft:map"], "dread_chart")

# Volume II: the spread of the Dread and the Hollow King
CODEX2 = [
    "The Dread has left the deep places. Rift Tears open on the surface, and camps and watch towers rise near gatehouses. A Gatehouse waygate leads to the nearest Sanctum.",
    "A Dread Beacon calls an incursion to your own ground. Hold it. A Dread Siege Horn does the same to a village.",
    "Warding Herb, Ward Braziers and a Warded Hound keep the Dread off your home.",
    "Bastion Charts lead to the Dread Bastion. Its Steward and its Executioner each carry half of the way to their King.",
    "Steward Seal, Executioner Edge and a Dread Key make the Hollow Key. The throne takes it. Break the King's crown and hands.",
    "The Bastion Siege never ends on its own. Swear pacts for more reward rolls; each round marked for payment pays each defender once.",
]
g.write_json(g.RECIPES / "dread/dread_codex_2.json", {
    "type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": [{"item": "minecraft:book"}, {"item": "%s:dread_splinter" % M}],
    "result": {"count": 1, "id": "minecraft:written_book", "components": {"minecraft:written_book_content": {
        "title": "Dread Codex II", "author": "The Wardens", "resolved": True,
        "pages": [json.dumps({"translate": "%s.dread.codex2.%d" % (M, i + 1)}) for i in range(len(CODEX2))]}}}})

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
    (1, [rounds("dread_30_06", 1, (8, 16)), rounds("dread_12g", 1, (8, 16)), rounds("dread_45acp", 1, (12, 24)), item("dread_ward", 1, (1, 3)),
         {"type": "minecraft:empty", "weight": 2}]),
    (1, [item("minecraft:totem_of_undying", 1), {"type": "minecraft:empty", "weight": 4}]),
    # Machine parts and upgrades found only here (fittings_table.py, upgrades_table.py), and the trophies
    (1, [item(part, 2) for part in ("dread_rotor", "dread_catalyst", "dread_gearset", "dread_lens")]
     + [{"type": "minecraft:empty", "weight": 4}]),
    (1, [item("sigil_" + name) for name in SIGILS] + [{"type": "minecraft:empty", "weight": len(SIGILS)}]),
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


# What a Dread champion can drop besides its key: one of the champion attachments (tools/tables/gun_mods_table.py)
table("champion_drop", "minecraft:empty", (1, [
    item("tacz:attachment", 1, functions=[{"function": "minecraft:set_components",
                                          "components": {"minecraft:custom_data": {"AttachmentId": "%s:%s" % (M, a)}}}])
    for a in ("reaver_bayonet", "hexer_laser", "gaolers_muzzle")] + [{"type": "minecraft:empty", "weight": 9}]))


# Harder Omens eject richer spawner rewards, and pacts and Omen levels pay extra rolls at the vault
def spawner_rolls(name, rolls, extra):
    data = json.loads((g.DATA / "loot_table/dread/spawner_reward.json").read_text())
    data["pools"][0]["rolls"] = rolls
    data["pools"].append({"rolls": 1, "entries": extra})
    g.write_json(g.DATA / ("loot_table/dread/%s.json" % name), data)


# New sigils do not raise the chance of getting one: together they weigh 8 parts, everything beside them counts len(SIGILS)-fold
SIGILS_LOOT = [item("sigil_" + name, 8) for name in SIGILS]
N = len(SIGILS)
spawner_rolls("spawner_reward_2", 2, [item("dreadite_shard"), {"type": "minecraft:empty", "weight": 3}])
spawner_rolls("spawner_reward_3", 3, SIGILS_LOOT + [item("dreadite_shard", 4 * N, (1, 2)), {"type": "minecraft:empty", "weight": 24 * N}])
table("pact_bonus", "minecraft:chest", (1, [
    item("minecraft:diamond", 5 * N, (2, 4)), item("dreadite_shard", 4 * N, (1, 3)), item("minecraft:golden_apple", 3 * N, (1, 2)),
    item("minecraft:book", 3 * N, functions=[enchanted(30)]), item("champion_sigil", N)] + SIGILS_LOOT))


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
for kind, (name, _, about, _) in WARDS.items():
    text["item.%s.dread_ward_%s" % (M, kind)] = name
    text.update(g.info("dread_ward_%s" % kind, about + " One Ward is used up."))
for i, page in enumerate(CODEX2):
    text["%s.dread.codex2.%d" % (M, i + 1)] = page
for i, page in enumerate(CODEX):
    text["%s.dread.codex.%d" % (M, i + 1)] = page
text.update({"item.%s.bottle_of_dread_2" % M: "Bottle of Dread II", "item.%s.bottle_of_dread_3" % M: "Bottle of Dread III",
             "%s.dread.champion.reaver" % M: "Reaver %s", "%s.dread.champion.hexer" % M: "Hexer %s",
             "%s.dread.champion.gaoler" % M: "Gaoler %s",
             "%s.dread.pact.frailty" % M: "Frailty", "%s.dread.pact.wrath" % M: "Wrath", "%s.dread.pact.famine" % M: "Famine",
             "%s.dread.pact.lead" % M: "Lead", "%s.dread.pact.none" % M: "No pacts held",
             "%s.dread.pact.held" % M: "Pacts held: %s",
             "%s.dread.event.darkness" % M: "The dark closes over you", "%s.dread.event.spikes" % M: "Spikes rise from the floor",
             "%s.dread.event.walls" % M: "The walls close in: stay inside the ring"})
for level, what in ((2, "Dread Omen II: a bigger wave, two modifiers on every mob, more elites and two spawner rewards."),
                    (3, "Dread Omen III: bigger still, three modifiers on the champion, two events a wave and three spawner rewards, "
                        "sometimes a sigil.")):
    text.update(g.info("bottle_of_dread_%d" % level, what + " After 6 Dread mobs of that Omen fall, your next Dread Vault pays "
                       "extra rolls."))
text.update(g.info("dread_ward", "Right-click a Dread mob to strip one of its modifiers. One Ward is used up."))
text.update(g.info("dreadite_sword", "A Dreadite blade: its hits wither for 3 seconds."))
for tool in ("pickaxe", "axe", "shovel", "hoe"):
    text.update(g.info("dreadite_" + tool, "Mines anything netherite can, faster, with 2400 uses. Repaired with Dreadite Ingots."))
for name in ("shielded", "explosive", "swift", "vampiric", "splitting", "frost", "blinking", "summoner", "thorned", "chaining"):
    text["%s.dread.modifier.%s" % (M, name)] = name.title()
text.update(g.info("bottle_of_dread", "Drink it for the Dread Omen (30 minutes). A trial spawner within 14 blocks of you turns purple: "
                   "a Dread trial, with half again as many mobs plus two, better gear, a random modifier on every mob, "
                   "purple hazard clouds and one champion with a boss bar. After its cooldown the spawner turns back. "
                   "Carried into a village, the Omen instead starts the hardest raid, with the whole Evoker's Court."))
text.update(g.info("dread_key", "Each Dread champion drops one, and the Dread spawner's reward can be one. Hold it near an ominous vault "
                   "to turn it into a Dread Vault. Each player opens a Dread Vault once."))
text.update(g.info("dread_trial_spawner", "A trial spawner under the Dread Omen. Its mobs can be Shielded (blocks 3 hits), Explosive, "
                   "Swift, Vampiric (heals from its hits), Splitting, Frost (freezes), Blinking, Summoner, Thorned or Chaining (drags you in). The champion is a Reaver, Hexer or Gaoler with an attack of its own, marked before it lands. It has two of these, four times the health "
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

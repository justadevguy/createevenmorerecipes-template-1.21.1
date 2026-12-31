"""Ruins from structures_table.py: run `python3 tools/tables/gen_structures.py` after editing the table.

Writes per ruin: the structure template (NBT), worldgen JSON (template pool, jigsaw structure, its own structure set kept off
trial chambers, biome tag), an advancement and lang; once: chest / vault / spawner reward loot, the field map (a map to the
nearest ruin of the table, also found in a few vanilla chests) and the advancements' root. The boot test
everyRuinPlacesWithItsSpawnersAndLoot places every template. A deleted entry removes what it wrote (generated_structures.json).
"""
import gzip
import sys
import zlib
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
sys.path.insert(0, str(HERE))
import genlib as g
from gen_ponder_structures import Byte, Double, Float, Int, Structure
from structures_table import (ADVANCEMENT_ROOT, ARENAS, CHART, CHESTS, DROWNED_CHART, EMBER_CHART, FROST_CHART, KEY, LOADOUTS, MAP, MODS, POOL_FALLBACKS, REWARDS, STRUCTURES, TRIAL_ROOMS,
                              VAULTS)
from enemies_table import ENEMIES
from rooms import RoomKit
from tables_common import Owned

M = g.MOD
JAVA = g.ROOT / "src/main/java/com/more_recipes/even_more_recipes/ruins/GeneratedTrialRooms.java"
OURS = (*MODS, *(e["id"] for e in ENEMIES))  # mobs of ours, hand-written and from the enemy table
LOOT_LIST = g.RES_DATA / "neoforge/loot_modifiers/global_loot_modifiers.json"
MAP_FINDS = [("chests/pillager_outpost", 0.5), ("chests/village/village_cartographer", 0.35), ("chests/simple_dungeon", 0.2)]


def mob_id(name):
    return "%s:%s" % (M, name) if name in OURS else "minecraft:" + name


class Builder(RoomKit, Structure):
    """A template without the Ponder base plate: untouched cells keep the world's block."""

    def __init__(self, name, size):
        super().__init__(name, *size)
        self.cells.clear()

    def chance(self, x, y, z):
        return zlib.crc32(b"%d,%d,%d" % (x, y, z)) / 2 ** 32

    def put(self, x, y, z, block, nbt=None):
        choices = block.split("|")
        spec = choices[int(self.chance(x, y, z) * len(choices))]
        name, _, states = spec.partition("[")
        props = dict(pair.split("=") for pair in states.rstrip("]").split(",")) if states else {}
        super().put(x, y, z, name, nbt, **props)

    def fill(self, a, b, block):
        for x in range(a[0], b[0] + 1):
            for y in range(a[1], b[1] + 1):
                for z in range(a[2], b[2] + 1):
                    self.put(x, y, z, block)

    def walls(self, a, b, block):
        for x in range(a[0], b[0] + 1):
            for y in range(a[1], b[1] + 1):
                for z in range(a[2], b[2] + 1):
                    if x in (a[0], b[0]) or z in (a[2], b[2]):
                        self.put(x, y, z, block)

    def column(self, x, z, y1, y2, block):
        self.fill((x, y1, z), (x, y2, z), block)

    def ladder(self, x, z, y1, y2, facing):
        for y in range(y1, y2 + 1):
            self.put(x, y, z, "ladder[facing=%s]" % facing)

    def chest(self, x, y, z, facing, table):
        self.put(x, y, z, "chest[facing=%s]" % facing,
                 nbt={"id": "minecraft:chest", "LootTable": "%s:ruins/chest/%s" % (M, table)})

    def barrel(self, x, y, z, table):
        self.put(x, y, z, "barrel[facing=up]", nbt={"id": "minecraft:barrel", "LootTable": "%s:ruins/chest/%s" % (M, table)})

    def vault(self, x, y, z, facing, table):
        """table: a key of VAULTS (War Chest Key); "trial_..." of VAULTS (Trial Key); "trial" / "trial_ominous": vanilla's own."""
        ominous = table.endswith("_ominous")
        key, loot = KEY, "%s:ruins/vault/%s" % (M, table)
        if table.startswith("trial"):
            key = "minecraft:ominous_trial_key" if ominous else "minecraft:trial_key"
            if table in ("trial", "trial_ominous"):
                loot = "minecraft:chests/trial_chambers/reward" + ("_ominous" if ominous else "")
        self.put(x, y, z, "vault[facing=%s,ominous=%s,vault_state=inactive]" % (facing, "true" if ominous else "false"), nbt={
            "id": "minecraft:vault", "config": {
                "loot_table": loot, "key_item": {"id": key, "count": Int(1)},
                "activation_range": Double(4), "deactivation_range": Double(4.5)}})

    def drum(self, x, y, z, arena):
        entry = ARENAS[arena]
        block = "%s:%s" % (M, entry.get("block", "war_drum"))
        waves = [[mob_id(mob) for mob, n in wave for _ in range(n)] for wave in entry["waves"]]
        nbt = {"id": block, "waves": waves, "reward": "%s:ruins/arena/%s" % (M, arena)}
        if entry.get("per_player"):
            nbt["per_player"] = Byte(1)
        if entry.get("tide"):
            nbt["tide"] = Int(entry["tide"])
        if entry.get("key"):
            nbt["key"] = entry["key"]
        self.put(x, y, z, block, nbt=nbt)

    def bell(self, x, y, z, mobs):
        """A Legion alarm bell that calls these mobs while players are near."""
        self.put(x, y, z, "%s:legion_alarm_bell" % M,
                 nbt={"id": "%s:legion_alarm_bell" % M, "mobs": [mob_id(m) for m in mobs]})

    def trigger(self, x, y, z, block, order=1, mobs=(), wet=False):
        """A block of triggers_table.py; `order` for a sequence, `mobs` what a "call" one calls here."""
        nbt = {"id": "%s:%s" % (M, block)}
        if mobs:
            nbt["mobs"] = [mob_id(m) for m in mobs]
        self.put(x, y, z, "%s:%s[on=false,order=%d,waterlogged=%s]" % (M, block, order, str(wet).lower()), nbt)

    def mortar(self, x, y, z):
        self.put(x, y, z, "%s:siege_mortar" % M, nbt={"id": "%s:siege_mortar" % M})

    def dump(self, x, y, z):
        self.put(x, y, z, "%s:ammo_dump[lit=false]" % M)

    def trap(self, x, y, z, kind, facing="up"):
        self.put(x, y, z, "%s:%s[facing=%s,powered=false]" % (M, kind, facing))

    def spawner(self, x, y, z, loadout):
        block, normal = "trial_spawner[ominous=false,trial_spawner_state=waiting_for_players]", config(loadout, False)
        if LOADOUTS[loadout].get("reward") == "dread":  # a Dread spawner from the start: purple, one tier
            block = "%s:dread_trial_spawner[ominous=true,trial_spawner_state=waiting_for_players]" % M
            normal = config(loadout, True)
        self.put(x, y, z, block, nbt={
            "id": "minecraft:trial_spawner", "normal_config": normal,
            "ominous_config": config(loadout, True), "required_player_range": Int(14), "target_cooldown_length": Int(36000)})


def config(name, ominous):
    entry = LOADOUTS[name]
    total, at_once = entry["total"], entry["at_once"]
    if ominous:
        total, at_once = entry.get("ominous_total", total * 3 // 2), entry.get("ominous_at_once", at_once + 1)
    light = {"min_inclusive": Int(0), "max_inclusive": Int(15)}  # pillagers would refuse to spawn beside a lamp

    def potential(mob, weight):
        data = {"entity": {"id": mob_id(mob)}, "custom_spawn_rules": {"block_light_limit": light, "sky_light_limit": light}}
        if ominous:
            data["equipment"] = {"loot_table": "minecraft:equipment/trial_chamber", "slot_drop_chances": Float(0)}
        return {"data": data, "weight": Int(weight)}

    tier = "ominous" if ominous else "normal"
    out = {"spawn_range": Int(4), "total_mobs": Float(total), "simultaneous_mobs": Float(at_once),
           "total_mobs_added_per_player": Float(entry.get("per_player", 2)),
           "simultaneous_mobs_added_per_player": Float(min(1, entry.get("per_player", 2))),
           "ticks_between_spawn": Int(30), "spawn_potentials": [potential(*p) for p in entry[tier]],
           "loot_tables_to_eject": ejects(entry.get("reward", "ruin"), tier)}
    if ominous:
        out["items_to_drop_when_ominous"] = "minecraft:spawners/trial_chamber/items_to_drop_when_ominous"
    return out


def ejects(reward, tier):
    """What a beaten spawner throws out: "trial" is what a vanilla trial spawner does, else REWARDS."""
    if reward == "dread":
        return [{"data": "%s:dread/spawner_reward" % M, "weight": Int(1)}]
    if reward != "trial":
        return [{"data": "%s:ruins/spawner/%s_%s" % (M, reward, tier), "weight": Int(1)}]
    folder, key, other = ("ominous/", 3, 7) if tier == "ominous" else ("", 1, 1)
    return [{"data": "minecraft:spawners/%strial_chamber/%s" % (folder, name), "weight": Int(weight)}
            for name, weight in (("key", key), ("consumables", other))]


def loot_entry(item, low, high, weight):
    functions = []
    if item in (MAP, CHART, FROST_CHART, DROWNED_CHART, EMBER_CHART):
        return {"type": "minecraft:loot_table", "value": item, "weight": weight}
    if item.startswith("table:"):
        return {"type": "minecraft:loot_table", "value": item[6:], "weight": weight}
    if item.endswith("+enchant"):
        item = item.split("+")[0]
        functions.append({"function": "minecraft:enchant_randomly"})
    if "@" in item:  # a TaCZ round or attachment: "tacz:ammo@9mm", "tacz:attachment@sight_uh1"
        item, kind = item.split("@")
        key = {"tacz:ammo": "AmmoId", "tacz:attachment": "AttachmentId"}[item]
        functions.append({"function": "minecraft:set_components",
                          "components": {"minecraft:custom_data": '{%s:"%s"}' % (key, kind if ":" in kind else "tacz:" + kind)}})
    if high > 1:
        functions.append({"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": low, "max": high}})
    out = {"type": "minecraft:item", "name": item if ":" in item else "minecraft:" + item, "weight": weight}
    if functions:
        out["functions"] = functions
    return out


_SIGHT, _MUZZLE = ("tacz:attachment@%s:%s" % (M, n) for n in ("overseers_optic", "gale_muzzle"))
CHAMBER_FINDS = [("chamber_chart/" + t.rsplit("/", 1)[-1], t, chance, CHART) for t, chance in (
    ("chests/village/village_cartographer", 0.35), ("chests/stronghold_library", 0.25), ("chests/abandoned_mineshaft", 0.12),
    ("chests/simple_dungeon", 0.1))] + [
    ("ember_chart/reward", "chests/trial_chambers/reward", 0.03, EMBER_CHART),
    ("ember_bonus/reward_ominous", "chests/trial_chambers/reward_ominous", 0.15, "%s:ruins/ember_ominous_bonus" % M),
    ("chamber_attachments", "chests/trial_chambers/reward_ominous", 0.1, "%s:ruins/chamber_attachments" % M),
    ("ruin_map/camp_outpost", "chests/pillager_outpost", 0.6, "%s:ruins/camp_map" % M),
    ("ruin_map/camp_cartographer", "chests/village/village_cartographer", 0.25, "%s:ruins/camp_map" % M),
    ("ruin_map/outpost_spoils", "chests/pillager_outpost", 0.7, "%s:ruins/chest/warcamp_outpost" % M)]


def chest_table(rolls, items, *always):
    pools = [{"rolls": rolls, "entries": [loot_entry(*i) for i in items]}]
    for item in always:  # one of each, every time
        pools.append({"rolls": 1, "entries": [loot_entry(item, 1, 1, 1)]})
    return {"type": "minecraft:chest", "pools": pools}


def reward_table(items, key_chance):
    key = {"rolls": 1, "entries": [{"type": "minecraft:item", "name": KEY}]}
    if key_chance < 1:
        key["conditions"] = [{"condition": "minecraft:random_chance", "chance": key_chance}]
    return {"type": "minecraft:chest", "pools": [{"rolls": 2, "entries": [loot_entry(*i) for i in items]}, key]}


def map_table(tag, name, radius, skip=False):
    return {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [{
        "type": "minecraft:item", "name": "minecraft:map", "functions": [
            {"function": "minecraft:exploration_map", "destination": tag, "decoration": "minecraft:red_x", "zoom": 2,
             "skip_existing_chunks": skip, "search_radius": radius},
            {"function": "minecraft:set_name", "name": {"translate": "%s.ruins.%s" % (M, name)}, "target": "item_name"}]}]}]}


def location_criterion(where):
    return {"trigger": "minecraft:location", "conditions": {"player": [{
        "condition": "minecraft:entity_properties", "entity": "this", "predicate": {"location": {"structures": where}}}]}}


def trigger_advancement(path, icon, parent, title, text, criteria, requirements, frame="task", background=None):
    key = "advancements.%s.%s." % (M, path.replace("/", "."))
    display = {"icon": {"id": g.ref(icon) if ":" in icon else icon}, "title": {"translate": key + "title"},
               "description": {"translate": key + "description"}, "frame": frame, "show_toast": True,
               "announce_to_chat": parent is not None, "hidden": False}
    out = {"display": display, "criteria": criteria, "requirements": requirements}
    if parent:
        out["parent"] = "%s:%s" % (M, parent)
    else:
        display["background"] = background
    return out, {key + "title": title, key + "description": text}


def write(owned, path, value):
    g.write_json(path, value)
    owned.file(path)


def add_advancement(owned, path, *args, **kwargs):
    data, text = trigger_advancement(path, *args, **kwargs)
    write(owned, g.DATA / ("advancement/%s.json" % path), data)
    owned.lang(text)


def ruin(owned, e):
    uid, ref = e["id"], "%s:%s" % (M, e["id"])
    owned.new(uid, (e, e["build"].__code__.co_code, repr(e["build"].__code__.co_consts)), None)
    template = g.DATA / ("structure/%s/main.nbt" % uid)
    template.parent.mkdir(parents=True, exist_ok=True)
    template.write_bytes(build(e))
    owned.file(template)
    worldgen = g.DATA / "worldgen"
    write(owned, worldgen / ("template_pool/%s/start.json" % uid), {"fallback": "minecraft:empty", "elements": [
        {"weight": 1, "element": {"element_type": "minecraft:single_pool_element", "location": ref + "/main",
                                  "processors": "minecraft:empty", "projection": "rigid"}}]})
    structure = {"type": "minecraft:jigsaw", "biomes": "#%s:has_structure/%s" % (M, uid), "spawn_overrides": {},
                 "start_pool": ref + "/start", "size": 1, "max_distance_from_center": 80, "use_expansion_hack": False}
    if e["where"] in ("underground", "nether"):
        low, high = e["heights"]
        nether = e["where"] == "nether"  # no heightmap there: it would find the bedrock roof
        structure.update(step="surface_structures" if nether else "underground_structures",
                         terrain_adaptation="none" if nether else "encapsulate", start_height={
            "type": "minecraft:uniform", "min_inclusive": {"absolute": low}, "max_inclusive": {"absolute": high}})
    else:
        structure.update(step="surface_structures", terrain_adaptation="beard_thin" if e["where"] == "surface" else "none",
                         start_height={"absolute": -e["depth"]}, project_start_to_heightmap="WORLD_SURFACE_WG")
    write(owned, worldgen / ("structure/%s.json" % uid), structure)
    write(owned, worldgen / ("structure_set/%s.json" % uid), {
        "structures": [{"structure": ref, "weight": 1}],
        "placement": {"type": "minecraft:random_spread", "spacing": e["spacing"], "separation": e["separation"],
                      "salt": e["salt"], "exclusion_zone": {"other_set": "minecraft:trial_chambers", "chunk_count": 6}}})
    write(owned, g.DATA / ("tags/worldgen/biome/has_structure/%s.json" % uid), {"values": e["biomes"]})
    tree = e.get("tree", "war_ruins")
    root = tree + "/root"
    add_advancement(owned, tree + "/" + uid, "minecraft:" + e["icon"], root, e["name"], e["about"],
                    {"found": location_criterion(ref)}, [["found"]], frame="goal")


def shared(owned):
    mapped = ["%s:%s" % (M, e["id"]) for e in STRUCTURES if not e.get("own_map")]
    owned.new("shared", ("counter_battery", LOADOUTS, CHESTS, VAULTS, REWARDS, ARENAS, ADVANCEMENT_ROOT, MAP_FINDS, [(e["id"], e.get("group")) for e in STRUCTURES], mapped), None)
    loot = g.DATA / "loot_table/ruins"
    for name, table in CHESTS.items():
        write(owned, loot / ("chest/%s.json" % name), chest_table(*table))
    for name, table in VAULTS.items():
        write(owned, loot / ("vault/%s.json" % name), chest_table(*table))
    for name, arena in ARENAS.items():
        write(owned, loot / ("arena/%s.json" % name), chest_table(*arena["reward"]))
    for name, tiers in REWARDS.items():
        for tier, reward in tiers.items():
            write(owned, loot / ("spawner/%s_%s.json" % (name, tier)), reward_table(*reward))
    tag = "%s:war_ruins" % M
    write(owned, g.DATA / "tags/worldgen/structure/war_ruins.json", {"values": mapped})
    write(owned, loot / "field_map.json", map_table(tag, "field_map", 60))
    # the War Dossier (Ruins.readDossier) draws the one map to the finale
    write(owned, g.DATA / "tags/worldgen/structure/warlord_stronghold.json", {"values": ["%s:warlord_stronghold" % M]})
    write(owned, loot / "stronghold_map.json", map_table("%s:warlord_stronghold" % M, "stronghold_map", 100))
    # the pieced Command Map (Ruins.readDossier) draws the way to the buried complex
    write(owned, g.DATA / "tags/worldgen/structure/command_complex.json", {"values": ["%s:buried_command" % M]})
    write(owned, loot / "command_map.json", map_table("%s:command_complex" % M, "command_complex_map", 100))
    # the pieced Flight Map draws the way to the flagship's airfield
    write(owned, g.DATA / "tags/worldgen/structure/flagship_airfield.json", {"values": ["%s:leviathan_airfield" % M]})
    write(owned, loot / "flight_map.json", map_table("%s:flagship_airfield" % M, "flight_map", 100))
    # the War Table draws the way to a war camp not yet visited
    write(owned, g.DATA / "tags/worldgen/structure/war_camps.json",
          {"values": ["%s:%s" % (M, e["id"]) for e in STRUCTURES if e.get("group") == "warcamp"]})
    write(owned, loot / "camp_map.json", map_table("%s:war_camps" % M, "camp_map", 60, skip=True))
    # the Court Ledger draws the way to the Arch-Evoker's Manor
    write(owned, g.DATA / "tags/worldgen/structure/court_seat.json", {"values": ["%s:arch_manor" % M]})
    write(owned, loot / "court_map.json", map_table("%s:court_seat" % M, "court_map", 100))
    for table, chance in MAP_FINDS:
        name = "ruin_map/" + table.rsplit("/", 1)[-1]
        write(owned, g.DATA / ("loot_modifiers/%s.json" % name), {"type": "neoforge:add_table", "conditions": [
            {"condition": "neoforge:loot_table_id", "loot_table_id": "minecraft:" + table},
            {"condition": "minecraft:random_chance", "chance": chance}], "table": MAP})
        owned.json(LOOT_LIST, "entries", g.ref(name))
    # a map to a chamber nobody has been to yet: the new rooms only join chambers generated from now on
    write(owned, loot / "chamber_chart.json", {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [{
        "type": "minecraft:item", "name": "minecraft:map", "functions": [
            {"function": "minecraft:exploration_map", "destination": "minecraft:on_trial_chambers_maps",
             "decoration": "minecraft:trial_chambers", "zoom": 2, "skip_existing_chunks": True, "search_radius": 60},
            {"function": "minecraft:set_name", "name": {"translate": "%s.ruins.chamber_chart" % M}, "target": "item_name"}]}]}]})
    write(owned, loot / "frost_chart.json", {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [{
        "type": "minecraft:item", "name": "minecraft:map", "functions": [
            {"function": "minecraft:exploration_map", "destination": "minecraft:on_trial_chambers_maps",
             "decoration": "minecraft:red_x", "zoom": 2, "skip_existing_chunks": True, "search_radius": 80},
            {"function": "minecraft:set_name", "name": {"translate": "%s.ruins.frost_chart" % M}, "target": "item_name"},
            {"function": "minecraft:set_lore", "mode": "replace_all", "lore": [
                {"translate": "%s.ruins.frost_chart.lore" % M}]}]}]}]})
    write(owned, loot / "drowned_chart.json", {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [{
        "type": "minecraft:item", "name": "minecraft:map", "functions": [
            {"function": "minecraft:exploration_map", "destination": "minecraft:on_trial_chambers_maps",
             "decoration": "minecraft:blue_marker", "zoom": 2, "skip_existing_chunks": True, "search_radius": 80},
            {"function": "minecraft:set_name", "name": {"translate": "%s.ruins.drowned_chart" % M}, "target": "item_name"},
            {"function": "minecraft:set_lore", "mode": "replace_all", "lore": [
                {"translate": "%s.ruins.drowned_chart.lore" % M}]}]}]}]})
    write(owned, loot / "ember_chart.json", {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [{
        "type": "minecraft:item", "name": "minecraft:map", "functions": [
            {"function": "minecraft:exploration_map", "destination": "minecraft:on_trial_chambers_maps",
             "decoration": "minecraft:red_marker", "zoom": 2, "skip_existing_chunks": True, "search_radius": 80},
            {"function": "minecraft:set_name", "name": {"translate": "%s.ruins.ember_chart" % M}, "target": "item_name"},
            {"function": "minecraft:set_lore", "mode": "replace_all", "lore": [
                {"translate": "%s.ruins.ember_chart.lore" % M}]}]}]}]})
    write(owned, loot / "ember_ominous_bonus.json", chest_table(1, [("golden_apple", 2, 3, 3), ("createevenmorerecipes:forge_ember", 2, 4, 4),
                                                                    ("createevenmorerecipes:quench_bomb", 2, 4, 3),
                                                                    ("createevenmorerecipes:furnace_key_shard", 1, 2, 3)]))
    write(owned, loot / "chamber_attachments.json", {"type": "minecraft:chest", "pools": [{"rolls": 1, "entries": [
        loot_entry(_SIGHT, 1, 1, 1), loot_entry(_MUZZLE, 1, 1, 1)]}]})
    for name, table, chance, gives in CHAMBER_FINDS:
        write(owned, g.DATA / ("loot_modifiers/%s.json" % name), {"type": "neoforge:add_table", "conditions": [
            {"condition": "neoforge:loot_table_id", "loot_table_id": "minecraft:" + table},
            {"condition": "minecraft:random_chance", "chance": chance}], "table": gives})
        owned.json(LOOT_LIST, "entries", g.ref(name))
    root, title, text = ADVANCEMENT_ROOT
    add_advancement(owned, root, "minecraft:filled_map", None, title, text, {"found": location_criterion("#" + tag)},
                    [["found"]], background="minecraft:textures/block/deepslate_tiles.png")
    add_advancement(owned, "war_ruins/war_chest_key", KEY, root, "Under Lock", "Take a War Chest Key from a beaten spawner",
                    {"done": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": [KEY]}]}}}, [["done"]])
    for path, icon, title, text, group in (
            ("all_ruins", "minecraft:map", "Old Battlefields", "Set foot in every kind of ruin", None),
            ("all_battlefields", "minecraft:iron_sword", "War Tourist", "Set foot on every battlefield of the Iron Legion", "battle")):
        ids = [e["id"] for e in STRUCTURES if e.get("group") == group]
        add_advancement(owned, "war_ruins/" + path, icon, root, title, text,
                        {i: location_criterion("%s:%s" % (M, i)) for i in ids}, [[i] for i in ids], frame="challenge")
    add_advancement(owned, "war_ruins/war_dossier", "%s:war_dossier" % M, root, "Know Your Enemy",
                    "Put the five pieces of Legion intel together",
                    {"done": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": ["%s:war_dossier" % M]}]}}},
                    [["done"]], frame="goal")
    for path, icon, title, text in (
            ("silence", "%s:legion_alarm_bell" % M, "Silence", "Break a Legion alarm bell before it calls the whole army"),
            ("counter_battery", "%s:siege_mortar" % M, "Counter-Battery", "Break a Legion siege mortar"),
            ("sabotage", "%s:ammo_dump" % M, "Sabotage", "Blow up a Legion ammo dump")):
        add_advancement(owned, "war_ruins/" + path, icon, root, title, text,
                        {"done": {"trigger": "minecraft:impossible"}}, [["done"]])
    add_advancement(owned, "war_ruins/arena_champion", "%s:war_drum" % M, root, "Last One Standing",
                    "Win every wave of a Proving Grounds", {"won": {"trigger": "minecraft:impossible"}}, [["won"]],
                    frame="challenge")
    add_advancement(owned, "war_ruins/gauntlet_champion", "%s:gauntlet_lever" % M, root, "Pull and Pray",
                    "Clear a Gauntlet Arena in a trial chamber", {"won": {"trigger": "minecraft:impossible"}}, [["won"]],
                    frame="challenge")
    for path, icon, parent, title, text, frame in (
            ("raid_won", "minecraft:emerald", "court/root", "Saviour of the Village", "Win a village raid the Court has joined", "goal"),
            ("dread_raid", "minecraft:purple_banner", "court/root", "Dread at the Gates", "Carry a Dread Omen into a village", "task"),
            ("dread_raid_won", "minecraft:totem_of_undying", "court/dread_raid", "Stood Against the Court", "Win a Dread raid", "challenge"),
            ("liberator", "minecraft:iron_bars", "court/root", "Open the Cells", "Free a captive in the Arch-Evoker's Manor", "task")):
        add_advancement(owned, "court/" + path, icon, "%s" % parent, title, text, {"done": {"trigger": "minecraft:impossible"}},
                        [["done"]], frame=frame)
    add_advancement(owned, "village_siege/liberator", "minecraft:iron_bars", "village_siege/root", "No Cage Holds",
                    "Free a prisoner from a war camp", {"done": {"trigger": "minecraft:impossible"}}, [["done"]])
    owned.lang({"%s.ruins.camp_map" % M: "War Camp Map"})
    owned.lang({"%s.court.thanks" % M: "The village leaves you a thank-you chest at its heart",
                "%s.court.dread_raid" % M: "The Dread Omen draws the whole Court down on the village!"})
    owned.lang({"%s.ruins.court_map" % M: "Manor Map", "%s.ruins.no_court" % M: "The ledger only makes sense in the Overworld",
                "%s.ruins.command_complex_map" % M: "Command Complex Map",
                "%s.ruins.no_command" % M: "The pieced map only makes sense in the Overworld",
                "%s.ruins.flight_map" % M: "Flight Map", "%s.ruins.no_flight" % M: "The flight map only makes sense in the Overworld",
                "%s.ruins.field_map" % M: "Field Map", "%s.ruins.stronghold_map" % M: "Stronghold Map",
                "%s.ruins.no_stronghold" % M: "The dossier only makes sense in the Overworld",
                "%s.ruins.chamber_chart" % M: "Chamber Chart",
                "%s.ruins.frost_chart" % M: "Chart to the Frozen Vaults",
                "%s.ruins.frost_chart.lore" % M: "Some chambers out there have iced over.",
                "%s.ruins.drowned_chart" % M: "Chart to the Drowned Vaults",
                "%s.ruins.drowned_chart.lore" % M: "Some chambers out there have flooded.",
                "%s.ruins.ember_chart" % M: "Chart to the Ember Foundry",
                "%s.ruins.ember_chart.lore" % M: "Some chambers out there run hot.",
                **g.info("war_chest_key", "Opens a War Chest, the vault at the heart of a ruin. Beaten trial spawners in ruins "
                         "throw one out sometimes, always when ominous. Field Maps in ruin chests, pillager outposts and "
                         "cartographer houses lead to the ruins.")})


def build(e):
    b = Builder(e["id"], e["size"])
    e["build"](b)
    return gzip.compress(b.encode(), mtime=0)


def check_sealed(e):
    """Water or lava saved in a room must not be able to run anywhere: beside and below it is more or something that holds it."""
    b = Builder(e["id"], e["size"])
    e["build"](b)
    for (x, y, z), (block, props, _) in b.cells.items():
        if block not in ("minecraft:water", "minecraft:lava") and ("waterlogged", "true") not in props:
            continue
        for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1), (0, -1, 0)):
            other = b.cells.get((x + dx, y + dy, z + dz))
            if other is None or other[0] in ("minecraft:air", "minecraft:light"):
                raise SystemExit("%s: liquid at %s runs out to %s" % (e["id"], (x, y, z), (x + dx, y + dy, z + dz)))


def trial_room(owned, e):
    """A room added to the vanilla trial chambers: its template, and a line in GeneratedTrialRooms for the pool."""
    uid = e["id"]
    check_sealed(e)
    owned.new("trial_" + uid, (e, e["build"].__code__.co_code, repr(e["build"].__code__.co_consts)), None)
    template = g.DATA / ("structure/trial/%s.nbt" % uid)
    template.parent.mkdir(parents=True, exist_ok=True)
    template.write_bytes(build(e))
    owned.file(template)


def pool_of(e):
    """A pool of vanilla's trial chambers, or (with a namespace) one of ours."""
    pool = e.get("pool", "hallway")
    return pool if ":" in pool else "minecraft:trial_chambers/" + pool


def trial_java():
    rows = ",\n".join('        new TrialRooms.Room("%s", "%s", %d)' % (e["id"], pool_of(e), e["weight"])
                      for e in TRIAL_ROOMS if ":" not in e.get("pool", "hallway"))
    JAVA.write_text("package com.more_recipes.even_more_recipes.ruins;\n\nimport java.util.List;\n\n"
                    "/** Written by tools/tables/gen_structures.py from TRIAL_ROOMS; do not edit. */\n"
                    "public final class GeneratedTrialRooms {\n    public static final List<TrialRooms.Room> ROOMS = List.of(%s);\n\n"
                    "    private GeneratedTrialRooms() {\n    }\n}\n" % ("\n" + rows if rows else ""), encoding="utf-8")


def trial_pools(owned):
    """Our own jigsaw pools (rooms whose "pool" has a namespace), for wings that grow from a room of a vanilla pool."""
    pools = {}
    for e in TRIAL_ROOMS:
        if ":" in e.get("pool", "hallway"):
            pools.setdefault(e["pool"], []).append(e)
    for name, rooms in pools.items():
        namespace, path = name.split(":")
        write(owned, g.DATA.parent / namespace / ("worldgen/template_pool/%s.json" % path), {
            "fallback": POOL_FALLBACKS.get(name, "minecraft:empty"),
            "elements": [{"weight": e["weight"], "element": {
                "element_type": "minecraft:single_pool_element", "location": "%s:trial/%s" % (g.MOD, e["id"]),
                "processors": "minecraft:empty", "projection": "rigid"}} for e in rooms]})


def main():
    owned = Owned(HERE / "generated_structures.json", __file__, HERE.parent / "gen_ponder_structures.py")
    shared(owned)
    for e in STRUCTURES:
        ruin(owned, e)
    for e in TRIAL_ROOMS:
        trial_room(owned, e)
    trial_java()
    trial_pools(owned)
    gone = owned.finish()
    print("%d ruins, %d removed" % (len(STRUCTURES), gone))


if __name__ == "__main__":
    main()

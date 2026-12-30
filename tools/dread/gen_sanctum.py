"""The Dread Sanctum: the structure template (a buried hall with four Dread spawners, two Dread vaults, chests and the Dread
Guardian) and its worldgen JSON. Run after editing: python3 tools/dread/gen_sanctum.py"""
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import genlib as g
from gen_ponder_structures import Byte, Double, Float, Int, Structure, nbt_bytes

M = g.MOD
W, H = 29, 11
C = W // 2
CEIL = H - 2
FLOOR, BRICK, CHISEL = M + ":dreadstone", M + ":dread_bricks", M + ":chiseled_dreadstone"


def config():
    def mob(name, gear, weight):
        return {"data": {"entity": {"id": "minecraft:" + name},
                         "equipment": {"loot_table": "%s:dread/%s" % (M, gear), "slot_drop_chances": Float(0)}},
                "weight": Int(weight)}
    return {"spawn_range": Int(4), "total_mobs": Float(11), "simultaneous_mobs": Float(3),
            "total_mobs_added_per_player": Float(3), "simultaneous_mobs_added_per_player": Float(1),
            "ticks_between_spawn": Int(20),
            "spawn_potentials": [mob("zombie", "equipment_melee", 3), mob("husk", "equipment_melee", 2),
                                 mob("skeleton", "equipment_ranged", 3), mob("stray", "equipment_ranged", 2),
                                 mob("bogged", "equipment_ranged", 2), mob("wither_skeleton", "equipment", 1),
                                 mob("breeze", "equipment", 1)]
                                + [{"data": {"entity": {"id": "%s:%s" % (M, elite)}}, "weight": Int(2)}
                                   for elite in ("dread_stalker", "dread_arbalist", "dread_brute")],
            "loot_tables_to_eject": [{"data": M + ":dread/spawner_reward", "weight": Int(1)}],
            "items_to_drop_when_ominous": M + ":dread/hazards"}


class Sanctum(Structure):
    """A closed hall: the base plate of the Ponder scenes is overwritten by the dreadstone floor."""

    def encode_with(self, entities):
        import struct  # the shared writer keeps "entities" empty
        data = self.encode()
        empty = b"\x09" + struct.pack(">H", 8) + b"entities" + struct.pack(">bi", 0, 0)
        assert data.count(empty) == 1
        filled = nbt_bytes({"entities": entities})[3:-1]
        return data.replace(empty, filled)


def build():
    s = Sanctum("dread_sanctum", W, H, W)
    for x in range(W):
        for z in range(W):
            edge = x in (0, W - 1) or z in (0, W - 1)
            for y in range(H):
                if y == 0:
                    block = CHISEL if (x % 7 == 0 and z % 7 == 0) else FLOOR
                elif edge or y >= CEIL:
                    block = CHISEL if y == 4 else BRICK
                else:
                    block = "air"
                s.put(x, y, z, block)

    # Lanterns on the floor along the walls (a lantern is not a full block, so none sits inside the shell)
    for i in (4, 9, W - 10, W - 5):
        for x, z in ((1, i), (W - 2, i), (i, 1), (i, W - 2)):
            s.put(x, 1, z, M + ":dread_lantern")
    for x in (C - 4, C + 4):
        for z in (C - 3, C + 3):
            s.put(x, 2, z, M + ":dread_lantern")

    # Four great pillars
    for x in (8, W - 9):
        for z in (8, W - 9):
            for y in range(1, CEIL):
                s.put(x, y, z, M + ":dread_pillar", axis="y")

    # Spawner alcoves in the corners, half screened by grates
    far = W - 6
    for x in (5, far):
        for z in (5, far):
            s.put(x, 1, z, M + ":dread_trial_spawner",
                  nbt={"id": "minecraft:trial_spawner", "normal_config": config(), "ominous_config": config(),
                       "required_player_range": Int(12), "target_cooldown_length": Int(36000)},
                  ominous="true", trial_spawner_state="waiting_for_players")
    for line, side in ((9, -1), (W - 10, 1)):
        for i in (2, 3):
            for x, z, ns in ((i, line, False), (W - 1 - i, line, False)):
                s.put(x, 1, z, M + ":dread_grate", east="true", west="true", north="false", south="false", waterlogged="false")

    # The dais: two vaults on it, the guardian between them
    for x in range(C - 4, C + 5):
        for z in range(C - 4, C + 5):
            if abs(x - C) == 4 and abs(z - C) == 4:
                continue
            s.put(x, 1, z, BRICK if max(abs(x - C), abs(z - C)) == 4 else CHISEL)
    for x in (C - 3, C + 3):
        s.put(x, 2, C - 2, M + ":dread_vault", facing="south", ominous="true", vault_state="inactive")
        for y in range(2, CEIL):
            s.put(x, y, C - 4, M + ":dread_pillar", axis="y")

    for x, z, facing in ((1, C, "east"), (W - 2, C, "west"), (C, 1, "south")):
        s.put(x, 1, z, "chest", nbt={"id": "minecraft:chest", "LootTable": M + ":dread/sanctum_chest"},
              facing=facing, type="single", waterlogged="false")

    guardian = {"pos": [Double(C + 0.5), Double(2), Double(C + 0.5)], "blockPos": [Int(C), Int(2), Int(C)],
                "nbt": {"id": M + ":dread_guardian", "PersistenceRequired": Byte(1)}}
    return s.encode_with([guardian])


def main():
    out = g.DATA / "structure/dread_sanctum/hall.nbt"
    out.parent.mkdir(parents=True, exist_ok=True)
    import gzip
    out.write_bytes(gzip.compress(build(), mtime=0))
    worldgen = g.DATA / "worldgen"
    g.write_json(worldgen / "template_pool/dread_sanctum/start.json", {"fallback": "minecraft:empty", "elements": [
        {"weight": 1, "element": {"element_type": "minecraft:single_pool_element", "location": M + ":dread_sanctum/hall",
                                  "processors": "minecraft:empty", "projection": "rigid"}}]})
    g.write_json(worldgen / "structure/dread_sanctum.json", {
        "type": "minecraft:jigsaw", "biomes": "#minecraft:has_structure/trial_chambers", "step": "underground_structures",
        "spawn_overrides": {}, "terrain_adaptation": "encapsulate", "start_pool": M + ":dread_sanctum/start", "size": 1,
        "start_height": {"type": "minecraft:uniform", "min_inclusive": {"absolute": -40}, "max_inclusive": {"absolute": -20}},
        "max_distance_from_center": 80, "use_expansion_hack": False})
    g.write_json(worldgen / "structure_set/dread_sanctum.json", {
        "structures": [{"structure": M + ":dread_sanctum", "weight": 1}],
        "placement": {"type": "minecraft:random_spread", "spacing": 48, "separation": 20, "salt": 914207733,
                      "exclusion_zone": {"other_set": "minecraft:trial_chambers", "chunk_count": 6}}})
    g.write_json(g.DATA / "tags/worldgen/structure/dread_sanctum.json", {"values": [M + ":dread_sanctum"]})


if __name__ == "__main__":
    main()

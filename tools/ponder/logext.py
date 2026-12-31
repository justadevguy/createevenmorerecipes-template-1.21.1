"""Ponder structures of the Logistics Extensions update (read by tools/gen_ponder_structures.py).

Scenes: logext/ponder/scenes/LogExtScenes (ids `logext/<name>`), files `ponder/logext/<name>.nbt`. A plate's FACING points at its host.

vault: a Create Item Vault (3, 1, 3) with Vault Stack III on top (3, 2, 3), Filter west (2, 1, 3), Lock east (4, 1, 3), Magnet III north
  (3, 1, 2) and Ledger south (3, 1, 4); a second vault (8, 1, 3) with a Label north (8, 1, 2), Overflow west (7, 1, 3) and a chest (6, 1, 3).
link: a Packager (3, 1, 3) with a Stock Link on top (3, 2, 3); plates Filter west (2, 2, 3), Reserve east (4, 2, 3), Alarm north (3, 2, 2),
  Quota south (3, 2, 4), Gate on top (3, 3, 3).
gauge: a Factory Gauge on the floor (3, 1, 3); plates Gate west (2, 1, 3), Eco east (4, 1, 3), Dial north (3, 1, 2), Output south (3, 1, 4),
  Guard on top (3, 2, 3).
hub: a Compressed Hub (3, 2, 3) touching a vault (3, 1, 3), a Stock Link (4, 2, 3) on a Packager (4, 1, 3) and a Factory Gauge (3, 2, 2) on
  stone (3, 1, 2); a Readout Gauge west (2, 2, 3).
copier: two vaults (2, 1, 3) and (6, 1, 3), each with a Vault Filter on top; plus the eight Extension Rack blocks in a row at z = 6.
"""

from gen_ponder_structures import Structure, ours

RACK = ["casing", "plating", "panel", "grate", "vent", "lamp", "pillar", "cabinet"]
FACES = {"west": "east", "east": "west", "north": "south", "south": "north", "up": "down", "down": "up"}


def plate(s, x, y, z, name, facing):
    """A plate bolted to the host on its `facing` side."""
    s.put(x, y, z, ours(name), facing=facing)


def vault(s, x, y, z):
    s.put(x, y, z, "create:item_vault")


def vault_scene():
    s = Structure("logext/vault", 11, 5, 7)
    vault(s, 3, 1, 3)
    plate(s, 3, 2, 3, "vault_stack_iii", "down")
    plate(s, 2, 1, 3, "vault_filter", "east")
    plate(s, 4, 1, 3, "vault_lock", "west")
    plate(s, 3, 1, 2, "vault_magnet_iii", "south")
    plate(s, 3, 1, 4, "vault_ledger", "north")
    s.put(6, 1, 3, "minecraft:chest", facing="east")
    vault(s, 8, 1, 3)
    plate(s, 7, 1, 3, "vault_overflow", "east")
    plate(s, 8, 1, 2, "vault_label", "south")
    return s


def link_scene():
    s = Structure("logext/link", 7, 5, 7)
    s.put(3, 1, 3, "create:packager", facing="down")
    s.put(3, 2, 3, "create:stock_link", face="floor", facing="north", powered=False)
    plate(s, 2, 2, 3, "link_filter", "east")
    plate(s, 4, 2, 3, "link_reserve", "west")
    plate(s, 3, 2, 2, "link_alarm", "south")
    plate(s, 3, 2, 4, "link_quota", "north")
    plate(s, 3, 3, 3, "link_gate", "down")
    return s


def gauge_scene():
    s = Structure("logext/gauge", 7, 5, 7)
    s.put(3, 1, 3, "create:factory_gauge", face="floor", facing="north")
    plate(s, 2, 1, 3, "gauge_gate", "east")
    plate(s, 4, 1, 3, "gauge_eco", "west")
    plate(s, 3, 1, 2, "gauge_dial", "south")
    plate(s, 3, 1, 4, "gauge_output", "north")
    plate(s, 3, 2, 3, "gauge_guard", "down")
    return s


def hub_scene():
    s = Structure("logext/hub", 7, 5, 7)
    vault(s, 3, 1, 3)
    s.put(4, 1, 3, "create:packager", facing="down")
    s.put(4, 2, 3, "create:stock_link", face="floor", facing="north", powered=False)
    s.put(3, 1, 2, "minecraft:stone")
    s.put(3, 2, 2, "create:factory_gauge", face="floor", facing="north")
    s.put(3, 2, 3, ours("compressed_hub"), powered=False)
    plate(s, 2, 2, 3, "readout_gauge", "east")
    return s


def copier_scene():
    s = Structure("logext/copier", 11, 5, 8)
    for x in (2, 6):
        vault(s, x, 1, 3)
        plate(s, x, 2, 3, "vault_filter", "down")
    for i, name in enumerate(RACK):
        s.put(1 + i, 1, 6, ours("extension_rack_" + name))
    return s


STRUCTURES = [vault_scene, link_scene, gauge_scene, hub_scene, copier_scene]

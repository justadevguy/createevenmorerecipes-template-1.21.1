"""Ponder structures of the Grand Multiblocks (read by tools/gen_ponder_structures.py).

Scenes: multiblocks/ponder/scenes/GrandScenes (multiblocks/shell, hatches, addons, links, tiers). All use a small
Frontier structure facing north: the controller at the front-bottom-centre, the hollow shell running south behind it
(`MultiblockDef.shellPositions`). Files: `ponder/multiblocks_shell.nbt`, `multiblocks_hatches.nbt`,
`multiblocks_addons.nbt`, `multiblocks_links.nbt`.

shell: Timber Dry-Kiln Shed (3x3x5) with the four item/fluid hatches, a Maintenance Hatch and a Redstone Port.
hatches: the same shed with the Parallel, Muffler, Recipe Lock, Auto-Feeder hatches and a Heat Input Hatch.
addons: Brick Lime Kiln (3x4x3) with Lagging Panels, a Catalyst Basket, an Economizer Hatch and a Smokestack column.
links: two Charcoal Pit Mounds (3x3x3) side by side with a Link Bus on each.
"""

from gen_ponder_structures import Structure, ours
from ponder.industry3 import column


def put_shell(s, cx, y0, z0, width, height, depth, wall, controller):
    """The controller at (cx, y0, z0) facing north and the hollow shell behind it, like MultiblockDef.shellPositions."""
    half = width // 2
    for dy in range(height):
        for dz in range(depth):
            for dx in range(-half, half + 1):
                if dx == 0 and dy == 0 and dz == 0:
                    continue
                if dy in (0, height - 1) or dz in (0, depth - 1) or dx in (-half, half):
                    s.put(cx + dx, y0 + dy, z0 + dz, ours(wall))
    s.put(cx, y0, z0, ours(controller), facing="north", formed=True, active=False)


def hatch(s, x, y, z, role, tier="cast_iron"):
    s.put(x, y, z, ours(role), tier=tier)


def shed(name):
    s = Structure(name, 5, 5, 7)
    put_shell(s, 2, 1, 1, 3, 3, 5, "slatted_timber_wall", "timber_dry_kiln_controller")
    return s


def shell():
    s = shed("multiblocks_shell")
    hatch(s, 1, 2, 2, "gm_item_input_hatch")
    hatch(s, 3, 2, 2, "gm_item_output_hatch")
    hatch(s, 1, 2, 4, "gm_fluid_input_hatch")
    hatch(s, 3, 2, 4, "gm_fluid_output_hatch")
    hatch(s, 2, 3, 5, "gm_maintenance_hatch")
    hatch(s, 2, 2, 5, "gm_redstone_port")
    return s


def hatches():
    s = shed("multiblocks_hatches")
    hatch(s, 1, 2, 2, "gm_parallel_hatch")
    hatch(s, 3, 2, 2, "gm_muffler_hatch")
    hatch(s, 1, 2, 4, "gm_recipe_lock_hatch")
    hatch(s, 3, 2, 4, "gm_auto_feeder_hatch")
    hatch(s, 2, 3, 5, "gm_heat_input_hatch")
    s.put(3, 2, 5, "minecraft:barrel", facing="up")
    return s


def addons():
    s = Structure("multiblocks_addons", 5, 9, 5)
    put_shell(s, 2, 1, 1, 3, 4, 3, "kiln_brick_wall", "brick_lime_kiln_controller")
    s.put(1, 1, 3, ours("lagging_panel"))
    s.put(3, 1, 3, ours("lagging_panel"))
    s.put(1, 3, 3, ours("lagging_panel"))
    s.put(3, 3, 3, ours("lagging_panel"))
    hatch(s, 1, 2, 2, "gm_catalyst_basket")
    hatch(s, 3, 2, 2, "gm_economizer_hatch")
    column(s, 2, 5, 2, 3)
    return s


def links():
    s = Structure("multiblocks_links", 11, 5, 5)
    put_shell(s, 2, 1, 1, 3, 3, 3, "kiln_brick_wall", "charcoal_pit_mound_controller")
    put_shell(s, 8, 1, 1, 3, 3, 3, "kiln_brick_wall", "charcoal_pit_mound_controller")
    hatch(s, 3, 2, 2, "gm_link_bus")
    hatch(s, 7, 2, 2, "gm_link_bus")
    return s


STRUCTURES = [shell, hatches, addons, links]

"""Plates that attach to a host block, one entry each: run tools/tables/gen_attachments.py after editing. Code, art, recipe, loot, names,
tooltips and JEI pages are written. The plate is placed against the host, shows its fill on a comparator and in goggles, and can be read
by a Display Link; a redstone signal pauses it.

An entry is a dict:
  id      "crate_vacuum"
  host    vault      an Item Vault          link     a Stock Link            gauge    a Factory Gauge
          inventory  anything with slots    tank     anything with tanks     machine  a Workshop machine
  does    a list; the number is in brackets
            ("signal", 90)   full redstone to every other side while the host is at least 90 % full
            ("collect", 4)   dropped items within 4 blocks go into the host
            "eject"          a redstone pulse throws one stack out of the host (instead of pausing)
            ("low", 10)      full redstone to every other side while the host is at most 10 % full
            ("overflow", 90) moves what is over 90 % into the block behind the plate
            ("void", 90)     destroys what is over 90 % (a stack or a bucket at a time)
            ("pull", 8)      moves items (mB for a tank) from the block behind the plate into the host, up to 8 a time (every 8 ticks)
            ("push", 8)      the other way round
  look    (metal, accent RGB); metals: cast_iron bronze steel titanium carbon_steel blazesteel cryosteel brass
  craft   (pattern, key[, count]). Keep the gates: guide/rules.md
  info    what it is for, in a sentence. What it does is added to the tooltip and JEI page
Optional:
  ponder  False: no Ponder scene (write your own in scenes_table.py); without it one is written
  name    shown name (default: the id in words)
  map     MapColor constant (default METAL)

Example:
  {"id": "vault_vacuum", "host": "vault", "does": [("collect", 4), ("signal", 90)], "look": ("steel", (90, 160, 220)),
   "craft": ([" H ", "PMP"], {"H": "minecraft:hopper", "P": "#gated/plates/steel", "M": "thermal_mechanism"}),
   "info": "Sweeps the floor into a vault."},

By hand: a plate that changes how its host works (Vault Stack, Lock, the Gauge and Link plates) needs a mixin (logext/), and a Fan
Extension style kinetic boost for a new host is extension/ (guide/systems/extensions.md).
"""

ATTACHMENTS = [
    # Fluid Expansion V chat 2: tank plates
    {"id": "overflow_plate", "host": "tank", "does": [("overflow", 90)], "look": ("bronze", (80, 150, 200)),
     "craft": ([" H ", "PMP"], {"H": "create:fluid_pipe", "P": "#gated/plates/bronze", "M": "thermal_mechanism"}),
     "info": "Moves what would overfill a tank into the tank behind the plate, so nothing is lost."},
    {"id": "void_plate", "host": "tank", "does": [("void", 90)], "look": ("bronze", (120, 70, 150)),
     "craft": ([" H ", "PMP"], {"H": "create:fluid_valve", "P": "#gated/plates/bronze", "M": "thermal_mechanism"}),
     "info": "Throws away what overfills a tank, so a machine feeding it never stalls."},
    {"id": "low_level_plate", "name": "Low Level Plate", "host": "tank", "does": [("low", 10)], "look": ("brass", (220, 90, 60)),
     "craft": ([" H ", "PMP"], {"H": "minecraft:redstone_torch", "P": "create:iron_sheet", "M": "create:electron_tube"}),
     "info": "Warns when a tank is running dry."},
]

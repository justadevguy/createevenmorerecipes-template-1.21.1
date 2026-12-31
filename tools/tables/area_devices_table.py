"""
Devices that work on what is in front of them or round them (traps, jets, fans, sprayers, healing posts), one entry each: run
tools/tables/gen_area_devices.py after editing. Gives code, art, recipe, loot, names, tooltip, JEI page.

An entry is a dict:
  id        "flame_jet_trap"
  area      ("beam", 6, 1)     from its front, 6 blocks far, 1 block to each side; a solid block stops it
            ("around", 4)      everything within 4 blocks, through walls
  does      a list of  ("damage", 4)  ("heal", 2)  ("burn", 5) seconds  ("push", 1.0)  ("pull", 0.5)  ("effect", "minecraft:slowness", 5, 1)
            seconds and level  ("omen", 600) Bad Omen for that many seconds to players,
            of the level of the omen extract in "fluid" (nothing is used with nobody to give it to)  "douse" puts out burning entities and fires  "clear" removes lingering clouds (gas, smoke, potions)
            World changes: "snow" lays snow layers  "freeze" still water to ice  "thaw" melts snow and ice  "warm" unfreezes entities  ("chill", 4) fully frozen for 4 seconds
            ("convert", "minecraft:cobblestone" or "#ns:tag", "minecraft:gravel", 0.25)  (never give it ore: rules.md "No infinite metal")
  look      (metal, accent RGB); metals: cast_iron bronze steel titanium carbon_steel blazesteel cryosteel
  craft     (pattern, key) of the plain block. Keep the gates: guide/rules.md
  info      what it is for, in a sentence. What it does is added to the tooltip and JEI page
Optional:
  when      "always" (default) | "signal" while powered | "no_signal" until powered | "pulse" once a new signal | "near" when a target is in reach
  spares    "players" | "mobs"           whom it leaves alone (default: nobody)
  only      "#ns:entity_tag"             it works on these creatures and no others (bound vexes are never touched); only_says names them
  every     ticks between two uses, 20; with "stress" that is at 64 RPM
  stress    SU per RPM: needs a shaft at its back (Compressed 8x)
  fluid     ("minecraft:lava", 4000, 50)  id or "#tag", tank, mB a use
  sets_fire True: "burn" lights the ground too (with mob griefing on), not only entities
  particle  "minecraft:flame" (default minecraft:cloud); one without settings of its own
  spots     8: random places a use that "snow", "freeze", "thaw" and "convert" work on (twice as many Compressed)
  compressed  True: a Compressed version too, twice the reach and fluid a use, 4x the tank
  name      shown name (default: the id in words)
  mechanism of the Compressed recipe (default "thermal_mechanism")
  map       MapColor constant (default METAL)
  ruin      True: a trap of the ruins: no craft, drops nothing when broken, no Compressed
  ponder    False: no automatic Ponder scene (ponder_tables.py; a block in a scene of scenes_table.py gets none anyway)

Example:
  {"id": "snow_blower", "area": ("beam", 8, 2), "does": ["snow", "freeze"], "when": "signal", "every": 4, ...}
  {"id": "flame_jet_trap", "area": ("beam", 5, 1), "does": [("burn", 4), ("damage", 2)], "when": "near", "fluid": ("minecraft:lava", 2000, 25),
   "particle": "minecraft:flame", "look": ("steel", (220, 110, 40)), "compressed": True, "info": "Guards a corridor.",
   "craft": (["PNP", "PMP"], {"P": "#gated/plates/steel", "N": "create:fluid_pipe", "M": "thermal_mechanism"})},

Kills give no player drops or experience. By hand: moving parts, own shots, work on crops or items, owners who are spared.
"""

DEVICES = [
    # Fluid Expansion V: pressure and hydraulics
    {"id": "water_monitor", "area": ("beam", 10, 1), "does": ["douse", ("push", 1.2)], "when": "signal", "every": 5,
     "fluid": ("minecraft:water", 4000, 100), "particle": "minecraft:splash", "look": ("steel", (60, 130, 220)), "compressed": True,
     "info": "A water cannon on a post: puts out fires and drives back anything in its way.",
     "craft": (["PNP", "PMP", " S "], {"P": "#createevenmorerecipes:gated/plates/steel", "N": "create:nozzle", "S": "create:fluid_pipe",
                                       "M": "createevenmorerecipes:thermal_mechanism"})},
    # War Ruins chat 3: live traps of the ruins. They spare mobs, and breaking one destroys it.
    {"id": "ruin_flame_vent", "area": ("beam", 5, 1), "does": [("burn", 4), ("damage", 2)], "when": "near", "spares": "mobs", "every": 30,
     "particle": "minecraft:flame", "look": ("cast_iron", (220, 110, 40)), "ruin": True, "ponder": False,
     "info": "An old flame vent that still burns whoever steps in front of it."},
    {"id": "ruin_dart_slot", "area": ("beam", 8, 1), "does": [("damage", 3), ("effect", "minecraft:poison", 4, 1)], "when": "near",
     "spares": "mobs", "every": 40, "particle": "minecraft:crit", "look": ("bronze", (90, 130, 70)), "ruin": True, "ponder": False,
     "info": "A slot in the wall that spits poisoned darts down a passage."},
    {"id": "ruin_spike_plate", "area": ("around", 1), "does": [("damage", 4), ("effect", "minecraft:slowness", 2, 3)], "when": "near",
     "spares": "mobs", "every": 30, "particle": "minecraft:crit", "look": ("steel", (170, 60, 50)), "ruin": True, "ponder": False,
     "info": "Rusted spikes that spring up at whoever comes close."},
    {"id": "ruin_gas_vent", "area": ("around", 3), "does": [("effect", "minecraft:poison", 4, 1), ("effect", "minecraft:nausea", 6, 1)],
     "when": "near", "spares": "mobs", "every": 80, "particle": "minecraft:sneeze", "look": ("cast_iron", (140, 170, 60)),
     "ruin": True, "ponder": False, "info": "A leaking canister of old war gas."},
    # Trial Chambers expansion chat 1: the presses of the Copper Gearworks and the updraft of the Wind Shaft
    {"id": "ruin_press", "area": ("beam", 3, 1), "does": [("damage", 6), ("effect", "minecraft:slowness", 2, 4)], "when": "near",
     "spares": "mobs", "every": 40, "particle": "minecraft:crit", "look": ("bronze", (200, 120, 80)), "ruin": True, "ponder": False,
     "info": "A copper press that slams down on whoever stands under it."},
    {"id": "ruin_updraft", "area": ("beam", 14, 1), "does": [("effect", "minecraft:levitation", 1, 4), ("effect", "minecraft:slow_falling", 8, 1)],
     "when": "near", "spares": "mobs", "every": 5, "particle": "minecraft:small_gust", "look": ("steel", (150, 200, 210)),
     "ruin": True, "ponder": False, "info": "An old wind fan that lifts whoever steps over it, and lets them down softly."},
    # Frozen Vaults chat 1: the Rime Traps of the frozen wing
    # Drowned Vaults chat 1: the Tide Traps' current jet
    {"id": "ruin_current_jet", "area": ("beam", 7, 1), "does": [("push", 1.4)], "when": "near", "spares": "mobs", "every": 8,
     "particle": "minecraft:bubble_pop", "look": ("bronze", (70, 160, 170)), "ruin": True, "ponder": False,
     "info": "An old sluice jet that throws back whoever swims in front of it."},
    # Trial Chambers IV chat 1: the Foundry Traps
    {"id": "ruin_flame_jet", "area": ("beam", 6, 1), "does": [("damage", 3), ("burn", 3)], "when": "near", "spares": "mobs", "every": 30,
     "particle": "minecraft:flame", "look": ("steel", (230, 110, 30)), "ruin": True, "ponder": False,
     "info": "An old furnace mouth that spits flame at whoever stands before it."},
    {"id": "ruin_slag_drop", "area": ("beam", 7, 1), "does": [("damage", 6), ("burn", 2)], "when": "near", "spares": "mobs", "every": 50,
     "particle": "minecraft:lava", "look": ("cast_iron", (240, 90, 20)), "ruin": True, "ponder": False,
     "info": "A tipped slag ladle that pours on whoever walks beneath."},
    {"id": "ruin_rime_vent", "area": ("beam", 6, 1), "does": [("damage", 2), ("chill", 4)], "when": "near", "spares": "mobs", "every": 30,
     "particle": "minecraft:snowflake", "look": ("steel", (170, 220, 245)), "ruin": True, "ponder": False,
     "info": "An old rime vent that breathes frost at whoever steps in front of it."},
    {"id": "ruin_icicle_drop", "area": ("beam", 7, 1), "does": [("damage", 6), ("chill", 2)], "when": "near", "spares": "mobs", "every": 50,
     "particle": "minecraft:item_snowball", "look": ("steel", (120, 180, 240)), "ruin": True, "ponder": False,
     "info": "Icicles that break loose over whoever walks beneath."},
    {"id": "ruin_frost_plate", "area": ("around", 1), "does": [("chill", 6), ("effect", "minecraft:slowness", 3, 2)], "when": "near",
     "spares": "mobs", "every": 30, "particle": "minecraft:snowflake", "look": ("cryosteel", (150, 230, 250)), "ruin": True,
     "ponder": False, "info": "A plate that freezes the feet of whoever comes close."},
    # Bad Omen chat 2
    {"id": "omen_censer", "area": ("around", 6), "does": [("omen", 600)], "when": "signal", "every": 40, "look": ("bronze", (132, 82, 172)),
     "fluid": ("#createevenmorerecipes:omen_extracts", 2000, 100), "particle": "minecraft:witch", "compressed": True,
     "info": "Burns omen extract to mark everyone near with Bad Omen, ready for a raid or an ominous trial.",
     "craft": (["PLP", "PMP", "PFP"], {"P": "#c:plates/brass", "L": "minecraft:lantern", "M": "create:precision_mechanism",
                                       "F": "create:fluid_pipe"})},
    # Evoker's Court chat 4
    {"id": "warding_lantern", "area": ("around", 8), "does": [("damage", 4), ("push", 1.0), "clear"], "only": "#createevenmorerecipes:hexbane",
     "every": 20, "stress": 4.0, "look": ("bronze", (150, 250, 190)), "particle": "minecraft:end_rod", "compressed": True,
     "info": "Keeps the Court off a base: it burns vexes, drives casters back and blows away their hexes.",
     "craft": (["PLP", "PMP", "PSP"], {"P": "#gated/plates/bronze", "L": "minecraft:lantern", "M": "fire_mechanism", "S": "create:shaft"})},
    # Village Siege chat 3
    {"id": "tar_spout", "area": ("beam", 6, 1), "does": [("effect", "minecraft:slowness", 5, 4), ("effect", "minecraft:weakness", 5, 1)],
     "when": "near", "spares": "players", "stress": 4.0, "every": 30, "fluid": ("createevenmorerecipes:crude_oil", 4000, 50),
     "particle": "minecraft:squid_ink", "look": ("cast_iron", (40, 32, 28)), "compressed": True,
     "info": "Pours sticky crude in front of it to mire attackers. Players are spared.",
     "craft": (["PNP", "PMP", "PSP"], {"P": "#gated/plates/cast_iron", "N": "create:fluid_pipe", "M": "fire_mechanism", "S": "create:shaft"})},
    {"id": "field_kitchen", "area": ("around", 8), "does": [("heal", 2)], "only": "#createevenmorerecipes:town_folk", "only_says": "players, villagers, golems and the town watch",
     "every": 40, "stress": 2.0, "fluid": ("minecraft:water", 2000, 25), "particle": "minecraft:happy_villager",
     "look": ("bronze", (220, 160, 80)), "compressed": True, "info": "Ladles out hot broth that mends the defenders round it.",
     "craft": (["PLP", "PMP", "PSP"], {"P": "#gated/plates/bronze", "L": "minecraft:smoker", "M": "fire_mechanism", "S": "create:shaft"})},
    # War Ruins V chat 1
    {"id": "searchlight", "area": ("around", 32), "does": [("effect", "minecraft:glowing", 3, 1)], "every": 40, "only": "#createevenmorerecipes:flyers",
     "only_says": "flyers", "stress": 4, "look": ("steel", (240, 230, 160)), "particle": "minecraft:end_rod",
     "craft": (["PLP", "PGP", "PCP"], {"P": "#gated/plates/steel", "L": "minecraft:redstone_lamp", "G": "war_gyro", "C": "combustion_mechanism"}),
     "info": "Picks out flyers in the sky: they glow through the dark, and your turrets hit them half as hard again."},
]

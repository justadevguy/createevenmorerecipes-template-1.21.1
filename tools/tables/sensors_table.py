"""Redstone devices, one entry each: run tools/tables/gen_sensors.py after editing. An entry gives a small block that looks at the block it
is placed against and gives a redstone signal to every other side: code, art, recipe, loot, names, tooltip, JEI page. A click with an
empty hand turns its signal inside out.

An entry is a dict:
  id        "tank_alarm"
  reads     signal    redstone coming out of the block       fluid, items   how full its tanks or inventory are
            speed     15 at 256 RPM                          stress         the share of its network's stress in use, 15 overstressed
            heat      5 heated, 10 superheated, 15 Ultra     cold           4 chilled, 8 frozen, 12 cryogenic, 15 absolute
            running   15 while a Workshop machine runs       light          0 to 15
            yield    nuggets a Sifter found in the last minute
            players, monsters, dropped_items   how many within "range"      weather   7 rain, 15 thunderstorm
                              time     0 sunrise, 4 noon, 8 sunset, 12 midnight
  gives     "analog"            the reading itself, 0 to 15
            ("switch", 12)      15 from that reading on, else 0
            ("pulse", 12, 10)   one pulse of 10 ticks each time the reading gets there
            ("hold", 12, 40)    15 while it is there and 40 ticks after
            ("window", 0, 7)    15 from the first reading to the second (a shift timer; ("window", 9, 2) goes over the wrap)
  look      (metal, accent RGB); metals: cast_iron bronze steel titanium carbon_steel blazesteel cryosteel brass
  craft     (pattern, key[, count])
  info      what it is for, in a sentence. What it reads and gives is added to the tooltip and JEI page
Optional:
  name      shown name (default: the id in words)
  range     blocks, for players, monsters and dropped_items (default 8)
  interval  ticks between two looks (default 10, at least 2)
  sound     "minecraft:event.raid.horn": played each time the condition starts to hold
  display   "omen" | "raid": what a Display Link on it shows (workshop/sensor/OmenReadout)
  (reads omen: the strongest omen of a player in range, 3 a level; raid: 1, then 2 a wave)

Example:
  {"id": "tank_alarm", "reads": "fluid", "gives": ("switch", 13), "look": ("bronze", (70, 140, 190)),
   "craft": (["P", "C", "P"], {"P": "#gated/plates/bronze", "C": "minecraft:comparator"}), "info": "Warns before a tank runs over."},

"signal" with pulse or hold makes delay and timer blocks. By hand: links, screens and settings, several inputs, a memory.

Every entry gets a Ponder scene (ponder_power.py: the watched block, the reading, the signal on a lamp). "ponder": {"title": "...",
"extra": ["More text."]} adds to it, "ponder": False leaves it out.
"""

SENSORS = [
    {"id": "low_tank_alarm", "reads": "fluid", "gives": ("window", 0, 3), "look": ("bronze", (200, 90, 60)),
     "craft": (["P", "C", "P"], {"P": "#gated/plates/bronze", "C": "minecraft:comparator"}),
     "info": "Signals when a tank is nearly empty, to start a pump."},
    {"id": "full_tank_alarm", "reads": "fluid", "gives": ("switch", 13), "look": ("bronze", (70, 140, 190)),
     "craft": (["P", "R", "P"], {"P": "#gated/plates/bronze", "R": "minecraft:redstone_torch"}),
     "info": "Signals before a tank runs over, to shut a valve."},
    {"id": "yield_monitor", "reads": "yield", "gives": "analog", "look": ("bronze", (120, 170, 90)),
     "craft": (["P", "C", "T"], {"P": "#gated/plates/bronze", "C": "minecraft:comparator", "T": "thermal_mechanism"}),
     "info": "Watches what a Sifter finds, for farms that switch off when the gravel runs poor."},
    {"id": "vibration_monitor", "reads": "vibration", "gives": "analog", "look": ("steel", (200, 90, 60)),
     "craft": (["P", "C", "T"], {"P": "#createevenmorerecipes:gated/plates/steel", "C": "vibration_probe", "T": "thermal_mechanism"}),
     "info": "Listens to the rotor of the turbine it is placed against: 1 for a new rotor, 14 nearly worn out, 15 worn out.", "ponder": False},
    # Bad Omen chat 2
    {"id": "omen_sensor", "reads": "omen", "gives": "analog", "look": ("brass", (132, 82, 172)), "range": 16, "display": "omen",
     "craft": (["PEP", "PMP"], {"P": "#c:plates/brass", "E": "minecraft:amethyst_shard", "M": "create:precision_mechanism"}),
     "info": "Watches the omens of players near it and the raid around it."},
    {"id": "raid_siren", "reads": "raid", "gives": ("switch", 1), "look": ("brass", (190, 60, 50)), "display": "raid",
     "sound": "minecraft:event.raid.horn",
     "craft": (["PBP", "PMP"], {"P": "#c:plates/brass", "B": "minecraft:bell", "M": "create:precision_mechanism"}),
     "info": "Sounds the raid horn and signals while a raid runs here."},
    # War Ruins V chat 1
    {"id": "air_raid_siren", "reads": "flyers", "gives": ("switch", 1), "range": 48, "look": ("steel", (200, 70, 50)),
     "sound": "minecraft:event.raid.horn",
     "craft": (["PBP", "PCP"], {"P": "#gated/plates/steel", "B": "minecraft:bell", "C": "combustion_mechanism"}),
     "info": "Wails when flyers come and tells players near which side they are on."},
]

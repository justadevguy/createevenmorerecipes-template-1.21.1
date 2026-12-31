"""One-off devices and fluid devices, one entry each: run tools/tables/gen_devices.py after editing. An entry writes the textures,
models, blockstate, loot, crafting, mining tag, names, tooltip, JEI page, advancement, Ponder scene and the registration
(devicekit/GeneratedDevices.java). Standard library only.

An entry says what the block is in one of three ways:
  does    a fluid device with no Java of its own: it converts one or two fluids into another, or lifts a source block from below.
          {"in": [("minecraft:water", 250), ("brine", 100)], "out": ("brackish_water", 350)}   or  {"lift": (32, 1000)}
          (depth, mB a batch; an optional third value is the only fluid or "#tag" it lifts). Optional keys: "ticks" (20, at 64 RPM),
          "stress" (8 SU/RPM), "minRpm" (16), "heat": "heated" | "superheated", "cold": "chilled" | "frozen" | "cryogenic" |
          "absolute", "redstone": True (a signal pauses it). Fluid goes in and out by pipe on any side; it also pushes its product
          into any neighbouring tank by itself. Its shaft runs from front to back.
  code    "water.ChainPump": your own block entity class (water/ChainPumpBlockEntity extends util/device KineticDevice or SmartDevice;
          it declares its tanks and slots itself). With "stress": n it has a shaft, without it none. "parts": {"tank_name": "Shown"}
          names its tanks and slots. "renderer": False when it draws its own shaft.
  (none)  only the assets, text and recipe; the block is registered by your own Java.

Other keys:
  id        "brine_mixer"
  info      what it is for, in a sentence (needed). The numbers of a `does` device are added to the JEI text
  craft     (pattern, key) or (pattern, key, count). Keep the gates: guide/rules.md
  shape     a stock shape (press drum hood hopper tank tower bed; needs "look": (metal, accent RGB)) or your own boxes
            [((x0, y0, z0), (x1, y1, z1), "texture key"), ...], modelled facing north
  textures  with your own boxes: {key: "create:block/andesite_casing" | "steel_sheet_block" (ours) | ("casing", metal, accent RGB)
            | ("ribbed", metal, accent RGB) | ("plate", RGB) | ("noise", RGB)}
  states    {"warm": {"key": texture}}: a second model used when that boolean block state is true (your Java sets it)
  turn      "facing" (default: four sides) | "all" (six) | "none"
  cutout    True: textures with holes
Optional:
  name, tip (summary, (condition, behaviour), ...), advancement (path, parent, title, text[, frame]), lang {key: text},
  tags [extra tag paths], map (MapColor), metal (of "tiers"), tiers True (Compressed and Supercompressed versions; needs "metal"
  and "does" or "code"), gate "thermal" | "fire" | "combustion" (check_gates holds the recipe to it), ponder False or overrides

Example:
  {"id": "brine_mixer", "does": {"in": [("minecraft:water", 250), ("brine", 100)], "out": ("brackish_water", 350), "stress": 4},
   "look": ("bronze", (80, 150, 170)), "shape": "tank", "craft": (["PTP", "PMP"], {"P": "#gated/plates/bronze", "T": "create:fluid_tank",
   "M": "thermal_mechanism"}), "gate": "thermal", "info": "Mixes brine back into water."},

By hand: tethers to players, moving items or entities, area effects beyond the area_devices table, block-moving logic.
"""

DEVICES = [
  {"id": "dread_altar", "info": "Right-click with a bone, blaze powder, rotten flesh or a chain to take a Dread Pact: a curse (less "
   "health, harder hits from Dread mobs, hunger, slowness). After 6 Dread mobs fall with it held, your next Dread Vault pays one "
   "extra roll for each pact. Sneak-click with an empty hand to break your pacts. Death breaks them too.",
   "craft": (["SKS", "DCD", "DDD"], {"S": "minecraft:soul_lantern", "K": "dread_key", "C": "minecraft:crying_obsidian", "D": "dreadstone"}),
   "shape": [((1, 0, 1), (15, 3, 15), "base"), ((4, 3, 4), (12, 10, 12), "stem"), ((1, 10, 1), (15, 14, 15), "top")],
   "textures": {"base": ("plate", (44, 24, 60)), "stem": ("ribbed", "steel", (150, 70, 210)), "top": ("noise", (96, 40, 140))},
   "turn": "none", "cutout": False, "map": "COLOR_PURPLE",
   "advancement": ("dread/altar", "dread/key", "Struck Bargain", "Build a Dread Altar")},
  {"id": "sigil_anvil", "code": "dread.SigilAnvil", "stress": 8, "parts": {"gear": "Gear", "sigil": "Sigil", "result": "Result"},
   "info": "Fits a sigil into Dreadite gear. Put in a piece that already has one, with no sigil waiting, to take it out again and get "
   "both back. One sigil per piece. Needs 16 RPM.",
   "craft": (["III", " D ", "CAC"], {"I": "#createevenmorerecipes:gated/ingots/dreadite", "D": "dreadstone", "C": "create:andesite_casing",
   "A": "minecraft:anvil"}),
   "shape": "press", "look": ("steel", (150, 70, 210)), "map": "COLOR_PURPLE",
   "advancement": ("dread/anvil", "dread/dreadite", "Socketed", "Build a Sigil Anvil")},
]

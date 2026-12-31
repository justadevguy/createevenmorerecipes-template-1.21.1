"""Gemworks (lab gems) table: the single source of ids, numbers and lang for the generators in tools/gemworks/.

Every number quoted in lang, JEI info pages, Ponder or the guide (yields, times, mB, odds) is read from here by the
generators and hand-copied into the lang text: change a number here, then fix the lang text and `guide/systems/gemworks.md`.
Chat 1 (Lab Diamond) fills the diamond line; later chats append their gems.
"""

MOD = "createevenmorerecipes"

# ---- Numbers (ticks are at 16 RPM, the Workshop scale) ---------------------------------------------------------------

GRAPHITE_FROM_COKE = (3, "coke")            # 3 Coke -> 1 Graphite, superheated Basin
GRAPHITE_FROM_PETCOKE = (2, "petroleum_coke")
GRAPHITE_FROM_CARBON_BLACK = (3, "carbon_black")
GRAPHITE_FROM_METHANE_MB = 500              # mixing, superheated: 500 mB Liquid Methane -> 1 Graphite

HPHT_TIME = 600
HPHT_RUNS = (
    # (name, solvent nugget ingredient, graphite in, grit out)
    ("iron_solvent", {"tag": "c:nuggets/iron"}, 2, 2),
    ("invar_solvent", {"tag": "createevenmorerecipes:gated/nuggets/invar"}, 2, 3),
)

SEED_PLATE_GRIT = 4                         # 4 grit + 1 Silicon Wafer -> 1 Seed Plate

CVD_TIME = 1200
CVD_GAS_MB = 250
CVD_FLAWLESS_CHANCE = 0.06                  # extra flawless rough diamond per run
FEED_GAS_METHANE_MB = 100                   # mixing: 100 mB Liquid Methane + 900 mB Liquid Hydrogen -> 1000 mB CVD Feed Gas
FEED_GAS_HYDROGEN_MB = 900

LAB_ROUGH_DIAMONDS = 1                      # polish: Lab Rough Diamond -> 1 Diamond
FLAWLESS_LAB_ROUGH_DIAMONDS = 2             # polish: Flawless Lab Rough Diamond -> 2 Diamonds (the ore line's flawless gives 3)
SANDPAPER_GRIT = 3                          # Diamond Sandpaper: Sand Paper + Paper + 3 grit
SANDPAPER_USES = 64                         # Create's has 8 (Gemworks.DIAMOND_SANDPAPER_DURABILITY must match)

# ---- Chat 2: New Gems (lab only: ruby, sapphire, topaz, peridot, opal) ---------------------------------------------

GEMS = ("ruby", "sapphire", "topaz", "peridot", "opal")
GEM_NAMES = {"ruby": "Ruby", "sapphire": "Sapphire", "topaz": "Topaz", "peridot": "Peridot", "opal": "Opal"}
DOPANT_GEMS = ("ruby", "sapphire", "topaz", "peridot")    # opal needs no dopant

KAOLIN_MILL_TIME = 100                      # milling: 1 Clay Ball -> 1 Kaolin
LEACH_KAOLIN = 3                            # mixing, heated: 3 Kaolin + 250 mB Hydrochloric Acid + 250 mB Lye -> 2 Aluminium Hydroxide
LEACH_ACID_MB = 250
LEACH_LYE_MB = 250
LEACH_OUT = 2
CALCINE_TIME = 200                          # blasting: 1 Aluminium Hydroxide -> 1 Alumina

FLUOROSILICATE_SILICA_MB = 500              # mixing: 500 mB Silica Sol + 500 mB Hydrofluoric Acid -> 1000 mB Fluorosilicate Solution
FLUOROSILICATE_HF_MB = 500

# Dopants (mixing, no heat), non-metal ingredients only: (gem, [(item, count)], dopants out)
DOPANTS = (
    ("ruby", (("minecraft:redstone", 2), ("minecraft:red_dye", 1), ("minecraft:nether_wart", 1)), 2),
    ("sapphire", (("minecraft:lapis_lazuli", 2), ("minecraft:blue_dye", 1), ("minecraft:quartz", 1)), 2),
    ("topaz", (("minecraft:glowstone_dust", 2), ("minecraft:yellow_dye", 1), ("minecraft:bone_meal", 1)), 2),
    ("peridot", (("minecraft:slime_ball", 1), ("minecraft:green_dye", 1), ("minecraft:bone_meal", 1)), 2),
)

# Growth runs. flame_fusion = Verneuil Furnace (items only, Ultra heat); autoclaving = the existing Autoclave.
VERNEUIL_TIME = 1500                        # ticks at 16 RPM
VERNEUIL_ALUMINA = 3
VERNEUIL_FLAWLESS_CHANCE = 0.08
TOPAZ_TIME = 900                            # Autoclave, ticks at 64 RPM, Ultra
TOPAZ_ALUMINA = 3
TOPAZ_SOLUTION_MB = 250
TOPAZ_FLAWLESS_CHANCE = 0.08
PERIDOT_TIME = 700                          # Autoclave, Superheated
PERIDOT_SAND = 4
PERIDOT_BRINE_MB = 250
PERIDOT_FLAWLESS_CHANCE = 0.06
OPAL_TIME = 2400                            # Autoclave, Heated: slow gelling
OPAL_SHARDS = 2
OPAL_SOL_MB = 500
OPAL_FLAWLESS_CHANCE = 0.05
GEM_FROM_ROUGH = 1                          # polish: lab rough -> 1 gem, flawless -> 2 gems
GEM_FROM_FLAWLESS = 2

# ---- Chat 3: Lapidary and Uses ---------------------------------------------------------------------------------------------
# Lapidary Bench (`faceting`, items only, no heat): a gem is cut 1:1 into a Cabochon or a Brilliant, a Brilliant is re-cut into a
# Flawless Brilliant. Industrial Diamond Grit is the consumable abrasive. Nothing turns a cut back into a gem, grit or graphite.
VANILLA_CUT_GEMS = ("diamond", "emerald", "amethyst", "quartz")
CUT_GEMS = VANILLA_CUT_GEMS + GEMS
CUT_GEM_NAMES = {"diamond": "Diamond", "emerald": "Emerald", "amethyst": "Amethyst", "quartz": "Quartz"} | GEM_NAMES
CUT_GEM_TAG = {"diamond": "c:gems/diamond", "emerald": "c:gems/emerald", "amethyst": "c:gems/amethyst", "quartz": "c:gems/quartz"}
LAPIDARY_MIN_RPM = 16
LAPIDARY_STRESS = 6                         # SU per RPM
CABOCHON_GRIT, CABOCHON_TIME = 1, 200       # gem + 1 grit -> 1 Cabochon (ticks at 16 RPM)
BRILLIANT_GRIT, BRILLIANT_TIME = 2, 400     # gem + 2 grit -> 1 Brilliant
FLAWLESS_GRIT, FLAWLESS_TIME = 3, 600       # Brilliant + 3 grit -> 1 Flawless Brilliant

LAMP_LIGHT = 13                             # light level of a Gem Lamp
LAMP_PER_CRAFT = 2                          # 1 Brilliant + 1 Glowstone -> 2 Gem Lamps
GLASS_PER_CRAFT = 8                         # 8 Glass + 1 Cabochon -> 8 Gem Glass

LENS_GEMS = ("ruby", "sapphire", "topaz", "diamond")
LENS_TIME = 240                             # Optics Bench: Flawless Brilliant + Optic Lens + molten glass -> Gem Lens
LENS_GLASS_MB = 125
# Gem Lens Kits (Machine Upgrade kind LENS, one per machine): (speed factor, stress factor)
LENS_KITS = {"ruby": (1.6, 1.30), "sapphire": (1.2, 0.80), "topaz": (1.4, 1.00), "diamond": (1.8, 0.85)}
PRECISION_LENS_OUT = 2                      # optics: Sapphire Lens + molten glass -> 2 Precision Lenses
PRECISION_LENS_TIME = 200
RUBY_LASER_OUT = 3                          # photonic assembly: LED + 2 Mirrors + Ruby Lens + Gold Wire -> 3 Laser Diodes
RUBY_LASER_TIME = 120

# Items that only this system's recipes may make (rule check in gen_gemworks_recipes.py).
LAB_ITEMS = ("graphite", "graphite_block", "industrial_diamond_grit", "diamond_seed_plate", "lab_rough_diamond",
             "flawless_lab_rough_diamond", "diamond_sandpaper", "kaolin", "aluminium_hydroxide", "alumina",
             "ruby_dopant", "sapphire_dopant", "topaz_dopant", "peridot_dopant", "verneuil_furnace") + tuple(
    prefix + g for g in ("ruby", "sapphire", "topaz", "peridot", "opal") for prefix in ("lab_rough_", "flawless_lab_rough_"))
# Recipe types that may consume Alumina (never a smelting / blasting / melting type: no aluminium metal exists).
ALUMINA_CONSUMERS = ("createevenmorerecipes:flame_fusion", "createevenmorerecipes:autoclaving")
# Recipe types that may consume a lab rough gem (polishing only: the Lapidary Bench cuts polished gems, never roughs).
LAB_ROUGH_CONSUMERS = ("create:sandpaper_polishing",)

# ---- Lang (item / block names are `item.<MOD>.<id>`; tooltip summaries use _underscores_ for highlights) --------------

NAMES = {
    "graphite": "Graphite",
    "graphite_block": "Block of Graphite",
    "industrial_diamond_grit": "Industrial Diamond Grit",
    "diamond_seed_plate": "Diamond Seed Plate",
    "lab_rough_diamond": "Lab Rough Diamond",
    "flawless_lab_rough_diamond": "Flawless Lab Rough Diamond",
    "diamond_sandpaper": "Diamond Sandpaper",
    "hpht_press": "HPHT Press",
    "cvd_reactor": "CVD Reactor",
    "verneuil_furnace": "Verneuil Furnace",
    "kaolin": "Kaolin",
    "aluminium_hydroxide": "Aluminium Hydroxide",
    "alumina": "Alumina",
}
for _g in GEMS:
    NAMES[_g] = GEM_NAMES[_g]
    NAMES["lab_rough_" + _g] = "Lab Rough " + GEM_NAMES[_g]
    NAMES["flawless_lab_rough_" + _g] = "Flawless Lab Rough " + GEM_NAMES[_g]
    NAMES[_g + "_block"] = "Block of " + GEM_NAMES[_g]
for _g in DOPANT_GEMS:
    NAMES[_g + "_dopant"] = GEM_NAMES[_g] + " Dopant"

# ---- Chat 3 ids and names ---------------------------------------------------------------------------------------------------
CUT_KINDS = ("cabochon", "brilliant", "flawless_brilliant")
LAMP_BLOCKS = tuple(g + "_lamp" for g in CUT_GEMS)
GLASS_BLOCKS = tuple(g + "_glass" for g in CUT_GEMS)
CUT_ITEMS = tuple(g + "_" + k for g in CUT_GEMS for k in CUT_KINDS)
LENS_ITEMS = tuple(g + "_lens" for g in LENS_GEMS)
KIT_ITEMS = tuple(g + "_lens_kit" for g in LENS_GEMS)
LAB_ITEMS = LAB_ITEMS + CUT_ITEMS + LAMP_BLOCKS + GLASS_BLOCKS + LENS_ITEMS + KIT_ITEMS

NAMES["lapidary_bench"] = "Lapidary Bench"
for _g in CUT_GEMS:
    _n = CUT_GEM_NAMES[_g]
    NAMES[_g + "_cabochon"] = _n + " Cabochon"
    NAMES[_g + "_brilliant"] = _n + " Brilliant"
    NAMES[_g + "_flawless_brilliant"] = "Flawless " + _n + " Brilliant"
    NAMES[_g + "_lamp"] = _n + " Lamp"
    NAMES[_g + "_glass"] = _n + " Glass"
for _g in LENS_GEMS:
    NAMES[_g + "_lens"] = CUT_GEM_NAMES[_g] + " Lens"
    NAMES[_g + "_lens_kit"] = CUT_GEM_NAMES[_g] + " Lens Kit"

#!/usr/bin/env python3
"""Writes Gemworks' lang keys (names, tooltips, JEI titles and info pages, machine messages) into en_us.json through
tools/lang_add.py. Numbers are read from gemworks_table.py, so the text follows the table; rerun after changing it.

Usage (repo root): python3 tools/gemworks/gen_gemworks_lang.py
"""

import json
import subprocess
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gemworks_table as T  # noqa: E402

ROOT = Path(__file__).resolve().parents[2]
MOD = T.MOD
BLOCKS = ("graphite_block", "hpht_press", "cvd_reactor", "verneuil_furnace", "lapidary_bench") + tuple(
    g + "_block" for g in T.GEMS) + T.LAMP_BLOCKS + T.GLASS_BLOCKS


def new_gem_tips(tip):
    """Chat 2: tooltips of the alumina line, dopants, new gems, blocks and the Verneuil Furnace."""
    tip("kaolin", "Refined _white clay_, milled from Clay Balls. Leached with acid into _Aluminium Hydroxide_.")
    tip("aluminium_hydroxide", "A white gel precipitated from kaolin. _Blast_ it into _Alumina_.")
    tip("alumina", "Pure aluminium oxide: the feed of the _Verneuil Furnace_ and the topaz growth. It is a ceramic powder, "
        "not a metal: nothing smelts it into aluminium.")
    for g, parts, out in T.DOPANTS:
        tip(g + "_dopant", "A pinch of colouring ash for _%s_ growth. Mixed from dyes and minerals, no metal." % T.GEM_NAMES[g])
    for g in T.GEMS:
        n = T.GEM_NAMES[g]
        tip("lab_rough_" + g, "A lab-grown rough %s. _Polish_ it with sandpaper into a _%s_." % (n, n))
        tip("flawless_lab_rough_" + g, "A flawless lab-grown rough %s. Polish it into _%d %ss_." % (n, T.GEM_FROM_FLAWLESS, n))
        tip(g, "A lab-grown %s: a polished gem with no ore behind it." % n)
        tip(g + "_block", "Nine _%ss_, stored." % n, "block")
    tip("verneuil_furnace", "Melts _Alumina_ and a _Dopant_ in an oxy-hydrogen flame onto a seed: grows _Ruby_ and _Sapphire_.",
        "block", [
            ("When powered from the top, with an Ultra burner directly below",
             "Runs at _16 RPM_ or more for _8 SU_ per RPM. It needs an _Ultra_ heater below (an Extreme Blaze Burner or an "
             "Oxy-Hydrogen Burner); a run without it waits and uses nothing."),
            ("When it is fed",
             "Funnels and chutes put _Alumina_ and a _Dopant_ in and take the roughs out. A run takes %d Alumina and one "
             "Dopant." % T.VERNEUIL_ALUMINA),
        ])


def new_gem_info(lang, info):
    """Chat 2: JEI info pages, numbers read from the table."""
    lang[info + "kaolin"] = ("Kaolin is milled from a Clay Ball in a Millstone (%d ticks). Three Kaolin, %d mB of Hydrochloric Acid and "
                             "%d mB of Lye in a heated Mixer make %d Aluminium Hydroxide." % (
                                 T.KAOLIN_MILL_TIME, T.LEACH_ACID_MB, T.LEACH_LYE_MB, T.LEACH_OUT))
    lang[info + "aluminium_hydroxide"] = ("Aluminium Hydroxide is leached from Kaolin (3 Kaolin, acid and lye, heated Mixer, %d "
                                          "out). A Blast Furnace calcines it into Alumina (%d ticks)." % (T.LEACH_OUT, T.CALCINE_TIME))
    lang[info + "alumina"] = ("Alumina is calcined Aluminium Hydroxide. A ruby or sapphire run in the Verneuil Furnace takes %d, "
                              "a topaz run in the Autoclave %d. It is not a metal: no recipe smelts it, and it is not a dust."
                              % (T.VERNEUIL_ALUMINA, T.TOPAZ_ALUMINA))
    lang[info + "dopant"] = ("Dopants colour a growth: Ruby (Redstone, Red Dye, Nether Wart), Sapphire (Lapis Lazuli, Blue Dye, "
                             "Nether Quartz), Topaz (Glowstone Dust, Yellow Dye, Bone Meal) and Peridot (Slime Ball, Green Dye, "
                             "Bone Meal) are each mixed into 2 dopants with no metal. Opal needs none.")
    pct = lambda x: round(x * 100)  # noqa: E731
    lang[info + "rough_ruby"] = ("The Verneuil Furnace melts %d Alumina and a Ruby Dopant onto a seed in %d ticks at 16 RPM on an "
                                 "Ultra burner and grows a Lab Rough Ruby; %d%% of the runs add a Flawless one. Polish with "
                                 "sandpaper: %d Ruby (%d for the flawless one)." % (
                                     T.VERNEUIL_ALUMINA, T.VERNEUIL_TIME, pct(T.VERNEUIL_FLAWLESS_CHANCE), T.GEM_FROM_ROUGH,
                                     T.GEM_FROM_FLAWLESS))
    lang[info + "rough_sapphire"] = lang[info + "rough_ruby"].replace("Ruby", "Sapphire")
    lang[info + "rough_topaz"] = ("The Autoclave grows a Lab Rough Topaz from %d Alumina, a Topaz Dopant and %d mB of Fluorosilicate "
                                  "Solution (Silica Sol and Hydrofluoric Acid, %d ticks at 64 RPM) on an Ultra burner; %d%% of the "
                                  "runs add a Flawless one. Polish with sandpaper: %d Topaz (%d for the flawless one)." % (
                                      T.TOPAZ_ALUMINA, T.TOPAZ_SOLUTION_MB, T.TOPAZ_TIME, pct(T.TOPAZ_FLAWLESS_CHANCE),
                                      T.GEM_FROM_ROUGH, T.GEM_FROM_FLAWLESS))
    lang[info + "rough_peridot"] = ("The Autoclave grows a Lab Rough Peridot from %d Sand, a Peridot Dopant and %d mB of Nether "
                                    "Brine (%d ticks at 64 RPM) on a Superheated burner; %d%% of the runs add a Flawless one. "
                                    "Polish with sandpaper: %d Peridot (%d for the flawless one)." % (
                                        T.PERIDOT_SAND, T.PERIDOT_BRINE_MB, T.PERIDOT_TIME, pct(T.PERIDOT_FLAWLESS_CHANCE),
                                        T.GEM_FROM_ROUGH, T.GEM_FROM_FLAWLESS))
    lang[info + "rough_opal"] = ("The Autoclave gels a Lab Rough Opal from %d Prismarine Shards and %d mB of Silica Sol on a Heated "
                                 "burner. It is slow (%d ticks at 64 RPM); %d%% of the runs add a Flawless one. Polish with "
                                 "sandpaper: %d Opal (%d for the flawless one)." % (
                                     T.OPAL_SHARDS, T.OPAL_SOL_MB, T.OPAL_TIME, pct(T.OPAL_FLAWLESS_CHANCE), T.GEM_FROM_ROUGH,
                                     T.GEM_FROM_FLAWLESS))
    for g in T.GEMS:
        lang[info + "gem_" + g] = ("%s is lab-grown only: there is no ore and no worldgen. Nine make a Block of %s (and back). Gems "
                                   "are not metal: nothing here turns a gem into dust or grit." % (T.GEM_NAMES[g], T.GEM_NAMES[g]))
    lang[info + "verneuil_furnace"] = ("The Verneuil Furnace is turned from above (16 RPM or more, 8 SU per RPM) on an Ultra burner: "
                                       "%d Alumina and a Dopant give a Lab Rough Ruby or Sapphire in %d ticks at 16 RPM (%d%% flawless)."
                                       % (T.VERNEUIL_ALUMINA, T.VERNEUIL_TIME, round(T.VERNEUIL_FLAWLESS_CHANCE * 100)))


def uses_tips(tip):
    """Chat 3: tooltips of the Lapidary Bench, the cuts, lamps, glass, lenses and kits."""
    tip("lapidary_bench", "Cuts a gem against a grinding wheel into a _Cabochon_, a _Brilliant_ or a _Flawless Brilliant_, one for one.",
        "block", [
            ("When powered from the top",
             "Runs at _%d RPM_ or more for _%d SU_ per RPM. It needs no heater." % (T.LAPIDARY_MIN_RPM, T.LAPIDARY_STRESS)),
            ("When it is fed",
             "Funnels and chutes put a _gem_ and _Industrial Diamond Grit_ in and take the cut stones out. The grit is used up; "
             "a cut never gives more than the one gem it came from."),
        ])
    for g in T.CUT_GEMS:
        n = T.CUT_GEM_NAMES[g]
        tip(g + "_cabochon", "A smooth domed _%s_, cut at the _Lapidary Bench_. Craft _%s Glass_ from it." % (n, n))
        tip(g + "_brilliant", "A faceted _%s_, cut at the _Lapidary Bench_. Craft a _%s Lamp_ from it, or cut it further." % (n, n))
        tip(g + "_flawless_brilliant", "A _%s Brilliant_ re-cut to perfection. The _Optics Bench_ grinds it into a lens." % n)
        tip(g + "_lamp", "A glowing _%s_ lamp. It needs no power." % n, "block")
        tip(g + "_glass", "Tinted, see-through _%s_ glass." % n, "block")
    for g in T.LENS_GEMS:
        n = T.CUT_GEM_NAMES[g]
        speed, stress = T.LENS_KITS[g]
        tip(g + "_lens", "A _%s_ lens, ground in the _Optics Bench_. It makes a _%s Lens Kit_." % (n, n))
        tip(g + "_lens_kit", "A Machine Upgrade: right-click a Workshop machine to fit it (one lens per machine). "
            "_%s_ speed, _%s_ stress." % (pct(speed), pct(stress)))


def pct(factor):
    return "x%s" % ("%.2f" % factor).rstrip("0").rstrip(".")


def uses_info(lang, info):
    """Chat 3: JEI info pages, numbers read from the table."""
    lang[info + "lapidary_bench"] = ("The Lapidary Bench is turned from above (%d RPM or more, %d SU per RPM) and needs no heater. "
                                     "A gem and %d grit make a Cabochon (%d ticks at 16 RPM), a gem and %d grit a Brilliant (%d), a "
                                     "Brilliant and %d grit a Flawless Brilliant (%d). Every cut is one for one: it never gives more "
                                     "than the gem it took. The grit is used up." % (
                                         T.LAPIDARY_MIN_RPM, T.LAPIDARY_STRESS, T.CABOCHON_GRIT, T.CABOCHON_TIME, T.BRILLIANT_GRIT,
                                         T.BRILLIANT_TIME, T.FLAWLESS_GRIT, T.FLAWLESS_TIME))
    lang[info + "cabochon"] = ("A Cabochon is cut at the Lapidary Bench from a gem and %d grit (%d ticks at 16 RPM). Surround one with "
                               "%d Glass to craft %d Gem Glass." % (T.CABOCHON_GRIT, T.CABOCHON_TIME, 8, T.GLASS_PER_CRAFT))
    lang[info + "brilliant"] = ("A Brilliant is cut at the Lapidary Bench from a gem and %d grit (%d ticks at 16 RPM). A Brilliant and a "
                                "Glowstone craft %d Gem Lamps; re-cut with %d grit it becomes a Flawless Brilliant."
                                % (T.BRILLIANT_GRIT, T.BRILLIANT_TIME, T.LAMP_PER_CRAFT, T.FLAWLESS_GRIT))
    lang[info + "flawless_brilliant"] = ("A Flawless Brilliant is a Brilliant re-cut with %d grit (%d ticks at 16 RPM). In the Optics Bench "
                                         "it and an Optic Lens, in %d mB of Molten Glass, grind a Ruby, Sapphire, Topaz or Diamond Lens."
                                         % (T.FLAWLESS_GRIT, T.FLAWLESS_TIME, T.LENS_GLASS_MB))
    lang[info + "gem_lamp"] = ("A Gem Lamp shines at light level %d and needs no power. A Brilliant and a Glowstone craft %d lamps."
                               % (T.LAMP_LIGHT, T.LAMP_PER_CRAFT))
    lang[info + "gem_glass"] = ("Gem Glass is tinted see-through glass: 8 Glass round a Cabochon craft %d." % T.GLASS_PER_CRAFT)
    lang[info + "gem_lens"] = ("A gem lens is ground in the Optics Bench from a Flawless Brilliant, an Optic Lens and %d mB of Molten Glass "
                               "(%d ticks). Four of them make a Lens Kit. A Sapphire Lens and glass also coat %d Precision Lenses, and a "
                               "Ruby Lens in the Photonics Bench makes %d Laser Diodes in place of an Optic Lens." % (
                                   T.LENS_GLASS_MB, T.LENS_TIME, T.PRECISION_LENS_OUT, T.RUBY_LASER_OUT))
    lang["createevenmorerecipes.info.hardware.upgrade.lens"] = (
        "A Lens Kit is fitted by right-clicking a Workshop machine; a machine takes one lens, which uses the same slot as a bearing "
        "or gearset (a Compressed machine has two). Ruby: %s speed, %s stress. Sapphire: %s speed, %s stress. Topaz: %s speed, %s "
        "stress. Diamond: %s speed, %s stress." % tuple(pct(x) for g in ("ruby", "sapphire", "topaz", "diamond") for x in T.LENS_KITS[g]))


def build():
    lang = {}
    for ident, name in T.NAMES.items():
        kind = "block" if ident in BLOCKS else "item"
        lang["%s.%s.%s" % (kind, MOD, ident)] = name
    lang["fluid_type.%s.cvd_feed_gas" % MOD] = "CVD Feed Gas"
    lang["fluid_type.%s.fluorosilicate_solution" % MOD] = "Fluorosilicate Solution"

    def tip(ident, text, kind="item", extra=None):
        lang["%s.%s.%s.tooltip.summary" % (kind, MOD, ident)] = text
        for i, (cond, behave) in enumerate(extra or [], 1):
            lang["%s.%s.%s.tooltip.condition%d" % (kind, MOD, ident, i)] = cond
            lang["%s.%s.%s.tooltip.behaviour%d" % (kind, MOD, ident, i)] = behave

    tip("graphite", "Carbon in a dense bar: the feed of the _HPHT Press_. Pressed from _Coke_, _Petroleum Coke_ or _Carbon Black_ in a "
        "_superheated_ Basin, or cracked out of _Liquid Methane_.")
    tip("graphite_block", "Nine _Graphite_, stored.", "block")
    tip("industrial_diamond_grit", "A hard _abrasive_ from the HPHT Press. It sets the _Diamond Seed Plate_ and the "
        "_Diamond Sandpaper_. It is not a gem and nothing turns back into it.")
    tip("diamond_seed_plate", "A _Silicon Wafer_ set with grit: the seed the _CVD Reactor_ grows a diamond on. Used up by the run.")
    tip("lab_rough_diamond", "A lab-grown rough diamond. _Polish_ it with sandpaper (by hand or in a Deployer) into a _Diamond_. "
        "The ore line's Autoclave does not take it.")
    tip("flawless_lab_rough_diamond", "A flawless lab-grown rough diamond. Polish it into _%d Diamonds_." % T.FLAWLESS_LAB_ROUGH_DIAMONDS)
    tip("diamond_sandpaper", "A _Sand Paper_ with _eight times_ the uses (%d). Polishes by hand or in a _Deployer_ like Create's."
        % T.SANDPAPER_USES)

    tip("hpht_press", "Squeezes _graphite_ and a _solvent metal nugget_ between two anvils into _Industrial Diamond Grit_.", "block", [
        ("When powered from the top, with a heater directly below",
         "Runs at _%d RPM_ or more for _10 SU_ per RPM. It needs a _Heated_ burner below; a run without enough heat waits "
         "and uses nothing." % 32),
        ("When it is fed",
         "Funnels, chutes and belts put _graphite_ and a _nugget_ in and take the grit out. The nugget is used up."),
    ])
    tip("cvd_reactor", "A glass vessel where _CVD Feed Gas_ settles on a _Diamond Seed Plate_ and grows a _Lab Rough Diamond_.", "block", [
        ("When powered from the top, with a heater directly below",
         "Runs at _16 RPM_ or more for _6 SU_ per RPM. Growing a diamond needs a _Superheated_ burner below."),
        ("When it is fed",
         "Pipes fill the _2,000 mB_ tank (feed gas only); funnels and chutes put the plate in and take the diamonds out. "
         "Each run uses _%d mB_ and a plate, and now and then (%d%%) grows a _flawless_ diamond too." % (
             T.CVD_GAS_MB, round(T.CVD_FLAWLESS_CHANCE * 100))),
    ])

    new_gem_tips(tip)
    uses_tips(tip)

    lang["createevenmorerecipes.recipe.faceting"] = "Faceting"
    lang["createevenmorerecipes.recipe.flame_fusion"] = "Flame Fusion"
    lang["createevenmorerecipes.recipe.hpht_pressing"] = "HPHT Pressing"
    lang["createevenmorerecipes.recipe.cvd_growing"] = "CVD Growing"
    lang["createevenmorerecipes.gemworks.needs_heat"] = "Needs more heat"
    lang["createevenmorerecipes.gemworks.needs_ultra"] = "Needs Ultra heat"

    info = "createevenmorerecipes.info.gemworks."
    lang[info + "graphite"] = ("Graphite is the lab diamond line's carbon: %d Coke, %d Petroleum Coke or %d Carbon Black in a "
                               "superheated Basin make one bar, and %d mB of Liquid Methane in a superheated Mixer makes one too. "
                               "Nine bars are a Block of Graphite." % (T.GRAPHITE_FROM_COKE[0], T.GRAPHITE_FROM_PETCOKE[0],
                                                                       T.GRAPHITE_FROM_CARBON_BLACK[0], T.GRAPHITE_FROM_METHANE_MB))
    lang[info + "grit"] = ("Industrial Diamond Grit comes from the HPHT Press and is only an abrasive: 4 of it and a Silicon Wafer "
                           "make a Diamond Seed Plate, 3 of it a Diamond Sandpaper. No gem is ever ground back into it.")
    lang[info + "seed_plate"] = ("A Diamond Seed Plate is crafted from %d Industrial Diamond Grit and a Silicon Wafer. The CVD "
                                 "Reactor uses one up per run." % T.SEED_PLATE_GRIT)
    lang[info + "lab_rough_diamond"] = ("The CVD Reactor grows a Lab Rough Diamond from every Seed Plate and %d mB of CVD Feed Gas, "
                                        "and %d%% of the runs add a Flawless one. Polishing with sandpaper gives %d Diamond (%d for "
                                        "the flawless one). They are not ore-line gems: the Autoclave's Grow recipes do not take them."
                                        % (T.CVD_GAS_MB, round(T.CVD_FLAWLESS_CHANCE * 100), T.LAB_ROUGH_DIAMONDS,
                                           T.FLAWLESS_LAB_ROUGH_DIAMONDS))
    lang[info + "diamond_sandpaper"] = ("A sandpaper with 8 times the durability of Create's: %d uses instead of 8. It works wherever "
                                        "sandpaper does (by hand, in a Deployer). Craft it from a Sand Paper, a Paper and %d grit."
                                        % (T.SANDPAPER_USES, T.SANDPAPER_GRIT))
    lang[info + "hpht_press"] = ("The HPHT Press is turned from above (%d RPM or more, 10 SU per RPM) on a Heated burner. Graphite and a "
                                 "solvent nugget become grit: 2 Graphite + an Iron Nugget give 2, 2 Graphite + an Invar Nugget give 3 "
                                 "(%d ticks at 16 RPM). The nugget is used up." % (32, T.HPHT_TIME))
    lang[info + "cvd_reactor"] = ("The CVD Reactor is turned from above (16 RPM or more, 6 SU per RPM) on a Superheated burner. "
                                  "A Seed Plate in %d mB of CVD Feed Gas grows a Lab Rough Diamond in %d ticks at 16 RPM, and "
                                  "now and then a Flawless one. Mix the gas from %d mB of Liquid Methane and %d mB of Liquid Hydrogen "
                                  "(1,000 mB)." % (T.CVD_GAS_MB, T.CVD_TIME, T.FEED_GAS_METHANE_MB, T.FEED_GAS_HYDROGEN_MB))
    new_gem_info(lang, info)
    uses_info(lang, info)
    # Lang text goes through String.format: a literal percent sign is written %%.
    return {k: v.replace("%", "%%") for k, v in lang.items()}


def main():
    lang = build()
    subprocess.run([sys.executable, str(ROOT / "tools/lang_add.py"), "-f", "-"], input=json.dumps(lang).encode(),
                   cwd=ROOT, check=True)
    print("%d Gemworks lang keys." % len(lang))


if __name__ == "__main__":
    main()

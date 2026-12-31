#!/usr/bin/env python3
"""Oil Works O0: fluid lang keys and fluid / item tags. Never hand-edit what it writes.

Usage (from the repo root): python3 tools/oilworks/gen_oilworks_core.py

The fluids themselves are `def(...)` lines in ExpansionFluids.java and entries in tools/fluids/gen_fluid_textures.py
TABLE (textures, bucket textures, bucket item models, placeable blockstates); this script checks that both agree with
FLUIDS below, then (idempotently, appending only what is missing) writes:
  lang: fluid_type.<id>, item.<id>_bucket (non-gas), block.<id> (placeable) -- one contiguous block at the end
  tags/fluid: corrosive, corrosive_strong, toxic, viscous, gases, cryogenic, flare_fuels, lamp_gases, jerrycan_fuels
  tags/item: fluid_expansion_buckets
Stage scripts of Oil Works (S1-S4) own their own lang blocks; this one owns only the fluid keys.
"""

import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
RES = ROOT / "src/main/resources"
LANG = RES / "assets/createevenmorerecipes/lang/en_us.json"
TAGS = RES / "data/createevenmorerecipes/tags"
JAVA = ROOT / "src/main/java/com/more_recipes/even_more_recipes/fluids/ExpansionFluids.java"
TEXTURES = ROOT / "tools/fluids/gen_fluid_textures.py"
MOD = "createevenmorerecipes"

# id, Kind, tint, flags, title
FLUIDS = [
    ("heavy_crude", "OILY", "15100C", "P,F,V4", "Heavy Crude"),
    ("desalted_crude", "OILY", "241A12", "F,V2", "Desalted Crude"),
    ("natural_gas", "GAS", "E8ECD0", "F", "Natural Gas"),
    ("sour_gas", "GAS", "D8D4A0", "F,C1,T", "Sour Gas"),
    ("lng", "CRYO", "C8E0F0", "F", "Liquefied Natural Gas"),
    ("helium", "GAS", "F8E0F0", "", "Helium"),
    ("reformate", "OILY", "F4E0A0", "F", "Reformate"),
    ("toluene", "WATERY", "F2ECC0", "F,T", "Toluene"),
    ("alkylate", "OILY", "F8F0D0", "F", "Alkylate"),
    ("premium_gasoline", "OILY", "FFE488", "F", "Premium Gasoline"),
    ("jet_fuel", "OILY", "E8D8A8", "F", "Jet Fuel"),
    ("biodiesel", "OILY", "C8D860", "F", "Biodiesel"),
    ("lube_cut", "OILY", "B8902C", "V2", "Lube Cut"),
    ("asphalt_binder", "OILY", "14100C", "V6", "Asphalt Binder"),
    ("rich_amine", "WATERY", "7AA8C0", "C1", "Rich Amine"),
    ("lean_amine", "WATERY", "A8D0E0", "C1", "Lean Amine"),
    ("fire_foam", "WATERY", "F4F4F4", "", "Fire Foam"),
    ("octane_booster", "WATERY", "D8C8F0", "T", "Octane Booster"),
    ("cetane_improver", "WATERY", "E8F0D0", "", "Cetane Improver"),
    ("road_paint", "WATERY", "F8F8F0", "", "Road Paint"),
    ("oil_slick", "OILY", "0C0A08", "P,F,V4", "Oil Slick"),
]

# Existing fluids joining a tag (ids only; flowing_ variants are added).
JERRYCAN = ["kerosene", "fuel_oil", "diesel", "gasoline", "premium_gasoline", "jet_fuel", "biodiesel", "lpg",
            "methanol", "ethanol"]
FLARE = ["natural_gas", "sour_gas", "toluene", "reformate", "oil_slick"]
LAMP = ["natural_gas"]


# JEI info text, key createevenmorerecipes.info.fluids.<id> (numbers quoted here are copied from oilworks.md)
INFO = {
    "heavy_crude": "Heavy Crude is thick (V4), flammable oil from Tar Sands (Centrifuge) and heavy deposits (the Pumpjack gives 70%% of the usual rate). Desalt it, then feed the Column, the Fluid Catalytic Cracker or the Delayed Coker.",
    "desalted_crude": "Desalted Crude comes from a Desalter (Crude Oil + Water, Brine out). The Column gets 15%% more from it.",
    "natural_gas": "Natural Gas is a flammable gas from Gas Wellheads (sweet pockets) or an Amine Treater. It fuels the Gas Turbine and Heat Exchangers, compresses to LPG and chills to LNG.",
    "sour_gas": "Sour Gas is a corrosive, toxic, flammable gas from sour gas pockets. Sweeten it in an Amine Treater; it burns in a Flare Stack.",
    "lng": "Liquefied Natural Gas: Natural Gas chilled in a Cryo Chiller. A cryogenic Column splits it into LPG, Fuel Gas, Nitrogen and Helium; the Gas Turbine burns it.",
    "helium": "Helium is a noble gas from LNG in a cryogenic Column. It glows in Discharge Lamps and liquefied, makes a Cold Plate Absolute, the coldest level (the Cryo Forge needs it).",
    "reformate": "Reformate is a high-octane liquid from the Catalytic Reformer. A Column splits it into Toluene, Benzene and Gasoline; the Blending Tank mixes it into premium fuel.",
    "toluene": "Toluene is a flammable, toxic solvent from Reformate. It makes Octane Booster, degreases in Dip Tanks and extracts in Solvent Extractors.",
    "alkylate": "Alkylate is a clean, high-octane fuel made in a Chemical Reactor from Propylene, Petroleum Gas and Sulfuric Acid. It goes into Premium Gasoline.",
    "premium_gasoline": "Premium Gasoline (Blending Tank: Gasoline, Alkylate, Octane Booster) is the best Combustion Engine liquid fuel.",
    "jet_fuel": "Jet Fuel (Blending Tank: Kerosene + Cetane Improver) is the best Gas Turbine fuel and burns well in Combustion Engines.",
    "biodiesel": "Biodiesel is a renewable fuel made in a Chemical Reactor from Plant Oil, Methanol and Lye (Glycerin as a byproduct).",
    "lube_cut": "Lube Cut is a vacuum-distilled heavy oil from the Vacuum Segment. A Hydrotreater turns it into Base Oil for lubricants.",
    "asphalt_binder": "Asphalt Binder is the thick residue of vacuum distillation. It doubles Asphalt, makes Shingles and feeds the Delayed Coker.",
    "rich_amine": "Rich Amine is Lean Amine loaded with sulfur from an Amine Treater. Heat it in the Treater to regenerate it.",
    "lean_amine": "Lean Amine (Chemical Reactor: Ammonia + Ethylene) scrubs sulfur out of Sour Gas in an Amine Treater.",
    "fire_foam": "Fire Foam (Mixer: Soap, Water, Carbon Dioxide). Sprinklers and Fire Hydrants with foam put out fires in a wider radius and clear flammable vapour.",
    "octane_booster": "Octane Booster is a toxic additive made from Toluene and Methanol. It goes into Premium Gasoline.",
    "cetane_improver": "Cetane Improver is an additive made from Nitric Acid and Petroleum Gas. It goes into Jet Fuel.",
    "road_paint": "Road Paint (Mixer: Titanium Dioxide + Varnish). Spout it onto Asphalt to paint road markings.",
    "oil_slick": "Oil Slick is a floating, flammable spill from offshore blowouts and broken barrels in water. An Oil Boom stops it spreading and an Oil Skimmer collects it.",
}


def spec(f):
    flags = f[3]
    return f"{f[0]}:{f[1]}:{f[2]}" + (f":{flags}" if flags else "")


def check_sources():
    java = JAVA.read_text(encoding="utf-8")
    tex = TEXTURES.read_text(encoding="utf-8")
    for f in FLUIDS:
        s = spec(f)
        if f'def("{s}")' not in java:
            raise SystemExit(f"ExpansionFluids.java lacks def(\"{s}\")")
        tex_spec = f"{f[0]}:{f[1]}:{f[2]}" + (":P" if "P" in f[3].split(",") else "")
        if not re.search(r"(?<![\w:])" + re.escape(tex_spec) + r"(?![\w:,])", tex):
            raise SystemExit(f"gen_fluid_textures.py TABLE lacks {tex_spec}")


def write_json(path, data):
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def append_tag(path, entries):
    data = json.loads(path.read_text(encoding="utf-8"))
    vals = list(data["values"])
    for e in entries:
        if e not in vals:
            vals.append(e)
    data["values"] = vals
    write_json(path, data)


def both(ids):
    out = []
    for i in ids:
        out += [f"{MOD}:{i}", f"{MOD}:flowing_{i}"]
    return out


def main():
    check_sources()
    lang = json.loads(LANG.read_text(encoding="utf-8"))
    for fid, kind, _, flags, title in FLUIDS:
        lang.setdefault(f"fluid_type.{MOD}.{fid}", title)
        if kind != "GAS":
            lang.setdefault(f"item.{MOD}.{fid}_bucket", f"{title} Bucket")
        if "P" in flags.split(","):
            lang.setdefault(f"block.{MOD}.{fid}", title)
        lang.setdefault(f"createevenmorerecipes.info.fluids.{fid}", INFO[fid])
    write_json(LANG, lang)

    def ids(pred):
        return [f[0] for f in FLUIDS if pred(f)]

    flag = lambda f, x: any(p == x for p in f[3].split(","))
    append_tag(TAGS / "fluid/corrosive.json", both(ids(lambda f: flag(f, "C1") or flag(f, "C2"))))
    append_tag(TAGS / "fluid/corrosive_strong.json", both(ids(lambda f: flag(f, "C2"))))
    append_tag(TAGS / "fluid/toxic.json", both(ids(lambda f: flag(f, "T"))))
    append_tag(TAGS / "fluid/viscous.json", both(ids(lambda f: any(p.startswith("V") for p in f[3].split(",")))))
    append_tag(TAGS / "fluid/gases.json", both(ids(lambda f: f[1] == "GAS")))
    append_tag(TAGS / "fluid/cryogenic.json", both(ids(lambda f: f[1] == "CRYO")))
    append_tag(TAGS / "fluid/flare_fuels.json", both(FLARE))
    append_tag(TAGS / "fluid/lamp_gases.json", [f"{MOD}:{i}" for i in LAMP])  # sources only, like its other entries
    jerry = TAGS / "fluid/jerrycan_fuels.json"
    if not jerry.exists():
        write_json(jerry, {"values": []})
    append_tag(jerry, both(JERRYCAN))
    append_tag(TAGS / "item/fluid_expansion_buckets.json",
               [f"{MOD}:{f[0]}_bucket" for f in FLUIDS if f[1] != "GAS"])
    print(f"oilworks core: {len(FLUIDS)} fluids")


if __name__ == "__main__":
    main()

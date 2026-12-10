#!/usr/bin/env python3
"""Oil Works O8: JEI info text of the safety, Pig and materials items, and the Fire Foam sentence on the Sprinkler,
Steel Sprinkler and Fire Hydrant info pages. Never hand-edit what it writes.
Usage (repo root): python3 tools/oilworks/gen_oilworks_info.py   (idempotent; numbers come from guide/systems/oilworks.md)
"""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent.parent
LANG = ROOT / "src/main/resources/assets/createevenmorerecipes/lang/en_us.json"
K = "createevenmorerecipes.info.oilworks."

INFO = {
    "gas_detector": "Gives a redstone signal of 0 to 15 from the flammable or toxic vapour within 6 blocks. Vapour comes from leaking or burst pipes and tanks, open pipe ends spilling a flammable gas, and broken barrels. It fades by a quarter every second. A Gas Detector next to a Siren and a Sprinkler with Fire Foam is a fire alarm.",
    "flash_fire": "A cloud of flammable gas (3 or more units, one unit per 100 mB leaked) or liquid vapour (2 or more) that reaches an open flame, lava, a lit furnace or a lit Blaze Burner within 3 blocks flashes over: flames over the cloud, burning entities, and for gases one small explosion. The explosion does not break blocks unless the config option blockDamage is on. flashFire = false in createevenmorerecipes-oilworks-safety.toml turns Flash Fire off.",
    "pipeline_pig": "Load Pipeline Pigs into a Pig Launcher. Each launch scrubs up to 64 connected pipes: every pipe's corrosion stage drops by one, and for 60 seconds viscosity and leaks slow the network no more.",
    "pig_launcher": "Holds 8 Pipeline Pigs. Right-click with pigs to load, with an empty hand to take one back. Every redstone pulse sends one pig down the pipe the front faces.",
    "petroleum_coke": "From the Fluid Catalytic Cracker and the Delayed Coker. Burns for 4800 ticks. It is not in any coke tag, so it never feeds the ore line. Four of them and a Rosin make a Graphite Electrode in a Pottery Kiln.",
    "carbon_black": "Soot from Fuel Oil or Heavy Crude in a superheated Chemical Reactor, or Oil Sludge in a Pyrolysis Retort. A Vulcanizer adds it to Latex and Sulfur for 3 Rubber instead of 2, and Tyre Stacks need it.",
    "graphite_electrode": "Lasts four times as long as a Copper Electrode in an Electrolyzer.",
    "synthetic_fibre": "Ethylene and Phenol in a Polymerizer. Four fibres make two Synthetic Fabric, and three fabrics and three strings make a Parachute.",
    "parachute": "Hold it in either hand while falling to fall slowly. It does nothing while standing, swimming, climbing, flying or gliding.",
    "tar_paper": "Paper and 250 mB Bitumen in a Spout. Two Tar Paper and two Gravel make four Asphalt Shingles.",
    "asphalt_shingles": "A roof block with slabs and stairs, crafted or stonecut.",
    "road_marking": "A thin line that gives the same speed as Asphalt. White: Asphalt and Road Paint in a Spout. Yellow: apply Yellow Dye to a White Road Marking by hand or with a Deployer.",
    "tyre_stack": "Landing on it cuts fall damage to 40%%. Six Rubber, two Plastic Sheets and a Carbon Black make two.",
    "paraffin_candle": "A Candle from Paraffin Wax, one to four per block, brighter than a vanilla candle.",
}

FOAM = {
    "createevenmorerecipes.info.infrastructure.sprinkler":
        " Fed Fire Foam it reaches 3 blocks further and also clears flammable vapour and Oil Slick.",
    "createevenmorerecipes.info.infrastructure.steel_sprinkler":
        " Fed Fire Foam it reaches 3 blocks further (8) and also clears flammable vapour and Oil Slick.",
    "createevenmorerecipes.info.infrastructure.fire_hydrant":
        " Fed Fire Foam the cone is half again as long and also clears flammable vapour and Oil Slick.",
}


def main():
    lang = json.loads(LANG.read_text(encoding="utf-8"))
    for k, v in INFO.items():
        lang[K + k] = v
    for k, add in FOAM.items():
        if add.strip() not in lang[k]:
            lang[k] = lang[k].rstrip() + add
    LANG.write_text(json.dumps(lang, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print("oilworks info:", len(INFO))


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Generate the TaCZ Rockets update: parts (Stage 1), then launchers, rockets and attachments (later stages).

Run: python3 tools/tacz/gen_rockets.py   (a rerun must leave git status clean)

Stage 1 writes the rocket parts' textures, models, lang, recipes and the gated tag edits:
  rocket_motor, warhead_casing, rocket_mechanism (sequenced assembly from a Thermal Mechanism), guidance_module,
  bomblet_dispenser.
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent))
from gen_tacz_arsenal import ASSETS, DATA, PALETTES, write_json  # noqa: E402

MOD = "createevenmorerecipes"
LANG_PATH = ASSETS / "lang" / "en_us.json"

# id, display name, tooltip
PARTS = [
    ("rocket_motor", "Rocket Motor",
     "A steel tube packed with Smokeless Powder and a bronze nozzle. The heart of every rocket."),
    ("warhead_casing", "Warhead Casing",
     "A pressed steel shell that holds a rocket's explosive charge."),
    ("rocket_mechanism", "Rocket Mechanism",
     "Gates rockets and rocket launchers. Built on a Thermal Mechanism."),
    ("guidance_module", "Guidance Module",
     "A Rocket Mechanism with a lens and red-alloy wiring. Steers a rocket toward where its shooter aims."),
    ("bomblet_dispenser", "Bomblet Dispenser",
     "A spring-loaded hopper that sheds bomblets from a rocket in flight."),
]


def draw_part(dst: Path, pid: str) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    sm, sd, sh = PALETTES["steel"]
    bm, bd, bh = PALETTES["bronze"]
    rm, rd, rh = PALETTES["red_alloy"]
    gm, gd, gh = PALETTES["gold"]
    fm, fd, fh = PALETTES["blazesteel"]
    if pid == "rocket_motor":
        d.rectangle([3, 5, 11, 10], fill=sm, outline=sd)       # body tube
        d.line([4, 6, 10, 6], fill=sh)
        d.rectangle([11, 6, 13, 9], fill=bm, outline=bd)       # nozzle
        d.point((14, 7), fill=fh)
        d.point((14, 8), fill=fm)
        d.rectangle([5, 7, 9, 8], fill=fd)                      # propellant band
    elif pid == "warhead_casing":
        d.rectangle([3, 6, 10, 10], fill=sm, outline=sd)       # shell
        d.polygon([(10, 6), (14, 8), (10, 10)], fill=sh, outline=sd)  # ogive
        d.line([4, 7, 9, 7], fill=sh)
        d.rectangle([6, 5, 7, 11], fill=rm)                     # warning band
    elif pid == "rocket_mechanism":
        d.rectangle([2, 4, 13, 11], fill=sd, outline=(30, 32, 38))
        d.rectangle([4, 6, 7, 9], fill=bm, outline=bd)          # gear block
        d.point((5, 7), fill=bh)
        d.rectangle([9, 5, 12, 10], fill=sm, outline=sd)
        d.rectangle([10, 6, 11, 9], fill=fm, outline=fd)        # thermal core
        d.point((10, 6), fill=fh)
        d.line([5, 11, 11, 11], fill=gm)
    elif pid == "guidance_module":
        d.rectangle([2, 4, 13, 11], fill=sd, outline=(30, 32, 38))
        d.ellipse([4, 5, 9, 10], fill=(86, 160, 214), outline=sh)  # lens
        d.point((6, 6), fill=(190, 230, 255))
        d.line([10, 5, 12, 5], fill=rm)
        d.line([10, 7, 12, 7], fill=rh)
        d.line([10, 9, 12, 9], fill=rd)
        d.point((12, 11), fill=gh)
    else:  # bomblet_dispenser
        d.rectangle([3, 3, 12, 9], fill=sm, outline=sd)         # hopper
        d.line([4, 4, 11, 4], fill=sh)
        d.polygon([(4, 9), (11, 9), (9, 13), (6, 13)], fill=sd, outline=(30, 32, 38))
        for x, y in [(5, 6), (8, 6), (10, 7)]:
            d.rectangle([x, y, x + 1, y + 1], fill=fm)           # bomblets
        d.line([6, 13, 9, 13], fill=bm)
    img.save(dst)


def gated(tag: str) -> dict:
    return {"tag": f"{MOD}:gated/{tag}"}


def item(i: str) -> dict:
    return {"item": i}


def deploy(inc: str, ingredient: dict) -> dict:
    return {
        "type": "create:deploying",
        "ingredients": [item(f"{MOD}:{inc}"), ingredient],
        "results": [{"id": f"{MOD}:{inc}"}],
    }


def parts(lang: dict) -> None:
    for pid, name, tip in PARTS:
        draw_part(ASSETS / "textures" / "item" / f"{pid}.png", pid)
        write_json(ASSETS / "models" / "item" / f"{pid}.json", {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{MOD}:item/{pid}"},
        })
        lang[f"item.{MOD}.{pid}"] = name
        lang[f"item.{MOD}.{pid}.tooltip.summary"] = tip
    # the transitional item reuses the Rocket Mechanism texture
    write_json(ASSETS / "models" / "item" / "incomplete_rocket_mechanism.json", {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": f"{MOD}:item/rocket_mechanism"},
    })
    lang[f"item.{MOD}.incomplete_rocket_mechanism"] = "Incomplete Rocket Mechanism"

    crafting = DATA / "recipe" / "crafting" / "rockets"
    write_json(crafting / "rocket_motor.json", {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": ["PSP", "PSP", " B "],
        "key": {
            "P": gated("plates/steel"),
            "S": item(f"{MOD}:smokeless_powder"),
            "B": gated("bushings/bronze"),
        },
        "result": {"id": f"{MOD}:rocket_motor", "count": 1},
    })
    write_json(crafting / "warhead_casing.json", {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": ["PBP", "P P", " P "],
        "key": {
            "P": gated("plates/steel"),
            "B": gated("bolts/steel"),
        },
        "result": {"id": f"{MOD}:warhead_casing", "count": 2},
    })
    write_json(crafting / "guidance_module.json", {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": ["WAW", "WMW", " P "],
        "key": {
            "W": gated("wires/red_alloy"),
            "A": item("minecraft:amethyst_shard"),
            "M": item(f"{MOD}:rocket_mechanism"),
            "P": gated("plates/steel"),
        },
        "result": {"id": f"{MOD}:guidance_module", "count": 1},
    })
    write_json(crafting / "bomblet_dispenser.json", {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": ["SCS", " H ", " P "],
        "key": {
            "S": gated("springs/spring_steel"),
            "C": item(f"{MOD}:warhead_casing"),
            "H": item("minecraft:hopper"),
            "P": gated("plates/steel"),
        },
        "result": {"id": f"{MOD}:bomblet_dispenser", "count": 1},
    })

    inc = "incomplete_rocket_mechanism"
    write_json(DATA / "recipe" / "sequenced_assembly" / "rockets" / "rocket_mechanism.json", {
        "type": "create:sequenced_assembly",
        "ingredient": item(f"{MOD}:thermal_mechanism"),
        "loops": 1,
        "results": [{"id": f"{MOD}:rocket_mechanism"}],
        "sequence": [
            deploy(inc, item(f"{MOD}:rocket_motor")),
            deploy(inc, item(f"{MOD}:clockwork_trigger_assembly")),
            deploy(inc, gated("bolts/steel")),
            {
                "type": "create:pressing",
                "ingredients": [item(f"{MOD}:{inc}")],
                "results": [{"id": f"{MOD}:{inc}"}],
            },
        ],
        "transitional_item": {"id": f"{MOD}:{inc}"},
    })


def main() -> None:
    lang: dict[str, str] = json.loads(LANG_PATH.read_text())
    parts(lang)
    LANG_PATH.write_text(json.dumps(lang, indent=2) + "\n")


if __name__ == "__main__":
    main()

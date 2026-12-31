#!/usr/bin/env python3
"""Writes the Ponder lang entries of the Kinetic tier into en_us.json (stdlib only).

Usage (from the repo root):

    python3 tools/gen_ponder_lang.py

Ponder reads scene text from the lang file (`<modid>.ponder.<scene id>.header`, `.text_N`, and
`<modid>.ponder.tag.<tag>` / `.description`); Create generates those lines with datagen, this mod writes them from the
Java sources instead. It reads the scenes/*.java of every package in PONDERS (kinetic, industry, workshop, fabrication, hardware, foundry, frontier, infrastructure, lubrication, millworks, smart_pump, fluids3, industry4, fortified, bitsbobs) in file-name order: `scene.title("id", "Title")` starts a
scene and each `.text("...")` call after it is `text_1`, `text_2`, ... in source order (which is the order Ponder
numbers them in when the scene runs, so scene text has to be written inline, in order, never in loops or helpers).
`.text` calls may use "a" + "b" concatenation. It also reads each Ponder tag's title and description from
the tags class of each package in PONDERS.

All keys starting with `createevenmorerecipes.ponder.` are removed from en_us.json and rewritten as one block at the
end of the file; everything else in the file is left byte for byte as it was. A second run changes nothing.
"""

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MOD = "createevenmorerecipes"
JAVA = ROOT / "src/main/java/com/more_recipes/even_more_recipes"
# Every package with Ponder scenes (scenes/*.java) and a tags class, in this order.
PONDERS = [
    (JAVA / "kinetic/ponder", "KineticPonderTags.java"),
    (JAVA / "industry/ponder", "IndustryPonderTags.java"),
    (JAVA / "measuring/ponder", "MeasuringPonderTags.java"),  # no tags class: the scenes are in Create's Kinetic Appliances tag
    (JAVA / "industry2/ponder", "Industry2PonderTags.java"),  # no tags class: the scenes use the Industry tag
    (JAVA / "workshop/ponder", "WorkshopPonderTags.java"),
    (JAVA / "fabrication/ponder", "FabricationPonderTags.java"),
    (JAVA / "tacz/armory/ponder", "ArmoryPonderTags.java"),
    (JAVA / "hardware/ponder", "HardwarePonderTags.java"),
    (JAVA / "bitsbobs/ponder", "BitsBobsPonderTags.java"),
    (JAVA / "components/ponder", "ComponentsPonderTags.java"),
    (JAVA / "indlog/ponder", "IndLogPonderTags.java"),
    (JAVA / "foundry/ponder", "FoundryPonderTags.java"),
    (JAVA / "frontier/ponder", "FrontierPonderTags.java"),
    (JAVA / "infrastructure/ponder", "InfrastructurePonderTags.java"),
    (JAVA / "lubrication/ponder", "LubricationPonderTags.java"),
    (JAVA / "maintenance/ponder", "MaintenancePonderTags.java"),
    (JAVA / "extension/ponder", "ExtensionPonderTags.java"),
    (JAVA / "nature/ponder", "NaturePonderTags.java"),
    (JAVA / "fluids2/ponder", "BreweryPonderTags.java"),
    (JAVA / "fluids2/ponder", "ChemistryPonderTags.java"),
    (JAVA / "fluids2/ponder", "AgroPonderTags.java"),
    (JAVA / "redstone/ponder", "RedstonePonderTags.java"),
    (JAVA / "millworks/ponder", "MillworksPonderTags.java"),
    (JAVA / "quartz/ponder", "QuartzPonderTags.java"),
    (JAVA / "quartz/ponder", "QuartzDevicePonderTags.java"),
    (JAVA / "fluids/ponder", "FluidPonderTags.java"),
    (JAVA / "fluids/ponder", "ChemPonderTags.java"),
    (JAVA / "fluids/ponder", "OilWorksPonderTags.java"),
    (JAVA / "revolution/ponder", "RevolutionPonderTags.java"),
    (JAVA / "smart_pump/ponder", "SmartPumpPonderTags.java"),  # no tags class: the pumps are in the Infrastructure tag
    (JAVA / "multiblocks/ponder", "GrandPonderTags.java"),  # no tags class: the scenes are in the Infrastructure tag
    (JAVA / "industry3/ponder", "Industry3PonderTags.java"),  # no tags class: the scenes are in the Infrastructure tag
    (JAVA / "transport/ponder", "TransportPonderTags.java"),  # no tags class: the scenes are in the Infrastructure tag
    (JAVA / "fluids3/ponder", "Fluids3PonderTags.java"),
    (JAVA / "fluids4/ponder", "Fluids4PonderTags.java"),
    (JAVA / "culinary/ponder", "CulinaryPonderTags.java"),
    (JAVA / "frontier2/ponder", "Frontier2PonderTags.java"),
    (JAVA / "industry4/ponder", "Industry4PonderTags.java"),  # no tags class: the scenes are in the Industry tag
    (JAVA / "fortified/ponder", "FortifiedPonderTags.java"),  # no tags class: the scenes are in the Industry and Infrastructure tags
    (JAVA / "trolley/ponder", "TrolleyPonderTags.java"),
    (JAVA / "logext/ponder", "LogExtPonderTags.java"),
    (JAVA / "gemworks/ponder", "GemworksPonderTags.java"),
    (JAVA / "postal/ponder", "PostalPonderTags.java"),
    (JAVA / "trades/ponder", "TradesPonderTags.java"),
    (JAVA / "deepfreeze/ponder", "DeepFreezePonderTags.java"),
    (JAVA / "pyro/ponder", "PyroPonderTags.java"),
    (JAVA / "fluidindustry/ponder", "FluidIndustryPonderTags.java"),
]
LANG = ROOT / "src/main/resources/assets" / MOD / "lang/en_us.json"

STR = r'"(?:[^"\\]|\\.)*"'
CONCAT = rf"{STR}(?:\s*\+\s*{STR})*"
TITLE = re.compile(rf'\.title\(\s*"([a-z0-9_/]+)"\s*,\s*({CONCAT})\s*\)')
TEXT = re.compile(rf"\.text\(\s*({CONCAT})\s*[,)]")
TAG_TITLE = re.compile(rf"\.title\(\s*({CONCAT})\s*\)")
TAG_DESC = re.compile(rf"\.description\(\s*({CONCAT})\s*\)")
TAG_ID = re.compile(r'public static final ResourceLocation (\w+) = KineticPonder\.id\("([a-z0-9_]+)"\)')
TAG_REG = re.compile(r"registerTag\((\w+)\)")


def unjava(literal):
    """The value of a Java string literal, or of several joined with +."""
    out = []
    for part in re.findall(STR, literal):
        out.append(re.sub(r"\\(.)", lambda m: {"n": "\n", "t": "\t"}.get(m.group(1), m.group(1)), part[1:-1]))
    return "".join(out)


def jstr(s):
    return json.dumps(s)


def scene_entries():
    entries = []
    # A package may list several tags classes (the Quartz update has two): read its scenes once.
    paths = list(dict.fromkeys(path for ponder, _ in PONDERS for path in sorted((ponder / "scenes").glob("*.java"))))
    for path in paths:
        source = path.read_text(encoding="utf-8")
        events = sorted([(m.start(), "title", m) for m in TITLE.finditer(source)]
                        + [(m.start(), "text", m) for m in TEXT.finditer(source)], key=lambda e: e[0])
        scene, index = None, 0
        for _, kind, m in events:
            if kind == "title":
                scene, index = m.group(1), 0
                entries.append((f"{MOD}.ponder.{scene}.header", unjava(m.group(2))))
            else:
                if scene is None:
                    sys.exit(f"{path.name}: .text(...) before any scene.title(...)")
                index += 1
                entries.append((f"{MOD}.ponder.{scene}.text_{index}", unjava(m.group(1))))
    return entries


def tag_entries():
    entries = []
    for ponder, tags in PONDERS:
        entries += tag_entries_of(ponder / tags)
    return entries


def tag_entries_of(path):
    if not path.exists():  # a package whose tags class is not written yet still has its scenes read
        return []
    source = path.read_text(encoding="utf-8")
    ids = dict(TAG_ID.findall(source))
    entries = []
    for m in TAG_REG.finditer(source):
        chunk = source[m.end():]
        end = chunk.find(".register()")
        chunk = chunk[:end]
        title, desc = TAG_TITLE.search(chunk), TAG_DESC.search(chunk)
        if not (title and desc and m.group(1) in ids):
            sys.exit(f"{path.name}: a registerTag needs a constant, .title(...) and .description(...)")
        key = f"{MOD}.ponder.tag.{ids[m.group(1)]}"
        entries.append((key, unjava(title.group(1))))
        entries.append((key + ".description", unjava(desc.group(1))))
    return entries


def main():
    entries = scene_entries() + tag_entries()
    keys = [k for k, _ in entries]
    if len(set(keys)) != len(keys):
        sys.exit("duplicate ponder lang keys: " + ", ".join(sorted({k for k in keys if keys.count(k) > 1})))

    lines = LANG.read_text(encoding="utf-8").rstrip().split("\n")
    assert lines[-1] == "}", "en_us.json should end with a closing brace"
    body = [l for l in lines[:-1] if not l.lstrip().startswith(f'"{MOD}.ponder.')]
    while body and not body[-1].strip():
        body.pop()
    body[-1] = body[-1].rstrip().rstrip(",") + ","
    block = [f"  {jstr(k)}: {jstr(v)}," for k, v in entries]
    block[-1] = block[-1].rstrip(",")
    LANG.write_text("\n".join(body + block + ["}"]) + "\n", encoding="utf-8")
    print(f"wrote {len(entries)} ponder lang entries")


if __name__ == "__main__":
    main()

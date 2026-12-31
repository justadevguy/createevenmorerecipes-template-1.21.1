#!/usr/bin/env python3
"""Bits & Bobs generator (stdlib): the small-part machine recipes, the part tags, and the checks.

Run from the repo root:  python3 tools/smallparts/gen_smallparts.py   (a rerun leaves `git status` clean)

Reads tools/smallparts/forms.py (metals, forms, machines, baselines). Writes (never hand-edit):
  recipe/<machine type>/<metal>_<form>.json    punching, cold_heading, thread_rolling, wire_forming,
                                               gear_shaping, ring_rolling, bearing_assembly (one run: 1 sheet or 1
                                               ingot -> a batch of parts)
  recipe/micro_moulding/<soft>.json            chat 3: one rubber / plastic item -> a batch of soft parts (Micro Moulder)
  recipe/kitting/<pack>.json                   chat 3: 8 packs, each a bundle of parts (Kitting Bench)
  recipe/plating/<metal>_<form>.json           chat 3: 8 parts + 1 zinc nugget -> 8 `plated` parts (Plating Barrel)
  recipe/crafting/bitsbobs/storage/*.json      chat 3: 9 parts <-> 1 keg
  assets/.../bitsbobs/catalog.json             chat 3: the JEI catalog (one entry per form / soft part)
  tags/item/bits_bobs_parts.json               every part (soft parts included)
  tags/item/bits_bobs_packs.json               the eight packs
  data/c/tags/item/<tag>/<metal>.json, data/c/tags/item/<tag>.json (aggregate)
  tags/item/gated/<tag>/<metal>.json           for the gated metals only
Checks (exit 1 on a violation):
  1. yield ladder: parts made x the form's reference cost / the nuggets fed <= the machine's target (<= 2.5 hard cap);
  2. every batch fits in a stack (<= 64) and every recipe has exactly one stock input;
  3. no loops: NO recipe of any other type takes a Bits & Bobs part or its tags (the new forms are machine-only and
     nothing recycles them; a later chat that adds a consumer must list it in ALLOWED_CONSUMERS);
  4. recipe inputs use the gated tags for gated metals (never `c:`), parts never feed the ore line.
Independent of the Fabrication -> salvage -> Fabrication chain (it prices its own recipes), but run it after any change to
forms.py; `tools/fabrication/part_costs.py` reads the same table for the baselines.
"""
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import forms  # noqa: E402

ROOT = HERE.parent.parent
DATA = ROOT / "src/main/resources/data"
MOD = "createevenmorerecipes"
RECIPES = DATA / MOD / "recipe"
CAP = 2.5
#: Directories (under recipe/) of recipes allowed to consume a part: chat 2 builds its machines, upgrades and Sprocket Chain
#: Drives from chat-1 parts (hand-written crafting recipes). None of them returns metal (the Salvager only takes tools and
#: armor), so nothing here can loop. `bronze_riveting/` (Trades chat 9, Riveting Bench) turns Bronze Blind Rivets into riveted decor
#: blocks only: nothing melts, salvages or crafts them back.
ALLOWED_CONSUMERS = ("crafting/bitsbobs", "bronze_riveting")


def write_json(path, data):
    text = json.dumps(data, indent=2) + "\n"
    if not path.exists() or path.read_text() != text:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text)


def stock_tag(metal, kind):
    """The recipe input tag of a metal's sheet / ingot: `c:` for the ungated metals, the private gated tag otherwise."""
    group = "plates" if kind == "plate" else "ingots"
    return "%s:gated/%s/%s" % (MOD, group, metal["id"]) if metal["gated"] else "c:%s/%s" % (group, metal["id"])


def part_tag(form, metal):
    """The recipe input tag of a part: gated for a gated metal, `c:` otherwise, `c:<tag>` for a soft part (metal None)."""
    if metal is None:
        return "c:%s" % form["tag"]
    return "%s:gated/%s/%s" % (MOD, form["tag"], metal["id"]) if metal["gated"] else "c:%s/%s" % (form["tag"], metal["id"])


def recipe(metal, form):
    machine = forms.machine_of(form)
    return {
        "type": "%s:%s" % (MOD, machine["type"]),
        "processing_time": machine["time"],
        "ingredients": [{"tag": stock_tag(metal, machine["input"])}],
        "results": [{"id": "%s:%s" % (MOD, forms.part_id(metal, form)), "count": forms.per_run(form)}],
    }


ASSETS = ROOT / "src/main/resources/assets" / MOD
PLATED = "%s:plated" % MOD


def soft_recipe(soft):
    return {"type": "%s:micro_moulding" % MOD, "processing_time": soft["time"],
            "ingredients": [{"item": soft["input"]}],
            "results": [{"id": "%s:%s" % (MOD, soft["id"]), "count": soft["count"]}]}


def pack_recipe(pack):
    ingredients = []
    for tag, metal, count in pack["inputs"]:
        form = next((f for f in forms.FORMS if f["tag"] == tag), None) or next(f for f in forms.SOFT if f["tag"] == tag)
        ingredients += [{"tag": part_tag(form, forms.metal_by_id(metal) if metal else None)}] * count
    return {"type": "%s:kitting" % MOD, "processing_time": pack["time"], "ingredients": ingredients,
            "results": [{"id": "%s:%s" % (MOD, pack["id"]), "count": 1}]}


def riveting_recipe(item):
    ingredients = []
    for tag, count in item["inputs"]:
        ingredients += [{"tag": "%s:gated/%s/steel" % (MOD, tag)}] * count
    return {"type": "%s:riveting" % MOD, "processing_time": item["time"], "ingredients": ingredients,
            "results": [{"id": "%s:%s" % (MOD, item["id"]), "count": item["count"]}]}


def plating_recipe(metal, form):
    ingredients = [{"tag": part_tag(form, metal)}] * forms.PLATING_BATCH + [{"tag": "c:nuggets/zinc"}]
    return {"type": "%s:plating" % MOD, "processing_time": 100, "ingredients": ingredients,
            "results": [{"id": "%s:%s" % (MOD, forms.part_id(metal, form)), "count": forms.PLATING_BATCH,
                         "components": {PLATED: True}}]}


def keg_recipes(files):
    for keg in forms.keg_ids():
        form, metal = keg["form"], keg["metal"]
        part = "%s:%s" % (MOD, keg["part"])
        block = "%s:%s" % (MOD, keg["id"])
        tag = part_tag(form, metal)
        files[RECIPES / "crafting/bitsbobs/storage" / (keg["id"] + ".json")] = {
            "type": "minecraft:crafting_shapeless", "category": "building",
            "ingredients": [{"tag": tag}] * 9, "result": {"id": block, "count": 1}}
        files[RECIPES / "crafting/bitsbobs/storage" / (keg["id"] + "_unpack.json")] = {
            "type": "minecraft:crafting_shapeless", "category": "misc",
            "ingredients": [{"item": block}], "result": {"id": part, "count": 9}}


def catalog():
    entries = []
    for form in forms.FORMS:
        machine = forms.machine_of(form)
        n = forms.per_run(form)
        entries.append({
            "id": form["id"], "name": form["name"], "machine": machine["id"], "input": machine["input"],
            "per_run": n, "time": machine["time"], "baseline": form["baseline"],
            "ratio": round(n * form["baseline"] / 9, 3), "target": machine["target"],
            "stocks": [stock_tag(m, machine["input"]) for m in forms.METALS],
            "parts": ["%s:%s" % (MOD, forms.part_id(m, form)) for m in forms.METALS]})
    for soft in forms.SOFT:
        entries.append({"id": soft["id"], "name": soft["name"], "machine": "micro_moulder", "input": "polymer",
                        "per_run": soft["count"], "time": soft["time"], "stocks": [soft["input"]],
                        "parts": ["%s:%s" % (MOD, soft["id"])]})
    return {"entries": entries}


def wanted_files():
    files = {}
    all_ids = []
    for form in forms.FORMS:
        for metal in forms.METALS:
            pid = "%s:%s" % (MOD, forms.part_id(metal, form))
            all_ids.append(pid)
            machine = forms.machine_of(form)
            files[RECIPES / machine["type"] / (forms.part_id(metal, form) + ".json")] = recipe(metal, form)
            files[DATA / "c/tags/item" / form["tag"] / (metal["id"] + ".json")] = {"values": [pid]}
            if metal["gated"]:
                files[DATA / MOD / "tags/item/gated" / form["tag"] / (metal["id"] + ".json")] = {"values": [pid]}
        files[DATA / "c/tags/item" / (form["tag"] + ".json")] = {
            "values": ["#c:%s/%s" % (form["tag"], metal["id"]) for metal in forms.METALS]}
    for soft in forms.SOFT:
        pid = "%s:%s" % (MOD, soft["id"])
        all_ids.append(pid)
        files[RECIPES / "micro_moulding" / (soft["id"] + ".json")] = soft_recipe(soft)
        files[DATA / "c/tags/item" / (soft["tag"] + ".json")] = {"values": [pid]}
    for pack in forms.PACKS:
        files[RECIPES / "kitting" / (pack["id"] + ".json")] = pack_recipe(pack)
    for item in forms.RIVETED:
        files[RECIPES / "riveting" / (item["id"] + ".json")] = riveting_recipe(item)
    for form_id in forms.PLATING_FORMS:
        form = next(f for f in forms.FORMS if f["id"] == form_id)
        for mid in forms.PLATING_METALS:
            metal = forms.metal_by_id(mid)
            files[RECIPES / "plating" / (forms.part_id(metal, form) + ".json")] = plating_recipe(metal, form)
    keg_recipes(files)
    files[DATA / MOD / "tags/item/bits_bobs_parts.json"] = {"values": all_ids}
    files[DATA / MOD / "tags/item/bits_bobs_packs.json"] = {"values": ["%s:%s" % (MOD, p["id"]) for p in forms.PACKS]}
    files[ASSETS / "bitsbobs/catalog.json"] = catalog()
    return files


def check(files):
    errors = []
    part_ids = {"%s:%s" % (MOD, forms.part_id(m, f)) for m in forms.METALS for f in forms.FORMS}
    tags = {"c:%s/%s" % (f["tag"], m["id"]) for f in forms.FORMS for m in forms.METALS}
    tags |= {"%s:gated/%s/%s" % (MOD, f["tag"], m["id"]) for f in forms.FORMS for m in forms.METALS}
    tags |= {"c:" + f["tag"] for f in forms.FORMS}
    part_ids |= {"%s:%s" % (MOD, f["id"]) for f in forms.SOFT}
    tags |= {"c:" + f["tag"] for f in forms.SOFT}
    tags.add("%s:bits_bobs_parts" % MOD)
    for form in forms.FORMS:
        machine = forms.machine_of(form)
        n = forms.per_run(form)
        ratio = n * form["baseline"] / 9
        if ratio > machine["target"] + 1e-9 or ratio > CAP:
            errors.append("RATIO %s: %.3f above target %.2f (cap %.1f)" % (form["id"], ratio, machine["target"], CAP))
        if not 1 <= n <= 64:
            errors.append("BATCH %s: %d parts per run does not fit a stack" % (form["id"], n))
    for path, data in files.items():
        if "recipe" in path.parts and path.parent.name in ("micro_moulding", "kitting", "plating", "riveting"):
            kind = path.parent.name
            if len(data["results"]) != 1:
                errors.append("SHAPE %s" % path.name)
            if kind == "micro_moulding" and (len(data["ingredients"]) != 1 or data["results"][0]["count"] > 64):
                errors.append("SHAPE %s" % path.name)
            if kind in ("kitting", "riveting"):
                distinct = {json.dumps(i, sort_keys=True) for i in data["ingredients"]}
                if len(distinct) > 4 or len(data["ingredients"]) > 16:
                    errors.append("PACK %s: at most 4 different inputs and 16 items" % path.name)
            if kind == "plating":
                parts = [i for i in data["ingredients"] if i["tag"] != "c:nuggets/zinc"]
                if len(parts) != data["results"][0]["count"] or len(data["ingredients"]) != len(parts) + 1:
                    errors.append("PLATING %s: parts in must equal parts out, one zinc nugget" % path.name)
            for ing in data["ingredients"]:
                tag = ing.get("tag", "")
                if tag.startswith("c:") and any(tag.endswith("/" + m["id"]) and m["gated"] for m in forms.METALS):
                    errors.append("GATE %s uses %s" % (path.name, tag))
        elif "recipe" in path.parts and "crafting" not in path.parts:
            if len(data["ingredients"]) != 1 or len(data["results"]) != 1:
                errors.append("SHAPE %s" % path.name)
            tag = data["ingredients"][0]["tag"]
            if tag.startswith("c:") and any(tag.endswith("/" + m["id"]) and m["gated"] for m in forms.METALS):
                errors.append("GATE %s uses %s" % (path.name, tag))
        elif "recipe" in path.parts:
            for ing in data["ingredients"] if isinstance(data.get("ingredients"), list) else []:
                tag = ing.get("tag", "") if isinstance(ing, dict) else ""
                if tag.startswith("c:") and any(tag.endswith("/" + m["id"]) and m["gated"] for m in forms.METALS):
                    errors.append("GATE %s uses %s" % (path.name, tag))
    own_dirs = {m["type"] for m in forms.MACHINES}
    for path in sorted(RECIPES.rglob("*.json")):
        rel = path.relative_to(RECIPES)
        if rel.parts[0] in own_dirs or any(rel.as_posix().startswith(a + "/") for a in ALLOWED_CONSUMERS):
            continue
        text = path.read_text()
        hits = [t for t in part_ids | tags if '"%s"' % t in text or '"#%s"' % t in text]
        if hits:
            errors.append("LOOP/CONSUMER %s takes a Bits & Bobs part (%s): the forms are machine-only; list the dir in "
                          "ALLOWED_CONSUMERS only with a loop check" % (rel, hits[0]))
        if rel.parts[0] in ("ore", "refinery", "alloy", "gem") and any(pid in text for pid in part_ids):
            errors.append("ORE LINE %s" % rel)
    return errors


def main():
    files = wanted_files()
    for path, data in files.items():
        write_json(path, data)
    # stale files of our recipe dirs and tag dirs
    keep = set(files)
    for d in [m["type"] for m in forms.MACHINES]:
        for path in (RECIPES / d).glob("*.json"):
            if path not in keep:
                path.unlink()
    for form in forms.FORMS:
        for base in (DATA / "c/tags/item" / form["tag"], DATA / MOD / "tags/item/gated" / form["tag"]):
            if base.is_dir():
                for path in base.glob("*.json"):
                    if path not in keep:
                        path.unlink()
    storage = RECIPES / "crafting/bitsbobs/storage"
    if storage.is_dir():
        for path in storage.glob("*.json"):
            if path not in keep:
                path.unlink()
    errors = check(files)
    for e in errors:
        print(e)
    print("gen_smallparts: %d files, %d recipes, %d problem(s)" % (
        len(files), sum(1 for p in files if "recipe" in p.parts), len(errors)))
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())

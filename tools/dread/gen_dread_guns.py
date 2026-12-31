"""Dread guns, their rounds and attachments (TaCZ): recolours of default-pack bases with Frontline's writers.
Run after gen_frontline.py (they share the attachment tag files): python3 tools/dread/gen_dread_guns.py.
Java: dread/DreadGunEvents (the rounds wither). Skips when the TaCZ default pack is missing."""
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "tacz"))
import gen_frontline as F  # noqa: E402  (finds the default pack)
import gen_tacz_arsenal as A  # noqa: E402

M, PACK, DATA, ASSETS, write_json, jload = F.M, F.PACK, F.DATA, F.ASSETS, F.write_json, F.jload
TINT = (132, 72, 196)
DREAD = "%s:gated/%%s/dreadite" % M


def dreadite(form, count):
    return {"item": {"tag": DREAD % form}, "count": count}


def item(name, count):
    return {"item": {"item": name}, "count": count}


# id, name, base gun, damage x, armour pierced +, text, materials
GUNS = [
    ("dread_longrifle", "Dread Longrifle", "m700", 1.3, 0.15, "A Dreadite bolt-action rifle. Takes only Dread .30-06, which withers.",
     [dreadite("plates", 8), dreadite("gears", 2), dreadite("rods", 2), item("minecraft:diamond", 2),
      {"item": {"tag": "minecraft:planks"}, "count": 4}]),
    ("dread_scattergun", "Dread Scattergun", "m870", 1.25, 0.1, "A Dreadite pump shotgun. Takes only Dread 12 Gauge, which withers.",
     [dreadite("plates", 8), dreadite("rods", 2), dreadite("bushings", 2), item("minecraft:diamond", 1),
      {"item": {"tag": "minecraft:planks"}, "count": 4}]),
    ("dread_repeater", "Dread Repeater", "ump45", 1.2, 0.1, "A Dreadite submachine gun. Takes only Dread .45, which withers.",
     [dreadite("plates", 8), dreadite("gears", 2), dreadite("bushings", 2), item("minecraft:diamond", 1),
      {"item": {"tag": "minecraft:planks"}, "count": 2}]),
]
# id, name, base ammo, gun, materials, rounds per craft
AMMO = [
    ("dread_30_06", "Dread .30-06", "30_06", "dread_longrifle",
     [dreadite("nuggets", 2), item("minecraft:copper_ingot", 3), item("minecraft:gunpowder", 4)], 16),
    ("dread_12g", "Dread 12 Gauge", "12g", "dread_scattergun",
     [dreadite("nuggets", 2), item("minecraft:copper_ingot", 2), item("minecraft:gunpowder", 4)], 16),
    ("dread_45acp", "Dread .45 ACP", "45acp", "dread_repeater",
     [dreadite("nuggets", 2), item("minecraft:copper_ingot", 2), item("minecraft:gunpowder", 3)], 24),
]
# id, name, text, base, tags, materials
ATTACH = [
    ("dread_scope", "Dread Scope", "Long-range glass in a Dreadite tube.", "scope_standard_8x", ["scope_sniper", "scope_scope", "scope"],
     [dreadite("plates", 2), item("minecraft:amethyst_shard", 2), item("minecraft:spyglass", 1)]),
    ("dread_suppressor", "Dread Suppressor", "Swallows the crack of a shot.", "muzzle_silencer_phantom_s1", ["muzzle_silencer", "muzzle"],
     [dreadite("plates", 2), dreadite("rods", 1)]),
    ("dread_choke", "Dread Choke", "Tightens the spread of a shotgun.", "muzzle_choke_sg", ["muzzle_shotgun"],
     [dreadite("plates", 2), dreadite("bushings", 1)]),
]


def recipe(name, materials, result):
    write_json(DATA / "recipe" / "gunsmith" / f"{name}.json",
               {"type": "tacz:gun_smith_table_crafting", "materials": materials, "result": result})


def recolour_display(disp, keys, folder, out, strength):
    for key, kind in keys:
        rel = disp.get(key, "")
        src = PACK / "assets" / "tacz" / "textures" / (rel.split(":", 1)[-1] + ".png")
        if rel.startswith("tacz:") and src.exists():
            A.tint_image(src, ASSETS / "textures" / folder / kind / f"{out}.png", TINT, strength)
            disp[key] = f"{M}:{folder}/{kind}/{out}"


def guns(lang):
    for n, (gid, name, base, damage, pierce, desc, materials) in enumerate(GUNS):
        gtype = jload(PACK / "data" / "tacz" / "index" / "guns" / f"{base}.json")["type"]
        data = jload(PACK / "data" / "tacz" / "data" / "guns" / f"{base}_data.json")
        data["ammo"] = f"{M}:" + next(a[0] for a in AMMO if a[3] == gid)
        F.scale_bullet(data, damage, pierce)
        write_json(DATA / "data" / "guns" / f"{gid}_data.json", data)
        F.write_gun_index(gid, name, desc, gtype, 300 + n, lang)
        F.write_gun_assets(gid, base, TINT, 0.6)
        F.write_allow(gid, base)
        recipe(gid, materials, {"type": "gun", "group": gtype, "id": f"{M}:{gid}"})


def ammo(lang):
    for n, (aid, name, base, gun, materials, count) in enumerate(AMMO):
        index = jload(PACK / "data" / "tacz" / "index" / "ammo" / f"{base}.json")
        desc = "Rounds for the %s. What they hit withers for 4 seconds." % next(g[1] for g in GUNS if g[0] == gun)
        write_json(DATA / "index" / "ammo" / f"{aid}.json", {
            "name": f"{M}.ammo.{aid}.name", "display": f"{M}:{aid}_display", "stack_size": index.get("stack_size", 60),
            "tooltip": f"{M}.ammo.{aid}.desc", "sort": 200 + n})
        lang[f"{M}.ammo.{aid}.name"], lang[f"{M}.ammo.{aid}.desc"] = name, desc
        disp = jload(PACK / "assets" / "tacz" / "display" / "ammo" / f"{base}_display.json")
        recolour_display(disp, (("texture", "uv"), ("slot", "slot")), "ammo", aid, 0.6)
        write_json(ASSETS / "display" / "ammo" / f"{aid}_display.json", disp)
        group = {"12g": "shotgun_shells", "45acp": "pd_cartridges"}.get(base, "ifp_rifle_cartridges")
        recipe(aid, materials, {"type": "ammo", "group": group, "id": f"{M}:{aid}", "count": count})


def attachments(lang):
    added = {}
    for n, (aid, name, desc, base, tags, materials) in enumerate(ATTACH):
        kind = jload(PACK / "data" / "tacz" / "index" / "attachments" / f"{base}.json")["type"]
        write_json(DATA / "index" / "attachments" / f"{aid}.json", {
            "name": f"{M}.attachment.{aid}.name", "display": f"{M}:{aid}_display", "data": f"{M}:{aid}_data",
            "tooltip": f"{M}.attachment.{aid}.desc", "type": kind, "sort": 200 + n})
        lang[f"{M}.attachment.{aid}.name"], lang[f"{M}.attachment.{aid}.desc"] = name, desc
        write_json(DATA / "data" / "attachments" / f"{aid}_data.json",
                   jload(PACK / "data" / "tacz" / "data" / "attachments" / f"{base}_data.json"))
        disp = jload(PACK / "assets" / "tacz" / "display" / "attachments" / f"{base}_display.json")
        recolour_display(disp, (("texture", "uv"), ("slot", "slot")), "attachment", aid, 0.55)
        write_json(ASSETS / "display" / "attachments" / f"{aid}_display.json", disp)
        recipe(aid, materials, {"type": "attachment", "group": kind, "id": f"{M}:{aid}"})
        for tag in tags:
            added.setdefault(tag, []).append(f"{M}:{aid}")
    for tag, ids in added.items():
        base_tag = jload(PACK / "data" / "tacz" / "tacz_tags" / "attachments" / f"{tag}.json")
        out = F.RES / "data" / "tacz" / "tacz_tags" / "attachments" / f"{tag}.json"
        kept = json.loads(out.read_text()) if out.exists() else []
        write_json(out, list(dict.fromkeys(list(base_tag) + kept + ids)))


def main():
    if not PACK.exists():
        print(f"Skipping Dread guns: {PACK} not found.")
        return
    lang = json.loads(F.LANG_PATH.read_text())
    guns(lang)
    ammo(lang)
    attachments(lang)
    F.LANG_PATH.write_text(json.dumps(lang, indent=2) + "\n")
    print(f"Dread: {len(GUNS)} guns, {len(AMMO)} rounds, {len(ATTACH)} attachments")


if __name__ == "__main__":
    main()

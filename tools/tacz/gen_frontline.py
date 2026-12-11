#!/usr/bin/env python3
"""Generate the TaCZ Frontline update: 45 guns (+15 finishes), 3 special ammos, 12 attachments, 8 melee, 7 throwables,
Compressed Mechanical Gunsmith recipe, advancements and lang.

Run: python3 tools/tacz/gen_frontline.py   (after gen_tacz_arsenal.py and gen_armory.py; a rerun leaves git status clean)
Skips quietly when the TaCZ default pack is missing.
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gen_tacz_arsenal as A  # noqa: E402
from gen_tacz_arsenal import ASSETS, DATA, RES, write_json  # noqa: E402
import frontline_data as D  # noqa: E402
from frontline_data import M, plate, rod, bush, gear, wire, it  # noqa: E402

if not A.TACZ_PACK.exists():
    A.TACZ_PACK = Path(__file__).resolve().parents[4] / "run" / "tacz" / "tacz_default_gun"
PACK = A.TACZ_PACK
A.PALETTES.update(D.EXTRA_PALETTES)
PAL = A.PALETTES
ROOT_JAVA = Path(__file__).resolve().parents[2] / "src/main/java/com/more_recipes/even_more_recipes/tacz/frontline"
LANG_PATH = ASSETS / "lang" / "en_us.json"
GATED = DATA / "tags" / "item" / "gated"


def jload(path: Path):
    return json.loads(A.strip_json_comments(path.read_text(encoding="utf-8-sig")))


def check_tag(t: dict) -> None:
    if "tag" in t and t["tag"].startswith(f"{M}:gated/"):
        p = GATED / (t["tag"].split("gated/", 1)[1] + ".json")
        assert p.exists(), f"missing gated tag {t['tag']}"


# ---------------------------------------------------------------- guns
def gun_materials(tier: int, cls: str, ov: dict) -> list:
    n = D.CLASS_PLATES[cls]
    longg = cls in D.LONG_CLASSES
    mats: list = []
    if tier == 0:
        mats = [(it("andesite_mechanism"), 1), (plate("wrought_iron"), n), (rod("wrought_iron"), 2), (it("create:brass_sheet"), 2)]
        if longg:
            mats.append(({"tag": "minecraft:planks"}, 4))
    elif tier == 1:
        mats = [(it("stamped_bronze_receiver"), 1), (it("clockwork_trigger_assembly"), 1), (plate("bronze"), n),
                (bush("bronze"), 2), (rod("wrought_iron"), 2)]
        if longg:
            mats.append(({"tag": "minecraft:planks"}, 4))
    elif tier == 2:
        mats = [(it("machined_steel_receiver"), 1), (it("thermal_mechanism"), 1), (it("trigger_group"), 1), (plate("steel"), n)]
        mats += [(it(p), 1) for p in D.T2_PARTS[cls]]
    elif tier == 3:
        mats = [(it("heavy_receiver" if cls == "mg" else "machined_steel_receiver"), 1), (it("rifled_tool_steel_barrel"), 1),
                (it("thermal_mechanism"), 1), (it("trigger_group"), 1)]
        if ov.get("cast"):
            mats += [(plate("cast_iron"), n), (gear("cast_iron"), 2)]
        else:
            mats.append((plate("tool_steel"), n))
        if cls == "sniper":
            mats.append((it("scope_tube"), 1))
    else:
        mats = [(it("hardened_heavy_receiver"), 1), (it("thermal_mechanism"), 1), (it("trigger_group"), 1),
                (it("heavy_fluted_barrel"), 1), (plate("titanium_carbide"), n)]
        if cls in ("sniper", "dmr"):
            mats.append((it("precision_lens"), 1))
        fl = ov.get("flavour")
        if fl == "red_alloy":
            mats.append((wire("red_alloy"), 4))
        elif fl == "blazesteel":
            mats.append((it("thermal_core_assembly"), 1))
        elif fl == "gold":
            mats.append((it("minecraft:gold_ingot"), 4))
        if ov.get("minigun"):
            mats += [(plate("hardened_steel"), 4), (it("heavy_receiver"), 1)]
    for ing, _ in mats:
        check_tag(ing)
    return mats


def scale_bullet(gdata: dict, dmg_mult: float, armor_add: float = 0.0) -> None:
    b = gdata.get("bullet")
    if not b:
        return
    if isinstance(b.get("damage"), (int, float)):
        b["damage"] = round(b["damage"] * dmg_mult, 2)
    ex = b.get("extra_damage")
    if ex:
        for e in ex.get("damage_adjust", []):
            e["damage"] = round(e["damage"] * dmg_mult, 2)
        if armor_add:
            ex["armor_ignore"] = round(min(0.95, ex.get("armor_ignore", 0) + armor_add), 2)


def write_gun_assets(gid: str, base: str, tint, strength: float) -> dict:
    gdisp = jload(PACK / "assets" / "tacz" / "display" / "guns" / f"{base}_display.json")
    for kind, key, s in (("uv", "texture", strength), ("hud", "hud", strength - 0.1), ("slot", "slot", strength - 0.1)):
        src = PACK / "assets" / "tacz" / "textures" / "gun" / kind / f"{base}.png"
        if src.exists():
            A.tint_image(src, ASSETS / "textures" / "gun" / kind / f"{gid}.png", tint, s)
            gdisp[key] = f"{M}:gun/{kind}/{gid}"
    write_json(ASSETS / "display" / "guns" / f"{gid}_display.json", gdisp)
    return gdisp


def write_gun_index(gid: str, name: str, desc: str, gtype: str, sort: int, lang: dict) -> None:
    write_json(DATA / "index" / "guns" / f"{gid}.json", {
        "name": f"{M}.gun.{gid}.name", "display": f"{M}:{gid}_display", "data": f"{M}:{gid}_data",
        "tooltip": f"{M}.gun.{gid}.desc", "type": gtype, "item_type": "modern_kinetic", "sort": sort,
    })
    lang[f"{M}.gun.{gid}.name"] = name
    lang[f"{M}.gun.{gid}.desc"] = desc


def write_allow(gid: str, base: str) -> None:
    src = PACK / "data" / "tacz" / "tacz_tags" / "attachments" / "allow_attachments" / f"{base}.json"
    if src.exists():
        write_json(RES / "data" / M / "tacz_tags" / "attachments" / "allow_attachments" / f"{gid}.json", jload(src))


def gen_guns(lang: dict) -> dict:
    """Returns {gun id: (type, materials)} for the finish step."""
    out = {}
    for n, (gid, name, base, tier, pal, desc, ov) in enumerate(D.GUNS, start=1):
        idx = jload(PACK / "data" / "tacz" / "index" / "guns" / f"{base}.json")
        gtype = idx["type"]
        gdata = jload(PACK / "data" / "tacz" / "data" / "guns" / f"{base}_data.json")
        dm, rm, mm = D.TIERS[tier]["mult"]
        gdata["rpm"] = int(round(gdata["rpm"] * rm * ov.get("rpm_mult", 1.0)))
        if gdata.get("ammo_amount"):
            gdata["ammo_amount"] = max(1, int(round(gdata["ammo_amount"] * mm)))
        armor = 0.0
        if "ammo" in ov:
            ammo = next(a for a in D.AMMO if a[0] == ov["ammo"])
            dm *= ammo[4]
            armor = ammo[5]
            gdata["ammo"] = f"{M}:{ov['ammo']}"
            if ammo[6] and gdata.get("bullet") is not None:
                gdata["bullet"]["ignite"] = {"entity": True, "block": False}
        if "pierce" in ov and gdata.get("bullet") is not None:
            gdata["bullet"]["pierce"] = ov["pierce"]
        scale_bullet(gdata, dm, armor)
        write_json(DATA / "data" / "guns" / f"{gid}_data.json", gdata)
        write_gun_index(gid, name, desc + f" ({D.TIERS[tier]['name']} tier.)", gtype, 100 + n, lang)
        write_gun_assets(gid, base, PAL[pal][0], 0.55)
        write_allow(gid, base)
        mats = gun_materials(tier, gtype, ov)
        write_json(DATA / "recipe" / "gunsmith" / f"{gid}.json", {
            "type": "tacz:gun_smith_table_crafting",
            "materials": [{"item": i, "count": c} for i, c in mats],
            "result": {"type": "gun", "group": gtype, "id": f"{M}:{gid}"},
        })
        out[gid] = (gtype, mats, base, gdata, desc)
    return out


def gen_finishes(lang: dict, guns: dict) -> int:
    count = 0
    for suffix, word, pal, dye, targets in D.FINISHES:
        for gid in targets:
            gtype, mats, base, gdata, desc = guns[gid]
            fid = f"{gid}_{suffix}"
            name = next(g[1] for g in D.GUNS if g[0] == gid)
            write_json(DATA / "data" / "guns" / f"{fid}_data.json", gdata)
            write_gun_index(fid, f"{name} ({word})", f"{desc} {word} finish.", gtype, 200 + count, lang)
            write_gun_assets(fid, base, PAL[pal][0], 0.7)
            write_allow(fid, base)
            write_json(DATA / "recipe" / "gunsmith" / f"{fid}.json", {
                "type": "tacz:gun_smith_table_crafting",
                "materials": [{"item": i, "count": c} for i, c in mats] + [{"item": {"item": dye}, "count": 2}],
                "result": {"type": "gun", "group": gtype, "id": f"{M}:{fid}"},
            })
            count += 1
    return count


# ---------------------------------------------------------------- ammo
AMMO_RECIPES = {
    "subsonic_9mm": ([{"item": {"item": f"{M}:pistol_cartridge_pack"}, "count": 2}, {"item": {"item": "minecraft:white_wool"}, "count": 1}],
                     "pd_cartridges", 50),
    "incendiary_12g": ([{"item": {"item": f"{M}:shotgun_shell_pack"}, "count": 6}, {"item": {"item": "minecraft:blaze_powder"}, "count": 2}],
                       "shotgun_shells", 18),
    "ap_556x45": ([{"item": {"item": f"{M}:rifle_cartridge_pack"}, "count": 3}, {"item": rod("tool_steel"), "count": 1}],
                  "ifp_rifle_cartridges", 45),
}
AMMO_TINT = {"subsonic_9mm": "steel", "incendiary_12g": "blazesteel", "ap_556x45": "tool_steel"}


def gen_ammo(lang: dict) -> None:
    for n, (aid, name, base, desc, *_rest) in enumerate(D.AMMO, start=1):
        idx = jload(PACK / "data" / "tacz" / "index" / "ammo" / f"{base}.json")
        write_json(DATA / "index" / "ammo" / f"{aid}.json", {
            "name": f"{M}.ammo.{aid}.name", "display": f"{M}:{aid}_display",
            "stack_size": idx.get("stack_size", 60), "tooltip": f"{M}.ammo.{aid}.desc", "sort": 100 + n,
        })
        lang[f"{M}.ammo.{aid}.name"] = name
        lang[f"{M}.ammo.{aid}.desc"] = desc
        disp = jload(PACK / "assets" / "tacz" / "display" / "ammo" / f"{base}_display.json")
        tint = PAL[AMMO_TINT[aid]][0]
        for key, kind in (("texture", "uv"), ("slot", "slot")):
            rel = disp.get(key, "")
            src = PACK / "assets" / "tacz" / "textures" / (rel.split(":", 1)[1] + ".png") if rel.startswith("tacz:") else None
            if src and src.exists():
                A.tint_image(src, ASSETS / "textures" / "ammo" / kind / f"{aid}.png", tint, 0.6)
                disp[key] = f"{M}:ammo/{kind}/{aid}"
        write_json(ASSETS / "display" / "ammo" / f"{aid}_display.json", disp)
        mats, group, cnt = AMMO_RECIPES[aid]
        for m in mats:
            check_tag(m["item"])
        write_json(DATA / "recipe" / "gunsmith" / f"{aid}.json", {
            "type": "tacz:gun_smith_table_crafting", "materials": mats,
            "result": {"type": "ammo", "group": group, "id": f"{M}:{aid}", "count": cnt},
        })


# ---------------------------------------------------------------- attachments
# id, name, desc, base, palette, tags, materials
ATTACH = [
    ("bronze_ring_sight", "Bronze Ring Sight", "Simple iron-sight replacement with a bronze ring.", "sight_t1", "bronze",
     ["scope_sight", "pistol_sight"], [(plate("bronze"), 1), (it("minecraft:glass_pane"), 1)]),
    ("steel_acog_scope", "Steel ACOG Scope", "Fixed 4x combat optic in a steel housing.", "scope_acog_ta31", "steel",
     ["scope_scope", "scope"], [(plate("steel"), 2), (it("optic_lens"), 1)]),
    ("tool_steel_dmr_scope", "Tool-Steel DMR Scope", "Variable-zoom optic for marksman rifles.", "scope_amg_10", "tool_steel",
     ["scope_sniper", "scope_scope", "scope"], [(plate("tool_steel"), 2), (it("precision_lens"), 1)]),
    ("titanium_long_range_scope", "Titanium Long-Range Scope", "High magnification optic for the longest shots.", "scope_standard_8x", "titanium",
     ["scope_sniper", "scope_scope", "scope"], [(plate("titanium_carbide"), 2), (it("precision_lens"), 1)]),
    ("blazesteel_flash_hider", "Blazesteel Flash Hider", "Muzzle brake that tames recoil and hides the flash.", "muzzle_brake_cyclone_d2", "blazesteel",
     ["muzzle_brake", "muzzle"], [(plate("blazesteel"), 1), (plate("steel"), 1)]),
    ("steel_compensator", "Steel Compensator", "Compensator that keeps the muzzle down.", "muzzle_compensator_trident", "steel",
     ["muzzle_compensator", "muzzle"], [(plate("steel"), 2), (bush("tool_steel"), 1)]),
    ("cast_iron_choke", "Cast Iron Choke", "Tight choke that narrows shotgun spread.", "muzzle_choke_sg", "cast_iron",
     ["muzzle_shotgun"], [(plate("cast_iron"), 2), (bush("bronze"), 1)]),
    ("bronze_vertical_grip", "Bronze Vertical Grip", "Vertical foregrip that steadies the gun.", "grip_vertical_ranger", "bronze",
     ["grip_vertical", "grip"], [(plate("bronze"), 2), (bush("bronze"), 1)]),
    ("steel_angled_grip", "Steel Angled Grip", "Angled foregrip for quick aiming.", "grip_magpul_afg_2", "steel",
     ["grip_afg", "grip"], [(plate("steel"), 2), (rod("steel"), 1)]),
    ("tool_steel_drum_mag", "Tool-Steel Drum Magazine", "Largest rifle magazine, with tool-steel springs.", "extended_mag_3", "tool_steel",
     ["extended_mag"], [(plate("tool_steel"), 2), ({"tag": f"{M}:gated/springs/spring_steel"}, 2)]),
    ("hardened_sniper_mag", "Hardened Sniper Magazine", "Extended magazine for bolt and marksman rifles.", "sniper_extended_mag_2", "hardened_steel",
     ["sniper_extended_mag"], [(plate("hardened_steel"), 2), (rod("tool_steel"), 1)]),
    ("red_alloy_heavy_stock", "Red-Alloy Heavy Stock", "Heavy stock with a recoil-damping red alloy core.", "stock_heavy_ctr", "red_alloy",
     ["stock"], [(plate("red_alloy"), 1), (plate("steel"), 2), (wire("red_alloy"), 1)]),
]


def gen_attachments(lang: dict) -> None:
    tag_add: dict[str, list[str]] = {}
    for n, (aid, name, desc, base, pal, tags, mats) in enumerate(ATTACH, start=1):
        idx = jload(PACK / "data" / "tacz" / "index" / "attachments" / f"{base}.json")
        write_json(DATA / "index" / "attachments" / f"{aid}.json", {
            "name": f"{M}.attachment.{aid}.name", "display": f"{M}:{aid}_display", "data": f"{M}:{aid}_data",
            "tooltip": f"{M}.attachment.{aid}.desc", "type": idx["type"], "sort": 100 + n,
        })
        lang[f"{M}.attachment.{aid}.name"] = name
        lang[f"{M}.attachment.{aid}.desc"] = desc
        write_json(DATA / "data" / "attachments" / f"{aid}_data.json",
                   jload(PACK / "data" / "tacz" / "data" / "attachments" / f"{base}_data.json"))
        disp = jload(PACK / "assets" / "tacz" / "display" / "attachments" / f"{base}_display.json")
        for key, kind, s in (("texture", "uv", 0.55), ("slot", "slot", 0.45)):
            rel = disp.get(key, "")
            if rel.startswith("tacz:"):
                src = PACK / "assets" / "tacz" / "textures" / (rel.split(":", 1)[1] + ".png")
                if src.exists():
                    A.tint_image(src, ASSETS / "textures" / "attachment" / kind / f"{aid}.png", PAL[pal][0], s)
                    disp[key] = f"{M}:attachment/{kind}/{aid}"
        write_json(ASSETS / "display" / "attachments" / f"{aid}_display.json", disp)
        for i, _ in mats:
            check_tag(i)
        write_json(DATA / "recipe" / "gunsmith" / f"{aid}.json", {
            "type": "tacz:gun_smith_table_crafting",
            "materials": [{"item": i, "count": c} for i, c in mats],
            "result": {"type": "attachment", "group": idx["type"], "id": f"{M}:{aid}"},
        })
        for t in tags:
            assert (PACK / "data" / "tacz" / "tacz_tags" / "attachments" / f"{t}.json").exists(), t
            tag_add.setdefault(t, []).append(f"{M}:{aid}")
    for tname, ids in tag_add.items():
        base_tag = jload(PACK / "data" / "tacz" / "tacz_tags" / "attachments" / f"{tname}.json")
        out = RES / "data" / "tacz" / "tacz_tags" / "attachments" / f"{tname}.json"
        kept = json.loads(out.read_text()) if out.exists() else []
        write_json(out, list(dict.fromkeys(list(base_tag) + kept + ids)))


# ---------------------------------------------------------------- melee + throwables
def px(d, pts, c):
    for p in pts:
        d.point(p, fill=c)


def draw_weapon(dst: Path, shape: str, main: str, hilt: str, accent: str) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    m, md, mh = PAL[main]
    h, hd, hh = PAL[hilt]
    a, ad, ah = PAL[accent]
    diag = [(3 + i, 13 - i) for i in range(10)]
    if shape in ("blade", "rapier", "lance"):
        start = 5 if shape != "rapier" else 6
        for i, (x, y) in enumerate(diag):
            if i >= start:
                d.point((x, y), fill=m)
                d.point((x + 1, y), fill=mh)
                if shape == "lance" and i > 7:
                    d.point((x - 1, y), fill=md)
            else:
                d.point((x, y), fill=h)
        px(d, [(4, 8), (5, 9), (6, 10), (7, 11), (3, 9), (8, 12)] if shape != "rapier" else [(4, 9), (5, 10), (6, 11)], a)
        d.point((2, 14), fill=hh)
        if shape == "lance":
            px(d, [(13, 3), (14, 2), (14, 3), (13, 2)], ah)
    elif shape in ("axe", "halberd", "sledge"):
        for x, y in diag[:9]:
            d.point((x, y), fill=h)
            d.point((x, y + 1), fill=hd)
        if shape == "sledge":
            d.rectangle([8, 2, 14, 6], fill=m, outline=md)
            d.line([9, 3, 13, 3], fill=mh)
        elif shape == "axe":
            d.polygon([(9, 3), (14, 4), (13, 9), (10, 7)], fill=m, outline=md)
            d.line([(10, 4), (13, 5)], fill=mh)
        else:
            d.polygon([(9, 2), (14, 1), (13, 6), (10, 5)], fill=m, outline=md)
            px(d, [(14, 0), (15, 0), (15, 1)], mh)
            d.line([(8, 6), (6, 10)], fill=a)
    elif shape == "baton":
        for i in range(8):
            d.point((4 + i, 11 - i), fill=h)
            d.point((5 + i, 11 - i), fill=hd)
        px(d, [(11, 4), (12, 3), (13, 2), (12, 4), (13, 3), (14, 2)], m)
        px(d, [(14, 1), (13, 1), (15, 2)], ah)
        px(d, [(10, 3), (14, 4)], mh)
    elif shape == "knuckles":
        d.rectangle([3, 6, 12, 10], fill=m, outline=md)
        for x in (4, 7, 10):
            d.rectangle([x, 4, x + 1, 6], fill=mh, outline=md)
        d.line([4, 11, 11, 11], fill=md)
    img.save(dst)


def draw_item(dst: Path, kind: str, a: str, b: str) -> None:
    dst.parent.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    am, ad, ah = PAL[a]
    bm, bd, bh = PAL[b]
    if kind == "molotov":
        d.rectangle([5, 7, 10, 14], fill=(110, 190, 120, 200), outline=(60, 110, 70, 255))
        d.rectangle([7, 4, 8, 6], fill=(110, 190, 120, 220), outline=(60, 110, 70, 255))
        d.rectangle([5, 10, 10, 13], fill=(214, 104, 34, 220))
        px(d, [(7, 3), (8, 2), (8, 1), (7, 2)], (255, 220, 90, 255))
        px(d, [(8, 3)], (255, 150, 40, 255))
    elif kind == "flare":
        d.rectangle([6, 5, 9, 14], fill=am, outline=ad)
        d.line([7, 6, 7, 13], fill=ah)
        d.rectangle([6, 8, 9, 9], fill=bm)
        px(d, [(7, 4), (8, 4), (7, 3), (8, 2), (7, 1), (9, 2), (6, 2)], (255, 220, 90, 255))
        px(d, [(7, 2), (8, 3)], (255, 120, 40, 255))
    elif kind == "caltrops":
        for cx, cy in ((5, 11), (11, 11), (8, 6)):
            d.line([cx, cy - 3, cx, cy + 2], fill=am)
            d.line([cx - 3, cy + 1, cx + 3, cy + 1], fill=ad)
            d.point((cx, cy - 3), fill=ah)
            d.point((cx - 3, cy + 1), fill=ah)
            d.point((cx + 3, cy + 1), fill=ah)
    img.save(dst)


MELEE = [
    # id, name, shape, main, hilt, accent, tooltip, pattern, key
    ("bronze_gladius", "Bronze Gladius", "blade", "bronze", "wood", "gold",
     "Short bronze sword. Deals bonus damage to targets wearing no armour.",
     [" B ", " B ", " R "], {"B": plate("bronze"), "R": rod("wrought_iron")}),
    ("brass_knuckles", "Brass Knuckles", "knuckles", "brass", "wood", "brass",
     "Fast punches that leave the target nauseous and knock them back a little.",
     ["B B", "BBB"], {"B": it("create:brass_sheet")}),
    ("wrought_iron_tomahawk", "Wrought Iron Tomahawk", "axe", "wrought_iron", "wood", "wrought_iron",
     "A hand axe whose rusty edge poisons the wound.",
     ["PP ", "PR ", " R "], {"P": plate("wrought_iron"), "R": rod("wrought_iron")}),
    ("cast_iron_sledge", "Cast Iron Sledge", "sledge", "cast_iron", "wood", "cast_iron",
     "Slow, brutal hammer. A hit slams the ground, slowing and hurting everything next to the target.",
     ["CTC", "CRC", " R "], {"C": plate("cast_iron"), "R": rod("steel"), "T": it("thermal_mechanism")}),
    ("tool_steel_halberd", "Tool-Steel Halberd", "halberd", "tool_steel", "wood", "steel",
     "Long reach polearm. Each hit sweeps nearby enemies too.",
     ["TTM", " R ", " R "], {"T": plate("tool_steel"), "R": rod("tool_steel"), "M": it("thermal_mechanism")}),
    ("red_alloy_shock_baton", "Red-Alloy Shock Baton", "baton", "red_alloy", "steel", "gold",
     "Discharges on hit, leaving the target slowed and fatigued.",
     ["WWM", " R ", " R "], {"W": wire("red_alloy"), "R": rod("steel"), "M": it("thermal_mechanism")}),
    ("blazesteel_thermal_lance", "Blazesteel Thermal Lance", "lance", "blazesteel", "steel", "gold",
     "Ignites the target and everything within two blocks of it.",
     ["BTB", " R ", " R "], {"B": plate("blazesteel"), "T": it("thermal_core_assembly"), "R": rod("blazesteel")}),
    ("titanium_rapier", "Titanium Rapier", "rapier", "titanium_carbide", "steel", "gold",
     "Fast and precise: a follow-up hit while you are being hit deals bonus damage, and sometimes more.",
     ["  T", " T ", "MR "], {"T": plate("titanium_carbide"), "R": rod("titanium_carbide"), "M": it("thermal_mechanism")}),
]

THROWABLES = [
    # id, name, tooltip, recipe type, pattern/ingredients, key, count
    ("molotov_cocktail", "Molotov Cocktail", "Shatters on impact and leaves a pool of fire.", "shapeless",
     [it("minecraft:glass_bottle"), it("minecraft:string"), it("minecraft:blaze_powder")], None, 2),
    ("pipe_bomb", "Pipe Bomb", "Crude blast charge: damages everything near it and sets off TNT.", "shaped",
     ["PGP", "PGP", " S "], {"P": plate("wrought_iron"), "G": it("smokeless_powder"), "S": it("minecraft:string")}, 2),
    ("frost_grenade", "Frost Grenade", "Bursts into a freezing cloud that slows and chills.", "shaped",
     [" P ", "BSB", " P "], {"P": plate("steel"), "B": it("minecraft:blue_ice"), "S": it("minecraft:snowball")}, 2),
    ("acid_grenade", "Acid Grenade", "Releases a corrosive cloud that poisons, weakens and withers.", "shaped",
     [" P ", "ESE", " B "], {"P": plate("steel"), "E": it("minecraft:spider_eye"), "S": it("minecraft:slime_ball"), "B": it("minecraft:glass_bottle")}, 2),
    ("flare_grenade", "Flare Grenade", "Lights up everything within nine blocks and makes it glow.", "shapeless",
     [it("smokeless_powder"), it("minecraft:red_dye"), it("minecraft:paper"), it("minecraft:glowstone_dust")], None, 4),
    ("throwing_knife", "Throwing Knife", "Thrown fast and flat. Deals 7 damage and does not bounce. Short cooldown.", "shaped",
     ["P", "R"], {"P": plate("bronze"), "R": rod("wrought_iron")}, 4),
    ("caltrop_pouch", "Caltrop Pouch", "Scatters spikes that slow and weaken anything that walks over them.", "shaped",
     ["NNN", "NLN"], {"N": {"tag": f"{M}:gated/nuggets/wrought_iron"}, "L": it("minecraft:leather")}, 2),
]
THROW_ICON = {
    "molotov_cocktail": ("molotov", "wrought_iron", "wrought_iron"),
    "pipe_bomb": ("grenade", "wrought_iron", "brass"),
    "frost_grenade": ("grenade", "titanium_carbide", "steel"),
    "acid_grenade": ("grenade", "slime", "steel"),
    "flare_grenade": ("flare", "red_alloy", "gold"),
    "throwing_knife": ("knife", "steel", "wood"),
    "caltrop_pouch": ("caltrops", "steel", "steel"),
}


def gen_items(lang: dict) -> None:
    for iid, name, shape, main, hilt, acc, tip, pat, key in MELEE:
        draw_weapon(ASSETS / "textures" / "item" / f"{iid}.png", shape, main, hilt, acc)
        write_json(ASSETS / "models" / "item" / f"{iid}.json",
                   {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{M}:item/{iid}"}})
        lang[f"item.{M}.{iid}"] = name
        lang[f"tooltip.{M}.{iid}"] = tip
        lang[f"item.{M}.{iid}.tooltip.summary"] = tip
        for v in key.values():
            check_tag(v)
        write_json(DATA / "recipe" / "crafting" / f"{iid}.json", {
            "type": "minecraft:crafting_shaped", "pattern": pat, "key": key, "result": {"id": f"{M}:{iid}", "count": 1}})
    for iid, name, tip, rtype, pat, key, count in THROWABLES:
        kind, a, b = THROW_ICON[iid]
        dst = ASSETS / "textures" / "item" / f"{iid}.png"
        if kind == "grenade":
            A.draw_grenade_icon(dst, a, b)
        elif kind == "knife":
            A.draw_knife_icon(dst, a, b, "steel")
        else:
            draw_item(dst, kind, a, b)
        write_json(ASSETS / "models" / "item" / f"{iid}.json",
                   {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:item/{iid}"}})
        lang[f"item.{M}.{iid}"] = name
        lang[f"tooltip.{M}.{iid}"] = tip
        lang[f"item.{M}.{iid}.tooltip.summary"] = tip
        if rtype == "shapeless":
            write_json(DATA / "recipe" / "crafting" / f"{iid}.json", {
                "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": pat,
                "result": {"id": f"{M}:{iid}", "count": count}})
        else:
            for v in key.values():
                check_tag(v)
            write_json(DATA / "recipe" / "crafting" / f"{iid}.json", {
                "type": "minecraft:crafting_shaped", "pattern": pat, "key": key, "result": {"id": f"{M}:{iid}", "count": count}})


def gen_compressed_gunsmith(lang: dict) -> None:
    write_json(DATA / "recipe" / "crafting" / "compressed_mechanical_gunsmith.json", {
        "type": "minecraft:crafting_shaped",
        "pattern": ["SMS", "GUG", "SSS"],
        "key": {"S": plate("steel"), "M": it("thermal_mechanism"), "G": it("create:precision_mechanism"),
                "U": it("mechanical_gunsmith")},
        "result": {"id": f"{M}:compressed_mechanical_gunsmith", "count": 1},
    })
    lang[f"block.{M}.compressed_mechanical_gunsmith"] = "Compressed Mechanical Gunsmith"
    lang[f"block.{M}.compressed_mechanical_gunsmith.tooltip.summary"] = (
        "Runs _Gun Smith Table_ recipes at _twice_ the speed of a Mechanical Gunsmith and buffers _four_ crafts. Needs _four times_ the stress.")


# ---------------------------------------------------------------- advancements + lang
def gen_advancements(lang: dict) -> None:
    base = DATA / "advancement" / "tacz_frontline"

    def adv(name, parent, icon, title, desc, frame, items=None, all_of=None, background=None):
        crit = {}
        if all_of:
            for i in all_of:
                crit[f"has_{i}"] = {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": [f"{M}:{i}"]}]}}
        else:
            crit["has"] = {"trigger": "minecraft:inventory_changed",
                           "conditions": {"items": [{"items": [f"{M}:{i}" for i in items]}]}}
        disp = {"icon": {"id": f"{M}:{icon}"},
                "title": {"translate": f"advancements.{M}.tacz_frontline.{name}.title"},
                "description": {"translate": f"advancements.{M}.tacz_frontline.{name}.description"},
                "frame": frame, "show_toast": True, "announce_to_chat": True}
        if background:
            disp["background"] = background
        obj = {"display": disp, "criteria": crit}
        if parent:
            obj["parent"] = f"{M}:tacz_frontline/{parent}"
        write_json(base / f"{name}.json", obj)
        lang[f"advancements.{M}.tacz_frontline.{name}.title"] = title
        lang[f"advancements.{M}.tacz_frontline.{name}.description"] = desc

    melee = [m[0] for m in MELEE]
    thr = [t[0] for t in THROWABLES]
    adv("root", None, "compressed_mechanical_gunsmith", "Frontline",
        "Craft a Compressed Mechanical Gunsmith.", "task", items=["compressed_mechanical_gunsmith"],
        background="minecraft:textures/block/smooth_stone.png")
    tiers = [
        ("tier_andesite", "andesite_mechanism", "Cottage Armoury", "Obtain an Andesite Mechanism: Tier 0 guns need no Bronze or Steel."),
        ("tier_bronze", "stamped_bronze_receiver", "Bronze Line", "Obtain a Stamped Bronze Receiver for Tier 1 guns."),
        ("tier_steel", "machined_steel_receiver", "Steel Line", "Obtain a Machined Steel Receiver for Tier 2 guns."),
        ("tier_tool_steel", "rifled_tool_steel_barrel", "Tool-Steel Line", "Obtain a Rifled Tool-Steel Barrel for Tier 3 guns."),
        ("tier_masterwork", "hardened_heavy_receiver", "Masterwork Line", "Obtain a Hardened Heavy Receiver for Tier 4 guns."),
    ]
    prev = "root"
    for name, icon, title, desc in tiers:
        adv(name, prev, icon, title, desc, "goal" if name == "tier_masterwork" else "task", items=[icon])
        prev = name
    adv("melee", "root", "titanium_rapier", "Cold Steel", "Obtain any Frontline melee weapon.", "task", items=melee)
    adv("throwables", "root", "molotov_cocktail", "Improvised Ordnance", "Obtain any Frontline throwable.", "task", items=thr)
    adv("collector", "root", "blazesteel_thermal_lance", "Full Kit",
        "Obtain every Frontline melee weapon and throwable.", "challenge", all_of=melee + thr)


def gen_info(lang: dict, nfin: int) -> None:
    k = f"{M}.info.tacz_frontline."
    n_guns = len(D.GUNS)
    lang[k + "compressed_gunsmith"] = (
        "The Compressed Mechanical Gunsmith works like the Mechanical Gunsmith but at twice the speed, buffers four crafts and "
        "needs four times the stress. Craft it from a Mechanical Gunsmith, a Thermal Mechanism and Steel plates.")
    lang[k + "guns"] = (
        f"TaCZ Frontline adds {n_guns} guns in five tiers, each built at a Gun Smith Table or Mechanical Gunsmith. "
        "Tier 0 (7 guns): Andesite Mechanism, wrought iron and brass: no Bronze, Steel or Thermal Mechanism. "
        "Tier 1 (10): stamped bronze receivers. Tier 2 (12): Armory parts and a Thermal Mechanism. "
        "Tier 3 (9): tool-steel barrels, three of them cast iron. Tier 4 (7): hardened receivers, titanium carbide and flavour metals. "
        "Damage, fire rate and magazine size scale with the tier: x1.0/0.9/0.9 at Tier 0 up to x1.2/1.05/1.3 at Tier 4.")
    lang[k + "finishes"] = (
        f"{nfin} finish variants (Cerakote, Desert, Arctic) of Steel and Tool-Steel guns. They have the stats of the base gun; "
        "the recipe is the base gun's materials plus two dye.")
    lang[k + "ammo"] = (
        "Three special ammo types, each tied to one gun: Subsonic 9mm (Steel Compact Pistol, 10 percent less damage), "
        "Incendiary 12g (Steel Tactical Shotgun, ignites targets) and AP 5.56x45 (Tool-Steel Bullpup, 20 percent more armour piercing, pierces two targets).")
    lang[k + "melee"] = (
        "Eight tiered melee weapons: Bronze Gladius, Brass Knuckles, Wrought Iron Tomahawk, Cast Iron Sledge, Tool-Steel Halberd, "
        "Red-Alloy Shock Baton, Blazesteel Thermal Lance and Titanium Rapier. Each has its own on-hit perk.")
    lang[k + "throwables"] = (
        "Seven throwables: Molotov Cocktail, Pipe Bomb, Frost Grenade, Acid Grenade, Flare Grenade, Throwing Knife and Caltrop Pouch. "
        "The Throwing Knife and Molotov act on impact; the rest use fuses.")


def verify_java() -> None:
    import re
    java = (ROOT_JAVA / "Frontline.java").read_text()
    guns = [g[0] for g in D.GUNS] + [f"{g}_{f[0]}" for f in D.FINISHES for g in f[4]]
    for name, expect in (("GUN_IDS", guns), ("ATTACHMENT_IDS", [a[0] for a in ATTACH]), ("AMMO_IDS", [a[0] for a in D.AMMO])):
        declared = re.findall(r'"([a-z_0-9]+)"', java.split(name + " = List.of(")[1].split(");")[0])
        assert declared == expect, f"Frontline.{name} differs from gen_frontline.py: update the Java list"


def main() -> None:
    if not PACK.exists():
        print(f"Skipping TaCZ Frontline generation: {PACK} not found.")
        return
    verify_java()
    lang: dict = json.loads(LANG_PATH.read_text())
    guns = gen_guns(lang)
    nfin = gen_finishes(lang, guns)
    gen_ammo(lang)
    gen_attachments(lang)
    gen_items(lang)
    gen_compressed_gunsmith(lang)
    gen_advancements(lang)
    gen_info(lang, nfin)
    LANG_PATH.write_text(json.dumps(lang, indent=2) + "\n")
    print(f"Generated TaCZ Frontline: {len(D.GUNS)} guns, {nfin} finishes, {len(D.AMMO)} ammo, {len(ATTACH)} attachments, "
          f"{len(MELEE)} melee, {len(THROWABLES)} throwables.")


if __name__ == "__main__":
    main()

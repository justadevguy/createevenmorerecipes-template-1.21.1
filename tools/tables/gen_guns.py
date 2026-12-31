#!/usr/bin/env python3
"""Writes the guns, ammo and attachments of guns_table.py (format there). Needs TaCZ's default pack in run/tacz."""

import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE), str(HERE.parent), str(HERE.parent / "tacz")]
from guns_table import AMMO, ATTACHMENTS, GUNS  # noqa: E402
from tables_common import Owned, check_keys, g, write_text  # noqa: E402
import skins  # noqa: E402
import gen_frontline as F  # noqa: E402

A, M, PACK = F.A, g.MOD, F.PACK
PAL = F.PAL
PAL.update({"frost": ((150, 222, 244), (86, 150, 186), (222, 246, 255)), "shock": ((206, 60, 92), (130, 30, 66), (255, 140, 160))})
JAVA = g.JAVA / "tacz/guns/GeneratedGuns.java"


def mats(extra):
    return [({"tag": i[1:]} if i.startswith("#") else {"item": i}, n) for i, n in extra]


def smith(path, materials, result):
    for ing, _ in materials:
        F.check_tag(ing)
    g.write_json(path, {"type": "tacz:gun_smith_table_crafting",
                        "materials": [{"item": i, "count": n} for i, n in materials], "result": result})


def retexture(disp, kind, key, name, color, strength):
    """Recolours one texture a display names; returns the files written."""
    rel = disp.get(key, "")
    if not rel.startswith("tacz:"):
        return []
    src = PACK / "assets/tacz/textures" / (rel.split(":", 1)[1] + ".png")
    if not src.exists():
        return []
    out = g.ASSETS / ("textures/%s/%s.png" % (kind, name))
    A.tint_image(src, out, color, strength)
    disp[key] = "%s:%s/%s" % (M, kind, name)
    return [out]


def gun(owned, e, sort):
    check_keys(e, {"id", "name", "base", "tier", "color", "desc"},
               {"extra", "cast", "flavour", "damage", "rpm", "mag", "ammo", "pierce", "armor", "fire_mode", "charge",
                "freeze", "arc", "effects", "info", "materials"})
    gid, base = e["id"], e["base"]
    owned.new(gid, e, "%s.gun.%s.name" % (M, gid))
    idx = F.jload(PACK / ("data/tacz/index/guns/%s.json" % base))
    data = F.jload(PACK / ("data/tacz/data/guns/%s_data.json" % base))
    dmg, rpm, mag = F.D.TIERS[e["tier"]]["mult"]
    data["rpm"] = max(20, round(data["rpm"] * rpm * e.get("rpm", 1.0)))
    size = mag * e.get("mag", 1.0)
    data["ammo_amount"] = max(1, round(data["ammo_amount"] * size))
    if data.get("extended_mag_ammo_amount"):
        data["extended_mag_ammo_amount"] = [max(1, round(n * size)) for n in data["extended_mag_ammo_amount"]]
    if "ammo" in e:
        data["ammo"] = "%s:%s" % (M, e["ammo"])
    if "pierce" in e:
        data["bullet"]["pierce"] = e["pierce"]
    F.scale_bullet(data, dmg * e.get("damage", 1.0), e.get("armor", 0.0))
    if "fire_mode" in e:
        data["fire_mode"] = e["fire_mode"]
    if "charge" in e:
        # "auto": builds while the trigger is held, fires when full
        data["charging"] = {mode: {"type": "auto", "increase_per_tick": round(1 / (20 * e["charge"]), 4),
                                   "decrease_per_tick": 0.1, "decrease_on_fire": 1.0, "max_charge": 1.0,
                                   "fire_threshold": 1.0, "charge_during_cooldown": False} for mode in data["fire_mode"]}
    data_file = g.DATA / ("data/guns/%s_data.json" % gid)
    g.write_json(data_file, data)
    lang = {}
    F.write_gun_index(gid, e["name"], "%s (%s tier.)" % (e["desc"], F.D.TIERS[e["tier"]]["name"]), idx["type"], 300 + sort, lang)
    disp = F.write_gun_assets(gid, base, skins.tint(e["color"], PAL), 0.6)
    textures = []
    for kind in ("uv", "hud", "slot"):
        path = g.ASSETS / ("textures/gun/%s/%s.png" % (kind, gid))
        if path.exists():
            textures.append(path)
    skins.overlay(textures, e["color"])
    F.write_allow(gid, base)
    allow = g.DATA / ("tacz_tags/attachments/allow_attachments/%s.json" % gid)
    if "materials" in e:  # its own recipe in place of the tier's
        materials = mats(e["materials"])
    else:
        materials = F.gun_materials(e["tier"], idx["type"], {k: e[k] for k in ("cast", "flavour") if k in e}) + mats(e.get("extra", []))
    recipe = g.RECIPES / ("gunsmith/%s.json" % gid)
    smith(recipe, materials, {"type": "gun", "group": idx["type"], "id": "%s:%s" % (M, gid)})
    if "info" in e:
        lang["%s.info.gun.%s" % (M, gid)] = e["info"]
    owned.file(data_file, g.DATA / ("index/guns/%s.json" % gid), g.ASSETS / ("display/guns/%s_display.json" % gid),
               recipe, *textures, *([allow] if allow.exists() else []))
    owned.lang(lang)


def ammo(owned, e, sort):
    check_keys(e, {"id", "name", "base", "color", "materials", "count", "desc"}, set())
    aid = e["id"]
    owned.new(aid, e, "%s.ammo.%s.name" % (M, aid))
    idx = F.jload(PACK / ("data/tacz/index/ammo/%s.json" % e["base"]))
    disp = F.jload(PACK / ("assets/tacz/display/ammo/%s_display.json" % e["base"]))
    colour = e["color"]
    textures = retexture(disp, "ammo/uv", "texture", aid, skins.tint(colour, PAL), 0.7) + retexture(disp, "ammo/slot", "slot", aid, skins.tint(colour, PAL), 0.7)
    skins.overlay(textures, colour)
    index = g.DATA / ("index/ammo/%s.json" % aid)
    g.write_json(index, {"name": "%s.ammo.%s.name" % (M, aid), "display": "%s:%s_display" % (M, aid),
                         "stack_size": idx.get("stack_size", 60), "tooltip": "%s.ammo.%s.desc" % (M, aid), "sort": 150 + sort})
    display = g.ASSETS / ("display/ammo/%s_display.json" % aid)
    g.write_json(display, disp)
    group = json.loads((g.RECIPES / ("gunsmith/%s.json" % e["base"])).read_text())["result"]["group"]
    recipe = g.RECIPES / ("gunsmith/%s.json" % aid)
    smith(recipe, mats(e["materials"]), {"type": "ammo", "group": group, "id": "%s:%s" % (M, aid), "count": e["count"]})
    owned.file(index, display, recipe, *textures)
    owned.lang({"%s.ammo.%s.name" % (M, aid): e["name"], "%s.ammo.%s.desc" % (M, aid): e["desc"]})


def attachment(owned, entry, sort, tags):
    aid, name, desc, base, color, groups, extra = entry
    owned.new(aid, entry, "%s.attachment.%s.name" % (M, aid))
    idx = F.jload(PACK / ("data/tacz/index/attachments/%s.json" % base))
    index = g.DATA / ("index/attachments/%s.json" % aid)
    g.write_json(index, {"name": "%s.attachment.%s.name" % (M, aid), "display": "%s:%s_display" % (M, aid),
                         "data": "%s:%s_data" % (M, aid), "tooltip": "%s.attachment.%s.desc" % (M, aid),
                         "type": idx["type"], "sort": 150 + sort})
    data = g.DATA / ("data/attachments/%s_data.json" % aid)
    g.write_json(data, F.jload(PACK / ("data/tacz/data/attachments/%s.json" % idx["data"].split(":", 1)[1])))
    disp = F.jload(PACK / ("assets/tacz/display/attachments/%s.json" % idx["display"].split(":", 1)[1]))
    textures = retexture(disp, "attachment/uv", "texture", aid, skins.tint(color, PAL), 0.55)
    textures += retexture(disp, "attachment/slot", "slot", aid, skins.tint(color, PAL), 0.45)
    skins.overlay(textures, color)
    display = g.ASSETS / ("display/attachments/%s_display.json" % aid)
    g.write_json(display, disp)
    recipes = []
    if extra:
        recipes.append(g.RECIPES / ("gunsmith/%s.json" % aid))
        smith(recipes[0], mats(extra), {"type": "attachment", "group": idx["type"], "id": "%s:%s" % (M, aid)})
    for tag in groups:
        assert (PACK / ("data/tacz/tacz_tags/attachments/%s.json" % tag)).exists(), tag
        tags.setdefault(tag, []).append("%s:%s" % (M, aid))
    if not groups:  # no tag of its own (lasers): the guns list it themselves
        tags.setdefault(None, []).append("%s:%s" % (M, aid))
    owned.file(index, data, display, *recipes, *textures)
    owned.lang({"%s.attachment.%s.name" % (M, aid): name, "%s.attachment.%s.desc" % (M, aid): desc})


def write_tags(tags):
    for tag, ids in tags.items():
        if tag is None:
            continue
        base = F.jload(PACK / ("data/tacz/tacz_tags/attachments/%s.json" % tag))
        out = g.DATA.parent / ("tacz/tacz_tags/attachments/%s.json" % tag)
        kept = json.loads(out.read_text()) if out.exists() else []
        g.write_json(out, list(dict.fromkeys(list(base) + kept + ids)))
    loose = tags.get(None, [])
    for e in GUNS:
        allow = g.DATA / ("tacz_tags/attachments/allow_attachments/%s.json" % e["id"])
        if loose and allow.exists():
            have = json.loads(allow.read_text())
            g.write_json(allow, list(dict.fromkeys(have + loose)))


def advancements(owned):
    owned.new("advancements", [e["id"] for e in GUNS], None)
    specials = [e for e in GUNS if "info" in e]

    def has(gid):
        return {"trigger": "minecraft:inventory_changed", "conditions": {"items": [
            {"items": ["tacz:modern_kinetic_gun"], "predicates": {"minecraft:custom_data": '{GunId:"%s:%s"}' % (M, gid)}}]}}

    rows = [("root", "%s:tacz_arsenal/root" % M, "clockwork_trigger_assembly", "New Arrivals", "Get one of the new guns",
             "task", [e["id"] for e in GUNS], False)]
    icons = {"capacitor_rifle": "precision_lens", "frost_needler": "cryosteel_ingot", "arc_caster": "red_alloy_wire",
             "rivet_driver": "rivet_gun"}
    titles = {"capacitor_rifle": ("Worth the Wait", "Get a Capacitor Rifle"), "frost_needler": ("Cold Open", "Get a Frost Needler"),
              "arc_caster": ("Joined the Circuit", "Get an Arc Caster"), "rivet_driver": ("Riveting", "Get a Rivet Driver")}
    for e in specials:
        rows.append((e["id"], "%s:new_guns/root" % M, icons[e["id"]], *titles[e["id"]], "task", [e["id"]], False))
    rows.append(("collector", "%s:new_guns/root" % M, "hardened_heavy_receiver", "The Whole Rack", "Get every one of the new guns",
                 "challenge", [e["id"] for e in GUNS], True))
    lang = {}
    for path, parent, icon, title, text, frame, ids, every in rows:
        key = "advancements.%s.new_guns.%s." % (M, path)
        dest = g.DATA / ("advancement/new_guns/%s.json" % path)
        g.write_json(dest, {"display": {"icon": {"id": "%s:%s" % (M, icon)}, "title": {"translate": key + "title"},
                                        "description": {"translate": key + "description"}, "frame": frame,
                                        "show_toast": True, "announce_to_chat": True, "hidden": False},
                            "parent": parent, "criteria": {i: has(i) for i in ids},
                            "requirements": [[i] for i in ids] if every else [ids]})
        lang[key + "title"], lang[key + "description"] = title, text
        owned.file(dest)
    lang["%s.info.gun.new_models" % M] = (
        "New guns on the ak12, m249, m9a4, QBZ, QR-24, Taurus 500, Timeless 50, Type 81 and URGI frames, one tier each from "
        "Bronze to Masterwork. Build them at a Gun Smith Table or Mechanical Gunsmith.")
    lang["%s.info.gun.attachments" % M] = (
        "Attachments for the new guns: Titanium Holo Sight, Cryosteel Dot Sight, Steel Quiet Tube, Red-Alloy Sight Laser, "
        "Bronze Saddle Grip and Hardened Pistol Magazine. They fit any gun that takes their kind. The Overseer's Optic and "
        "Gale Muzzle are found only in trial chambers.")
    owned.lang(lang)


def java():
    rows = ""
    for e in GUNS:
        if not any(k in e for k in ("freeze", "arc", "effects")):
            continue
        effects = ", ".join('new GeneratedRounds.Effect("%s", %d, %d)' % (i, round(s * 20), lv - 1) for i, s, lv in e.get("effects", []))
        arc = e.get("arc", (0, 0, 0))
        rows += '        Map.entry("%s", new GeneratedRounds.Round(1f, 0f, 0f, 0, 0, false, 1f, %d, %sf, %d, %d, List.of(%s))),\n' % (
            e["id"], e.get("freeze", 0), float(arc[0]), arc[1], arc[2], effects)
    ids = lambda items: ", ".join('"%s"' % i for i in items)
    write_text(JAVA, """package com.more_recipes.even_more_recipes.tacz.guns;

import com.more_recipes.even_more_recipes.tacz.specialammo.GeneratedRounds;

import java.util.List;
import java.util.Map;

/** Generated by tools/tables/gen_guns.py: never edit by hand, edit tools/tables/guns_table.py instead. */
public final class GeneratedGuns {
    /** Guns sharing one JEI page. */
    public static final List<String> PLAIN = List.of(%s);
    /** Guns with a JEI page of their own. */
    public static final List<String> SPECIAL = List.of(%s);
    public static final List<String> ATTACHMENTS = List.of(%s);
    /** What a hit of the gun does beyond its damage, by gun id. */
    public static final Map<String, GeneratedRounds.Round> ON_HIT = Map.ofEntries(
%s);

    private GeneratedGuns() {}
}
""" % (ids(e["id"] for e in GUNS if "info" not in e), ids(e["id"] for e in GUNS if "info" in e),
       ids(a[0] for a in ATTACHMENTS), rows.rstrip(",\n")))


def main():
    if not PACK.exists():
        print("Skipping guns: %s not found." % PACK)
        return
    owned = Owned(HERE / "generated_guns.json", __file__)
    for n, e in enumerate(AMMO):
        ammo(owned, e, n)
    for n, e in enumerate(GUNS):
        gun(owned, e, n)
    tags = {}
    for n, e in enumerate(ATTACHMENTS):
        attachment(owned, e, n, tags)
    write_tags(tags)
    advancements(owned)
    java()
    print("%d guns, %d ammo, %d attachments, %d removed" % (len(GUNS), len(AMMO), len(ATTACHMENTS), owned.finish()))


if __name__ == "__main__":
    main()

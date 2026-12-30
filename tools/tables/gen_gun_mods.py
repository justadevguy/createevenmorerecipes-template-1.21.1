#!/usr/bin/env python3
"""Writes the attachments of gun_mods_table.py (format there). Needs TaCZ's default pack in run/tacz."""

import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE), str(HERE.parent), str(HERE.parent / "tacz")]
import item_hooks  # noqa: E402
from gun_mods_table import MODS, PAGES  # noqa: E402
from guns_table import GUNS  # noqa: E402
from tables_common import Owned, check_keys, g, write_text  # noqa: E402
import skins  # noqa: E402
from gen_guns import F, M, PACK, PAL, mats, retexture, smith  # noqa: E402

JAVA = g.JAVA / "tacz/guns/GeneratedGunMods.java"
TAGS = "tacz/tacz_tags/attachments"


def attachment(owned, e, sort, tags):
    check_keys(e, {"id", "name", "desc", "base", "color", "page", "recipe", "tags", "data"}, {"melee", "effects", "gadget", "hit", "vision", "display", "hooks"})
    assert e.get("gadget") in (None, "rangefinder", "designator", "magnet", "brass"), aid
    aid, base = e["id"], e["base"]
    assert e["page"] in PAGES, e["page"]
    owned.new(aid, e, "%s.attachment.%s.name" % (M, aid))
    idx = F.jload(PACK / ("data/tacz/index/attachments/%s.json" % base))
    index = g.DATA / ("index/attachments/%s.json" % aid)
    g.write_json(index, {"name": "%s.attachment.%s.name" % (M, aid), "display": "%s:%s_display" % (M, aid),
                         "data": "%s:%s_data" % (M, aid), "tooltip": "%s.attachment.%s.desc" % (M, aid),
                         "type": idx["type"], "sort": 200 + sort})
    stats = F.jload(PACK / ("data/tacz/data/attachments/%s.json" % idx["data"].split(":", 1)[1]))
    for key, value in e["data"].items():
        if value is None:
            stats.pop(key, None)
        else:
            stats[key] = value
    if "melee" in e:
        stats["melee"] = dict(e["melee"])
        if "effects" in e:
            stats["melee"]["effects"] = [{"id": i, "time": s, "amplifier": lv - 1, "hide_particles": False}
                                         for i, s, lv in e["effects"]]
    data = g.DATA / ("data/attachments/%s_data.json" % aid)
    g.write_json(data, stats)
    disp = F.jload(PACK / ("assets/tacz/display/attachments/%s.json" % idx["display"].split(":", 1)[1]))
    textures = retexture(disp, "attachment/uv", "texture", aid, skins.tint(e["color"], PAL), 0.55)
    textures += retexture(disp, "attachment/slot", "slot", aid, skins.tint(e["color"], PAL), 0.45)
    skins.overlay(textures, e["color"])
    assert textures, "%s: %s has no texture to recolour" % (aid, base)
    disp.update(e.get("display", {}))
    if "vision" in e:
        disp["scope_lens"] = dict(disp["scope_lens"], vision_mode=e["vision"])
    display = g.ASSETS / ("display/attachments/%s_display.json" % aid)
    g.write_json(display, disp)
    recipes = []
    if e["recipe"]:
        recipes.append(g.RECIPES / ("gunsmith/%s.json" % aid))
        smith(recipes[0], mats(e["recipe"]), {"type": "attachment", "group": idx["type"], "id": "%s:%s" % (M, aid)})
    for tag in e["tags"] or (None,):
        tags.setdefault(tag, []).append("%s:%s" % (M, aid))
    owned.file(index, data, display, *recipes, *textures)
    owned.lang({"%s.attachment.%s.name" % (M, aid): e["name"], "%s.attachment.%s.desc" % (M, aid): e["desc"]})


def write_tags(tags, old_ids):
    """Union with the default pack's tag and what other generators wrote there; a removed line leaves it."""
    new_ids = {i for ids in tags.values() for i in ids}
    stale = {"%s:%s" % (M, i) for i in old_ids} - new_ids
    out_dir = g.DATA.parent / TAGS
    for tag in sorted(t for t in tags if t):
        src = PACK / ("data/tacz/tacz_tags/attachments/%s.json" % tag)
        assert src.exists(), "no TaCZ tag %s" % tag
        out = out_dir / (tag + ".json")
        kept = json.loads(out.read_text()) if out.exists() else []
        g.write_json(out, [i for i in dict.fromkeys(list(F.jload(src)) + kept + tags[tag]) if i not in stale])
    for gun in GUNS:  # attachments without a tag: our own guns list them
        allow = g.DATA / ("tacz_tags/attachments/allow_attachments/%s.json" % gun["id"])
        if tags.get(None) and allow.exists():
            have = json.loads(allow.read_text())
            g.write_json(allow, [i for i in dict.fromkeys(have + tags[None]) if i not in stale])


def hit_row(e):
    h = e["hit"]
    arc = h.get("arc", (0.0, 0, 0))
    effects = ", ".join('new GeneratedRounds.Effect("%s", %d, %d)' % (i, sec * 20, lv - 1) for i, sec, lv in h.get("effects", []))
    return ('        Map.entry("%s", new GeneratedRounds.Round(1f, 0f, 0f, 0, 0, false, 1f, %d, %sf, %d, %d, List.of(%s)))'
            % (e["id"], h.get("freeze", 0), arc[0], arc[1], arc[2], effects))


def casings():
    """Ammo id -> (cartridge class, rounds one casing makes), read from the Gun Smith Table recipes that use packs."""
    packs = {M + ":" + ("shotgun_shell_pack" if c == "shotgun" else c + "_cartridge_pack"): c.upper()
             for c in ("pistol", "rifle", "magnum", "shotgun")}
    out = {}
    for path in sorted((g.RECIPES / "gunsmith").rglob("*.json")):
        r = json.loads(path.read_text())
        if r["result"].get("type") != "ammo":
            continue
        for m in r["materials"]:
            item = m["item"].get("item")
            if item in packs:
                rounds = r["result"]["count"] // m["count"]
                ammo = r["result"]["id"]
                # the best yield of an ammo counts, so the catcher never gives more casings than were spent
                if rounds > out.get(ammo, ("", 0))[1]:
                    out[ammo] = (packs[item], rounds)
    return out


def java(owned):
    owned.new("pages", sorted(PAGES.items()), None)
    lang, rows = {}, []
    for page, text in PAGES.items():
        ids = [e["id"] for e in MODS if e["page"] == page]
        if not ids:
            continue
        lang["%s.info.gun.mods.%s" % (M, page)] = text
        rows.append('        Map.entry("%s", List.of(%s))' % (page, ", ".join('"%s"' % i for i in ids)))
    owned.lang(lang)
    gadgets = ",\n".join('        Map.entry("%s", "%s")' % (e["id"], e["gadget"]) for e in MODS if "gadget" in e)
    hits = ",\n".join(hit_row(e) for e in MODS if "hit" in e)
    spent = ",\n".join('        Map.entry("%s", new Casing("%s", %d))' % (a, c, n) for a, (c, n) in sorted(casings().items()))
    write_text(JAVA, """package com.more_recipes.even_more_recipes.tacz.guns;

import com.more_recipes.even_more_recipes.tacz.specialammo.GeneratedRounds;

import java.util.List;
import java.util.Map;

/** Generated by tools/tables/gen_gun_mods.py: never edit by hand, edit tools/tables/gun_mods_table.py instead. */
public final class GeneratedGunMods {
    /** JEI info page key and the attachments listed on it. */
    public static final Map<String, List<String>> PAGES = Map.ofEntries(
%s);
    /** Behaviour of a held gun's attachment, by attachment id. */
    public static final Map<String, String> GADGETS = Map.ofEntries(
%s);
    /** What a hit of a gun with this muzzle does beyond its damage. */
    public static final Map<String, GeneratedRounds.Round> ON_HIT = Map.ofEntries(
%s);
    /** The casing a round came from, by ammo id: cartridge class and how many rounds one casing makes. */
    public static final Map<String, Casing> CASINGS = Map.ofEntries(
%s);

    public record Casing(String type, int rounds) {}

    private GeneratedGunMods() {}
}
""" % (",\n".join(rows), gadgets, hits, spent))


def main():
    if not PACK.exists():
        print("Skipping gun attachments: %s not found." % PACK)
        return
    owned = Owned(HERE / "generated_gun_mods.json", __file__)
    tags = {}
    for n, e in enumerate(MODS):
        attachment(owned, e, n, tags)
    write_tags(tags, [k for k in owned.old if k != "pages"])
    java(owned)
    print("%d attachments, %d removed" % (len(MODS), owned.finish()))
    item_hooks.main()


if __name__ == "__main__":
    main()

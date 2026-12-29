#!/usr/bin/env python3
"""Writes the special rounds of special_ammo_table.py (format there)."""

import json
import re
import sys
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE), str(HERE.parent)]
from special_ammo_table import CALIBERS, LEGACY, OWN_CALIBERS, ROUNDS  # noqa: E402
from tables_common import Owned, check_keys, g, write_text  # noqa: E402

from PIL import Image, ImageDraw  # noqa: E402

JAVA = g.JAVA / "tacz/specialammo/GeneratedRounds.java"
M = g.MOD
PACK = "assets/tacz/custom/tacz_default_gun/"


def tacz_jar():
    found = sorted(Path.home().glob(".gradle/caches/modules-2/files-2.1/curse.maven/timeless-and-classics-zero-*/**/*.jar"))
    if not found:
        sys.exit("TaCZ jar not in the Gradle cache: build once first (python3 tools/build_quiet.py)")
    return zipfile.ZipFile(found[-1])


def jar_json(jar, path):
    return json.loads(re.sub(r"(?m)^\s*//.*$", "", jar.read(PACK + path).decode("utf-8-sig")))


def icon(jar, slot, color, dest, assets):
    space, path = slot.split(":", 1)
    with (jar.open(PACK + "assets/tacz/textures/%s.png" % path) if space == "tacz"
          else open(assets / ("textures/%s.png" % path), "rb")) as f:
        img = Image.open(f).convert("RGBA")
    w, h = img.size
    out = Image.new("RGBA", img.size)
    src, dst = img.load(), out.load()
    for y in range(h):
        for x in range(w):
            r, gr, b, a = src[x, y]
            light = (r * 3 + gr * 6 + b) / 2550
            dst[x, y] = tuple(min(255, int(c * 0.6 * light * 1.5 + o * 0.4)) for c, o in zip(color, (r, gr, b))) + (a,)
    d = ImageDraw.Draw(out)
    s = max(3, w // 4)
    d.rectangle((w - s, h - s, w - 1, h - 1), fill=color + (255,), outline=(20, 20, 20, 255))
    dest.parent.mkdir(parents=True, exist_ok=True)
    out.save(dest)


def main():
    jar = tacz_jar()
    names = json.loads(re.sub(r"(?m)^\s*//.*$", "", jar.read(PACK + "assets/tacz/lang/en_us.json").decode("utf-8-sig")))
    owned = Owned(HERE / "generated_special_ammo.json", __file__)
    data, assets = g.DATA, g.ASSETS
    made, rows, lang_all = {}, "", {}
    banes = ""
    for n, e in enumerate(ROUNDS):
        check_keys(e, {"id", "name", "color", "extra", "desc"},
                   {"damage", "unarmored", "armor", "pierce", "burn", "tracer", "knockback", "effects", "arc", "freeze", "only", "skip", "bane"})
        rid = e["id"]
        desc_key = "%s.ammo.round.%s.desc" % (M, rid)
        owned.new(rid, (e, CALIBERS), desc_key)
        lang = {desc_key: e["desc"], "%s.info.ammo.%s" % (M, rid): "%s rounds. %s Any gun can load them in its own caliber: "
                "carry them, pick the round with the switch-ammo key (N) and reload." % (e["name"], e["desc"])}
        made[rid] = []
        for c, cal in enumerate(CALIBERS):
            if cal not in e.get("only", CALIBERS) or cal in e.get("skip", []):
                continue
            aid = "%s_%s" % (rid, cal)
            if cal in OWN_CALIBERS:
                base = json.loads((data / ("index/ammo/%s.json" % cal)).read_text(encoding="utf-8"))
                disp = json.loads((assets / ("display/ammo/%s_display.json" % cal)).read_text(encoding="utf-8"))
            else:
                base = jar_json(jar, "data/tacz/index/ammo/%s.json" % cal)
                disp = jar_json(jar, "assets/tacz/display/ammo/%s_display.json" % cal)
            std = json.loads((g.RECIPES / ("gunsmith/%s.json" % cal)).read_text(encoding="utf-8"))
            index = data / ("index/ammo/%s.json" % aid)
            g.write_json(index, {"name": "%s.ammo.%s.name" % (M, aid), "display": "%s:%s_display" % (M, aid),
                                 "stack_size": base.get("stack_size", 60), "tooltip": desc_key, "sort": 200 + n * 40 + c})
            tex = assets / ("textures/ammo/slot/%s.png" % aid)
            icon(jar, disp["slot"], e["color"], tex, assets)
            disp["slot"] = "%s:ammo/slot/%s" % (M, aid)
            disp["tracer_color"] = "#%02X%02X%02X" % e["color"]
            display = assets / ("display/ammo/%s_display.json" % aid)
            g.write_json(display, disp)
            recipe = g.RECIPES / ("gunsmith/special/%s.json" % aid)
            extra = [{"item": {"tag": i[1:]} if i.startswith("#") else {"item": i}, "count": k} for i, k in e["extra"]]
            g.write_json(recipe, {"type": "tacz:gun_smith_table_crafting", "materials": std["materials"] + extra,
                                  "result": {"type": "ammo", "group": std["result"]["group"], "id": "%s:%s" % (M, aid),
                                             "count": std["result"]["count"]}})
            owned.file(index, tex, display, recipe)
            label = OWN_CALIBERS.get(cal) or re.sub("§.", "", names["tacz.ammo.%s.name" % cal]).replace(" AP Bullet", "").replace(" Bullet", "")
            lang["%s.ammo.%s.name" % (M, aid)] = "%s %s" % (label.strip(), e["name"])
            made[rid].append(aid)
        owned.lang(lang)
        effects = ", ".join('new GeneratedRounds.Effect("%s", %d, %d)' % (i, round(s * 20), lv - 1) for i, s, lv in e.get("effects", []))
        arc = e.get("arc", (0, 0, 0))
        rows += '        add("%s", new Round(%sf, %sf, %sf, %d, %d, %s, %sf, %d, %sf, %d, %d, List.of(%s)));\n' % (
            rid, float(e.get("damage", 1)), float(e.get("unarmored", 0)), float(e.get("armor", 0)), e.get("pierce", 0),
            e.get("burn", 0) * 20, str(bool(e.get("tracer"))).lower(), float(e.get("knockback", 1)), e.get("freeze", 0),
            float(arc[0]), arc[1], arc[2], effects)
        if "bane" in e:
            banes += '        BANE.put(ROUNDS.get("%s"), %sf);\n' % (rid, float(e["bane"]))

    # Advancements: firing order does not matter, holding the rounds does
    def has(aid):
        return {"trigger": "minecraft:inventory_changed", "conditions": {"items": [
            {"items": ["tacz:ammo"], "predicates": {"minecraft:custom_data": '{AmmoId:"%s:%s"}' % (M, aid)}}]}}

    owned.new("advancements", sorted(made), None)
    adv_lang = {}
    for path, parent, icon_item, title, text, frame, every in (
            ("first_round", "%s:tacz_arsenal/root" % M, "rifle_cartridge_pack", "Loaded for Bear",
             "Get your first special round", "task", False),
            ("every_round", "%s:special_ammo/first_round" % M, "magnum_cartridge_pack", "A Round for Every Problem",
             "Get one of every kind of special round", "challenge", True)):
        key = "advancements.%s.special_ammo.%s." % (M, path)
        criteria = {aid: has(aid) for ids in made.values() for aid in ids}
        need = [list(ids) for ids in made.values()] if every else [list(criteria)]
        dest = data / ("advancement/special_ammo/%s.json" % path)
        g.write_json(dest, {"display": {"icon": {"id": "%s:%s" % (M, icon_item)}, "title": {"translate": key + "title"},
                                        "description": {"translate": key + "description"}, "frame": frame,
                                        "show_toast": True, "announce_to_chat": True, "hidden": False},
                            "parent": parent, "criteria": criteria, "requirements": need})
        adv_lang[key + "title"], adv_lang[key + "description"] = title, text
        owned.file(dest)
    adv_lang.update({
        "key.categories.%s" % M: "Create: Even More Recipes!",
        "key.%s.switch_ammo" % M: "Switch Ammo Type",
        "%s.ammo.switched" % M: "Ammo: %s (reload to load it)",
        "%s.ammo.none" % M: "No other ammo of this caliber",
        "%s.ammo.loaded" % M: "Loaded: %s",
    })
    owned.lang(adv_lang)

    java = lambda items: ", ".join('"%s"' % i for i in items)
    write_text(JAVA, """package com.more_recipes.even_more_recipes.tacz.specialammo;

import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Generated by tools/tables/gen_special_ammo.py: never edit by hand, edit tools/tables/special_ammo_table.py instead. */
public final class GeneratedRounds {

    public record Effect(String id, int ticks, int amplifier) {}

    public record Round(float damage, float unarmored, float armor, int pierce, int burnTicks, boolean tracer,
        float knockback, int freeze, float arcDamage, int arcReach, int arcTargets, List<Effect> effects) {}

    public static final Set<String> CALIBERS = Set.of(%s);
    public static final Map<String, String> LEGACY = Map.of(%s);
    /** Calibers that are our own ammo ids; the others are TaCZ's. */
    public static final Set<String> OWN = Set.of(%s);
    /** By type id, in table order (the order the switch key steps through). */
    public static final Map<String, Round> ROUNDS = new LinkedHashMap<>();

    static {
%s    }

    private static void add(String id, Round round) {
        ROUNDS.put(id, round);
    }

    /** Damage multiplier on the Court, casters and vexes (the entity tag {@code hexbane}). */
    public static final Map<Round, Float> BANE = new IdentityHashMap<>();

    static {
%s    }

    private GeneratedRounds() {}
}
""" % (java(CALIBERS), java(x for pair in LEGACY.items() for x in pair), java(OWN_CALIBERS), rows.replace("GeneratedRounds.Effect", "Effect"), banes))
    print("%d round types, %d rounds, %d removed" % (len(ROUNDS), sum(map(len, made.values())), owned.finish()))


if __name__ == "__main__":
    main()

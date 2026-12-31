#!/usr/bin/env python3
"""Writes the armour sets of armor_sets_table.py (format there): lines of gear/GeneratedArmorSets."""

import re
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE), str(HERE.parent / "workshop")]
from armor_sets_table import ARMOR_SETS  # noqa: E402
from tables_common import (Owned, action_code, action_words, check_actions, check_keys, fill_marks, fluid_id, g, listed, names, one,  # noqa: E402
                           stops, title)
from workshop_common import minecraft_texture, recolour  # noqa: E402

JAVA = g.JAVA / "gear/GeneratedArmorSets.java"
TEX = "item/armor/"
PIECES = {"helmet": (["PPP", "P P"], ["PPP", "PCP"], "head"), "chestplate": (["P P", "PPP", "PPP"], ["PCP", "PPP", "PPP"], "chest"),
          "leggings": (["PPP", "P P", "P P"], ["PPP", "PCP", "P P"], "leg"), "boots": (["P P", "P P"], ["PCP", "P P"], "foot")}


def check(e):
    uid = e["id"]
    check_keys(e, {"id", "points", "durability", "look", "repair", "craft", "info"},
               {"tough", "knockback", "enchant", "resists", "blocks", "does", "name", "names", "hooks"})
    if len(e["points"]) != 4 or not all(0 <= p <= 12 for p in e["points"]):
        sys.exit("%s: points are four numbers: helmet, chestplate, leggings, boots" % uid)
    if set(e["craft"]) not in ({"P"}, {"P", "C"}):
        sys.exit('%s: craft is {"P": plates} or {"P": plates, "C": core}' % uid)
    for damage, share in e.get("resists", ()):
        if not 0 < share <= 1 or not re.fullmatch(r"#?[a-z0-9_.-]+:[a-z0-9_/.-]+", damage):
            sys.exit('%s: resists is [("#minecraft:is_fire", 0.6), ...], shares up to 1' % uid)
    return check_actions(uid, e.get("does", ()))


def spec(e, does):
    code = "ArmorSetSpec.of(%s, %d, \"%s\")" % (", ".join(map(str, e["points"])), e["durability"], fluid_id(e["repair"]))
    if "tough" in e or "knockback" in e:
        code += ".tough(%sf, %sf)" % (e.get("tough", 0), e.get("knockback", 0))
    if "enchant" in e:
        code += ".enchant(%d)" % e["enchant"]
    code += "".join('\n            .resists("%s", %sf)' % r for r in e.get("resists", ()))
    code += "".join('\n            .blocks("%s")' % b for b in e.get("blocks", ()))
    return '        ArmorSetKit.set("%s", %s);' % (e["id"], code + action_code(does))


def words(e, does, known):
    """[(when, what)] for the tooltip."""
    out = []
    if "resists" in e:
        def one_of(damage, share):
            return "%d%% less %s damage" % (round(share * 100), title(re.sub("^is_", "", damage.split(":")[-1])).lower())
        out.append(("Full set", listed([one_of(*r) for r in e["resists"]]) + "; each piece gives a quarter of it."))
    bonus = []
    if "blocks" in e:
        bonus.append("keeps off " + listed([known.get("effect.%s" % b.replace(":", "."), title(b.split(":")[-1])) for b in e["blocks"]]))
    if does:
        bonus.append("once a second " + action_words(does, known))
    if bonus:
        text = "; ".join(bonus) + "."
        out.append(("All four worn", text[0].upper() + text[1:]))
    return out


def main():
    owned, rows, known = Owned(HERE / "generated_armor_sets.json", __file__), [], names()
    for e in ARMOR_SETS:
        does = check(e)
        uid, name, ramp = e["id"], e.get("name", title(e["id"])), stops(e["look"])
        owned.new(uid, e, "item.%s.%s_helmet" % (g.MOD, uid))
        rows.append(spec(e, does))
        for layer in (1, 2):
            path = "models/armor/%s_layer_%d" % (uid, layer)
            g.save_texture(path, recolour(minecraft_texture("models/armor/iron_layer_%d" % layer), ramp))
            owned.file(g.ASSETS / ("textures/%s.png" % path))
        bonus, lang = words(e, does, known), {}
        for piece, (plain, cored, slot) in PIECES.items():
            item, craft = "%s_%s" % (uid, piece), e["craft"]
            key = "item.%s.%s" % (g.MOD, item)
            g.save_texture(TEX + item, recolour(minecraft_texture("item/iron_" + piece), ramp))
            g.flat_item(item, "%s:%s%s" % (g.MOD, TEX, item))
            g.shaped("crafting/armor/" + item, cored if "C" in craft else plain, {k: one(v) for k, v in craft.items()}, item, category="equipment")
            owned.file(g.ASSETS / ("textures/%s%s.png" % (TEX, item)), g.ASSETS / ("models/item/%s.json" % item),
                       g.RECIPES / ("crafting/armor/%s.json" % item))
            owned.tag("minecraft:item/%s_armor" % slot, item)
            lang.update({key: e.get("names", {}).get(piece) or "%s %s" % (name, title(piece)), **g.tooltip(key, e["info"], *bonus),
                         **g.info(item, " ".join([e["info"], *("%s: %s" % b for b in bonus)]))})
        owned.lang(lang)
    fill_marks(JAVA, rows)
    print("%d armour sets, %d removed" % (len(ARMOR_SETS), owned.finish()))


if __name__ == "__main__":
    main()

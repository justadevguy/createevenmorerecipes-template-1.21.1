#!/usr/bin/env python3
"""Writes the machine upgrades of upgrades_table.py (format there): lines of hardware/upgrade/GeneratedUpgrades."""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
from tables_common import Owned, check_keys, fill_marks, g, listed, names, one, said, title  # noqa: E402
from upgrades_table import UPGRADES  # noqa: E402

JAVA = g.JAVA / "hardware/upgrade/GeneratedUpgrades.java"
TEX = "item/upgrades/"
SLOTS = "bearing gearset loader flywheel seal servo governor lens motor special".split()
NUMBERS = {"speed": (0.25, 3), "stress": (0.25, 4), "needs": (0.1, 2), "cap": (1, 256), "push": (1, 64), "yield": (1, 1.25)}


def check(e):
    uid = e["id"]
    check_keys(e, {"id", "slot", "look", "info"}, {"craft", "only", "name", "pulls", *NUMBERS})
    if e["slot"] not in SLOTS:
        sys.exit("%s: slots are %s" % (uid, " ".join(SLOTS)))
    for key, (low, high) in NUMBERS.items():
        if key in e and not low <= e[key] <= high:
            sys.exit("%s: %s is between %s and %s" % (uid, key, low, high))
    if not set(e) & set(NUMBERS) and e["slot"] not in ("flywheel", "seal"):
        sys.exit("%s: it does nothing; give it one of %s" % (uid, " ".join(NUMBERS)))
    if ("push" in e) != (e["slot"] == "loader") or ("pulls" in e and "push" not in e):
        sys.exit('%s: "push" and "pulls" belong to the slot "loader"' % uid)
    for machine in e.get("only", ()):
        if not (g.ASSETS / ("blockstates/%s.json" % machine)).exists() or machine.startswith(("compressed_", "supercompressed_")):
            sys.exit("%s: %r is no plain machine of ours" % (uid, machine))


def words(e, known):
    def change(factor, more, less):
        percent = round(abs(factor - 1) * 100)
        return more % percent if factor > 1 else less % percent
    out = []
    if e.get("speed", 1) != 1:
        out.append(change(e["speed"], "works %d%% faster", "works %d%% slower"))
    if e.get("stress", 1) != 1:
        out.append(change(e["stress"], "needs %d%% more stress", "needs %d%% less stress"))
    if e.get("needs", 1) != 1:
        out.append(change(e["needs"], "needs %d%% more speed to start", "starts at %d%% less speed"))
    if "cap" in e:
        out.append("never works faster than at %d RPM" % e["cap"])
    if "push" in e:
        out.append("gives up to %d items every 8 ticks to the side it was fitted on%s" % (e["push"], " and fetches inputs from the opposite side" if e.get("pulls") else ""))
    if e.get("yield", 1) != 1:
        out.append(change(e["yield"], "finds by-products %d%% more often, except in recipes that give metal", ""))
    if e["slot"] == "flywheel":
        out.append("keeps running for a while when the power stops")
    if e["slot"] == "seal":
        out.append("needs no stress while it has nothing to do")
    where = "Fits only: %s." % listed([said(m, known) for m in e["only"]]) if "only" in e else "Fits every Workshop machine."
    return "The machine " + listed(out) + ".", where + " One of its kind each; sneak and right-click with an empty hand to take it off."


def main():
    owned, rows, known = Owned(HERE / "generated_upgrades.json", __file__, g.TOOLS / "art.py"), [], names()
    for e in UPGRADES:
        check(e)
        uid, key = e["id"], "item.%s.%s" % (g.MOD, e["id"])
        owned.new(uid, e, key)
        rows.append('        upgrade("%s", MachineUpgradeItem.Kind.%s, %sf, %sf, %d, %s, %sf, %sf, %sf%s);' % (
            uid, e["slot"].upper(), e.get("speed", 1), e.get("stress", 1), e.get("push", 0), str(bool(e.get("pulls"))).lower(), e.get("needs", 1),
            e.get("cap", 0), e.get("yield", 1), "".join(', "%s"' % m for m in e.get("only", ()))))
        g.save_texture(TEX + uid, g.item_shape(*e["look"]))
        g.flat_item(uid, "%s:%s%s" % (g.MOD, TEX, uid))
        owned.file(g.ASSETS / ("textures/%s%s.png" % (TEX, uid)), g.ASSETS / ("models/item/%s.json" % uid))
        if "craft" in e:  # without one it comes from loot
            pattern, keys, *count = e["craft"]
            g.shaped("crafting/upgrades/" + uid, pattern, {k: one(v) for k, v in keys.items()}, uid, *count)
            owned.file(g.RECIPES / ("crafting/upgrades/%s.json" % uid))
        what, where = words(e, known)
        owned.lang({key: e.get("name", title(uid)), **g.tooltip(key, e["info"], ("When fitted", what), ("Fitting", where)),
                    **g.info(uid, " ".join((e["info"], what, where)))})
    fill_marks(JAVA, rows)
    print("%d upgrades, %d removed" % (len(UPGRADES), owned.finish()))


if __name__ == "__main__":
    main()

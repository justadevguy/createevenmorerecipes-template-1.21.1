#!/usr/bin/env python3
"""Writes the fittings of fittings_table.py (format there): lines of fitting/GeneratedFittings."""

import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
from fittings_table import FITTINGS  # noqa: E402
from tables_common import Owned, check_keys, fill_marks, g, listed, names, one, said, title  # noqa: E402

JAVA = g.JAVA / "fitting/GeneratedFittings.java"
TEX = "item/fittings/"
KEY = g.MOD + ".fitting."


def check(e):
    uid = e["id"]
    check_keys(e, {"id", "slot", "fits", "look", "info"}, {"craft", "uses", "speed", "yield", "required", "name"})
    if not e["slot"].replace("_", "").isalpha() or not e["slot"].islower():
        sys.exit("%s: a slot is a lower case word" % uid)
    if not 0.25 <= e.get("speed", 1) <= 3 or not 1 <= e.get("yield", 1) <= 1.25 or not 0 <= e.get("uses", 0) <= 100000:
        sys.exit("%s: speed is 0.25 to 3, yield 1 to 1.25, uses up to 100000" % uid)
    if "uses" not in e and not {"speed", "yield", "required"} & set(e):
        sys.exit('%s: it does nothing; give it "speed", "yield" or "required"' % uid)
    if not e["fits"]:
        sys.exit("%s: it fits nothing" % uid)
    for machine in e["fits"]:
        if not (g.ASSETS / ("blockstates/%s.json" % machine)).exists() or machine.startswith(("compressed_", "supercompressed_")):
            sys.exit("%s: %r is no plain machine of ours" % (uid, machine))


def words(e, known):
    out = []
    if e.get("speed", 1) != 1:
        percent = round(abs(e["speed"] - 1) * 100)
        out.append("The machine works %d%% %s." % (percent, "faster" if e["speed"] > 1 else "slower"))
    if e.get("yield", 1) != 1:
        out.append("It finds by-products %d%% more often, except in recipes that give metal." % round((e["yield"] - 1) * 100))
    if e.get("required"):
        out.append("These machines do not work without a %s." % e["slot"].replace("_", " "))
    if "uses" in e:
        out.append("It breaks after %d runs." % e["uses"])
    where = "Fits: %s." % listed([said(m, known) for m in e["fits"]])
    return " ".join(out), where + " Right-click to fit it; sneak and right-click with an empty hand to take it out."


def main():
    owned, rows, known = Owned(HERE / "generated_fittings.json", __file__, g.TOOLS / "art.py"), [], names()
    for e in FITTINGS:
        check(e)
        uid, key = e["id"], "item.%s.%s" % (g.MOD, e["id"])
        owned.new(uid, e, key)
        rows.append('        fitting("%s", "%s", %d, %sf, %sf, %s%s);' % (
            uid, e["slot"], e.get("uses", 0), e.get("speed", 1), e.get("yield", 1), str(bool(e.get("required"))).lower(),
            "".join(', "%s"' % m for m in e["fits"])))
        g.save_texture(TEX + uid, g.item_shape(*e["look"]))
        g.flat_item(uid, "%s:%s%s" % (g.MOD, TEX, uid))
        owned.file(g.ASSETS / ("textures/%s%s.png" % (TEX, uid)), g.ASSETS / ("models/item/%s.json" % uid))
        if "craft" in e:  # without one it comes from loot
            pattern, keys, *count = e["craft"]
            g.shaped("crafting/fittings/" + uid, pattern, {k: one(v) for k, v in keys.items()}, uid, *count)
            owned.file(g.RECIPES / ("crafting/fittings/%s.json" % uid))
        what, where = words(e, known)
        owned.lang({KEY + "slot." + e["slot"]: e["slot"].replace("_", " "), key: e.get("name", title(uid)), **g.tooltip(key, e["info"], ("When fitted", what), ("Fitting", where)),
                    **g.info(uid, " ".join((e["info"], what, where)))})
    fill_marks(JAVA, rows)
    print("%d fittings, %d removed" % (len(FITTINGS), owned.finish()))


if __name__ == "__main__":
    main()

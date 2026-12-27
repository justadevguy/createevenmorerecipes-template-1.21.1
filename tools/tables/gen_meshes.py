#!/usr/bin/env python3
"""Writes the Sifter meshes of meshes_table.py (format there): lines of workshop/sifter/GeneratedMeshes, art, models, crafting and
lang. Then runs the upkeep and sifting generators, which read the same table."""

import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE), str(HERE.parent / "workshop")]
from meshes_table import MESHES  # noqa: E402
from tables_common import Owned, check_keys, fill_marks, g, one, title  # noqa: E402
import gen_sifter as sifter  # noqa: E402

JAVA = g.JAVA / "workshop/sifter/GeneratedMeshes.java"
UPKEEP = ("", "repair_", "wax_", "gild_", "temper_", "reframe_")


def main():
    owned, rows = Owned(HERE / "generated_meshes.json", __file__), []
    for e in MESHES:
        check_keys(e, {"id", "uses", "reads", "time", "craft", "repair", "look", "info"},
                   {"organics", "keep", "metals", "mult", "sherds", "lava", "hand", "fireproof", "rim", "name", "advancement"})
        uid, key = e["id"], "item.%s.%s" % (g.MOD, e["id"])
        if not uid.endswith("_mesh"):
            sys.exit("%s: a mesh id ends in _mesh" % uid)
        owned.new(uid, e, key)
        short, label = uid[:-len("_mesh")], e.get("name", title(uid))
        rows.append('        mesh("%s", %d, "%s", %s);' % (uid, e["uses"], g.ref(e["repair"]), str(bool(e.get("fireproof"))).lower()))
        style, wire, under, gap = e["look"]
        rim = e.get("rim", under)
        sifter.item_mesh(uid, rim, tuple(c * 2 // 3 for c in rim), wire, under)
        g.flat_item(uid)
        sifter.write_model("block/%s/tray_%s" % (sifter.BASE, short), {
            "textures": {"mesh": "%s:block/%s/mesh_%s" % (g.MOD, sifter.BASE, short), "particle": sifter.TEXTURES["particle"]},
            **sifter.model(sifter.tray(), ("mesh",))})
        sifter.save_texture("block/%s/mesh_%s" % (sifter.BASE, short),
                            sifter.weave(wire, gap, under, style, 8 if style in ("sparse", "net") else 4))
        frame, thread, *middle = e["craft"]
        keys = {"F": one(frame), "W": one(thread)}
        if middle:
            keys["M"] = one(middle[0])
        g.shaped("crafting/" + uid, ["FWF", "WMW" if middle else "WWW", "FWF"], keys, uid)
        owned.file(g.ASSETS / ("textures/item/%s.png" % uid), g.ASSETS / ("models/item/%s.json" % uid),
                   g.ASSETS / ("models/block/%s/tray_%s.json" % (sifter.BASE, short)),
                   g.ASSETS / ("textures/block/%s/mesh_%s.png" % (sifter.BASE, short)), g.RECIPES / ("crafting/%s.json" % uid),
                   *[g.RECIPES / ("mesh_weaving/%s%s.json" % (p, uid)) for p in UPKEEP])
        owned.tag("item/meshes", uid)
        how = "Lasts %d items; works like the %s Mesh in %d%% of the String Mesh's time." % (
            e["uses"], title(e["reads"]), round(e["time"] * 100))
        entries = {key: label, **g.tooltip(key, e["info"], ("When fitted", how)), **g.info(uid, e["info"] + " " + how)}
        if "advancement" in e:
            entries.update(g.advancement("workshop/" + uid, uid, "workshop/sifter", *e["advancement"]))
            owned.file(g.DATA / ("advancement/workshop/%s.json" % uid))
        owned.lang(entries)
    fill_marks(JAVA, rows)
    print("%d meshes, %d removed" % (len(MESHES), owned.finish()))
    for script in ("sifting/gen_mesh_upkeep.py", "workshop/gen_sifter_recipes.py"):
        subprocess.run([sys.executable, str(g.TOOLS / script)], check=True)


if __name__ == "__main__":
    main()

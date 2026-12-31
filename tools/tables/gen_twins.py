#!/usr/bin/env python3
"""Compressed and Supercompressed assets and recipes of custom blocks. Add an entry to TWINS in twins_table.py (format there), run, done.

    python3 tools/tables/gen_twins.py             (needs Pillow)

The Compressed version is the plain block's models with a gold frame on every texture; gen_supercompressed.py recasts that frame in
the upgrade metal. A deleted entry removes everything it wrote (twins_manifest.json).
"""

import json
import subprocess
import sys

from tables_common import HERE, Owned, check_keys, g, names, one, own_super, write_text
from twins_table import TWINS
from art import GOLD_DARK, GOLD_LIGHT

MANIFEST = HERE / "twins_manifest.json"
NEEDED = {"id", "metal"}
OPTIONAL = {"tanks", "mechanism", "info"}
OURS = g.MOD + ":"


def read(path):
    return json.loads(path.read_text(encoding="utf-8"))


def model_file(ref):
    return g.ASSETS / ("models/%s.json" % ref.split(":", 1)[1])


def flattened(ref):
    """One of our models with the elements and textures it gets from our own parents folded into it."""
    model = read(model_file(ref))
    parent = model.get("parent", "")
    if parent.startswith(OURS):
        base = flattened(parent)
        model = {**base, **model, "textures": {**base.get("textures", {}), **model.get("textures", {})}, "parent": base.get("parent")}
        if model["parent"] is None:
            del model["parent"]
    return model


def framed(owned, uid, ref, done):
    """The gold-framed copy of a texture, as a reference."""
    if ref not in done:
        path = "block/machines/compressed_%s_%d" % (uid, len(done))
        image = g._texture_image(ref if ":" in ref else "minecraft:" + ref).copy()
        side = image.width
        image = image.crop((0, 0, side, side))  # the first frame of an animation
        for i in range(side):
            for x, y, colour in ((i, 0, GOLD_LIGHT), (0, i, GOLD_LIGHT), (i, side - 1, GOLD_DARK), (side - 1, i, GOLD_DARK)):
                image.putpixel((x, y), colour + (255,))
        g.save_texture(path, image)
        owned.file(g.ASSETS / ("textures/%s.png" % path))
        done[ref] = OURS + path
    return done[ref]


def twin_model(owned, uid, ref, textures, models):
    if ref not in models:
        name = "block/compressed_%s/%s" % (uid, "block" if not models else "part%d" % len(models))
        models[ref] = OURS + name
        model = flattened(ref)
        model["textures"] = {k: v if v.startswith("#") else framed(owned, uid, v, textures)
                             for k, v in model.get("textures", {}).items()}
        g.write_json(g.ASSETS / ("models/%s.json" % name), model)
        owned.file(g.ASSETS / ("models/%s.json" % name))
    return models[ref]


def renamed(node, convert):
    """A blockstate with every "model" swapped."""
    if isinstance(node, dict):
        return {k: convert(v) if k == "model" else renamed(v, convert) for k, v in node.items()}
    return [renamed(v, convert) for v in node] if isinstance(node, list) else node


def main():
    owned = Owned(MANIFEST, __file__, g.TOOLS / "art.py")
    known = names()
    for t in TWINS:
        check_keys(t, NEEDED, OPTIONAL)
        uid, metal, twin = t["id"], t["metal"], "compressed_" + t["id"]
        state, key = g.ASSETS / ("blockstates/%s.json" % uid), "block.%s.%s" % (g.MOD, uid)
        if not state.exists() or key not in known:
            sys.exit("%s: the plain block needs its blockstate and name first" % uid)
        if metal not in g.METALS:
            sys.exit("%s: metals are %s" % (uid, " ".join(g.METALS)))
        owned.new(uid, (t, read(state)), "block.%s.%s" % (g.MOD, twin))
        textures, models = {}, {}

        def convert(ref):
            if not ref.startswith(OURS):
                sys.exit("%s: its blockstate must use models of this mod" % uid)
            return twin_model(owned, uid, ref, textures, models)

        g.write_json(g.ASSETS / ("blockstates/%s.json" % twin), renamed(read(state), convert))
        item = read(g.ASSETS / ("models/item/%s.json" % uid))
        if item.get("parent", "").startswith(OURS):
            item["parent"] = twin_model(owned, uid, item["parent"], textures, models)
        g.write_json(g.ASSETS / ("models/item/%s.json" % twin), item)
        g.loot(twin)
        g.shaped("crafting/twins/" + twin, ["GMG", "SBS", "GSG"],
                 {"G": g.metal_gear(metal), "M": one(t.get("mechanism", g.metal_mechanism(metal))),
                  "S": metal + "_sheet_block", "B": uid}, twin)
        owned.file(g.ASSETS / ("blockstates/%s.json" % twin), g.ASSETS / ("models/item/%s.json" % twin),
                   g.DATA / ("loot_table/blocks/%s.json" % twin), g.RECIPES / ("crafting/twins/%s.json" % twin))
        owned.tag("minecraft:block/mineable/pickaxe", twin)
        name = "Compressed " + known[key]
        owned.lang({"block.%s.%s" % (g.MOD, twin): name,
                    "block.%s.%s.tooltip.summary" % (g.MOD, twin): t.get("info", "A _2x faster_ %s." % known[key])})
        own_super(owned, uid, metal, ["machines_compressed_%s_%d" % (uid, i) for i in range(len(textures))])
        sup = g.ASSETS / ("models/block/supercompressed_%s" % uid)
        owned.file(*(sup / (ref.rsplit("/", 1)[1] + ".json") for ref in models.values()))
    changed = owned.changed()
    print("%d twins, %d removed" % (len(TWINS), owned.finish()))
    if changed:
        subprocess.run([sys.executable, str(g.TOOLS / "supercompressed/gen_supercompressed.py")], check=True)


if __name__ == "__main__":
    main()

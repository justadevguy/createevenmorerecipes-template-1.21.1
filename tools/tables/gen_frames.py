#!/usr/bin/env python3
"""Writes the framework multiblocks of frames_table.py (format there): their lines in FrameMachine.java and their recipes, then runs
tools/industry3/gen_industry3_assets.py, which gives every machine of that list its art, crafting, texts, tags and advancement."""

import json
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
from frames_table import FRAMES  # noqa: E402
from tables_common import Owned, check_keys, files_named, fill_marks, g, inputs, parse, results, title  # noqa: E402

JAVA = g.ROOT / "src/main/java/com/more_recipes/even_more_recipes/industry3/frame/FrameMachine.java"
ASSETS = g.TOOLS / "industry3/gen_industry3_assets.py"
TIERS = ["", "compressed_", "cast_iron_", "titanium_", "carbon_steel_", "cryosteel_"]


def check(e):
    uid = e["id"]
    check_keys(e, {"id", "shape", "body", "special", "info", "recipes"}, {"name", "hook"})
    if e["shape"] not in ("tower", "line", "hall"):
        sys.exit("%s: shapes are tower line hall" % uid)
    if any('"' in e.get(k, "") for k in ("name", "body", "special", "info")):
        sys.exit("%s: no double quotes in its texts" % uid)
    if "hook" in e and not (JAVA.parent / "hook" / (e["hook"] + ".java")).is_file():
        sys.exit("%s: write %s/hook/%s.java first (implements FrameHook)" % (uid, JAVA.parent.relative_to(g.ROOT), e["hook"]))
    if not e["recipes"]:
        sys.exit("%s: a machine needs at least one recipe" % uid)
    for name, ins, outs, *extra in e["recipes"]:
        extra = extra[0] if extra else {}
        if set(extra) - {"time", "heat", "weight", "special"} or extra.get("heat") not in (None, "heated", "superheated"):
            sys.exit("%s/%s: extra has \"time\", \"heat\" (heated superheated), \"weight\" and \"special\"" % (uid, name))
        solid, wet = [s for s in ins if isinstance(s, str)], [s for s in outs if not isinstance(s, str)]
        if sum(parse(s)[0] for s in solid) > 9 or len(solid) > 4 or len(ins) - len(solid) > 1 or len(wet) > 2 or len(outs) - len(wet) > 4:
            sys.exit("%s/%s: at most 9 items (4 kinds) and 1 fluid in, 4 items and 2 fluids out" % (uid, name))


def main():
    owned = Owned(HERE / "generated_frames.json", __file__)
    lines = []
    for e in FRAMES:
        check(e)
        uid, name = e["id"], e.get("name", title(e["id"]))
        owned.new(uid, e, "block.%s.%s_controller" % (g.MOD, uid))
        lines += ['        new FrameMachine("%s", "%s", FrameShape.%s, "%s", "%s",' % (uid, name, e["shape"].upper(), e["body"], e["special"]),
                  '            "%s"%s),' % (e["info"], ", new com.more_recipes.even_more_recipes.industry3.frame.hook.%s()" % e["hook"] if "hook" in e else "")]
    fill_marks(JAVA, lines)
    if owned.changed():
        subprocess.run([sys.executable, str(ASSETS)], check=True)
    text = json.loads((g.ASSETS / "lang/en_us.json").read_text(encoding="utf-8"))
    for e in FRAMES:
        uid = e["id"]
        owned.current = owned.new_entries[uid]
        for name, ins, outs, *extra in e["recipes"]:
            extra = extra[0] if extra else {}
            recipe = {"type": g.ref("frame_processing"), "machine": uid, "processing_time": extra.get("time", 200)}
            if extra.get("heat", "heated"):
                recipe["heat_requirement"] = extra.get("heat", "heated")
            if extra.get("weight", 1) > 1:
                recipe["min_weight"] = extra["weight"]
            if extra.get("special"):
                recipe["special"] = extra["special"]
            recipe.update(ingredients=inputs(ins), results=results(outs))
            g.write_json(g.RECIPES / ("frame_processing/%s/%s.json" % (uid, name)), recipe)
            owned.file(g.RECIPES / ("frame_processing/%s/%s.json" % (uid, name)))
        blocks = [uid + "_controller"] + [t + uid + part for t in TIERS for part in ("_body", "_special")]
        owned.file(*files_named(r"(?:%s)?%s_(?:controller|controller_front|body|special)|frame_%s" % ("|".join(TIERS[1:]), uid, uid)))
        for block in blocks:
            owned.tag("item/industry_items", block)
            owned.tag("minecraft:block/mineable/pickaxe", block)
        keys = ["block.%s.%s%s" % (g.MOD, b, end) for b in blocks for end in ("", ".tooltip.summary")] + ["%s.info.frame.%s" % (g.MOD, uid)] \
            + ["advancements.%s.industry.frame_%s.%s" % (g.MOD, uid, end) for end in ("title", "description")]
        owned.lang({k: text[k] for k in keys})
    print("%d frame machines, %d removed" % (len(FRAMES), owned.finish()))


if __name__ == "__main__":
    main()

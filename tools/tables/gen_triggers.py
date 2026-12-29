"""Trigger blocks from triggers_table.py: run `python3 tools/tables/gen_triggers.py` after editing the table."""
import json
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
sys.path.insert(0, str(HERE))
import acts
import genlib as g
from tables_common import Owned
from triggers_table import TRIGGERS

M = g.MOD
JAVA = g.JAVA / "triggerkit/GeneratedTriggers.java"
KEYS = {"id", "name", "about", "boxes", "on_boxes", "when", "reach", "do", "delay", "warn", "cooldown", "once", "resets", "group",
        "done", "sequence", "wrong", "call", "shell", "consume", "light", "sound", "strength", "breakable", "craft"}
WHEN = {"near": "n", "use": "?s", "redstone": "", "break": "", "step": "", "shot": ""}
SOUNDS = {"stone": "STONE", "wood": "WOOD", "metal": "METAL", "copper": "COPPER", "glass": "GLASS", "anvil": "ANVIL"}


def ticks(seconds):
    return int(round(seconds * 20))


def check(e):
    where = "triggers_table.py: %s" % e.get("id")
    for key in ("id", "name", "about", "boxes", "when"):
        if key not in e:
            acts.fail(where, "needs %r" % key)
    if set(e) - KEYS:
        acts.fail(where, "unknown keys %s" % ", ".join(set(e) - KEYS))
    when = e["when"]
    if when[0] not in WHEN or (when[0] == "near") != (len(when) == 2 and when[0] != "use"):
        if not (when[0] == "use" and len(when) <= 2):
            acts.fail(where, "when %r" % (when,))
    if e.get("sequence") and not e.get("group"):
        acts.fail(where, "sequence needs group (the reach of the set)")
    if "shell" in e and not e.get("delay"):
        acts.fail(where, "shell needs a delay, the warning")
    for boxes in (e["boxes"], e.get("on_boxes", e["boxes"])):
        for low, high, texture in boxes:
            if ":" not in texture or not all(-16 <= a < b <= 32 for a, b in zip(low, high)):
                acts.fail(where, "box %r %r %r" % (low, high, texture))


def model(boxes):
    textures, elements = {}, []
    for low, high, texture in boxes:
        key = next((k for k, v in textures.items() if v == texture), None) or str(len(textures))
        textures[key] = texture
        elements.append({"from": list(low), "to": list(high), "faces": {
            side: {"texture": "#" + key} for side in ("down", "up", "north", "south", "west", "east")}})
    textures["particle"] = boxes[0][2]
    return {"parent": "minecraft:block/block", "textures": textures, "elements": elements}


def write(owned, e):
    check(e)
    uid, key = e["id"], "block.%s.%s" % (M, e["id"])
    owned.new(uid, e, key)
    lang = {}
    base = "%s.trigger.%s" % (M, uid)
    lists = {name: acts.java("triggers_table.py: " + uid, e.get(name, []), lang, base) for name in ("warn", "do", "done", "wrong")}
    models = g.ASSETS / "models"
    on = e.get("on_boxes")
    g.write_json(models / ("block/%s.json" % uid), model(e["boxes"]))
    if on:
        g.write_json(models / ("block/%s_on.json" % uid), model(on))
        owned.file(models / ("block/%s_on.json" % uid))
    g.write_json(g.ASSETS / ("blockstates/%s.json" % uid), {"variants": {
        "on=false": {"model": "%s:block/%s" % (M, uid)}, "on=true": {"model": "%s:block/%s%s" % (M, uid, "_on" if on else "")}}})
    g.write_json(models / ("item/%s.json" % uid), {"parent": "%s:block/%s" % (M, uid)})
    table = g.DATA / ("loot_table/blocks/%s.json" % uid)
    if e.get("breakable"):
        g.loot(uid)
    else:
        g.write_json(table, {"type": "minecraft:block", "pools": []})
    g.tag("minecraft:block/mineable/pickaxe", [uid])
    owned.tag("minecraft:block/mineable/pickaxe", uid)
    owned.file(models / ("block/%s.json" % uid), models / ("item/%s.json" % uid), g.ASSETS / ("blockstates/%s.json" % uid), table)
    if "craft" in e:
        pattern, keys = e["craft"]
        g.shaped("crafting/triggers/" + uid, pattern, keys, uid)
        owned.file(g.RECIPES / ("crafting/triggers/%s.json" % uid))
    owned.lang({key: e["name"], **lang, **g.tooltip(key, e["about"]), **g.info(uid, e["about"])})

    when, call = e["when"], e.get("call")
    near = when[1] if when[0] == "near" else 0
    call_java = "null" if not call else "new TriggerSpec.Call(List.of(%s), %d, %d, %d, %d)" % (
        ", ".join(json.dumps(m) for m in call.get("mobs", [])), call.get("each", 2), call.get("alive", 4), call.get("budget", 8),
        ticks(call.get("refill", 1800)))
    shell = e.get("shell", (0, 0))
    boxes = ", ".join("{%s}" % ", ".join(str(v) for v in (*low, *high)) for low, high, _ in e["boxes"])
    strength = e.get("strength", (50, 1200))
    return ('        new TriggerSpec("%s", TriggerSpec.When.%s, "%s", %s, %s, %d, %d, %s, %d, %d, %s, %d,\n'
            '            %s, %s, %s, %s,\n            %s, %sD, %sD, %s, SoundType.%s, %sF, %sF, %s, new double[][] {%s})' % (
                uid, when[0].upper(), when[1] if when[0] == "use" and len(when) > 1 else "", float(near),
                float(e.get("reach", near or 6)), ticks(e.get("delay", 0)), ticks(e.get("cooldown", 1)),
                str(bool(e.get("once"))).lower(), ticks(e.get("resets", 0)), e.get("group", 0),
                str(bool(e.get("sequence"))).lower(), e.get("light", 0), lists["warn"], lists["do"], lists["done"], lists["wrong"],
                call_java, float(shell[0]), float(shell[1]), str(bool(e.get("consume"))).lower(), SOUNDS[e.get("sound", "stone")],
                float(strength[0]), float(strength[1]), str(bool(e.get("breakable"))).lower(), boxes))


def main():
    owned = Owned(HERE / "generated_triggers.json", __file__, HERE / "acts.py")
    rows = ",\n".join(write(owned, e) for e in TRIGGERS)
    JAVA.write_text("package com.more_recipes.even_more_recipes.triggerkit;\n\n"
                    "import com.more_recipes.even_more_recipes.acts.Act;\nimport java.util.List;\n"
                    "import net.minecraft.world.level.block.SoundType;\n\n"
                    "/** Written by tools/tables/gen_triggers.py from triggers_table.py; do not edit. */\n"
                    "final class GeneratedTriggers {\n    static final List<TriggerSpec> TRIGGERS = List.of(%s);\n\n"
                    "    private GeneratedTriggers() {\n    }\n}\n" % ("\n" + rows if rows else ""), encoding="utf-8")
    gone = owned.finish()
    print("%d triggers, %d removed" % (len(TRIGGERS), gone))


if __name__ == "__main__":
    main()

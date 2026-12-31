"""Writes what tools/tables/events_table.py lists: see its docstring."""
import json
import sys

from tables_common import HERE, Owned, g
import acts
import blockart
from events_table import EVENTS

M = g.MOD
JAVA = g.JAVA / "eventkit/GeneratedEvents.java"
KEYS = {"id", "name", "about", "waves", "reward", "goal", "per_player", "milestones", "champion", "affixes", "pacts", "start",
        "wave", "win", "lose", "key", "bar", "reach", "spawn", "rest", "break_", "scale", "look", "craft", "once"}
BARS = ("red", "purple", "white", "yellow", "green", "blue", "pink")
PLINTH = [((2, 0, 2), (14, 3, 14), "minecraft:block/polished_deepslate"),
          ((5, 3, 5), (11, 11, 11), "minecraft:block/chiseled_polished_blackstone"),
          ((3, 11, 3), (13, 14, 13), "minecraft:block/copper_block")]


def reward(entries):
    pools = []
    for item, low, high, *chance in entries:
        pool = {"rolls": 1, "entries": [{"type": "minecraft:item", "name": g.ref(item), "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": low, "max": high}}]}]}
        if chance:
            pool["conditions"] = [{"condition": "minecraft:random_chance", "chance": chance[0]}]
        pools.append(pool)
    return {"type": "minecraft:chest", "pools": pools}


def table(owned, path, entries):
    file = g.DATA / ("loot_table/%s.json" % path)
    g.write_json(file, reward(entries))
    owned.file(file)
    return "%s:%s" % (M, path)


def write(owned, e):
    uid = e.get("id")
    where = "events_table.py: %s" % uid
    missing = [k for k in ("id", "name", "about", "waves", "reward") if k not in e]
    if set(e) - KEYS or missing or e.get("bar", "red") not in BARS:
        sys.exit("%s: needs %s; takes %s; bar is one of %s" % (where, missing, ", ".join(sorted(KEYS)), ", ".join(BARS)))
    goal = e.get("goal")
    if goal not in (None, "endless") and goal[0] not in ("hold", "defend", "protect", "escort"):
        sys.exit('%s: goal is "endless", ("hold", seconds), ("defend", health), ("protect", mob, count[, health x]) or ("escort", mob, count, blocks[, health x])' % where)
    key = "block.%s.%s" % (M, uid)
    owned.new(uid, e, key)
    look = e.get("look", {"boxes": PLINTH})
    art = blockart.textures(owned, uid, look.get("art"))
    model = g.ASSETS / ("models/block/%s.json" % uid)
    g.write_json(model, blockart.model(look["boxes"], art))
    state = g.ASSETS / ("blockstates/%s.json" % uid)
    g.write_json(state, {"variants": {"": {"model": "%s:block/%s" % (M, uid)}}})
    item = g.ASSETS / ("models/item/%s.json" % uid)
    g.write_json(item, {"parent": "%s:block/%s" % (M, uid)})
    owned.file(model, state, item)
    drop = g.DATA / ("loot_table/blocks/%s.json" % uid)
    if "craft" in e:
        g.loot(uid)
        g.shaped("crafting/events/" + uid, e["craft"][0], e["craft"][1], uid)
        owned.file(g.RECIPES / ("crafting/events/%s.json" % uid))
    else:
        g.write_json(drop, {"type": "minecraft:block", "pools": []})
    owned.file(drop)
    g.tag("minecraft:block/mineable/pickaxe", [uid])
    owned.tag("minecraft:block/mineable/pickaxe", uid)

    lang = {}

    def java(name, list_):
        return acts.java("%s %s" % (where, name), list_, lang, "%s.event.%s.%s" % (M, uid, name))

    pacts = []
    for n, (pact_item, p) in enumerate(e.get("pacts", [])):
        if set(p) - {"rolls", "health", "damage", "do"}:
            sys.exit("%s: a pact takes rolls, health, damage, do" % where)
        pacts.append('new EventSpec.Pact("%s", %d, %sD, %sD, %s)' % (
            g.ref(pact_item), p.get("rolls", 1), float(p.get("health", 0)), float(p.get("damage", 0)), java("pact%d" % n, p.get("do", []))))
    every, milestone = e.get("milestones", (0, None))
    affixes, affix_every = e.get("affixes", ([], 0))
    champion = e.get("champion", (0, 1, 1))
    spawn = e.get("spawn", (6, 12))
    wards = "EventSpec.Wards.NONE"
    if goal and goal != "endless" and goal[0] in ("protect", "escort"):
        escort = goal[3] if goal[0] == "escort" else 0
        rest = goal[4 if escort else 3:]
        wards = 'new EventSpec.Wards("%s", %d, %d, %sD)' % (g.ref(goal[1]), goal[2], escort, float(rest[0] if rest else 1))
    waves = ", ".join("List.of(%s)" % ", ".join('new EventSpec.Squad(%s, %d)' % (json.dumps(mob), n) for mob, n in wave) for wave in e["waves"])
    spec = ('new EventSpec("%s", BossEvent.BossBarColor.%s, %d, %d, %d, %dL, %d, "%s", %s,\n'
            '            List.of(%s), %sD, %d, %d, %s,\n            List.of(%s), %d, new EventSpec.Champion(%d, %sD, %sD), %d, "%s",\n'
            '            "%s", List.of(%s),\n            %s, %s,\n            %s, %s, %s, %s)' % (
                uid, e.get("bar", "red").upper(), e.get("reach", 32), spawn[0], spawn[1], e.get("rest", 30) * 1200,
                e.get("break_", 3) * 20, g.ref(e["key"]) if "key" in e else "", str(bool(e.get("per_player"))).lower(), waves,
                float(e.get("scale", 0)), goal[1] * 20 if isinstance(goal, tuple) and goal[0] == "hold" else 0,
                goal[1] if isinstance(goal, tuple) and goal[0] == "defend" else 0, str(goal == "endless").lower(),
                ", ".join(json.dumps(a) for a in affixes), affix_every, champion[0], float(champion[1]), float(champion[2]),
                every, table(owned, "event/%s_milestone" % uid, milestone) if milestone else "",
                table(owned, "event/" + uid, e["reward"]), ", ".join(pacts),
                java("start", e.get("start", [])), java("wave", e.get("wave", [])), java("win", e.get("win", [])),
                java("lose", e.get("lose", [])), wards,
                str(bool(e.get("once"))).lower()))
    owned.lang({key: e["name"], **lang, **g.tooltip(key, e["about"]), **g.info(uid, e["about"])})
    boxes = look["boxes"]
    box = [min(b[0][i] for b in boxes) for i in range(3)] + [max(b[1][i] for b in boxes) for i in range(3)]
    return "        new Entry(%s,\n            %s, new double[] {%s})" % (spec, str("craft" in e).lower(), ", ".join(map(str, box)))


def main():
    owned = Owned(HERE / "generated_events.json", __file__, HERE / "acts.py")
    rows = ",\n".join([write(owned, e) for e in EVENTS])
    JAVA.write_text("package com.more_recipes.even_more_recipes.eventkit;\n\n"
                    + ("import com.more_recipes.even_more_recipes.acts.Act;\nimport net.minecraft.world.BossEvent;\n" if "Act." in rows else
                       "import net.minecraft.world.BossEvent;\n" if EVENTS else "")
                    + "import java.util.List;\n\n"
                    "/** Written by tools/tables/gen_events.py from events_table.py; do not edit. */\n"
                    "final class GeneratedEvents {\n    record Entry(EventSpec spec, boolean breakable, double[] box) {\n    }\n\n"
                    "    static final List<Entry> EVENTS = List.of(%s);\n\n    private GeneratedEvents() {\n    }\n}\n"
                    % ("\n" + rows if rows else ""), encoding="utf-8")
    gone = owned.finish()
    print("%d events, %d removed" % (len(EVENTS), gone))


if __name__ == "__main__":
    main()

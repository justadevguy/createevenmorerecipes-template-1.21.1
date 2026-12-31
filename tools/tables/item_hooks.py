"""
"hooks" of the item tables: actions (acts.py) an item does. Written by the table's own generator; no Java.

  "hooks": {"hit": [...], "held": [...], ...}

  hit    a melee hit (a gun attachment: a shot that hits); the actions land on what was hit
  kill   a kill; on the one killed (their spot: "drop", "explode", "summon") and the killer ("heal", "self_effect")
  held   once a second while in a hand; on the holder
  worn   once a second while worn as armor; on the wearer
  hurt   the holder or wearer is hurt; the actions land on the attacker ("heal", "self_effect": on the holder)
  eat    finished eating or drinking it (foods); on the eater
  use    right-clicked in the air; on the holder ("fangs", "guard", "dash", "near", "aim" ...; ("cooldown", s) first)
  death  held or worn when they would die: one item is used up, 1 health left, then the actions; on the killer
Tables: "gear" (hit kill held worn hurt use death), "weapons" (the whole set: hit kill held hurt use death), "armor_sets" (worn hurt, on the helmet), "gun_mods" (hit kill held, with the
attachment on the gun in hand), foods_table.py options (eat held). Gear "does", weapon "on_hit" and gun "hit" stay as they are;
say what a hook does in the entry's "info" / "about" / "tip".

Example, in a weapons_table.py set:
  "hooks": {"kill": [("heal", 4), ("sound", "minecraft:entity.experience_orb.pickup")],
            "hurt": [("chance", 0.25, [("chill", 3)])]},
"""
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE), str(HERE.parent), str(HERE.parent / "culinary")]
import acts
import genlib as g
from tables_common import Owned

JAVA = g.JAVA / "acts/GeneratedItemHooks.java"
EVENTS = {"gear": "hit kill held worn hurt use death", "weapons": "hit kill held hurt use death", "gun_mods": "hit kill held", "sigils": "hit kill held worn hurt", "armor_sets": "worn hurt",
          "foods": "eat held"}


def entries():
    """(table, name in the manifest, the item keys it covers, hooks)"""
    from foods_table import FOODS
    from gear_table import GEAR
    from gun_mods_table import MODS
    from weapons_table import SETS
    for e in GEAR:
        if "hooks" in e:
            yield "gear", e["id"], [e["id"]], e["hooks"]
    for s in SETS:
        if "hooks" in s:
            yield "weapons", s["set"], ["%s_%s" % (s["set"], piece) for piece in s["pieces"]], s["hooks"]
    for e in MODS:
        if "hooks" in e:
            yield "gun_mods", e["id"], ["attachment:" + e["id"]], e["hooks"]
    from armor_sets_table import ARMOR_SETS
    for e in ARMOR_SETS:
        if "hooks" in e:  # the helmet carries them
            yield "armor_sets", e["id"], ["%s_helmet" % e["id"]], e["hooks"]
    sys.path.insert(0, str(HERE.parent / "dread"))
    from sigils import SIGILS
    for name, hooks in SIGILS.items():
        yield "sigils", "sigil_" + name, ["sigil:" + name], hooks
    for line in FOODS:
        if len(line) > 4 and "hooks" in line[4]:
            yield "foods", line[0], [line[0]], line[4]["hooks"]


def main():
    owned, rows = Owned(HERE / "generated_item_hooks.json", __file__, HERE / "acts.py"), []
    for table, name, items, hooks in entries():
        where = "%s table: %s" % (table, name)
        if not hooks or set(hooks) - set(EVENTS[table].split()):
            acts.fail(where, "hooks takes %s" % EVENTS[table])
        owned.new(name, hooks, None)
        lang = {}
        for event, actions in hooks.items():
            java = acts.java(where, actions, lang, "%s.hook.%s" % (g.MOD, name))
            rows += ['        map.put("%s|%s", %s);' % (item if ":" in item else "%s:%s" % (g.MOD, item), event, java)
                     for item in items]
        if lang:
            owned.lang(lang)
    JAVA.write_text("package com.more_recipes.even_more_recipes.acts;\n\n" + "import java.util.HashMap;\nimport java.util.List;\nimport java.util.Map;\n\n"
                    "/** Written by tools/tables/item_hooks.py from the item tables' \"hooks\"; do not edit. */\n"
                    "final class GeneratedItemHooks {\n    static final Map<String, List<Act>> HOOKS = new HashMap<>();\n\n"
                    "    static {\n        Map<String, List<Act>> map = HOOKS;\n%s    }\n\n"
                    "    private GeneratedItemHooks() {\n    }\n}\n" % "".join(r + "\n" for r in rows), encoding="utf-8")
    owned.finish()


if __name__ == "__main__":
    main()

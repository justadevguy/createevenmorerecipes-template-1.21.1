"""Enemies from enemies_table.py: run `python3 tools/tables/gen_enemies.py` after editing the table."""
import json
import sys
import zlib
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
sys.path.insert(0, str(HERE))
import acts
import boxmodel
import genlib as g
from enemies_table import ENEMIES
from tables_common import Owned

M = g.MOD
JAVA = g.ROOT / "src/main/java/com/more_recipes/even_more_recipes/mobkit/GeneratedMobs.java"
ILLAGERS = ("pillager", "vindicator", "caster", "illusioner")
HOLDS = {"pillager": "minecraft:crossbow", "vindicator": "minecraft:iron_axe", "skeleton": "minecraft:bow",
         "stray": "minecraft:bow", "illusioner": "minecraft:bow", "bogged": "minecraft:bow"}
TEXTURES = {"zombie": "entity/zombie/zombie", "husk": "entity/zombie/husk", "skeleton": "entity/skeleton/skeleton",
            "stray": "entity/skeleton/stray", "bogged": "entity/skeleton/bogged", "spider": "entity/spider/spider",
            "breeze": "entity/breeze/breeze", "pillager": "entity/illager/pillager", "vindicator": "entity/illager/vindicator",
            "caster": "entity/illager/evoker", "illusioner": "entity/illager/illusioner",
            "ravager": "entity/illager/ravager", "wolf": "entity/wolf/wolf_angry",
            "walker": None, "colossus": None, "turret": None, "drone": None, "body": None}
ENTITY_TAGS = {"pillager": ["illager_friends", "raiders"], "vindicator": ["illager_friends"], "caster": ["illager_friends"],
               "illusioner": ["illager_friends"], "ravager": ["raiders"],
               "zombie": ["zombies"], "husk": ["zombies"], "skeleton": ["skeletons"], "stray": ["skeletons"],
               "bogged": ["skeletons"], "spider": ["arthropod"],
               "breeze": ["deflects_projectiles", "fall_damage_immune", "no_anger_from_wind_charge"],
               "wolf": [], "walker": ["fall_damage_immune"], "colossus": ["fall_damage_immune"], "turret": ["fall_damage_immune"], "drone": ["fall_damage_immune"], "body": ["fall_damage_immune"]}
# power name -> the types of its values
POWERS = {"slam": "nni", "pull": "ni", "lob": "sni", "arrows": "s", "on_hit": "sii", "lifesteal": "n", "buff": "nsi",
          "heal": "nni", "rally": "n", "enrage": "n", "summon": "sii", "blink": "i", "leap": "i", "shield": "",
          "mortar": "nni", "beam": "nni", "hook": "ni", "turret": "nni", "front_armor": "nn", "resist": "sn", "thorns": "n", "death_blast": "n", "death_spawn": "si", "custom": "s",
          "warded": "snn", "bombs": "nni", "strafe": "nni", "spot": "ni", "jet": "i", "paradrop": "i", "descend": "n", "burrow": "nni", "mines": "ni", "aegis": "nn", "bodyguard": "n", "tunnel": "i", "lurk": "i", "chill": "i", "web": "ni", "nova": "nni", "attack": "d"}
# the powers that run every tick, so that "below" and "phases" can gate them
TICKING = {"slam", "pull", "lob", "buff", "heal", "rally", "enrage", "summon", "blink", "leap", "web", "nova", "mortar", "beam",
           "hook", "turret", "custom", "attack", "burrow", "mines", "tunnel", "lurk", "bombs", "strafe", "spot", "jet", "descend"}
SHAPES = {"circle", "ring", "cone", "line", "target", "rain", "behind"}
ATTACK_KEYS = {"shape", "size", "inner", "width", "angle", "count", "spread", "warn", "every", "range", "min", "hold",
               "warn_sound", "sound", "particle", "hit"}
KEYS = {"phases", "machine", "id", "name", "about", "base", "health", "armor", "speed", "damage", "knockback", "scale", "xp", "holds", "boss",
        "egg", "paint", "loot", "does", "body"}
BODY_KEYS = {"size", "fly", "flight", "shadow", "guarded", "cubes", "colors", "parts"}
PART_KEYS = {"at", "size", "health", "cubes", "stops", "drops", "say"}
PAINT = {"body", "legs", "helmet", "chest", "belt", "sash", "shoulders", "boots", "eyes", "studs"}


def faces(u, v, w, h, d):
    """The texture rectangles (x, y, width, height) of a model box of w*h*d pixels at texOffs(u, v)."""
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "side": (u, v + d, d, h), "front": (u + d, v + d, w, h),
            "other": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}


SIDES = ("side", "front", "other", "back")


def boxes(base):
    """head, torso boxes (first is the body proper), arm, leg of a humanoid base; None for the others."""
    if base in ILLAGERS:
        arm = faces(40, 46, 4, 12, 4)
        return (faces(0, 0, 8, 10, 8), [faces(16, 20, 8, 12, 6), faces(0, 38, 8, 20, 6), faces(44, 22, 4, 8, 4),
                                         faces(40, 38, 8, 4, 4)], arm, faces(0, 22, 4, 12, 4))
    if base in ("zombie", "husk"):
        return faces(0, 0, 8, 8, 8), [faces(16, 16, 8, 12, 4)], faces(40, 16, 4, 12, 4), faces(0, 16, 4, 12, 4)
    if base in ("skeleton", "stray", "bogged"):
        return faces(0, 0, 8, 8, 8), [faces(16, 16, 8, 12, 4)], faces(40, 16, 2, 12, 2), faces(0, 16, 2, 12, 2)
    return None


def tint(img, box, ramp):
    for x, y, w, h in box.values():
        part = img.crop((x, y, x + w, y + h))
        if part.getbbox():
            img.paste(g.recolour(part, [(0.0, ramp[0]), (1.0, ramp[1])]), (x, y))


def band(img, box, top, height, colour, on=SIDES):
    for name in on:
        x, y, w, h = box[name]
        g.rect(img, x, y + top, x + w, y + top + height, colour)
        if height > 1:
            g.rect(img, x, y + top + height - 1, x + w, y + top + height, g.shade(colour, 0.65))


def speckle(img, colour, seed):
    pixels = img.load()
    for x in range(img.width):
        for y in range(img.height):
            if pixels[x, y][3] and zlib.crc32(b"%d,%d,%s" % (x, y, seed.encode())) % 19 == 0:
                pixels[x, y] = (*colour, pixels[x, y][3])


def machine(uid, p):
    """A walker or turret (MachineModels): riveted plates, a glowing core box at (0, 0) and a sensor box at (32, 0)."""
    from PIL import Image
    dark, light = p.get("body", ((40, 42, 48), (130, 134, 142)))
    plate = tuple((a + b) // 2 for a, b in zip(dark, light))
    img = Image.new("RGBA", (128, 64), (*plate, 255))
    pixels = img.load()
    for x in range(128):
        for y in range(64):
            noise = zlib.crc32(b"%d,%d,%s" % (x, y, uid.encode())) % 17 - 8
            colour = tuple(max(0, min(255, c + noise)) for c in plate)
            if x % 11 == 0 or y % 9 == 0:
                colour = dark
            elif x % 11 == 1 or y % 9 == 1:
                colour = light
            elif x % 11 == 3 and y % 9 == 3:
                colour = p.get("studs", light)
            pixels[x, y] = (*colour, 255)
    glow = p.get("eyes", (255, 140, 30))
    for x, y, w, h in ((0, 0, 24, 12), (32, 0, 14, 3)):
        g.rect(img, x, y, x + w, y + h, glow)
        for i in range(x, x + w, 3):
            g.rect(img, i, y, i + 1, y + h, g.shade(glow, 0.6))
    return img


def ravager(uid, img, p):
    """A ravager under old war salvage: "helmet" plates its head, "chest" bands its back, "studs" rivets both."""
    if "body" in p:
        img = g.recolour(img, [(0.0, p["body"][0]), (1.0, p["body"][1])])
    head, back = faces(0, 0, 16, 20, 16), faces(0, 55, 14, 16, 20)
    if "helmet" in p:
        band(img, head, 0, 5, p["helmet"])
        x, y, w, h = head["top"]
        g.rect(img, x + 2, y, x + w - 2, y + h, g.shade(p["helmet"], 1.1))
    if "chest" in p:
        for top in (0, 7):
            band(img, back, top, 4, p["chest"])
    if "studs" in p:
        for box, top in ((head, 2), (back, 1), (back, 8)):
            for name in SIDES:
                x, y, w, _ = box[name]
                for i in range(x + 2, x + w - 1, 4):
                    g.rect(img, i, y + top, i + 1, y + top + 1, p["studs"])
    return img


def body_line(e, lang):
    b = e["body"]
    parts = []
    for n, part in enumerate(b.get("parts", [])):
        say = ""
        if part.get("say"):
            say = "%s.body.%s.%d" % (M, e["id"], n)
            lang[say] = part["say"]
        names = lambda items: "List.of(%s)" % ", ".join(json.dumps(i) for i in items)
        parts.append("new BodySpec.Part(%sD, %sD, %sD, %sF, %sF, %sF, %s, %s, %s, %s)" % (
            *map(float, part["at"]), *map(float, part["size"]), float(part["health"]), json.dumps(part.get("stops", "")),
            names(part.get("cubes", [])), names([g.ref(i) for i in part.get("drops", [])]), json.dumps(say)))
    return ('        map.put("%s", new BodySpec(%sF, %sF, %sD, "%s", %sD, %sF, %sF,\n            %s,\n            List.of(%s)));\n' % (
        e["id"], float(b["size"][0]), float(b["size"][1]), float(b.get("fly", 0)),
        *(b.get("flight") or ("", 0)), float(b.get("shadow", b["size"][0] / 2)),
        float(b.get("guarded", 0.3)), boxmodel.java("enemies_table.py: " + e["id"], b["cubes"]), ",\n                ".join(parts)))


def paint(uid, base, p):
    if TEXTURES[base] is None:
        return machine(uid, p)
    img = g.minecraft_texture(TEXTURES[base]).convert("RGBA")
    if base == "ravager":
        return ravager(uid, img, p)
    parts = boxes(base)
    if parts is None:
        if "body" in p:
            img = g.recolour(img, [(0.0, p["body"][0]), (1.0, p["body"][1])])
        if "studs" in p:
            speckle(img, p["studs"], uid)
        return img
    head, torso, arm, leg = parts
    body = torso[0]
    if "body" in p:
        for box in [*torso, arm] + ([] if base in ILLAGERS else [head]):
            tint(img, box, p["body"])
    if "legs" in p:
        tint(img, leg, p["legs"])
    if "helmet" in p:
        x, y, w, h = head["top"]
        g.rect(img, x, y, x + w, y + h, p["helmet"])
        band(img, head, 0, 3, p["helmet"])
        band(img, head, 3, 2, p["helmet"], on=("side", "other", "back"))
    if "eyes" in p:
        x, y, w, _ = head["front"]
        row = 4 if base in ILLAGERS else 3 if base in ("zombie", "husk") else 4
        for dx in (1, 2, w - 3, w - 2):
            g.rect(img, x + dx, y + row, x + dx + 1, y + row + 1, p["eyes"])
    if "chest" in p:
        band(img, body, 0, 6, p["chest"])
    if "sash" in p:
        for face in ("front", "back"):
            x, y, w, _ = body[face]
            for i in range(w):
                g.rect(img, x + i, y + 1 + i, x + i + 1, y + 3 + i, p["sash"])
    if "belt" in p:
        band(img, body, 9, 2, p["belt"])
    if "shoulders" in p:
        band(img, arm, 0, 3, p["shoulders"])
    if "boots" in p:
        band(img, leg, 9, 3, p["boots"])
    if "studs" in p:
        x, y, w, _ = body["front"]
        for dx in (1, w - 2):
            for dy in (1, 4):
                g.rect(img, x + dx, y + dy, x + dx + 1, y + dy + 1, p["studs"])
    return img


def shield_texture(p):
    from PIL import Image
    plate = p.get("chest") or p.get("helmet") or (120, 126, 140)
    trim = p.get("sash") or p.get("belt") or (150, 36, 32)
    img = Image.new("RGBA", (64, 32))
    box = faces(0, 0, 14, 22, 2)
    for x, y, w, h in box.values():
        g.rect(img, x, y, x + w, y + h, g.shade(plate, 0.6))
    for name in ("front", "back"):
        x, y, w, h = box[name]
        g.rect(img, x, y, x + w, y + h, g.shade(plate, 1.25))
        g.rect(img, x + 1, y + 1, x + w - 1, y + h - 1, plate)
    x, y, w, h = box["front"]
    g.rect(img, x + 1, y + 9, x + w - 1, y + 12, trim)
    g.rect(img, x + w // 2 - 1, y + 1, x + w // 2 + 1, y + h - 1, trim)
    return img


def check_power(e, power):
    kind, args = power[0], power[1:]
    if kind == "below":
        if len(args) < 2 or args[1] in ("below", "shield", "resist", "front_armor", "thorns", "on_hit", "lifesteal",
                                         "arrows", "death_blast", "death_spawn"):
            sys.exit("%s: ('below', share, ticking power...) got %r" % (e["id"], power))
        check_power(e, args[1:])
        return
    if kind == "attack":
        if len(args) != 1 or not isinstance(args[0], dict):
            sys.exit("%s: ('attack', {...}) got %r" % (e["id"], power))
        return
    types = POWERS.get(kind)
    if types is None or len(args) != len(types) or not all(
            isinstance(a, str) if t == "s" else isinstance(a, int if t == "i" else (int, float)) for a, t in zip(args, types)):
        sys.exit("%s: bad power %r (see enemies_table.py)" % (e["id"], power))
    if kind == "shield" and e["base"] != "vindicator":
        sys.exit("%s: only a vindicator carries the shield" % e["id"])


def check(e):
    uid = e["id"]
    bad = set(e) - KEYS
    if bad:
        sys.exit("%s: unknown keys %s" % (uid, sorted(bad)))
    if e["base"] not in TEXTURES:
        sys.exit("%s: base %r is not one of %s" % (uid, e["base"], sorted(TEXTURES)))
    if set(e.get("paint", {})) - PAINT:
        sys.exit("%s: paint takes %s" % (uid, sorted(PAINT)))
    for power in e.get("does", []):
        check_power(e, power)
    if (e["base"] == "body") != ("body" in e):
        sys.exit("%s: a \"body\" and base \"body\" go together" % uid)
    if "body" in e:
        b = e["body"]
        if set(b) - BODY_KEYS or not {"size", "cubes", "colors"} <= set(b):
            sys.exit("%s: body needs size, cubes and colors; keys %s" % (uid, sorted(BODY_KEYS)))
        if "flight" in b and (b["flight"][0] not in ("run", "circle") or not b.get("fly")):
            sys.exit("%s: flight is (\"run\" | \"circle\", blocks) and needs a \"fly\" height" % uid)
        names = {c[0] for c in b["cubes"]}
        parts = b.get("parts", [])
        if len(parts) > 30:
            sys.exit("%s: at most 30 parts" % uid)
        for part in parts:
            if set(part) - PART_KEYS or not {"at", "size", "health"} <= set(part) or set(part.get("cubes", [])) - names:
                sys.exit("%s: a part needs at, size, health; keys %s; cubes are names of the body's cubes" % (uid, sorted(PART_KEYS)))


def java_value(v):
    if isinstance(v, str):
        return json.dumps(v)
    return repr(v) + ("D" if isinstance(v, float) else "")


def java_attack(where, a, lang, key):
    if set(a) - ATTACK_KEYS or a.get("shape") not in SHAPES or "size" not in a or "hit" not in a:
        acts.fail(where, "attack needs shape (%s), size and hit; keys %s" % (" ".join(sorted(SHAPES)), " ".join(sorted(ATTACK_KEYS))))
    for name in ("warn_sound", "sound", "particle"):
        if a.get(name) and ":" not in a[name]:
            acts.fail(where, "attack %s: write the full id" % name)
    shape, size = a["shape"], float(a["size"])
    reach = a.get("range", {"circle": size, "ring": size, "cone": size, "line": size}.get(shape, 24))
    return ('new AttackSpec("%s", %sD, %sD, %sD, %sD, %d, %sD, %d, %d, %sD, %sD, %s, %s, %s, %s, %s)' % (
        shape, size, float(a.get("inner", size / 2)), float(a.get("width", 2)), float(a.get("angle", 60)), a.get("count", 5),
        float(a.get("spread", 6)), round(a.get("warn", 1) * 20), round(a.get("every", 6) * 20), float(reach),
        float(a.get("min", 0)), str(a.get("hold", True)).lower(), json.dumps(a.get("warn_sound", "")),
        json.dumps(a.get("sound", "")), json.dumps(a.get("particle", "")), acts.java(where, a["hit"], lang, key)))


def all_powers(e, lang):
    """The "does" list plus what "phases" add: each phase's powers only below its health share, its text said once."""
    powers = list(e.get("does", []))
    for n, (share, say, does) in enumerate(e.get("phases", [])):
        if say:
            key = "%s.phase.%s.%d" % (M, e["id"], n)
            lang[key] = say
            powers.append(("phase", share, key))
        for power in does:
            if power[0] not in TICKING:
                acts.fail("enemies_table.py: " + e["id"], "a phase cannot hold %r" % power[0])
            powers.append(("below", share, *power))
    return powers


def java_power(e, power, lang):
    where = "enemies_table.py: " + e["id"]
    if power[0] == "below":
        return "MobSpec.p(\"below\", %s, %s)" % (java_value(power[1]), java_power(e, power[2:], lang).partition("(")[2][:-1])
    if power[0] == "attack":
        return 'MobSpec.p("attack", %s)' % java_attack(where, power[1], lang, "%s.attack.%s" % (M, e["id"]))
    return "MobSpec.p(%s)" % ", ".join(java_value(v) for v in power)


def java_line(e, lang):
    boss = "BossEvent.BossBarColor." + e["boss"].upper() if e.get("boss") else "null"
    powers = ", ".join(java_power(e, power, lang) for power in all_powers(e, lang))
    return ('        new MobSpec("%s", "%s", 0x%06X, 0x%06X, %s, %s, %s, %s, %s, %s, %d, %s, %s,\n            List.of(%s))' % (
        e["id"], e["base"], *e["egg"], float(e["health"]), float(e.get("armor", 0)), float(e.get("speed", 0)),
        float(e.get("damage", 0)), float(e.get("knockback", 0)), float(e.get("scale", 1)), e.get("xp", 40 if e.get("boss") else 0),
        json.dumps(e.get("holds", HOLDS.get(e["base"], ""))), boss, powers))


def drops(entries):
    pools = []
    for item, low, high, *chance in entries:
        pool = {"rolls": 1, "entries": [{"type": "minecraft:item", "name": g.ref(item) if ":" in item else "minecraft:" + item,
                                          "functions": [{"function": "minecraft:set_count", "count": {
                                              "type": "minecraft:uniform", "min": low, "max": high}}]}]}
        if chance:
            pool["conditions"] = [{"condition": "minecraft:killed_by_player"},
                                  {"condition": "minecraft:random_chance", "chance": chance[0]}]
        pools.append(pool)
    return {"type": "minecraft:entity", "pools": pools}


def write_enemy(owned, e):
    uid = e["id"]
    check(e)
    owned.new(uid, e, "entity.%s.%s" % (M, uid))
    texture = g.ASSETS / ("textures/entity/mobs/%s.png" % uid)
    g.save_texture("entity/mobs/" + uid, boxmodel.paint("enemies_table.py: " + uid, uid, e["body"]["cubes"], e["body"]["colors"])
                   if "body" in e else paint(uid, e["base"], e.get("paint", {})))
    owned.file(texture)
    if e["base"] == "bogged":
        over = g.minecraft_texture("entity/skeleton/bogged_overlay").convert("RGBA")
        ramp = e.get("paint", {}).get("body")
        if ramp:
            over = g.recolour(over, [(0.0, ramp[0]), (1.0, ramp[1])])
        g.save_texture("entity/mobs/%s_overlay" % uid, over)
        owned.file(g.ASSETS / ("textures/entity/mobs/%s_overlay.png" % uid))
    if any(p[0] == "shield" for p in e.get("does", [])):
        g.save_texture("entity/mobs/%s_shield" % uid, shield_texture(e.get("paint", {})))
        owned.file(g.ASSETS / ("textures/entity/mobs/%s_shield.png" % uid))
    table = g.DATA / ("loot_table/entities/%s.json" % uid)
    g.write_json(table, drops(e.get("loot", [])))
    model = g.ASSETS / ("models/item/%s_spawn_egg.json" % uid)
    g.write_json(model, {"parent": "minecraft:item/template_spawn_egg"})
    owned.file(table, model)
    for tag in ENTITY_TAGS[e["base"]]:
        path = "minecraft:entity_type/" + tag
        g.tag(path, [uid])
        owned.tag(path, uid)
    if e["base"] in ("walker", "turret", "drone") or e.get("machine"):
        path = "%s:entity_type/war_machines" % M
        g.tag(path, [uid])
        owned.tag(path, uid)
    owned.lang({"entity.%s.%s" % (M, uid): e["name"], "item.%s.%s_spawn_egg" % (M, uid): e["name"] + " Spawn Egg",
                **g.info(uid + "_spawn_egg", e["about"])})


def main():
    owned = Owned(HERE / "generated_enemies.json", __file__)
    rows, bodies = [], []
    for e in ENEMIES:
        write_enemy(owned, e)
        lang = {}
        rows.append(java_line(e, lang))
        if "body" in e:
            bodies.append(body_line(e, lang))
        if lang:
            owned.lang(lang)
    lines = ",\n".join(rows)
    uses = "".join("import com.more_recipes.even_more_recipes.acts.Act;\n" for _ in [0] if "Act.a(" in lines)
    JAVA.write_text("package com.more_recipes.even_more_recipes.mobkit;\n\n" + uses + "import java.util.List;\n"
                    "import net.minecraft.world.BossEvent;\n\n"
                    "/** Written by tools/tables/gen_enemies.py from enemies_table.py; do not edit. */\n"
                    "public final class GeneratedMobs {\n    public static final List<MobSpec> MOBS = List.of(%s);\n\n"
                    "    private GeneratedMobs() {\n    }\n}\n" % ("\n" + lines if ENEMIES else ""), encoding="utf-8")
    (JAVA.parent / "GeneratedBodies.java").write_text(
        "package com.more_recipes.even_more_recipes.mobkit;\n\nimport java.util.HashMap;\n"
        + ("import java.util.List;\n" if bodies else "") + "import java.util.Map;\n\n"
        "/** Written by tools/tables/gen_enemies.py from enemies_table.py; do not edit. */\n"
        "public final class GeneratedBodies {\n    public static final Map<String, BodySpec> BODIES = new HashMap<>();\n\n"
        "    static {\n        Map<String, BodySpec> map = BODIES;\n%s    }\n\n    private GeneratedBodies() {\n    }\n}\n" % "".join(bodies),
        encoding="utf-8")
    g.lang({"entity.%s.mob_lob" % M: "Thrown Charge"})
    gone = owned.finish()
    print("%d enemies, %d removed" % (len(ENEMIES), gone))


if __name__ == "__main__":
    main()

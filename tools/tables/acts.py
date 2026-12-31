"""
Action lists: what a trigger block does (triggers_table.py), what an enemy's "attack" does (enemies_table.py) and what an item
does on hit, held, worn, eaten ("hooks" in gear/weapons/gun_mods/foods). One vocabulary, run by acts/Acts.java.
Ids are full ("minecraft:poison"); level counts from 0 (0 is I); times in seconds.

  ON WHOEVER IT HITS (the players in reach, the victim, the eater)
    ("arc", reach, hp, how many)  lightning jumps from the one hit to other hostile mobs
    ("damage", hp)  ("damage", hp, "freeze" | "fire" | "explosion" | "magic" | "owner": counts as the wielder's kill)
    ("effect", effect id, seconds, level)   ("cure", effect id)
    ("fire", seconds)  ("chill", seconds: frozen solid)  ("douse",)
    ("knock", "away" | "toward" | "up", strength)
    ("bonus", "#entity type tag", extra damage)
    ("ground", seconds: a flyer is dragged out of the sky)
    ("say", "Text over the hotbar")   ("advancement", "tree/id" of ours)
  ON THE ONE WHO DID IT (the mob, the wielder)
    ("self_effect", effect id, seconds, level)  ("heal", hp)  ("feed", food points)
  AT THE SPOT
    ("flyers", radius, [actions])   the list on every hostile flyer that near the spot (tag createevenmorerecipes:flyers)
    ("burst", radius, [actions])   the list on every hostile mob round the first one hit
    ("siege_warning",)   a village siege near: tells the players which side the wave comes from, with a bell and a trail
    ("sound", sound id)  ("sound", id, volume, pitch)   ("particles", particle id, count)   (a particle without data)
    ("allies", "#entity type tag", effect id, seconds, level, reach)   the effect to every such mob that near
    ("summon", entity id, count)   ("explode", power: hurts, breaks nothing)   ("cloud", effect id, radius, seconds)
    ("blocks", "from id" | "#block tag", "to id", reach)    swaps them and the ones touching them; "minecraft:air" breaks
        (from or to water: a tide, up to 4096 blocks, waterlogged blocks drained too; drain to "minecraft:light" to refill later)
    ("drop", item id, count)  ("drop", item id, count, chance)   ("loot", loot table id)
  ("chance", 0.25, [actions])   the list only that often

  ABILITIES (the wielder, mostly from a "use" or "death" hook)
    ("guard", entity id, count, seconds)   allies that follow and fight for the wielder (no drops; at most 3 at a time;
                                           mobs with goals: zombies, skeletons, golems, vex, ours; not brain mobs like breezes)
    ("fangs", length)   a line of Evoker Fangs where they look    ("ward", radius)   throws mobs back, then resistance
    ("dash", strength)  a lunge the way they look                ("blink", blocks)   a short teleport forward
    ("near", radius, [actions])   the list on every hostile mob that near the spot
    ("aim", range, [actions])     the list on the hostile mob they look at
    ("cooldown", seconds)         first in a "use" list: that long before the item works again
"""
import json

# name -> the types of its values; "?" starts the optional ones. s text, n number, i whole number, a action list
SIGS = {"arc": "nni", "damage": "n?s", "effect": "sii", "cure": "s", "fire": "i", "chill": "i", "douse": "", "knock": "sn", "bonus": "sn",
        "say": "s", "advancement": "s", "self_effect": "sii", "heal": "n", "feed": "i", "sound": "s?nn", "particles": "si",
        "summon": "si", "guard": "sii", "fangs": "i", "ward": "i", "dash": "n", "blink": "i", "near": "na", "aim": "na",
        "cooldown": "n", "flyers": "na", "burst": "na", "ground": "i", "siege_warning": "", "allies": "ssiii", "explode": "n", "cloud": "sni", "blocks": "ssi", "drop": "si?n", "loot": "s", "chance": "na"}
NEEDS_ID = {"allies", "guard", "effect", "cure", "self_effect", "sound", "particles", "summon", "cloud", "blocks", "drop", "loot"}
_TYPES = {"s": str, "n": (int, float), "i": int, "a": list}


def fail(where, text):
    raise SystemExit("%s: %s" % (where, text))


def check(where, act):
    if not isinstance(act, tuple) or not act or act[0] not in SIGS:
        fail(where, "unknown action %r (see tools/tables/acts.py)" % (act,))
    name, args = act[0], act[1:]
    need, _, extra = SIGS[name].partition("?")
    kinds = need + extra
    if not len(need) <= len(args) <= len(kinds):
        fail(where, "%r takes %s values" % (name, len(need) if not extra else "%d to %d" % (len(need), len(kinds))))
    for value, kind in zip(args, kinds):
        if not isinstance(value, _TYPES[kind]) or isinstance(value, bool):
            fail(where, "%r: wrong value %r" % (name, value))
    if name in NEEDS_ID and ":" not in args[0]:
        fail(where, "%r: write the full id, not %r" % (name, args[0]))
    if name == "knock" and args[0] not in ("away", "toward", "up"):
        fail(where, "knock is away, toward or up")


def number(value, kind):
    return repr(float(value)) + "D" if kind == "n" else str(value)


def java(where, acts, lang, key):
    """The Java of a list of actions. "say" texts go into `lang` under keys starting with `key`."""
    lines = []
    for act in acts:
        check(where, act)
        name, args = act[0], list(act[1:])
        if name == "say":
            entry = "%s.say%d" % (key, sum(k.startswith(key + ".say") for k in lang))
            lang[entry], args = args[0], [entry]
        values = []
        for value, kind in zip(args, SIGS[name].replace("?", "")):
            if kind == "a":
                values.append(java(where, value, lang, key))
            else:
                values.append(json.dumps(value) if kind == "s" else number(value, kind))
        lines.append("Act.a(%s)" % ", ".join([json.dumps(name), *values]))
    return "List.of(%s)" % ", ".join(lines)

"""Shared helpers for NEW generators. This docstring is the manual: import from here instead of copying an older script.

    import sys; from pathlib import Path; sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
    import genlib as g

Names: a bare id is ours ("flour"), "ns:id" is kept ("minecraft:sugar"), "#ns:tag" is an item tag.

Paths    g.ROOT, g.ASSETS, g.DATA (our data), g.RES_DATA (all namespaces), g.RECIPES, g.JAVA (our source package), g.MOD
JSON     g.write_json(path, obj)
Recipes  g.ref(id), g.ing(spec), g.out(id, count=1, chance=None), g.fluid(id_or_#tag, mb), g.fluid_out(id, mb)
         g.processing(kind, path, ingredients, results, time=None, heat=None) -> recipe/<path>.json. kind: ours ("baking") or
           "create:mixing". ingredients/results: specs, or dicts from fluid()/out(); a result may be (id, count).
         g.shaped(path, pattern, key, result, count=1, category="misc"), g.shapeless(path, ingredients, result, count=1)
         g.stonecutting(path, source, result, count=1)
Blocks   g.loot(block, kind="self"|"slab"), g.cube_blockstate(block), g.facing_blockstate(block) (model
           block/<id>/block, turned by horizontal `facing`), g.block_item(block, model=None), g.flat_item(id, texture=None)
Tags     g.tag(path, ids) appends to tags, path like "minecraft:block/mineable/pickaxe" or "item/foods" (ours);
         g.own_tag(path, ids) replaces a tag file this generator owns
Lang     g.lang({key: text}) once per run, g.tooltip(key, summary, (condition, behaviour), ...) -> dict for it
Advance  g.advancement("oil_expansion/tyred_out", icon, parent, title, description, items=None, every=False, frame="task")
           -> dict for g.lang(). Done on holding any of `items` (every=True: all of them; default: the icon)
Machine  g.machine(id, name, elements, textures, compressed_textures, pattern, key, ...) -> dict for g.lang(). Everything but
           the Java and the Supercompressed tier of a machine and its Compressed version: see its docstring.
Info     g.info(id, text) -> dict for g.lang(): the item's JEI page (no Java needed)
Art      g.box, g.write_model, g.child_model, g.create_texture, g.minecraft_texture, g.recolour, g.save_texture, g.save_png
           (all from tools/workshop/workshop_common.py), and g.shade, g.rect, g.pixels, g.noise, g.plate, g.item_shape, g.casing,
           g.ribbed, g.MACHINE_SHAPES, g.ITEM_SHAPES, g.METALS (tools/art.py: its docstring says what each draws)
"""

import contextlib
import io
import json
import sys
from pathlib import Path

from PIL import Image

TOOLS = Path(__file__).resolve().parent
sys.path[:0] = [str(TOOLS), str(TOOLS / "workshop")]
import lang_add  # noqa: E402
import tag_add  # noqa: E402
from art import (ITEM_SHAPES, MACHINE_SHAPES, MECHANISM, METALS, PARTS, SUPER_LINE, casing, item_shape, noise, pixels, plate, rect, ribbed, shade)  # noqa: E402,F401
from workshop_common import (ASSETS, MOD, ROOT, box, child_model, create_texture, minecraft_texture, recolour,  # noqa: E402,F401
                             save_png, save_texture, write_model)

RES_DATA = ROOT / "src/main/resources/data"
DATA = RES_DATA / MOD
RECIPES = DATA / "recipe"
JAVA = ROOT / "src/main/java/com/more_recipes/even_more_recipes"


def write_json(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")


# ---- Recipes --------------------------------------------------------------------------------------------------------

def ref(name):
    return name if ":" in name else "%s:%s" % (MOD, name)


def ing(spec):
    if isinstance(spec, dict):
        return spec
    return {"tag": spec[1:]} if spec.startswith("#") else {"item": ref(spec)}


def out(name, count=1, chance=None):
    result = {"id": ref(name)}
    if count != 1:
        result["count"] = count
    if chance is not None:
        result["chance"] = chance
    return result


def fluid(name, mb):
    if name.startswith("#"):
        return {"type": "neoforge:tag", "tag": name[1:], "amount": mb}
    return {"type": "neoforge:single", "fluid": ref(name), "amount": mb}


def fluid_out(name, mb):
    return {"id": ref(name), "amount": mb}


def processing(kind, path, ingredients, results, time=None, heat=None):
    recipe = {"type": ref(kind)}
    if heat:
        recipe["heat_requirement"] = heat
    if time:
        recipe["processing_time"] = time
    recipe["ingredients"] = [ing(i) for i in ingredients]
    recipe["results"] = [r if isinstance(r, dict) else out(*r) if isinstance(r, tuple) else out(r) for r in results]
    write_json(RECIPES / (path + ".json"), recipe)


def shaped(path, pattern, key, result, count=1, category="misc"):
    write_json(RECIPES / (path + ".json"), {
        "type": "minecraft:crafting_shaped", "category": category, "pattern": pattern,
        "key": {k: ing(v) for k, v in key.items()}, "result": {"count": count, "id": ref(result)}})


def shapeless(path, ingredients, result, count=1, category="misc"):
    write_json(RECIPES / (path + ".json"), {
        "type": "minecraft:crafting_shapeless", "category": category,
        "ingredients": [ing(i) for i in ingredients], "result": {"count": count, "id": ref(result)}})


def stonecutting(path, source, result, count=1):
    write_json(RECIPES / (path + ".json"), {
        "type": "minecraft:stonecutting", "ingredient": ing(source), "result": {"count": count, "id": ref(result)}})


# ---- Blocks and items -----------------------------------------------------------------------------------------------

def loot(block, kind="self"):
    entry = {"type": "minecraft:item", "name": ref(block)}
    if kind == "slab":
        entry["functions"] = [
            {"function": "minecraft:set_count", "count": 2.0, "add": False, "conditions": [{
                "condition": "minecraft:block_state_property", "block": ref(block), "properties": {"type": "double"}}]},
            {"function": "minecraft:explosion_decay"}]
    write_json(DATA / ("loot_table/blocks/%s.json" % block), {
        "type": "minecraft:block",
        "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [entry],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}],
        "random_sequence": "%s:blocks/%s" % (MOD, block)})


def cube_blockstate(block):
    write_json(ASSETS / ("blockstates/%s.json" % block), {"variants": {"": {"model": "%s:block/%s/block" % (MOD, block)}}})


def facing_blockstate(block):
    model = "%s:block/%s/block" % (MOD, block)
    write_json(ASSETS / ("blockstates/%s.json" % block), {"variants": {
        "facing=%s" % side: {"model": model, "y": y} if y else {"model": model}
        for side, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})


def block_item(block, model=None):
    write_json(ASSETS / ("models/item/%s.json" % block), {"parent": model or "%s:block/%s/block" % (MOD, block)})


def flat_item(name, texture=None):
    write_json(ASSETS / ("models/item/%s.json" % name), {
        "parent": "minecraft:item/generated", "textures": {"layer0": texture or "%s:item/%s" % (MOD, name)}})


# ---- Tags and lang --------------------------------------------------------------------------------------------------

def _tag_path(path):
    namespace, _, rest = path.rpartition(":")
    return RES_DATA / (namespace or MOD) / "tags" / (rest + ".json")


def tag(path, ids):
    target = _tag_path(path)
    if not target.exists():
        write_json(target, {"values": []})
    with contextlib.redirect_stdout(io.StringIO()):
        tag_add.main([str(target), *map(ref, ids)])


def own_tag(path, ids):
    write_json(_tag_path(path), {"values": [ref(i) for i in ids]})


def tooltip(key, summary, *pairs):
    """tooltip("block.createevenmorerecipes.x", "What it is.", ("When powered", "Does this."))"""
    entries = {key + ".tooltip.summary": summary}
    for n, (condition, behaviour) in enumerate(pairs, 1):
        entries["%s.tooltip.condition%d" % (key, n)] = condition
        entries["%s.tooltip.behaviour%d" % (key, n)] = behaviour
    return entries


def info(item, text):
    """The JEI info page of one of our items (AutoInfoJEI). compressed_ / supercompressed_ items without a page share it."""
    return {"%s.info.item.%s" % (MOD, item): text}


def metal_gear(metal, form="gears"):
    """The ingredient of a metal's gears (or "bolts") in a recipe; a metal without them gives its rods (art.PARTS)."""
    return "#%s:gated/%s/%s" % (MOD, PARTS.get(metal, form), metal)


def metal_mechanism(metal):
    """The mechanism of a metal's table blocks, unless the entry names one."""
    return MECHANISM.get(metal, "thermal_mechanism")


# ---- Machines -------------------------------------------------------------------------------------------------------

def _texture_image(path):
    namespace, _, name = path.rpartition(":")
    if namespace == "create":
        return create_texture(name)
    if namespace == "minecraft":
        return minecraft_texture(name)
    return Image.open(ASSETS / ("textures/%s.png" % name)).convert("RGBA")


def machine(name, title, elements, textures, compressed_textures, pattern, key, sheet="cast_iron", compressed_key=None,
            recipe=None, info_text=None, summary=None, compressed_summary=None, tips=(), path="crafting", facing=False):
    """Writes a machine and its Compressed version: models, blockstates, item models, loot, pickaxe tag and both crafting
    recipes. Returns the lang entries (names, tooltips, JEI title and page) for lang().

    elements             model boxes from box(), using "#key" of `textures`
    textures             {"side": "block/x/side", ...}; "create:block/..." and "minecraft:block/..." work too. Save ours first
    compressed_textures  the keys that differ, or a recolour() ramp: recoloured copies go to block/compressed_<name>/<key>.
                         None: no Compressed version, only the plain block (any BlockKit block)
    pattern, key         crafting of the plain machine (recipe/<path>/<name>.json)
    sheet                a metal of METALS: the Compressed recipe is GMG / SBS / GSG with that metal's gears (G, metal_gear()) and Sheet
                         Blocks (S), its mechanism (M, metal_mechanism()) and the plain machine (B). compressed_key overrides letters
    recipe               (recipe type, "JEI Title") of a MachineKit machine; its page is then info.machine.<name>
    tips                 (condition, behaviour) pairs of both tooltips; facing=True for a block with horizontal `facing`

    A MachineKit machine still needs `python3 tools/supercompressed/gen_supercompressed.py` afterwards."""
    if sheet not in METALS:
        raise ValueError("%s: sheet must be one of %s (it picks the Supercompressed metal)" % (name, " ".join(METALS)))
    twin = "compressed_" + name
    tiers = [name] if compressed_textures is None else [name, twin]
    if compressed_textures is None:
        compressed_textures = {}
    elif not isinstance(compressed_textures, dict):
        ramp, compressed_textures = compressed_textures, {}
        for slot, texture in textures.items():
            compressed_textures[slot] = "block/%s/%s" % (twin, slot)
            save_texture(compressed_textures[slot], recolour(_texture_image(texture), ramp))
    unknown = set(compressed_textures) - set(textures)
    if unknown:
        raise ValueError("%s: compressed_textures has keys the model lacks: %s" % (name, sorted(unknown)))
    first = next(iter(textures))
    plain = {"particle": ref(textures.get("particle", textures[first])), **{k: ref(v) for k, v in textures.items()}}
    strong = {k: ref(v) for k, v in compressed_textures.items()}
    if "particle" not in textures and first in strong:
        strong["particle"] = strong[first]
    write_model("block/%s/block" % name, {"parent": "minecraft:block/block", "textures": plain, "elements": elements})
    if twin in tiers:
        write_model("block/%s/block" % twin, child_model("%s:block/%s/block" % (MOD, name), strong))
    for block in tiers:
        (facing_blockstate if facing else cube_blockstate)(block)
        block_item(block)
        loot(block)
    tag("minecraft:block/mineable/pickaxe", tiers)
    shaped("%s/%s" % (path, name), pattern, key, name)
    if twin in tiers:
        shaped("%s/%s" % (path, twin), ["GMG", "SBS", "GSG"], {
            "G": metal_gear(sheet), "M": metal_mechanism(sheet), "S": sheet + "_sheet_block", "B": name,
            **(compressed_key or {})}, twin)

    block = "block.%s." % MOD
    entries = {block + name: title}
    if summary:
        entries.update(tooltip(block + name, summary, *tips))
    if twin in tiers:
        entries[block + twin] = "Compressed " + title
    if twin in tiers and summary:
        entries.update(tooltip(block + twin, compressed_summary or "A _2x faster_ %s." % title, *tips))
    if recipe:
        entries["%s.recipe.%s" % (MOD, recipe[0])] = recipe[1]
    if info_text:
        entries.update({"%s.info.machine.%s" % (MOD, name): info_text} if recipe else info(name, info_text))
    return entries


def advancement(path, icon, parent, title, description, items=None, every=False, frame="task"):
    """Writes advancement/<path>.json (own the item(s): any of them, or all with every=True) and returns its two lang entries.
    items: item ids or "#tags", default the icon. Custom triggers, placed blocks and item components: write the JSON yourself."""
    key = "advancements.%s.%s." % (MOD, path.replace("/", "."))
    names = [ref(i) for i in ([icon] if items is None else items)]
    if not names:
        raise ValueError("%s: an advancement needs at least one item" % path)
    if frame not in ("task", "goal", "challenge"):
        raise ValueError("%s: unknown frame %r" % (path, frame))
    criteria = ["done"] if len(names) == 1 else [n.lstrip("#").split(":")[-1].replace("/", "_") for n in names]
    if len(set(criteria)) != len(criteria):
        raise ValueError("%s: two items share a criterion name" % path)
    write_json(DATA / ("advancement/%s.json" % path), {
        "display": {"icon": {"id": ref(icon)}, "title": {"translate": key + "title"},
                    "description": {"translate": key + "description"}, "frame": frame, "show_toast": True,
                    "announce_to_chat": True, "hidden": False},
        "parent": ref(parent),
        "criteria": {c: {"trigger": "minecraft:inventory_changed",
                         "conditions": {"items": [{"items": n if n.startswith("#") else [n]}]}}
                     for c, n in zip(criteria, names)},
        "requirements": [[c] for c in criteria] if every else [criteria]})
    return {key + "title": title, key + "description": description}


def lang(entries, remove=()):
    args = ["%s=%s" % pair for pair in entries.items()]
    if remove:
        args += ["--rm", *remove]
    if args:
        lang_add.main(args)

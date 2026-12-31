#!/usr/bin/env python3
"""Standard machine Ponder scenes from one entry each (ponder_table.py; machines_table.py machines are included).

    python3 tools/tables/gen_machine_ponder.py

Writes workshop/ponder/scenes/GeneratedMachineScenes.java: one full scene method per machine (tools/gen_ponder_lang.py reads the
texts from the source, so they cannot come from a shared helper) plus their registration. When that file changed it also runs
gen_ponder_structures.py and gen_ponder_lang.py, which write the structures and the texts.
"""

import json
import re
import subprocess
import sys
from types import SimpleNamespace

from tables_common import g, names, parse
from ponder_scenes import all_engines, all_scenes, all_steps
import ponder_power

JAVA = g.JAVA / "workshop/ponder/scenes/GeneratedMachineScenes.java"


def q(text):
    return json.dumps(text, ensure_ascii=False)


def camel(name):
    head, *rest = name.split("_")
    return head + "".join(w.capitalize() for w in rest)


def tagged(name):
    """"#ns:tag" stays a tag (the scene shows its first entry, looked up in the game); a bare id or tag is ours."""
    return "#" + g.ref(name[1:]) if name.startswith("#") else g.ref(name)


def stack(spec):
    count, _, name = parse(spec)
    return 'item("%s", %d)' % (tagged(name), count)


def fluid(spec):
    return 'fluid("%s", %d)' % (tagged(spec[0]), spec[1])


def helper(methods, what, kind, new, registry, first):
    """The `item` or `fluid` method of the scenes; it reads tags only when a scene names one."""
    by_tag = """        if (id.startsWith("#"))
            return BuiltInRegistries.%s.getTag(TagKey.create(Registries.%s, ResourceLocation.parse(id.substring(1))))
                .flatMap(tag -> tag.stream()%s.findFirst())
                .map(holder -> new %s(holder.value(), %s)).orElse(%s.EMPTY);
""" % (registry, registry, first, kind, new, kind) if '%s("#' % what in methods else ""
    return """
    private static %s %s(String id, int %s) {
%s        return new %s(BuiltInRegistries.%s.get(ResourceLocation.parse(id)), %s);
    }
""" % (kind, what, new, by_tag, kind, registry, new)


def text(at, words, ticks=None, colour=None):
    ticks = ticks or max(60, 20 + len(words) * 4 // 5)
    colour = "\n            .colored(PonderPalette.%s)" % colour if colour else ""
    return """        scene.overlay().showText(%d)
            .attachKeyFrame()
            .placeNearTarget()%s
            .pointAt(%s)
            .text(%s);
        scene.idle(%d);
""" % (ticks, colour, at, q(words), ticks + 10)


def scene(s, blocks):
    uid, top, heat = s["id"], "util.vector().topOf(machinePos)", s.get("heat")
    y = 2 if heat else 1

    def shown(x, z):
        """A fluid tank, with the casing it stands on in a heated scene."""
        return "util.select().fromTo(%d, 1, %d, %d, %d, %d)" % (x, z, x, y, z)
    name = blocks["block.%s.%s" % (g.MOD, uid)]
    out = """    public static void %s(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("%s", %s);
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos machinePos = util.grid().at(1, @Y@, 2);
        Selection kinetics = util.select().position(1, @M@, 2).add(util.select().position(machinePos));

        scene.idle(10);
@H@        scene.world().showSection(util.select().position(machinePos), Direction.DOWN);
        scene.idle(10);
@T@        scene.world().setKineticSpeed(kinetics, 32);
""".replace("@Y@", str(y)).replace("@M@", "3" if heat else "0").replace("@H@", """        scene.world().showSection(util.select().position(1, 1, 2), Direction.DOWN);
        scene.idle(5);
""" if heat else "").replace("@T@", """        scene.world().showSection(util.select().position(1, 3, 2), Direction.DOWN);
        scene.idle(10);
""" if heat else "") % (camel(uid), uid, q(s["title"])) + text(top, s["intro"])
    if heat:
        out += "\n" + text("util.vector().blockSurface(util.grid().at(1, 1, 2), Direction.WEST)",
                           "The Extreme Blaze Burner below gives Ultra heat. Without it the machine waits." if heat == "ultra" else
                           "The Blaze Burner below gives the heat. Without enough of it the machine waits.")
    if s.get("cold"):
        out += """
        scene.world().showSection(util.select().position(0, %d, 2), Direction.EAST);
        scene.idle(10);
""" % y + text("util.vector().topOf(0, %d, 2)" % y, "A Cold Plate on any side gives the cold. Recipes say how cold it must be.")
    for key, var, z, pipe_z, side, words in (
            ("fluid", "supplyPos", 4, 3, "NORTH", "Pipe the fluid in from any side but %s." % ("the top" if heat else "the bottom")),
            ("second_fluid", "secondPos", 0, 1, "SOUTH", "The second fluid has a tank of its own inside.")):
        if not s.get(key):
            continue
        out += """
        BlockPos %s = util.grid().at(1, %d, %d);
        scene.world().showSection(%s, Direction.DOWN);
        WorkshopSceneKit.tank(scene, %s, %s);
        scene.idle(5);
        scene.world().showSection(util.select().position(1, %d, %d), Direction.%s);
        scene.idle(10);
""" % (var, y, z, shown(1, z), var, fluid(s[key]), y, pipe_z, side)
        if key == "fluid":
            out += "        WorkshopSceneKit.setInputFluid(scene, machinePos, %s);\n" % fluid(s[key])
        out += text("util.vector().centerOf(1, %d, %d)" % (y, pipe_z), words)
    if s["item"]:
        out += """
        scene.overlay().showControls(%s, Pointing.DOWN, 40).rightClick().withItem(%s);
        scene.idle(10);
        WorkshopSceneKit.input(scene, machinePos, 0, %s);
        WorkshopSceneKit.machineState(scene, machinePos, State.RUNNING);
""" % (top, stack(s["item"]), stack(s["item"])) + text(top, "Click it with items, %sor feed it with belts, funnels and arms." % ("" if heat else "drop them on top, "))
    else:
        out += "        WorkshopSceneKit.machineState(scene, machinePos, State.RUNNING);\n        scene.idle(20);\n"
    if s["result"]:
        out += """
        WorkshopSceneKit.output(scene, machinePos, 0, %s);
        scene.overlay().showControls(util.vector().blockSurface(machinePos, Direction.WEST), Pointing.LEFT, 40).withItem(%s);
        scene.idle(10);
""" % (stack(s["result"]), stack(s["result"])) + text("util.vector().blockSurface(machinePos, Direction.WEST)",
                                                        "Take the results with an empty hand, or pull them out with funnels and arms.")
    if s["fluid_result"]:
        out += """
        BlockPos drainPos = util.grid().at(3, %d, 2);
        scene.world().showSection(util.select().position(2, %d, 2), Direction.WEST);
        scene.idle(5);
        scene.world().showSection(%s, Direction.DOWN);
        scene.idle(10);
        WorkshopSceneKit.tank(scene, drainPos, %s);
""" % (y, y, shown(3, 2), fluid(s["fluid_result"])) + text("util.vector().centerOf(2, %d, 2)" % y, "The fluid it makes waits in a tank inside: pipe it out.")
    out += "\n" + text(top, "Recipe times are counted at 16 RPM: faster shafts work faster. It needs %g stress units per RPM." % s["stress"],
                       colour="FAST")
    for words in s.get("extra") or ():
        out += "\n" + text(top, words)
    compressed = "compressed_" + uid
    if s.get("compressed") is not False:
        if "block.%s.%s" % (g.MOD, compressed) not in blocks:
            sys.exit("%s has no Compressed version: set \"compressed\": False" % uid)
        out += """
        scene.world().setBlock(machinePos, block("%s").defaultBlockState(), true);
        scene.world().setKineticSpeed(kinetics, 32);
        WorkshopSceneKit.machineState(scene, machinePos, State.RUNNING);
        scene.idle(10);
""" % g.ref(compressed) + text(top, s.get("compressed") or "The Compressed %s works twice as fast on bigger batches, for 8x the stress." % name)
    return out + "        scene.markAsFinished();\n    }\n"


def engine_scene(e):
    """The engine on its fuel, its shaft turning a cogwheel, what it leaves, the redstone stop, the Compressed version."""
    y = 1 if e["free"] in (None, "wind") else 2
    out = """    public static void %s(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("%s", %s);
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos enginePos = util.grid().at(2, %d, 1);
        Selection engine = util.select().position(enginePos);
        Selection shafts = util.select().fromTo(2, %d, 2, 2, %d, 3);

        scene.idle(10);
""" % (camel(e["id"]), e["id"], q(e["title"]), y, y, y)
    if y == 2:
        out += "        scene.world().showSection(util.select().position(2, 1, 1), Direction.DOWN);\n        scene.idle(5);\n"
    top = "util.vector().topOf(enginePos)"
    out += """        scene.world().showSection(engine, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(shafts, Direction.DOWN);
        scene.idle(10);
""" + text(top, "The %s: %s" % (e["name"], e["info"]))
    if e["fluid"]:
        out += """
        BlockPos supplyPos = util.grid().at(0, %d, 1);
        scene.world().showSection(util.select().fromTo(0, 1, 1, 0, %d, 1), Direction.DOWN);
        WorkshopSceneKit.tank(scene, supplyPos, %s);
        scene.world().showSection(util.select().position(1, %d, 1), Direction.EAST);
        scene.idle(10);
""" % (y, y, fluid((e["fluid"], 4000)), y) + text("util.vector().centerOf(1, %d, 1)" % y, "Pipe its fuel in from any side.")
    if e["item"]:
        out += """
        scene.overlay().showControls(%s, Pointing.DOWN, 40).rightClick().withItem(%s);
        scene.idle(10);
""" % (top, stack(e["item"])) + text(top, "Click it with fuel, or feed it with funnels, belts and arms.")
    out += """
        scene.world().modifyBlock(enginePos, state -> state.setValue(BlockStateProperties.LIT, true), false);
        scene.world().setKineticSpeed(engine, %d);
        scene.world().setKineticSpeed(shafts, %d);
""" % (e["rpm"], e["rpm"])
    words = {"heat": "It runs on the heat of the burner below. Superheated, it turns twice as fast.",
             "wind": "It needs open sky. The higher it stands, the faster it turns, and rain and storms help.",
             "water": "It runs on the water below: flowing water gives full speed, still water half.",
             "submerged": "Sink it: water on four of its five other sides. A current, a river or the ocean gives full speed."}.get(e["free"])
    if words:
        out += text(top if y == 1 else "util.vector().blockSurface(util.grid().at(2, 1, 1), Direction.WEST)", words)
    out += "\n" + text("util.vector().centerOf(2, %d, 2)" % y, "The shaft at its back gives %g stress units per RPM at up to %d RPM."
                        % (e["su"], e["rpm"] * (2 if e["free"] == "heat" else 1)), colour="FAST")
    for key, words in (("exhaust", "It gives off a fluid while it burns. Pipe it away: with a full tank the engine stops."),
                       ("ash", "Some of its fuel leaves something behind. Take it out with a funnel, or the engine stops when it is full.")):
        if e[key]:
            out += "\n" + text(top, words)
    out += """
        scene.world().modifyBlock(enginePos, state -> state.setValue(BlockStateProperties.LIT, false), false);
        scene.world().setKineticSpeed(engine, 0);
        scene.world().setKineticSpeed(shafts, 0);
""" + text(top, "A redstone signal stops it%s." % (" and keeps the fuel" if e["item"] or e["fluid"] else ""), colour="RED") + """
        scene.world().setBlock(enginePos, block("%s").defaultBlockState().setValue(BlockStateProperties.LIT, true), true);
        scene.world().setKineticSpeed(engine, %d);
        scene.world().setKineticSpeed(shafts, %d);
        scene.idle(10);
""" % (g.ref("compressed_" + e["id"]), e["rpm"], e["rpm"]) + text(top, "The Compressed %s gives 4x the stress units for 4x the fuel." % e["name"]
                                                                  if e["item"] or e["fluid"] else "The Compressed %s gives 4x the stress units." % e["name"])
    return out + "        scene.markAsFinished();\n    }\n"


COLOURS = {"red": "RED", "green": "GREEN", "blue": "BLUE", "fast": "FAST", "input": "INPUT", "output": "OUTPUT"}


def steps_scene(e):
    """A scene of scenes_table.py, step by step."""
    def pos(at):
        return "util.grid().at(%d, %d, %d)" % tuple(at)

    def where(at):
        return "util.select().fromTo(%d, %d, %d, %d, %d, %d)" % (*at[0], *at[1]) if isinstance(at[0], tuple) else "util.select().position(%d, %d, %d)" % tuple(at)

    def middle(at):
        return "util.vector().centerOf(%s)" % pos(at)

    out = """    public static void %s(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("%s", %s);
        scene.configureBasePlate(0, 0, %d);
%s        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
""" % (camel(e["id"]), e["id"], q(e["title"]), e["size"],
           "        scene.scaleSceneView(%.2ff);\n" % (8 / e["size"]) if e["size"] > 9 else "")
    for kind, *a in e["steps"]:
        if kind in ("show", "hide"):
            side = a[1].upper() if len(a) > 1 else "DOWN" if kind == "show" else "UP"
            out += "        scene.world().%sSection(%s, Direction.%s);\n        scene.idle(%d);\n" % (kind, where(a[0]), side, 10 if kind == "show" else 15)
        elif kind == "text":
            out += text(middle(a[0]), a[1], colour=COLOURS[a[2]] if len(a) > 2 else None)
        elif kind == "layers":
            low, high = a[0]
            for y in range(low[1], high[1] + 1):
                out += "        scene.world().showSection(%s, Direction.DOWN);\n        scene.idle(%d);\n" % (
                    where(((low[0], y, low[2]), (high[0], y, high[2]))), a[1] if len(a) > 1 else 8)
        elif kind == "highlight":
            colour = COLOURS[a[1]] if len(a) > 1 else "GREEN"
            words = a[2] if len(a) > 2 else None
            ticks = max(60, 20 + len(words or "") * 4 // 5)
            out += "        scene.overlay().showOutline(PonderPalette.%s, new Object(), %s, %d);\n" % (colour, where(a[0]), ticks)
            if words:
                first = a[0][0] if isinstance(a[0][0], tuple) else a[0]
                out += text(middle(first), words, colour=colour)
            else:
                out += "        scene.idle(%d);\n" % ticks
        elif kind == "wait":
            out += "        scene.idle(%d);\n" % a[0]
        elif kind == "spin":
            out += "        scene.world().setKineticSpeed(%s, %d);\n" % (where(a[0]), a[1])
        elif kind == "click":
            out += "        scene.overlay().showControls(util.vector().topOf(%s), Pointing.DOWN, 40).%sClick().withItem(%s);\n        scene.idle(50);\n" % (
                pos(a[0]), a[2] if len(a) > 2 else "right", stack(a[1]))
        elif kind in ("set", "swap"):
            props = a[1] if kind == "set" else a[2] if len(a) > 2 else {}
            if kind == "swap":
                out += "        scene.world().setBlock(%s, block(\"%s\").defaultBlockState(), true);\n" % (pos(a[0]), g.ref(a[1]))
            for name, value in props.items():
                out += '        WorkshopSceneKit.set(scene, %s, "%s", "%s");\n' % (pos(a[0]), name, str(value).lower())
            out += "        scene.idle(5);\n"
        elif kind == "tank":
            out += "        WorkshopSceneKit.tank(scene, %s, %s);\n" % (pos(a[0]), fluid(a[1]))
        elif kind == "drop":
            out += "        scene.world().createItemEntity(util.vector().centerOf(%d, %d, %d), util.vector().of(0, 0, 0), %s);\n        scene.idle(20);\n" % (
                a[0][0], a[0][1] + 2, a[0][2], stack(a[1]))
        elif kind == "signal":
            first = a[0][0] if isinstance(a[0][0], tuple) else a[0]
            out += "        scene.world().toggleRedstonePower(%s);\n        scene.effects().indicateRedstone(%s);\n        scene.idle(5);\n" % (where(a[0]), pos(first))
    return out + "        scene.markAsFinished();\n    }\n"


def java(scenes, engines, steps):
    sensors = ponder_power.scenes(SimpleNamespace(q=q, text=text, stack=stack, fluid=fluid))
    if not scenes and not engines and not steps and not sensors:
        return """package com.more_recipes.even_more_recipes.workshop.ponder.scenes;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

/** Generated by tools/tables/gen_machine_ponder.py: never edit by hand, see tools/tables/ponder_table.py. */
public final class GeneratedMachineScenes {

    /** Every machine with a scene here, for the Workshop tag. */
    public static final String[] ITEMS = {};

    private GeneratedMachineScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper, ResourceLocation tag) {}
}
"""
    blocks, ids, boards = names(), [], []
    for s in scenes:
        if "block.%s.%s" % (g.MOD, s["id"]) not in blocks:
            sys.exit("%s: no such block (its name is not in en_us.json)" % s["id"])
        mine = [s["id"]] + (["compressed_" + s["id"]] if s.get("compressed") is not False else [])
        ids += mine
        boards.append("        helper.forComponents(%s)\n            .addStoryBoard(\"%s\", GeneratedMachineScenes::%s, "
                      "AllCreatePonderTags.KINETIC_APPLIANCES, tag);" % (", ".join('id("%s")' % i for i in mine), s["id"], camel(s["id"])))
    for e in engines:
        mine = [e["id"], "compressed_" + e["id"]]
        ids += mine
        boards.append("        helper.forComponents(%s)\n            .addStoryBoard(\"%s\", GeneratedMachineScenes::%s, "
                      "AllCreatePonderTags.KINETIC_SOURCES, tag);" % (", ".join('id("%s")' % i for i in mine), e["id"], camel(e["id"])))
    for e in steps:
        for i in e["for"]:
            if not {"block.%s.%s" % (g.MOD, i), "item.%s.%s" % (g.MOD, i)} & set(blocks):
                sys.exit("%s: no such block or item %s" % (e["id"], i))
        ids += [i for i in e["for"] if i not in ids]
        boards.append("        helper.forComponents(%s)\n            .addStoryBoard(\"%s\", GeneratedMachineScenes::%s, tag);"
                      % (", ".join('id("%s")' % i for i in e["for"]), e["id"], camel(e["id"])))
    for method, uid, _ in sensors:
        ids.append(uid)
        boards.append("        helper.forComponents(id(\"%s\"))\n            .addStoryBoard(\"%s\", GeneratedMachineScenes::%s, "
                      "AllCreatePonderTags.REDSTONE, tag);" % (uid, uid, method))
    methods = "\n".join([scene(s, blocks) for s in scenes] + [engine_scene(e) for e in engines] + [steps_scene(e) for e in steps]
                        + [m for _, _, m in sensors])
    helpers = ""
    if "item(" in methods:
        helpers += helper(methods, "item", "ItemStack", "count", "ITEM", "")
    if "fluid(\"" in methods:
        helpers += helper(methods, "fluid", "FluidStack", "amount", "FLUID",
                          ".filter(holder -> holder.value().defaultFluidState().isSource())")
    if "block(\"" in methods:
        helpers += """
    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
    }
"""
    pick = [("ItemStack item(", "net.minecraft.world.item.ItemStack"), ("Block block(", "net.minecraft.world.level.block.Block"),
            ("FluidStack fluid(", "net.neoforged.neoforge.fluids.FluidStack")]
    pick.insert(2, ("BlockStateProperties.", "net.minecraft.world.level.block.state.properties.BlockStateProperties"))
    pick += [("EntityType.", "net.minecraft.world.entity.EntityType"), ("Zombie ", "net.minecraft.world.entity.monster.Zombie")]
    pick += [("Registries.", "net.minecraft.core.registries.Registries"), ("TagKey.", "net.minecraft.tags.TagKey")]
    late = [name for mark, name in pick if re.search(r"\b" + re.escape(mark), helpers + methods)]
    pointing = "import net.createmod.catnip.math.Pointing;\n" if "Pointing." in methods else ""
    registries = "import net.minecraft.core.registries.BuiltInRegistries;\n" if helpers else ""
    return """package com.more_recipes.even_more_recipes.workshop.ponder.scenes;

import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

%simport net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
%simport net.minecraft.resources.ResourceLocation;
%s
/** Generated by tools/tables/gen_machine_ponder.py: never edit by hand, see tools/tables/ponder_table.py. */
public final class GeneratedMachineScenes {

    /** Every machine with a scene here, for the Workshop tag. */
    public static final String[] ITEMS = {
%s
    };

    private GeneratedMachineScenes() {}

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper, ResourceLocation tag) {
%s
    }

    private static ResourceLocation id(String path) {
        return KineticPonder.id(path);
    }
%s
%s}
""" % (pointing, registries, "".join("import %s;\n" % i for i in late), "\n".join('        "%s",' % i for i in ids), "\n".join(boards),
       helpers, methods)


def main():
    scenes = all_scenes()
    engines = all_engines()
    steps = all_steps()
    source = java(scenes, engines, steps)
    before = JAVA.read_text(encoding="utf-8") if JAVA.exists() else None
    if source != before:
        JAVA.write_text(source, encoding="utf-8")
        for script in ("gen_ponder_structures.py", "gen_ponder_lang.py"):
            subprocess.run([sys.executable, str(g.TOOLS / script)], check=True)
    print("%d machine scenes, %d engine scenes, %d step scenes, %d sensor scenes"
          % (len(scenes), len(engines), len(steps), len(ponder_power.scene_ids())))


if __name__ == "__main__":
    main()

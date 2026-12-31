#!/usr/bin/env python3
"""Writes the redstone devices of sensors_table.py (format there): blocks of workshop/sensor/SensorBlock."""

import subprocess
import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent
sys.path[:0] = [str(HERE)]
from sensors_table import SENSORS  # noqa: E402
from tables_common import METALS, TURN, Owned, check_keys, g, one, title, write_text  # noqa: E402
import art  # noqa: E402  (tools/art.py; tables_common puts tools/ on the path)

JAVA = g.ROOT / "src/main/java/com/more_recipes/even_more_recipes/workshop/sensor/GeneratedSensors.java"
TEX = "block/sensors/"
METALS = {**METALS, "brass": (206, 166, 82)}
READS = {"vibration": "the wear of the rotor in the turbine it is placed against", "yield": "the metal nuggets the Sifter it is placed against found in the last minute (15 at most)", "signal": "the redstone signal of the block it is placed against", "fluid": "how full the tank it is placed against is",
         "items": "how full the inventory it is placed against is", "speed": "the speed of the shaft or machine it is placed against (15 at 256 RPM)",
         "stress": "how much stress of the network it is placed against is in use", "heat": "the heat of the burner it is placed against",
         "cold": "the cold of the Cold Plate it is placed against", "running": "whether the machine it is placed against runs",
         "light": "the light in front of it", "players": "players within %d blocks", "monsters": "monsters within %d blocks",
         "dropped_items": "items on the ground within %d blocks", "flyers": "flyers within %d blocks", "weather": "rain and thunder",
         "omen": "the strongest omen of a player within %d blocks (3 a level)",
         "raid": "the raid around it (1, then 2 a wave)",
         "time": "the time of day (0 sunrise, 4 noon, 8 sunset, 12 midnight)"}
BODY = [((3, 3, 0), (13, 13, 3), "#side"), ((4, 4, 3), (12, 12, 12), "#drum"), ((6, 6, 12), (10, 10, 14), "#lamp")]


def output(e):
    """(OUTPUT, threshold, ticks)"""
    gives = e["gives"]
    kind, *numbers = (gives,) if isinstance(gives, str) else gives
    if kind == "window":
        if len(numbers) != 2 or not all(0 <= n <= 15 for n in numbers):
            sys.exit('%s: ("window", first reading, last reading), 0-15; a first above the last goes over midnight' % e["id"])
        return "WINDOW", numbers[0], numbers[1]
    if {"analog": 0, "switch": 1, "pulse": 2, "hold": 2}.get(kind) != len(numbers) or numbers and not 1 <= numbers[0] <= 15:
        sys.exit('%s: gives is "analog", ("switch", 1-15), ("pulse", 1-15, ticks) or ("hold", 1-15, ticks)' % e["id"])
    return kind.upper(), (numbers + [1])[0] if numbers else 1, max(2, numbers[1]) if len(numbers) > 1 else 2


def words(e):
    reads = READS[e["reads"]]
    reads = reads % e.get("range", 8) if "%d" in reads else reads
    kind, threshold, ticks = output(e)
    if kind == "WINDOW":
        return reads, "a full signal from %d to %d of 15" % (threshold, ticks)
    gives = {"ANALOG": "a signal of the same strength, 0 to 15", "SWITCH": "a full signal from %d of 15 on" % threshold,
             "PULSE": "one pulse of %g seconds each time it reaches %d of 15" % (ticks / 20, threshold),
             "HOLD": "a full signal from %d of 15 on and for %g seconds after" % (threshold, ticks / 20)}[kind]
    return reads, gives


def assets(owned, e):
    uid, metal, accent = e["id"], METALS[e["look"][0]], e["look"][1]
    lamp = {lit: Image.new("RGBA", (16, 16), (art.shade(accent, 1.45) if lit else art.shade(accent, 0.4)) + (255,)) for lit in (False, True)}
    for part, img in {"side": art.casing(metal, accent, False), "drum": art.ribbed(metal, accent, False), "lamp": lamp[False],
                      "lamp_lit": lamp[True]}.items():
        g.save_texture("%s%s_%s" % (TEX, uid, part), img)
        owned.file(g.ASSETS / ("textures/%s%s_%s.png" % (TEX, uid, part)))
    for model in ("block", "lit"):
        ref = {p: "%s:%s%s_%s" % (g.MOD, TEX, uid, "lamp_lit" if p == "lamp" and model == "lit" else p) for p in ("side", "drum", "lamp")}
        g.write_model("block/%s/%s" % (uid, model), {"parent": "minecraft:block/block", "textures": {**ref, "particle": ref["side"]},
                                                     "elements": [g.box(*b) for b in BODY]})
        owned.file(g.ASSETS / ("models/block/%s/%s.json" % (uid, model)))
    lit = "|".join(str(n) for n in range(1, 16))
    g.write_json(g.ASSETS / ("blockstates/%s.json" % uid), {"multipart": [
        {"when": {"facing": side, "power": power}, "apply": {"model": "%s:block/%s/%s" % (g.MOD, uid, model), **turn}}
        for side, turn in TURN.items() for power, model in (("0", "block"), (lit, "lit"))]})
    g.block_item(uid)
    g.loot(uid)
    owned.file(g.ASSETS / ("blockstates/%s.json" % uid), g.ASSETS / ("models/item/%s.json" % uid), g.DATA / ("loot_table/blocks/%s.json" % uid))
    owned.tag("minecraft:block/mineable/pickaxe", uid)


def java():
    rows = "".join('        sensor("%s", SensorReading.%s, Output.%s, %d, %d, %d, %d, %s);\n' % (
        e["id"], e["reads"].upper(), *output(e), max(2, e.get("interval", 10)), e.get("range", 8),
        '() -> BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse("%s"))' % e["sound"] if "sound" in e else "null") for e in SENSORS)
    rows += "".join('        DisplayKit.attach(OmenReadout.%s, sensors.get("%s"));\n' % (e["display"].upper(), e["id"])
                    for e in SENSORS if "display" in e)
    return """package com.more_recipes.even_more_recipes.workshop.sensor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import java.util.function.Supplier;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.util.DisplayKit;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.workshop.sensor.SensorBlock.Output;

/** Generated by tools/tables/gen_sensors.py: never edit by hand, add an entry to tools/tables/sensors_table.py instead. */
public final class GeneratedSensors {

    public static final List<ItemLike> ITEMS = new ArrayList<>();
    private static final Map<String, Supplier<Block>> sensors = new HashMap<>();

    static {
%s    }

    private GeneratedSensors() {}

    private static void sensor(String id, SensorReading reading, Output output, int threshold, int ticks, int interval, int range,
                               Supplier<SoundEvent> sound) {
        SensorBlock.Spec spec = new SensorBlock.Spec(reading, output, threshold, ticks, interval, range, sound);
        DeferredBlock<Block> block = CreateEvenMoreRecipes.BLOCKS.registerBlock(id,
            properties -> new SensorBlock(properties, spec), WorkshopMachines.properties(MapColor.METAL));
        sensors.put(id, block::get);
        ITEMS.add(CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(block));
    }

    /** Loading the class registers everything above. */
    public static void init() {}
}
""" % rows


def main():
    owned = Owned(HERE / "generated_sensors.json", __file__, g.TOOLS / "art.py")
    for e in SENSORS:
        check_keys(e, {"id", "reads", "gives", "look", "craft", "info"}, {"name", "range", "interval", "ponder", "sound", "display"})
        uid, key, name = e["id"], "block.%s.%s" % (g.MOD, e["id"]), e.get("name", title(e["id"]))
        if e["look"][0] not in METALS or e["reads"] not in READS:
            sys.exit("%s: metals are %s; it reads %s" % (uid, " ".join(METALS), " ".join(READS)))
        owned.new(uid, e, key)
        assets(owned, e)
        pattern, keys, *count = e["craft"]
        g.shaped("crafting/sensors/" + uid, pattern, {k: one(v) for k, v in keys.items()}, uid, *count)
        owned.file(g.RECIPES / ("crafting/sensors/%s.json" % uid))
        reads, gives = words(e)
        owned.lang({key: name, **g.tooltip(key, e["info"], ("Placed against a block", "Reads %s and gives _%s_." % (reads, gives)),
                                           ("Clicked with an empty hand", "Turns its signal _inside out_.")),
                    **g.info(uid, "%s Reads %s and gives %s, on every side but the one it reads. Click it with an empty hand to turn the "
                                  "signal inside out." % (e["info"], reads, gives))})
    write_text(JAVA, java())
    gone = owned.finish()
    subprocess.run([sys.executable, str(HERE / "gen_machine_ponder.py")], check=True)  # their Ponder scenes (ponder_power.py)
    print("%d sensors, %d removed" % (len(SENSORS), gone))


if __name__ == "__main__":
    main()

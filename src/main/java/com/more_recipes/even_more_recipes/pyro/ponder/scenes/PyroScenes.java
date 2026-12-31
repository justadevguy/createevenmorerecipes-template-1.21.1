package com.more_recipes.even_more_recipes.pyro.ponder.scenes;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.element.TextElementBuilder;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * The Pyro Ponder scenes. Numbers are copied by hand from the classes under {@code pyro/} and {@code guide/systems/pyro.md}:
 * change them together. Structures: {@code tools/ponder/pyro.py}. Ponder runs no server logic, so each scene sets block
 * states and speeds by hand. Keep every {@code .text(...)} call inside its scene method, in order.
 */
public final class PyroScenes {

    private PyroScenes() {}

    // ---- helpers -----------------------------------------------------------------------------------------------------

    private static CreateSceneBuilder start(SceneBuilder builder, String id, int plate, float scale) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.configureBasePlate(0, 0, plate);
        scene.scaleSceneView(scale);
        scene.showBasePlate();
        scene.idle(5);
        return scene;
    }

    private static void show(CreateSceneBuilder scene, SceneBuildingUtil util, int x1, int y1, int z1, int x2, int y2, int z2) {
        scene.world().showSection(util.select().fromTo(x1, y1, z1, x2, y2, z2), Direction.DOWN);
        scene.idle(15);
    }

    /** A key-framed text box at a block; the caller supplies the {@code .text(...)} literal. */
    private static TextElementBuilder say(CreateSceneBuilder scene, SceneBuildingUtil util, int x, int y, int z) {
        return scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(x, y, z));
    }

    private static <T extends Comparable<T>> void set(CreateSceneBuilder scene, int x, int y, int z, Property<T> property,
            T value) {
        scene.world().modifyBlock(new BlockPos(x, y, z),
            state -> state.hasProperty(property) ? state.setValue(property, value) : state, false);
    }

    private static void lit(CreateSceneBuilder scene, int x, int y, int z) {
        set(scene, x, y, z, BlockStateProperties.LIT, true);
    }

    private static void heat(CreateSceneBuilder scene, int x, int y, int z, HeatLevel level) {
        set(scene, x, y, z, BlazeBurnerBlock.HEAT_LEVEL, level);
    }

    private static void spin(CreateSceneBuilder scene, SceneBuildingUtil util, int x, int y, int z1, int z2, float speed) {
        scene.world().setKineticSpeed(util.select().fromTo(x, y, z1, x, y, z2), speed);
    }

    public static void press(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, "pyro/press", 7, .9f);
        scene.title("pyro/press", "Fuel Briquettes and Ash");
        show(scene, util, 2, 1, 3, 2, 2, 3);
        scene.world().setKineticSpeed(util.select().fromTo(2, 1, 3, 2, 2, 3), 32);
        say(scene, util, 2, 2, 3)
            .text("The Fuel Briquette Press is driven from below. It presses 3 Wood Chips and Pine Pitch into a Firelog, or 3 Sawdust into a Fuel Pellet.");
        scene.idle(120);
        say(scene, util, 2, 2, 3)
            .text("It also makes Pitch Brands from a Stick and Pine Pitch, and Coal Bricks from 2 Coal or Charcoal and 1 Soot.");
        scene.idle(120);
        show(scene, util, 4, 1, 3, 4, 1, 3);
        show(scene, util, 4, 2, 3, 4, 2, 3);
        heat(scene, 4, 2, 3, HeatLevel.KINDLED);
        say(scene, util, 4, 1, 3)
            .text("An Ash Pan under a Blaze Burner on regular fuel, or under an open fire, Two-Stroke Engine or Pellet Burner, collects Wood Ash and Soot.");
        scene.idle(120);
        say(scene, util, 4, 1, 3)
            .text("A full slot stops that product. Right-click to empty the pan, or take from it with a hopper or funnel.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void openFire(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, "pyro/open_fire", 7, .8f);
        scene.title("pyro/open_fire", "Open Fires");
        show(scene, util, 2, 1, 3, 2, 2, 3);
        show(scene, util, 4, 1, 3, 4, 1, 3);
        show(scene, util, 6, 1, 3, 6, 1, 3);
        say(scene, util, 2, 2, 3)
            .text("The Fire Pit, Bonfire and Fireplace burn any fuel that leaves no container. Put it in by hand, hopper or funnel.");
        scene.idle(120);
        lit(scene, 2, 2, 3);
        lit(scene, 4, 1, 3);
        lit(scene, 6, 1, 3);
        say(scene, util, 4, 1, 3)
            .text("Light them with a Flint Striker, Tinderbox, Oil Lighter, Flint and Steel or a Fire Charge. Nearby players get Warmth: 4 blocks for the Fire Pit, 8 for the Bonfire, 6 for the Fireplace.");
        scene.idle(120);
        say(scene, util, 4, 1, 3)
            .text("Rain puts out an exposed Fire Pit or Bonfire, and both burn whoever stands in them. The Fireplace does neither.");
        scene.idle(120);
        show(scene, util, 2, 3, 3, 2, 5, 3);
        say(scene, util, 2, 4, 3)
            .text("Each Flue Pipe straight above a fire saves 4 percent of its fuel, up to 6 pipes. It does not help boilers or kilns.");
        scene.idle(120);
        say(scene, util, 2, 1, 3)
            .text("An Ash Pan right below collects the ash and soot of the fuel burned.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void fireworks(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, "pyro/fireworks", 7, .9f);
        scene.title("pyro/fireworks", "Fireworks");
        show(scene, util, 1, 1, 2, 1, 2, 2);
        show(scene, util, 3, 1, 2, 3, 2, 2);
        scene.world().setKineticSpeed(util.select().fromTo(1, 1, 2, 3, 2, 2), 32);
        say(scene, util, 1, 2, 2)
            .text("The Star Roller turns Black Powder, Colourant Salt and an optional shape item into a Firework Star. Extra slots add colours, twinkle, trail or fade.");
        scene.idle(120);
        say(scene, util, 3, 2, 2)
            .text("The Rocket Roller makes firework rockets and Aerial Shells I to III, adding any stars in its other slots.");
        scene.idle(120);
        show(scene, util, 5, 1, 2, 5, 1, 2);
        show(scene, util, 5, 1, 4, 5, 1, 4);
        set(scene, 5, 1, 2, net.minecraft.world.level.block.state.properties.BooleanProperty.create("s0"), true);
        say(scene, util, 5, 1, 2)
            .text("Only mortars launch Aerial Shells. Load one by hand: the Tube holds 1, the Rack 4. Light it with an ignition tool or give it a redstone signal. The burst does no damage.");
        scene.idle(120);
        say(scene, util, 5, 1, 4)
            .text("A block with a collision shape right above the mortar stops the shot, and the shell stays loaded.");
        scene.idle(120);
        show(scene, util, 4, 1, 4, 4, 1, 4);
        say(scene, util, 4, 1, 4)
            .text("The Firing Board counts signal strength 1, 2, 3 and on, up to its step count. A Rack fires the slot matching strength 1 to 4, or all of them at 15.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void demolition(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, "pyro/demolition", 9, .7f);
        scene.title("pyro/demolition", "Demolition");
        show(scene, util, 1, 1, 1, 1, 1, 1);
        say(scene, util, 1, 1, 1)
            .text("The Plunger Detonator gives redstone 15 on every side for one second. A Remote Detonator instead links up to 16 charges or fires and lights them from up to 64 blocks.");
        scene.idle(120);
        show(scene, util, 3, 1, 1, 3, 1, 1);
        say(scene, util, 3, 1, 1)
            .text("A Trench Charge digs 3 wide, 2 deep and 12 long in the layers under it, the way it faces.");
        scene.idle(120);
        show(scene, util, 5, 1, 1, 5, 1, 1);
        say(scene, util, 5, 1, 1)
            .text("A Terrace Charge clears a 9 by 9 area, 4 layers high, and leaves the floor.");
        scene.idle(120);
        show(scene, util, 7, 1, 1, 7, 1, 1);
        say(scene, util, 7, 1, 1)
            .text("A Dynamite Stick blasts a small sphere of radius 2. Charges skip fluids, block entities and hard blocks.");
        scene.idle(120);
        show(scene, util, 5, 1, 4, 5, 1, 4);
        say(scene, util, 5, 1, 4)
            .text("A Blast Blanket protects every block within 3 from any explosion.");
        scene.idle(120);
        show(scene, util, 2, 1, 5, 2, 2, 5);
        scene.world().setKineticSpeed(util.select().fromTo(2, 1, 5, 2, 2, 5), 32);
        say(scene, util, 2, 2, 5)
            .text("The Dynamite Roller makes 4 Dynamite Sticks from 2 Paper, 2 Sawdust and 250 mB of Nitroglycerin.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void engines(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, "pyro/engines", 7, .9f);
        scene.title("pyro/engines", "Stirling and Two-Stroke Engines");
        show(scene, util, 1, 1, 2, 1, 1, 2);
        show(scene, util, 1, 2, 2, 1, 2, 2);
        show(scene, util, 1, 2, 3, 1, 2, 4);
        say(scene, util, 1, 2, 2)
            .text("The Stirling Engine burns nothing: it runs on the heat below. 16 RPM on a Kindled source or a lit open fire.");
        scene.idle(120);
        heat(scene, 1, 1, 2, HeatLevel.KINDLED);
        lit(scene, 1, 2, 2);
        spin(scene, util, 1, 2, 3, 4, 16);
        scene.idle(20);
        heat(scene, 1, 1, 2, HeatLevel.SEETHING);
        spin(scene, util, 1, 2, 3, 4, 32);
        say(scene, util, 1, 1, 2)
            .text("On a Seething source it runs at 32 RPM.");
        scene.idle(120);
        show(scene, util, 4, 1, 2, 4, 1, 2);
        show(scene, util, 4, 1, 3, 4, 1, 4);
        lit(scene, 4, 1, 2);
        spin(scene, util, 4, 1, 3, 4, 24);
        say(scene, util, 4, 1, 2)
            .text("The Two-Stroke Engine burns solid fuel from hoppers or funnels and gives 1536 SU at 24 RPM. One item lasts a third of its furnace time.");
        scene.idle(120);
        show(scene, util, 5, 1, 2, 5, 1, 2);
        say(scene, util, 5, 1, 2)
            .text("A Throttle Valve beside an engine lowers its speed and fuel use in 8 steps. Right-click turns it up, sneaking turns it down.");
        scene.idle(120);
        set(scene, 5, 1, 2, com.more_recipes.even_more_recipes.pyro.engines.ThrottleValveBlock.SETTING, 4);
        spin(scene, util, 4, 1, 3, 4, 12);
        say(scene, util, 5, 1, 2)
            .text("A redstone signal overrides the dial with its strength out of 15. Redstone on an engine itself switches it off.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void tankEngines(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, "pyro/tank_engines", 7, .9f);
        scene.title("pyro/tank_engines", "Gas, Rotary and Cogeneration");
        show(scene, util, 1, 1, 2, 1, 1, 2);
        show(scene, util, 1, 1, 3, 1, 1, 4);
        lit(scene, 1, 1, 2);
        spin(scene, util, 1, 1, 3, 4, 32);
        say(scene, util, 1, 1, 2)
            .text("The Gas Engine burns the Gas Turbine's gases: 3072 SU at 32 RPM.");
        scene.idle(120);
        show(scene, util, 3, 1, 2, 3, 1, 2);
        show(scene, util, 3, 1, 3, 3, 1, 4);
        lit(scene, 3, 1, 2);
        spin(scene, util, 3, 1, 3, 4, 128);
        say(scene, util, 3, 1, 2)
            .text("The Rotary Engine burns liquid fuels at 128 RPM, using twice as much as the Combustion Engine. Blaze fuels double its speed.");
        scene.idle(120);
        show(scene, util, 5, 1, 2, 5, 1, 2);
        show(scene, util, 5, 1, 3, 5, 1, 4);
        show(scene, util, 5, 2, 2, 5, 2, 2);
        lit(scene, 5, 1, 2);
        heat(scene, 5, 1, 2, HeatLevel.KINDLED);
        spin(scene, util, 5, 1, 3, 4, 16);
        say(scene, util, 5, 1, 2)
            .text("The Cogeneration Unit takes gases or liquids and gives 1024 SU at 16 RPM.");
        scene.idle(120);
        say(scene, util, 5, 2, 2)
            .text("While running it also heats: a Basin on top is Heated, and it counts as a level 1 boiler heater.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void burners(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, "pyro/burners", 7, .8f);
        scene.title("pyro/burners", "Burners and Heat Conduits");
        show(scene, util, 1, 1, 3, 1, 2, 3);
        heat(scene, 1, 2, 3, HeatLevel.KINDLED);
        say(scene, util, 1, 2, 3)
            .text("The Pellet Burner is a Kindled heat source for solid fuel. Fuel Pellets last twice as long, and fuel burns only while something wants the heat.");
        scene.idle(120);
        show(scene, util, 1, 3, 3, 3, 3, 3);
        say(scene, util, 2, 3, 3)
            .text("Heat Conduits carry a heater's heat along up to 16 blocks.");
        scene.idle(120);
        show(scene, util, 3, 4, 3, 3, 5, 3);
        heat(scene, 3, 4, 3, HeatLevel.KINDLED);
        say(scene, util, 3, 4, 3)
            .text("A Heat Vent at the end gives that heat to the Basin or boiler above. One vent serves one heater, and Seething cools to Kindled past 8 conduits.");
        scene.idle(120);
        show(scene, util, 5, 1, 3, 5, 1, 3);
        heat(scene, 5, 1, 3, HeatLevel.KINDLED);
        say(scene, util, 5, 1, 3)
            .text("The Gas Burner does the same job with fuel gases.");
        scene.idle(120);
        show(scene, util, 6, 1, 3, 6, 1, 3);
        heat(scene, 6, 1, 3, HeatLevel.SEETHING);
        say(scene, util, 6, 1, 3)
            .text("The Oil Burner takes liquid fuels, but not lava, and turns Seething only for a Superheated recipe, burning 4 times as fast.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void storage(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, "pyro/storage", 7, .9f);
        scene.title("pyro/storage", "Storing and Reading Heat");
        show(scene, util, 3, 1, 3, 3, 1, 3);
        show(scene, util, 3, 2, 3, 3, 3, 3);
        heat(scene, 3, 1, 3, HeatLevel.KINDLED);
        say(scene, util, 3, 2, 3)
            .text("A Storage Heater charges from the heat below and holds up to 40 minutes of Kindled heat.");
        scene.idle(120);
        heat(scene, 3, 1, 3, HeatLevel.SMOULDERING);
        heat(scene, 3, 2, 3, HeatLevel.KINDLED);
        say(scene, util, 3, 3, 3)
            .text("It then heats what is above, spending charge only while that wants heat. It never becomes Seething.");
        scene.idle(120);
        say(scene, util, 3, 2, 3)
            .text("A redstone signal holds the charge: no heat comes out, but it still charges.");
        scene.idle(120);
        show(scene, util, 2, 2, 3, 2, 2, 3);
        say(scene, util, 2, 2, 3)
            .text("A Burner Gauge on a heater's side gives a comparator signal: 4 smouldering, 8 Kindled, 12 Seething, 15 Ultra.");
        scene.idle(120);
        say(scene, util, 2, 2, 3)
            .text("Right-click it for a reading, or read it with a Display Link.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void safety(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, "pyro/safety", 9, .7f);
        scene.title("pyro/safety", "Fire Safety");
        show(scene, util, 1, 1, 3, 1, 1, 3);
        say(scene, util, 1, 1, 3)
            .text("A Heat Detector turns the hottest thing in a 7 block cube into redstone: lava 15, fire 12, lit campfire or open fire 8.");
        scene.idle(120);
        show(scene, util, 3, 1, 3, 3, 1, 3);
        show(scene, util, 5, 1, 3, 5, 1, 3);
        say(scene, util, 3, 1, 3)
            .text("A Fire Control Panel links inputs such as detectors to Factory Sirens, Sprinklers and Warning Beacons. Sneak and right-click them with the panel item, then place it.");
        scene.idle(120);
        set(scene, 1, 1, 3, BlockStateProperties.POWER, 15);
        set(scene, 3, 1, 3, net.minecraft.world.level.block.state.properties.BooleanProperty.create("alarm"), true);
        say(scene, util, 3, 1, 3)
            .text("When any input has a signal, the panel drives every linked output and gives redstone 15.");
        scene.idle(120);
        show(scene, util, 7, 1, 3, 7, 1, 3);
        show(scene, util, 6, 1, 6, 8, 1, 6);
        say(scene, util, 7, 1, 3)
            .text("A Firebreak stops fire blocks from living or spreading within 6 blocks. Campfires, open fires and furnaces are not affected.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void traps(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, "pyro/traps", 9, .7f);
        scene.title("pyro/traps", "Fire Traps");
        show(scene, util, 1, 1, 5, 1, 1, 6);
        say(scene, util, 1, 1, 5)
            .text("A Flame Jet Trap holds fuel and breathes flame while powered. Higher tiers reach further and hit harder, and it places no fire blocks.");
        scene.idle(120);
        set(scene, 1, 1, 6, BlockStateProperties.POWERED, true);
        set(scene, 1, 1, 5, com.more_recipes.even_more_recipes.traps.blocks.FluidSprayerTrapBlock.POWERED, true);
        scene.effects().indicateRedstone(new BlockPos(1, 1, 6));
        show(scene, util, 3, 1, 4, 3, 1, 4);
        say(scene, util, 3, 1, 4)
            .text("An Incendiary Mine does not explode: it sets alight everything its filter allows within 4 blocks. Disarm it with Wire Cutters.");
        scene.idle(120);
        show(scene, util, 5, 1, 4, 5, 1, 4);
        lit(scene, 5, 1, 4);
        say(scene, util, 5, 1, 4)
            .text("An Ember Bed burns Coal or Charcoal and scorches whatever walks on it. Light it with an ignition tool.");
        scene.idle(120);
        show(scene, util, 7, 1, 4, 7, 1, 4);
        say(scene, util, 7, 1, 4)
            .text("A Napalm Pit is filled with Napalm and flares when a target steps in or it gets a signal.");
        scene.idle(120);
        show(scene, util, 4, 1, 7, 5, 1, 7);
        say(scene, util, 5, 1, 7)
            .text("A powered Smoke Screen Generator burns Soot or coal and blinds everything within 5 blocks, with no filter.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void upgrades(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = start(builder, "pyro/upgrades", 7, .9f);
        scene.title("pyro/upgrades", "Engine Upgrades");
        show(scene, util, 3, 1, 3, 3, 2, 3);
        show(scene, util, 3, 2, 4, 3, 2, 5);
        lit(scene, 3, 2, 3);
        spin(scene, util, 3, 2, 4, 5, 24);
        say(scene, util, 3, 2, 3)
            .text("Upgrades touch any face of a fuel engine, though not a Stirling Engine. One of each kind counts.");
        scene.idle(120);
        show(scene, util, 2, 2, 3, 2, 2, 3);
        say(scene, util, 2, 2, 3)
            .text("A Turbocharger gives 1.5 times the stress capacity for twice the fuel.");
        scene.idle(120);
        show(scene, util, 4, 2, 3, 4, 2, 3);
        show(scene, util, 5, 1, 3, 5, 2, 3);
        say(scene, util, 4, 2, 3)
            .text("A powered Nitrous Injector filled with Oxygen raises the speed by half.");
        scene.idle(120);
        set(scene, 5, 2, 3, BlockStateProperties.POWERED, true);
        scene.effects().indicateRedstone(new BlockPos(5, 2, 3));
        spin(scene, util, 3, 2, 4, 5, 36);
        show(scene, util, 3, 3, 3, 3, 3, 3);
        heat(scene, 3, 3, 3, HeatLevel.KINDLED);
        say(scene, util, 3, 3, 3)
            .text("An Exhaust Recuperator on top of a running fuel engine is a Kindled heat source.");
        scene.idle(120);
        show(scene, util, 3, 2, 2, 3, 2, 2);
        say(scene, util, 3, 2, 2)
            .text("A Catalytic Converter touching an engine stops the Ash Pan from collecting any soot from it.");
        scene.idle(120);
        scene.markAsFinished();
    }
}

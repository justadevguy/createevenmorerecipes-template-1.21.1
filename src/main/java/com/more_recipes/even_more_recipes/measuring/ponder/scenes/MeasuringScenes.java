package com.more_recipes.even_more_recipes.measuring.ponder.scenes;

import com.more_recipes.even_more_recipes.measuring.InstrumentBlock;
import com.more_recipes.even_more_recipes.measuring.Measuring;
import com.more_recipes.even_more_recipes.measuring.flow.FlowGates;
import com.more_recipes.even_more_recipes.measuring.panel.Panels;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RedstoneLampBlock;

/** One scene per instrument ({@code measuring/instrument}) and per wall panel ({@code measuring/panel}). */
public final class MeasuringScenes {

    private MeasuringScenes() {}

    /** Shows the shaft line with {@code instrument} in the middle and returns its position. */
    private static BlockPos line(CreateSceneBuilder scene, SceneBuildingUtil util, Measuring.Instrument instrument) {
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        BlockPos pos = util.grid().at(2, 1, 2);
        scene.world().setBlock(pos, instrument.block().get().defaultBlockState()
            .setValue(InstrumentBlock.AXIS, Direction.Axis.X), false);
        scene.idle(5);
        Selection shafts = util.select().fromTo(0, 1, 2, 4, 1, 2);
        scene.world().showSection(shafts, Direction.DOWN);
        scene.world().setKineticSpeed(shafts, 32);
        scene.idle(15);
        return pos;
    }

    /** The lamp beside the instrument, lit. */
    private static void lamp(CreateSceneBuilder scene, SceneBuildingUtil util) {
        BlockPos lampPos = util.grid().at(2, 1, 1);
        scene.world().showSection(util.select().position(lampPos), Direction.SOUTH);
        scene.idle(10);
        scene.world().modifyBlock(lampPos, state -> state.setValue(RedstoneLampBlock.LIT, true), false);
    }

    public static void tachometer(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("tachometer", "Reading Speed with the Tachometer");
        BlockPos pos = line(scene, util, Measuring.TACHOMETER);
        scene.overlay().showText(80).attachKeyFrame().placeNearTarget().pointAt(util.vector().topOf(pos))
            .text("The Tachometer sits on a shaft and shows its speed on a large dial.");
        scene.idle(90);
        scene.overlay().showText(90).attachKeyFrame().placeNearTarget()
            .pointAt(util.vector().blockSurface(pos, Direction.NORTH))
            .text("Click a face to set the full scale of the dial, from 16 to 256 RPM.");
        scene.idle(100);
        scene.markAsFinished();
    }

    public static void speedSwitch(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("speed_switch", "Switching on Speed");
        BlockPos pos = line(scene, util, Measuring.SPEED_SWITCH);
        scene.overlay().showText(90).attachKeyFrame().placeNearTarget().pointAt(util.vector().topOf(pos))
            .text("Set the two ends of an RPM band on the Speed Switch.");
        scene.idle(100);
        lamp(scene, util);
        scene.overlay().showText(90).attachKeyFrame().placeNearTarget().colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(pos, Direction.NORTH))
            .text("While the shaft turns inside the band it gives a redstone signal.");
        scene.idle(100);
        scene.markAsFinished();
    }

    public static void stressSwitch(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("stress_switch", "Shedding Load with the Stress Switch");
        BlockPos pos = line(scene, util, Measuring.STRESS_SWITCH);
        scene.overlay().showText(90).attachKeyFrame().placeNearTarget().pointAt(util.vector().topOf(pos))
            .text("The Stress Switch watches the usage of the whole network.");
        scene.idle(100);
        lamp(scene, util);
        scene.overlay().showText(110).attachKeyFrame().placeNearTarget().colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(pos, Direction.NORTH))
            .text("It turns on at the upper mark and only turns off again at the lower one, so the signal never flickers.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void loadMeter(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("load_meter", "Checking Spare Stress with the Load Meter");
        BlockPos pos = line(scene, util, Measuring.LOAD_METER);
        scene.overlay().showText(90).attachKeyFrame().placeNearTarget().pointAt(util.vector().topOf(pos))
            .text("The Load Meter shows how much stress capacity is still free.");
        scene.idle(100);
        scene.overlay().showText(90).attachKeyFrame().placeNearTarget().colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().blockSurface(pos, Direction.NORTH))
            .text("A comparator reads the free share of the capacity.");
        scene.idle(100);
        scene.markAsFinished();
    }

    public static void powerMeter(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("power_meter", "Metering Stress over Time");
        BlockPos pos = line(scene, util, Measuring.POWER_METER);
        scene.overlay().showText(100).attachKeyFrame().placeNearTarget().pointAt(util.vector().topOf(pos))
            .text("The Power Meter counts the stress used and offered, in SU-minutes.");
        scene.idle(110);
        scene.overlay().showText(90).attachKeyFrame().placeNearTarget()
            .pointAt(util.vector().blockSurface(pos, Direction.NORTH))
            .text("Sneak and click it with an empty hand to start over.");
        scene.idle(100);
        scene.markAsFinished();
    }

    public static void overstressAlarm(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("overstress_alarm", "Catching Overstress");
        BlockPos pos = line(scene, util, Measuring.OVERSTRESS_ALARM);
        scene.overlay().showText(90).attachKeyFrame().placeNearTarget().pointAt(util.vector().topOf(pos))
            .text("The Overstress Alarm waits for its network to be overloaded.");
        scene.idle(100);
        scene.world().setKineticSpeed(util.select().fromTo(0, 1, 2, 4, 1, 2), 0);
        scene.effects().indicateRedstone(pos);
        lamp(scene, util);
        scene.overlay().showText(110).attachKeyFrame().placeNearTarget().colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(pos, Direction.NORTH))
            .text("Then it lights, rings, gives a redstone signal and remembers when it happened.");
        scene.idle(120);
        scene.markAsFinished();
    }

    /** Shows the wall with {@code count} of {@code panel} on it and returns the leftmost one's position. */
    private static BlockPos wall(CreateSceneBuilder scene, SceneBuildingUtil util, Panels.Panel panel, int count) {
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(0, 1, 3, 4, 2, 3), Direction.DOWN);
        BlockPos pos = util.grid().at(count > 1 ? 3 : 2, 1, 2);
        for (int i = 0; i < count; i++) {
            scene.world().setBlock(pos.west(i), panel.block().get().defaultBlockState(), false);
            scene.world().showSection(util.select().position(pos.west(i)), Direction.SOUTH);
        }
        scene.idle(15);
        return pos;
    }

    private static void panelScene(SceneBuilder builder, SceneBuildingUtil util, Panels.Panel panel, int count,
                                   String title, String first, String second) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title(panel.item().getId().getPath(), title);
        BlockPos pos = wall(scene, util, panel, count);
        scene.overlay().showText(90).attachKeyFrame().placeNearTarget().pointAt(util.vector().topOf(pos))
            .text(first);
        scene.idle(100);
        scene.overlay().showControls(util.vector().blockSurface(pos, Direction.NORTH), Pointing.RIGHT, 60)
            .rightClick().withItem(new ItemStack(Panels.CALIBRATION_KEY.get()));
        scene.overlay().showText(100).attachKeyFrame().placeNearTarget().colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().blockSurface(pos, Direction.NORTH)).text(second);
        scene.idle(110);
        scene.markAsFinished();
    }

    public static void peakHoldDial(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("peak_hold_dial", "Holding Peaks");
        BlockPos pos = wall(scene, util, Panels.PEAK_HOLD_DIAL, 1);
        scene.overlay().showText(90).attachKeyFrame().placeNearTarget().pointAt(util.vector().topOf(pos))
            .text("The Peak Hold Dial reads the signal of the block behind it.");
        scene.idle(100);
        scene.overlay().showText(100).attachKeyFrame().placeNearTarget().colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().blockSurface(pos, Direction.NORTH))
            .text("Two marks keep the lowest and highest it has seen. An empty hand clears them.");
        scene.idle(110);
        scene.markAsFinished();
    }

    public static void instrumentPanel(SceneBuilder builder, SceneBuildingUtil util) {
        panelScene(builder, util, Panels.INSTRUMENT_PANEL, 1, "One Wall, Four Readings",
            "The Instrument Panel shows up to four readings at once.",
            "Pick up a source with the Calibration Key, then click a quarter of the panel.");
    }

    public static void bigDigitDisplay(SceneBuilder builder, SceneBuildingUtil util) {
        panelScene(builder, util, Panels.BIG_DIGIT_DISPLAY, 3, "Numbers Across the Room",
            "Big Digit Displays side by side join into one wide number.",
            "Link any one of them with the Calibration Key.");
    }

    public static void annunciator(SceneBuilder builder, SceneBuildingUtil util) {
        panelScene(builder, util, Panels.ANNUNCIATOR, 1, "Eight Warnings at a Glance",
            "The Annunciator has eight named lamps that light while their sources signal.",
            "Link each lamp with the Calibration Key. Sneak-click it to name it.");
    }

    public static void remoteDial(SceneBuilder builder, SceneBuildingUtil util) {
        panelScene(builder, util, Panels.REMOTE_DIAL, 1, "Reading from Afar",
            "The Remote Dial copies another instrument, however far away it is.",
            "Carry the source to it with the Calibration Key.");
    }

    /** A panel on a depot; {@code second} is shown after an item arrives. */
    private static void sensorScene(SceneBuilder builder, SceneBuildingUtil util, Panels.Panel panel, String title,
                                    String first, String second) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title(panel.item().getId().getPath(), title);
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        BlockPos depot = util.grid().at(2, 1, 2);
        BlockPos pos = util.grid().at(2, 1, 1);
        scene.world().setBlock(depot, AllBlocks.DEPOT.getDefaultState(), false);
        scene.world().setBlock(pos, panel.block().get().defaultBlockState(), false);
        scene.idle(5);
        scene.world().showSection(util.select().position(depot), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().position(pos), Direction.SOUTH);
        scene.idle(15);
        scene.overlay().showText(90).attachKeyFrame().placeNearTarget().pointAt(util.vector().blockSurface(pos, Direction.NORTH))
            .text(first);
        scene.idle(100);
        scene.world().createItemOnBeltLike(depot, Direction.UP, new ItemStack(Items.IRON_INGOT));
        scene.overlay().showText(100).attachKeyFrame().placeNearTarget().colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().topOf(depot)).text(second);
        scene.idle(110);
        scene.markAsFinished();
    }

    public static void rateMeter(SceneBuilder builder, SceneBuildingUtil util) {
        sensorScene(builder, util, Panels.RATE_METER, "Items per Minute",
            "Mounted on a belt, depot, chute or chest, the Rate Meter reads it.",
            "It shows items per minute. An empty hand changes the full scale.");
    }

    public static void itemTotalizer(SceneBuilder builder, SceneBuildingUtil util) {
        sensorScene(builder, util, Panels.ITEM_TOTALIZER, "Lifetime Counts",
            "The Item Totalizer counts what passes the block behind it.",
            "Goggles list the biggest counts by item. A sneaking empty hand clears them.");
    }

    public static void idleMonitor(SceneBuilder builder, SceneBuildingUtil util) {
        sensorScene(builder, util, Panels.IDLE_MONITOR, "Finding Idle Machines",
            "The Idle Monitor signals when the machine behind it sits idle.",
            "Stopped, or with nothing changing, for the set time. An empty hand changes the time.");
    }

    public static void jamDetector(SceneBuilder builder, SceneBuildingUtil util) {
        sensorScene(builder, util, Panels.JAM_DETECTOR, "Detecting Jams",
            "The Jam Detector watches for an item that does not move on.",
            "Once one has sat for the set time, the lamp lights and it gives a redstone signal.");
    }

    /** A flow gate between two tanks. */
    private static void gateScene(SceneBuilder builder, SceneBuildingUtil util, FlowGates.Gate gate, String title,
                                  String first, String second) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title(gate.item().getId().getPath(), title);
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        BlockPos pos = util.grid().at(2, 1, 2);
        scene.world().setBlock(pos.east(), AllBlocks.FLUID_TANK.getDefaultState(), false);
        scene.world().setBlock(pos.west(), AllBlocks.FLUID_TANK.getDefaultState(), false);
        scene.world().setBlock(pos, gate.block().get().defaultBlockState()
            .setValue(DirectionalBlock.FACING, Direction.WEST), false);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 3, 1, 2), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(90).attachKeyFrame().placeNearTarget().pointAt(util.vector().topOf(pos)).text(first);
        scene.idle(100);
        scene.overlay().showText(100).attachKeyFrame().placeNearTarget().colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().blockSurface(pos, Direction.NORTH)).text(second);
        scene.idle(110);
        scene.markAsFinished();
    }

    public static void fluidTotalizer(SceneBuilder builder, SceneBuildingUtil util) {
        gateScene(builder, util, FlowGates.FLUID_TOTALIZER, "Totalling Fluid",
            "Fluid goes in at the back of the Fluid Totalizer and leaves at the front.",
            "Every millibucket is counted. A sneaking empty hand clears the total.");
    }

    public static void batchingValve(SceneBuilder builder, SceneBuildingUtil util) {
        gateScene(builder, util, FlowGates.BATCHING_VALVE, "Exact Batches",
            "The Batching Valve lets a set amount through, then shuts. Set the amount on a side.",
            "A redstone pulse or an empty hand starts the next batch.");
    }

    public static void lightMeter(SceneBuilder builder, SceneBuildingUtil util) {
        sensorScene(builder, util, Panels.LIGHT_METER, "Reading the Light",
            "The Light Meter shows the light level on its face.",
            "Its comparator output is the same number, from 0 to 15.");
    }

    public static void altimeter(SceneBuilder builder, SceneBuildingUtil util) {
        sensorScene(builder, util, Panels.ALTIMETER, "Knowing Your Height",
            "The Altimeter shows the height it is at.",
            "Its dial and comparator span the whole build height.");
    }

    public static void rangefinder(SceneBuilder builder, SceneBuildingUtil util) {
        sensorScene(builder, util, Panels.RANGEFINDER, "Measuring Distance",
            "The Rangefinder looks straight out from its face.",
            "It reads the blocks of space before the first solid block, up to 64.");
    }

    public static void entityRadar(SceneBuilder builder, SceneBuildingUtil util) {
        sensorScene(builder, util, Panels.ENTITY_RADAR, "Watching for Creatures",
            "The Entity Radar counts creatures around it.",
            "An empty hand picks monsters, players or animals. Sneaking changes the radius.");
    }

    public static void cropMeter(SceneBuilder builder, SceneBuildingUtil util) {
        sensorScene(builder, util, Panels.CROP_METER, "Checking the Harvest",
            "The Crop Meter averages the ripeness of the field in front of it.",
            "When every crop is ripe, it gives a redstone signal.");
    }

    public static void tickMeter(SceneBuilder builder, SceneBuildingUtil util) {
        sensorScene(builder, util, Panels.TICK_METER, "Watching for Lag",
            "The Server Tick Meter shows how long a tick takes.",
            "Above 50 milliseconds the server is lagging, and it signals.");
    }

    public static void dayMoonDial(SceneBuilder builder, SceneBuildingUtil util) {
        sensorScene(builder, util, Panels.DAY_MOON_DIAL, "Day and Moon",
            "The Day and Moon Dial shows the time of day and the day count.",
            "At night its lamp lights and it gives a redstone signal.");
    }

    public static void xpMeter(SceneBuilder builder, SceneBuildingUtil util) {
        sensorScene(builder, util, Panels.XP_METER, "Counting Experience",
            "The XP Meter shows the level of the nearest player.",
            "At level 30 it gives a redstone signal.");
    }

    public static void apiaryMeter(SceneBuilder builder, SceneBuildingUtil util) {
        sensorScene(builder, util, Panels.APIARY_METER, "Watching the Hive",
            "Hung on a beehive or nest, the Apiary Meter shows honey and bees.",
            "When the honey is ready, it gives a redstone signal.");
    }

    public static void compressedEntityRadar(SceneBuilder builder, SceneBuildingUtil util) {
        sensorScene(builder, util, Panels.COMPRESSED_ENTITY_RADAR, "A Wider Watch",
            "The Compressed Entity Radar counts creatures much further out.",
            "Sneaking steps the radius through 32, 48 and 64 blocks.");
    }

    public static void compressedRangefinder(SceneBuilder builder, SceneBuildingUtil util) {
        sensorScene(builder, util, Panels.COMPRESSED_RANGEFINDER, "A Longer Sight",
            "The Compressed Rangefinder sees up to 256 blocks ahead.",
            "Its comparator spans the whole range.");
    }
}

package com.more_recipes.even_more_recipes.trolley.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.trolley.ponder.TrolleyPonderTags;
import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Overhead Trolleys: the rail line, the stations, the switch and signal parts, the Sorting Yard. Structures:
 * {@code tools/ponder/trolley.py}; text: inline literals numbered by {@code tools/gen_ponder_lang.py}. Ponder runs no
 * server logic (no trolley flights), so a trolley "arriving" is a floating item icon. Numbers come from
 * {@code guide/systems/trolley.md}.
 */
public final class TrolleyScenes {

    private TrolleyScenes() {}

    private static final ResourceLocation TROLLEYS = TrolleyPonderTags.TROLLEYS;

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("overhead_rail"), id("bronze_overhead_rail"), id("steel_overhead_rail"),
                id("titanium_overhead_rail"), id("blazesteel_overhead_rail"), id("cryosteel_overhead_rail"), id("trolley"), id("express_trolley"),
                id("cargo_crate_trolley"), id("compressed_trolley"), id("trolley_depot"), id("drive_wheel"))
            .addStoryBoard("trolley/overhead_line", TrolleyScenes::overheadLine, AllCreatePonderTags.LOGISTICS, TROLLEYS);
        helper.forComponents(id("loading_station"), id("addressed_station"), id("package_stop"), id("trolley_buffer"))
            .addStoryBoard("trolley/stations", TrolleyScenes::stations, AllCreatePonderTags.LOGISTICS, TROLLEYS);
        helper.forComponents(id("rail_switch"), id("signal_block"), id("rail_booster"), id("rail_brake"), id("trolley_detector"))
            .addStoryBoard("trolley/signals", TrolleyScenes::signals, TROLLEYS);
        helper.forComponents(id("sorting_yard"))
            .addStoryBoard("trolley/sorting_yard", TrolleyScenes::sortingYard, AllCreatePonderTags.LOGISTICS, TROLLEYS);
    }

    // ---- Overhead rail line ----------------------------------------------------------------------------------------

    public static void overheadLine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trolley/overhead_line", "Running Trolleys on Overhead Rails");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos depot = util.grid().at(0, 3, 2);
        BlockPos station = util.grid().at(7, 2, 2);
        BlockPos wheel = util.grid().at(3, 3, 3);
        Selection depotSel = util.select().position(depot);
        Selection upper = util.select().fromTo(1, 3, 2, 3, 3, 2);
        Selection drop = util.select().fromTo(4, 3, 2, 4, 2, 2);
        Selection lower = util.select().fromTo(5, 2, 2, 8, 2, 2);
        Selection drive = util.select().fromTo(3, 3, 3, 3, 3, 4);

        scene.idle(5);
        scene.world().showSection(upper, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(drop, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(lower, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(4, 3, 2))
            .text("Overhead Rails join every neighbouring rail part on their own, so one block is a straight, a bend, a junction or a riser. Trolleys hang under them.");
        scene.idle(120);

        scene.world().showSection(depotSel, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(depot).add(0, .1, 0), Pointing.DOWN, 50)
            .withItem(new ItemStack(Items.MINECART));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(depot))
            .text("A Trolley is an item with its own cargo slots. A Trolley Depot stores up to 16 of them and sends them out: a redstone pulse, or Auto mode for empty ones.");
        scene.idle(120);

        scene.world().showSection(util.select().position(station), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(8, 2, 2, 8, 2, 2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(station))
            .text("With no power at all a trolley rolls downhill by gravity at 0.3 blocks per tick, as long as the route never climbs and loses a block of height every 8 rail parts.");
        scene.idle(120);

        scene.world().showSection(drive, Direction.NORTH);
        scene.idle(10);
        scene.world().setKineticSpeed(drive, 64);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(wheel, Direction.EAST))
            .text("A Drive Wheel pressed against a rail pulls trolleys along the whole line: RPM divided by 64 blocks per tick, from 16 RPM up to 4 blocks per tick. It needs 4 SU per RPM.");
        scene.idle(140);

        scene.world().setKineticSpeed(drive, 0);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(4, 3, 2))
            .text("Rails come in tiers, Frontier, Bronze, Steel, Titanium, Blazesteel and Cryosteel: top speed 1, 1.5, 2, 3, 4 and 5 blocks per tick, and 8, 12, 16, 24, 32 and 40 trolleys per line (the Compressed rail: speed 3, 48 trolleys). The slowest rail on a route sets its speed, and heavier trolleys need a better rail.");
        scene.idle(140);
    }

    // ---- Stations ----------------------------------------------------------------------------------------------------

    public static void stations(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trolley/stations", "Loading and Unloading Trolleys");
        scene.configureBasePlate(0, 0, 10);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();

        BlockPos loader = util.grid().at(1, 1, 2);
        BlockPos addressed = util.grid().at(4, 1, 2);
        BlockPos stop = util.grid().at(6, 1, 2);
        BlockPos buffer = util.grid().at(8, 1, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(0, 1, 2, 3, 1, 2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(loader))
            .text("A Loading Station holds one trolley and moves a stack every half second between it and the inventory it faces. Load fills the trolley, Unload empties it. Wrench it to switch.");
        scene.idle(120);
        scene.overlay().showControls(util.vector().topOf(loader).add(0, .1, 0), Pointing.DOWN, 50)
            .withItem(new ItemStack(Items.COBBLESTONE, 16));
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().topOf(loader))
            .text("A loaded trolley leaves when it is full or has waited three rounds with nothing more to take. It flies to a station that accepts it.");
        scene.idle(110);

        scene.world().showSection(util.select().fromTo(4, 1, 1, 5, 1, 2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showFilterSlotInput(util.vector().blockSurface(addressed, Direction.UP), Direction.UP, 100);
        scene.overlay().showControls(util.vector().topOf(addressed).add(0, .2, 0), Pointing.DOWN, 90)
            .withItem(new ItemStack(AllItems.PACKAGE_FILTER.get()));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(addressed))
            .text("An Addressed Station takes only trolleys whose address matches its Package Filter. A trolley's address is its anvil name, or the address of the first package inside. Trolleys that do not match fly on past it.");
        scene.idle(140);

        scene.world().showSection(util.select().fromTo(6, 1, 1, 7, 1, 2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(stop))
            .text("A Package Stop does the same for packages only. Put a Packager or a Frogport against it and boxes are unpacked or handed over as the trolley arrives.");
        scene.idle(130);

        scene.world().showSection(util.select().position(buffer), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(buffer))
            .text("A Trolley Buffer at the end of a line parks 4 trolleys, loaded or empty, and sends them on when redstone says so. Plain stations are dead ends; Addressed Stations and Package Stops can sit in the middle of a line.");
        scene.idle(120);
    }

    // ---- Switches, signals, boosters ----------------------------------------------------------------------------------

    public static void signals(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trolley/signals", "Switches, Signals and Speed Control");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();

        BlockPos sw = util.grid().at(2, 1, 2);
        BlockPos signal = util.grid().at(4, 1, 2);
        BlockPos booster = util.grid().at(5, 1, 2);
        BlockPos brake = util.grid().at(6, 1, 2);
        BlockPos detector = util.grid().at(7, 1, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(0, 1, 2, 3, 1, 2), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(2, 1, 0, 2, 1, 1), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showFilterSlotInput(util.vector().blockSurface(sw, Direction.UP), Direction.UP, 90);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sw))
            .text("A Rail Switch sends trolleys out of every side but its output. Powered by redstone, or with a filter on top that accepts something in the trolley, everything takes the output. Wrench a face to mark it.");
        scene.idle(130);

        scene.world().showSection(util.select().fromTo(4, 1, 2, 9, 1, 2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(signal))
            .text("A Signal Block lets one trolley through every second. It turns red, and holds the rest, while it has a trolley or is powered. A comparator reads it.");
        scene.idle(120);

        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(booster))
            .text("A powered Rail Booster adds 0.3 blocks per tick to a passing trolley, up to the rail's top speed.");
        scene.idle(120);

        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(brake))
            .text("An unpowered Rail Brake slows trolleys to 0.15 blocks per tick. Power it to let them pass at full speed.");
        scene.idle(120);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(detector))
            .text("A Trolley Detector counts trolleys and remembers the last address and cargo size. It gives a short redstone pulse for each one, and a Display Link can show its count.");
        scene.idle(130);
    }

    // ---- Sorting Yard ------------------------------------------------------------------------------------------------

    public static void sortingYard(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trolley/sorting_yard", "Sorting Trolleys by Address");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();

        BlockPos yard = util.grid().at(3, 1, 2);

        scene.idle(5);
        scene.world().showSection(util.select().position(yard), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(1, 1, 0, 5, 1, 4), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(yard))
            .text("A Sorting Yard is a switch with an address on every side. A trolley leaves through the side whose address matches its own.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().blockSurface(yard, Direction.EAST), Pointing.LEFT, 70)
            .rightClick()
            .withItem(new ItemStack(AllItems.PACKAGE_FILTER.get()));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(yard, Direction.EAST))
            .text("Right-click a side with a Package Filter that has an address to set it. A wrench or an empty sneaking hand clears it. A small marker shows which sides are set.");
        scene.idle(120);

        scene.overlay().showText(120)
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().blockSurface(yard, Direction.SOUTH))
            .text("A trolley no side matches takes a side with no address, and if every side has one it finds no route and waits. Leave one side open for strays.");
        scene.idle(130);
    }
}

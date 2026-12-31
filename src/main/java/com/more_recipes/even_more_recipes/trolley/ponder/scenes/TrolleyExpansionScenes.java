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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Trolley Expansion scenes: upgrades and paint, Route Cards and timetables, junctions and monitoring, Tanker
 * Trolleys. Structures: {@code tools/ponder/trolley.py}; text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. Ponder runs no server logic (no flights, no anvil), so trolleys and upgrades are
 * item icons. Numbers come from {@code guide/systems/trolley.md} (chats 1 to 7) and the constants of {@code Trolleys}.
 */
public final class TrolleyExpansionScenes {

    private TrolleyExpansionScenes() {}

    private static final ResourceLocation TROLLEYS = TrolleyPonderTags.TROLLEYS;

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("trolley_bearing"), id("trolley_rack"), id("trolley_lock"), id("trolley_painter"),
                id("trolley_display_stand"), id("colour_sorter"), id("cryosteel_trolley"), id("hyper_trolley"))
            .addStoryBoard("trolley/upgrades", TrolleyExpansionScenes::upgrades, AllCreatePonderTags.LOGISTICS, TROLLEYS);
        helper.forComponents(id("route_card"), id("timetable_depot"), id("waypoint_post"), id("route_copier"),
                id("station_bell"), id("rail_call_button"))
            .addStoryBoard("trolley/routes", TrolleyExpansionScenes::routes, AllCreatePonderTags.LOGISTICS, TROLLEYS);
        helper.forComponents(id("overflow_switch"), id("ratio_switch"), id("merge_gate"), id("fill_detector"),
                id("cargo_detector"), id("line_monitor"))
            .addStoryBoard("trolley/junctions", TrolleyExpansionScenes::junctions, TROLLEYS);
        helper.forComponents(id("tanker_trolley"), id("compressed_tanker_trolley"), id("insulated_tanker_trolley"),
                id("fluid_station"), id("addressed_fluid_station"), id("fluid_detector"))
            .addStoryBoard("trolley/tankers", TrolleyExpansionScenes::tankers, AllCreatePonderTags.FLUIDS, TROLLEYS);
    }

    private static ItemStack stack(String path) {
        return new ItemStack(BuiltInRegistries.ITEM.get(id(path)));
    }

    // ---- Upgrades, paint, Colour Sorter ----------------------------------------------------------------------------

    public static void upgrades(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trolley/upgrades", "Upgrading and Painting Trolleys");
        scene.configureBasePlate(0, 0, 12);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();

        BlockPos anvil = util.grid().at(1, 1, 2);
        BlockPos painter = util.grid().at(3, 1, 2);
        BlockPos stand = util.grid().at(5, 1, 2);
        BlockPos sorter = util.grid().at(9, 1, 2);

        scene.idle(5);
        scene.world().showSection(util.select().position(anvil), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(anvil).add(0, .1, 0), Pointing.DOWN, 60)
            .withItem(stack("trolley_bearing"));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(anvil))
            .text("Upgrades go on at an anvil: the trolley on the left, the upgrade on the right, one level each, one of each kind per trolley. A Trolley Bearing adds a quarter to its speed factor, a Trolley Rack adds 3 cargo slots.");
        scene.idle(140);
        scene.overlay().showControls(util.vector().topOf(anvil).add(0, .1, 0), Pointing.DOWN, 60)
            .withItem(stack("trolley_lock"));
        scene.overlay().showText(130)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(anvil))
            .text("A Trolley Lock makes the trolley unload only at an Addressed Station whose filter matches its address (its anvil name, or the address of the first package in it). Give it an address, or it can never be unloaded.");
        scene.idle(140);

        scene.world().showSection(util.select().position(painter), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().blockSurface(painter, Direction.NORTH), Pointing.RIGHT, 70)
            .rightClick()
            .withItem(stack("trolley"));
        scene.overlay().showControls(util.vector().blockSurface(painter, Direction.NORTH).add(0, -.5, 0), Pointing.LEFT, 70)
            .withItem(new ItemStack(Items.RED_DYE));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(painter))
            .text("A Trolley Painter dyes a trolley in any of the 16 colours: click it holding the trolley in one hand and a dye in the other. Painting over costs another dye. Sneak with an empty other hand to scrape the paint off.");
        scene.idle(140);

        scene.world().showSection(util.select().position(stand), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(stand))
            .text("A Trolley Display Stand shows one trolley turning slowly, paint and all. Click it with a trolley to put one on show; an empty hand takes it back. A comparator reads 15 while a trolley stands on it.");
        scene.idle(120);

        scene.world().showSection(util.select().fromTo(7, 1, 0, 11, 1, 4), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().blockSurface(sorter, Direction.EAST), Pointing.LEFT, 70)
            .rightClick()
            .withItem(new ItemStack(Items.BLUE_DYE));
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().blockSurface(sorter, Direction.EAST))
            .text("A Colour Sorter is a switch that sorts by paint. Click a face with a dye to give that exit its colour. A trolley leaves by the exit of its own colour, else by an exit with no colour; a wrench or an empty sneaking hand clears a face.");
        scene.idle(150);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(util.grid().at(7, 1, 2)))
            .text("Two kinds of trolley need a Cryosteel Overhead Rail: the Cryosteel Trolley with 54 slots, and the Hyper Trolley with 2 slots that runs at up to 8 blocks per tick.");
        scene.idle(140);
    }

    // ---- Route Cards ------------------------------------------------------------------------------------------------

    public static void routes(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trolley/routes", "Route Cards and Timetables");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos depot = util.grid().at(0, 1, 2);
        BlockPos post = util.grid().at(3, 1, 2);
        BlockPos station = util.grid().at(6, 1, 2);
        BlockPos bell = util.grid().at(6, 2, 2);
        BlockPos button = util.grid().at(6, 1, 3);
        BlockPos copier = util.grid().at(1, 1, 4);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(0, 1, 2, 2, 1, 2), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(4, 1, 2, 6, 1, 2), Direction.DOWN);
        scene.world().showSection(util.select().position(6, 1, 1), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(station).add(0, .1, 0), Pointing.DOWN, 70)
            .rightClick()
            .whileSneaking()
            .withItem(stack("route_card"));
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(station))
            .text("A Route Card holds up to 16 stops. Sneak and click a station, depot, buffer or Waypoint Post to add it; click in the air to switch between loop and one way. A trolley with a card goes only to its next stop, in order.");
        scene.idle(150);

        scene.world().showSection(util.select().position(post), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(post))
            .text("A Waypoint Post is a stop a trolley passes straight through. Name it on the card to force a route through a branch; it takes the trolley in and sends it on at once.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(station).add(0, .1, 0), Pointing.DOWN, 70)
            .rightClick()
            .withItem(stack("route_card"));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(station))
            .text("Click a stop that is already on the card to give it a condition: none, wait 5, 30 or 120 seconds, until loaded, or until empty. The trolley stays at that station until it is met.");
        scene.idle(140);

        scene.world().showSection(util.select().position(depot), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(depot).add(0, .1, 0), Pointing.DOWN, 60)
            .rightClick()
            .withItem(stack("route_card"));
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(depot))
            .text("A Timetable Depot holds a Route Card and stamps its route on every trolley it sends out. A wrench sets Manual or Auto, with a clock of 1 second, 10 seconds, 1 minute or 5 minutes. A trolley with a route of its own keeps it.");
        scene.idle(150);

        scene.world().showSection(util.select().position(copier), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(copier).add(0, .1, 0), Pointing.DOWN, 60)
            .rightClick()
            .withItem(new ItemStack(Items.PAPER));
        scene.overlay().showText(120)
            .placeNearTarget()
            .pointAt(util.vector().topOf(copier))
            .text("A Route Copier keeps a master card. Click it with paper or a blank card for a copy of the route, restarted from the first stop. An empty sneaking hand takes the master out.");
        scene.idle(130);

        scene.world().showSection(util.select().position(bell), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(bell))
            .text("A Station Bell chimes and gives a half second redstone pulse whenever a trolley arrives at the station beside it.");
        scene.idle(120);

        scene.world().showSection(util.select().position(button), Direction.NORTH);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().blockSurface(button, Direction.SOUTH))
            .text("A Rail Call Button on a Loading Station in Load mode calls an empty trolley out of the nearest depot of the line, with a route to that station. A Display Link on any stop can show the next stop and the progress.");
        scene.idle(140);
    }

    // ---- Junctions and monitoring -----------------------------------------------------------------------------------

    public static void junctions(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trolley/junctions", "Junctions and Line Monitoring");
        scene.configureBasePlate(0, 0, 12);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();

        BlockPos overflow = util.grid().at(2, 1, 3);
        BlockPos ratio = util.grid().at(4, 1, 3);
        BlockPos fill = util.grid().at(6, 1, 3);
        BlockPos cargo = util.grid().at(7, 1, 3);
        BlockPos monitor = util.grid().at(8, 1, 3);
        BlockPos merge = util.grid().at(9, 1, 3);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(0, 1, 3, 3, 1, 3), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(2, 1, 1, 2, 1, 2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(overflow))
            .text("An Overflow Switch keeps trolleys on the main line while a station beyond it can take them. When those stations are full, busy or reserved, trolleys go out of the marked side (wrench a face) instead. Redstone forces the overflow.");
        scene.idle(140);

        scene.world().showSection(util.select().fromTo(4, 1, 1, 5, 1, 3), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(ratio))
            .text("A Ratio Switch sends every 2nd, 3rd, 4th, 5th, 8th or 10th trolley out of the marked side. Click it with an empty hand to step the number. If that side has no station that takes the trolley, it stays on the main line.");
        scene.idle(140);

        scene.world().showSection(util.select().fromTo(6, 1, 3, 8, 1, 3), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(fill))
            .text("A Fill Detector gives a comparator signal from 1 to 15 for how full the passing trolley is, for one second. It never holds the trolley.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(cargo).add(0, .1, 0), Pointing.DOWN, 60)
            .withItem(new ItemStack(AllItems.FILTER.get()));
        scene.overlay().showText(120)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(cargo))
            .text("A Cargo Detector pulses redstone for 0.4 seconds when a trolley carries an item its filter accepts, or any cargo when it has no filter. A Display Link shows the last address and the matching count.");
        scene.idle(130);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(monitor))
            .text("A Line Monitor reads the whole line twice a second: trolleys in flight against the limit, and arrivals per minute. A comparator gives the share of the limit; a Display Link shows both numbers.");
        scene.idle(140);

        scene.world().showSection(util.select().fromTo(9, 1, 3, 11, 1, 5), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(merge))
            .text("A Merge Gate joins two lines into one: it lets one trolley through at a time with a one second gap, and when both lines wait the other side goes first.");
        scene.idle(150);
    }

    // ---- Tanker Trolleys --------------------------------------------------------------------------------------------

    public static void tankers(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trolley/tankers", "Carrying Fluids by Trolley");
        scene.configureBasePlate(0, 0, 10);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();

        BlockPos loader = util.grid().at(1, 1, 2);
        BlockPos detector = util.grid().at(4, 1, 2);
        BlockPos addressed = util.grid().at(6, 1, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(0, 1, 2, 3, 1, 2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(loader).add(0, .1, 0), Pointing.DOWN, 60)
            .withItem(stack("tanker_trolley"));
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(loader))
            .text("A Tanker Trolley carries one fluid: 4 buckets on a Bronze Overhead Rail or better, 8 in the Insulated Tanker (Steel rail) and 16 in the Compressed Tanker (Titanium rail). It has no item slots. A Fluid Station faces a tank and fills or drains it, 1000 mB per round, 2000 mB per second.");
        scene.idle(150);

        scene.overlay().showText(120)
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(loader, Direction.NORTH))
            .text("Load fills an empty tanker from the tank, Unload empties a full one into it. A wrench switches the mode. The tanker leaves when it is full, or when nothing more flows.");
        scene.idle(130);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(util.grid().at(2, 1, 2)))
            .text("A tanker refuses what its metal cannot hold: a Bronze one takes no acid at all, Steel and Titanium take all but superacids, and none of them take gases. Hot (from 1000 K) and cryogenic (below 150 K) fluids need the Insulated Tanker.");
        scene.idle(150);

        scene.world().showSection(util.select().position(detector), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(detector))
            .text("A Fluid Detector reads a passing tanker: a comparator signal for how full it is, and a Display Link shows the millibuckets and the fluid. Other trolleys run through unnoticed.");
        scene.idle(130);

        scene.world().showSection(util.select().fromTo(5, 1, 1, 8, 1, 2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showFilterSlotInput(util.vector().blockSurface(addressed, Direction.UP), Direction.UP, 100);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(addressed))
            .text("An Addressed Fluid Station takes only tankers whose name matches its Package Filter, and can sit in the middle of a line. It is the one place a locked tanker can unload.");
        scene.idle(150);
    }
}

package com.more_recipes.even_more_recipes.trolley.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.trolley.ponder.TrolleyPonderTags;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.createmod.catnip.math.Pointing;

/**
 * Trolley Automation scenes: upgrades and servicing, workshop, dispatch, stock orders, bulk freight, trains.
 * Structures: {@code tools/ponder/trolley.py}; text is numbered by {@code tools/gen_ponder_lang.py} (inline, in order).
 * Ponder runs no server logic, so trolleys and upgrades are item icons. Numbers match {@code guide/systems/trolley.md}.
 */
public final class TrolleyAutomationScenes {

    private TrolleyAutomationScenes() {}

    private static final ResourceLocation TROLLEYS = TrolleyPonderTags.TROLLEYS;

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("trolley_bearing_ii"), id("trolley_rack_ii"), id("trolley_address_plate"), id("trolley_cargo_filter"), id("self_drive_motor"), id("upgrade_bench"), id("upgrade_template"), id("trolley_service_bay"), id("lubricator_arm"), id("wear_detector"), id("trolley_maintenance_kit"), id("sealed_bearing"))
            .addStoryBoard("trolley/tuning", TrolleyAutomationScenes::tuning, AllCreatePonderTags.LOGISTICS, TROLLEYS);
        helper.forComponents(id("trolley_inserter"), id("trolley_assembler"), id("auto_painter"), id("route_programmer"), id("cargo_dumper"), id("bulk_loader"), id("trolley_ejector"))
            .addStoryBoard("trolley/workshop", TrolleyAutomationScenes::workshop, AllCreatePonderTags.LOGISTICS, TROLLEYS);
        helper.forComponents(id("dispatch_controller"), id("demand_station"), id("parking_yard"), id("dispatch_monitor"), id("priority_tag"))
            .addStoryBoard("trolley/dispatch", TrolleyAutomationScenes::dispatch, AllCreatePonderTags.LOGISTICS, TROLLEYS);
        helper.forComponents(id("order_ticket"), id("freight_requester"), id("stock_loading_station"), id("restock_station"), id("freight_board"), id("shortage_alarm"), id("gauge_station"), id("batch_station"), id("cross_dock"), id("overflow_warehouse"), id("address_switch"), id("return_stamp"))
            .addStoryBoard("trolley/orders", TrolleyAutomationScenes::orders, AllCreatePonderTags.LOGISTICS, TROLLEYS);
        helper.forComponents(id("vault_dock"), id("compressed_vault_dock"), id("fluid_dock"), id("floor_grabber"), id("freight_trolley"), id("hopper_trolley"))
            .addStoryBoard("trolley/freight", TrolleyAutomationScenes::freight, AllCreatePonderTags.LOGISTICS, TROLLEYS);
        helper.forComponents(id("tractor_trolley"), id("trolley_coupler"), id("decoupling_yard"), id("train_station"), id("train_signal"), id("train_board"))
            .addStoryBoard("trolley/trains", TrolleyAutomationScenes::trains, AllCreatePonderTags.LOGISTICS, TROLLEYS);
    }

    /** Raises the whole line, one column at a time. */
    private static void show(CreateSceneBuilder scene, SceneBuildingUtil util, int from, int width) {
        scene.configureBasePlate(0, 0, width);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();
        scene.idle(5);
        for (int x = from; x < width; x++) {
            scene.world().showSection(util.select().fromTo(x, 1, 0, x, 2, 5), Direction.DOWN);
            scene.idle(2);
        }
        scene.idle(10);
    }

    private static void hold(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos pos, String item) {
        scene.overlay().showControls(util.vector().topOf(pos).add(0, .1, 0), Pointing.DOWN, 60)
            .withItem(new ItemStack(BuiltInRegistries.ITEM.get(id(item))));
    }

    public static void tuning(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trolley/tuning", "Upgrading and Servicing Trolleys");
        show(scene, util, 0, 11);
        BlockPos p0 = util.grid().at(0, 1, 4);
        hold(scene, util, p0, "trolley_bearing_ii");
        scene.overlay().showText(133)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p0))
            .text("Higher upgrades go on at an anvil and the one they replace comes back. New ones: Bearing II and III, Rack II and III, an Address Plate, a Cargo Filter and a Self-Drive Motor that needs no Drive Wheel.");
        scene.idle(143);
        BlockPos p1 = util.grid().at(2, 1, 2);
        hold(scene, util, p1, "upgrade_template");
        scene.overlay().showText(127)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p1))
            .text("An Upgrade Bench fits upgrades from the chest behind it onto passing trolleys, one at a time; in Unload mode it takes them off. An Upgrade Template put in it copies one trolley's exact setup.");
        scene.idle(137);
        BlockPos p2 = util.grid().at(4, 1, 2);
        hold(scene, util, p2, "trolley_maintenance_kit");
        scene.overlay().showText(98)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(p2))
            .text("Trolleys wear as they travel and slow down after 2000 blocks, never breaking. A Service Bay uses a Maintenance Kit from its chest on a due trolley.");
        scene.idle(108);
        BlockPos p3 = util.grid().at(6, 1, 2);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(p3))
            .text("A Lubricator Arm oils passing trolleys from its lubricant tank: a temporary speed bonus that depends on the grade of oil.");
        scene.idle(100);
        BlockPos p4 = util.grid().at(8, 1, 2);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(p4))
            .text("A Wear Detector pulses redstone for a trolley due for service, and a comparator reads how worn it is.");
        scene.idle(100);
    }

    public static void workshop(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trolley/workshop", "The Trolley Workshop");
        show(scene, util, 0, 13);
        BlockPos p0 = util.grid().at(0, 1, 2);
        hold(scene, util, p0, "trolley");
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p0))
            .text("A Trolley Inserter puts trolleys from belts, funnels and chests onto the line.");
        scene.idle(100);
        BlockPos p1 = util.grid().at(2, 1, 2);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p1))
            .text("A Trolley Assembler builds the trolley named in its filter slot from parts in the chest behind it, using the normal crafting recipe, then sends it on.");
        scene.idle(110);
        BlockPos p2 = util.grid().at(4, 1, 2);
        hold(scene, util, p2, "trolley");
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p2))
            .text("An Auto Painter dyes passing trolleys with the dye picked in its filter slot; a wrench makes it scrape paint off instead.");
        scene.idle(100);
        BlockPos p3 = util.grid().at(6, 1, 2);
        hold(scene, util, p3, "route_card");
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p3))
            .text("A Route Programmer writes the Route Card in its chest onto passing trolleys, or clears their routes.");
        scene.idle(100);
        BlockPos p4 = util.grid().at(8, 1, 2);
        scene.overlay().showText(96)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(p4))
            .text("A Cargo Dumper empties every stack at once. A Bulk Loader fills a trolley at once, leaving when it is full or after 30 seconds with nothing more.");
        scene.idle(106);
        BlockPos p5 = util.grid().at(12, 1, 2);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(p5))
            .text("A Trolley Ejector takes trolleys off the line into an inventory.");
        scene.idle(100);
    }

    public static void dispatch(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trolley/dispatch", "Smart Dispatch");
        show(scene, util, 0, 9);
        BlockPos p0 = util.grid().at(0, 1, 2);
        hold(scene, util, p0, "trolley");
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p0))
            .text("A Parking Yard stores up to 32 trolleys and never sends one by itself.");
        scene.idle(100);
        BlockPos p1 = util.grid().at(4, 1, 2);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p1))
            .text("A Demand Station watches the chest behind it. When the filtered item runs over, or short of, the set amount, it asks for a trolley.");
        scene.idle(100);
        BlockPos p2 = util.grid().at(2, 1, 2);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(p2))
            .text("A Dispatch Controller anywhere on the line sends the nearest fitting trolley, and brings idle empties home.");
        scene.idle(100);
        BlockPos p3 = util.grid().at(4, 1, 2);
        hold(scene, util, p3, "priority_tag");
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(p3))
            .text("A Priority Tag raises a Demand Station, or a trolley, to High, Urgent or Critical: it is served first.");
        scene.idle(100);
        BlockPos p4 = util.grid().at(6, 1, 2);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(p4))
            .text("A Dispatch Monitor shows unmet requests, parked trolleys and dispatches per minute.");
        scene.idle(100);
    }

    public static void orders(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trolley/orders", "Ordering from the Stock Network");
        show(scene, util, 0, 11);
        BlockPos p0 = util.grid().at(0, 1, 1);
        hold(scene, util, p0, "order_ticket");
        scene.overlay().showText(102)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p0))
            .text("Sneak-use an Order Ticket on a stock network block to tune it, then add up to nine items. A Freight Requester orders the whole ticket on a redstone pulse.");
        scene.idle(112);
        BlockPos p1 = util.grid().at(2, 1, 1);
        scene.overlay().showText(106)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p1))
            .text("A Stock Loading Station loads its trolley to the ticket amounts and orders what is missing. A Restock Station keeps the stock behind it topped up to the ticket.");
        scene.idle(116);
        BlockPos p2 = util.grid().at(6, 1, 1);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(p2))
            .text("A Freight Board lists the open orders. A Shortage Alarm orders nothing: it warns while the network is short.");
        scene.idle(100);
        BlockPos p3 = util.grid().at(0, 1, 4);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(p3))
            .text("A Gauge Station takes its orders from Factory Gauges mounted on it. A Batch Station loads only exact batches.");
        scene.idle(100);
        BlockPos p4 = util.grid().at(4, 1, 4);
        scene.overlay().showText(92)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p4))
            .text("A Cross-dock splits a trolley with several addresses into empty trolleys, and an Overflow Warehouse takes whatever has nowhere else to go.");
        scene.idle(102);
        BlockPos p5 = util.grid().at(8, 1, 4);
        hold(scene, util, p5, "return_stamp");
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(p5))
            .text("An Address Switch turns off matching addresses. A Return Stamp on a loading station brings emptied trolleys back to it.");
        scene.idle(100);
    }

    public static void freight(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trolley/freight", "Bulk Freight");
        show(scene, util, 0, 9);
        BlockPos p0 = util.grid().at(0, 1, 2);
        hold(scene, util, p0, "freight_trolley");
        scene.overlay().showText(99)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p0))
            .text("A Vault Dock moves 32 stacks at a time between a trolley and an Item Vault; the Compressed Vault Dock moves 128. A Freight Trolley carries 45 stacks.");
        scene.idle(109);
        BlockPos p1 = util.grid().at(4, 1, 2);
        hold(scene, util, p1, "tanker_trolley");
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(p1))
            .text("A Fluid Dock fills or drains tankers far faster than a Fluid Station.");
        scene.idle(100);
        BlockPos p2 = util.grid().at(6, 1, 2);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(p2))
            .text("A Floor Grabber picks dropped items from the area below it into a waiting trolley.");
        scene.idle(100);
        BlockPos p3 = util.grid().at(8, 1, 2);
        hold(scene, util, p3, "hopper_trolley");
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p3))
            .text("A Hopper Trolley drops its cargo into inventories under the rail parts it passes.");
        scene.idle(100);
    }

    public static void trains(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trolley/trains", "Trolley Trains");
        show(scene, util, 0, 11);
        BlockPos p0 = util.grid().at(0, 1, 2);
        hold(scene, util, p0, "tractor_trolley");
        scene.overlay().showText(92)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p0))
            .text("A Trolley Coupler hooks up to four trolleys behind a Tractor Trolley. It leaves when full, or on a redstone signal with at least one wagon.");
        scene.idle(102);
        BlockPos p1 = util.grid().at(6, 1, 2);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p1))
            .text("A Train Station loads or unloads every car of a train in turn.");
        scene.idle(100);
        BlockPos p2 = util.grid().at(2, 1, 2);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(p2))
            .text("A Train Signal keeps the line closed for longer behind a longer train, and a Train Board reads the trains that pass.");
        scene.idle(100);
        BlockPos p3 = util.grid().at(8, 1, 2);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(p3))
            .text("A Decoupling Yard sends the wagons on one at a time, each to its own destination, then the tractor.");
        scene.idle(100);
    }
}

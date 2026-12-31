package com.more_recipes.even_more_recipes.indlog.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.indlog.ponder.IndLogPonderTags;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import com.more_recipes.even_more_recipes.indlog.floor.IndFloor;
import com.more_recipes.even_more_recipes.indlog.freight.FreightKit;
import com.more_recipes.even_more_recipes.travel.TravelKit;
import java.util.ArrayList;
import java.util.List;

/**
 * Industrial Logistics: the production line parts, freight, bulk fluid and gas, the factory floor and the Compressed /
 * Supercompressed twins. Structures: {@code tools/ponder/indlog.py}; text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. Ponder runs no server logic, so each scene shows the blocks one by one and explains
 * them; numbers come from {@code guide/systems/industrial-logistics.md}.
 */
public final class IndLogScenes {

    private IndLogScenes() {}

    private static final ResourceLocation INDLOG = IndLogPonderTags.INDLOG;

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("line_feeder"), id("fluid_production_port"), id("production_planner"))
            .addStoryBoard("indlog/line_production", IndLogScenes::lineProduction, AllCreatePonderTags.LOGISTICS, INDLOG);
        helper.forComponents(id("line_efficiency_meter"), id("andon_tower"), id("shift_timer"))
            .addStoryBoard("indlog/line_monitoring", IndLogScenes::lineMonitoring, AllCreatePonderTags.LOGISTICS, INDLOG);
        List<ResourceLocation> freight = new ArrayList<>(List.of(id("container_packager"), id("pallet_wrapper"), id("freight_frogport"),
                id("freight_postbox")));
        FreightKit.packagers().forEach(m -> freight.add(m.block().getId()));
        helper.forComponents(freight.toArray(ResourceLocation[]::new))
            .addStoryBoard("indlog/freight", IndLogScenes::freight, AllCreatePonderTags.LOGISTICS, INDLOG);
        helper.forComponents(id("canister_rack"), id("cylinder_rack"), id("fluid_router"), id("pumping_station"))
            .addStoryBoard("indlog/bulk", IndLogScenes::bulk, INDLOG);
        List<ResourceLocation> rollers = new ArrayList<>(List.of(id("gravity_roller"), id("steel_gravity_roller"),
                id("blazesteel_gravity_roller")));
        TravelKit.rollers().forEach(roller -> rollers.add(id(roller)));
        helper.forComponents(rollers.toArray(ResourceLocation[]::new))
            .addStoryBoard("indlog/gravity_rollers", IndLogScenes::gravityRollers, INDLOG);
        helper.forComponents(id("freight_lift"))
            .addStoryBoard("indlog/freight_lift", IndLogScenes::freightLift, AllCreatePonderTags.LOGISTICS, INDLOG);
        List<ResourceLocation> warehouse = new ArrayList<>(List.of(id("racking_bay"), id("heavy_racking_bay"),
                id("compressed_racking_bay"), id("picking_display"), id("cross_dock_gate")));
        IndFloor.tableRacks().forEach(m -> warehouse.add(m.block().getId()));
        helper.forComponents(warehouse.toArray(ResourceLocation[]::new))
            .addStoryBoard("indlog/warehouse", IndLogScenes::warehouse, AllCreatePonderTags.LOGISTICS, INDLOG);
        helper.forComponents(id("compressed_line_feeder"), id("supercompressed_line_feeder"),
                id("compressed_container_packager"), id("supercompressed_container_packager"),
                id("compressed_pumping_station"), id("supercompressed_pumping_station"))
            .addStoryBoard("indlog/twin_tiers", IndLogScenes::twinTiers, INDLOG);
    }

    public static void lineProduction(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("indlog/line_production", "Feeding Whole Production Lines");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(0.8f);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos p0 = util.grid().at(1, 1, 3);
        scene.world().showSection(util.select().position(p0), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p0))
            .text("The Line Feeder is a Production Port for whole production lines. Besides everything a Production Port feeds, it orders for Frame controllers and Grand Multiblock hatches (an input hatch orders, an output hatch only packs). Batches go up to 64.");
        scene.idle(130);

        BlockPos p1 = util.grid().at(3, 1, 3);
        scene.world().showSection(util.select().position(p1), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p1))
            .text("The Fluid Production Port also orders the recipe's fluids, as filled Canisters through a Fluid Packager. It pours them into the machine's tank and sends the empties to a sign that starts with Empties.");
        scene.idle(130);

        BlockPos p2 = util.grid().at(5, 1, 3);
        scene.world().showSection(util.select().position(p2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p2))
            .text("The Production Planner is a Dispatch Core that plans goals four levels deep, re-planning every 3 seconds. It shares the Dispatch Core's screen and Display Source.");
        scene.idle(130);
    }

    public static void lineMonitoring(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("indlog/line_monitoring", "Watching the Line");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(0.8f);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos p0 = util.grid().at(1, 1, 3);
        scene.world().showSection(util.select().position(p0), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p0))
            .text("The Line Efficiency Meter reads up to six Production Ports next to it: supplied, starved and idle shares, items per minute and finished cycles. Its comparator signal is the supplied share, 0 to 15, and a Display Link can show it.");
        scene.idle(130);

        BlockPos p1 = util.grid().at(3, 1, 3);
        scene.world().showSection(util.select().position(p1), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p1))
            .text("The Andon Tower lights green when the ports next to it run, amber when they miss ingredients and red when an output is blocked or a port has no machine, product, recipe or Frogport.");
        scene.idle(130);

        BlockPos p2 = util.grid().at(5, 1, 3);
        scene.world().showSection(util.select().position(p2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p2))
            .text("The Shift Timer powers all of its sides during a window of the day. Set the start hour, the length in hours and how many days apart on its three value boxes.");
        scene.idle(130);
    }

    public static void freight(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("indlog/freight", "Moving Freight");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(0.7f);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos p0 = util.grid().at(1, 1, 4);
        scene.world().showSection(util.select().position(p0), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p0))
            .text("The Container Packager packs up to 81 stacks into a Freight Container, three Cargo Crates' worth. It unpacks any package too. Freight is heavy: it only travels on Reinforced Chains and only Freight ports take it.");
        scene.idle(130);

        BlockPos p1 = util.grid().at(3, 1, 4);
        scene.world().showSection(util.select().position(p1), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p1))
            .text("The Pallet Wrapper wraps one item type at a time into a 108-slot Pallet. Pulse it with redstone: a pallet is always a single item.");
        scene.idle(130);

        BlockPos p2 = util.grid().at(5, 1, 4);
        scene.world().showSection(util.select().position(p2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p2))
            .text("The Freight Frogport reaches 32 blocks and throws three times as fast as a Cargo Frogport. It holds Freight Containers and Pallets as well as crates.");
        scene.idle(130);

        BlockPos p3 = util.grid().at(7, 1, 4);
        scene.world().showSection(util.select().position(p3), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p3))
            .text("The Freight Postbox is a Cargo Postbox that also takes freight from trains. Address freight to Freight ports: a plain Cargo port refuses it.");
        scene.idle(130);
    }

    public static void bulk(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("indlog/bulk", "Bulk Fluids and Gas");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(0.7f);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos p0 = util.grid().at(1, 1, 4);
        scene.world().showSection(util.select().position(p0), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p0))
            .text("The Canister Rack holds six Canisters, including the 512-bucket Tank Container. Loading, it fills them from pipes; a wrench flips it to unloading. Only finished items leave it, so a hopper or Packager takes full Canisters.");
        scene.idle(130);

        BlockPos p1 = util.grid().at(3, 1, 4);
        scene.world().showSection(util.select().position(p1), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p1))
            .text("The Cylinder Rack does the same for eight Gas Cylinders. A cylinder that cannot take the piped fluid never counts as full.");
        scene.idle(130);

        BlockPos p2 = util.grid().at(5, 1, 4);
        scene.world().showSection(util.select().position(p2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p2))
            .text("The Fluid Router sends fluid from its input face to the output faces by filter. Click a face with anything holding a fluid to set it; sneak with an empty hand clears it. An unfiltered face takes the rest.");
        scene.idle(130);

        BlockPos p3 = util.grid().at(7, 1, 4);
        scene.world().showSection(util.select().position(p3), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p3))
            .text("The Pumping Station moves 4 mB per tick per RPM from the tank or handler behind it into the one in front, at 8 stress units per RPM, with no pipe. Thick fluids move slower.");
        scene.idle(130);
    }

    public static void gravityRollers(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("indlog/gravity_rollers", "Letting Gravity Carry It");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(0.8f);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos p0 = util.grid().at(1, 1, 3);
        scene.world().showSection(util.select().position(p0), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p0))
            .text("The Gravity Roller is a four-step ramp that carries whatever stands on it downhill, with no power. Put the next ramp one block lower. It moves 0.07 blocks per tick.");
        scene.idle(130);

        BlockPos p1 = util.grid().at(3, 1, 3);
        scene.world().showSection(util.select().position(p1), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p1))
            .text("The Steel Gravity Roller carries 0.13 blocks per tick, nearly twice as fast.");
        scene.idle(130);

        BlockPos p2 = util.grid().at(5, 1, 3);
        scene.world().showSection(util.select().position(p2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p2))
            .text("The Blazesteel Gravity Roller carries 0.22 blocks per tick. At the foot a ramp feeds an inventory, like a Roller Conveyor.");
        scene.idle(130);
    }

    public static void freightLift(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("indlog/freight_lift", "Lifting Packages");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(0.8f);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos p0 = util.grid().at(2, 1, 2);
        scene.world().showSection(util.select().position(p0), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p0))
            .text("The Freight Lift carries one package at a time (also crates, containers and pallets) along its column to the nearest lift above or below. It needs rotation on its shaft: 4 stress units per RPM, and one shaft can drive a whole column.");
        scene.idle(130);

        BlockPos p1 = util.grid().at(2, 5, 2);
        scene.world().showSection(util.select().position(p1), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p1))
            .text("The package leaves through the lift's door into the inventory in front. Right-click with an empty hand to switch between sending up and sending down. A lift only departs when the partner is empty; range 64 blocks.");
        scene.idle(130);
    }

    public static void warehouse(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("indlog/warehouse", "Storing and Picking");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(0.6f);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos p0 = util.grid().at(1, 1, 5);
        scene.world().showSection(util.select().position(p0), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p0))
            .text("The Racking Bay stores items in lanes: 6 lanes of 8 stacks, one item type per lane. A lane frees itself when empty unless pinned (sneak-click pins). A Packager or Stock Ticker sees everything in it.");
        scene.idle(130);

        BlockPos p1 = util.grid().at(3, 1, 5);
        scene.world().showSection(util.select().position(p1), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p1))
            .text("The Heavy Racking Bay has 9 lanes of 16 stacks.");
        scene.idle(130);

        BlockPos p2 = util.grid().at(5, 1, 5);
        scene.world().showSection(util.select().position(p2), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p2))
            .text("The Compressed Racking Bay has 12 lanes of 32 stacks. Its comparator signal is the fill of the lanes in use.");
        scene.idle(130);

        BlockPos p3 = util.grid().at(7, 1, 5);
        scene.world().showSection(util.select().position(p3), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p3))
            .text("The Picking Display shows an Order Slip: for each line the count in the inventory behind it against the count wanted. It powers its sides when everything is picked.");
        scene.idle(130);

        BlockPos p4 = util.grid().at(9, 1, 5);
        scene.world().showSection(util.select().position(p4), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(p4))
            .text("The Cross-Dock Gate sorts packages by address: a package matching the sign on the gate goes straight ahead, the others to its sides. With no sign everything goes ahead.");
        scene.idle(130);
    }

    public static void twinTiers(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("indlog/twin_tiers", "Compressed and Supercompressed Logistics");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.showBasePlate();
        scene.idle(5);

        BlockPos feeder = util.grid().at(3, 1, 1);
        scene.world().showSection(util.select().fromTo(1, 1, 1, 5, 1, 1), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(feeder))
            .text("The Line Feeder in three tiers: Batches up to 64, 256 and 1024 crafts, and an order every 40, 20 and 13 ticks. Same recipes and tuning.");
        scene.idle(140);

        BlockPos packager = util.grid().at(3, 1, 3);
        scene.world().showSection(util.select().fromTo(1, 1, 3, 5, 1, 3), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(packager))
            .text("The Container Packager packs and unpacks 1x, 2x and 3x as fast, on top of a Packager Drive. Still 81 stacks per Freight Container.");
        scene.idle(140);

        BlockPos pump = util.grid().at(3, 1, 5);
        scene.world().showSection(util.select().fromTo(1, 1, 5, 5, 1, 5), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pump))
            .text("The Pumping Station moves 4, 32 and 96 mB per tick per RPM, at 8, 64 and 256 stress units per RPM. Each tier is made from the one before it with sheet blocks of Steel, then Blazesteel, and a Thermal Mechanism.");
        scene.idle(140);
    }
}

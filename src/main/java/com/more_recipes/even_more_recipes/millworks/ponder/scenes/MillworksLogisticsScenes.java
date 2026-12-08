package com.more_recipes.even_more_recipes.millworks.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.lubrication.Lubrication;
import com.more_recipes.even_more_recipes.millworks.conveyance.BucketElevatorBlock;
import com.more_recipes.even_more_recipes.millworks.conveyance.Conveyance;
import com.more_recipes.even_more_recipes.millworks.kinetic.BronzeShaftBushingBlock;
import com.more_recipes.even_more_recipes.millworks.ponder.MillworksPonderTags;
import com.more_recipes.even_more_recipes.millworks.railway.RailwayCrossingGateBlock;
import com.more_recipes.even_more_recipes.millworks.railway.SemaphoreSignalBlock;
import com.more_recipes.even_more_recipes.millworks.railway.WaterCraneBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Millworks group P2: Pneumatic Tubes, Bucket Elevator, Semaphore Signal, Water Crane, Bronze Shaft Bushing, Scissor Lift
 * and Engine Order Telegraph. Structures: {@code tools/ponder/millworks_p2.py}
 * ({@code assets/createevenmorerecipes/ponder/millworks/<name>.nbt}); text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. Ponder runs no server logic (no tube items, no train, no signal block entity), so
 * states, speeds and results are set by hand; items that "arrive" are shown as floating item icons. Numbers come from
 * {@code guide/systems/millworks.md} (M6b, M7a, M7b, M9, M10).
 */
public final class MillworksLogisticsScenes {

    private MillworksLogisticsScenes() {}

    private static final ResourceLocation MILLWORKS = MillworksPonderTags.MILLWORKS;

    /** Called from {@code MillworksPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("pneumatic_tube"), id("pneumatic_tube_junction"), id("pneumatic_tube_endpoint"), id("air_compressor"))
            .addStoryBoard("millworks/pneumatic_tubes", MillworksLogisticsScenes::pneumaticTubes, MILLWORKS);
        helper.forComponents(id("bucket_elevator"), id("compressed_bucket_elevator"), id("item_counter"))
            .addStoryBoard("millworks/bucket_elevator", MillworksLogisticsScenes::bucketElevator, AllCreatePonderTags.LOGISTICS, MILLWORKS);
        helper.forComponents(id("semaphore_signal"), id("buffer_stop"), id("railway_crossing_gate"))
            .addStoryBoard("millworks/semaphore_signal", MillworksLogisticsScenes::semaphoreSignal, MILLWORKS);
        helper.forComponents(id("water_crane"))
            .addStoryBoard("millworks/water_crane", MillworksLogisticsScenes::waterCrane, MILLWORKS);
        helper.forComponents(id("bronze_shaft_bushing"))
            .addStoryBoard("millworks/bronze_bushing", MillworksLogisticsScenes::bronzeBushing, AllCreatePonderTags.KINETIC_RELAYS, MILLWORKS);
        helper.forComponents(id("scissor_lift"))
            .addStoryBoard("millworks/scissor_lift", MillworksLogisticsScenes::scissorLift, AllCreatePonderTags.KINETIC_APPLIANCES, MILLWORKS);
        helper.forComponents(id("engine_order_telegraph"))
            .addStoryBoard("millworks/engine_telegraph", MillworksLogisticsScenes::engineTelegraph, MILLWORKS);
    }

    // ---- Pneumatic Tubes -----------------------------------------------------------------------------------------

    public static void pneumaticTubes(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/pneumatic_tubes", "Moving Items through Pneumatic Tubes");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos sourceEnd = util.grid().at(1, 1, 3);
        BlockPos junctionPos = util.grid().at(4, 1, 3);
        BlockPos eastEnd = util.grid().at(7, 1, 3);
        BlockPos northEnd = util.grid().at(4, 1, 2);
        BlockPos fanPos = util.grid().at(3, 1, 4);
        BlockPos compressorPos = util.grid().at(6, 1, 4);
        BlockPos compressorTube = util.grid().at(6, 1, 3);
        Selection source = util.select().fromTo(0, 1, 3, 1, 1, 3);
        Selection firstTubes = util.select().fromTo(2, 1, 3, 3, 1, 3);
        Selection junction = util.select().position(junctionPos);
        Selection eastLine = util.select().fromTo(5, 1, 3, 8, 1, 3);
        Selection northLine = util.select().fromTo(4, 1, 1, 4, 1, 2);
        Selection fan = util.select().fromTo(3, 1, 4, 3, 1, 5);
        Selection compressor = util.select().fromTo(6, 1, 4, 6, 1, 5);

        scene.idle(5);
        scene.world().showSection(source, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(sourceEnd))
            .text("A Pneumatic Tube Endpoint set to extract pulls stacks out of the inventory it touches and sends them down the tubes.");
        scene.idle(110);

        scene.world().showSection(firstTubes, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(junction, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(eastLine, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(northLine, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(eastEnd))
            .text("Pneumatic Tubes connect to each other on their own. Endpoints set to insert, the default when placed, take the stacks that arrive and put them into their inventory.");
        scene.idle(120);

        scene.overlay().showFilterSlotInput(util.vector().blockSurface(junctionPos, Direction.UP), Direction.UP, 100);
        scene.overlay().showControls(util.vector().topOf(junctionPos).add(0, .2, 0), Pointing.DOWN, 90)
            .withItem(new ItemStack(Items.COBBLESTONE));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(junctionPos))
            .text("A Tube Junction with a filter sends matching stacks out of its marked side only, and every other stack through its other sides. Wrench a face to mark it.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(northEnd).add(0, .3, -1), Pointing.DOWN, 50)
            .withItem(new ItemStack(Items.COBBLESTONE, 10));
        scene.overlay().showControls(util.vector().topOf(eastEnd).add(0, .3, 1), Pointing.DOWN, 50)
            .withItem(new ItemStack(Items.DIRT, 10));
        scene.overlay().showText(80)
            .placeNearTarget()
            .pointAt(util.vector().topOf(northEnd))
            .text("The cobblestone ends up in the northern chest, everything else in the eastern one.");
        scene.idle(90);

        scene.world().showSection(fan, Direction.NORTH);
        scene.idle(10);
        scene.world().setKineticSpeed(fan, 64);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(fanPos, Direction.NORTH))
            .text("Tubes need air. An Encased Fan blowing into an open tube end is enough: stacks fly at the fan's speed in RPM divided by 64, up to 4 blocks per tick.");
        scene.idle(130);

        scene.world().setKineticSpeed(fan, 0);
        scene.world().hideSection(fan, Direction.SOUTH);
        scene.idle(20);
        scene.world().modifyBlock(compressorTube, state -> state.setValue(BlockStateProperties.SOUTH, true), false);
        scene.world().showSection(compressor, Direction.NORTH);
        scene.idle(10);
        scene.world().setKineticSpeed(compressor, 64);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(compressorPos, Direction.NORTH))
            .text("An Air Compressor is the proper source. It needs at least 32 RPM, its front connects to a tube, and the stacks fly at its RPM divided by 32, up to 8 blocks per tick.");
        scene.idle(140);
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().centerOf(junctionPos))
            .text("Each network keeps up to 32 stacks in flight at once. Stacks that cannot be delivered wait in their endpoint.");
        scene.idle(110);
    }

    // ---- Bucket Elevator -----------------------------------------------------------------------------------------

    private static void elevatorColumn(CreateSceneBuilder scene, boolean compressed) {
        BucketElevatorBlock.Part[] parts = {BucketElevatorBlock.Part.BOTTOM, BucketElevatorBlock.Part.MIDDLE,
            BucketElevatorBlock.Part.MIDDLE, BucketElevatorBlock.Part.TOP};
        for (int i = 0; i < parts.length; i++) {
            var block = compressed ? Conveyance.COMPRESSED_BUCKET_ELEVATOR.get() : Conveyance.BUCKET_ELEVATOR.get();
            scene.world().setBlock(new BlockPos(2, 1 + i, 2), block.defaultBlockState()
                .setValue(BucketElevatorBlock.FACING, Direction.SOUTH).setValue(BucketElevatorBlock.PART, parts[i]), false);
        }
    }

    public static void bucketElevator(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/bucket_elevator", "Lifting Items with the Bucket Elevator");
        scene.configureBasePlate(0, 0, 6);
        scene.scaleSceneView(.7f);
        scene.showBasePlate();

        BlockPos bottomPos = util.grid().at(2, 1, 2);
        BlockPos topPos = util.grid().at(2, 4, 2);
        BlockPos outChest = util.grid().at(2, 4, 3);
        BlockPos counterPos = util.grid().at(2, 5, 3);
        Selection column = util.select().fromTo(2, 1, 2, 2, 4, 2);
        Selection drive = util.select().fromTo(0, 1, 2, 1, 1, 2);
        Selection outlet = util.select().position(outChest);
        Selection input = util.select().fromTo(3, 1, 2, 3, 2, 2);
        Selection counter = util.select().position(counterPos);

        scene.idle(5);
        scene.world().showSection(util.select().position(bottomPos), Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(util.select().fromTo(2, 2, 2, 2, 3, 2), Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(util.select().position(topPos), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(outlet, Direction.NORTH);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(topPos, Direction.SOUTH))
            .text("Bucket Elevators stack into a column of up to 32 blocks. The top block pushes items out of its front, into a chest, belt or funnel, or drops them if nothing is there.");
        scene.idle(120);

        scene.world().showSection(drive, Direction.EAST);
        scene.idle(10);
        scene.world().setKineticSpeed(column.copy().add(drive), 32);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(bottomPos, Direction.WEST))
            .text("Rotation goes into the bottom block, from either side. Each block of height costs 1 SU per RPM, and the column carries 1 item per second for every 8 RPM.");
        scene.idle(120);

        scene.world().showSection(input, Direction.WEST);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(util.grid().at(3, 2, 2)).add(0, .1, 0), Pointing.DOWN, 40)
            .withItem(new ItemStack(Items.IRON_INGOT, 8));
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(bottomPos, Direction.EAST))
            .text("Anything that can insert into an inventory feeds it at the bottom: hoppers, belts, funnels, chutes or Mechanical Arms.");
        scene.idle(110);
        scene.overlay().showControls(util.vector().topOf(outChest).add(0, .1, 0), Pointing.DOWN, 60)
            .withItem(new ItemStack(Items.IRON_INGOT, 8));
        scene.idle(20);
        scene.overlay().showText(90)
            .placeNearTarget()
            .pointAt(util.vector().topOf(outChest))
            .text("The items travel up the column and come out of the top into the chest.");
        scene.idle(100);

        scene.world().setKineticSpeed(column.copy().add(drive), 0);
        elevatorColumn(scene, true);
        scene.world().setKineticSpeed(column.copy().add(drive), 32);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(topPos, Direction.EAST))
            .text("The Compressed Bucket Elevator, made of Blazesteel, carries four times as many items per second at the same speed.");
        scene.idle(120);

        scene.world().showSection(counter, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(counterPos, Direction.EAST))
            .text("An Item Counter watches the inventory, belt or chute it is placed against and counts what arrives. It pulses redstone after every set number of items, and a Display Link can show the total or the items per minute.");
        scene.idle(140);
    }

    // ---- Semaphore Signal ----------------------------------------------------------------------------------------

    private static void aspect(CreateSceneBuilder scene, SemaphoreSignalBlock.Aspect aspect) {
        for (int y = 1; y <= 2; y++)
            scene.world().modifyBlock(new BlockPos(2, y, 2), state -> state.setValue(SemaphoreSignalBlock.ASPECT, aspect), false);
    }

    public static void semaphoreSignal(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/semaphore_signal", "Showing Train Signals with the Semaphore");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos semaphore = util.grid().at(2, 1, 2);
        BlockPos gatePos = util.grid().at(5, 1, 2);
        BlockPos bufferPos = util.grid().at(8, 1, 3);
        Selection track = util.select().fromTo(0, 1, 3, 7, 1, 3);
        Selection post = util.select().fromTo(2, 1, 2, 2, 2, 2);
        Selection gate = util.select().position(gatePos);
        Selection buffer = util.select().position(bufferPos);

        aspect(scene, SemaphoreSignalBlock.Aspect.STOP);
        scene.idle(5);
        scene.world().showSection(track, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(post, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(util.grid().at(2, 2, 2)))
            .text("The Semaphore Signal is an old-fashioned, readable copy of a Train Signal. Its horizontal arm and red lamp mean stop.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(util.grid().at(4, 1, 3)).add(0, .2, 0), Pointing.DOWN, 70)
            .rightClick().withItem(AllBlocks.TRACK_SIGNAL.asStack());
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(4, 1, 3)))
            .text("Right-click a Train Signal with the Semaphore item to remember it, then place the Semaphore within 32 blocks. Right-click a placed one with the item to bind it to another signal.");
        scene.idle(130);

        aspect(scene, SemaphoreSignalBlock.Aspect.CAUTION);
        scene.overlay().showText(90)
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(util.grid().at(2, 2, 2)))
            .text("When the signal shows yellow, the arm rises to a slant and the lamp turns amber.");
        scene.idle(100);
        aspect(scene, SemaphoreSignalBlock.Aspect.CLEAR);
        scene.overlay().showText(100)
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(2, 2, 2)))
            .text("When the signal is green the arm hangs down and the lamp is green. A Comparator reads 15 for stop, 7 for caution and 0 for clear.");
        scene.idle(110);

        scene.world().showSection(buffer, Direction.WEST);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(bufferPos, Direction.WEST))
            .text("A Buffer Stop at the end of a track stops any train that drives into it. Trains driving away from it are left alone.");
        scene.idle(120);

        scene.world().showSection(gate, Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlock(gatePos, state -> state.setValue(RailwayCrossingGateBlock.CLOSED, true)
            .setValue(RailwayCrossingGateBlock.LIT, true), false);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(gatePos, Direction.WEST))
            .text("A Railway Crossing Gate closes, with a flashing lamp and a bell, when a carriage comes within 16 blocks or when it gets a redstone signal. A closed arm pushes people back off the track.");
        scene.idle(140);
    }

    // ---- Water Crane ---------------------------------------------------------------------------------------------

    public static void waterCrane(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/water_crane", "Filling Trains with the Water Crane");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos supply = util.grid().at(0, 1, 3);
        BlockPos topPos = util.grid().at(2, 3, 3);
        BlockPos carriageTank = util.grid().at(5, 2, 3);
        Selection feed = util.select().fromTo(0, 1, 3, 1, 1, 4);
        Selection crane = util.select().fromTo(2, 1, 3, 2, 3, 3);
        Selection track = util.select().fromTo(5, 1, 1, 5, 1, 5);
        Selection carriage = util.select().fromTo(5, 2, 2, 5, 2, 4);

        scene.idle(5);
        scene.world().showSection(track, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(carriage, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(90)
            .placeNearTarget()
            .pointAt(util.vector().centerOf(carriageTank))
            .text("A train carriage with a Fluid Tank stands still at a station.");
        scene.idle(100);

        scene.world().showSection(crane, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(topPos, Direction.EAST))
            .text("The Water Crane is three blocks tall. Its arm swings out over the track, 1 to 4 blocks along the way it faces and up to 3 blocks below the arm.");
        scene.idle(120);

        scene.world().showSection(feed, Direction.EAST);
        scene.world().modifyBlockEntity(supply, FluidTankBlockEntity.class,
            be -> be.getTankInventory().setFluid(new FluidStack(Fluids.WATER, 8000)));
        scene.idle(10);
        scene.world().setKineticSpeed(util.select().position(1, 1, 4), 64);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(2, 1, 3), Direction.WEST))
            .text("Pump any fluid into the bottom block with pipes. It holds 4000 mB of it and is the only part that takes fluid.");
        scene.idle(120);

        scene.world().modifyBlock(topPos, state -> state.setValue(WaterCraneBlock.FILLING, true), false);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().blockSurface(topPos, Direction.EAST))
            .text("When a stopped carriage whose tanks have room is under the arm, the spout lowers and pours up to 500 mB every half second.");
        scene.idle(30);
        for (int i = 1; i <= 4; i++) {
            scene.world().modifyBlockEntity(carriageTank, FluidTankBlockEntity.class,
                be -> be.getTankInventory().fill(new FluidStack(Fluids.WATER, 2000), FluidAction.EXECUTE));
            scene.idle(20);
        }
        scene.idle(30);
        scene.world().modifyBlock(topPos, state -> state.setValue(WaterCraneBlock.FILLING, false), false);
        scene.overlay().showText(80)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(topPos, Direction.EAST))
            .text("When the carriage is full, or the crane is empty, the spout lifts again. Moving trains are never filled.");
        scene.idle(90);
    }

    // ---- Bronze Shaft Bushing ------------------------------------------------------------------------------------

    public static void bronzeBushing(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/bronze_bushing", "Saving Stress with Bronze Shaft Bushings");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos first = util.grid().at(2, 1, 2);
        BlockPos second = util.grid().at(4, 1, 2);
        Selection line = util.select().fromTo(0, 1, 2, 7, 1, 2);

        scene.idle(5);
        scene.world().showSection(line, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(line, 32);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(first, Direction.NORTH))
            .text("A Bronze Shaft Bushing is a shaft that carries a collar of bronze. On its own it does nothing special, and it cannot take a bracket.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(first), Pointing.DOWN, 50)
            .rightClick().withItem(new ItemStack(Lubrication.GREASE.get()));
        scene.idle(20);
        scene.world().modifyBlock(first, state -> state.setValue(BronzeShaftBushingBlock.GREASED, true), false);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(first, Direction.NORTH))
            .text("Right-click it with any grease. A greased bushing keeps turning smoothly for 20 minutes and takes some of the load off the whole network.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(second), Pointing.DOWN, 50)
            .rightClick().withItem(new ItemStack(Lubrication.GREASE.get()));
        scene.idle(20);
        scene.world().modifyBlock(second, state -> state.setValue(BronzeShaftBushingBlock.GREASED, true), false);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(util.grid().at(6, 1, 2), Direction.NORTH))
            .text("Each greased bushing cuts the stress of every machine on the network by 2%%, up to 20%% in total. With goggles on, the Stressometer shows the saving, such as 'Stress reduction: 4%%'.");
        scene.idle(140);
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(second, Direction.NORTH))
            .text("A dry bushing, or one that is not turning, saves nothing. Goggles show the grease time left.");
        scene.idle(110);
    }

    // ---- Scissor Lift --------------------------------------------------------------------------------------------

    public static void scissorLift(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/scissor_lift", "Raising Platforms with the Scissor Lift");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.5f);
        scene.showBasePlate();

        BlockPos liftPos = util.grid().at(3, 1, 2);
        Selection lift = util.select().fromTo(1, 1, 2, 3, 1, 2);
        Selection platform = util.select().fromTo(2, 2, 1, 4, 3, 3);

        scene.idle(5);
        scene.world().showSection(lift, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(liftPos, Direction.NORTH))
            .text("The Scissor Lift is a compact elevator that needs no poles. Rotation goes in through its sides.");
        scene.idle(110);

        ElementLink<WorldSectionElement> load = scene.world().showIndependentSection(platform, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(3, 2, 2)))
            .text("Everything built on top of it, as a connected group, rides on its platform. Right-click the lift with an empty hand to pick the blocks up if it has not already.");
        scene.idle(120);

        scene.world().setKineticSpeed(lift, 32);
        scene.overlay().showText(80)
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(liftPos, Direction.NORTH))
            .text("Positive rotation raises the platform, negative rotation lowers it.");
        for (int height = 1; height <= 5; height++) {
            final int rest = height;
            scene.world().modifyBlockEntityNBT(util.select().position(liftPos), com.more_recipes.even_more_recipes.millworks.kinetic.ScissorLiftBlockEntity.class,
                nbt -> nbt.putInt("RestOffset", rest));
            scene.world().moveSection(load, util.vector().of(0, 1, 0), 12);
            scene.idle(14);
        }
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(liftPos, Direction.NORTH))
            .text("It reaches up to 8 blocks. Set a shorter reach with the scroll value on a side face, and the movement mode on the bottom face. It uses the same stress as a Mechanical Piston.");
        scene.idle(130);
        scene.world().setKineticSpeed(lift, 0);
    }

    // ---- Engine Order Telegraph ----------------------------------------------------------------------------------

    public static void engineTelegraph(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("millworks/engine_telegraph", "Signalling with Engine Order Telegraphs");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos sender = util.grid().at(1, 1, 2);
        BlockPos receiver = util.grid().at(7, 1, 2);
        BlockPos lamp = util.grid().at(8, 1, 2);
        Selection senderSel = util.select().position(sender);
        Selection receiverSel = util.select().fromTo(7, 1, 2, 8, 1, 2);

        scene.idle(5);
        scene.world().showSection(senderSel, Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlockEntityNBT(senderSel, com.more_recipes.even_more_recipes.millworks.instruments.EngineOrderTelegraphBlockEntity.class,
            nbt -> {
                nbt.putBoolean("Send", true);
                nbt.putInt("Position", 3);
            });
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(sender, Direction.NORTH))
            .text("The Engine Order Telegraph is a ship's dial. Two frequency slots put it on the Redstone Link network. Set to send, its lever position goes out as a signal.");
        scene.idle(120);

        scene.world().showSection(receiverSel, Direction.DOWN);
        scene.world().modifyBlockEntityNBT(receiverSel, com.more_recipes.even_more_recipes.millworks.instruments.EngineOrderTelegraphBlockEntity.class,
            nbt -> {
                nbt.putBoolean("Send", false);
                nbt.putInt("Position", 3);
                nbt.putInt("Received", 0);
            });
        scene.idle(10);
        scene.overlay().showControls(util.vector().blockSurface(receiver, Direction.UP), Pointing.DOWN, 50)
            .rightClick().withItem(AllItems.WRENCH.asStack());
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(receiver, Direction.NORTH))
            .text("Use a Wrench to switch a telegraph between send and receive. Give both the same two frequency items and they talk to each other, however far apart.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().blockSurface(sender, Direction.UP), Pointing.DOWN, 40).rightClick();
        scene.world().modifyBlockEntityNBT(senderSel, com.more_recipes.even_more_recipes.millworks.instruments.EngineOrderTelegraphBlockEntity.class,
            nbt -> nbt.putInt("Position", 5));
        scene.idle(20);
        scene.world().modifyBlockEntityNBT(util.select().position(receiver), com.more_recipes.even_more_recipes.millworks.instruments.EngineOrderTelegraphBlockEntity.class,
            nbt -> {
                nbt.putInt("Position", 5);
                nbt.putInt("Received", 12);
            });
        scene.world().modifyBlock(lamp, state -> state.setValue(BlockStateProperties.LIT, true), false);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(receiver, Direction.NORTH))
            .text("Right-click the sender to step the lever ahead, and sneak-click to step it back. The receiver's lever follows, a bell rings, and it powers every side with the signal, here 12.");
        scene.idle(140);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(receiver, Direction.NORTH))
            .text("The dial has seven positions with the signals 1, 4, 6, 0, 9, 12 and 15. Stop is 0, in the middle.");
        scene.idle(120);
    }
}

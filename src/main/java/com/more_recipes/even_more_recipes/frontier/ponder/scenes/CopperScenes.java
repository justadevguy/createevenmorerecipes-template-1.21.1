package com.more_recipes.even_more_recipes.frontier.ponder.scenes;

import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.CopperSceneKit.clearDepot;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.CopperSceneKit.collectorState;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.CopperSceneKit.depotItem;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.CopperSceneKit.kettleData;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.CopperSceneKit.setTank;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.CopperSceneKit.sprinklerFluid;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.CopperSceneKit.stillOutput;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.CopperSceneKit.stillState;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.CopperSceneKit.stillTanks;
import static com.more_recipes.even_more_recipes.frontier.ponder.scenes.CopperSceneKit.tank;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.frontier.FrontierFluids;
import com.more_recipes.even_more_recipes.frontier.kettle.CopperKettleBlock;
import com.more_recipes.even_more_recipes.frontier.kettle.CopperKettleBlockEntity;
import com.more_recipes.even_more_recipes.frontier.copper_tools.CopperTools;
import com.more_recipes.even_more_recipes.frontier.ponder.FrontierPonderTags;
import com.more_recipes.even_more_recipes.frontier.still.PotStillBlock;
import com.more_recipes.even_more_recipes.frontier.still.PotStills;
import com.more_recipes.even_more_recipes.frontier.storm.StormCollectors;
import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Frontier update's Copper tier: Copper Kettle, Pot Still, Bulk Weathering, Irrigation Sprinkler and Storm Collector
 * scenes. Structures: {@code tools/ponder/frontier_copper.py}
 * ({@code assets/createevenmorerecipes/ponder/frontier/<name>.nbt}); text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. Ponder runs no server logic, so every machine is scripted by hand through
 * {@link CopperSceneKit}. The numbers quoted in the text come from {@code CopperKettleBlockEntity},
 * {@code PotStillBlockEntity}, {@code IrrigationSprinklerBlockEntity}, {@code StormCollectorBlockEntity} and the {@code pot_distilling} /
 * {@code weathering} / {@code charging} recipes.
 */
public final class CopperScenes {

    private CopperScenes() {}

    private static final ResourceLocation FRONTIER = FrontierPonderTags.FRONTIER;

    /** Called from {@code FrontierPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("copper_kettle"))
            .addStoryBoard("frontier/copper_kettle", CopperScenes::copperKettle, FRONTIER);
        helper.forComponents(id("pot_still"), id("compressed_pot_still"), id("spent_grain"))
            .addStoryBoard("frontier/pot_still", CopperScenes::potStill, FRONTIER);
        // Like Bulk Drying (registered on the Hay Block and the Encased Fan): on the grates that make the current.
        helper.forComponents(ResourceLocation.withDefaultNamespace("exposed_copper_grate"),
                ResourceLocation.withDefaultNamespace("weathered_copper_grate"),
                ResourceLocation.withDefaultNamespace("oxidized_copper_grate"),
                ResourceLocation.fromNamespaceAndPath("create", "encased_fan"))
            .addStoryBoard("frontier/bulk_weathering", CopperScenes::bulkWeathering, FRONTIER);
        helper.forComponents(id("irrigation_sprinkler"))
            .addStoryBoard("frontier/irrigation_sprinkler", CopperScenes::irrigationSprinkler, FRONTIER);
        helper.forComponents(id("storm_collector"), id("fulgurite"))
            .addStoryBoard("frontier/storm_collector", CopperScenes::stormCollector, FRONTIER);
    }

    private static FluidStack water(int amount) {
        return new FluidStack(Fluids.WATER, amount);
    }

    private static FluidStack distilled(int amount) {
        return new FluidStack(IndustryFluids.DISTILLED_WATER.source().get(), amount);
    }

    // ---- Copper Kettle ------------------------------------------------------------------------------------------

    public static void copperKettle(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier/copper_kettle", "Making Steam with the Copper Kettle");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos kettlePos = util.grid().at(3, 1, 3);
        BlockPos gaugePos = util.grid().at(3, 1, 6);
        BlockPos waterTankPos = util.grid().at(5, 1, 3);
        BlockPos oilTankPos = util.grid().at(3, 3, 3);
        Selection kettle = util.select().position(kettlePos);
        Selection shafts = util.select().fromTo(3, 1, 4, 3, 1, 6);
        Selection line = util.select().fromTo(3, 1, 3, 3, 1, 6);
        Selection waterRig = util.select().fromTo(4, 1, 3, 5, 1, 3);
        Selection oilRig = util.select().fromTo(3, 2, 3, 3, 3, 3);
        Selection bellowsRig = util.select().fromTo(1, 1, 3, 2, 1, 3);
        ItemStack coal = new ItemStack(Items.COAL, 8);

        scene.idle(5);
        scene.world().showSection(kettle, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(shafts, Direction.NORTH);
        scene.idle(12);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(kettlePos, Direction.NORTH))
            .text("The Copper Kettle is a one-block steam generator, with no boiler. It turns the shaft out of its back at 16 RPM and gives 4,096 su of stress capacity (256 su per RPM).");
        scene.idle(110);

        scene.world().showSection(waterRig, Direction.WEST);
        scene.idle(10);
        tank(scene, waterTankPos, water(2000));
        scene.world().modifyBlockEntity(kettlePos, CopperKettleBlockEntity.class, be -> be.water().setFluid(water(2000)));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(kettlePos, Direction.EAST))
            .text("Water goes in from any side: a pipe, or a click with a bucket or a Fluid Canister. It holds 2,000 mB, and a steaming kettle uses 5 mB every tick, so a full tank lasts only 20 seconds. Pipe it from a tank.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(kettlePos), Pointing.DOWN, 40).rightClick()
            .withItem(coal);
        scene.idle(10);
        scene.world().modifyBlockEntity(kettlePos, CopperKettleBlockEntity.class, be -> be.fuelSlot().setStackInSlot(0, coal.copy()));
        scene.world().modifyBlock(kettlePos, state -> state.setValue(CopperKettleBlock.LIT, true), false);
        kettleData(scene, kettlePos, true, false, 1f);
        scene.world().setKineticSpeed(line, 16);
        scene.effects().rotationSpeedIndicator(kettlePos.south());
        scene.effects().indicateSuccess(gaugePos);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(kettlePos))
            .text("Click it with any furnace fuel to fill its fuel slot. While a fuel burns and there is water, it steams. Fuel only burns while it makes steam, at the furnace rate: one Coal lasts 80 seconds.");
        scene.idle(130);

        scene.world().showSection(oilRig, Direction.DOWN);
        scene.idle(10);
        tank(scene, oilTankPos, new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 2000));
        scene.world().modifyBlockEntity(kettlePos, CopperKettleBlockEntity.class,
            be -> be.fuelTank().setFluid(new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 1000)));
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(kettlePos, Direction.UP))
            .text("A liquid fuel such as Plant Oil, Ethanol or Biogas can be piped into its 1,000 mB fuel tank instead. Items burn first, then the tank, so a pipe keeps it going without a hand.");
        scene.idle(120);

        setTank(scene, waterTankPos, distilled(2000));
        scene.world().modifyBlockEntity(kettlePos, CopperKettleBlockEntity.class, be -> be.water().setFluid(distilled(2000)));
        kettleData(scene, kettlePos, true, true, 1f);
        scene.effects().indicateSuccess(kettlePos);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(kettlePos, Direction.EAST))
            .text("Distilled Water from a Pot Still instead of plain water makes better steam: 1.25 times the stress capacity, 320 su per RPM, or 5,120 su.");
        scene.idle(120);

        scene.world().showSection(bellowsRig, Direction.EAST);
        scene.idle(10);
        scene.world().setKineticSpeed(bellowsRig, 256);
        scene.effects().rotationSpeedIndicator(util.grid().at(1, 1, 3));
        kettleData(scene, kettlePos, true, true, 1.5f);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(util.grid().at(2, 1, 3), Direction.NORTH))
            .text("A Bellows at full speed (256 RPM) blowing into the kettle raises its stress capacity and its fuel use together, up to 1.5 times: 6,144 su, or 7,680 su on Distilled Water. Its water use stays the same.");
        scene.idle(140);

        setTank(scene, waterTankPos, FluidStack.EMPTY);
        scene.world().modifyBlockEntity(kettlePos, CopperKettleBlockEntity.class, be -> be.water().setFluid(FluidStack.EMPTY));
        scene.world().modifyBlock(kettlePos, state -> state.setValue(CopperKettleBlock.LIT, false), false);
        kettleData(scene, kettlePos, false, false, 1f);
        scene.world().setKineticSpeed(line, 0);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(kettlePos, Direction.EAST))
            .text("When its water falls below 5 mB the kettle stops and sounds a whistle, so keep the water coming. Running out of fuel stops it too, but without a sound.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Pot Still ----------------------------------------------------------------------------------------------

    public static void potStill(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier/pot_still", "Distilling with the Pot Still");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos stillPos = util.grid().at(5, 2, 3);
        BlockPos burnerPos = util.grid().at(5, 1, 3);
        BlockPos basinPos = util.grid().at(1, 2, 3);
        BlockPos outTankPos = util.grid().at(7, 2, 3);
        Selection burner = util.select().position(burnerPos);
        Selection still = util.select().position(stillPos);
        Selection mixerRig = util.select().fromTo(1, 1, 3, 1, 4, 3).add(util.select().position(2, 4, 3));
        Selection mixerKinetics = util.select().fromTo(1, 4, 3, 2, 4, 3);
        Selection inPipes = util.select().fromTo(2, 2, 3, 4, 2, 3);
        Selection outRig = util.select().fromTo(6, 2, 3, 7, 2, 3).add(util.select().position(7, 1, 3));

        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(still, Direction.DOWN);
        scene.idle(12);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(stillPos, Direction.NORTH))
            .text("The Pot Still distils one fluid at a time into up to two fluids and an item. It needs a Blaze Burner under it and no stress. A Kindled burner or better is Heated, a Seething one is Superheated, and each recipe says which it needs.");
        scene.idle(140);

        scene.world().showSection(mixerRig, Direction.EAST);
        scene.idle(10);
        scene.world().setKineticSpeed(mixerKinetics, 32);
        scene.overlay().showControls(util.vector().topOf(basinPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.WHEAT, 3));
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(basinPos))
            .text("Mash comes from a Mixer and a Basin: 3 Wheat, Potatoes, Carrots, Beetroots, Sweet Berries or Sugar Cane with 500 mB of water make 500 mB of Mash, and 4 Sugar make 750 mB.");
        scene.idle(140);

        scene.world().setKineticSpeed(mixerKinetics, 0);
        scene.world().showSection(inPipes, Direction.EAST);
        scene.idle(10);
        stillTanks(scene, stillPos, new FluidStack(FrontierFluids.MASH.source().get(), 1000), FluidStack.EMPTY, FluidStack.EMPTY);
        stillState(scene, stillPos, true, true, false, HeatLevel.KINDLED, 100, 200);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(stillPos, Direction.WEST))
            .text("Pipe the Mash into the Still. On a Kindled burner, 1,000 mB of Mash distil in 10 seconds into 250 mB of Ethanol and 1 Spent Grain, with steam from the swan-neck pipe.");
        scene.idle(130);

        scene.world().showSection(outRig, Direction.WEST);
        scene.idle(10);
        stillTanks(scene, stillPos, FluidStack.EMPTY, new FluidStack(IndustryFluids.ETHANOL.source().get(), 250), FluidStack.EMPTY);
        stillOutput(scene, stillPos, PotStills.SPENT_GRAIN.toStack());
        stillState(scene, stillPos, false, false, false, HeatLevel.KINDLED, 0, 0);
        tank(scene, outTankPos, new FluidStack(IndustryFluids.ETHANOL.source().get(), 250));
        scene.effects().indicateSuccess(stillPos);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(stillPos, Direction.EAST))
            .text("Pipes only fill the input tank and only drain the output tanks, so the Ethanol flows out by itself. The Spent Grain waits in the output buffer: take it with an empty hand or a Mechanical Arm. It is a furnace fuel and drum compost.");
        scene.idle(60);
        scene.overlay().showControls(util.vector().topOf(stillPos), Pointing.DOWN, 40).rightClick();
        scene.idle(10);
        stillOutput(scene, stillPos, ItemStack.EMPTY);
        scene.overlay().showControls(util.vector().topOf(stillPos), Pointing.UP, 40)
            .withItem(PotStills.SPENT_GRAIN.toStack());
        scene.idle(80);

        stillTanks(scene, stillPos, water(1000), FluidStack.EMPTY, FluidStack.EMPTY);
        stillState(scene, stillPos, true, true, false, HeatLevel.KINDLED, 50, 100);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(stillPos, Direction.NORTH))
            .text("Plain water distils into Distilled Water, one to one, in 5 seconds on a Kindled burner. Distilled Water gives a Copper Kettle better steam.");
        scene.idle(60);
        stillTanks(scene, stillPos, FluidStack.EMPTY, distilled(1000), FluidStack.EMPTY);
        stillState(scene, stillPos, false, false, false, HeatLevel.KINDLED, 0, 0);
        setTank(scene, outTankPos, distilled(1000));
        scene.idle(60);

        stillTanks(scene, stillPos, new FluidStack(WorkshopFluids.CREOSOTE.source().get(), 1000), FluidStack.EMPTY, FluidStack.EMPTY);
        stillState(scene, stillPos, true, false, true, HeatLevel.KINDLED, 0, 200);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(stillPos, Direction.NORTH))
            .text("Creosote needs a Superheated burner. On a Kindled one the Still just waits: nothing is used up and nothing progresses.");
        scene.idle(120);

        scene.world().modifyBlock(burnerPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.SEETHING), false);
        stillState(scene, stillPos, true, true, false, HeatLevel.SEETHING, 100, 200);
        scene.effects().indicateSuccess(burnerPos);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("On a Seething burner, 1,000 mB of Creosote distil into 500 mB of Tar in 10 seconds.");
        scene.idle(60);
        stillTanks(scene, stillPos, FluidStack.EMPTY, new FluidStack(IndustryFluids.TAR.source().get(), 500), FluidStack.EMPTY);
        stillState(scene, stillPos, false, false, false, HeatLevel.SEETHING, 0, 0);
        setTank(scene, outTankPos, new FluidStack(IndustryFluids.TAR.source().get(), 500));
        scene.idle(60);

        scene.world().setBlock(stillPos, PotStills.COMPRESSED_STILL.block().get().defaultBlockState()
            .setValue(PotStillBlock.FACING, Direction.NORTH), true);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(stillPos, Direction.NORTH))
            .text("The Compressed Pot Still works twice as fast, holds 32,000 mB in each tank and 6 output slots, and finishes up to 16 runs at a time, so one burner under it can feed a whole line.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Bulk Weathering ----------------------------------------------------------------------------------------

    public static void bulkWeathering(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier/bulk_weathering", "Bulk Weathering with a Copper Grate");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);

        BlockPos grillPos = util.grid().at(3, 1, 3);
        BlockPos depotA = util.grid().at(4, 0, 3);
        BlockPos depotB = util.grid().at(5, 0, 3);
        Selection depotAOnly = util.select().position(depotA);
        Selection depotBOnly = util.select().position(depotB);
        Selection depots = depotAOnly.copy().add(depotBOnly);
        Selection fan = util.select().fromTo(0, 1, 3, 1, 1, 3);
        Selection grate = util.select().position(grillPos);
        Vec3 topA = util.vector().topOf(depotA);
        Vec3 topB = util.vector().topOf(depotB);

        scene.world().showSection(util.select().layer(0).substract(depots), Direction.UP);
        scene.idle(5);
        scene.world().showSection(fan, Direction.DOWN);
        scene.world().setKineticSpeed(fan, 64);
        scene.idle(15);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(1, 1, 3)))
            .text("An Encased Fan blows an air current, and the blocks in it decide what the current does to items.");
        scene.idle(90);

        scene.world().showSection(grate, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showOutlineWithText(grate, 100)
            .colored(PonderPalette.OUTPUT)
            .attachKeyFrame()
            .placeNearTarget()
            .text("A copper grate in the air current, Exposed, Weathered or Oxidized, turns it into a Bulk Weathering current. The grate lets the air through, like other fan catalysts.");
        scene.idle(110);

        scene.world().showSection(depots, Direction.UP);
        scene.idle(15);
        depotItem(scene, depotAOnly, new ItemStack(Items.COPPER_BLOCK));
        depotItem(scene, depotBOnly, new ItemStack(Items.COBBLESTONE));
        scene.idle(20);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(topA)
            .text("Items caught in the current weather, on a belt or a depot. A Copper Block turns into an Exposed one, then a Weathered one, then an Oxidized one, a step at a time, and Cobblestone grows moss.");
        scene.idle(30);
        patinaParticles(scene, topA);
        patinaParticles(scene, topB);
        scene.idle(30);
        depotItem(scene, depotAOnly, new ItemStack(Items.EXPOSED_COPPER));
        depotItem(scene, depotBOnly, new ItemStack(Items.MOSSY_COBBLESTONE));
        scene.overlay().showControls(topB, Pointing.DOWN, 30).withItem(new ItemStack(Items.MOSSY_COBBLESTONE));
        scene.idle(30);
        patinaParticles(scene, topA);
        scene.idle(30);
        depotItem(scene, depotAOnly, new ItemStack(Items.WEATHERED_COPPER));
        scene.idle(30);
        patinaParticles(scene, topA);
        scene.idle(30);
        depotItem(scene, depotAOnly, new ItemStack(Items.OXIDIZED_COPPER));
        scene.overlay().showControls(topA, Pointing.DOWN, 30).withItem(new ItemStack(Items.OXIDIZED_COPPER));
        scene.idle(60);

        depotItem(scene, depotAOnly, new ItemStack(Items.CUT_COPPER_STAIRS));
        depotItem(scene, depotBOnly, new ItemStack(Items.STONE_BRICKS));
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(topB)
            .text("The same goes for the cut, chiseled, grate, door, trapdoor and bulb copper blocks, their stairs and slabs, and Create's copper shingles and tiles. Stone Bricks turn mossy, and a Sponge gets wet. Waxed copper stays as it is.");
        scene.idle(30);
        patinaParticles(scene, topA);
        patinaParticles(scene, topB);
        scene.idle(30);
        depotItem(scene, depotAOnly, new ItemStack(Items.EXPOSED_CUT_COPPER_STAIRS));
        depotItem(scene, depotBOnly, new ItemStack(Items.MOSSY_STONE_BRICKS));
        scene.idle(80);

        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(topA)
            .text("A Fan Extension speeds weathering up, like every other bulk process.");
        scene.idle(110);
        scene.markAsFinished();
    }

    /** Teal-green patina dust over a depot, as the Bulk Weathering current throws. */
    private static void patinaParticles(CreateSceneBuilder scene, Vec3 at) {
        scene.effects().emitParticles(at.add(0, 0.2, 0), scene.effects().simpleParticleEmitter(
            new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.OXIDIZED_COPPER.defaultBlockState()), new Vec3(0, 1 / 16f, 0)),
            .5f, 30);
    }

    // ---- Irrigation Sprinkler -----------------------------------------------------------------------------------

    public static void irrigationSprinkler(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier/irrigation_sprinkler", "Watering Crops with the Irrigation Sprinkler");
        scene.configureBasePlate(0, 0, 15);
        scene.scaleSceneView(.5f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos sprinklerPos = util.grid().at(7, 1, 7);
        BlockPos tankPos = util.grid().at(5, 1, 7);
        Selection sprinkler = util.select().position(sprinklerPos);
        Selection kinetics = util.select().position(7, 0, 7).add(sprinkler);
        Selection feed = util.select().fromTo(5, 1, 7, 6, 1, 7);
        Selection groupA = util.select().fromTo(9, 1, 6, 9, 2, 8);
        Selection groupB = util.select().fromTo(11, 1, 6, 11, 2, 8);
        Selection groupC = util.select().fromTo(14, 1, 6, 14, 2, 8);
        Selection fireNear = util.select().position(7, 1, 10);
        Selection fireFar = util.select().position(7, 1, 13);
        BlockPos[] rowA = {util.grid().at(9, 1, 6), util.grid().at(9, 1, 7), util.grid().at(9, 1, 8)};
        BlockPos[] rowB = {util.grid().at(11, 1, 6), util.grid().at(11, 1, 7), util.grid().at(11, 1, 8)};
        BlockPos[] rowC = {util.grid().at(14, 1, 6), util.grid().at(14, 1, 7), util.grid().at(14, 1, 8)};

        scene.idle(5);
        scene.world().showSection(sprinkler, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sprinklerPos))
            .text("The Irrigation Sprinkler waters a square area around itself. It is powered by a shaft from below, needs 2 su per RPM and does nothing below 8 RPM.");
        scene.idle(110);

        scene.world().showSection(feed, Direction.EAST);
        scene.idle(10);
        tank(scene, tankPos, water(2000));
        sprinklerFluid(scene, sprinklerPos, water(2000));
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(sprinklerPos, Direction.WEST))
            .text("It holds 2,000 mB of water or Liquid Fertilizer, one at a time. Fill it with a bucket, or pipe it: pipes can only fill it, never drain it.");
        scene.idle(120);

        scene.world().showSection(groupA, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(groupB, Direction.DOWN);
        scene.idle(15);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.effects().rotationSpeedIndicator(sprinklerPos);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.GREEN, "radius", new AABB(5, 1, 5, 10, 2, 10), 130);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(9, 1, 7)))
            .text("The area is a square around the sprinkler: its own layer and the two below. The radius is 2 blocks from 8 RPM, and 1 more for every 32 RPM, up to 7 blocks at 160 RPM. At 16 RPM it reaches the near crops only.");
        scene.idle(60);
        for (BlockPos pos : rowA)
            scene.world().modifyBlock(pos, state -> state.setValue(FarmBlock.MOISTURE, 7), false);
        scene.idle(80);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(9, 2, 7)))
            .text("Every 2 seconds it soaks every dry farmland in reach for 1 mB a block. Water also gives 4 random ticks to crops, saplings, sugar cane, cactus and berry bushes, for 10 mB, so they grow faster.");
        scene.idle(20);
        for (BlockPos pos : rowA)
            scene.world().modifyBlock(pos.above(), state -> state.setValue(BlockStateProperties.AGE_7, 3), false);
        scene.idle(110);

        scene.world().showSection(fireNear, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 64);
        scene.effects().rotationSpeedIndicator(sprinklerPos);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.GREEN, "radius", new AABB(3, 1, 3, 12, 2, 12), 130);
        scene.idle(20);
        for (BlockPos pos : rowB)
            scene.world().modifyBlock(pos, state -> state.setValue(FarmBlock.MOISTURE, 7), false);
        scene.world().destroyBlock(util.grid().at(7, 1, 10));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(util.grid().at(11, 1, 7), Direction.UP))
            .text("At 64 RPM the radius is 4. Fire blocks in reach are put out, and so are burning mobs and players, for free.");
        scene.idle(140);

        scene.world().showSection(groupC, Direction.DOWN);
        scene.world().showSection(fireFar, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 160);
        scene.effects().rotationSpeedIndicator(sprinklerPos);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.GREEN, "radius", new AABB(0, 1, 0, 15, 2, 15), 130);
        scene.idle(20);
        for (BlockPos pos : rowC)
            scene.world().modifyBlock(pos, state -> state.setValue(FarmBlock.MOISTURE, 7), false);
        scene.world().destroyBlock(util.grid().at(7, 1, 13));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(util.grid().at(14, 1, 7), Direction.UP))
            .text("At 160 RPM the radius is 7: a 15 by 15 square of farmland watered, and a whole field safe from fire.");
        scene.idle(130);

        setTank(scene, tankPos, new FluidStack(FrontierFluids.LIQUID_FERTILIZER.source().get(), 2000));
        sprinklerFluid(scene, sprinklerPos, new FluidStack(FrontierFluids.LIQUID_FERTILIZER.source().get(), 2000));
        scene.idle(10);
        scene.effects().emitParticles(util.vector().centerOf(9, 2, 7), scene.effects().simpleParticleEmitter(
            ParticleTypes.HAPPY_VILLAGER, Vec3.ZERO), 2f, 20);
        for (BlockPos pos : rowA)
            scene.world().modifyBlock(pos.above(), state -> state.setValue(BlockStateProperties.AGE_7, 7), false);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(util.grid().at(9, 2, 7)))
            .text("Liquid Fertilizer, mixed from 2 Bone Meal or 1 Rich Compost and 500 mB of water, gives 12 random ticks every 2 seconds for 25 mB: three times the growth of water.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Storm Collector ----------------------------------------------------------------------------------------

    /**
     * Ponder has no lightning of its own and runs no block entity tick, so the strike is a rod switched on by hand with
     * a burst of electric sparks, and the charge, the bars and the items are scripted through {@code collectorState}.
     */
    public static void stormCollector(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("frontier/storm_collector", "Catching Lightning with the Storm Collector");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos collectorPos = util.grid().at(4, 1, 4);
        BlockPos rodPos = util.grid().at(4, 2, 4);
        BlockPos comparatorPos = util.grid().at(4, 1, 3);
        BlockPos lampPos = util.grid().at(4, 1, 2);
        Selection collector = util.select().position(collectorPos);
        Selection rod = util.select().position(rodPos);
        Selection redstone = util.select().fromTo(4, 1, 2, 4, 1, 3);
        Selection inputRig = util.select().fromTo(2, 1, 4, 3, 1, 4);
        Selection outputRig = util.select().fromTo(5, 1, 4, 6, 1, 4);
        Selection inDepot = util.select().position(2, 1, 4);
        Selection outDepot = util.select().position(6, 1, 4);
        ItemStack none = ItemStack.EMPTY;
        ItemStack sand = new ItemStack(Items.SAND, 3);
        ItemStack fulgurite = new ItemStack(StormCollectors.FULGURITE.get(), 3);
        ItemStack waxedOxidised = new ItemStack(Items.WAXED_OXIDIZED_CUT_COPPER, 2);
        ItemStack cutCopper = new ItemStack(Items.CUT_COPPER, 2);
        ItemStack rustyPickaxe = new ItemStack(CopperTools.PICKAXE.get());
        rustyPickaxe.set(CopperTools.OXIDATION.get(), 3);
        ItemStack cleanPickaxe = new ItemStack(CopperTools.PICKAXE.get());
        ItemStack redstoneDust = new ItemStack(Items.REDSTONE, 4);
        ItemStack glowstone = new ItemStack(Items.GLOWSTONE_DUST);

        scene.idle(5);
        scene.world().showSection(collector, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(rod, Direction.DOWN);
        scene.idle(12);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(rodPos, Direction.WEST))
            .text("The Storm Collector stores lightning as charge, up to 4,000. It only charges with a Lightning Rod standing straight up on top of it: any oxidation, waxed or not.");
        scene.idle(120);

        // A strike: the rod powers up and sparks fly (the real strike adds 1,000 charge).
        scene.world().modifyBlock(rodPos, state -> state.setValue(BlockStateProperties.POWERED, true), false);
        scene.effects().emitParticles(util.vector().topOf(rodPos), scene.effects().simpleParticleEmitter(
            ParticleTypes.ELECTRIC_SPARK, new Vec3(0, .15, 0)), 8f, 12);
        scene.effects().indicateSuccess(collectorPos);
        scene.idle(6);
        collectorState(scene, collectorPos, 1000, none, none);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(collectorPos, Direction.WEST))
            .text("Every time lightning strikes the rod, the collector gains 1,000 charge.");
        scene.idle(20);
        scene.world().modifyBlock(rodPos, state -> state.setValue(BlockStateProperties.POWERED, false), false);
        scene.idle(100);

        // Weather: rain and thunder trickle charge, the self-called bolt counts as a strike.
        scene.effects().emitParticles(util.vector().topOf(rodPos).add(0, 1.5, 0), scene.effects().simpleParticleEmitter(
            ParticleTypes.RAIN, new Vec3(0, -.2, 0)), 4f, 100);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(rodPos))
            .text("With open sky above the tip of the rod, rain gives 1 charge a second and a thunderstorm 5. Under a roof it gives nothing.");
        scene.idle(40);
        collectorState(scene, collectorPos, 1400, none, none);
        scene.idle(100);

        scene.world().modifyBlock(rodPos, state -> state.setValue(BlockStateProperties.POWERED, true), false);
        scene.effects().emitParticles(util.vector().topOf(rodPos), scene.effects().simpleParticleEmitter(
            ParticleTypes.ELECTRIC_SPARK, new Vec3(0, .15, 0)), 8f, 12);
        scene.idle(6);
        collectorState(scene, collectorPos, 2400, none, none);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(rodPos))
            .text("In a thunderstorm, the collector also rolls a 5%% chance every 30 seconds to call a bolt onto its own rod. The bolt is harmless, with no fire and no damage, and counts as a strike.");
        scene.idle(20);
        scene.world().modifyBlock(rodPos, state -> state.setValue(BlockStateProperties.POWERED, false), false);
        scene.idle(120);

        // Bars and comparator.
        scene.world().showSection(redstone, Direction.SOUTH);
        scene.idle(15);
        collectorState(scene, collectorPos, 4000, none, none);
        scene.world().modifyBlock(comparatorPos, state -> state.setValue(BlockStateProperties.POWERED, true), false);
        scene.world().modifyBlock(lampPos, state -> state.setValue(BlockStateProperties.LIT, true), false);
        scene.effects().indicateRedstone(comparatorPos);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(collectorPos, Direction.WEST))
            .text("The window glows with up to four bars as it fills, and any charge shows at least one. A Comparator reads charge / 4,000 x 15, so a full collector gives 15.");
        scene.idle(140);

        // Charging recipes by hand.
        scene.overlay().showControls(util.vector().blockSurface(collectorPos, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .withItem(sand);
        scene.idle(10);
        collectorState(scene, collectorPos, 4000, sand, none);
        scene.idle(40);
        collectorState(scene, collectorPos, 3250, none, fulgurite);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(collectorPos, Direction.WEST))
            .text("Click it with an item to put it in. One item goes through every 10 ticks, for charge. Sand or Red Sand becomes Fulgurite for 250 each, and Redstone becomes Glowstone Dust for 300. An empty hand takes the result out.");
        scene.idle(80);
        scene.overlay().showControls(util.vector().blockSurface(collectorPos, Direction.WEST), Pointing.RIGHT, 30).rightClick();
        scene.idle(10);
        collectorState(scene, collectorPos, 3250, none, none);
        scene.idle(70);

        // Copper blocks and tools.
        scene.overlay().showControls(util.vector().blockSurface(collectorPos, Direction.WEST), Pointing.RIGHT, 30).rightClick()
            .withItem(waxedOxidised);
        scene.idle(10);
        collectorState(scene, collectorPos, 3250, waxedOxidised, none);
        scene.idle(30);
        collectorState(scene, collectorPos, 3050, none, cutCopper);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(collectorPos, Direction.WEST))
            .text("A copper block of any kind, with its stairs, slabs, doors and the rest, comes out unwaxed and fully un-oxidised for 100 charge. Waxed Oxidized Cut Copper becomes plain Cut Copper.");
        scene.idle(150);
        collectorState(scene, collectorPos, 3050, rustyPickaxe, none);
        scene.idle(30);
        collectorState(scene, collectorPos, 2950, none, cleanPickaxe);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(collectorPos, Direction.WEST))
            .text("Copper Tools lose all their oxidation for 100 charge too. Anything else is refused.");
        scene.idle(130);

        // Automation.
        collectorState(scene, collectorPos, 2950, none, none);
        scene.world().showSection(inputRig, Direction.EAST);
        scene.idle(5);
        scene.world().showSection(outputRig, Direction.WEST);
        scene.idle(10);
        depotItem(scene, inDepot, redstoneDust);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(3, 1, 4), Direction.UP))
            .text("Funnels, belts, chutes and Mechanical Arms feed the input slot, which only takes items the collector can use. A funnel or arm empties the output slot.");
        scene.idle(30);
        clearDepot(scene, inDepot);
        collectorState(scene, collectorPos, 2950, redstoneDust, none);
        scene.idle(30);
        collectorState(scene, collectorPos, 2650, none, glowstone);
        scene.idle(10);
        depotItem(scene, outDepot, glowstone);
        collectorState(scene, collectorPos, 2650, none, none);
        scene.idle(100);
        scene.markAsFinished();
    }
}

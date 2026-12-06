package com.more_recipes.even_more_recipes.workshop.ponder.scenes;

import com.more_recipes.even_more_recipes.blazesteel.Blazesteel;
import com.more_recipes.even_more_recipes.workshop.fisher.FisherBlock;
import com.more_recipes.even_more_recipes.workshop.fisher.FisherBlockEntity;
import com.more_recipes.even_more_recipes.workshop.fisher.Fishers;
import com.more_recipes.even_more_recipes.workshop.honey.HoneyExtractors;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;
import com.more_recipes.even_more_recipes.workshop.vacuum.ItemVacuumBlockEntity;
import com.more_recipes.even_more_recipes.workshop.vacuum.ItemVacuums;
import com.simibubi.create.AllFluids;
import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Workshop scenes, group D (collection): Kinetic Sifter, Honey Extractor, Apiary Frames, Item Vacuums, Mechanical
 * Fisher. Structures: {@code tools/ponder/workshop_collect.py}. Text: inline literals, numbered by
 * {@code tools/gen_ponder_lang.py}.
 */
public class CollectionScenes {

    // ---- Kinetic Sifter ---------------------------------------------------------------------------------------------

    public static void kineticSifter(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("kinetic_sifter", "Sifting with the Kinetic Sifter");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos sifterPos = util.grid().at(3, 1, 3);
        BlockPos feedPos = util.grid().at(2, 1, 3);
        BlockPos outPos = util.grid().at(4, 1, 3);
        BlockPos depotPos = util.grid().at(5, 1, 3);
        Selection sifter = util.select().position(sifterPos);
        Selection kinetics = util.select().position(3, 0, 3).add(sifter);
        Selection feedFunnel = util.select().position(feedPos);
        Selection outFunnel = util.select().fromTo(4, 1, 3, 5, 1, 3);

        scene.idle(10);
        scene.world().showSection(sifter, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 32);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("The Kinetic Sifter shakes gravel, sand, dirt and soul sand through a mesh. It is powered by a shaft from below and needs 4 stress units per RPM.");
        scene.idle(100);

        // The mesh slot.
        scene.overlay().showControls(util.vector().topOf(sifterPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Sifters.STRING_MESH.get()));
        scene.idle(10);
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.STRING_MESH.get()));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("The mesh has its own slot. Click with a mesh to fit it; a mesh already inside comes back to your hand. Sneak and click with an empty hand to take it out again.");
        scene.idle(60);
        scene.overlay().showControls(util.vector().blockSurface(sifterPos, Direction.NORTH), Pointing.RIGHT, 40)
            .rightClick().whileSneaking();
        scene.idle(10);
        WorkshopSceneKit.input(scene, sifterPos, 1, ItemStack.EMPTY);
        scene.idle(50);
        scene.overlay().showControls(util.vector().topOf(sifterPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Sifters.STRING_MESH.get()));
        scene.idle(10);
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.STRING_MESH.get()));
        scene.idle(20);

        // The material.
        scene.overlay().showControls(util.vector().topOf(sifterPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.GRAVEL));
        scene.idle(10);
        WorkshopSceneKit.input(scene, sifterPos, 0, new ItemStack(Items.GRAVEL, 16));
        WorkshopSceneKit.machineState(scene, sifterPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("Click with material, or feed it with belts, funnels and arms. Gravel, sand, dirt (also coarse and rooted dirt), soul sand and soul soil all work. One item is used per run, and the mesh decides what the run gives.");
        scene.idle(130);

        WorkshopSceneKit.output(scene, sifterPos, 0, new ItemStack(Items.FLINT, 3));
        WorkshopSceneKit.output(scene, sifterPos, 1, new ItemStack(Items.SAND, 2));
        WorkshopSceneKit.output(scene, sifterPos, 2, new ItemStack(Items.WHEAT_SEEDS));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("Every result has its own chance. Gravel through a String Mesh gives Flint 45% of the time, Sand 25%, and small chances of seeds, string, sticks, grass and Brimstone. A run takes 100 ticks at 16 RPM; faster shafts sift faster.");
        scene.idle(130);

        // Wear.
        ItemStack worn = new ItemStack(Sifters.STRING_MESH.get());
        worn.setDamageValue(worn.getMaxDamage() - 3);
        WorkshopSceneKit.input(scene, sifterPos, 1, worn);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(sifterPos))
            .text("Each run wears the mesh by 1. A String Mesh lasts 64 runs; when it breaks, the Sifter stops until a new mesh is fitted. Goggles show the mesh and its runs left.");
        scene.idle(100);
        WorkshopSceneKit.input(scene, sifterPos, 1, ItemStack.EMPTY);
        WorkshopSceneKit.machineState(scene, sifterPos, State.IDLE);
        scene.idle(30);

        // The better meshes.
        scene.overlay().showControls(util.vector().topOf(sifterPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Sifters.NETTING_MESH.get()));
        scene.idle(10);
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.NETTING_MESH.get()));
        WorkshopSceneKit.machineState(scene, sifterPos, State.RUNNING);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("Better meshes last longer, sift faster and are luckier. The Netting Mesh lasts 192 runs and takes 80% of the time: gravel gives Flint 65% of the time and Sand 35%.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(sifterPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Sifters.IRON_MESH.get()));
        scene.idle(10);
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.IRON_MESH.get()));
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("The Iron Mesh lasts 768 runs at 60% of the time: Flint 85%, Sand 50%.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().topOf(sifterPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Sifters.BRONZE_MESH.get()));
        scene.idle(10);
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.BRONZE_MESH.get()));
        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(sifterPos))
            .text("The Bronze Mesh lasts 2,048 runs at 40% of the time, and gives two Flint 65% of the time, and Sand 65%.");
        scene.idle(120);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("Sifting never gives metal, ore or gems: dirt gives seeds, saplings and bone meal, sand gives clay, soul sand gives bone meal, Brimstone and nether wart. Nothing sifted turns back into gravel, sand or dirt.");
        scene.idle(120);

        // Automation.
        scene.world().showSection(feedFunnel, Direction.EAST);
        scene.world().showSection(outFunnel, Direction.WEST);
        scene.idle(15);
        scene.world().createItemEntity(util.vector().centerOf(feedPos).add(-1.2, 0.3, 0), util.vector().of(0.1, 0.05, 0),
            new ItemStack(Items.GRAVEL, 4));
        scene.idle(12);
        scene.world().modifyEntities(ItemEntity.class, ItemEntity::discard);
        scene.world().flapFunnel(feedPos, false);
        scene.idle(10);
        WorkshopSceneKit.output(scene, sifterPos, 0, ItemStack.EMPTY);
        WorkshopSceneKit.output(scene, sifterPos, 1, ItemStack.EMPTY);
        WorkshopSceneKit.output(scene, sifterPos, 2, ItemStack.EMPTY);
        scene.world().flapFunnel(outPos, true);
        scene.world().createItemOnBeltLike(depotPos, Direction.WEST, new ItemStack(Items.FLINT, 3));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(feedPos, Direction.WEST))
            .text("Funnels, chutes, belts and arms fill the right slot by themselves: material into the material slot, a mesh into the mesh slot. The 12 output slots can be emptied the same way, but a mesh can never be pulled out by automation.");
        scene.idle(130);

        // Compressed.
        scene.world().setBlock(sifterPos, Sifters.COMPRESSED_SIFTER.block().get().defaultBlockState(), true);
        scene.world().setKineticSpeed(kinetics, 32);
        scene.idle(10);
        WorkshopSceneKit.input(scene, sifterPos, 0, new ItemStack(Items.GRAVEL, 64));
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.BRONZE_MESH.get()));
        WorkshopSceneKit.machineState(scene, sifterPos, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("The Compressed Kinetic Sifter works twice as fast and sifts up to 16 items per cycle, with 24 output slots. Each run still wears the mesh, so a cycle of 16 wears it by 16. It needs 8x the stress.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Honey Extractor --------------------------------------------------------------------------------------------

    public static void honeyExtractor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("honey_extractor", "Harvesting Honey with the Honey Extractor");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos extractorPos = util.grid().at(4, 1, 4);
        BlockPos tankPos = util.grid().at(4, 1, 6);
        BlockPos eastHive = util.grid().at(6, 1, 4);
        BlockPos northHive = util.grid().at(4, 2, 2);
        BlockPos farHive = util.grid().at(7, 2, 4);
        BlockPos nestPos = util.grid().at(0, 1, 1);
        Selection extractor = util.select().position(extractorPos);
        Selection kinetics = util.select().position(4, 0, 4).add(extractor);
        Selection feed = util.select().fromTo(4, 1, 5, 4, 1, 6);
        Selection nearHives = util.select().position(eastHive).add(util.select().fromTo(4, 1, 2, 4, 2, 2));
        Selection farHives = util.select().fromTo(7, 1, 4, 7, 2, 4);
        Selection nest = util.select().position(nestPos);

        scene.idle(10);
        scene.world().showSection(extractor, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 32);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(extractorPos))
            .text("The Honey Extractor harvests beehives from a distance and spins Full Apiary Frames. It is powered by a shaft from below, needs 4 stress units per RPM, and does nothing below 8 RPM.");
        scene.idle(110);

        scene.world().showSection(nearHives, Direction.DOWN);
        scene.idle(15);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.GREEN, "reach", box(util.vector().centerOf(extractorPos), 2), 140);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(northHive))
            .text("Every 2 seconds it looks through a cube around itself for full beehives and bee nests (honey level 5). The cube reaches 2 blocks at first, 1 more block for every 64 RPM, up to 6 blocks at 256 RPM.");
        scene.idle(130);

        // First harvest.
        setHoney(scene, eastHive, 0);
        setHoney(scene, northHive, 0);
        honeyDrip(scene, util, eastHive);
        honeyDrip(scene, util, northHive);
        WorkshopSceneKit.outputFluid(scene, extractorPos, 0, honey(500));
        WorkshopSceneKit.output(scene, extractorPos, 0, new ItemStack(Items.HONEYCOMB, 2));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(eastHive))
            .text("The harvest is calm: no bee is released or angered. Each hive gives 250 mB of Honey and 1 Honeycomb, and up to 4 hives are harvested per scan.");
        scene.idle(120);

        scene.world().showSection(feed, Direction.NORTH);
        scene.idle(10);
        scene.world().modifyBlockEntity(extractorPos, WorkshopSceneKit.MACHINE,
            be -> be.outputTanks.get(0).setFluid(FluidStack.EMPTY));
        WorkshopSceneKit.tank(scene, tankPos, honey(500));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(4, 1, 5))
            .text("The honey collects in a 4,000 mB tank inside the extractor. Pipe it out from any side but the bottom; the honeycomb waits in 9 output slots for funnels and arms.");
        scene.idle(120);

        // Reach grows with speed.
        scene.world().setKineticSpeed(kinetics, 64);
        scene.effects().rotationSpeedIndicator(extractorPos);
        scene.world().showSection(farHives, Direction.DOWN);
        scene.idle(15);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.FAST, "reach", box(util.vector().centerOf(extractorPos), 3), 110);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(farHive))
            .text("At 64 RPM the cube reaches 3 blocks, and this hive is in range.");
        scene.idle(60);
        setHoney(scene, farHive, 0);
        honeyDrip(scene, util, farHive);
        scene.idle(50);

        scene.world().setKineticSpeed(kinetics, 128);
        scene.effects().rotationSpeedIndicator(extractorPos);
        scene.world().showSection(nest, Direction.DOWN);
        scene.idle(15);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.FAST, "reach", box(util.vector().centerOf(extractorPos), 4), 110);
        scene.overlay().showText(100)
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(nestPos))
            .text("At 128 RPM it reaches 4 blocks: even the Bee Nest in the far corner.");
        scene.idle(60);
        setHoney(scene, nestPos, 0);
        honeyDrip(scene, util, nestPos);
        scene.idle(50);

        // Spinning frames.
        scene.world().setKineticSpeed(kinetics, 32);
        scene.overlay().showControls(util.vector().topOf(extractorPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(HoneyExtractors.FULL_APIARY_FRAME.get()));
        scene.idle(10);
        WorkshopSceneKit.input(scene, extractorPos, 0, new ItemStack(HoneyExtractors.FULL_APIARY_FRAME.get()));
        WorkshopSceneKit.machineState(scene, extractorPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(extractorPos))
            .text("It also spins Full Apiary Frames, from the 3 frame slots: click with one, or feed it with funnels and arms. A frame gives 500 mB of Honey and 2 Honeycomb, and an empty Apiary Frame comes back. That takes 100 ticks at 16 RPM.");
        scene.idle(130);
        WorkshopSceneKit.input(scene, extractorPos, 0, ItemStack.EMPTY);
        WorkshopSceneKit.output(scene, extractorPos, 1, new ItemStack(Items.HONEYCOMB, 2));
        WorkshopSceneKit.output(scene, extractorPos, 2, new ItemStack(HoneyExtractors.APIARY_FRAME.get()));
        WorkshopSceneKit.machineState(scene, extractorPos, State.IDLE);
        WorkshopSceneKit.outputFluid(scene, extractorPos, 0, honey(500));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(extractorPos))
            .text("Empty frames in the extractor are hung into every hive it harvests, so a framed hive keeps producing Full Frames on its own.");
        scene.idle(120);

        // Stall rule.
        setHoney(scene, eastHive, 5);
        scene.world().modifyBlockEntity(extractorPos, WorkshopSceneKit.MACHINE,
            be -> be.outputTanks.get(0).fill(honey(4000), FluidAction.EXECUTE));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(eastHive))
            .text("If the honey, the honeycomb or a framed hive's Full Frame no longer fits, the hive is left alone and keeps its honey. Empty the tank and the harvest goes on.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Apiary Frames ----------------------------------------------------------------------------------------------

    public static void apiaryFrame(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("apiary_frame", "Hanging Apiary Frames in Hives");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos nestPos = util.grid().at(1, 2, 2);
        BlockPos hivePos = util.grid().at(3, 2, 2);
        BlockPos extractorPos = util.grid().at(5, 1, 2);
        BlockPos fanHive = util.grid().at(3, 1, 6);
        Selection nests = util.select().fromTo(1, 1, 2, 3, 2, 2);
        Selection extractor = util.select().position(extractorPos);
        Selection extractorKinetics = util.select().position(5, 0, 2).add(extractor);
        Selection fanRow = util.select().fromTo(3, 1, 6, 8, 1, 6);
        Selection fan = util.select().position(7, 1, 6).add(util.select().position(8, 1, 6));
        Selection extension = util.select().position(7, 1, 5).add(util.select().position(7, 1, 4));

        scene.idle(10);
        scene.world().showSection(nests, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().blockSurface(hivePos, Direction.SOUTH), Pointing.RIGHT, 40).rightClick()
            .withItem(new ItemStack(HoneyExtractors.APIARY_FRAME.get()));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(hivePos, Direction.SOUTH))
            .text("An Apiary Frame hangs inside a Beehive or a Bee Nest. Right-click the hive with the frame: one frame fits per hive, and a Deployer can place it too.");
        scene.idle(120);

        // Harvest by hand.
        scene.overlay().showControls(util.vector().blockSurface(hivePos, Direction.SOUTH), Pointing.RIGHT, 40).rightClick()
            .withItem(new ItemStack(Items.SHEARS));
        scene.idle(10);
        setHoney(scene, hivePos, 0);
        honeyDrip(scene, util, hivePos);
        scene.world().createItemEntity(util.vector().topOf(hivePos).add(0, 0.1, 0), util.vector().of(0, 0.2, 0),
            new ItemStack(HoneyExtractors.FULL_APIARY_FRAME.get()));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(hivePos))
            .text("Harvest a framed hive the usual way, with shears, a glass bottle or a Dispenser, and the frame pops out as a Full Apiary Frame. Spin it in a Honey Extractor for 500 mB of Honey and 2 Honeycomb and an empty frame back.");
        scene.idle(60);
        scene.world().modifyEntities(ItemEntity.class, ItemEntity::discard);
        scene.idle(70);

        // Taking the frame back.
        setHoney(scene, hivePos, 5);
        scene.overlay().showControls(util.vector().blockSurface(nestPos, Direction.SOUTH), Pointing.RIGHT, 50).rightClick()
            .whileSneaking();
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(nestPos, Direction.SOUTH))
            .text("To take an empty frame back out, sneak and right-click the hive with both hands empty. Breaking the hive drops its frame as well.");
        scene.idle(120);

        // The extractor.
        scene.world().showSection(extractor, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(extractorKinetics, 32);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.GREEN, "reach", box(util.vector().centerOf(extractorPos), 2), 100);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(extractorPos))
            .text("A Honey Extractor in reach harvests a framed hive by itself and keeps the Full Frame to spin. A framed hive then gives 750 mB of Honey and 3 Honeycomb in total, instead of 250 mB and 1.");
        scene.idle(60);
        setHoney(scene, hivePos, 0);
        honeyDrip(scene, util, hivePos);
        WorkshopSceneKit.input(scene, extractorPos, 0, new ItemStack(HoneyExtractors.FULL_APIARY_FRAME.get()));
        WorkshopSceneKit.outputFluid(scene, extractorPos, 0, honey(250));
        WorkshopSceneKit.output(scene, extractorPos, 0, new ItemStack(Items.HONEYCOMB));
        WorkshopSceneKit.machineState(scene, extractorPos, State.RUNNING);
        scene.idle(60);
        WorkshopSceneKit.input(scene, extractorPos, 0, ItemStack.EMPTY);
        WorkshopSceneKit.outputFluid(scene, extractorPos, 0, honey(500));
        WorkshopSceneKit.output(scene, extractorPos, 0, new ItemStack(Items.HONEYCOMB, 2));
        WorkshopSceneKit.output(scene, extractorPos, 1, new ItemStack(Items.HONEYCOMB));
        WorkshopSceneKit.output(scene, extractorPos, 2, new ItemStack(HoneyExtractors.APIARY_FRAME.get()));
        WorkshopSceneKit.machineState(scene, extractorPos, State.IDLE);
        scene.idle(20);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(extractorPos))
            .text("The spun frame turns into an empty Apiary Frame, and the extractor hangs it back into the next hive it harvests: the loop closes by itself.");
        scene.idle(120);

        // Sweetening.
        scene.world().showSection(fanRow, Direction.DOWN);
        scene.idle(15);
        scene.world().setKineticSpeed(fan, 64);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(fanHive))
            .text("Bees fill a hive slowly. An Encased Fan that blows through Sugar Cane into a hive (Bulk Sweetening) speeds it up: a hive with a bee inside gains a honey level every 400 ticks on average, on top of what the bees do.");
        scene.idle(60);
        setHoney(scene, fanHive, 3);
        scene.effects().emitParticles(util.vector().topOf(fanHive),
            scene.effects().simpleParticleEmitter(ParticleTypes.HAPPY_VILLAGER, Vec3.ZERO), 2, 3);
        scene.idle(60);

        scene.world().showSection(extension, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(extension, 64);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(util.grid().at(7, 1, 5)))
            .text("A Fan Extension beside the fan multiplies the effect: 2x below 128 RPM, 4x from 128 RPM and 6x at 256 RPM. That is a level every 200, 100 or about 67 ticks on average. Hives without a bee do not speed up.");
        scene.idle(60);
        setHoney(scene, fanHive, 4);
        scene.effects().emitParticles(util.vector().topOf(fanHive),
            scene.effects().simpleParticleEmitter(ParticleTypes.HAPPY_VILLAGER, Vec3.ZERO), 2, 3);
        scene.idle(30);
        setHoney(scene, fanHive, 5);
        scene.effects().emitParticles(util.vector().topOf(fanHive),
            scene.effects().simpleParticleEmitter(ParticleTypes.HAPPY_VILLAGER, Vec3.ZERO), 2, 3);
        scene.idle(60);
        scene.markAsFinished();
    }

    // ---- Item Vacuums -----------------------------------------------------------------------------------------------

    public static void itemVacuum(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("item_vacuum", "Collecting Items and Experience with Item Vacuums");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos vacPos = util.grid().at(4, 1, 4);
        BlockPos funnelPos = util.grid().at(5, 1, 4);
        BlockPos depotPos = util.grid().at(6, 1, 4);
        Vec3 centre = util.vector().centerOf(vacPos);
        Selection vacuum = util.select().position(vacPos);
        Selection kinetics = util.select().position(4, 0, 4).add(vacuum);
        Selection outFunnel = util.select().fromTo(5, 1, 4, 6, 1, 4);

        scene.idle(10);
        scene.world().showSection(vacuum, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vacPos))
            .text("The Andesite Item Vacuum pulls dropped items and experience towards itself. It is powered by a shaft from below, needs 2 stress units per RPM, and does nothing below 8 RPM.");
        scene.idle(110);

        scene.world().createItemEntity(new Vec3(6.0, 1.1, 4.5), Vec3.ZERO, new ItemStack(Items.COBBLESTONE, 12));
        scene.world().createItemEntity(new Vec3(4.5, 1.1, 2.8), Vec3.ZERO, new ItemStack(Items.WHEAT, 5));
        scene.world().createItemEntity(new Vec3(7.5, 1.1, 4.5), Vec3.ZERO, new ItemStack(Items.BONE, 3));
        scene.world().createItemEntity(new Vec3(1.0, 1.1, 4.5), Vec3.ZERO, new ItemStack(Items.ROTTEN_FLESH, 4));
        scene.idle(10);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.GREEN, "reach", sphere(centre, 2), 100);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vacPos))
            .text("Its reach is a sphere around the block. The radius grows with the speed: 2 blocks at 16 RPM, up to 8 blocks at 256 RPM. A faster shaft also pulls harder.");
        scene.idle(60);
        pull(scene, centre, 2, 24);
        scene.world().modifyBlockEntity(vacPos, ItemVacuumBlockEntity.class, be -> {
            be.buffer.setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 12));
            be.buffer.setStackInSlot(1, new ItemStack(Items.WHEAT, 5));
        });
        scene.idle(30);

        scene.world().setKineticSpeed(kinetics, 96);
        scene.effects().rotationSpeedIndicator(vacPos);
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.FAST, "reach", sphere(centre, 4), 100);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(vacPos))
            .text("At 96 RPM the radius is 4 blocks and the far items are drawn in as well.");
        scene.idle(50);
        pull(scene, centre, 4, 40);
        scene.world().modifyBlockEntity(vacPos, ItemVacuumBlockEntity.class, be -> {
            be.buffer.setStackInSlot(2, new ItemStack(Items.BONE, 3));
            be.buffer.setStackInSlot(3, new ItemStack(Items.ROTTEN_FLESH, 4));
        });
        scene.idle(20);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vacPos))
            .text("The Andesite Vacuum swallows one item per tick, from the nearest stack. Items a player just threw and items Create has marked as not to be moved are left alone, and so are items that do not fit its 9-slot buffer.");
        scene.idle(130);

        // Experience.
        scene.world().createEntity(level -> new ExperienceOrb(level, 7.0, 1.3, 4.5, 3));
        scene.world().createEntity(level -> new ExperienceOrb(level, 4.5, 1.3, 7.0, 4));
        scene.idle(10);
        pullOrbs(scene, centre, 4, 40);
        scene.world().modifyBlockEntity(vacPos, ItemVacuumBlockEntity.class,
            be -> be.buffer.setStackInSlot(4, new ItemStack(AllItems.EXP_NUGGET.get(), 2)));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vacPos))
            .text("Experience orbs become Nuggets of Experience, worth 3 XP each. Left-over points are kept until the next orb completes a nugget.");
        scene.idle(130);

        // Getting the buffer out.
        scene.world().showSection(outFunnel, Direction.WEST);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(vacPos), Pointing.DOWN, 40).rightClick();
        scene.idle(10);
        scene.world().modifyBlockEntity(vacPos, ItemVacuumBlockEntity.class, be -> {
            for (int slot = 0; slot < ItemVacuumBlockEntity.SLOTS; slot++)
                be.buffer.setStackInSlot(slot, ItemStack.EMPTY);
        });
        scene.world().flapFunnel(funnelPos, true);
        scene.world().createItemOnBeltLike(depotPos, Direction.WEST, new ItemStack(Items.COBBLESTONE, 12));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vacPos))
            .text("Click with an empty hand to take everything out, or pull from the buffer with funnels, chutes and arms. Nothing can be inserted from outside.");
        scene.idle(130);

        // Brass.
        scene.world().setBlock(vacPos, ItemVacuums.BRASS.block().get().defaultBlockState(), true);
        scene.world().setKineticSpeed(kinetics, 96);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vacPos))
            .text("The Brass Item Vacuum works the same way but takes whole stacks, up to 8 item entities and 8 orbs per tick. It needs 4 stress units per RPM.");
        scene.idle(130);

        scene.world().setFilterData(vacuum, ItemVacuumBlockEntity.class, new ItemStack(Items.COBBLESTONE));
        scene.overlay().showFilterSlotInput(util.vector().blockSurface(vacPos, Direction.UP), Direction.UP, 90);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(vacPos, Direction.UP))
            .text("It also has a filter slot on top, which takes any Create filter and limits which items it collects. Experience is never filtered.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Mechanical Fisher ------------------------------------------------------------------------------------------

    public static void mechanicalFisher(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("mechanical_fisher", "Fishing with the Mechanical Fisher");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos fisherPos = util.grid().at(3, 2, 3);
        BlockPos tankPos = util.grid().at(6, 2, 3);
        Selection slab = util.select().fromTo(0, 1, 0, 6, 1, 6);
        Selection pool = util.select().fromTo(2, 1, 2, 4, 1, 4);
        Selection wholePool = util.select().fromTo(1, 1, 1, 5, 1, 5);
        Selection fisher = util.select().fromTo(3, 2, 3, 3, 3, 3);
        Selection kinetics = fisher.copy();
        Selection feed = util.select().fromTo(4, 2, 3, 6, 2, 3);

        scene.idle(5);
        scene.world().showSection(slab, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(fisher, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 16);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(fisherPos))
            .text("The Mechanical Fisher hangs over a pool and fishes in it. Its shaft comes in from the top or from a side, never from below, and it needs 4 stress units per RPM.");
        scene.idle(120);

        scene.overlay().showOutlineWithText(pool, 110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(2, 1, 2))
            .text("It needs a 3x3 of water SOURCE blocks directly below it, centred under the Fisher.");
        scene.idle(120);

        scene.world().setBlock(util.grid().at(2, 1, 2), Blocks.STONE_BRICKS.defaultBlockState(), false);
        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(2, 1, 2))
            .text("Every one of the 9 blocks has to be a source. With one missing, or flowing water, it does nothing; the goggles tell how many are not sources.");
        scene.idle(120);
        scene.world().setBlock(util.grid().at(2, 1, 2), Blocks.WATER.defaultBlockState(), false);
        scene.idle(10);

        // Timing.
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(fisherPos))
            .text("A catch takes 9,600 divided by the RPM in ticks: 30 seconds at 16 RPM and 7.5 seconds at 64 RPM. It never goes faster than one catch every 80 ticks (4 seconds), which 120 RPM reaches.");
        scene.idle(60);
        scene.world().setKineticSpeed(kinetics, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(3, 3, 3));
        scene.idle(70);

        // Catch.
        clearFisher(scene, fisherPos);
        scene.world().modifyBlockEntity(fisherPos, FisherBlockEntity.class, be -> {
            be.outputInv.setStackInSlot(0, new ItemStack(Items.COD, 2));
            be.outputInv.setStackInSlot(1, new ItemStack(Items.SALMON));
            be.outputInv.setStackInSlot(2, new ItemStack(Items.LILY_PAD));
        });
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(fisherPos))
            .text("Water catches roll the vanilla fishing loot: fish, junk and treasure at 85%, 10% and 5%. The catch waits in 9 output slots. Take it with an empty hand, or pull it with funnels and arms.");
        scene.idle(130);

        // Bait.
        scene.overlay().showControls(util.vector().topOf(fisherPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.WHEAT));
        scene.idle(10);
        scene.world().modifyBlockEntity(fisherPos, FisherBlockEntity.class,
            be -> be.baitInv.setStackInSlot(0, new ItemStack(Items.WHEAT, 16)));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(fisherPos))
            .text("Bait goes in the bait slot, and one item is used per catch. Fish bait (seeds, wheat, bread, cod, salmon, berries, kelp) makes fish 92% likely and the catch 25% faster.");
        scene.idle(140);
        scene.overlay().showText(130)
            .placeNearTarget()
            .pointAt(util.vector().topOf(fisherPos))
            .text("Treasure bait (glow berries, amethyst, prismarine, lapis, nautilus shell) makes treasure 20% likely. Chum (rotten flesh, spider eyes, poisonous potato, bone meal) is 50% faster but 20% junk. Fishing without bait works too.");
        scene.idle(140);

        // Stall rule.
        scene.world().modifyBlockEntity(fisherPos, FisherBlockEntity.class, be -> {
            for (int slot = 0; slot < be.outputInv.getSlots(); slot++)
                be.outputInv.setStackInSlot(slot, new ItemStack(Items.COD, 8));
        });
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(fisherPos))
            .text("A catch needs an empty output slot. When they are all full the Fisher waits and uses no bait, until you empty it.");
        scene.idle(130);
        scene.overlay().showControls(util.vector().blockSurface(fisherPos, Direction.NORTH), Pointing.RIGHT, 40).rightClick();
        scene.idle(10);
        clearFisher(scene, fisherPos);
        scene.idle(30);

        // Lava.
        scene.world().showSection(feed, Direction.WEST);
        scene.idle(10);
        scene.world().setBlocks(pool, Blocks.LAVA.defaultBlockState(), true);
        WorkshopSceneKit.tank(scene, tankPos, new FluidStack(Blazesteel.MOLTEN_BLAZE.source().get(), 1000));
        scene.world().modifyBlockEntity(fisherPos, FisherBlockEntity.class, be -> {
            be.tank.fill(new FluidStack(Blazesteel.MOLTEN_BLAZE.source().get(), 1000), FluidAction.EXECUTE);
            be.outputInv.setStackInSlot(0, new ItemStack(Items.QUARTZ, 2));
            be.outputInv.setStackInSlot(1, new ItemStack(Items.MAGMA_CREAM));
            be.outputInv.setStackInSlot(2, new ItemStack(Items.BLAZE_ROD));
        });
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(5, 2, 3))
            .text("Over a 3x3 of lava sources it fishes the Nether instead, if Molten Blaze is piped in: 25 mB per catch from a 1,000 mB tank, otherwise nothing happens. Bait is ignored.");
        scene.idle(140);
        scene.overlay().showText(130)
            .placeNearTarget()
            .pointAt(util.vector().topOf(fisherPos))
            .text("Lava catches are quartz, magma cream, glowstone dust, nether wart, fungi, basalt, blackstone, soul sand, shroomlight, vines and roots, and rarely a Blaze Rod or Ghast Tear. No metal.");
        scene.idle(140);

        // Compressed.
        scene.world().setBlocks(wholePool, Blocks.WATER.defaultBlockState(), true);
        scene.world().setBlock(fisherPos, Fishers.COMPRESSED_FISHER.block().get().defaultBlockState()
            .setValue(FisherBlock.FACING, Direction.DOWN), true);
        scene.world().setKineticSpeed(kinetics, 64);
        scene.idle(10);
        scene.overlay().showOutlineWithText(wholePool, 140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(fisherPos))
            .text("The Compressed Mechanical Fisher needs a 5x5 pool. It rolls the loot 3 times per catch for the same one bait or 25 mB, works twice as fast (at least 40 ticks per catch), and has 18 output slots, 3 of which have to be empty. It needs 8x the stress.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Helpers (no scene text in here) ----------------------------------------------------------------------------

    /** The box around a sphere of the given radius, for reach outlines. */
    private static AABB sphere(Vec3 centre, double radius) {
        return new AABB(centre, centre).inflate(radius);
    }

    /** Empties a Fisher's output slots. */
    private static void clearFisher(CreateSceneBuilder scene, BlockPos pos) {
        scene.world().modifyBlockEntity(pos, FisherBlockEntity.class, be -> {
            for (int slot = 0; slot < be.outputInv.getSlots(); slot++)
                be.outputInv.setStackInSlot(slot, ItemStack.EMPTY);
        });
    }

    /** A cube reaching the given number of blocks from the block at a point, for reach outlines. */
    private static AABB box(Vec3 centre, double radius) {
        return new AABB(centre, centre).inflate(radius + 0.5);
    }

    /** An amount of Create's Honey. */
    private static FluidStack honey(int amount) {
        Fluid honey = AllFluids.HONEY.getSource();
        return new FluidStack(honey, amount);
    }

    /** Sets a hive's honey level. */
    private static void setHoney(CreateSceneBuilder scene, BlockPos pos, int level) {
        scene.world().modifyBlock(pos, state -> state.setValue(BeehiveBlock.HONEY_LEVEL, level), false);
    }

    /** Honey drips off a hive that was just harvested. */
    private static void honeyDrip(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos pos) {
        scene.effects().emitParticles(util.vector().centerOf(pos),
            scene.effects().simpleParticleEmitter(ParticleTypes.FALLING_HONEY, Vec3.ZERO), 6, 3);
    }

    /**
     * Pulls the item entities within {@code radius} of {@code centre} into it, one tick at a time, and removes them
     * when they arrive (what the vacuum's pull and absorb do on a server).
     */
    private static void pull(CreateSceneBuilder scene, Vec3 centre, double radius, int ticks) {
        for (int i = 0; i < ticks; i++) {
            scene.world().modifyEntities(ItemEntity.class, item -> {
                Vec3 delta = centre.subtract(item.position());
                double distance = delta.length();
                if (distance > radius && !item.isNoGravity())
                    return;
                if (distance < 0.7) {
                    item.discard();
                    return;
                }
                item.setNoGravity(true);
                item.setDeltaMovement(delta.scale(0.2 / distance));
            });
            scene.idle(1);
        }
    }

    /** The same for experience orbs. */
    private static void pullOrbs(CreateSceneBuilder scene, Vec3 centre, double radius, int ticks) {
        for (int i = 0; i < ticks; i++) {
            scene.world().modifyEntities(ExperienceOrb.class, orb -> {
                Vec3 delta = centre.subtract(orb.position());
                double distance = delta.length();
                if (distance > radius && !orb.isNoGravity())
                    return;
                if (distance < 0.7) {
                    orb.discard();
                    return;
                }
                orb.setNoGravity(true);
                orb.setDeltaMovement(delta.scale(0.15 / distance));
            });
            scene.idle(1);
        }
    }
}

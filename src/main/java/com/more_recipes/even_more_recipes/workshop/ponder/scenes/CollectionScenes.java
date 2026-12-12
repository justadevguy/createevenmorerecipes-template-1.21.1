package com.more_recipes.even_more_recipes.workshop.ponder.scenes;

import com.more_recipes.even_more_recipes.blazesteel.Blazesteel;
import com.more_recipes.even_more_recipes.workshop.fisher.FisherBlock;
import com.more_recipes.even_more_recipes.workshop.fisher.FisherBlockEntity;
import com.more_recipes.even_more_recipes.workshop.fisher.Fishers;
import com.more_recipes.even_more_recipes.workshop.gravel.Gravels;
import com.more_recipes.even_more_recipes.workshop.honey.HoneyExtractors;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.more_recipes.even_more_recipes.workshop.sifter.Sifters;
import com.more_recipes.even_more_recipes.workshop.vacuum.ItemVacuumBlockEntity;
import com.more_recipes.even_more_recipes.workshop.vacuum.ItemVacuums;
import com.simibubi.create.AllFluids;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingBehaviour.Mode;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Workshop scenes, group D (collection): Kinetic Sifter (with wet sifting, the gravels, more gravels and the lava hot wash), Honey Extractor, Apiary Frames, Item Vacuums, Mechanical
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
            .text("Every result has its own chance. Gravel through a String Mesh gives Flint 45%% of the time, Sand 25%%, and small chances of seeds, string, sticks, grass and Brimstone. A run takes 100 ticks at 16 RPM; faster shafts sift faster.");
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
            .text("Better meshes last longer, sift faster and are luckier. The Netting Mesh lasts 192 runs and takes 80%% of the time: gravel gives Flint 65%% of the time and Sand 35%%.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(sifterPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Sifters.IRON_MESH.get()));
        scene.idle(10);
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.IRON_MESH.get()));
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("The Iron Mesh lasts 768 runs at 60%% of the time: Flint 85%%, Sand 50%%.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().topOf(sifterPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Sifters.BRONZE_MESH.get()));
        scene.idle(10);
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.BRONZE_MESH.get()));
        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(sifterPos))
            .text("The Bronze Mesh lasts 2,048 runs at 40%% of the time, and gives two Flint 65%% of the time, and Sand 65%%.");
        scene.idle(120);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("Sifting never gives ore or gems, and only gives metal nuggets with an Iron Mesh or better: gravel gives iron, copper and zinc, sand copper and zinc, red sand and soul soil gold. The metal odds are x1 with Iron, x1.5 Bronze, x2 Steel and x3 Blazesteel. Dirt gives seeds, saplings and bone meal; nothing sifted turns back into gravel, sand or dirt.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(sifterPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Sifters.STEEL_MESH.get()));
        scene.idle(10);
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.STEEL_MESH.get()));
        scene.idle(30);
        scene.overlay().showControls(util.vector().topOf(sifterPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Sifters.BLAZESTEEL_MESH.get()));
        scene.idle(10);
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.BLAZESTEEL_MESH.get()));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(sifterPos))
            .text("The Steel Mesh lasts 6,144 runs at 30%% of the time, and the Blazesteel Mesh, the top tier, lasts 16,384 runs at 20%% of the time and does not burn.");
        scene.idle(130);
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.BRONZE_MESH.get()));
        scene.idle(10);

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

    // ---- Wet sifting -----------------------------------------------------------------------------------------------

    public static void wetSifting(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("wet_sifting", "Wet Sifting with Water");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos sifterPos = util.grid().at(3, 1, 3);
        BlockPos tankPos = util.grid().at(0, 1, 3);
        BlockPos outPos = util.grid().at(4, 1, 3);
        BlockPos depotPos = util.grid().at(5, 1, 3);
        Selection sifter = util.select().position(sifterPos);
        Selection kinetics = util.select().position(3, 0, 3).add(sifter);
        Selection feed = util.select().fromTo(0, 1, 3, 2, 1, 3);
        Selection outFunnel = util.select().fromTo(4, 1, 3, 5, 1, 3);

        scene.idle(10);
        scene.world().showSection(sifter, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 32);
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.IRON_MESH.get()));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("The Sifter has an optional 4,000 mB water tank (32,000 mB in the Compressed Sifter). Without water it sifts dry, as usual; with water it can run wet recipes, which use 100 mB of water per run.");
        scene.idle(120);

        // A bucket.
        scene.overlay().showControls(util.vector().topOf(sifterPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.WATER_BUCKET));
        scene.idle(10);
        WorkshopSceneKit.setInputFluid(scene, sifterPos, new FluidStack(Fluids.WATER, 1000));
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("Click with a water bucket, or another container of water, to pour it in. The tank only takes fluids a recipe uses.");
        scene.idle(110);

        // Pipes.
        scene.world().showSection(feed, Direction.EAST);
        scene.idle(10);
        WorkshopSceneKit.tank(scene, tankPos, new FluidStack(Fluids.WATER, 4000));
        WorkshopSceneKit.setInputFluid(scene, sifterPos, new FluidStack(Fluids.WATER, 4000));
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 1, 3))
            .text("Pipes fill it too, from any side but the bottom, so a pump and a tank keep it topped up.");
        scene.idle(110);

        // Wet run.
        scene.world().showSection(outFunnel, Direction.WEST);
        scene.idle(10);
        WorkshopSceneKit.input(scene, sifterPos, 0, new ItemStack(Items.GRAVEL, 16));
        WorkshopSceneKit.machineState(scene, sifterPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("A wet recipe always takes priority over the dry one for the same material and mesh: while there is water, gravel is sifted wet. Every run drains 100 mB of it.");
        scene.idle(130);

        WorkshopSceneKit.setInputFluid(scene, sifterPos, new FluidStack(Fluids.WATER, 3800));
        WorkshopSceneKit.output(scene, sifterPos, 0, new ItemStack(Items.IRON_NUGGET, 3));
        WorkshopSceneKit.output(scene, sifterPos, 1, new ItemStack(AllItems.COPPER_NUGGET.get(), 2));
        WorkshopSceneKit.output(scene, sifterPos, 2, new ItemStack(AllItems.ZINC_NUGGET.get(), 2));
        scene.world().flapFunnel(outPos, true);
        scene.world().createItemOnBeltLike(depotPos, Direction.WEST, new ItemStack(AllItems.COPPER_NUGGET.get(), 2));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(sifterPos))
            .text("Wet sifting is luckier with metal. Nuggets of the heavy metals (gold, silver, lead, uranium and osmium) come twice as often, and all other metals 1.25 times as often, on top of the mesh bonus. Metal still needs an Iron Mesh or better.");
        scene.idle(140);

        // Running dry.
        WorkshopSceneKit.setInputFluid(scene, sifterPos, new FluidStack(Fluids.WATER, 50));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(sifterPos))
            .text("When the tank holds less than one run's worth, the Sifter does not stop: it falls back to the dry recipe until water is back. A Compressed Sifter stops its wet runs at that point and finishes the cycle dry.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Sifting gravels ----------------------------------------------------------------------------------------------

    public static void siftingGravels(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("sifting_gravels", "Making Gravels to Sift for Metal");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos millPos = util.grid().at(1, 1, 2);
        BlockPos wheelsPos = util.grid().at(5, 2, 2);
        BlockPos depotPos = util.grid().at(5, 1, 2);
        BlockPos basinPos = util.grid().at(1, 1, 6);
        BlockPos pressPos = util.grid().at(1, 3, 6);
        BlockPos sifterPos = util.grid().at(6, 1, 6);
        BlockPos sifterDepot = util.grid().at(8, 1, 6);
        Selection mill = util.select().fromTo(1, 1, 2, 2, 1, 2);
        Selection millKinetics = util.select().position(2, 0, 2).add(util.select().position(2, 1, 2));
        Selection millstone = util.select().position(millPos);
        Selection westWheel = util.select().fromTo(4, 2, 2, 4, 2, 3);
        Selection eastWheel = util.select().fromTo(6, 2, 2, 6, 2, 3);
        Selection wheels = util.select().fromTo(4, 1, 2, 6, 2, 3);
        Selection basin = util.select().position(basinPos);
        Selection pedestal = util.select().fromTo(3, 1, 6, 3, 2, 6);
        Selection pressRig = util.select().fromTo(1, 3, 6, 3, 3, 6);
        Selection sifter = util.select().position(sifterPos);
        Selection sifterKinetics = util.select().position(6, 0, 6).add(sifter);
        Selection outFunnel = util.select().fromTo(7, 1, 6, 8, 1, 6);

        // The Millstone.
        scene.idle(10);
        scene.world().showSection(mill, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(millKinetics, 32);
        scene.world().setKineticSpeed(millstone, -32);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(millPos))
            .text("Gravels are made by grinding stone, and their only use is sifting. A Millstone grinds Tuff into Tuff Gravel, Deepslate or Cobbled Deepslate into Deepslate Gravel, and Blackstone into Blackstone Gravel.");
        scene.idle(60);
        scene.overlay().showControls(util.vector().topOf(millPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.TUFF));
        scene.idle(10);
        scene.world().modifyBlockEntity(millPos, MillstoneBlockEntity.class,
            be -> be.inputInv.setStackInSlot(0, new ItemStack(Items.TUFF)));
        scene.idle(50);
        scene.world().modifyBlockEntity(millPos, MillstoneBlockEntity.class, be -> {
            be.inputInv.setStackInSlot(0, ItemStack.EMPTY);
            be.outputInv.setStackInSlot(0, new ItemStack(Gravels.TUFF_GRAVEL_ITEM.get()));
        });
        scene.overlay().showControls(util.vector().topOf(millPos), Pointing.UP, 40)
            .withItem(new ItemStack(Gravels.TUFF_GRAVEL_ITEM.get()));
        scene.idle(60);
        scene.world().modifyBlockEntity(millPos, MillstoneBlockEntity.class,
            be -> be.outputInv.setStackInSlot(0, ItemStack.EMPTY));

        // The Crushing Wheels.
        scene.world().showSection(wheels, Direction.DOWN);
        scene.idle(15);
        scene.world().setKineticSpeed(westWheel, -16);
        scene.world().setKineticSpeed(eastWheel, 16);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(wheelsPos))
            .text("A pair of Crushing Wheels crushes Calcite into Calcite Gravel.");
        scene.idle(50);
        scene.world().createItemEntity(util.vector().topOf(wheelsPos).add(0, 1.5, 0), util.vector().of(0, 0, 0),
            new ItemStack(Items.CALCITE));
        scene.idle(25);
        scene.world().modifyEntities(ItemEntity.class, ItemEntity::discard);
        scene.effects().emitParticles(util.vector().centerOf(wheelsPos).add(0, -0.2, 0),
            scene.effects().particleEmitterWithinBlockSpace(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.CALCITE)),
                util.vector().of(0, 0, 0)), 3, 20);
        scene.idle(30);
        scene.world().createItemOnBeltLike(depotPos, Direction.UP, new ItemStack(Gravels.CALCITE_GRAVEL_ITEM.get()));
        scene.overlay().showControls(util.vector().topOf(depotPos), Pointing.UP, 40)
            .withItem(new ItemStack(Gravels.CALCITE_GRAVEL_ITEM.get()));
        scene.idle(60);

        // Basin and Mechanical Press.
        scene.world().showSection(basin, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(pedestal, Direction.DOWN);
        scene.world().showSection(pressRig, Direction.DOWN);
        scene.world().setKineticSpeed(pressRig, 32);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(basinPos))
            .text("The gravels of Create's coloured stones are pressed: Flint, a Clay Ball, a dye and water in a Basin under a Mechanical Press give 2 gravel. Green Dye makes Veridium Gravel, Blue Dye Asurine Gravel, Yellow Dye Ochrum Gravel and Red Dye Crimsite Gravel.");
        scene.overlay().showControls(util.vector().topOf(basinPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.FLINT));
        scene.idle(30);
        scene.overlay().showControls(util.vector().topOf(basinPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.CLAY_BALL));
        scene.idle(30);
        scene.overlay().showControls(util.vector().topOf(basinPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.GREEN_DYE));
        scene.idle(30);
        scene.overlay().showControls(util.vector().topOf(basinPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.WATER_BUCKET));
        scene.idle(30);
        scene.world().modifyBlockEntity(pressPos, MechanicalPressBlockEntity.class,
            be -> be.getPressingBehaviour().start(Mode.BASIN));
        scene.idle(35);
        scene.overlay().showControls(util.vector().topOf(basinPos), Pointing.DOWN, 50)
            .withItem(new ItemStack(Gravels.VERIDIUM_GRAVEL_ITEM.get(), 2));
        scene.idle(60);

        // The Sifter.
        scene.world().showSection(sifter, Direction.DOWN);
        scene.world().showSection(outFunnel, Direction.WEST);
        scene.idle(10);
        scene.world().setKineticSpeed(sifterKinetics, 32);
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.IRON_MESH.get()));
        scene.overlay().showControls(util.vector().topOf(sifterPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Gravels.VERIDIUM_GRAVEL_ITEM.get()));
        scene.idle(10);
        WorkshopSceneKit.input(scene, sifterPos, 0, new ItemStack(Gravels.VERIDIUM_GRAVEL_ITEM.get(), 2));
        WorkshopSceneKit.machineState(scene, sifterPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("Put a gravel in a Kinetic Sifter with an Iron Mesh or better and it sifts into metal nuggets. Veridium Gravel gives copper.");
        scene.idle(130);
        WorkshopSceneKit.output(scene, sifterPos, 0, new ItemStack(AllItems.COPPER_NUGGET.get(), 4));
        scene.world().flapFunnel(util.grid().at(7, 1, 6), true);
        scene.world().createItemOnBeltLike(sifterDepot, Direction.WEST, new ItemStack(AllItems.COPPER_NUGGET.get(), 4));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(sifterPos))
            .text("The other gravels are richer in their own metals: Asurine gives zinc, Ochrum gold, Crimsite iron, Calcite zinc, Blackstone gold, Deepslate iron and gold, and Tuff a mix. Wet sifting and better meshes give even more.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- More sifting gravels ---------------------------------------------------------------------------------------

    public static void moreSiftingGravels(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("more_sifting_gravels", "Gravels from Common Stone");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos millPos = util.grid().at(1, 1, 2);
        BlockPos wheelsPos = util.grid().at(5, 2, 2);
        BlockPos depotPos = util.grid().at(5, 1, 2);
        BlockPos sifterPos = util.grid().at(6, 1, 6);
        Selection mill = util.select().fromTo(1, 1, 2, 2, 1, 2);
        Selection millKinetics = util.select().position(2, 0, 2).add(util.select().position(2, 1, 2));
        Selection millstone = util.select().position(millPos);
        Selection westWheel = util.select().fromTo(4, 2, 2, 4, 2, 3);
        Selection eastWheel = util.select().fromTo(6, 2, 2, 6, 2, 3);
        Selection wheels = util.select().fromTo(4, 1, 2, 6, 2, 3);
        Selection sifter = util.select().position(sifterPos);
        Selection sifterKinetics = util.select().position(6, 0, 6).add(sifter);
        Selection outFunnel = util.select().fromTo(7, 1, 6, 8, 1, 6);

        // The Millstone.
        scene.idle(10);
        scene.world().showSection(mill, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(millKinetics, 32);
        scene.world().setKineticSpeed(millstone, -32);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(millPos))
            .text("Plain stone makes gravel too. A Millstone grinds Netherrack into Netherrack Gravel.");
        scene.idle(60);
        scene.overlay().showControls(util.vector().topOf(millPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.NETHERRACK));
        scene.idle(10);
        scene.world().modifyBlockEntity(millPos, MillstoneBlockEntity.class,
            be -> be.inputInv.setStackInSlot(0, new ItemStack(Items.NETHERRACK)));
        scene.idle(50);
        scene.world().modifyBlockEntity(millPos, MillstoneBlockEntity.class, be -> {
            be.inputInv.setStackInSlot(0, ItemStack.EMPTY);
            be.outputInv.setStackInSlot(0, new ItemStack(Gravels.NETHERRACK_GRAVEL_ITEM.get()));
        });
        scene.overlay().showControls(util.vector().topOf(millPos), Pointing.UP, 40)
            .withItem(new ItemStack(Gravels.NETHERRACK_GRAVEL_ITEM.get()));
        scene.idle(60);
        scene.world().modifyBlockEntity(millPos, MillstoneBlockEntity.class,
            be -> be.outputInv.setStackInSlot(0, ItemStack.EMPTY));

        // The Crushing Wheels.
        scene.world().showSection(wheels, Direction.DOWN);
        scene.idle(15);
        scene.world().setKineticSpeed(westWheel, -16);
        scene.world().setKineticSpeed(eastWheel, 16);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(wheelsPos))
            .text("A pair of Crushing Wheels crushes Granite into Granite Gravel.");
        scene.idle(50);
        scene.world().createItemEntity(util.vector().topOf(wheelsPos).add(0, 1.5, 0), util.vector().of(0, 0, 0),
            new ItemStack(Items.GRANITE));
        scene.idle(25);
        scene.world().modifyEntities(ItemEntity.class, ItemEntity::discard);
        scene.effects().emitParticles(util.vector().centerOf(wheelsPos).add(0, -0.2, 0),
            scene.effects().particleEmitterWithinBlockSpace(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.GRANITE)),
                util.vector().of(0, 0, 0)), 3, 20);
        scene.idle(30);
        scene.world().createItemOnBeltLike(depotPos, Direction.UP, new ItemStack(Gravels.GRANITE_GRAVEL_ITEM.get()));
        scene.overlay().showControls(util.vector().topOf(depotPos), Pointing.UP, 40)
            .withItem(new ItemStack(Gravels.GRANITE_GRAVEL_ITEM.get()));
        scene.idle(60);

        // Which stone, which machine.
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(wheelsPos))
            .text("Crushing Wheels make Granite Gravel from Granite, Andesite Gravel from Andesite and Dripstone Gravel from Dripstone Blocks. A Millstone makes Diorite Gravel from Diorite, Limestone Gravel from Limestone, Scoria Gravel from Scoria, Scorchia Gravel from Scorchia, Netherrack Gravel from Netherrack, Basalt Gravel from Basalt (polished or smooth too) and End Stone Gravel from End Stone.");
        scene.idle(170);

        // The mesh rule.
        scene.world().showSection(sifter, Direction.DOWN);
        scene.world().showSection(outFunnel, Direction.WEST);
        scene.idle(10);
        scene.world().setKineticSpeed(sifterKinetics, 32);
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.BRONZE_MESH.get()));
        WorkshopSceneKit.input(scene, sifterPos, 0, new ItemStack(Gravels.NETHERRACK_GRAVEL_ITEM.get(), 4));
        WorkshopSceneKit.machineState(scene, sifterPos, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("Sift them like the other gravels, but the harder stones need a better mesh. The Nether gravels (Scoria, Scorchia, Netherrack and Basalt) need a Bronze Mesh or better.");
        scene.idle(140);
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.STEEL_MESH.get()));
        WorkshopSceneKit.input(scene, sifterPos, 0, new ItemStack(Gravels.END_STONE_GRAVEL_ITEM.get(), 4));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(sifterPos))
            .text("End Stone Gravel needs a Steel Mesh or better. The Granite, Diorite, Andesite, Dripstone and Limestone gravels sift with the same meshes as the older gravels.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Hot wash ---------------------------------------------------------------------------------------------------

    public static void hotWash(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("hot_wash", "Hot Washing with Lava");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos sifterPos = util.grid().at(3, 1, 3);
        BlockPos outPos = util.grid().at(4, 1, 3);
        BlockPos depotPos = util.grid().at(5, 1, 3);
        Selection sifter = util.select().position(sifterPos);
        Selection kinetics = util.select().position(3, 0, 3).add(sifter);
        Selection outFunnel = util.select().fromTo(4, 1, 3, 5, 1, 3);

        scene.idle(10);
        scene.world().showSection(sifter, Direction.DOWN);
        scene.world().showSection(outFunnel, Direction.WEST);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 32);
        WorkshopSceneKit.input(scene, sifterPos, 1, new ItemStack(Sifters.BLAZESTEEL_MESH.get()));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("A Sifter fitted with a Blazesteel Mesh can take lava in its tank as well as water. Only the Blazesteel Mesh survives the heat: no other mesh can hot wash.");
        scene.idle(120);

        // The bucket.
        scene.overlay().showControls(util.vector().topOf(sifterPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.LAVA_BUCKET));
        scene.idle(10);
        WorkshopSceneKit.setInputFluid(scene, sifterPos, new FluidStack(Fluids.LAVA, 1000));
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("Pour lava in with a bucket, or pipe it in, just like water. A hot wash uses 100 mB of lava per run.");
        scene.idle(110);

        // The hot run.
        WorkshopSceneKit.input(scene, sifterPos, 0, new ItemStack(Gravels.NETHERRACK_GRAVEL_ITEM.get(), 16));
        WorkshopSceneKit.machineState(scene, sifterPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sifterPos))
            .text("Hot washing works on the Nether gravels: Netherrack, Scoria, Scorchia, Basalt and Blackstone Gravel, and on Soul Sand and Soul Soil. Like a wet recipe, it takes priority over the dry one.");
        scene.idle(130);

        WorkshopSceneKit.setInputFluid(scene, sifterPos, new FluidStack(Fluids.LAVA, 900));
        WorkshopSceneKit.output(scene, sifterPos, 0, new ItemStack(Items.GOLD_NUGGET, 4));
        WorkshopSceneKit.output(scene, sifterPos, 1, new ItemStack(Items.GLOWSTONE_DUST, 2));
        scene.world().flapFunnel(outPos, true);
        scene.world().createItemOnBeltLike(depotPos, Direction.WEST, new ItemStack(Items.GOLD_NUGGET, 4));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(sifterPos))
            .text("Lava beats water for the heavy metals: gold, silver, lead and the like come out far more often, and the Nether gravels can give Glowstone Dust as well.");
        scene.idle(140);

        // Running dry.
        WorkshopSceneKit.setInputFluid(scene, sifterPos, new FluidStack(Fluids.LAVA, 50));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(sifterPos))
            .text("When the tank holds less than one run's worth of lava, the Sifter falls back to the dry recipe until it is refilled.");
        scene.idle(130);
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

    // ---- Item Vacuums on contraptions -------------------------------------------------------------------------------

    public static void itemVacuumContraption(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("item_vacuum_contraption", "Item Vacuums on Contraptions");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos vacPos = util.grid().at(1, 1, 4);
        Selection rig = util.select().fromTo(1, 1, 4, 2, 1, 4);
        Vec3 start = util.vector().centerOf(vacPos);

        scene.idle(10);
        ElementLink<WorldSectionElement> contraption = scene.world().showIndependentSection(rig, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vacPos))
            .text("An Item Vacuum on a moving contraption keeps working. It has no shaft there, so it runs at a constant 64 RPM, whatever tier it is.");
        scene.idle(120);

        scene.world().createItemEntity(new Vec3(4.5, 1.1, 4.5), Vec3.ZERO, new ItemStack(Items.COBBLESTONE, 12));
        scene.world().createItemEntity(new Vec3(6.5, 1.1, 3.5), Vec3.ZERO, new ItemStack(Items.WHEAT, 5));
        scene.world().createItemEntity(new Vec3(7.5, 1.1, 5.5), Vec3.ZERO, new ItemStack(Items.BONE, 3));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vacPos))
            .text("Everything it collects goes into the contraption's storage: a barrel, a chest or an Item Vault. With no storage, or a full one, it swallows nothing, so nothing is dropped and picked up again.");
        scene.world().moveSection(contraption, util.vector().of(5, 0, 0), 90);
        for (int i = 0; i < 90; i++) {
            Vec3 centre = start.add(5.0 * i / 90, 0, 0);
            scene.world().modifyEntities(ItemEntity.class, item -> {
                Vec3 delta = centre.subtract(item.position());
                double distance = delta.length();
                if (distance > 3.5 && !item.isNoGravity())
                    return;
                if (distance < 0.8) {
                    item.discard();
                    return;
                }
                item.setNoGravity(true);
                item.setDeltaMovement(delta.scale(0.2 / distance));
            });
            scene.idle(1);
        }
        scene.idle(40);

        scene.overlay().chaseBoundingBoxOutline(PonderPalette.GREEN, "reach", sphere(start.add(5, 0, 0), 3.2), 110);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vacPos.offset(5, 0, 0)))
            .text("The reach is a sphere of 3.2 blocks for the Andesite and Brass tiers (4.8 Galvanized, 6.4 Compressed). A fast contraption adds up to 2 blocks, and things straight ahead of its motion are reached 50%% further.");
        scene.idle(130);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(vacPos.offset(5, 0, 0)))
            .text("The filter of a Brass, Galvanized or Compressed vacuum and an Ender Lens still count; set them before assembling. Contraption Controls can switch the vacuum off.");
        scene.idle(140);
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
            .text("Water catches roll the vanilla fishing loot: fish, junk and treasure at 85%%, 10%% and 5%%. The catch waits in 9 output slots. Take it with an empty hand, or pull it with funnels and arms.");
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
            .text("Bait goes in the bait slot, and one item is used per catch. Fish bait (seeds, wheat, bread, cod, salmon, berries, kelp) makes fish 92%% likely and the catch 25%% faster.");
        scene.idle(140);
        scene.overlay().showText(130)
            .placeNearTarget()
            .pointAt(util.vector().topOf(fisherPos))
            .text("Treasure bait (glow berries, amethyst, prismarine, lapis, nautilus shell) makes treasure 20%% likely. Chum (rotten flesh, spider eyes, poisonous potato, bone meal) is 50%% faster but 20%% junk. Fishing without bait works too.");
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

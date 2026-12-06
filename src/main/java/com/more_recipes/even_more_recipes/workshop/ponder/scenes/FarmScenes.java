package com.more_recipes.even_more_recipes.workshop.ponder.scenes;

import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.more_recipes.even_more_recipes.workshop.composter.ComposterDrums;
import com.more_recipes.even_more_recipes.workshop.loom.LoomBlockEntity;
import com.more_recipes.even_more_recipes.workshop.loom.Looms;
import com.more_recipes.even_more_recipes.workshop.loom.RopeBlock;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Workshop scenes, group B (textiles and farming): Mechanical Loom, Rope, Bulk Drying, Composter Drum, Rich Compost.
 * Structures: {@code tools/ponder/workshop_farm.py}. Text: inline literals, numbered by {@code tools/gen_ponder_lang.py}.
 * The helpers at the bottom hold no scene text.
 */
public class FarmScenes {

    // ---- Mechanical Loom ------------------------------------------------------------------------------------------

    public static void mechanicalLoom(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("mechanical_loom", "Weaving with the Mechanical Loom");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos loomPos = util.grid().at(1, 1, 2);
        BlockPos tankPos = util.grid().at(3, 1, 2);
        Selection motor = util.select().position(1, 0, 2);
        Selection loom = util.select().position(loomPos);
        Selection pipe = util.select().position(2, 1, 2);
        Selection tank = util.select().position(tankPos);
        Selection kinetics = motor.copy().add(loom);
        ItemStack string = new ItemStack(Items.STRING);

        scene.idle(10);
        scene.world().showSection(loom, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 32);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(loomPos))
            .text("The Mechanical Loom weaves string and cloth into textiles. It is powered by a shaft from below.");
        scene.idle(90);

        // 3 String -> Canvas
        scene.overlay().showControls(util.vector().topOf(loomPos), Pointing.DOWN, 40).rightClick()
            .withItem(string);
        scene.idle(10);
        WorkshopSceneKit.input(scene, loomPos, 0, new ItemStack(Items.STRING, 3));
        WorkshopSceneKit.machineState(scene, loomPos, State.RUNNING);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(loomPos))
            .text("Click it with items, drop them on top, or feed it with belts, funnels and arms. It takes up to nine stacks: 3 String weave 1 Canvas.");
        scene.idle(110);
        WorkshopSceneKit.input(scene, loomPos, 0, ItemStack.EMPTY);
        WorkshopSceneKit.output(scene, loomPos, 0, new ItemStack(Looms.CANVAS.get()));
        WorkshopSceneKit.machineState(scene, loomPos, State.IDLE);
        scene.idle(10);
        scene.overlay().showControls(util.vector().blockSurface(loomPos, Direction.WEST), Pointing.LEFT, 40)
            .rightClick();
        scene.idle(10);
        scene.overlay().showControls(util.vector().blockSurface(loomPos, Direction.WEST), Pointing.RIGHT, 30)
            .withItem(new ItemStack(Looms.CANVAS.get()));
        scene.overlay().showText(80)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(loomPos, Direction.WEST))
            .text("Finished textiles wait in a nine-slot output buffer. Click with an empty hand, or pull them out with funnels and arms.");
        scene.idle(90);
        WorkshopSceneKit.output(scene, loomPos, 0, ItemStack.EMPTY);

        // 4 String: Netting or Rope, and the filter
        WorkshopSceneKit.input(scene, loomPos, 0, new ItemStack(Items.STRING, 4));
        WorkshopSceneKit.machineState(scene, loomPos, State.RUNNING);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(loomPos))
            .text("Several recipes share their ingredients: 4 String can weave 2 Netting or 3 Rope. With nothing in the filter slot, the loom weaves Netting.");
        scene.idle(110);
        WorkshopSceneKit.input(scene, loomPos, 0, ItemStack.EMPTY);
        WorkshopSceneKit.output(scene, loomPos, 0, new ItemStack(Looms.NETTING.get(), 2));
        WorkshopSceneKit.machineState(scene, loomPos, State.IDLE);
        scene.idle(20);

        Vec3 filterSlot = util.vector().topOf(loomPos);
        scene.overlay().showFilterSlotInput(filterSlot, Direction.UP, 100);
        scene.idle(10);
        scene.overlay().showControls(filterSlot, Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Looms.ROPE_ITEM.get()));
        scene.idle(10);
        scene.world().setFilterData(loom, LoomBlockEntity.class, new ItemStack(Looms.ROPE_ITEM.get()));
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(filterSlot)
            .text("Put an item in the filter slot on top to pick the product. With Rope in it, the same 4 String weave 3 Rope instead.");
        scene.idle(30);
        WorkshopSceneKit.input(scene, loomPos, 0, new ItemStack(Items.STRING, 4));
        WorkshopSceneKit.machineState(scene, loomPos, State.RUNNING);
        scene.idle(80);
        WorkshopSceneKit.input(scene, loomPos, 0, ItemStack.EMPTY);
        WorkshopSceneKit.output(scene, loomPos, 1, new ItemStack(Looms.ROPE_ITEM.get(), 3));
        WorkshopSceneKit.machineState(scene, loomPos, State.IDLE);
        scene.idle(20);

        // Waterproof Canvas
        scene.world().setFilterData(loom, LoomBlockEntity.class, ItemStack.EMPTY);
        WorkshopSceneKit.output(scene, loomPos, 0, ItemStack.EMPTY);
        WorkshopSceneKit.output(scene, loomPos, 1, ItemStack.EMPTY);
        scene.world().showSection(pipe, Direction.WEST);
        scene.idle(5);
        scene.world().showSection(tank, Direction.DOWN);
        scene.idle(10);
        WorkshopSceneKit.tank(scene, tankPos, new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 1000));
        scene.idle(20);
        WorkshopSceneKit.inputFluid(scene, loomPos, new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 1000));
        WorkshopSceneKit.input(scene, loomPos, 0, new ItemStack(Looms.CANVAS.get(), 2));
        WorkshopSceneKit.machineState(scene, loomPos, State.RUNNING);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 1, 2))
            .text("Pipes fill its input tank, which holds 1,000 mB and only takes fluids a recipe uses. Canvas and 100 mB of Plant Oil weave Waterproof Canvas.");
        scene.idle(100);
        WorkshopSceneKit.input(scene, loomPos, 0, new ItemStack(Looms.CANVAS.get(), 1));
        WorkshopSceneKit.output(scene, loomPos, 0, new ItemStack(Looms.WATERPROOF_CANVAS.get()));
        scene.idle(30);

        // Other weaves
        WorkshopSceneKit.input(scene, loomPos, 0, ItemStack.EMPTY);
        WorkshopSceneKit.machineState(scene, loomPos, State.IDLE);
        scene.overlay().showControls(util.vector().topOf(loomPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.SLIME_BALL));
        scene.idle(10);
        WorkshopSceneKit.input(scene, loomPos, 0, new ItemStack(Items.STRING, 3));
        WorkshopSceneKit.input(scene, loomPos, 1, new ItemStack(Items.SLIME_BALL));
        WorkshopSceneKit.machineState(scene, loomPos, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(loomPos))
            .text("String and a Slimeball weave 2 Leads. Canvas, 2 Sticks and Andesite Alloy weave 4 White Sails, and 3 String and White Dye weave White Wool.");
        scene.idle(130);
        WorkshopSceneKit.input(scene, loomPos, 0, ItemStack.EMPTY);
        WorkshopSceneKit.input(scene, loomPos, 1, ItemStack.EMPTY);
        WorkshopSceneKit.output(scene, loomPos, 1, new ItemStack(Items.LEAD, 2));
        scene.overlay().showControls(util.vector().topOf(loomPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.RED_WOOL));
        scene.idle(10);
        WorkshopSceneKit.input(scene, loomPos, 0, new ItemStack(Items.RED_WOOL, 5));
        WorkshopSceneKit.input(scene, loomPos, 1, new ItemStack(Items.STICK));
        WorkshopSceneKit.machineState(scene, loomPos, State.RUNNING);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(loomPos))
            .text("Wool becomes 2 Carpets each, Banners with 5 wool and a Stick, and Beds with 2 wool and 3 Planks, in all 16 colours.");
        scene.idle(120);
        WorkshopSceneKit.input(scene, loomPos, 0, ItemStack.EMPTY);
        WorkshopSceneKit.input(scene, loomPos, 1, ItemStack.EMPTY);
        WorkshopSceneKit.output(scene, loomPos, 2, new ItemStack(Items.RED_BANNER));
        WorkshopSceneKit.machineState(scene, loomPos, State.IDLE);
        scene.idle(10);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(loomPos))
            .text("Recipe times are counted at 16 RPM: faster shafts weave faster. It needs 4 stress units per RPM.");
        scene.idle(100);
        scene.markAsFinished();
    }

    // ---- Rope -----------------------------------------------------------------------------------------------------

    public static void rope(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("rope", "Hanging Rope");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        Selection stone = util.select().fromTo(0, 1, 2, 0, 5, 2).add(util.select().fromTo(1, 5, 2, 2, 5, 2));
        Selection ropeTop = util.select().fromTo(2, 3, 2, 2, 4, 2);
        Selection ropeThird = util.select().position(2, 2, 2);
        Selection ropeFourth = util.select().position(2, 1, 2);
        Selection pool = util.select().fromTo(1, 1, 1, 3, 1, 3).substract(ropeFourth);
        BlockPos ledgePos = util.grid().at(2, 5, 2);
        ItemStack rope = new ItemStack(Looms.ROPE_ITEM.get());

        scene.idle(10);
        scene.world().showSection(stone, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(ropeTop, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 4, 2))
            .text("Rope is woven from 4 String in a Mechanical Loom. Place it under any solid block and it hangs there.");
        scene.idle(100);

        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(2, 3, 2), Direction.EAST), Pointing.RIGHT, 30)
            .rightClick().withItem(rope);
        scene.idle(10);
        scene.world().showSection(ropeThird, Direction.DOWN);
        scene.idle(25);
        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(2, 4, 2), Direction.EAST), Pointing.RIGHT, 30)
            .rightClick().withItem(rope);
        scene.idle(10);
        scene.world().showSection(ropeFourth, Direction.DOWN);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 2, 2))
            .text("Right-click a rope with more rope, anywhere on the strand, and a piece is added at its bottom. A strand can grow up to 256 pieces long.");
        scene.idle(120);

        scene.overlay().showOutline(PonderPalette.GREEN, "strand", util.select().fromTo(2, 1, 2, 2, 4, 2), 90);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 3, 2))
            .text("Rope has no collision and can be climbed like a ladder: walk into it, jump to climb up and sneak to hold on.");
        scene.idle(100);

        scene.world().showSection(pool, Direction.DOWN);
        scene.idle(15);
        scene.world().modifyBlock(util.grid().at(2, 1, 2), state -> state.setValue(RopeBlock.WATERLOGGED, true), false);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 1, 2))
            .text("It can be waterlogged, so a strand can run down into water and be climbed there as well.");
        scene.idle(90);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(ledgePos))
            .text("A strand only hangs while the block above it holds. Remove that block and the whole strand falls loose.");
        scene.idle(60);
        scene.world().destroyBlock(ledgePos);
        scene.idle(4);
        for (int y = 4; y >= 1; y--) {
            BlockPos at = util.grid().at(2, y, 2);
            scene.world().destroyBlock(at);
            scene.world().createItemEntity(util.vector().centerOf(at), util.vector().of(0, 0, 0), rope);
            scene.idle(3);
        }
        scene.idle(60);
        scene.markAsFinished();
    }

    // ---- Bulk Drying ----------------------------------------------------------------------------------------------

    public static void bulkDrying(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("bulk_drying", "Bulk Drying with a Hay Block");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);

        BlockPos hayPos = util.grid().at(3, 1, 3);
        BlockPos depotA = util.grid().at(4, 0, 3);
        BlockPos depotB = util.grid().at(5, 0, 3);
        Selection depotAOnly = util.select().position(depotA);
        Selection depotBOnly = util.select().position(depotB);
        Selection depots = depotAOnly.copy().add(depotBOnly);
        Selection fan = util.select().fromTo(0, 1, 3, 1, 1, 3);
        Selection hay = util.select().position(hayPos);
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

        scene.world().showSection(hay, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showOutlineWithText(hay, 90)
            .colored(PonderPalette.OUTPUT)
            .attachKeyFrame()
            .placeNearTarget()
            .text("A Hay Block in the air current turns it into a Bulk Drying current.");
        scene.idle(100);

        scene.world().showSection(depots, Direction.UP);
        scene.idle(15);
        depotItem(scene, depotAOnly, new ItemStack(Items.WET_SPONGE));
        depotItem(scene, depotBOnly, new ItemStack(Items.KELP));
        scene.idle(20);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(topA)
            .text("Items caught in the current dry out: Wet Sponges become Sponges and Kelp becomes Dried Kelp. Rotten Flesh becomes Leather half of the time.");
        scene.idle(30);
        dryingParticles(scene, topA);
        dryingParticles(scene, topB);
        scene.idle(30);
        depotItem(scene, depotAOnly, new ItemStack(Items.SPONGE));
        depotItem(scene, depotBOnly, new ItemStack(Items.DRIED_KELP));
        scene.overlay().showControls(topA, Pointing.DOWN, 30).withItem(new ItemStack(Items.SPONGE));
        scene.overlay().showControls(topB, Pointing.DOWN, 30).withItem(new ItemStack(Items.DRIED_KELP));
        scene.idle(70);

        depotItem(scene, depotAOnly, new ItemStack(Items.MUD));
        depotItem(scene, depotBOnly, new ItemStack(Items.BRAIN_CORAL));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(topB)
            .text("Mud dries into Clay Balls, every coral into its dead form, and Short Grass and Ferns into Dead Bush. Mossy Cobblestone and Mossy Stone Bricks lose their moss.");
        scene.idle(30);
        dryingParticles(scene, topA);
        dryingParticles(scene, topB);
        scene.idle(30);
        depotItem(scene, depotAOnly, new ItemStack(Items.CLAY_BALL, 2));
        depotItem(scene, depotBOnly, new ItemStack(Items.DEAD_BRAIN_CORAL));
        scene.overlay().showControls(topA, Pointing.DOWN, 30).withItem(new ItemStack(Items.CLAY_BALL));
        scene.overlay().showControls(topB, Pointing.DOWN, 30).withItem(new ItemStack(Items.DEAD_BRAIN_CORAL));
        scene.idle(80);

        depotItem(scene, depotAOnly, new ItemStack(ComposterDrums.PEAT_ITEM.get()));
        depotItem(scene, depotBOnly, new ItemStack(Items.MOSSY_COBBLESTONE));
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(topA)
            .text("Peat dries into Dried Peat, a fuel block. A Fan Extension speeds drying up, like every other bulk process.");
        scene.idle(30);
        dryingParticles(scene, topA);
        dryingParticles(scene, topB);
        scene.idle(30);
        depotItem(scene, depotAOnly, new ItemStack(ComposterDrums.DRIED_PEAT_ITEM.get()));
        depotItem(scene, depotBOnly, new ItemStack(Items.COBBLESTONE));
        scene.idle(60);

        Vec3 zombieSpot = util.vector().topOf(6, 0, 3);
        ElementLink<EntityElement> zombie = scene.world().createEntity(world -> {
            Zombie entity = EntityType.ZOMBIE.create(world);
            entity.setPos(zombieSpot.x, zombieSpot.y, zombieSpot.z);
            entity.xo = zombieSpot.x;
            entity.yo = zombieSpot.y;
            entity.zo = zombieSpot.z;
            entity.setYRot(90);
            entity.yRotO = 90;
            entity.yHeadRot = 90;
            entity.yHeadRotO = 90;
            entity.setSharedFlagOnFire(true);
            return entity;
        });
        scene.idle(20);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(zombieSpot.add(0, 1.5, 0))
            .text("The dry breeze also puts out burning creatures that are caught in the current.");
        scene.idle(40);
        scene.world().modifyEntity(zombie, entity -> {
            entity.setSharedFlagOnFire(false);
            entity.clearFire();
        });
        scene.idle(60);
        scene.markAsFinished();
    }

    // ---- Composter Drum -------------------------------------------------------------------------------------------

    public static void composterDrum(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("composter_drum", "Composting with the Composter Drum");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos drumPos = util.grid().at(1, 1, 2);
        BlockPos tankPos = util.grid().at(3, 1, 2);
        BlockPos burnerPos = util.grid().at(4, 1, 3);
        Selection motor = util.select().position(1, 0, 2);
        Selection drum = util.select().position(drumPos);
        Selection pipe = util.select().position(2, 1, 2);
        Selection tank = util.select().position(tankPos);
        Selection fuelLine = util.select().fromTo(3, 1, 3, 4, 1, 3);
        Selection kinetics = motor.copy().add(drum);
        FluidStack biogas = new FluidStack(WorkshopFluids.BIOGAS.source().get(), 100);

        scene.idle(10);
        scene.world().showSection(drum, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 32);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(drumPos))
            .text("The Composter Drum turns plants and scraps into Bone Meal and Biogas. It is powered by a shaft from below.");
        scene.idle(90);

        scene.overlay().showControls(util.vector().topOf(drumPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.WHEAT_SEEDS));
        scene.idle(10);
        WorkshopSceneKit.input(scene, drumPos, 0, new ItemStack(Items.WHEAT_SEEDS, 32));
        WorkshopSceneKit.machineState(scene, drumPos, State.RUNNING);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(drumPos))
            .text("It composts anything a vanilla Composter takes, up to 4 items every 40 ticks at 16 RPM. Each item counts for 1.5 times its usual chance.");
        scene.idle(120);

        WorkshopSceneKit.output(scene, drumPos, 0, new ItemStack(Items.BONE_MEAL, 4));
        WorkshopSceneKit.outputFluid(scene, drumPos, 0, biogas);
        scene.overlay().showText(90)
            .placeNearTarget()
            .pointAt(util.vector().topOf(drumPos))
            .text("Every 7 points make 1 Bone Meal and 25 mB of Biogas. The Bone Meal waits in the output buffer, the Biogas in a 4,000 mB tank.");
        scene.idle(100);

        scene.world().showSection(pipe, Direction.WEST);
        scene.idle(5);
        scene.world().showSection(tank, Direction.DOWN);
        scene.idle(10);
        emptyOutputTank(scene, drumPos);
        WorkshopSceneKit.tank(scene, tankPos, biogas);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 1, 2))
            .text("Pipes drain the Biogas from any side but the bottom.");
        scene.idle(90);

        scene.world().showSection(fuelLine, Direction.WEST);
        scene.idle(20);
        scene.world().modifyBlock(burnerPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.KINDLED), false);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(burnerPos))
            .text("Biogas is Blaze Burner fuel: 100 mB keep a burner Kindled for 200 ticks, half as good as Plant Oil. Bellows burn it too.");
        scene.idle(120);

        WorkshopSceneKit.input(scene, drumPos, 0, new ItemStack(Items.BONE_MEAL, 3));
        WorkshopSceneKit.input(scene, drumPos, 1, new ItemStack(Items.ROTTEN_FLESH, 2));
        WorkshopSceneKit.output(scene, drumPos, 0, ItemStack.EMPTY);
        scene.overlay().showControls(util.vector().topOf(drumPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.ROTTEN_FLESH));
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(drumPos))
            .text("Recipes win over plain composting: 3 Bone Meal and 2 Rotten Flesh tumble into 2 Rich Compost and 50 mB of Biogas.");
        scene.idle(120);
        WorkshopSceneKit.input(scene, drumPos, 0, ItemStack.EMPTY);
        WorkshopSceneKit.input(scene, drumPos, 1, ItemStack.EMPTY);
        WorkshopSceneKit.output(scene, drumPos, 0, new ItemStack(ComposterDrums.RICH_COMPOST.get(), 2));
        scene.idle(10);

        WorkshopSceneKit.input(scene, drumPos, 0, new ItemStack(Items.BONE_MEAL, 2));
        WorkshopSceneKit.input(scene, drumPos, 1, new ItemStack(Items.PUFFERFISH));
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(drumPos))
            .text("2 Bone Meal and a Spider Eye make 1 Rich Compost, with a Pufferfish 3, and 3 Bone Meal with a Fermented Spider Eye make 4.");
        scene.idle(120);
        WorkshopSceneKit.input(scene, drumPos, 0, ItemStack.EMPTY);
        WorkshopSceneKit.input(scene, drumPos, 1, ItemStack.EMPTY);
        WorkshopSceneKit.output(scene, drumPos, 1, new ItemStack(ComposterDrums.RICH_COMPOST.get(), 3));
        scene.idle(10);
        scene.overlay().showText(80)
            .placeNearTarget()
            .pointAt(util.vector().topOf(drumPos))
            .text("Rich Compost and Dirt then make Composted Soil. See the Rich Compost scene for what these are good for.");
        scene.idle(90);

        scene.world().setBlock(drumPos, ComposterDrums.COMPRESSED_DRUM.block().get().defaultBlockState(), true);
        scene.world().setKineticSpeed(kinetics, 32);
        WorkshopSceneKit.input(scene, drumPos, 0, new ItemStack(Items.WHEAT_SEEDS, 64));
        WorkshopSceneKit.machineState(scene, drumPos, State.RUNNING);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(drumPos))
            .text("The Compressed Composter Drum composts up to 64 items per cycle at twice the speed, with a 32,000 mB tank and 18 output slots. It needs 8x the stress.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Rich Compost ---------------------------------------------------------------------------------------------

    public static void richCompost(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("rich_compost", "Rich Compost, Composted Soil and Peat");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos drumPos = util.grid().at(1, 1, 1);
        BlockPos dirtPos = util.grid().at(2, 1, 3);
        BlockPos saplingPos = util.grid().at(2, 2, 3);
        BlockPos grassPos = util.grid().at(4, 1, 3);
        BlockPos wheatPos = util.grid().at(6, 2, 3);
        BlockPos dispenserPos = util.grid().at(7, 2, 3);
        Selection motor = util.select().position(1, 0, 1);
        Selection drum = util.select().position(drumPos);
        Selection kinetics = motor.copy().add(drum);
        ItemStack richCompost = new ItemStack(ComposterDrums.RICH_COMPOST.get());
        Vec3 sparkle = util.vector().centerOf(saplingPos);

        scene.idle(5);
        scene.world().showSection(util.select().position(dirtPos), Direction.DOWN);
        scene.world().showSection(util.select().position(grassPos), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(dirtPos), Pointing.DOWN, 30).rightClick().withItem(richCompost);
        scene.idle(10);
        scene.world().setBlock(dirtPos, Blocks.PODZOL.defaultBlockState(), true);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(grassPos), Pointing.DOWN, 30).rightClick().withItem(richCompost);
        scene.idle(10);
        scene.world().setBlock(grassPos, Blocks.PODZOL.defaultBlockState(), true);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(grassPos))
            .text("Rich Compost is a stronger Bone Meal. Used on Dirt, Coarse Dirt or Grass it makes Podzol, and on Podzol it makes Mycelium.");
        scene.idle(60);
        scene.overlay().showControls(util.vector().topOf(dirtPos), Pointing.DOWN, 30).rightClick().withItem(richCompost);
        scene.idle(10);
        scene.world().setBlock(dirtPos, Blocks.MYCELIUM.defaultBlockState(), true);
        scene.idle(50);

        scene.world().showSection(util.select().fromTo(6, 1, 3, 6, 2, 3), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(wheatPos), Pointing.DOWN, 30).rightClick().withItem(richCompost);
        scene.idle(10);
        scene.world().setBlock(wheatPos, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7), false);
        scene.effects().emitParticles(util.vector().centerOf(wheatPos),
            scene.effects().simpleParticleEmitter(ParticleTypes.HAPPY_VILLAGER, Vec3.ZERO), 3, 4);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(wheatPos))
            .text("On crops, saplings, flowers and anything else Bone Meal grows, it counts as two Bone Meal.");
        scene.idle(110);

        scene.world().setBlock(wheatPos, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 2), false);
        scene.world().showSection(util.select().fromTo(7, 1, 3, 7, 2, 3), Direction.WEST);
        scene.idle(20);
        scene.effects().indicateRedstone(dispenserPos);
        scene.idle(10);
        scene.world().setBlock(wheatPos, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7), false);
        scene.effects().emitParticles(util.vector().centerOf(wheatPos),
            scene.effects().simpleParticleEmitter(ParticleTypes.HAPPY_VILLAGER, Vec3.ZERO), 3, 4);
        scene.overlay().showText(90)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(dispenserPos, Direction.UP))
            .text("Dispensers and Deployers can use it as well, so a farm can feed itself.");
        scene.idle(100);

        scene.world().showSection(drum, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 32);
        WorkshopSceneKit.input(scene, drumPos, 0, new ItemStack(ComposterDrums.RICH_COMPOST.get(), 2));
        WorkshopSceneKit.input(scene, drumPos, 1, new ItemStack(Items.DIRT, 2));
        WorkshopSceneKit.machineState(scene, drumPos, State.RUNNING);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(drumPos))
            .text("Rich Compost tumbled with Dirt in a Composter Drum makes Composted Soil.");
        scene.idle(110);
        WorkshopSceneKit.input(scene, drumPos, 0, ItemStack.EMPTY);
        WorkshopSceneKit.input(scene, drumPos, 1, ItemStack.EMPTY);
        WorkshopSceneKit.output(scene, drumPos, 0, new ItemStack(ComposterDrums.COMPOSTED_SOIL_ITEM.get(), 2));
        WorkshopSceneKit.machineState(scene, drumPos, State.IDLE);
        scene.idle(10);

        scene.world().setBlock(dirtPos, ComposterDrums.COMPOSTED_SOIL.get().defaultBlockState(), true);
        scene.world().showSection(util.select().position(saplingPos), Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(dirtPos))
            .text("Composted Soil counts as dirt: saplings, flowers, sugar cane and bamboo grow on it. Grass never spreads onto it.");
        scene.idle(110);

        scene.effects().emitParticles(sparkle,
            scene.effects().simpleParticleEmitter(ParticleTypes.HAPPY_VILLAGER, Vec3.ZERO), 1, 40);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(sparkle)
            .text("In a Bulk Growing air current, plants on it grow one step faster along the ladder 2x, 3x, 4x, 6x: a 2x current grows them 3x, and 4x grows them 6x. Items and animals are not affected.");
        scene.idle(140);

        scene.overlay().showControls(util.vector().topOf(grassPos), Pointing.DOWN, 40)
            .withItem(new ItemStack(ComposterDrums.PEAT_ITEM.get()));
        scene.world().setBlock(grassPos, ComposterDrums.PEAT.get().defaultBlockState(), true);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(grassPos))
            .text("Mix Rich Compost, Dirt and 250 mB of water in a Basin, with no heat, to make Peat.");
        scene.idle(110);
        scene.overlay().showControls(util.vector().topOf(grassPos), Pointing.DOWN, 40)
            .withItem(new ItemStack(ComposterDrums.DRIED_PEAT_ITEM.get()));
        scene.world().setBlock(grassPos, ComposterDrums.DRIED_PEAT.get().defaultBlockState(), true);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(grassPos))
            .text("Dry the Peat in a Bulk Drying air current to get Dried Peat, a fuel block that burns for 4,000 ticks in a furnace.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Helpers (no scene text) ----------------------------------------------------------------------------------

    /** Puts an item on a depot as if it had been carried there (the way Create's own fan scene swaps its item). */
    private static void depotItem(CreateSceneBuilder scene, Selection depot, ItemStack stack) {
        scene.world().modifyBlockEntityNBT(depot, DepotBlockEntity.class,
            nbt -> nbt.put("HeldItem", new TransportedItemStack(stack).serializeNBT(scene.world().getHolderLookupProvider())));
    }

    /** Hay dust over a depot, as the Bulk Drying current throws. */
    private static void dryingParticles(CreateSceneBuilder scene, Vec3 at) {
        scene.effects().emitParticles(at.add(0, 0.2, 0), scene.effects().simpleParticleEmitter(
            new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.HAY_BLOCK.defaultBlockState()), new Vec3(0, 1 / 16f, 0)),
            .5f, 30);
    }

    /** Empties the first output tank of a Workshop machine (its fluid has been piped away). */
    private static void emptyOutputTank(CreateSceneBuilder scene, BlockPos pos) {
        scene.world().modifyBlockEntity(pos, WorkshopSceneKit.MACHINE, be -> {
            var tank = be.outputTanks.get(0);
            tank.drain(tank.getCapacity(), FluidAction.EXECUTE);
        });
    }
}

package com.more_recipes.even_more_recipes.workshop.ponder.scenes;

import com.google.common.collect.ImmutableList;
import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.more_recipes.even_more_recipes.workshop.bellows.Bellows;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvenBlockEntity;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvenControllerBlock;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvens;
import com.more_recipes.even_more_recipes.workshop.coke_oven.TreatedWood;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.more_recipes.even_more_recipes.workshop.oil_press.OilPresses;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.data.IntAttached;
import net.createmod.catnip.math.Pointing;
import net.createmod.catnip.nbt.NBTHelper;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Workshop scenes, group A (oil and fuel): Seed Oil Press, liquid Blaze Burner fuel, Bellows, Coke Oven, Treated Wood.
 * Structures: {@code tools/ponder/workshop_oil.py}. Text: inline literals, numbered by {@code tools/gen_ponder_lang.py}.
 * The Seed Oil Press scene is the reference for the other Workshop scenes (layout, pacing, how state is set by hand).
 */
public class OilScenes {

    // ---- Seed Oil Press -------------------------------------------------------------------------------------------

    public static void seedOilPress(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("seed_oil_press", "Pressing Plant Oil with the Seed Oil Press");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos pressPos = util.grid().at(1, 1, 2);
        BlockPos tankPos = util.grid().at(3, 1, 2);
        Selection motor = util.select().position(1, 0, 2);
        Selection press = util.select().position(pressPos);
        Selection pipe = util.select().position(2, 1, 2);
        Selection tank = util.select().position(tankPos);
        Selection kinetics = motor.copy().add(press);

        scene.idle(10);
        scene.world().showSection(press, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 32);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("The Seed Oil Press squeezes seeds into Plant Oil. It is powered by a shaft from below.");
        scene.idle(90);

        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.WHEAT_SEEDS));
        scene.idle(10);
        WorkshopSceneKit.input(scene, pressPos, 0, new ItemStack(Items.WHEAT_SEEDS, 32));
        WorkshopSceneKit.machineState(scene, pressPos, State.RUNNING);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("Click it with seeds, drop them on top, or feed it with belts, funnels and arms. Each seed gives 50 mB of Plant Oil.");
        scene.idle(110);

        scene.world().showSection(pipe, Direction.WEST);
        scene.idle(5);
        scene.world().showSection(tank, Direction.DOWN);
        scene.idle(10);
        WorkshopSceneKit.tank(scene, tankPos, new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 1000));
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 1, 2))
            .text("The oil collects in a 4,000 mB tank inside. Pipes drain it from any side but the bottom.");
        scene.idle(60);
        WorkshopSceneKit.tank(scene, tankPos, new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 1000));
        scene.idle(40);

        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.SUNFLOWER));
        scene.idle(10);
        WorkshopSceneKit.input(scene, pressPos, 0, new ItemStack(Items.SUNFLOWER, 8));
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("Sunflowers give 250 mB, and kelp 25 mB. Byproducts such as Green Dye wait in the output buffer.");
        scene.idle(80);
        WorkshopSceneKit.output(scene, pressPos, 0, new ItemStack(Items.GREEN_DYE, 3));
        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.LEFT, 40)
            .rightClick();
        scene.idle(10);
        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.RIGHT, 30)
            .withItem(new ItemStack(Items.GREEN_DYE));
        scene.overlay().showText(80)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pressPos, Direction.WEST))
            .text("Click with an empty hand to take them out, or pull them with funnels and arms.");
        scene.idle(90);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(pressPos))
            .text("Recipe times are counted at 16 RPM: faster shafts press faster. It needs 4 stress units per RPM.");
        scene.idle(100);

        scene.world().setBlock(pressPos, OilPresses.COMPRESSED_PRESS.block().get().defaultBlockState(), true);
        scene.world().setKineticSpeed(kinetics, 32);
        WorkshopSceneKit.machineState(scene, pressPos, State.RUNNING);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("The Compressed Seed Oil Press works twice as fast and up to 16 seeds per cycle, with a 32,000 mB tank and 18 output slots. It needs 8x the stress.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Blaze Burner liquid fuel ---------------------------------------------------------------------------------

    public static void blazeBurnerLiquidFuel(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("blaze_burner_liquid_fuel", "Fuelling Blaze Burners with Plant Oil");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(1, 1, 2);
        BlockPos tankPos = util.grid().at(3, 1, 2);
        Selection burner = util.select().fromTo(1, 1, 2, 1, 2, 2);
        Selection pipe = util.select().position(2, 1, 2);
        Selection tank = util.select().position(tankPos);

        scene.idle(10);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(burnerPos, Direction.WEST))
            .text("A Blaze Burner heats the Basin above it, but without fuel it goes cold. Besides solid fuel, it can burn liquid fuel from pipes.");
        scene.idle(90);

        scene.world().showSection(pipe, Direction.WEST);
        scene.idle(5);
        scene.world().showSection(tank, Direction.DOWN);
        scene.idle(10);
        WorkshopSceneKit.tank(scene, tankPos, new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 1000));
        scene.idle(20);
        scene.world().modifyBlock(burnerPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.KINDLED), false);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 1, 2))
            .text("Pipe in Plant Oil from the Seed Oil Press and the burner burns it: 100 mB keeps it burning for 400 ticks (20 seconds).");
        scene.idle(120);

        WorkshopSceneKit.drainTank(scene, tankPos);
        WorkshopSceneKit.tank(scene, tankPos, new FluidStack(WorkshopFluids.BIOGAS.source().get(), 1000));
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(tankPos))
            .text("Biogas from the Composter Drum works too, at half the burn time: 100 mB for 200 ticks. The Industry update adds more: Ethanol (600 ticks), Fuel Gas (800), Naphtha (1,000), Fuel Oil (1,400) and Kerosene (1,600 ticks).");
        scene.idle(120);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(burnerPos, Direction.WEST))
            .text("The burner fills up to Create's limit of 10,000 ticks, which is 2,500 mB of Plant Oil from empty. A pipe only delivers what still fits.");
        scene.idle(120);

        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(burnerPos, Direction.WEST))
            .text("Liquid fuel always keeps the burner Kindled, never Superheated. A Blaze Cake is still needed for the stronger heat.");
        scene.idle(110);

        scene.overlay().showControls(util.vector().blockSurface(burnerPos, Direction.NORTH), Pointing.RIGHT, 40).rightClick()
            .withItem(AllItems.BLAZE_CAKE.asStack());
        scene.idle(10);
        scene.world().modifyBlock(burnerPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.SEETHING), false);
        scene.idle(10);
        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(2, 1, 2))
            .text("While a Blaze Cake burns, the burner refuses liquid fuel. Creative burners and the Extreme Blaze Burner never take it.");
        scene.idle(120);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 1, 2))
            .text("Only fluid pipes and Portable Fluid Interfaces fill it. A Spout does not: it only fills items.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Bellows --------------------------------------------------------------------------------------------------

    public static void bellows(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("bellows", "Blowing Air with the Bellows");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos furnacePos = util.grid().at(1, 1, 2);
        BlockPos bellowsPos = util.grid().at(2, 1, 2);
        BlockPos tankPos = util.grid().at(2, 1, 0);
        Selection furnace = util.select().position(furnacePos);
        Selection bellows = util.select().position(bellowsPos);
        Selection motor = util.select().position(3, 1, 2);
        Selection kinetics = bellows.copy().add(motor);
        Selection feed = util.select().fromTo(2, 1, 0, 2, 1, 1);

        scene.idle(10);
        scene.world().showSection(furnace, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(motor, Direction.DOWN);
        scene.world().showSection(bellows, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(bellowsPos), Pointing.DOWN, 40).rightClick()
            .withItem(Bellows.BELLOWS.stack());
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(bellowsPos, Direction.NORTH))
            .text("The Bellows blows air into the block in front of it. Power comes in by the shaft at the back and it needs 2 stress units per RPM. Placed against a furnace, a campfire or a Blaze Burner, it turns to face it by itself.");
        scene.idle(120);

        scene.world().modifyBlockEntity(furnacePos, FurnaceBlockEntity.class, be -> {
            be.setItem(0, new ItemStack(Items.RAW_IRON, 16));
            be.setItem(1, new ItemStack(Items.COAL, 4));
        });
        scene.world().modifyBlock(furnacePos, state -> state.setValue(AbstractFurnaceBlock.LIT, true), false);
        scene.world().setKineticSpeed(kinetics, 64);
        scene.effects().rotationSpeedIndicator(bellowsPos);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(furnacePos))
            .text("Blowing into a lit furnace, smoker or blast furnace, it makes the cooking up to 4x faster and saves up to half of the fuel. It only helps while the furnace is lit and cooking.");
        scene.idle(120);

        scene.world().setKineticSpeed(kinetics, 256);
        scene.effects().rotationSpeedIndicator(bellowsPos);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(bellowsPos))
            .text("The strength follows the shaft speed: at 64 RPM the furnace cooks 1.75x as fast, at 256 RPM 4x. Anything faster than 256 RPM adds nothing.");
        scene.idle(120);

        scene.world().modifyBlockEntity(furnacePos, FurnaceBlockEntity.class, be -> be.setItem(2, new ItemStack(Items.IRON_INGOT, 6)));
        scene.world().setBlock(furnacePos, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true), true);
        scene.world().modifyBlockEntity(furnacePos, CampfireBlockEntity.class, be -> {
            be.getItems().set(0, new ItemStack(Items.BEEF));
            be.getItems().set(1, new ItemStack(Items.PORKCHOP));
        });
        scene.idle(10);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(furnacePos))
            .text("A lit campfire cooks the food on it up to 4x faster as well.");
        scene.idle(100);

        scene.world().setBlock(furnacePos, Blocks.FURNACE.defaultBlockState()
            .setValue(FurnaceBlock.FACING, Direction.SOUTH), true);
        scene.world().modifyBlockEntity(furnacePos, FurnaceBlockEntity.class,
            be -> be.setItem(0, new ItemStack(Items.RAW_COPPER, 16)));
        scene.world().showSection(feed, Direction.SOUTH);
        scene.idle(5);
        WorkshopSceneKit.tank(scene, tankPos, new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 1000));
        scene.idle(15);
        scene.world().modifyBlock(furnacePos, state -> state.setValue(AbstractFurnaceBlock.LIT, true), false);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 1, 1))
            .text("Pipes fill the Bellows' own 1,000 mB tank with a burner fuel such as Plant Oil. It then lights the furnace by itself: 100 mB burns for 400 ticks. The furnace needs something to smelt and an empty fuel slot.");
        scene.idle(140);

        scene.world().setBlock(furnacePos, AllBlocks.BLAZE_BURNER.getDefaultState()
            .setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.KINDLED), true);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(furnacePos, Direction.WEST))
            .text("In front of a Blaze Burner it gives back up to half of the burn time, so the fuel lasts up to twice as long. It never raises the heat level.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Coke Oven ------------------------------------------------------------------------------------------------

    public static void cokeOven(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("coke_oven", "Baking Coke and Creosote in the Coke Oven");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos controllerPos = util.grid().at(3, 2, 2);
        BlockPos eastTank = util.grid().at(6, 1, 3);
        BlockPos westTank = util.grid().at(0, 1, 3);
        BlockPos bellowsPos = util.grid().at(3, 2, 1);
        Selection floor = util.select().fromTo(2, 1, 2, 4, 1, 4);
        Selection ring = util.select().fromTo(2, 2, 2, 4, 2, 4);
        Selection roof = util.select().fromTo(2, 3, 2, 4, 3, 4);
        Selection eastFeed = util.select().fromTo(5, 1, 3, 6, 1, 3);
        Selection westFeed = util.select().fromTo(0, 1, 3, 1, 1, 3);
        Selection bellows = util.select().fromTo(3, 2, 0, 3, 2, 1);

        scene.idle(10);
        scene.world().showSection(floor, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(ring, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(4, 2, 3)))
            .text("The Coke Oven is a 3x3x3 shell of Coke Oven Bricks with a hollow middle. It needs no power and no fuel.");
        scene.idle(110);

        scene.overlay().showOutlineWithText(util.select().position(controllerPos), 100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(controllerPos, Direction.NORTH))
            .text("The Controller goes in the middle of the front face, with its door facing out. The oven extends behind it, and the inside has to stay empty.");
        scene.idle(110);

        scene.world().showSection(roof, Direction.DOWN);
        scene.idle(20);
        scene.world().modifyBlock(controllerPos, state -> state.setValue(CokeOvenControllerBlock.FORMED, true), false);
        WorkshopSceneKit.clientData(scene, controllerPos, CokeOvenBlockEntity.class, tag -> {
            tag.putBoolean("Formed", true);
            tag.putInt("State", CokeOvenBlockEntity.State.IDLE.ordinal());
        });
        scene.effects().indicateSuccess(controllerPos);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(3, 3, 3)))
            .text("When the shell is complete it forms by itself. Any other brick can be a Valve, which passes items and fluids through for pipes, funnels and arms.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().blockSurface(controllerPos, Direction.NORTH), Pointing.RIGHT, 40).rightClick()
            .withItem(new ItemStack(Items.COAL, 8));
        scene.idle(10);
        scene.world().modifyBlockEntity(controllerPos, CokeOvenBlockEntity.class,
            be -> be.inputInv.setStackInSlot(0, new ItemStack(Items.COAL, 8)));
        scene.world().modifyBlock(controllerPos, state -> state.setValue(CokeOvenControllerBlock.LIT, true), false);
        WorkshopSceneKit.clientData(scene, controllerPos, CokeOvenBlockEntity.class,
            tag -> tag.putInt("State", CokeOvenBlockEntity.State.BAKING.ordinal()));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(controllerPos, Direction.NORTH))
            .text("Click the Controller or a Valve with something bakeable, or feed it with belts, funnels and arms. A cycle bakes up to 8 items at once: 8 Coal become 8 Coke and 2,000 mB of Creosote in 600 ticks (30 seconds).");
        scene.idle(130);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(controllerPos))
            .text("Charcoal also makes Coke (100 mB of Creosote each). Logs bake into Charcoal and 250 mB in 400 ticks. A Block of Coal makes a Block of Coke and 2,250 mB in 5,400 ticks.");
        scene.idle(130);

        scene.world().modifyBlockEntity(controllerPos, CokeOvenBlockEntity.class, be -> {
            be.inputInv.setStackInSlot(0, ItemStack.EMPTY);
            be.outputInv.setStackInSlot(0, new ItemStack(CokeOvens.COKE.get(), 8));
            be.creosoteTank.fill(new FluidStack(WorkshopFluids.CREOSOTE.source().get(), 2000), FluidAction.EXECUTE);
        });
        scene.world().modifyBlock(controllerPos, state -> state.setValue(CokeOvenControllerBlock.LIT, false), false);
        WorkshopSceneKit.clientData(scene, controllerPos, CokeOvenBlockEntity.class,
            tag -> tag.putInt("State", CokeOvenBlockEntity.State.IDLE.ordinal()));
        scene.world().showSection(eastFeed, Direction.WEST);
        scene.idle(10);
        WorkshopSceneKit.tank(scene, eastTank, new FluidStack(WorkshopFluids.CREOSOTE.source().get(), 2000));
        scene.overlay().showControls(util.vector().blockSurface(controllerPos, Direction.NORTH), Pointing.RIGHT, 40).rightClick();
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(5, 1, 3))
            .text("Creosote waits in an 8,000 mB tank that only pipes can drain, through the Controller or any Valve. Coke goes to a 9-slot output buffer: take it with an empty hand, a funnel or an arm. If either is full, the oven waits.");
        scene.idle(140);

        scene.world().showSection(westFeed, Direction.EAST);
        scene.idle(10);
        WorkshopSceneKit.tank(scene, westTank, new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 1000));
        scene.world().modifyBlockEntity(controllerPos, CokeOvenBlockEntity.class,
            be -> be.oilTank.fill(new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 1000), FluidAction.EXECUTE));
        scene.world().modifyBlockEntity(controllerPos, CokeOvenBlockEntity.class,
            be -> be.inputInv.setStackInSlot(0, new ItemStack(Items.COAL, 8)));
        scene.world().modifyBlock(controllerPos, state -> state.setValue(CokeOvenControllerBlock.LIT, true), false);
        WorkshopSceneKit.clientData(scene, controllerPos, CokeOvenBlockEntity.class,
            tag -> tag.putInt("State", CokeOvenBlockEntity.State.BAKING.ordinal()));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().centerOf(1, 1, 3))
            .text("Piping Plant Oil into the oven doubles its speed. It uses 1 mB every 4 ticks of baking, from a 2,000 mB tank.");
        scene.idle(130);

        scene.world().showSection(bellows, Direction.SOUTH);
        scene.world().setKineticSpeed(bellows, 256);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(bellowsPos, Direction.WEST))
            .text("A Bellows blowing into the Controller or a Valve speeds it up too: up to 2x more at 256 RPM, so 4x in all together with Plant Oil.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Compressed Coke Oven -------------------------------------------------------------------------------------

    public static void compressedCokeOven(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("compressed_coke_oven", "The Compressed Coke Oven");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos controllerPos = util.grid().at(4, 3, 2);
        BlockPos eastTank = util.grid().at(8, 1, 4);
        Selection lower = util.select().fromTo(2, 1, 2, 6, 2, 6);
        Selection middle = util.select().fromTo(2, 3, 2, 6, 4, 6);
        Selection roof = util.select().fromTo(2, 5, 2, 6, 5, 6);
        Selection eastFeed = util.select().fromTo(7, 1, 4, 8, 1, 4);
        Selection westFeed = util.select().fromTo(0, 1, 4, 1, 1, 4);
        Selection bellows = util.select().fromTo(4, 3, 0, 4, 3, 1);

        scene.idle(10);
        scene.world().showSection(lower, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(middle, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(roof, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(controllerPos, Direction.NORTH))
            .text("The Compressed Coke Oven is a 5x5x5 shell of Compressed Coke Oven Bricks around a hollow 3x3x3 inside, with a Compressed Controller in the middle of the front face. Tiers never mix: ordinary bricks do not count.");
        scene.idle(130);

        scene.world().modifyBlock(controllerPos, state -> state.setValue(CokeOvenControllerBlock.FORMED, true), false);
        WorkshopSceneKit.clientData(scene, controllerPos, CokeOvenBlockEntity.class, tag -> {
            tag.putBoolean("Formed", true);
            tag.putInt("State", CokeOvenBlockEntity.State.BAKING.ordinal());
        });
        scene.world().modifyBlockEntity(controllerPos, CokeOvenBlockEntity.class,
            be -> be.inputInv.setStackInSlot(0, new ItemStack(Items.COAL, 32)));
        scene.world().modifyBlock(controllerPos, state -> state.setValue(CokeOvenControllerBlock.LIT, true), false);
        scene.effects().indicateSuccess(controllerPos);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(controllerPos, Direction.NORTH))
            .text("It bakes up to 32 items per cycle in the same recipe time: 32 Coal become 32 Coke and 8,000 mB of Creosote in 600 ticks.");
        scene.idle(130);

        scene.world().showSection(eastFeed, Direction.WEST);
        scene.world().showSection(westFeed, Direction.EAST);
        scene.idle(10);
        WorkshopSceneKit.tank(scene, eastTank, new FluidStack(WorkshopFluids.CREOSOTE.source().get(), 8000));
        WorkshopSceneKit.tank(scene, util.grid().at(0, 1, 4), new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 2000));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(7, 1, 4))
            .text("Its tanks are four times bigger: 32,000 mB of Creosote and 8,000 mB of Plant Oil. The output buffer has 18 slots. Valves work as before.");
        scene.idle(130);

        scene.world().showSection(bellows, Direction.SOUTH);
        scene.world().setKineticSpeed(bellows, 256);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(util.grid().at(4, 3, 1), Direction.WEST))
            .text("The speed-ups are the same: Plant Oil doubles the speed and a Bellows adds up to 2x more, 4x at most.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Treated Wood ---------------------------------------------------------------------------------------------

    public static void treatedWood(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("treated_wood", "Making Treated Wood from Creosote");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.65f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos depotPos = util.grid().at(1, 1, 3);
        BlockPos spoutPos = util.grid().at(1, 3, 3);
        BlockPos tankPos = util.grid().at(1, 1, 5);
        BlockPos basinPos = util.grid().at(4, 2, 3);
        BlockPos mixerPos = util.grid().at(4, 4, 3);
        BlockPos sawPos = util.grid().at(7, 1, 3);
        BlockPos plankPos = util.grid().at(4, 1, 1);
        Selection depot = util.select().position(depotPos);
        Selection spout = util.select().position(spoutPos);
        Selection spoutFeed = util.select().fromTo(1, 1, 5, 1, 3, 4);
        Selection mixerRig = util.select().fromTo(4, 1, 3, 4, 2, 3);
        Selection mixer = util.select().fromTo(4, 4, 3, 5, 4, 3);
        Selection sawRig = util.select().fromTo(7, 1, 3, 7, 1, 5);
        Selection plank = util.select().position(plankPos);
        FluidStack creosote = new FluidStack(WorkshopFluids.CREOSOTE.source().get(), 1000);

        scene.idle(10);
        scene.world().showSection(depot, Direction.DOWN);
        scene.world().showSection(spout, Direction.DOWN);
        scene.world().showSection(spoutFeed, Direction.NORTH);
        scene.idle(10);
        WorkshopSceneKit.tank(scene, tankPos, creosote);
        scene.world().modifyBlockEntity(spoutPos, SpoutBlockEntity.class,
            be -> be.getBehaviour(SmartFluidTankBehaviour.TYPE).getPrimaryHandler().setFluid(creosote.copy()));
        scene.world().createItemOnBeltLike(depotPos, Direction.NORTH, new ItemStack(Items.OAK_PLANKS));
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(spoutPos, Direction.WEST))
            .text("Treated Wood is wood soaked in Creosote from the Coke Oven. A Spout over a Depot fills one plank with 50 mB of Creosote.");
        scene.idle(60);
        scene.world().modifyBlockEntityNBT(spout, SpoutBlockEntity.class, nbt -> nbt.putInt("ProcessingTicks", 20));
        scene.idle(25);
        scene.world().removeItemsFromBelt(depotPos);
        scene.world().createItemOnBeltLike(depotPos, Direction.UP, new ItemStack(TreatedWood.PLANKS_ITEM.get()));
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(depotPos), Pointing.DOWN, 50)
            .withItem(new ItemStack(TreatedWood.PLANKS_ITEM.get()));
        scene.idle(60);

        scene.world().showSection(mixerRig, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(mixer, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(basinPos), Pointing.DOWN, 40)
            .withItem(new ItemStack(Items.OAK_PLANKS, 8));
        scene.world().createItemOnBeltLike(basinPos, Direction.UP, new ItemStack(Items.OAK_PLANKS, 8));
        scene.world().modifyBlockEntity(basinPos, BasinBlockEntity.class,
            be -> be.inputTank.getPrimaryHandler().fill(new FluidStack(WorkshopFluids.CREOSOTE.source().get(), 400), FluidAction.EXECUTE));
        scene.world().setKineticSpeed(mixer, 32);
        scene.world().modifyBlockEntity(mixerPos, MechanicalMixerBlockEntity.class, MechanicalMixerBlockEntity::startProcessingBasin);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(basinPos, Direction.NORTH))
            .text("A Mixer and Basin treat a whole batch: 8 planks and 400 mB of Creosote make 8 Treated Planks, with no heat needed.");
        scene.idle(100);
        scene.world().modifyBlockEntityNBT(util.select().position(basinPos), BasinBlockEntity.class, nbt -> nbt.put("VisualizedItems",
            NBTHelper.writeCompoundList(ImmutableList.of(IntAttached.with(1, new ItemStack(TreatedWood.PLANKS_ITEM.get(), 8))),
                ia -> (CompoundTag) ia.getValue().saveOptional(scene.world().getHolderLookupProvider()))));
        scene.idle(20);

        scene.world().showSection(plank, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(plankPos), Pointing.DOWN, 40).rightClick()
            .withItem(AllItems.ANDESITE_ALLOY.asStack());
        scene.idle(10);
        scene.world().setBlock(plankPos, TreatedWood.CASING.get().defaultBlockState(), true);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(plankPos, Direction.WEST))
            .text("Right-click Treated Planks with Andesite Alloy to make a Treated Wood Casing, as with Create's casings. It has connected textures.");
        scene.idle(120);

        scene.world().showSection(sawRig, Direction.DOWN);
        scene.world().setKineticSpeed(sawRig, 32);
        scene.idle(15);
        scene.world().createItemOnBeltLike(sawPos, Direction.WEST, new ItemStack(TreatedWood.PLANKS_ITEM.get()));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sawPos))
            .text("A Mechanical Saw cuts Treated Planks into 2 Treated Slabs or 1 Treated Stairs. With several results, the filter slot picks one. Fences and Fence Gates are crafted.");
        scene.idle(60);
        scene.world().createItemEntity(util.vector().topOf(sawPos).add(0.5, -.1, 0), util.vector().of(0.05, 0.18, 0),
            new ItemStack(TreatedWood.SLAB_ITEM.get(), 2));
        scene.idle(70);
        scene.world().modifyEntities(ItemEntity.class, Entity::discard);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(plankPos))
            .text("Tar-soaked wood is dark, and on purpose it does not burn. Treated Planks are not in the planks tag, so a Spout never treats them twice.");
        scene.idle(120);
        scene.markAsFinished();
    }
}

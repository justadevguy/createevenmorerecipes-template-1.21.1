package com.more_recipes.even_more_recipes.fluids2.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.BrewerySceneKit.burnerHeat;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.BrewerySceneKit.clientData;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.BrewerySceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.BrewerySceneKit.item;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.BrewerySceneKit.machineState;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.BrewerySceneKit.putTank;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.BrewerySceneKit.tank;

import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.cask.CaskBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.painter.SprayPainterBlockEntity;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Fluid Expansion II Brewery and Finishes Ponder scenes: Kettle to Cask to Tap, Juice Press and Carbonator,
 * Injection Molder and Layup Table, Spray Painter. Numbers are copied by hand from {@code guide/systems/fluid-expansion-2.md}
 * (X1a, X1b, X2, X3 as built) and the recipe JSON: change them together. Structures: {@code tools/ponder/fluids2_brewery.py}.
 * {@code %} in scene text is {@code %%} in the source.
 */
public final class BreweryScenes {

    private BreweryScenes() {}

    // ---- Brewing Kettle, Wooden Cask, Beverage Tap ------------------------------------------------------------------

    public static void brewingAging(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids2/brewing_aging", "Brewing, Aging and Serving");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(2, 1, 3);
        BlockPos kettlePos = util.grid().at(2, 2, 3);
        BlockPos waterPos = util.grid().at(2, 2, 1);
        BlockPos caskPos = util.grid().at(7, 1, 3);
        BlockPos tapPos = util.grid().at(7, 1, 4);
        Selection burner = util.select().position(burnerPos);
        Selection kettle = util.select().position(kettlePos);
        Selection motor = util.select().position(2, 3, 3);
        Selection kinetics = util.select().position(2, 3, 3).add(kettle);
        Selection waterRig = util.select().fromTo(2, 2, 1, 2, 2, 2).add(util.select().position(2, 1, 1));
        Selection pipes = util.select().fromTo(3, 2, 3, 7, 2, 3);
        Selection cask = util.select().position(caskPos);
        Selection tap = util.select().position(tapPos);
        ItemStack wheat = item("minecraft:wheat", 3);

        burnerHeat(scene, burnerPos, HeatLevel.NONE);
        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(kettle, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(motor, Direction.DOWN);
        scene.idle(12);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(kettlePos, Direction.NORTH))
            .text("The Brewing Kettle is heated from below by a Blaze Burner and stirred by a shaft in its top face: 8 su per RPM, at least 16 RPM, and a recipe's time is the time at 64 RPM. It has 4 item slots, two 4,000 mB input tanks and a 4,000 mB output tank.");
        scene.idle(160);

        scene.world().showSection(waterRig, Direction.SOUTH);
        scene.idle(10);
        tank(scene, waterPos, fluid("minecraft:water", 4000));
        scene.overlay().showControls(util.vector().topOf(kettlePos), Pointing.DOWN, 40).rightClick().withItem(wheat);
        scene.world().modifyBlockEntity(kettlePos, KettleBlockEntity.class, be -> {
            be.inputInv.setStackInSlot(0, wheat.copy());
            be.inputs[0].setFluid(fluid("minecraft:water", 1000));
        });
        clientData(scene, kettlePos, KettleBlockEntity.class, tag -> {
            tag.putBoolean("Active", true);
            tag.putBoolean("NeedsHeat", true);
            tag.putInt("RecipeTime", 400);
        });
        scene.idle(10);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("Click it with the ingredients, or let pipes and funnels fill it: 3 Wheat and 1,000 mB of Water brew 1,000 mB of Wort in 400 ticks, but only over a Kindled (Heated) burner or hotter. A recipe with no heat requirement, like Cold Brew coffee, runs without a burner at half speed.");
        scene.idle(100);

        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        scene.world().setKineticSpeed(kinetics, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(2, 3, 3));
        scene.effects().indicateSuccess(burnerPos);
        clientData(scene, kettlePos, KettleBlockEntity.class, tag -> {
            tag.putBoolean("NeedsHeat", false);
            tag.putBoolean("Running", true);
            tag.putInt("HeatLevel", HeatLevel.KINDLED.ordinal());
            tag.putFloat("Progress", 200);
        });
        scene.idle(80);

        scene.world().setKineticSpeed(kinetics, 0);
        scene.world().modifyBlockEntity(kettlePos, KettleBlockEntity.class, be -> {
            be.inputInv.setStackInSlot(0, ItemStack.EMPTY);
            be.inputs[0].setFluid(FluidStack.EMPTY);
            be.output.setFluid(fluid("wort", 1000));
        });
        clientData(scene, kettlePos, KettleBlockEntity.class, tag -> {
            tag.putBoolean("Active", false);
            tag.putBoolean("Running", false);
            tag.putFloat("Progress", 0);
        });
        scene.idle(20);
        scene.world().showSection(pipes, Direction.WEST);
        scene.world().modifyBlockEntity(kettlePos, KettleBlockEntity.class, be -> be.output.setFluid(FluidStack.EMPTY));
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(util.grid().at(5, 2, 3)))
            .text("Pipes carry the Wort on: with 100 mB of Yeast Culture a Fermentation Vat turns 1,000 mB of it into 800 mB of Beer and 100 mB of Carbon Dioxide. Beer is what a Cask ages.");
        scene.idle(160);

        scene.world().showSection(cask, Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlockEntity(caskPos, CaskBlockEntity.class, be -> {
            be.core().inputs[0].setFluid(fluid("beer", 750));
            be.core().inputs[1].setFluid(fluid("ethanol", 250));
        });
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(caskPos))
            .text("A Wooden Cask ages fluids with no stress at all. Whiskey needs 250 mB of Ethanol and 750 mB of Beer in an Oak Cask for 72,000 ticks, 3 days. The wood matters: spruce ages Ale, dark oak Stout and Rum, cherry Berry and Glow Wine, acacia Dandelion Wine.");
        scene.idle(120);
        scene.world().modifyBlockEntity(caskPos, CaskBlockEntity.class, be -> {
            be.core().inputs[0].setFluid(FluidStack.EMPTY);
            be.core().inputs[1].setFluid(FluidStack.EMPTY);
            be.core().output.setFluid(fluid("whiskey", 1000));
        });
        scene.effects().indicateSuccess(caskPos);
        scene.idle(60);

        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(caskPos))
            .text("A cask ages a whole tank at once and starts over if the contents stop matching. A Large Cask, up to 3 by 3 by 3 casks joined, holds 36,000 mB and ages 25%% faster. Goggles show the progress and the time left.");
        scene.idle(160);

        scene.world().showSection(tap, Direction.NORTH);
        scene.idle(10);
        ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
        scene.overlay().showControls(util.vector().topOf(tapPos), Pointing.DOWN, 40).rightClick().withItem(bottle);
        scene.idle(45);
        scene.overlay().showControls(util.vector().topOf(tapPos), Pointing.DOWN, 40).rightClick().withItem(item("whiskey_bottle", 1));
        scene.world().modifyBlockEntity(caskPos, CaskBlockEntity.class, be -> be.core().output.setFluid(fluid("whiskey", 750)));
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(tapPos, Direction.SOUTH))
            .text("A Beverage Tap on the side of a cask, tank or any block with a fluid handler serves drinks: a click with a Glass Bottle or a Mug draws 250 mB from the block behind it. Whiskey gives Fire Resistance for 90 seconds, and three alcoholic drinks within 600 ticks add Nausea.");
        scene.idle(170);
        scene.markAsFinished();
    }

    // ---- Juice Press and Carbonator ---------------------------------------------------------------------------------

    public static void juiceCarbonator(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids2/juice_carbonator", "Juice and Soda");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos pressPos = util.grid().at(2, 1, 3);
        BlockPos juiceTankPos = util.grid().at(4, 1, 3);
        BlockPos carbPos = util.grid().at(8, 1, 3);
        BlockPos syrupPos = util.grid().at(8, 1, 1);
        BlockPos gasPos = util.grid().at(8, 1, 5);
        BlockPos sodaPos = util.grid().at(10, 1, 3);
        Selection press = util.select().position(pressPos);
        Selection pressKinetics = util.select().position(2, 0, 3).add(press);
        Selection juiceRig = util.select().fromTo(3, 1, 3, 4, 1, 3);
        Selection carb = util.select().position(carbPos);
        Selection carbMotor = util.select().position(8, 2, 3);
        Selection carbKinetics = util.select().position(8, 2, 3).add(carb);
        Selection feedRig = util.select().fromTo(8, 1, 1, 8, 1, 2).add(util.select().fromTo(8, 1, 4, 8, 1, 5));
        Selection outRig = util.select().fromTo(9, 1, 3, 10, 1, 3);
        ItemStack apples = item("minecraft:apple", 4);

        scene.idle(5);
        scene.world().showSection(press, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(pressKinetics, 16);
        scene.effects().rotationSpeedIndicator(pressPos);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("The Juice Press turns on a shaft from below: 4 su per RPM, and a recipe's time is the time at 16 RPM. It presses fruit into juice in 100 ticks: 4 Apples make 400 mB of Apple Juice, 6 Sweet Berries 300 mB of Berry Juice, 4 Carrots 250 mB of Carrot Juice, 4 Sugar Cane 200 mB of Sugar Syrup.");
        scene.idle(100);
        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 40).rightClick().withItem(apples);
        scene.world().modifyBlockEntity(pressPos, BrewerySceneKit.MACHINE, be -> be.inputInv.setStackInSlot(0, apples.copy()));
        machineState(scene, pressPos, State.RUNNING);
        scene.idle(60);
        scene.world().modifyBlockEntity(pressPos, BrewerySceneKit.MACHINE, be -> {
            be.inputInv.setStackInSlot(0, ItemStack.EMPTY);
            be.outputTanks.get(0).setFluid(fluid("apple_juice", 400));
        });
        scene.world().showSection(juiceRig, Direction.WEST);
        scene.idle(10);
        tank(scene, juiceTankPos, fluid("apple_juice", 400));
        scene.world().modifyBlockEntity(pressPos, BrewerySceneKit.MACHINE, be -> be.outputTanks.get(0).setFluid(FluidStack.EMPTY));
        machineState(scene, pressPos, State.IDLE);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(juiceTankPos))
            .text("The juice goes into a 4,000 mB tank that pipes drain, and a byproduct such as Bone Meal can land in its output slots. The Compressed Juice Press works twice as fast, for 8 times the stress, with a 32,000 mB tank.");
        scene.idle(160);

        scene.world().setKineticSpeed(pressKinetics, 0);
        scene.world().showSection(carb, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(carbMotor, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(feedRig, Direction.SOUTH);
        scene.idle(10);
        tank(scene, syrupPos, fluid("soda_syrup", 4000));
        tank(scene, gasPos, fluid("carbon_dioxide", 4000));
        scene.world().modifyBlockEntity(carbPos, KettleBlockEntity.class, be -> {
            be.inputs[0].setFluid(fluid("soda_syrup", 250));
            be.inputs[1].setFluid(fluid("carbon_dioxide", 500));
        });
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(carbPos, Direction.NORTH))
            .text("The Carbonator is a Kettle without a burner: a shaft in its top face, 8 su per RPM, at least 16 RPM, a recipe's time at 64 RPM. Its two tanks are pressure-rated, so it can hold Carbon Dioxide gas.");
        scene.idle(160);

        scene.world().setKineticSpeed(carbKinetics, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(8, 2, 3));
        clientData(scene, carbPos, KettleBlockEntity.class, tag -> {
            tag.putBoolean("Active", true);
            tag.putBoolean("Running", true);
            tag.putInt("RecipeTime", 200);
            tag.putFloat("Progress", 100);
        });
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(carbPos, Direction.EAST))
            .text("250 mB of Soda Syrup and 500 mB of Carbon Dioxide make 750 mB of Soda Pop in 200 ticks. Soda Syrup is brewed in a Kettle from 2 Sugar, 2 Sweet Berries and 1,000 mB of Water; a Fermentation Vat gives off 100 mB of Carbon Dioxide when it ferments Beer.");
        scene.idle(100);

        scene.world().setKineticSpeed(carbKinetics, 0);
        scene.world().showSection(outRig, Direction.WEST);
        scene.world().modifyBlockEntity(carbPos, KettleBlockEntity.class, be -> {
            be.inputs[0].setFluid(FluidStack.EMPTY);
            be.inputs[1].setFluid(FluidStack.EMPTY);
            be.output.setFluid(fluid("soda_pop", 750));
        });
        clientData(scene, carbPos, KettleBlockEntity.class, tag -> {
            tag.putBoolean("Active", false);
            tag.putBoolean("Running", false);
            tag.putFloat("Progress", 0);
        });
        scene.idle(10);
        tank(scene, sodaPos, fluid("soda_pop", 750));
        scene.world().modifyBlockEntity(carbPos, KettleBlockEntity.class, be -> be.output.setFluid(FluidStack.EMPTY));
        scene.effects().indicateSuccess(sodaPos);
        scene.idle(10);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(sodaPos))
            .text("The same Carbonator makes Sparkling Water from 1,000 mB of Water and 500 mB of Carbon Dioxide, and Mineral Water from 500 mB of Sparkling Water and 1 Salt. A Bottler or Beverage Tap turns a drink into a bottle: Soda Pop gives Speed II and Jump Boost I for 20 seconds.");
        scene.idle(180);
        scene.markAsFinished();
    }

    // ---- Injection Molder and Fiberglass Layup Table ----------------------------------------------------------------

    public static void polymersLayup(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids2/polymers_layup", "Moulding Plastic and Laying Up Fiberglass");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos molderPos = util.grid().at(2, 1, 3);
        BlockPos meltPos = util.grid().at(2, 1, 1);
        BlockPos layupPos = util.grid().at(8, 1, 3);
        BlockPos resinPos = util.grid().at(8, 1, 1);
        BlockPos hardenerPos = util.grid().at(8, 1, 5);
        Selection molder = util.select().position(molderPos);
        Selection molderMotor = util.select().position(2, 2, 3);
        Selection molderKinetics = util.select().position(2, 2, 3).add(molder);
        Selection meltRig = util.select().fromTo(2, 1, 1, 2, 1, 2);
        Selection layup = util.select().position(layupPos);
        Selection layupMotor = util.select().position(8, 2, 3);
        Selection layupKinetics = util.select().position(8, 2, 3).add(layup);
        Selection layupRig = util.select().fromTo(8, 1, 1, 8, 1, 2).add(util.select().fromTo(8, 1, 4, 8, 1, 5));
        ItemStack mould = item("mould_gear", 1);
        ItemStack mat = item("glass_fibre_mat", 1);

        scene.idle(5);
        scene.world().showSection(molder, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(molderMotor, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(molderPos, Direction.NORTH))
            .text("The Injection Molder presses molten plastic into a part. It is a Kettle without a burner, because the melt is already hot: a shaft in its top face, 16 su per RPM, at least 16 RPM, and a recipe's time is the time at 64 RPM.");
        scene.idle(150);

        scene.world().showSection(meltRig, Direction.SOUTH);
        scene.idle(10);
        tank(scene, meltPos, fluid("nylon_melt", 4000));
        scene.overlay().showControls(util.vector().topOf(molderPos), Pointing.DOWN, 40).rightClick().withItem(mould);
        scene.world().modifyBlockEntity(molderPos, KettleBlockEntity.class, be -> {
            be.inputInv.setStackInSlot(0, mould.copy());
            be.inputs[0].setFluid(fluid("nylon_melt", 250));
        });
        scene.idle(10);
        scene.world().setKineticSpeed(molderKinetics, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(2, 2, 3));
        clientData(scene, molderPos, KettleBlockEntity.class, tag -> {
            tag.putBoolean("Active", true);
            tag.putBoolean("Running", true);
            tag.putInt("RecipeTime", 200);
            tag.putFloat("Progress", 100);
        });
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(molderPos))
            .text("Pipe the melt in and put a mould in an item slot: a mould is never used up. 250 mB of Nylon Melt and a Mould Gear make 1 Nylon Gear in 200 ticks, and with a Mould Bushing they make 2 Nylon Bushings.");
        scene.idle(100);
        scene.world().setKineticSpeed(molderKinetics, 0);
        scene.world().modifyBlockEntity(molderPos, KettleBlockEntity.class, be -> {
            be.inputs[0].setFluid(FluidStack.EMPTY);
            be.outputInv.setStackInSlot(0, item("nylon_gear", 1));
        });
        clientData(scene, molderPos, KettleBlockEntity.class, tag -> {
            tag.putBoolean("Active", false);
            tag.putBoolean("Running", false);
            tag.putFloat("Progress", 0);
        });
        scene.effects().indicateSuccess(molderPos);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(molderPos))
            .text("Other melts make other parts: 500 mB of Polyethylene or PVC Melt and a Mould Housing make a Plastic Housing, Polystyrene Melt makes Acrylic Sheets and Pellets, Polyester Melt makes Polyester Cloth. The Compressed Molder works 4 times as fast.");
        scene.idle(160);

        scene.world().showSection(layup, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(layupMotor, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(layupRig, Direction.SOUTH);
        scene.idle(10);
        tank(scene, resinPos, fluid("epoxy_resin", 4000));
        tank(scene, hardenerPos, fluid("epoxy_hardener", 4000));
        scene.overlay().showControls(util.vector().topOf(layupPos), Pointing.DOWN, 40).rightClick().withItem(mat);
        scene.world().modifyBlockEntity(layupPos, KettleBlockEntity.class, be -> {
            be.inputInv.setStackInSlot(0, mat.copy());
            be.inputs[0].setFluid(fluid("epoxy_resin", 250));
            be.inputs[1].setFluid(fluid("epoxy_hardener", 100));
        });
        scene.idle(10);
        scene.world().setKineticSpeed(layupKinetics, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(8, 2, 3));
        clientData(scene, layupPos, KettleBlockEntity.class, tag -> {
            tag.putBoolean("Active", true);
            tag.putBoolean("Running", true);
            tag.putInt("RecipeTime", 300);
            tag.putFloat("Progress", 150);
        });
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(layupPos, Direction.EAST))
            .text("The Fiberglass Layup Table also turns on a shaft in its top face, for 6 su per RPM and at least 16 RPM. A Glass Fibre Mat, 250 mB of Epoxy Resin and 100 mB of Epoxy Hardener make 2 Fiberglass Sheets in 300 ticks.");
        scene.idle(110);
        scene.world().setKineticSpeed(layupKinetics, 0);
        scene.world().modifyBlockEntity(layupPos, KettleBlockEntity.class, be -> {
            be.inputInv.setStackInSlot(0, ItemStack.EMPTY);
            be.inputs[0].setFluid(FluidStack.EMPTY);
            be.inputs[1].setFluid(FluidStack.EMPTY);
            be.outputInv.setStackInSlot(0, item("fiberglass_sheet", 2));
        });
        clientData(scene, layupPos, KettleBlockEntity.class, tag -> {
            tag.putBoolean("Active", false);
            tag.putBoolean("Running", false);
            tag.putFloat("Progress", 0);
        });
        scene.effects().indicateSuccess(layupPos);
        scene.idle(40);
        scene.markAsFinished();
    }

    // ---- Spray Painter ----------------------------------------------------------------------------------------------

    public static void sprayPainter(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids2/spray_painter", "Painting with the Spray Painter");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos painterPos = util.grid().at(3, 3, 3);
        BlockPos paintTankPos = util.grid().at(3, 3, 1);
        Selection wall = util.select().fromTo(4, 1, 1, 4, 5, 5);
        Selection painter = util.select().position(painterPos).add(util.select().fromTo(3, 1, 3, 3, 2, 3));
        Selection paintRig = util.select().fromTo(3, 3, 1, 3, 3, 2).add(util.select().fromTo(3, 1, 1, 3, 2, 1));

        scene.idle(5);
        scene.world().showSection(wall, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(painter, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(paintRig, Direction.SOUTH);
        scene.idle(10);
        tank(scene, paintTankPos, fluid("blue_paint", 4000));
        clientData(scene, painterPos, SprayPainterBlockEntity.class, (tag, registries) -> {
            putTank(tag, registries, "Tank", 4000, fluid("blue_paint", 4000));
            tag.putInt("Area", 0);
        });
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(painterPos, Direction.UP))
            .text("The Spray Painter recolours the blocks in front of it. It needs no stress: pipe in one of the 16 coloured paints or Clear Lacquer. Its 4,000 mB tank takes only those, from every side but the front.");
        scene.idle(160);

        scene.world().setBlock(util.grid().at(4, 3, 3), Blocks.BLUE_WOOL.defaultBlockState(), false);
        scene.effects().indicateSuccess(util.grid().at(4, 3, 3));
        clientData(scene, painterPos, SprayPainterBlockEntity.class, (tag, registries) ->
            putTank(tag, registries, "Tank", 4000, fluid("blue_paint", 3950)));
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(util.grid().at(4, 3, 3), Direction.UP))
            .text("Every 20 ticks it recolours the blocks of the square in front of it that can take the paint, for 50 mB per block that really changes. A block that already has the colour is left alone and costs nothing.");
        scene.idle(160);

        scene.overlay().showControls(util.vector().topOf(painterPos), Pointing.DOWN, 40).rightClick();
        scene.idle(20);
        clientData(scene, painterPos, SprayPainterBlockEntity.class, tag -> tag.putInt("Area", 1));
        scene.overlay().chaseBoundingBoxOutline(PonderPalette.GREEN, "area", new net.minecraft.world.phys.AABB(4, 2, 2, 5, 5, 5), 100);
        scene.idle(10);
        for (int y = 2; y <= 4; y++)
            for (int z = 2; z <= 4; z++)
                scene.world().setBlock(util.grid().at(4, y, z),
                    (y <= 3 ? Blocks.BLUE_WOOL : Blocks.BLUE_CONCRETE).defaultBlockState(), false);
        clientData(scene, painterPos, SprayPainterBlockEntity.class, (tag, registries) ->
            putTank(tag, registries, "Tank", 4000, fluid("blue_paint", 3550)));
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(painterPos, Direction.UP))
            .text("A click with an empty hand cycles its area: 1 by 1, 3 by 3 and 5 by 5. Each family has its own result, so wool and concrete both turn blue.");
        scene.idle(160);

        scene.overlay().showControls(util.vector().topOf(painterPos), Pointing.DOWN, 40).rightClick();
        scene.idle(20);
        clientData(scene, painterPos, SprayPainterBlockEntity.class, tag -> tag.putInt("Area", 2));
        scene.idle(10);
        for (int y = 1; y <= 5; y++)
            for (int z = 1; z <= 5; z++)
                scene.world().setBlock(util.grid().at(4, y, z),
                    (y <= 3 ? Blocks.BLUE_WOOL : Blocks.BLUE_CONCRETE).defaultBlockState(), false);
        clientData(scene, painterPos, SprayPainterBlockEntity.class, (tag, registries) ->
            putTank(tag, registries, "Tank", 4000, fluid("blue_paint", 2750)));
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(painterPos, Direction.UP))
            .text("29 block families take paint: wool, carpet, concrete, terracotta, stained glass, candles, beds, banners, shulker boxes, Painted Steel Plating and the painted decor. Plain glass, terracotta, bricks, smooth stone, planks and plaster are bases. Clear Lacquer turns Terracotta into Glazed Terracotta.");
        scene.idle(180);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(painterPos, Direction.UP))
            .text("A redstone signal pauses it. On a contraption it paints at every new block position, drawing from the contraption's tanks first.");
        scene.idle(150);
        scene.markAsFinished();
    }
}

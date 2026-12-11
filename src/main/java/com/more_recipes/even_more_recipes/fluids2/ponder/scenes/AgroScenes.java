package com.more_recipes.even_more_recipes.fluids2.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.BrewerySceneKit.burnerHeat;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.BrewerySceneKit.clientData;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.BrewerySceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.BrewerySceneKit.item;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.BrewerySceneKit.putTank;
import static com.more_recipes.even_more_recipes.fluids2.ponder.scenes.BrewerySceneKit.tank;

import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.fertigation.FertigationManifoldBlockEntity;
import com.more_recipes.even_more_recipes.fluids2.septic.SepticInletBlockEntity;
import com.more_recipes.even_more_recipes.fluids.turbine.GasTurbineBlock;
import com.more_recipes.even_more_recipes.ore_processing.centrifuge.CentrifugeBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The Fluid Expansion II Agrochemistry and Biorefinery Ponder scenes: Sewage to Biogas and Digestate to a watered field,
 * and Algae to Bio Jet Fuel. Numbers are copied by hand from {@code guide/systems/fluid-expansion-2.md} (X4 and X7 as built)
 * and the recipe JSON: change them together. Structures: {@code tools/ponder/fluids2_agro.py}. Shares
 * {@link BrewerySceneKit}. {@code %} in scene text is {@code %%} in the source.
 */
public final class AgroScenes {

    private AgroScenes() {}

    // ---- Septic Inlet, Sewage Digester, Gas Turbine, Fertigation Manifold ------------------------------------------

    public static void sewageBiogas(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids2/sewage_biogas", "Sewage, Biogas and Fertigation");
        scene.configureBasePlate(0, 0, 14);
        scene.scaleSceneView(.5f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos inletPos = util.grid().at(1, 2, 2);
        BlockPos burnerPos = util.grid().at(4, 1, 2);
        BlockPos digesterPos = util.grid().at(4, 2, 2);
        BlockPos digestatePos = util.grid().at(4, 2, 4);
        BlockPos turbinePos = util.grid().at(7, 2, 2);
        BlockPos conditionerPos = util.grid().at(8, 2, 6);
        BlockPos manifoldPos = util.grid().at(11, 2, 6);
        Selection inlet = util.select().position(1, 1, 2).add(util.select().position(inletPos));
        Selection sewagePipes = util.select().fromTo(2, 2, 2, 3, 2, 2);
        Selection burner = util.select().position(burnerPos);
        Selection digester = util.select().position(digesterPos);
        Selection motor = util.select().position(4, 3, 2);
        Selection kinetics = util.select().position(4, 3, 2).add(digester);
        Selection gasRig = util.select().fromTo(5, 2, 2, 6, 2, 2).add(util.select().position(7, 1, 2));
        Selection turbine = util.select().position(turbinePos);
        Selection turbineKinetics = util.select().fromTo(7, 2, 2, 8, 2, 2);
        Selection digestateRig = util.select().position(4, 2, 3).add(util.select().position(4, 1, 4))
            .add(util.select().position(digestatePos));
        Selection feedRig = util.select().position(8, 1, 6).add(util.select().position(conditionerPos))
            .add(util.select().fromTo(9, 2, 6, 10, 2, 6));
        Selection manifold = util.select().position(manifoldPos);
        Selection farmland = util.select().fromTo(9, 1, 4, 13, 1, 8);
        Selection crops = util.select().fromTo(9, 2, 4, 13, 2, 5).add(util.select().position(12, 2, 6))
            .add(util.select().fromTo(9, 2, 7, 13, 2, 8));

        burnerHeat(scene, burnerPos, HeatLevel.NONE);
        scene.idle(5);
        scene.world().showSection(inlet, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(inletPos), Pointing.DOWN, 40).rightClick()
            .withItem(item("minecraft:rotten_flesh", 4));
        clientData(scene, inletPos, SepticInletBlockEntity.class,
            (tag, registries) -> putTank(tag, registries, "Tank", 4000, fluid("sewage", 1000)));
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(inletPos, Direction.NORTH))
            .text("The Septic Inlet digests waste into Sewage: every Rotten Flesh, Spider Eye, Fermented Spider Eye, Poisonous Potato or Rich Compost that a hopper, funnel or belt puts in, or a click, gives 250 mB. It has a 4,000 mB Sewage tank that pipes can only drain.");
        scene.idle(180);

        scene.world().showSection(sewagePipes, Direction.EAST);
        scene.idle(6);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(digester, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(motor, Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlockEntity(digesterPos, KettleBlockEntity.class, be -> be.inputs[0].setFluid(fluid("sewage", 1000)));
        clientData(scene, inletPos, SepticInletBlockEntity.class,
            (tag, registries) -> putTank(tag, registries, "Tank", 4000, FluidStack.EMPTY));
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("The Sewage Digester is a heated vessel: a Blaze Burner below, a shaft on top at 16 RPM or more (8 su per RPM), and a run takes 1,200 ticks at 64 RPM. Unlike other Kettles it has two output tanks.");
        scene.idle(180);

        burnerHeat(scene, burnerPos, HeatLevel.KINDLED);
        scene.world().setKineticSpeed(kinetics, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(4, 3, 2));
        scene.effects().indicateSuccess(burnerPos);
        clientData(scene, digesterPos, KettleBlockEntity.class, tag -> {
            tag.putBoolean("Active", true);
            tag.putBoolean("Running", true);
            tag.putInt("RecipeTime", 1200);
            tag.putInt("HeatLevel", HeatLevel.KINDLED.ordinal());
            tag.putFloat("Progress", 600);
        });
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(digesterPos))
            .text("1,000 mB of Sewage gives 300 mB of Biogas and 500 mB of Digestate. Manure Slurry is better, 400 mB of each: the farm route pays. 4 Rich Compost and 500 mB of Water give 200 mB of Biogas and 250 mB of Digestate in 900 ticks.");
        scene.idle(190);

        scene.world().modifyBlockEntity(digesterPos, KettleBlockEntity.class, be -> {
            be.inputs[0].setFluid(FluidStack.EMPTY);
            be.output.setFluid(fluid("biogas", 300));
            be.output2.setFluid(fluid("digestate", 500));
        });
        clientData(scene, digesterPos, KettleBlockEntity.class, tag -> {
            tag.putBoolean("Active", false);
            tag.putBoolean("Running", false);
            tag.putFloat("Progress", 0);
        });
        scene.world().setKineticSpeed(kinetics, 0);
        scene.effects().indicateSuccess(digesterPos);
        scene.idle(20);

        scene.world().showSection(gasRig, Direction.WEST);
        scene.idle(6);
        scene.world().showSection(turbine, Direction.WEST);
        scene.idle(6);
        scene.world().showSection(util.select().position(8, 2, 2), Direction.WEST);
        scene.idle(6);
        scene.world().showSection(digestateRig, Direction.SOUTH);
        scene.idle(10);
        scene.world().modifyBlockEntity(digesterPos, KettleBlockEntity.class, be -> {
            be.output.setFluid(FluidStack.EMPTY);
            be.output2.setFluid(FluidStack.EMPTY);
        });
        tank(scene, digestatePos, fluid("digestate", 500));
        scene.world().modifyBlock(turbinePos, state -> state.setValue(GasTurbineBlock.LIT, true), false);
        scene.world().setKineticSpeed(turbineKinetics, 64);
        scene.overlay().showText(180)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(turbinePos))
            .text("Both output tanks drain through every pipe, so a Smart Fluid Pipe with a filter on each line keeps the two apart. The Biogas fuels a Gas Turbine, which burns 1 mB for 5 ticks; the Digestate is kept as a fertilizer base.");
        scene.idle(190);

        scene.world().setKineticSpeed(turbineKinetics, 0);
        scene.world().modifyBlock(turbinePos, state -> state.setValue(GasTurbineBlock.LIT, false), false);
        scene.world().showSection(farmland, Direction.UP);
        scene.idle(8);
        scene.world().showSection(crops, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(feedRig, Direction.EAST);
        scene.idle(6);
        scene.world().showSection(manifold, Direction.DOWN);
        scene.idle(10);
        tank(scene, conditionerPos, fluid("soil_conditioner", 1000));
        clientData(scene, manifoldPos, FertigationManifoldBlockEntity.class,
            (tag, registries) -> putTank(tag, registries, "Tank", 4000, fluid("soil_conditioner", 1000)));
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(manifoldPos, Direction.NORTH))
            .text("Mix 500 mB of Digestate and 500 mB of Lime Water into 1,000 mB of Soil Conditioner, and the Fertigation Manifold, which pipes can only fill, waters a field with it. Once a second it treats up to 25 targets, 5 mB each, within 3 blocks, or within the radius of a wet Irrigation Pump directly below it.");
        scene.idle(100);
        scene.world().modifyBlocks(farmland, state -> state.getBlock() instanceof FarmBlock
            ? state.setValue(FarmBlock.MOISTURE, 7) : state, false);
        scene.effects().indicateSuccess(manifoldPos);
        scene.idle(100);

        tank(scene, conditionerPos, fluid("npk_solution", 1000));
        clientData(scene, manifoldPos, FertigationManifoldBlockEntity.class,
            (tag, registries) -> putTank(tag, registries, "Tank", 4000, fluid("npk_solution", 1000)));
        scene.idle(10);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().blockSurface(manifoldPos, Direction.NORTH))
            .text("Fed NPK Solution instead, it gives every crop on moist farmland a 10%% chance of one bone meal pulse each second, so the whole field ripens. Soil Conditioner only soaks farmland that is below full moisture.");
        scene.idle(30);
        scene.world().modifyBlocks(crops, state -> state.hasProperty(BlockStateProperties.AGE_7)
            ? state.setValue(BlockStateProperties.AGE_7, 4) : state, false);
        scene.idle(60);
        scene.world().modifyBlocks(crops, state -> state.hasProperty(BlockStateProperties.AGE_7)
            ? state.setValue(BlockStateProperties.AGE_7, 7) : state, false);
        scene.effects().indicateSuccess(manifoldPos);
        scene.idle(80);
        scene.markAsFinished();
    }

    // ---- Algae Bioreactor, Centrifuge, Hydrotreater ----------------------------------------------------------------

    public static void algaeBioreactor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids2/algae_bioreactor", "Algae to Bio Jet Fuel");
        scene.configureBasePlate(0, 0, 13);
        scene.scaleSceneView(.55f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos reactorPos = util.grid().at(2, 1, 3);
        BlockPos lightPos = util.grid().at(2, 2, 3);
        BlockPos waterPos = util.grid().at(2, 1, 1);
        BlockPos gasPos = util.grid().at(2, 1, 5);
        BlockPos npkPos = util.grid().at(0, 1, 3);
        BlockPos centrifugePos = util.grid().at(5, 1, 3);
        BlockPos burnerPos = util.grid().at(8, 1, 3);
        BlockPos hydrogenPos = util.grid().at(8, 2, 1);
        BlockPos jetPos = util.grid().at(11, 2, 3);
        Selection reactor = util.select().position(reactorPos);
        Selection light = util.select().position(lightPos);
        Selection feeds = util.select().fromTo(2, 1, 1, 2, 1, 2).add(util.select().fromTo(2, 1, 4, 2, 1, 5))
            .add(util.select().fromTo(0, 1, 3, 1, 1, 3));
        Selection slurryPipes = util.select().fromTo(3, 1, 3, 4, 1, 3);
        Selection centrifuge = util.select().position(centrifugePos);
        Selection centrifugeMotor = util.select().position(5, 2, 3);
        Selection centrifugeKinetics = util.select().position(5, 2, 3).add(centrifuge);
        Selection oilPipes = util.select().fromTo(6, 1, 3, 6, 2, 3).add(util.select().position(7, 2, 3));
        Selection burner = util.select().position(burnerPos);
        Selection treater = util.select().position(8, 2, 3);
        Selection treaterMotor = util.select().position(8, 3, 3);
        Selection hydrogenRig = util.select().position(8, 1, 1).add(util.select().fromTo(8, 2, 1, 8, 2, 2));
        Selection jetRig = util.select().fromTo(9, 2, 3, 10, 2, 3).add(util.select().position(11, 1, 3))
            .add(util.select().position(jetPos));

        scene.idle(5);
        scene.world().showSection(reactor, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(feeds, Direction.SOUTH);
        scene.idle(10);
        tank(scene, waterPos, fluid("minecraft:water", 4000));
        tank(scene, gasPos, fluid("carbon_dioxide", 4000));
        tank(scene, npkPos, fluid("npk_solution", 4000));
        scene.world().modifyBlockEntity(reactorPos, KettleBlockEntity.class, be -> {
            be.inputs[0].setFluid(fluid("minecraft:water", 250));
            be.inputs[1].setFluid(fluid("carbon_dioxide", 100));
            be.inputs[2].setFluid(fluid("npk_solution", 10));
        });
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(reactorPos, Direction.NORTH))
            .text("The Algae Bioreactor needs no shaft and no heat, only light: open sky by day, or a neighbouring block with light level 12 or more (a lit Discharge Lamp, Glowstone, a Sea Lantern or a Shroomlight). Without it the run waits.");
        scene.idle(180);

        scene.world().showSection(light, Direction.DOWN);
        scene.idle(10);
        scene.effects().indicateSuccess(lightPos);
        clientData(scene, reactorPos, KettleBlockEntity.class, tag -> {
            tag.putBoolean("Active", true);
            tag.putBoolean("Running", true);
            tag.putInt("RecipeTime", 1200);
            tag.putFloat("Progress", 600);
        });
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(waterPos, Direction.NORTH))
            .text("A run takes 1,200 ticks: 250 mB of Water and 100 mB of Carbon Dioxide grow 100 mB of Algae Slurry, and 10 mB of NPK Solution doubles that to 200 mB. A Reverse Osmosis Unit can supply the Water: 1,000 mB of Seawater gives 600 mB of Water and 400 mB of Brine in 400 ticks (16 su per RPM; a Membrane lasts for 8,000 mB of Seawater).");
        scene.idle(200);

        scene.world().modifyBlockEntity(reactorPos, KettleBlockEntity.class, be -> {
            be.inputs[0].setFluid(FluidStack.EMPTY);
            be.inputs[1].setFluid(FluidStack.EMPTY);
            be.inputs[2].setFluid(FluidStack.EMPTY);
            be.output.setFluid(fluid("algae_slurry", 200));
        });
        clientData(scene, reactorPos, KettleBlockEntity.class, tag -> {
            tag.putBoolean("Active", false);
            tag.putBoolean("Running", false);
            tag.putFloat("Progress", 0);
        });
        scene.world().showSection(slurryPipes, Direction.WEST);
        scene.idle(6);
        scene.world().showSection(centrifuge, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(centrifugeMotor, Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlockEntity(reactorPos, KettleBlockEntity.class, be -> be.output.setFluid(FluidStack.EMPTY));
        scene.world().modifyBlockEntity(centrifugePos, CentrifugeBlockEntity.class,
            be -> be.input.setFluid(fluid("algae_slurry", 1000)));
        scene.world().setKineticSpeed(centrifugeKinetics, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(5, 2, 3));
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(centrifugePos, Direction.NORTH))
            .text("A Centrifuge, at 64 RPM or more, presses the oil out: 1,000 mB of Algae Slurry gives 250 mB of Algae Oil and 700 mB of Water in 200 ticks. A Smart Fluid Pipe keeps the oil on its way.");
        scene.idle(180);

        scene.world().setKineticSpeed(centrifugeKinetics, 0);
        scene.world().modifyBlockEntity(centrifugePos, CentrifugeBlockEntity.class, be -> {
            be.input.setFluid(FluidStack.EMPTY);
            be.outputA.setFluid(fluid("algae_oil", 250));
            be.outputB.setFluid(fluid("minecraft:water", 700));
        });
        scene.idle(20);
        scene.world().showSection(oilPipes, Direction.EAST);
        scene.idle(6);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(treater, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(treaterMotor, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(hydrogenRig, Direction.SOUTH);
        scene.idle(10);
        tank(scene, hydrogenPos, fluid("crude_hydrogen", 4000));
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("The Hydrotreater needs Superheated heat below it (an Extreme Blaze Burner), a shaft on top (16 su per RPM) and a Zeolite Catalyst in its slot. 500 mB of Algae Oil and 500 mB of Crude Hydrogen make 500 mB of Bio Jet Fuel in 200 ticks.");
        scene.idle(200);

        scene.world().showSection(jetRig, Direction.WEST);
        scene.idle(10);
        scene.world().setKineticSpeed(treaterMotor.add(treater), 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(8, 3, 3));
        scene.idle(40);
        scene.world().setKineticSpeed(treaterMotor.add(treater), 0);
        tank(scene, jetPos, fluid("bio_jet_fuel", 500));
        scene.effects().indicateSuccess(jetPos);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(jetPos))
            .text("Bio Jet Fuel burns for 14 ticks per mB in a Gas Turbine and 38 in a Combustion Engine. Butanol, fermented from Glucose Solution, burns too, and a Hydrolyzer makes the Glucose: 4 Potatoes, 100 mB of Enzyme Solution and 250 mB of Water give 500 mB.");
        scene.idle(210);
        scene.markAsFinished();
    }
}

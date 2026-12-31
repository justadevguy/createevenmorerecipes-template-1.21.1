package com.more_recipes.even_more_recipes.gemworks.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.item;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.tank;
import static com.more_recipes.even_more_recipes.gemworks.ponder.scenes.GemworksSceneKit.clearItems;
import static com.more_recipes.even_more_recipes.gemworks.ponder.scenes.GemworksSceneKit.input;
import static com.more_recipes.even_more_recipes.gemworks.ponder.scenes.GemworksSceneKit.inputFluid;
import static com.more_recipes.even_more_recipes.gemworks.ponder.scenes.GemworksSceneKit.machineState;
import static com.more_recipes.even_more_recipes.gemworks.ponder.scenes.GemworksSceneKit.output;
import static com.more_recipes.even_more_recipes.gemworks.ponder.scenes.GemworksSceneKit.running;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * The Gemworks Ponder scenes. Numbers are copied by hand from {@code guide/systems/gemworks.md} and
 * {@code tools/gemworks/gemworks_table.py}: change them together. Structures: {@code tools/ponder/gemworks.py} (a Gemworks machine is
 * turned from the top by a motor, and heated from below by a burner). {@code %} in scene text is {@code %%} in the source.
 */
public final class GemworksScenes {

    private GemworksScenes() {}

    // ---- Graphite, HPHT Press, Industrial Diamond Grit ---------------------------------------------------------------

    public static void hphtLine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("gemworks/hpht_line", "Graphite and the HPHT Press");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos pressPos = util.grid().at(2, 2, 3);
        Selection graphite = util.select().position(5, 1, 3);
        Selection rig = util.select().fromTo(2, 1, 3, 2, 3, 3);

        scene.idle(5);
        scene.world().showSection(graphite, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(5, 1, 3)))
            .text("Graphite is cooked in a superheated Basin from 3 Coke, 2 Petroleum Coke or 3 Carbon Black, or in a superheated Mixer from 500 mB Liquid Methane: each gives 1 Graphite. 9 Graphite make a Block of Graphite and back.");
        scene.idle(200);

        scene.world().showSection(rig, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(rig, 32);
        scene.effects().rotationSpeedIndicator(pressPos);
        input(scene, pressPos, 0, item("graphite", 2));
        input(scene, pressPos, 1, item("minecraft:iron_nugget", 1));
        running(scene, pressPos, 600, 300);
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("The HPHT Press is turned from the top, needs at least 32 RPM at 10 su per RPM, and a heated burner below it, like a Crystal Growth Chamber. 2 Graphite and an Iron Nugget press into 2 Industrial Diamond Grit in 600 ticks at 16 RPM.");
        scene.idle(220);
        clearItems(scene, pressPos);
        output(scene, pressPos, 0, item("industrial_diamond_grit", 3));
        machineState(scene, pressPos, State.IDLE);
        scene.effects().indicateSuccess(pressPos);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(pressPos))
            .text("An Invar Nugget as the solvent gives 3 Grit from the same 2 Graphite. Grit is an abrasive, not a gem: it makes Diamond Sandpaper (Sand Paper, Paper and 3 Grit, 64 uses), the Diamond Seed Plate and the Lapidary Bench's cuts, and never turns back into graphite.");
        scene.idle(210);
        scene.markAsFinished();
    }

    // ---- CVD Feed Gas, Seed Plate, CVD Reactor ----------------------------------------------------------------------

    public static void cvdReactor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("gemworks/cvd_reactor", "Growing a Lab Diamond");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();

        BlockPos reactorPos = util.grid().at(2, 2, 3);
        BlockPos tankPos = util.grid().at(4, 2, 3);
        Selection gasRig = util.select().fromTo(4, 1, 3, 6, 5, 3);
        Selection mixerKinetics = util.select().fromTo(6, 4, 3, 6, 5, 3);
        Selection reactor = util.select().fromTo(2, 1, 3, 3, 3, 3);
        Selection reactorKinetics = util.select().fromTo(2, 1, 3, 2, 3, 3);

        scene.idle(5);
        scene.world().showSection(gasRig, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(mixerKinetics, 32);
        tank(scene, tankPos, fluid("cvd_feed_gas", 1000));
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(6, 2, 3)))
            .text("CVD Feed Gas is mixed from 100 mB Liquid Methane and 900 mB Liquid Hydrogen into 1,000 mB. Pipe it to the CVD Reactor: the reactor's 2,000 mB tank only fills, nothing can be drained back out.");
        scene.idle(200);

        scene.world().showSection(reactor, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(reactorKinetics, 16);
        scene.effects().rotationSpeedIndicator(reactorPos);
        inputFluid(scene, reactorPos, fluid("cvd_feed_gas", 1000));
        input(scene, reactorPos, 0, item("diamond_seed_plate", 1));
        running(scene, reactorPos, 1200, 600);
        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(reactorPos))
            .text("The CVD Reactor needs 16 RPM from the top at 6 su per RPM and a Superheated burner below. A Diamond Seed Plate (4 Grit round a Silicon Wafer) and 250 mB feed gas grow in 1,200 ticks at 16 RPM.");
        scene.idle(230);
        clearItems(scene, reactorPos);
        inputFluid(scene, reactorPos, fluid("cvd_feed_gas", 750));
        output(scene, reactorPos, 0, item("lab_rough_diamond", 1));
        machineState(scene, reactorPos, State.IDLE);
        scene.effects().indicateSuccess(reactorPos);
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(reactorPos))
            .text("Each run gives a Lab Rough Diamond, and 6%% of runs add a Flawless one too. Polishing with Sand Paper turns a rough into 1 Diamond and a flawless one into 2: polish them, then take them to the Lapidary Bench.");
        scene.idle(220);
        scene.markAsFinished();
    }

    // ---- Alumina, dopants, Verneuil Furnace --------------------------------------------------------------------------

    public static void verneuilFurnace(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("gemworks/verneuil_furnace", "Lab Rubies and Sapphires");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.6f);
        scene.showBasePlate();

        BlockPos furnacePos = util.grid().at(2, 2, 3);
        Selection rig = util.select().fromTo(2, 1, 3, 2, 3, 3);

        scene.idle(5);
        scene.overlay().showText(200)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().centerOf(furnacePos))
            .text("Alumina comes from Clay: a Millstone makes Kaolin, 3 Kaolin with 250 mB Hydrochloric Acid and 250 mB Lye in a heated Mixer give 2 Aluminium Hydroxide, and a Blast Furnace calcines each into Alumina. Alumina is never smelted into a metal.");
        scene.idle(210);

        scene.world().showSection(rig, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(rig, 16);
        scene.effects().rotationSpeedIndicator(furnacePos);
        input(scene, furnacePos, 0, item("alumina", 3));
        input(scene, furnacePos, 1, item("ruby_dopant", 1));
        running(scene, furnacePos, 1500, 750);
        scene.overlay().showText(230)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(furnacePos))
            .text("The Verneuil Furnace needs 16 RPM from the top at 8 su per RPM and Ultra heat from an Extreme Blaze Burner or an Oxy-Hydrogen Burner directly below. 3 Alumina and a dopant melt and grow in 1,500 ticks at 16 RPM.");
        scene.idle(240);
        clearItems(scene, furnacePos);
        output(scene, furnacePos, 0, item("lab_rough_ruby", 1));
        machineState(scene, furnacePos, State.IDLE);
        scene.effects().indicateSuccess(furnacePos);
        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(furnacePos))
            .text("A Ruby Dopant (2 Redstone, Red Dye and Nether Wart make 2) gives a Lab Rough Ruby, a Sapphire Dopant (2 Lapis, Blue Dye and Nether Quartz make 2) a Lab Rough Sapphire, with 8%% of runs adding a Flawless one. Polishing gives 1 gem, or 2 from a flawless one.");
        scene.idle(230);
        scene.overlay().showText(190)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(furnacePos))
            .text("Topaz, Peridot and Opal are grown in the Autoclave instead, from Alumina, Sand and Prismarine with their own heat levels.");
        scene.idle(200);
        scene.markAsFinished();
    }

    // ---- Lapidary Bench, cuts, lamps, glass, lens kits ---------------------------------------------------------------

    public static void lapidaryBench(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("gemworks/lapidary_bench", "Cutting Gems");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.55f);
        scene.showBasePlate();

        BlockPos benchPos = util.grid().at(2, 1, 3);
        Selection rig = util.select().fromTo(2, 1, 3, 2, 2, 3);
        Selection lamp = util.select().position(6, 1, 3);
        Selection glass = util.select().position(8, 1, 3);

        scene.idle(5);
        scene.world().showSection(rig, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(rig, 16);
        scene.effects().rotationSpeedIndicator(benchPos);
        input(scene, benchPos, 0, item("minecraft:diamond", 1));
        input(scene, benchPos, 1, item("industrial_diamond_grit", 1));
        running(scene, benchPos, 200, 100);
        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(benchPos))
            .text("The Lapidary Bench needs no heat: 16 RPM from the top at 6 su per RPM. A polished gem and 1 Industrial Diamond Grit are cut into a Cabochon in 200 ticks at 16 RPM.");
        scene.idle(230);
        clearItems(scene, benchPos);
        output(scene, benchPos, 0, item("diamond_cabochon", 1));
        machineState(scene, benchPos, State.IDLE);
        scene.effects().indicateSuccess(benchPos);
        scene.overlay().showText(220)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(benchPos))
            .text("The gem and 2 Grit give a Brilliant in 400 ticks, and a Brilliant with 3 Grit a Flawless Brilliant in 600. It is always 1 to 1, and the Grit is used up. Diamond, Emerald, Amethyst, Quartz and the five lab gems can be cut.");
        scene.idle(230);

        scene.world().showSection(lamp, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(6, 1, 3)))
            .text("1 Brilliant and 1 Glowstone make 2 Gem Lamps, which give light 13 and need no power.");
        scene.idle(180);
        scene.world().showSection(glass, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(170)
            .placeNearTarget()
            .pointAt(util.vector().topOf(util.grid().at(8, 1, 3)))
            .text("8 Glass around a Cabochon make 8 Gem Glass, tinted to the gem.");
        scene.idle(180);
        scene.overlay().showText(240)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(benchPos))
            .text("A Flawless Brilliant also becomes a Gem Lens in the Optics Bench, and a lens makes a Lens Kit for a machine: Ruby x1.6 speed for x1.30 stress, Sapphire x1.2 for x0.80, Topaz x1.4 for x1.0, Diamond x1.8 for x0.85.");
        scene.idle(250);
        scene.markAsFinished();
    }

    // ---- Compressed and Supercompressed twins ------------------------------------------------------------------------

    public static void tierTwins(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("gemworks/tier_twins", "Compressed Lab Machines");
        scene.configureBasePlate(0, 0, 25);
        scene.scaleSceneView(.4f);
        scene.showBasePlate();

        BlockPos plainPos = util.grid().at(2, 1, 3);
        BlockPos compressedPos = util.grid().at(6, 1, 3);
        BlockPos superPos = util.grid().at(10, 1, 3);
        BlockPos hphtPos = util.grid().at(14, 2, 3);
        BlockPos cvdPos = util.grid().at(18, 2, 3);
        BlockPos verneuilPos = util.grid().at(22, 2, 3);
        Selection plain = util.select().fromTo(2, 1, 3, 2, 2, 3);
        Selection compressed = util.select().fromTo(6, 1, 3, 6, 2, 3);
        Selection superior = util.select().fromTo(10, 1, 3, 10, 2, 3);
        Selection hpht = util.select().fromTo(14, 1, 3, 14, 3, 3);
        Selection cvd = util.select().fromTo(18, 1, 3, 18, 3, 3);
        Selection verneuil = util.select().fromTo(22, 1, 3, 22, 3, 3);

        scene.idle(5);
        scene.world().showSection(plain, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(plain, 16);
        scene.effects().rotationSpeedIndicator(plainPos);
        input(scene, plainPos, 0, item("minecraft:diamond", 1));
        input(scene, plainPos, 1, item("industrial_diamond_grit", 1));
        running(scene, plainPos, 200, 100);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(plainPos))
            .text("The HPHT Press, CVD Reactor, Verneuil Furnace and Lapidary Bench each have a Compressed and a Supercompressed twin. Here a Lapidary Bench stands beside its two twins.");
        scene.idle(160);

        scene.world().showSection(compressed, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(compressed, 16);
        scene.effects().rotationSpeedIndicator(compressedPos);
        input(scene, compressedPos, 0, item("minecraft:diamond", 16));
        input(scene, compressedPos, 1, item("industrial_diamond_grit", 16));
        running(scene, compressedPos, 100, 50);
        scene.overlay().showText(230)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(compressedPos))
            .text("A Compressed twin runs the same recipes at twice the speed, up to 16 runs a cycle, with twice the output slots, for 8 times the stress. It is the plain machine with a Thermal Mechanism, 4 Bronze Sheet Blocks, 2 Bronze Gears and 2 Bronze Rivets.");
        scene.idle(240);

        scene.world().showSection(superior, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(superior, 16);
        scene.effects().rotationSpeedIndicator(superPos);
        input(scene, superPos, 0, item("minecraft:diamond", 32));
        input(scene, superPos, 1, item("industrial_diamond_grit", 32));
        running(scene, superPos, 100, 50);
        scene.overlay().showText(210)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(superPos))
            .text("The Supercompressed twin adds 1.5 times the speed again, twice the slots and runs and 4 times the tanks, for 4 times the stress of the Compressed one. It is the Compressed machine made with Titanium Sheet Blocks.");
        scene.idle(220);

        scene.world().showSection(hpht, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(cvd, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(verneuil, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(hpht, 32);
        scene.world().setKineticSpeed(cvd, 16);
        scene.world().setKineticSpeed(verneuil, 16);
        scene.effects().rotationSpeedIndicator(hphtPos);
        scene.effects().rotationSpeedIndicator(cvdPos);
        scene.effects().rotationSpeedIndicator(verneuilPos);
        input(scene, hphtPos, 0, item("graphite", 32));
        input(scene, hphtPos, 1, item("minecraft:iron_nugget", 16));
        running(scene, hphtPos, 600, 300);
        input(scene, verneuilPos, 0, item("alumina", 48));
        input(scene, verneuilPos, 1, item("ruby_dopant", 16));
        running(scene, verneuilPos, 1500, 750);
        scene.overlay().showText(240)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(cvdPos))
            .text("The twins of the HPHT Press, CVD Reactor and Verneuil Furnace keep the heater below: the same Heated, Superheated and Ultra burner as the plain machine, and the same recipes, filters and minimum speed.");
        scene.idle(250);
        scene.markAsFinished();
    }
}

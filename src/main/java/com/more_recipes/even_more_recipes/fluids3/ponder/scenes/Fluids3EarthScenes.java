package com.more_recipes.even_more_recipes.fluids3.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.addTank;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.block;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.clientData;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.item;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.particles;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.plate;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.putTank;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.tank;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids.crude.SeismicSurveyorBlock;
import com.more_recipes.even_more_recipes.fluids3.earth.EarthWellBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.earth.water.AtmosphericWaterGeneratorBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.earth.water.RainCatcherBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.earth.water.SpaBathBlock;
import com.more_recipes.even_more_recipes.fluids3.earth.water.SpaBathBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.ponder.Fluids3PonderTags;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/**
 * Earth Fluids scenes: the Aquifer and Geothermal Wells, the water collectors (Rain Catcher, Rain Barrel, Atmospheric Water
 * Generator) and the Spa Bath. Structures: {@code tools/ponder/fluids3.py} ({@code ponder/fluids3/<name>.nbt}). Numbers come
 * from {@code EarthWellBlockEntity}, {@code RainCatcherBlockEntity}, {@code AtmosphericWaterGeneratorBlockEntity},
 * {@code SpaBathBlockEntity} and the guide ("Wells", "Chat 1 as built", "Chat 4 as built"). Ponder has no chunks, weather or
 * server ticks: deposits, rain and every fill are set by hand.
 */
public final class Fluids3EarthScenes {

    private Fluids3EarthScenes() {}

    private static final ResourceLocation FLUIDS3 = Fluids3PonderTags.FLUIDS3;

    /** Called from {@code Fluids3PonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("aquifer_well"), id("geothermal_well"), id("compressed_aquifer_well"),
                id("compressed_geothermal_well"), id("seismic_surveyor"))
            .addStoryBoard("fluids3/earth_wells", Fluids3EarthScenes::earthWells, FLUIDS3);
        helper.forComponents(id("rain_catcher"), id("rain_barrel"), id("atmospheric_water_generator"),
                id("compressed_atmospheric_water_generator"))
            .addStoryBoard("fluids3/water_collectors", Fluids3EarthScenes::waterCollectors, FLUIDS3);
        helper.forComponents(id("spa_bath"))
            .addStoryBoard("fluids3/spa_bath", Fluids3EarthScenes::spaBath, FLUIDS3);
    }

    // ---- Aquifer and Geothermal Wells ---------------------------------------------------------------------------

    public static void earthWells(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids3/earth_wells", "Aquifer and Geothermal Wells");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos surveyorPos = util.grid().at(1, 1, 1);
        BlockPos aquiferPos = util.grid().at(2, 1, 3);
        BlockPos secondPos = util.grid().at(1, 1, 3);
        BlockPos geoPos = util.grid().at(2, 1, 6);
        BlockPos aquiferTank = util.grid().at(7, 1, 3);
        BlockPos geoTank = util.grid().at(7, 1, 6);
        Selection surveyor = util.select().position(surveyorPos);
        Selection aquiferRig = util.select().fromTo(2, 1, 3, 7, 1, 4);
        Selection aquiferKinetics = util.select().fromTo(3, 1, 3, 3, 1, 4);
        Selection secondWell = util.select().position(secondPos);
        Selection geoRig = util.select().fromTo(2, 1, 6, 7, 1, 7);
        Selection geoKinetics = util.select().fromTo(3, 1, 6, 3, 1, 7);

        scene.idle(5);
        scene.world().showSection(surveyor, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(surveyorPos))
            .text("Under many chunks lies an aquifer (one chunk in four, one in two in forests, plains and swamps) or a geothermal field (one in fourteen, one in four in badlands and mountains). A Seismic Surveyor maps both after its oil report: a letter for the aquifer's water and a mark for the field.");
        scene.idle(160);
        scene.overlay().showControls(util.vector().topOf(surveyorPos), Pointing.DOWN, 40).rightClick().withItem(item("seismic_charge", 1));
        scene.idle(15);
        scene.world().modifyBlock(surveyorPos, state -> state.setValue(SeismicSurveyorBlock.POWERED, true), false);
        particles(scene, util.vector().topOf(surveyorPos), ParticleTypes.POOF, new Vec3(0, 0.03, 0), .9f, 50);
        scene.idle(50);
        scene.world().modifyBlock(surveyorPos, state -> state.setValue(SeismicSurveyorBlock.POWERED, false), false);
        scene.effects().indicateSuccess(surveyorPos);
        scene.idle(15);

        scene.world().showSection(aquiferRig, Direction.DOWN);
        scene.idle(10);
        clientData(scene, aquiferPos, EarthWellBlockEntity.class, (tag, reg) -> tag.putInt("Status", EarthWellBlockEntity.Status.PUMPING.ordinal()));
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(aquiferPos))
            .text("Over an aquifer, an Aquifer Well pumps 200 mB a second, times the aquifer's richness (0.5 to 1.5), into its own 8,000 mB tank. It needs no power. The tank is drain-only: a pump on a pipe empties it, and nothing can fill it.");
        scene.world().setKineticSpeed(aquiferKinetics, 64);
        for (int i = 0; i < 10; i++) {
            int amount = Math.min(8000, 900 * (i + 1));
            clientData(scene, aquiferPos, EarthWellBlockEntity.class,
                (tag, reg) -> putTank(tag, reg, "Tank", EarthWellBlockEntity.CAPACITY, fluid("hard_water", amount)));
            addTank(scene, aquiferTank, fluid("hard_water", 300));
            scene.idle(16);
        }
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(aquiferPos))
            .text("The water is whatever the aquifer holds: Artesian, Hard, Warm, Sulfur or Carbonic Water, or Deep Brine. An aquifer holds 100 to 400 buckets and recharges 2 mB a second, so a drained one gives only what has come back.");
        scene.idle(160);

        scene.world().showSection(secondWell, Direction.EAST);
        scene.idle(10);
        clientData(scene, secondPos, EarthWellBlockEntity.class, (tag, reg) -> tag.putInt("Status", EarthWellBlockEntity.Status.OTHER_WELL.ordinal()));
        scene.overlay().showOutline(PonderPalette.RED, "second", secondWell, 120);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(secondPos))
            .text("Only one Aquifer Well works in each chunk. A second one reports that another well is pumping, and stays idle.");
        scene.idle(140);
        scene.world().hideSection(secondWell, Direction.WEST);
        scene.idle(15);

        scene.world().showSection(geoRig, Direction.DOWN);
        scene.idle(10);
        clientData(scene, geoPos, EarthWellBlockEntity.class, (tag, reg) -> tag.putInt("Status", EarthWellBlockEntity.Status.TOO_SHALLOW.ordinal()));
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(geoPos))
            .text("A Geothermal Well taps a geothermal field, but only at Y 0 or below. Higher up it reports that it is too shallow. Dig down to the deep, or into a cave.");
        scene.idle(160);

        clientData(scene, geoPos, EarthWellBlockEntity.class, (tag, reg) -> tag.putInt("Status", EarthWellBlockEntity.Status.PUMPING.ordinal()));
        scene.world().setKineticSpeed(geoKinetics, 64);
        for (int i = 0; i < 8; i++) {
            int amount = Math.min(8000, 1000 * (i + 1));
            clientData(scene, geoPos, EarthWellBlockEntity.class,
                (tag, reg) -> putTank(tag, reg, "Tank", EarthWellBlockEntity.CAPACITY, fluid("geothermal_brine", amount)));
            addTank(scene, geoTank, fluid("geothermal_brine", 400));
            scene.idle(14);
        }
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(geoPos))
            .text("Deep enough, it pumps 120 mB a second, times the field's richness, of Geothermal Brine, Geothermal Steam or Fumarole Gas, as the field has it. A field never runs dry. The brine is fuel for a Heat Exchanger or a Binary-Cycle Turbine.");
        scene.idle(160);

        scene.world().setBlock(aquiferPos, block("compressed_aquifer_well"), true);
        scene.world().setBlock(geoPos, block("compressed_geothermal_well"), true);
        scene.idle(10);
        clientData(scene, aquiferPos, EarthWellBlockEntity.class,
            (tag, reg) -> putTank(tag, reg, "Tank", 64000, fluid("hard_water", 40000)));
        clientData(scene, geoPos, EarthWellBlockEntity.class,
            (tag, reg) -> putTank(tag, reg, "Tank", 64000, fluid("geothermal_brine", 30000)));
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(aquiferPos))
            .text("The Compressed wells pump 8 times as fast into a 64,000 mB tank, and share the same claim: still one active well of each kind per chunk.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Rain Catcher, Rain Barrel, Atmospheric Water Generator -------------------------------------------------

    public static void waterCollectors(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids3/water_collectors", "Rain Catchers and Atmospheric Water");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos catcherPos = util.grid().at(1, 1, 1);
        BlockPos rainTank = util.grid().at(5, 1, 1);
        BlockPos awgPos = util.grid().at(3, 1, 6);
        BlockPos platePos = util.grid().at(3, 1, 5);
        BlockPos coolantTank = util.grid().at(3, 1, 3);
        BlockPos outTank = util.grid().at(3, 1, 8);
        Selection catcher = util.select().position(catcherPos);
        Selection rainRig = util.select().fromTo(2, 1, 1, 5, 1, 2);
        Selection rainKinetics = util.select().fromTo(2, 1, 1, 2, 1, 2);
        Selection awgRig = util.select().fromTo(1, 1, 6, 3, 1, 6);
        Selection awgKinetics = util.select().fromTo(1, 1, 6, 3, 1, 6);
        Selection outRig = util.select().fromTo(3, 1, 7, 3, 1, 8);
        Selection plateRig = util.select().fromTo(3, 1, 3, 3, 1, 5);
        Vec3 sky = util.vector().topOf(catcherPos).add(0, 2.5, 0);

        scene.idle(5);
        scene.world().showSection(catcher, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(rainRig, Direction.DOWN);
        scene.idle(10);
        clientData(scene, catcherPos, RainCatcherBlockEntity.class,
            (tag, reg) -> tag.putInt("Status", RainCatcherBlockEntity.Status.RAINING.ordinal()));
        particles(scene, sky, ParticleTypes.RAIN, new Vec3(0, -0.15, 0), 1.5f, 120);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(catcherPos))
            .text("A Rain Catcher with open sky above it collects Rain Water: 20 mB every second of rain, 40 in a thunderstorm, into a 4,000 mB drain-only tank. Under a roof or in dry weather it sits still. A pump on a pipe takes the water out.");
        scene.world().setKineticSpeed(rainKinetics, 64);
        for (int i = 0; i < 8; i++) {
            int amount = Math.min(4000, 500 * (i + 1));
            clientData(scene, catcherPos, RainCatcherBlockEntity.class,
                (tag, reg) -> putTank(tag, reg, "Tank", RainCatcherBlockEntity.CAPACITY, fluid("rain_water", amount)));
            addTank(scene, rainTank, fluid("rain_water", 300));
            scene.idle(18);
        }
        scene.idle(10);

        scene.world().setBlock(catcherPos, block("rain_barrel"), true);
        scene.idle(10);
        clientData(scene, catcherPos, RainCatcherBlockEntity.class, (tag, reg) -> {
            tag.putInt("Status", RainCatcherBlockEntity.Status.STORM.ordinal());
            putTank(tag, reg, "Tank", 32000, fluid("rain_water", 20000));
        });
        particles(scene, sky, ParticleTypes.RAIN, new Vec3(0, -0.2, 0), 3f, 100);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(catcherPos))
            .text("The Rain Barrel is the Compressed Rain Catcher: a 32,000 mB tank and 8 times the catch, 160 mB a second in rain and 320 in a storm.");
        scene.idle(150);

        scene.world().showSection(awgRig, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(outRig, Direction.NORTH);
        scene.idle(10);
        scene.world().setKineticSpeed(awgKinetics, 8);
        scene.effects().rotationSpeedIndicator(util.grid().at(2, 1, 6));
        clientData(scene, awgPos, AtmosphericWaterGeneratorBlockEntity.class,
            (tag, reg) -> tag.putInt("Status", AtmosphericWaterGeneratorBlockEntity.Status.SLOW.ordinal()));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(awgPos))
            .text("The Atmospheric Water Generator turns on a shaft through either end, and needs at least 16 RPM (8 su per RPM). Below that it does nothing.");
        scene.idle(140);

        scene.world().setKineticSpeed(awgKinetics, 32);
        scene.effects().rotationSpeedIndicator(util.grid().at(2, 1, 6));
        clientData(scene, awgPos, AtmosphericWaterGeneratorBlockEntity.class, (tag, reg) -> {
            tag.putInt("Status", AtmosphericWaterGeneratorBlockEntity.Status.WORKING.ordinal());
            tag.putFloat("Humidity", 1f);
            tag.putFloat("Rate", 10f);
        });
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(awgPos))
            .text("Each second it makes 10 mB times RPM over 32, times the humidity, of Atmospheric Water into a 4,000 mB drain-only tank. Humidity is the biome's rainfall (at least 0.25), and 1.5 times that while it rains.");
        for (int i = 0; i < 6; i++) {
            int amount = 250 * (i + 1);
            clientData(scene, awgPos, AtmosphericWaterGeneratorBlockEntity.class,
                (tag, reg) -> putTank(tag, reg, "Tank", AtmosphericWaterGeneratorBlockEntity.CAPACITY, fluid("atmospheric_water", amount)));
            addTank(scene, outTank, fluid("atmospheric_water", 200));
            scene.idle(25);
        }
        scene.idle(10);

        scene.world().showSection(plateRig, Direction.SOUTH);
        scene.idle(10);
        tank(scene, coolantTank, fluid("chilled_water", 4000));
        plate(scene, platePos, ColdLevel.CHILLED, fluid("chilled_water", 1000));
        clientData(scene, awgPos, AtmosphericWaterGeneratorBlockEntity.class, (tag, reg) -> {
            tag.putInt("Cold", ColdLevel.CHILLED.ordinal());
            tag.putFloat("Rate", 15f);
        });
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(platePos, Direction.WEST))
            .text("A Cold Plate beside it raises the yield: 1.5 times at Chilled, 2.5 at Frozen, 3 at Cryogenic. The generator asks the plate for Chilled coolant while it runs with room in its tank.");
        scene.idle(160);

        scene.world().setBlock(awgPos, block("compressed_atmospheric_water_generator").setValue(
            net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, Direction.EAST), true);
        scene.world().setKineticSpeed(awgKinetics, 32);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(awgPos))
            .text("The Compressed Atmospheric Water Generator has 8 times the tank, the yield and the stress.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Spa Bath -----------------------------------------------------------------------------------------------

    public static void spaBath(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids3/spa_bath", "Soaking in the Spa Bath");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.showBasePlate();

        BlockPos bathPos = util.grid().at(3, 1, 3);
        BlockPos sourceTank = util.grid().at(1, 1, 3);
        Selection bath = util.select().position(bathPos);
        Selection feed = util.select().fromTo(1, 1, 3, 2, 1, 3);

        scene.idle(5);
        scene.world().showSection(bath, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bathPos))
            .text("The Spa Bath is a low tub for soaking. It holds 1,000 mB of Hot Spring Water, Warm Water or Thermal Mud, and nothing drains it.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(bathPos), Pointing.DOWN, 40).rightClick().withItem(item("hot_spring_water_bucket", 1));
        scene.idle(15);
        scene.world().modifyBlock(bathPos, state -> state.setValue(SpaBathBlock.FILL, 1), false);
        scene.world().modifyBlockEntity(bathPos, SpaBathBlockEntity.class, be -> be.tank().setFluid(fluid("hot_spring_water", 1000)));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bathPos))
            .text("Buckets fill it, and so do pipes. Hot Spring Water also fills the hot springs that generate in taiga, mountains, badlands, snowy plains and swamps.");
        scene.idle(130);

        scene.world().showSection(feed, Direction.EAST);
        tank(scene, sourceTank, fluid("warm_water", 4000));
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(bathPos), Pointing.DOWN, 50).rightClick();
        scene.idle(20);
        scene.effects().indicateSuccess(bathPos);
        particles(scene, util.vector().topOf(bathPos), ParticleTypes.HAPPY_VILLAGER, new Vec3(0, 0.03, 0), .6f, 40);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(bathPos))
            .text("An empty hand soaks you: 100 mB of the water for Regeneration II for 10 seconds, and it cures Poison. Each player can soak once every 10 seconds.");
        scene.idle(160);

        scene.world().modifyBlock(bathPos, state -> state.setValue(SpaBathBlock.FILL, 2), false);
        scene.world().modifyBlockEntity(bathPos, SpaBathBlockEntity.class, be -> be.tank().setFluid(fluid("thermal_mud", 1000)));
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(bathPos))
            .text("Thermal Mud, from the mud pots of some hot springs, soaks you in Resistance I for a minute and Regeneration I for 10 seconds, and cures Slowness.");
        scene.idle(160);
        scene.markAsFinished();
    }
}

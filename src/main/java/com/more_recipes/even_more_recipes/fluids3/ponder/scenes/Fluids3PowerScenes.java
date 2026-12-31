package com.more_recipes.even_more_recipes.fluids3.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.addTank;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.block;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.clientData;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.fluid;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.item;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.plate;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.putTank;
import static com.more_recipes.even_more_recipes.fluids3.ponder.scenes.Fluids3SceneKit.tank;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids3.ponder.Fluids3PonderTags;
import com.more_recipes.even_more_recipes.fluids3.power.HeatPumpBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.power.RedoxChargerBlockEntity;
import com.more_recipes.even_more_recipes.fluids3.power.TankGeneratorBlock;
import com.more_recipes.even_more_recipes.fluids3.power.TankGeneratorBlockEntity;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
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
import net.minecraft.resources.ResourceLocation;

/**
 * Power and Thermal scenes: the Hydro and Binary-Cycle Turbines, the Redox Flow Battery (Charger and Discharger) and the Heat
 * Pump, each with its Compressed twin. Structures: {@code tools/ponder/fluids3.py}. Numbers come from
 * {@code TankGeneratorBlockEntity} and its subclasses, {@code RedoxChargerBlockEntity}, {@code HeatPumpBlockEntity} and the
 * guide ("Chat 3 as built", "Chat 4 as built"). Ponder runs no server logic, so every tank, run and status is set by hand
 * with the block entity's sync tags (see {@link Fluids3SceneKit}).
 */
public final class Fluids3PowerScenes {

    private Fluids3PowerScenes() {}

    private static final ResourceLocation FLUIDS3 = Fluids3PonderTags.FLUIDS3;

    /** Called from {@code Fluids3PonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("hydro_turbine"), id("binary_cycle_turbine"), id("compressed_hydro_turbine"),
                id("compressed_binary_cycle_turbine"))
            .addStoryBoard("fluids3/turbines", Fluids3PowerScenes::turbines, FLUIDS3);
        helper.forComponents(id("redox_charger"), id("redox_discharger"), id("compressed_redox_charger"),
                id("compressed_redox_discharger"))
            .addStoryBoard("fluids3/redox_battery", Fluids3PowerScenes::redoxBattery, FLUIDS3);
        helper.forComponents(id("heat_pump"), id("compressed_heat_pump"))
            .addStoryBoard("fluids3/heat_pump", Fluids3PowerScenes::heatPump, FLUIDS3);
    }

    /** What a running generator shows: its tanks, its status and its lit state. */
    private static void runGenerator(CreateSceneBuilder scene, BlockPos pos, String input, int inputMb, String output, int outputMb,
                                     boolean running) {
        scene.world().modifyBlock(pos, state -> state.setValue(TankGeneratorBlock.LIT, running), false);
        clientData(scene, pos, TankGeneratorBlockEntity.class, (tag, reg) -> {
            putTank(tag, reg, "Input", 4000, fluid(input, inputMb));
            putTank(tag, reg, "Output", 4000, fluid(output, outputMb));
            tag.putBoolean("Running", running);
            tag.putInt("Status", (running ? TankGeneratorBlockEntity.Status.RUNNING : TankGeneratorBlockEntity.Status.IDLE).ordinal());
        });
    }

    // ---- Hydro Turbine and Binary-Cycle Turbine -----------------------------------------------------------------

    public static void turbines(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids3/turbines", "Hydro and Binary-Cycle Turbines");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos hydroPos = util.grid().at(2, 1, 2);
        BlockPos hydroTail = util.grid().at(2, 1, 4);
        BlockPos hydroIn = util.grid().at(0, 1, 2);
        BlockPos binPos = util.grid().at(2, 1, 6);
        BlockPos binTail = util.grid().at(2, 1, 8);
        BlockPos binIn = util.grid().at(0, 1, 6);
        Selection hydroFront = util.select().fromTo(0, 1, 2, 2, 1, 2);
        Selection hydroBack = util.select().fromTo(3, 1, 2, 4, 1, 2);
        Selection hydroDrain = util.select().fromTo(2, 1, 3, 2, 1, 4);
        Selection hydroKinetics = util.select().fromTo(2, 1, 2, 4, 1, 2);
        Selection binFront = util.select().fromTo(0, 1, 6, 2, 1, 6);
        Selection binBack = util.select().fromTo(3, 1, 6, 4, 1, 6);
        Selection binDrain = util.select().fromTo(2, 1, 7, 2, 1, 8);
        Selection binKinetics = util.select().fromTo(2, 1, 6, 4, 1, 6);

        scene.idle(5);
        scene.world().showSection(hydroFront, Direction.DOWN);
        scene.idle(10);
        tank(scene, hydroIn, fluid("minecraft:water", 4000));
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(hydroPos, Direction.NORTH))
            .text("A Hydro Turbine takes water in its front and puts a shaft out of its back. Any water works, including Rain, Artesian or Soft Water. It has no fuel and needs no power: it is a generator.");
        scene.idle(150);

        scene.world().showSection(hydroBack, Direction.WEST);
        scene.world().showSection(hydroDrain, Direction.NORTH);
        scene.idle(10);
        scene.world().setKineticSpeed(hydroKinetics, 32);
        scene.effects().rotationSpeedIndicator(util.grid().at(3, 1, 2));
        runGenerator(scene, hydroPos, "minecraft:water", 400, "minecraft:water", 0, true);
        for (int i = 0; i < 6; i++) {
            int out = 750 * (i + 1);
            clientData(scene, hydroPos, TankGeneratorBlockEntity.class, (tag, reg) -> putTank(tag, reg, "Output", 4000, fluid("minecraft:water", out)));
            addTank(scene, hydroTail, fluid("minecraft:water", 300));
            scene.idle(12);
        }
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(util.grid().at(3, 1, 2)))
            .text("Every second it takes 100 mB from a 4,000 mB input tank and spins at 32 RPM with 128 su per RPM, 4,096 su in all. A quarter of the water is lost as spray: 75 mB a second reach the drain-only tailwater tank, so a closed loop needs make-up water.");
        scene.idle(180);

        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(hydroTail))
            .text("A full tailwater tank stops the shaft until pipes drain it. A redstone signal stops the turbine too.");
        scene.idle(120);

        scene.world().showSection(binFront, Direction.DOWN);
        scene.world().showSection(binBack, Direction.WEST);
        scene.world().showSection(binDrain, Direction.NORTH);
        scene.idle(10);
        tank(scene, binIn, fluid("geothermal_brine", 4000));
        scene.world().setKineticSpeed(binKinetics, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(3, 1, 6));
        runGenerator(scene, binPos, "geothermal_brine", 400, "spent_brine", 0, true);
        for (int i = 0; i < 5; i++) {
            int out = 600 * (i + 1);
            clientData(scene, binPos, TankGeneratorBlockEntity.class, (tag, reg) -> putTank(tag, reg, "Output", 4000, fluid("spent_brine", out)));
            addTank(scene, binTail, fluid("spent_brine", 250));
            scene.idle(12);
        }
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().blockSurface(binPos, Direction.NORTH))
            .text("The Binary-Cycle Turbine runs on geothermal fluid with no fuel: 20 mB a second of Geothermal Brine spins it at 64 RPM with 96 su per RPM, 6,144 su, and leaves as Spent Brine. One Geothermal Well can feed several.");
        scene.idle(180);

        runGenerator(scene, binPos, "geothermal_steam", 320, "condensate", 160, true);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(binPos, Direction.NORTH))
            .text("Geothermal Steam is better: 16 mB a second gives 1.5 times the stress, 9,216 su, and leaves as 8 mB of Condensate. Boiler Feedwater in its small boost tank, 5 mB a second, adds a further 1.25 times.");
        scene.idle(160);

        scene.world().setBlock(hydroPos, block("compressed_hydro_turbine")
            .setValue(TankGeneratorBlock.FACING, Direction.WEST).setValue(TankGeneratorBlock.LIT, true), true);
        scene.world().setBlock(binPos, block("compressed_binary_cycle_turbine")
            .setValue(TankGeneratorBlock.FACING, Direction.WEST).setValue(TankGeneratorBlock.LIT, true), true);
        scene.world().setKineticSpeed(hydroKinetics, 32);
        scene.world().setKineticSpeed(binKinetics, 64);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(hydroPos, Direction.NORTH))
            .text("The Compressed twins have 8 times the tanks, the flow and the stress: a Compressed Hydro Turbine takes 800 mB a second and gives 1,024 su per RPM. The speed and the efficiency stay the same.");
        scene.idle(160);
        scene.markAsFinished();
    }

    // ---- Redox Flow Battery -------------------------------------------------------------------------------------

    public static void redoxBattery(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids3/redox_battery", "The Redox Flow Battery");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos chargerPos = util.grid().at(2, 1, 2);
        BlockPos feedTank = util.grid().at(2, 1, 0);
        BlockPos chargedTank = util.grid().at(2, 1, 4);
        BlockPos dischargerPos = util.grid().at(2, 1, 6);
        BlockPos spentTank = util.grid().at(4, 1, 6);
        Selection chargerRig = util.select().fromTo(0, 1, 2, 2, 1, 2).add(util.select().fromTo(2, 1, 0, 2, 1, 1));
        Selection chargerKinetics = util.select().fromTo(0, 1, 2, 2, 1, 2);
        Selection chargedRig = util.select().fromTo(2, 1, 3, 2, 1, 4);
        Selection dischargerRig = util.select().fromTo(2, 1, 5, 2, 1, 6);
        Selection dischargerTail = util.select().fromTo(2, 1, 7, 2, 1, 8);
        Selection dischargerKinetics = util.select().fromTo(2, 1, 6, 2, 1, 8);
        Selection spentRig = util.select().fromTo(3, 1, 6, 4, 1, 6);

        scene.idle(5);
        scene.world().showSection(chargerRig, Direction.DOWN);
        scene.idle(10);
        tank(scene, feedTank, fluid("discharged_electrolyte", 4000));
        scene.world().setKineticSpeed(chargerKinetics, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(1, 1, 2));
        scene.idle(10);
        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(chargerPos, Direction.NORTH))
            .text("A flow battery stores power as two fluids. The Redox Charger spends stress to turn Discharged Electrolyte into Charged Electrolyte: from 16 RPM it converts 0.25 mB a second per RPM, 16 mB a second at 64 RPM, for 16 su per RPM.");
        scene.world().showSection(chargedRig, Direction.NORTH);
        for (int i = 0; i < 8; i++) {
            int fed = 4000 - 400 * (i + 1);
            int charged = 400 * (i + 1);
            clientData(scene, chargerPos, RedoxChargerBlockEntity.class, (tag, reg) -> {
                putTank(tag, reg, "Feed", 4000, fluid("discharged_electrolyte", fed));
                putTank(tag, reg, "Charged", 4000, fluid("charged_electrolyte", 100));
                tag.putInt("Status", RedoxChargerBlockEntity.Status.WORKING.ordinal());
                tag.putFloat("Rate", 16f);
            });
            tank(scene, feedTank, fluid("discharged_electrolyte", fed));
            tank(scene, chargedTank, fluid("charged_electrolyte", charged));
            scene.idle(20);
        }
        scene.idle(10);

        scene.overlay().showControls(util.vector().topOf(chargedTank), Pointing.DOWN, 50).rightClick().withItem(item("steel_canister", 1));
        scene.idle(20);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(chargedTank))
            .text("Charged Electrolyte is a plain fluid, so a tank is the battery and a Canister can carry the charge away. Discharged Electrolyte also comes from a Chemical Reactor: Formaldehyde, Sulfuric Acid and Distilled Water, heated.");
        scene.idle(160);

        scene.world().setKineticSpeed(chargerKinetics, 0);
        scene.world().showSection(dischargerRig, Direction.NORTH);
        scene.world().showSection(dischargerTail, Direction.NORTH);
        scene.world().showSection(spentRig, Direction.WEST);
        scene.idle(10);
        scene.world().setKineticSpeed(dischargerKinetics, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(2, 1, 7));
        runGenerator(scene, dischargerPos, "charged_electrolyte", 400, "discharged_electrolyte", 0, true);
        for (int i = 0; i < 6; i++) {
            int out = 400 * (i + 1);
            tank(scene, chargedTank, fluid("charged_electrolyte", 3200 - 400 * (i + 1)));
            addTank(scene, spentTank, fluid("discharged_electrolyte", 400));
            clientData(scene, dischargerPos, TankGeneratorBlockEntity.class,
                (tag, reg) -> putTank(tag, reg, "Output", 4000, fluid("discharged_electrolyte", out % 4000)));
            scene.idle(14);
        }
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(dischargerPos, Direction.WEST))
            .text("The Redox Discharger is a generator, like a turbine: Charged Electrolyte goes into its front, a shaft comes out of its back. It takes 100 mB a second and spins at 64 RPM with 70 su per RPM, 4,480 su, and the spent Discharged Electrolyte can go back to the Charger.");
        scene.idle(180);

        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(chargedTank))
            .text("Per mB the Charger spends 64 su-seconds and the Discharger gives back 44.8: the round trip returns 70 percent. It stores power, it never creates it. Both fluids are mildly corrosive (C1) and contain no metal.");
        scene.idle(170);

        scene.world().setBlock(chargerPos, block("compressed_redox_charger")
            .setValue(HorizontalKineticBlock.HORIZONTAL_FACING, Direction.EAST), true);
        scene.world().setBlock(dischargerPos, block("compressed_redox_discharger")
            .setValue(TankGeneratorBlock.FACING, Direction.NORTH).setValue(TankGeneratorBlock.LIT, true), true);
        scene.world().setKineticSpeed(dischargerKinetics, 64);
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(chargerPos, Direction.NORTH))
            .text("The Compressed Charger and Discharger have 8 times the tanks, the throughput and the stress, and the same 70 percent.");
        scene.idle(160);
        scene.markAsFinished();
    }

    // ---- Heat Pump ----------------------------------------------------------------------------------------------

    public static void heatPump(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids3/heat_pump", "The Heat Pump");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.62f);
        scene.showBasePlate();

        BlockPos pumpPos = util.grid().at(3, 1, 3);
        BlockPos basinPos = util.grid().at(3, 2, 3);
        BlockPos sourceTank = util.grid().at(3, 1, 1);
        BlockPos platePos = util.grid().at(3, 1, 7);
        Selection pumpRig = util.select().fromTo(1, 1, 3, 3, 1, 3);
        Selection pumpKinetics = util.select().fromTo(1, 1, 3, 3, 1, 3);
        Selection basin = util.select().position(basinPos);
        Selection sourceRig = util.select().fromTo(3, 1, 1, 3, 1, 2);
        Selection sinkRig = util.select().fromTo(3, 1, 4, 3, 1, 7);

        scene.idle(5);
        scene.world().showSection(pumpRig, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pumpPos, Direction.NORTH))
            .text("The Heat Pump moves heat. It turns on a shaft through either end, from 32 RPM and at 24 su per RPM, and works from the fluid in its 4,000 mB source tank. A second 4,000 mB tank, drain-only, holds the Chilled Water it makes.");
        scene.idle(150);

        scene.world().showSection(sourceRig, Direction.DOWN);
        scene.world().showSection(basin, Direction.DOWN);
        scene.idle(10);
        tank(scene, sourceTank, fluid("warm_water", 4000));
        scene.world().setKineticSpeed(pumpKinetics, 64);
        scene.effects().rotationSpeedIndicator(util.grid().at(2, 1, 3));
        scene.world().modifyBlock(pumpPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.KINDLED), false);
        clientData(scene, pumpPos, HeatPumpBlockEntity.class, (tag, reg) -> {
            putTank(tag, reg, "SourceTank", 4000, fluid("warm_water", 2000));
            putTank(tag, reg, "SinkTank", 4000, fluid("chilled_water", 300));
            tag.putInt("Status", HeatPumpBlockEntity.Status.HEATING.ordinal());
        });
        scene.effects().indicateSuccess(basinPos);
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(basinPos))
            .text("Warm Water, Hot Spring Water or Condensate in the source tank makes it heat: the Pump gives Heated to the Basin or machine above, like a Heat Exchanger but burning nothing. It never gives Superheated.");
        scene.idle(180);

        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.SLOW)
            .pointAt(util.vector().blockSurface(pumpPos, Direction.NORTH))
            .text("It only works while something above wants Heated and the Chilled Water has room. Every 60 ticks of work it pulls the heat out of 30 mB of the source, which leaves as 30 mB of Chilled Water.");
        scene.idle(170);

        scene.world().showSection(sinkRig, Direction.NORTH);
        scene.idle(10);
        scene.world().modifyBlock(pumpPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE), false);
        tank(scene, sourceTank, fluid("minecraft:water", 4000));
        clientData(scene, pumpPos, HeatPumpBlockEntity.class, (tag, reg) -> {
            putTank(tag, reg, "SourceTank", 4000, fluid("minecraft:water", 2000));
            putTank(tag, reg, "SinkTank", 4000, fluid("chilled_water", 1000));
            tag.putInt("Status", HeatPumpBlockEntity.Status.COOLING.ordinal());
        });
        plate(scene, platePos, ColdLevel.CHILLED, fluid("chilled_water", 1000));
        scene.overlay().showText(170)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(platePos, Direction.WEST))
            .text("Plain water, from Rain Water to Potable Water (Hard Water excepted), makes it cool instead: every second 10 mB times RPM over 32 of Chilled Water, from twice as much water, the waste heat vented. Pipe the Chilled Water to a Cold Plate.");
        scene.idle(180);

        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(platePos, Direction.WEST))
            .text("A Cold Plate gives the Chilled Water back as Warm Water, which feeds the Heat Pump again. The loop of Warm Water, Chilled Water, Cold Plate and Warm Water runs on stress alone.");
        scene.idle(170);

        scene.world().setBlock(pumpPos, block("compressed_heat_pump")
            .setValue(HorizontalKineticBlock.HORIZONTAL_FACING, Direction.EAST), true);
        scene.world().setKineticSpeed(pumpKinetics, 64);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(pumpPos, Direction.NORTH))
            .text("The Compressed Heat Pump has 8 times the tanks, the throughput and the stress.");
        scene.idle(140);
        scene.markAsFinished();
    }
}

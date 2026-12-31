package com.more_recipes.even_more_recipes.industry4.ponder.scenes;

import static com.more_recipes.even_more_recipes.industry4.ponder.scenes.Industry4SceneKit.fluid;
import static com.more_recipes.even_more_recipes.industry4.ponder.scenes.Industry4SceneKit.input;
import static com.more_recipes.even_more_recipes.industry4.ponder.scenes.Industry4SceneKit.machineState;
import static com.more_recipes.even_more_recipes.industry4.ponder.scenes.Industry4SceneKit.ours;
import static com.more_recipes.even_more_recipes.industry4.ponder.scenes.Industry4SceneKit.output;
import static com.more_recipes.even_more_recipes.industry4.ponder.scenes.Industry4SceneKit.setInputFluid;
import static com.more_recipes.even_more_recipes.industry4.ponder.scenes.Industry4SceneKit.tank;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.industry.ponder.IndustryPonderTags;
import com.more_recipes.even_more_recipes.industry4.Industry4;
import com.more_recipes.even_more_recipes.industry4.Industry4Kind;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Industry IV scenes: the Carbon Steel chain (Vacuum Arc Remelter, Cementation Furnace, Quench & Temper Line), the
 * mills (Rail Mill, Rebar Mill, Spring Coiler) and the fluid machines (Gun Barrel Drill, Edge Grinder, Wire Rope Walk,
 * Case-Hardening Bath), the Cast Iron foundry line and its finishing, and the Steel line (Wire Drawing Bench, Shot
 * Peening Cabinet, Tube Mill) with the Flaw Detector and Isothermal Forge. Each registers on the base and Compressed block of its kinds. Structures:
 * {@code tools/ponder/industry4.py}; text: inline literals numbered by {@code tools/gen_ponder_lang.py}. The numbers in
 * the text come from {@code tools/industry4/gen_industry4.py} (recipes) and {@link Industry4Kind}.
 */
public final class Industry4Scenes {

    private Industry4Scenes() {}

    /** Called from {@code Industry4PonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(ids(Industry4Kind.VACUUM_ARC_REMELTER, Industry4Kind.CEMENTATION_FURNACE, Industry4Kind.QUENCH_TEMPER_LINE))
            .addStoryBoard("industry4/chain", Industry4Scenes::chain, IndustryPonderTags.INDUSTRY, AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.forComponents(ids(Industry4Kind.RAIL_MILL, Industry4Kind.REBAR_MILL, Industry4Kind.SPRING_COILER))
            .addStoryBoard("industry4/mills", Industry4Scenes::mills, IndustryPonderTags.INDUSTRY, AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.forComponents(ids(Industry4Kind.GUN_BARREL_DRILL, Industry4Kind.EDGE_GRINDER, Industry4Kind.WIRE_ROPE_WALK,
                Industry4Kind.CASE_HARDENING_BATH))
            .addStoryBoard("industry4/fluid_machines", Industry4Scenes::fluidMachines, IndustryPonderTags.INDUSTRY,
                AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.forComponents(ids(Industry4Kind.CORE_OVEN, Industry4Kind.PATTERN_SHOP_BENCH, Industry4Kind.CASTING_CONVEYOR,
                Industry4Kind.SAND_RECLAIMER))
            .addStoryBoard("industry4/foundry_line", Industry4Scenes::foundryLine, IndustryPonderTags.INDUSTRY,
                AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.forComponents(ids(Industry4Kind.BELT_GRINDER, Industry4Kind.DRILL_PRESS))
            .addStoryBoard("industry4/finishing", Industry4Scenes::finishing, IndustryPonderTags.INDUSTRY,
                AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.forComponents(ids(Industry4Kind.WIRE_DRAWING_BENCH, Industry4Kind.SHOT_PEENING_CABINET, Industry4Kind.TUBE_MILL))
            .addStoryBoard("industry4/steel_line", Industry4Scenes::steelLine, IndustryPonderTags.INDUSTRY,
                AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.forComponents(ids(Industry4Kind.ULTRASONIC_FLAW_DETECTOR, Industry4Kind.ISOTHERMAL_FORGE))
            .addStoryBoard("industry4/inspection", Industry4Scenes::inspection, IndustryPonderTags.INDUSTRY,
                AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.forComponents(ids(Industry4Kind.ANODIZING_BATH, Industry4Kind.PLATE_HEAT_EXCHANGER, Industry4Kind.ELECTRICAL_DISCHARGE_MACHINE))
            .addStoryBoard("industry4/titanium_line", Industry4Scenes::titaniumLine, IndustryPonderTags.INDUSTRY,
                AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.forComponents(ids(Industry4Kind.RADIANT_HEAT_WALL, Industry4Kind.SOAKING_PIT))
            .addStoryBoard("industry4/blazesteel_line", Industry4Scenes::blazesteelLine, IndustryPonderTags.INDUSTRY,
                AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.forComponents(ids(Industry4Kind.DROP_FORGE, Industry4Kind.PLASMA_ARC_FURNACE, Industry4Kind.CASTING_PIT,
                Industry4Kind.MASS_DRIVER))
            .addStoryBoard("industry4/forge_line", Industry4Scenes::forgeLine, IndustryPonderTags.INDUSTRY,
                AllCreatePonderTags.KINETIC_APPLIANCES);
    }

    private static List<ResourceLocation> ids(Industry4Kind... kinds) {
        List<ResourceLocation> ids = new ArrayList<>();
        for (Industry4Kind kind : kinds) {
            ids.add(Industry4.machine(kind).block().getId());
            ids.add(Industry4.compressedMachine(kind).block().getId());
        }
        return ids;
    }

    // ---- The Carbon Steel chain ----------------------------------------------------------------------------------

    public static void chain(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("industry4/chain", "Making Carbon Steel");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos remelter = util.grid().at(1, 2, 2);
        BlockPos pump = util.grid().at(0, 2, 2);
        BlockPos furnace = util.grid().at(4, 2, 2);
        BlockPos line = util.grid().at(7, 2, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 1, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(1, 0, 2, 1, 2, 2), 32);
        scene.idle(15);
        input(scene, remelter, 0, ours("steel_ingot", 4));
        setInputFluid(scene, remelter, fluid("argon", 1000));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(remelter))
            .text("Carbon Steel takes three machines, one Steel Ingot for one Carbon Steel Ingot. First the Vacuum Arc Remelter, turned from below, remelts a Steel Ingot with 25 mB of Argon into a Degassed Steel Billet.");
        scene.idle(120);

        machineState(scene, remelter, State.NEEDS_HEAT);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(remelter, Direction.WEST))
            .text("It only works with a running Vacuum Pump right beside it. Without one it waits and uses nothing.");
        scene.idle(100);

        scene.world().showSection(util.select().fromTo(0, 1, 2, 0, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(0, 0, 2, 0, 2, 2), 32);
        scene.idle(10);
        machineState(scene, remelter, State.RUNNING);
        scene.overlay().showText(90)
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(pump))
            .text("Turn the pump at 32 RPM or more and the Remelter starts.");
        scene.idle(100);
        input(scene, remelter, 0, ours("steel_ingot", 3));
        output(scene, remelter, 0, new ItemStack(Industry4.DEGASSED_STEEL_BILLET.get()));
        scene.effects().indicateSuccess(remelter);
        scene.idle(20);

        scene.world().showSection(util.select().fromTo(4, 1, 2, 4, 4, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(4, 2, 2, 4, 4, 2), 32);
        scene.idle(15);
        input(scene, furnace, 0, new ItemStack(Industry4.DEGASSED_STEEL_BILLET.get(), 4));
        input(scene, furnace, 1, ours("coke", 4));
        machineState(scene, furnace, State.RUNNING);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(furnace))
            .text("The Cementation Furnace packs billets in Coke, Charcoal, Carbon Black or Petroleum Coke and bakes up to 4 at a time into Blister Steel Bars. It needs Superheated heat below, so its shaft comes in from the top.");
        scene.idle(120);
        input(scene, furnace, 0, ItemStack.EMPTY);
        input(scene, furnace, 1, ItemStack.EMPTY);
        output(scene, furnace, 0, new ItemStack(Industry4.BLISTER_STEEL_BAR.get(), 4));
        scene.effects().indicateSuccess(furnace);
        scene.idle(20);

        scene.world().showSection(util.select().fromTo(7, 1, 2, 7, 4, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(7, 2, 2, 7, 4, 2), 32);
        scene.idle(15);
        input(scene, line, 0, new ItemStack(Industry4.BLISTER_STEEL_BAR.get(), 4));
        setInputFluid(scene, line, new FluidStack(Fluids.WATER, 2000));
        machineState(scene, line, State.RUNNING);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(line))
            .text("The Quench & Temper Line hardens each bar into a Carbon Steel Ingot. It needs Heated heat below and quenches in Water, Brine, Base Oil or Coolant, the fastest, from pipes.");
        scene.idle(120);
        input(scene, line, 0, new ItemStack(Industry4.BLISTER_STEEL_BAR.get(), 3));
        output(scene, line, 0, ours("carbon_steel_ingot", 1));
        scene.effects().indicateSuccess(line);
        scene.idle(20);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(furnace))
            .text("Every Industry IV machine has a Compressed twin: twice as fast, up to 16 runs per cycle, 8 times the tank and 8 times the stress.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Mills ---------------------------------------------------------------------------------------------------

    public static void mills(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("industry4/mills", "Rail Mill, Rebar Mill and Spring Coiler");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos rail = util.grid().at(1, 2, 2);
        BlockPos rebar = util.grid().at(3, 2, 2);
        BlockPos coiler = util.grid().at(5, 2, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 5, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(1, 0, 2, 5, 2, 2), 32);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(3, 1, 2)))
            .text("These three Carbon Steel machines are turned by a shaft from below. Load them by hand, funnel or belt; an empty hand or a funnel takes the products out.");
        scene.idle(120);

        input(scene, rail, 0, new ItemStack(Items.IRON_INGOT, 8));
        input(scene, rail, 1, new ItemStack(Items.STICK, 8));
        machineState(scene, rail, State.RUNNING);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(rail))
            .text("The Rail Mill rolls rails, Create train track and girders, far cheaper than the crafting table: an Iron Ingot and a Stick make 5 Rails.");
        scene.idle(110);
        output(scene, rail, 0, new ItemStack(Items.RAIL, 5));
        scene.effects().indicateSuccess(rail);

        input(scene, rebar, 0, ours("steel_ingot", 8));
        machineState(scene, rebar, State.RUNNING);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(rebar))
            .text("The Rebar Mill rolls a Steel Ingot into 4 Rebar, which reinforces a Formwork like a Steel Rod. It also rolls Carbon Steel and every utility metal into 3 rods per ingot, and draws a Carbon Steel Rod into 2 wires.");
        scene.idle(120);
        output(scene, rebar, 0, new ItemStack(Industry4.REBAR.get(), 8));
        scene.effects().indicateSuccess(rebar);

        input(scene, coiler, 0, ours("carbon_steel_rod", 8));
        input(scene, coiler, 1, ours("carbon_steel_spring", 4));
        machineState(scene, coiler, State.RUNNING);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(coiler))
            .text("The Spring Coiler coils one rod into one spring for Carbon Steel and every utility metal, up to 4 per cycle, and winds 2 Carbon Steel Rods around a spring into a Heavy Coil Spring.");
        scene.idle(120);
        output(scene, coiler, 0, new ItemStack(Industry4.HEAVY_COIL_SPRING.get(), 2));
        scene.effects().indicateSuccess(coiler);

        scene.overlay().showControls(util.vector().blockSurface(coiler, Direction.NORTH), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Industry4.HEAVY_COIL_SPRING.get()));
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().blockSurface(coiler, Direction.NORTH))
            .text("When several recipes share an input, set the filter on a side of the Rail Mill or Spring Coiler to the product you want.");
        scene.idle(110);
        scene.markAsFinished();
    }

    // ---- Fluid machines ------------------------------------------------------------------------------------------

    public static void fluidMachines(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("industry4/fluid_machines", "Drilling, Grinding, Rope Laying and Case Hardening");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos drill = util.grid().at(1, 2, 2);
        BlockPos grinder = util.grid().at(3, 2, 2);
        BlockPos walk = util.grid().at(5, 2, 2);
        BlockPos bath = util.grid().at(7, 2, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 1, 2, 4), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(1, 0, 2, 1, 2, 2), 32);
        tank(scene, util.grid().at(1, 2, 4), fluid("soluble_oil", 8000));
        setInputFluid(scene, drill, fluid("soluble_oil", 2000));
        input(scene, drill, 0, ours("carbon_steel_rod", 8));
        machineState(scene, drill, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(drill))
            .text("The Gun Barrel Drill drills Carbon Steel Rods into gun barrels and Gas Tubes, with no die. It takes Soluble Oil, or Sulfurized Cutting Oil at twice the speed, from pipes.");
        scene.idle(120);
        output(scene, drill, 0, ours("smoothbore_barrel", 1));
        scene.effects().indicateSuccess(drill);

        scene.world().showSection(util.select().fromTo(3, 1, 2, 3, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(3, 0, 2, 3, 2, 2), 32);
        input(scene, grinder, 0, ours("carbon_steel_sheet", 4));
        input(scene, grinder, 1, new ItemStack(Items.FLINT, 4));
        setInputFluid(scene, grinder, new FluidStack(Fluids.WATER, 2000));
        machineState(scene, grinder, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(grinder))
            .text("The Edge Grinder grinds Carbon Steel Sheets and Flint into Blades and Saw Blades, cooled by Water or by Soluble Oil at twice the speed.");
        scene.idle(120);
        output(scene, grinder, 0, new ItemStack(Industry4.CARBON_STEEL_BLADE.get(), 2));
        scene.effects().indicateSuccess(grinder);

        scene.world().showSection(util.select().fromTo(5, 1, 2, 5, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(5, 0, 2, 5, 2, 2), 32);
        input(scene, walk, 0, ours("carbon_steel_wire", 12));
        setInputFluid(scene, walk, fluid("base_oil", 1000));
        machineState(scene, walk, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(walk))
            .text("The Wire Rope Walk lays 6 Carbon Steel Wires into 2 Wire Rope with Base Oil or Synthetic Lubricant, and twists String into Rope.");
        scene.idle(120);
        output(scene, walk, 0, new ItemStack(Industry4.WIRE_ROPE.get(), 2));
        scene.effects().indicateSuccess(walk);

        scene.world().showSection(util.select().fromTo(7, 1, 2, 7, 4, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(7, 2, 2, 7, 4, 2), 32);
        input(scene, bath, 0, ours("carbon_steel_gear", 4));
        setInputFluid(scene, bath, fluid("molten_salt", 2000));
        machineState(scene, bath, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bath))
            .text("The Case-Hardening Bath stands on Heated heat and is turned from the top. Ammonia, Carbon Monoxide or Molten Salt, the fastest, give Carbon Steel Gears and Bushings a hard skin, up to 4 per cycle.");
        scene.idle(130);
        output(scene, bath, 0, new ItemStack(Industry4.CASE_HARDENED_GEAR.get(), 4));
        scene.effects().indicateSuccess(bath);
        scene.idle(10);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(grinder))
            .text("Each of these parts goes, 2 at a time, into a Compressed twin. The Drill and the Grinder have a filter on their sides to pick the product.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- The Cast Iron foundry line ------------------------------------------------------------------------------

    public static void foundryLine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("industry4/foundry_line", "Cores, Patterns and the Casting Conveyor");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos oven = util.grid().at(1, 2, 2);
        BlockPos bench = util.grid().at(3, 2, 2);
        BlockPos conveyor = util.grid().at(5, 2, 2);
        BlockPos reclaimer = util.grid().at(7, 2, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 1, 4, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(1, 2, 2, 1, 4, 2), 32);
        scene.idle(15);
        input(scene, oven, 0, ours("casting_sand", 8));
        setInputFluid(scene, oven, fluid("molasses", 1000));
        machineState(scene, oven, State.RUNNING);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(oven))
            .text("The Core Oven stands on Heated heat and is turned from the top. It bakes 2 Casting Sand with 50 mB of Base Oil, Molasses or Starch Slurry, the fastest, into 2 Sand Cores, up to 4 batches per cycle.");
        scene.idle(130);
        input(scene, oven, 0, ItemStack.EMPTY);
        output(scene, oven, 0, ours("sand_core", 8));
        scene.effects().indicateSuccess(oven);

        scene.world().showSection(util.select().fromTo(3, 1, 2, 3, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(3, 0, 2, 3, 2, 2), 32);
        input(scene, bench, 0, new ItemStack(Items.OAK_LOG, 4));
        input(scene, bench, 1, new ItemStack(com.simibubi.create.AllItems.ANDESITE_ALLOY.get(), 4));
        machineState(scene, bench, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bench))
            .text("The Pattern Shop Bench cuts Housing Patterns: 3 from a log and an Andesite Alloy, or 2 from two planks.");
        scene.idle(120);
        output(scene, bench, 0, ours("housing_pattern", 3));
        scene.effects().indicateSuccess(bench);

        scene.world().showSection(util.select().fromTo(5, 1, 2, 5, 2, 4), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(5, 0, 2, 5, 2, 2), 32);
        tank(scene, util.grid().at(5, 2, 4), fluid("molten_cast_iron", 8000));
        setInputFluid(scene, conveyor, fluid("molten_cast_iron", 2000));
        input(scene, conveyor, 0, ours("housing_pattern", 4));
        input(scene, conveyor, 1, ours("sand_core", 4));
        machineState(scene, conveyor, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(conveyor))
            .text("The Casting Conveyor takes Molten Cast Iron from pipes. A pattern and a core make a hollow Cast Iron Housing from 270 mB and leave Spent Foundry Sand. With a Slag Mold it casts ingots, nuggets and sheets, one for one, and gives the mold back.");
        scene.idle(140);
        output(scene, conveyor, 0, ours("cast_iron_housing", 4));
        output(scene, conveyor, 1, ours("spent_foundry_sand", 4));
        scene.effects().indicateSuccess(conveyor);

        scene.world().showSection(util.select().fromTo(7, 1, 2, 7, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(7, 0, 2, 7, 2, 2), 32);
        input(scene, reclaimer, 0, ours("spent_foundry_sand", 9));
        setInputFluid(scene, reclaimer, new FluidStack(Fluids.WATER, 1000));
        machineState(scene, reclaimer, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(reclaimer))
            .text("The Sand Reclaimer washes 3 Spent Foundry Sand with Water, or Brine, the faster, back into 2 Casting Sand.");
        scene.idle(120);
        output(scene, reclaimer, 0, ours("casting_sand", 6));
        scene.effects().indicateSuccess(reclaimer);
        scene.idle(10);
        scene.markAsFinished();
    }

    // ---- Finishing the housing -----------------------------------------------------------------------------------

    public static void finishing(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("industry4/finishing", "Belt Grinder and Drill Press");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos grinder = util.grid().at(1, 2, 2);
        BlockPos press = util.grid().at(3, 2, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 1, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(1, 0, 2, 1, 2, 2), 32);
        input(scene, grinder, 0, ours("cast_iron_housing", 4));
        machineState(scene, grinder, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(grinder))
            .text("The Belt Grinder takes the fins and flash off a Cast Iron Housing. It also polishes Rose Quartz.");
        scene.idle(120);
        output(scene, grinder, 0, ours("ground_cast_iron_housing", 4));
        scene.effects().indicateSuccess(grinder);

        scene.world().showSection(util.select().fromTo(3, 1, 2, 3, 2, 4), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(3, 0, 2, 3, 2, 2), 32);
        tank(scene, util.grid().at(3, 2, 4), fluid("soluble_oil", 8000));
        setInputFluid(scene, press, fluid("soluble_oil", 1000));
        input(scene, press, 0, ours("ground_cast_iron_housing", 4));
        machineState(scene, press, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(press))
            .text("The Drill Press bores a Ground Housing into a Machined Cast Iron Housing with 25 mB of Soluble Oil, or Sulfurized Cutting Oil at twice the speed, from pipes.");
        scene.idle(130);
        output(scene, press, 0, ours("machined_cast_iron_housing", 4));
        scene.effects().indicateSuccess(press);
        scene.idle(10);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(press))
            .text("Two Machined Housings go into the Compressed twin of every foundry-line machine: the Core Oven, Sand Reclaimer, Pattern Shop Bench, Casting Conveyor, Belt Grinder and Drill Press.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- The Steel line ------------------------------------------------------------------------------------------

    public static void steelLine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("industry4/steel_line", "Wire Drawing, Peening and Tube Rolling");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos bench = util.grid().at(1, 2, 2);
        BlockPos cabinet = util.grid().at(3, 2, 2);
        BlockPos mill = util.grid().at(5, 2, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 1, 2, 4), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(1, 0, 2, 1, 2, 2), 32);
        tank(scene, util.grid().at(1, 2, 4), fluid("soluble_oil", 8000));
        setInputFluid(scene, bench, fluid("soluble_oil", 1000));
        input(scene, bench, 0, ours("steel_wire", 4));
        machineState(scene, bench, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bench))
            .text("The Wire Drawing Bench draws 1 Steel Wire through a die into 2 Fine Steel Wire with 25 mB of Soluble Oil, or 10 mB of Synthetic Lubricant, the faster, from pipes.");
        scene.idle(130);
        input(scene, bench, 0, ItemStack.EMPTY);
        output(scene, bench, 0, ours("fine_steel_wire", 8));
        scene.effects().indicateSuccess(bench);

        scene.world().showSection(util.select().fromTo(3, 1, 2, 3, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(3, 0, 2, 3, 2, 2), 32);
        input(scene, cabinet, 0, ours("steel_gear", 4));
        input(scene, cabinet, 1, new ItemStack(Items.IRON_NUGGET, 4));
        machineState(scene, cabinet, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(cabinet))
            .text("The Shot Peening Cabinet blasts a Steel Gear or Spring with an Iron Nugget, or slower Casting Sand, into a Peened part. Set the filter to pick gear or spring.");
        scene.idle(130);
        output(scene, cabinet, 0, ours("peened_steel_gear", 4));
        scene.effects().indicateSuccess(cabinet);

        scene.world().showSection(util.select().fromTo(5, 1, 2, 5, 2, 4), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(5, 0, 2, 5, 2, 2), 32);
        tank(scene, util.grid().at(5, 2, 4), fluid("soluble_oil", 8000));
        setInputFluid(scene, mill, fluid("soluble_oil", 1000));
        input(scene, mill, 0, ours("steel_ingot", 2));
        machineState(scene, mill, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(mill))
            .text("The Tube Mill rolls a Steel or Titanium Sheet into a tube, and pierces a Steel Ingot into 2 seamless Steel Tubes with 25 mB of Soluble Oil, or Sulfurized Cutting Oil, the faster, from pipes.");
        scene.idle(140);
        output(scene, mill, 0, ours("steel_tube", 4));
        scene.effects().indicateSuccess(mill);
        scene.idle(10);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(mill))
            .text("Two of the machine's own part go into its Compressed twin: Fine Steel Wire, Peened Steel Gears or Steel Tubes.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- Inspection and the forge --------------------------------------------------------------------------------

    public static void inspection(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("industry4/inspection", "Flaw Detector and Isothermal Forge");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos detector = util.grid().at(1, 2, 2);
        BlockPos forge = util.grid().at(4, 2, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(4, 1, 2, 4, 4, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(4, 2, 2, 4, 4, 2), 32);
        setInputFluid(scene, forge, fluid("argon", 1000));
        input(scene, forge, 0, ours("titanium_ingot", 2));
        machineState(scene, forge, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(forge))
            .text("The Isothermal Forge stands on Superheated heat and is turned from the top. It forges a Titanium Ingot with 50 mB of Argon, or 100 mB of Molten Salt, the faster, into a Titanium Forging.");
        scene.idle(140);
        input(scene, forge, 0, ItemStack.EMPTY);
        output(scene, forge, 0, ours("titanium_forging", 2));
        scene.effects().indicateSuccess(forge);

        scene.world().showSection(util.select().fromTo(1, 1, 2, 1, 2, 4), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(1, 0, 2, 1, 2, 2), 32);
        tank(scene, util.grid().at(1, 2, 4), fluid("base_oil", 8000));
        setInputFluid(scene, detector, new FluidStack(Fluids.WATER, 1000));
        input(scene, detector, 0, ours("titanium_forging", 2));
        machineState(scene, detector, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(detector))
            .text("The Ultrasonic Flaw Detector scans a Machined Cast Iron Housing, a Steel Tube or a Titanium Forging under 10 mB of Water, or 5 mB of Base Oil, the faster, into a Certified part. Set the filter to pick the part.");
        scene.idle(140);
        output(scene, detector, 0, ours("certified_titanium_forging", 2));
        scene.effects().indicateSuccess(detector);
        scene.idle(10);
        scene.markAsFinished();
    }

    // ---- Titanium and Blazesteel -----------------------------------------------------------------------------------

    public static void titaniumLine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("industry4/titanium_line", "Anodizing, Plate Stacking and Spark Erosion");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos bath = util.grid().at(1, 2, 2);
        BlockPos exchanger = util.grid().at(3, 2, 2);
        BlockPos edm = util.grid().at(5, 2, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 1, 2, 4), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(1, 0, 2, 1, 2, 2), 32);
        tank(scene, util.grid().at(1, 2, 4), fluid("sulfuric_acid", 8000));
        setInputFluid(scene, bath, fluid("sulfuric_acid", 1000));
        input(scene, bath, 0, ours("titanium_sheet", 2));
        machineState(scene, bath, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(bath))
            .text("The Anodizing Bath anodizes a Titanium Sheet or Tube with 25 mB of Sulfuric Acid, or Phosphoric Acid, the faster, from pipes. Set the filter to pick sheet or tube.");
        scene.idle(140);
        input(scene, bath, 0, ItemStack.EMPTY);
        output(scene, bath, 0, ours("anodized_titanium_sheet", 2));
        scene.effects().indicateSuccess(bath);

        scene.world().showSection(util.select().fromTo(3, 1, 2, 3, 2, 4), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(3, 0, 2, 3, 2, 2), 32);
        tank(scene, util.grid().at(3, 2, 4), fluid("coolant", 8000));
        setInputFluid(scene, exchanger, new FluidStack(Fluids.WATER, 1000));
        input(scene, exchanger, 0, ours("anodized_titanium_sheet", 4));
        input(scene, exchanger, 1, ours("rubber_gasket", 2));
        input(scene, exchanger, 2, ours("titanium_tube", 1));
        machineState(scene, exchanger, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(exchanger))
            .text("The Plate Heat Exchanger stacks 4 Anodized Titanium Sheets, 2 Rubber Gaskets and a Titanium Tube into a Stacked Plate Pack, pressure-tested with 25 mB of Water, or Coolant, the faster.");
        scene.idle(140);
        output(scene, exchanger, 0, ours("stacked_plate_pack", 1));
        scene.effects().indicateSuccess(exchanger);

        scene.world().showSection(util.select().fromTo(5, 1, 2, 5, 2, 4), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(5, 0, 2, 5, 2, 2), 32);
        tank(scene, util.grid().at(5, 2, 4), fluid("distilled_water", 8000));
        setInputFluid(scene, edm, fluid("distilled_water", 1000));
        input(scene, edm, 0, ours("certified_titanium_forging", 2));
        machineState(scene, edm, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(edm))
            .text("The Electrical Discharge Machine erodes a Certified Titanium Forging into a Forging Die Insert, or a Titanium Carbide Bushing into a Spark-Cut Nozzle, in Distilled Water, or Base Oil, the faster. Set the filter to pick the product.");
        scene.idle(140);
        input(scene, edm, 0, ItemStack.EMPTY);
        output(scene, edm, 0, ours("forging_die_insert", 2));
        scene.effects().indicateSuccess(edm);
        scene.idle(10);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(edm))
            .text("Two of the machine's own part go into its Compressed twin: Anodized Titanium Sheets, Stacked Plate Packs or Forging Die Inserts.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void blazesteelLine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("industry4/blazesteel_line", "Radiant Heat Wall and Soaking Pit");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos wall = util.grid().at(1, 2, 2);
        BlockPos pit = util.grid().at(4, 2, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 1, 4, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(1, 2, 2, 1, 4, 2), 32);
        input(scene, wall, 0, ours("stacked_plate_pack", 2));
        input(scene, wall, 1, ours("silicon_bronze_sheet", 2));
        machineState(scene, wall, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(wall))
            .text("The Radiant Heat Wall stands on Superheated heat and is turned from the top. It brazes a Stacked Plate Pack with a Brazing Alloy Sheet, or a faster Silicon Bronze Sheet, into a Brazed Plate Pack.");
        scene.idle(140);
        input(scene, wall, 0, ItemStack.EMPTY);
        input(scene, wall, 1, ItemStack.EMPTY);
        output(scene, wall, 0, ours("brazed_plate_pack", 2));
        scene.effects().indicateSuccess(wall);

        scene.world().showSection(util.select().fromTo(4, 1, 2, 4, 4, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(4, 2, 2, 4, 4, 2), 32);
        input(scene, pit, 0, ours("carbon_steel_ingot", 4));
        machineState(scene, pit, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pit))
            .text("The Soaking Pit, also on Superheated heat, soaks up to 4 Steel or Carbon Steel Ingots at a time until they are hot all the way through, one for one, into Soaked Billets.");
        scene.idle(140);
        input(scene, pit, 0, ItemStack.EMPTY);
        output(scene, pit, 0, ours("soaked_carbon_steel_billet", 4));
        scene.effects().indicateSuccess(pit);
        scene.idle(10);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(pit))
            .text("Two of the machine's own part go into its Compressed twin: Brazed Plate Packs or Soaked Carbon Steel Billets.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void forgeLine(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("industry4/forge_line", "Drop Forge, Plasma Arc Furnace, Casting Pit and Mass Driver");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos forge = util.grid().at(1, 2, 2);
        BlockPos furnace = util.grid().at(3, 2, 2);
        BlockPos pit = util.grid().at(5, 2, 2);
        BlockPos driver = util.grid().at(8, 2, 2);

        scene.idle(5);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 1, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(1, 0, 2, 1, 2, 2), 32);
        input(scene, forge, 0, ours("soaked_carbon_steel_billet", 2));
        input(scene, forge, 1, ours("forging_die_insert", 1));
        machineState(scene, forge, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(forge))
            .text("The Drop Forge strikes 2 Soaked Steel or Carbon Steel Billets in a Forging Die Insert into 2 Drop-Forged Blanks. The die is used up.");
        scene.idle(140);
        input(scene, forge, 0, ItemStack.EMPTY);
        input(scene, forge, 1, ItemStack.EMPTY);
        output(scene, forge, 0, ours("drop_forged_carbon_steel_blank", 2));
        scene.effects().indicateSuccess(forge);

        scene.world().showSection(util.select().fromTo(3, 1, 2, 3, 4, 4), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(3, 2, 2, 3, 4, 2), 32);
        tank(scene, util.grid().at(3, 2, 4), fluid("nitrogen", 8000));
        setInputFluid(scene, furnace, fluid("nitrogen", 1000));
        input(scene, furnace, 0, ours("drop_forged_carbon_steel_blank", 1));
        machineState(scene, furnace, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(furnace))
            .text("The Plasma Arc Furnace stands on Superheated heat and is turned from the top. It nitrides a Drop-Forged Blank with 50 mB of Nitrogen, or 25 mB of Ammonia, the faster, from pipes.");
        scene.idle(140);
        input(scene, furnace, 0, ItemStack.EMPTY);
        output(scene, furnace, 0, ours("nitrided_carbon_steel_blank", 1));
        scene.effects().indicateSuccess(furnace);

        scene.world().showSection(util.select().fromTo(5, 1, 2, 5, 2, 4), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(5, 0, 2, 5, 2, 2), 32);
        tank(scene, util.grid().at(5, 2, 4), fluid("molten_carbon_steel", 8000));
        setInputFluid(scene, pit, fluid("molten_carbon_steel", 1000));
        input(scene, pit, 0, ours("housing_pattern", 1));
        input(scene, pit, 1, ours("sand_core", 2));
        machineState(scene, pit, State.RUNNING);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pit))
            .text("The Casting Pit pours 810 mB of Molten Carbon Steel from pipes into a Housing Pattern and 2 Sand Cores, casting a Heavy Carbon Steel Casting. The mould breaks away as Spent Foundry Sand.");
        scene.idle(140);
        input(scene, pit, 0, ItemStack.EMPTY);
        input(scene, pit, 1, ItemStack.EMPTY);
        output(scene, pit, 0, ours("heavy_carbon_steel_casting", 1));
        output(scene, pit, 1, ours("spent_foundry_sand", 2));
        scene.effects().indicateSuccess(pit);

        scene.world().showSection(util.select().fromTo(8, 1, 2, 8, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(8, 0, 2, 8, 2, 2), 32);
        input(scene, driver, 0, ours("nitrided_carbon_steel_blank", 1));
        input(scene, driver, 1, ours("brazed_plate_pack", 1));
        input(scene, driver, 2, ours("blazesteel_sheet", 1));
        machineState(scene, driver, State.NEEDS_HEAT);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(driver, Direction.WEST))
            .text("The Mass Driver fires a Nitrided Carbon Steel Blank into a Brazed Plate Pack and a Blazesteel Sheet, but only with a running Vacuum Pump right beside it.");
        scene.idle(120);
        scene.world().showSection(util.select().fromTo(7, 1, 2, 7, 2, 2), Direction.DOWN);
        scene.world().setKineticSpeed(util.select().fromTo(7, 0, 2, 7, 2, 2), 32);
        scene.idle(10);
        machineState(scene, driver, State.RUNNING);
        scene.idle(60);
        input(scene, driver, 0, ItemStack.EMPTY);
        input(scene, driver, 1, ItemStack.EMPTY);
        input(scene, driver, 2, ItemStack.EMPTY);
        output(scene, driver, 0, ours("impact_bonded_armor_plate", 1));
        scene.effects().indicateSuccess(driver);
        scene.idle(10);

        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(driver))
            .text("Two of the machine's own Carbon Steel part go into its Compressed twin: Drop-Forged Blanks, Nitrided Blanks, Heavy Castings or Armor Plates.");
        scene.idle(120);
        scene.markAsFinished();
    }
}

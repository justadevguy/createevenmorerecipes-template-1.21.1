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

import com.more_recipes.even_more_recipes.cryosteel.decor.CryosteelDecor;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlock;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlockEntity;
import com.more_recipes.even_more_recipes.industry.ponder.IndustryPonderTags;
import com.more_recipes.even_more_recipes.industry4.Industry4;
import com.more_recipes.even_more_recipes.industry4.Industry4Kind;
import com.more_recipes.even_more_recipes.infrastructure.ponder.InfrastructurePonderTags;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.simibubi.create.infrastructure.ponder.AllCreatePonderTags;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Cryosteel scenes (chat 5): Absolute cold and the Cryo Core line ({@code cryosteel/absolute_cold}), the Cryo Forge
 * ({@code cryosteel/cryo_forge}), the Cryo Works ({@code cryosteel/cryo_works_a}: Cryogenic Treater and Cryo Shatter
 * Mill; {@code cryosteel/cryo_works_b}: Superconductor Winder and Freeze Dryer) and the casing, decor and Frost Glass
 * ({@code cryosteel/decor}). Structures: {@code tools/ponder/cryosteel.py}; text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. The numbers in the text come from {@code tools/cryosteel/gen_cryosteel.py},
 * {@code tools/multiblocks/gen_multiblocks.py}, {@code tools/industry4/gen_industry4.py} and {@code Industry4Kind}.
 */
public final class CryosteelScenes {

    private CryosteelScenes() {}

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(com.more_recipes.even_more_recipes.CreateEvenMoreRecipes.MODID, path);
    }

    private static List<ResourceLocation> ids(Industry4Kind... kinds) {
        List<ResourceLocation> ids = new ArrayList<>();
        for (Industry4Kind kind : kinds) {
            ids.add(Industry4.machine(kind).block().getId());
            ids.add(Industry4.compressedMachine(kind).block().getId());
        }
        return ids;
    }

    /** Called from {@code Industry4PonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("rime_dust"), id("supercooled_frost_quartz"), id("cryo_core"), id("cryosteel_blend"), id("cryo_mechanism"))
            .addStoryBoard("cryosteel/absolute_cold", CryosteelScenes::absoluteCold, IndustryPonderTags.INDUSTRY);
        helper.forComponents(id("cryo_forge_controller"), id("cryo_forge_casing"), id("cryosteel_ingot"), id("cryosteel_sheet"))
            .addStoryBoard("cryosteel/cryo_forge", CryosteelScenes::cryoForge, InfrastructurePonderTags.INFRASTRUCTURE);
        helper.forComponents(ids(Industry4Kind.CRYOGENIC_TREATER, Industry4Kind.CRYO_SHATTER_MILL))
            .addStoryBoard("cryosteel/cryo_works_a", CryosteelScenes::worksA, IndustryPonderTags.INDUSTRY, AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.forComponents(ids(Industry4Kind.SUPERCONDUCTOR_WINDER, Industry4Kind.FREEZE_DRYER))
            .addStoryBoard("cryosteel/cryo_works_b", CryosteelScenes::worksB, IndustryPonderTags.INDUSTRY, AllCreatePonderTags.KINETIC_APPLIANCES);
        helper.forComponents(id("cryosteel_casing"), id("cryosteel_encased_shaft"), id("cryosteel_encased_cogwheel"),
                id("cryosteel_encased_large_cogwheel"), id("cryosteel_plating"), id("cryosteel_plating_slab"),
                id("cryosteel_plating_stairs"), id("cryosteel_plating_wall"), id("cryosteel_grating"), id("cryosteel_catwalk"),
                id("cryosteel_catwalk_stairs"), id("cryosteel_bars"), id("cryosteel_door"), id("cryosteel_lamp"), id("frost_glass"),
                id("frost_glass_pane"))
            .addStoryBoard("cryosteel/decor", CryosteelScenes::decor, InfrastructurePonderTags.INFRASTRUCTURE);
    }

    /** Sets a Cold Plate's level and what is in its tank (Ponder runs no server logic). */
    private static void plate(CreateSceneBuilder scene, BlockPos pos, ColdLevel level, FluidStack fluid) {
        scene.world().modifyBlock(pos, state -> state.setValue(ColdPlateBlock.COLD, level), false);
        scene.world().modifyBlockEntity(pos, ColdPlateBlockEntity.class, be -> be.input.setFluid(fluid.copy()));
    }

    // ---- Absolute cold and the Cryo Core line --------------------------------------------------------------------

    public static void absoluteCold(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cryosteel/absolute_cold", "Absolute Cold and the Cryo Core");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos platePos = util.grid().at(2, 2, 2);
        BlockPos chiller = util.grid().at(3, 2, 2);
        Selection plateSel = util.select().position(platePos);
        Selection rig = util.select().fromTo(3, 0, 2, 3, 2, 2);

        scene.idle(5);
        scene.world().showSection(plateSel, Direction.DOWN);
        plate(scene, platePos, ColdLevel.CRYOGENIC, fluid("liquid_nitrogen", 2000));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(platePos))
            .text("Liquid Nitrogen in a Cold Plate gives Cryogenic cold. One level colder is Absolute cold, which only Liquid Helium gives. It satisfies every lower level, and the plate boils the helium off into Helium gas.");
        scene.idle(130);

        plate(scene, platePos, ColdLevel.ABSOLUTE, fluid("liquid_helium", 2000));
        scene.effects().indicateSuccess(platePos);
        scene.idle(10);

        scene.world().showSection(rig, Direction.DOWN);
        scene.world().setKineticSpeed(rig, 32);
        scene.idle(15);
        input(scene, chiller, 0, ours("frost_quartz", 1));
        setInputFluid(scene, chiller, fluid("liquid_nitrogen", 1000));
        machineState(scene, chiller, State.RUNNING);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(chiller))
            .text("A Cryo Chiller beside the Absolute plate chills a Frost Quartz with 100 mB of Liquid Nitrogen into Supercooled Frost Quartz in 200 ticks. Beside a weaker plate it would not start.");
        scene.idle(140);

        output(scene, chiller, 0, ours("supercooled_frost_quartz", 1));
        scene.overlay().showControls(util.vector().topOf(chiller), Pointing.DOWN, 50).withItem(ours("supercooled_frost_quartz", 1));
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(chiller))
            .text("Crushing Wheels turn Blue Ice into Rime Dust. Three loops of Supercooled Frost Quartz, Rime Dust, 250 mB of Liquid Helium and a press on a Blazesteel Sheet make a Cryo Core, and a Mixer turns it with 4 Blazesteel Ingots into a Cryosteel Blend.");
        scene.idle(160);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(chiller))
            .text("The Blend cannot be smelted, melted or chilled: only a Cryo Forge turns it into Cryosteel. A Cryo Mechanism, built on a Thermal Mechanism with Cryosteel parts and Liquid Helium, gates every Cryosteel machine.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- The Cryo Forge ------------------------------------------------------------------------------------------

    public static void cryoForge(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cryosteel/cryo_forge", "The Cryo Forge");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos controller = util.grid().at(3, 1, 1);
        BlockPos platePos = util.grid().at(3, 1, 0);
        Selection ctrl = util.select().position(controller);
        Selection plateSel = util.select().position(platePos);
        Selection hatches = util.select().position(2, 2, 1).add(util.select().position(4, 2, 1)).add(util.select().position(2, 3, 1));
        Selection port = util.select().position(3, 4, 3);
        Selection drive = util.select().fromTo(3, 5, 3, 3, 6, 3);
        Selection all = util.select().fromTo(1, 1, 1, 5, 4, 5);
        Selection walls = all.copy().substract(hatches).substract(ctrl).substract(port);

        scene.idle(5);
        scene.world().showSection(ctrl, Direction.DOWN);
        scene.world().showSection(plateSel, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(platePos))
            .text("The Cryo Forge only works at Absolute cold: a Cold Plate full of Liquid Helium touching the Controller (below, beside or in front of it), or beside a Heat Input Hatch. The plate uses helium only while the forge has work.");
        scene.idle(140);

        plate(scene, platePos, ColdLevel.ABSOLUTE, fluid("liquid_helium", 4000));
        scene.world().showSection(walls, Direction.DOWN);
        scene.idle(20);
        scene.world().showSection(hatches, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(3, 3, 3))
            .text("It is a 5 x 4 x 5 Blazesteel-tier shell of Cryo Forge Casing, which is 2 Blazesteel Plates and 2 Blue Ice for 4. Blends and Molten Cryosteel go in through item and fluid hatches, Liquid Nitrogen through a fluid hatch.");
        scene.idle(130);

        scene.world().showSection(port, Direction.DOWN);
        scene.world().showSection(drive, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(drive, 32);
        scene.world().setKineticSpeed(port, 32);
        scene.effects().indicateSuccess(controller);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(3, 4, 3)))
            .text("A Kinetic Input Port on the shell feeds it rotation (96 su). Without Absolute cold the Controller shows Needs Cold in the goggles and holds its progress.");
        scene.idle(140);

        scene.overlay().showText(160)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(controller))
            .text("4 Cryosteel Blends and 1000 mB of Liquid Nitrogen make 16 Cryosteel Ingots (240 ticks) or 16 Sheets (320 ticks), boiling off 2000 mB of Nitrogen. 3240 mB of Molten Cryosteel and 500 mB of Nitrogen cast 4 Sheet Blocks. A Blend holds 4 Blazesteel Ingots and gives 4 Cryosteel: no metal is gained.");
        scene.idle(170);
        scene.markAsFinished();
    }

    // ---- The Cryo Works ------------------------------------------------------------------------------------------

    public static void worksA(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cryosteel/cryo_works_a", "The Cryo Works: Treating and Shattering");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos treater = util.grid().at(1, 2, 2);
        BlockPos treaterPlate = util.grid().at(0, 2, 2);
        BlockPos mill = util.grid().at(4, 2, 2);
        BlockPos millPlate = util.grid().at(5, 2, 2);
        Selection treaterRig = util.select().fromTo(1, 0, 2, 1, 2, 2);
        Selection treaterTank = util.select().fromTo(1, 1, 3, 1, 2, 4);
        Selection millRig = util.select().fromTo(4, 0, 2, 4, 2, 2);

        scene.idle(5);
        scene.world().showSection(treaterRig, Direction.DOWN);
        scene.world().showSection(treaterTank, Direction.DOWN);
        scene.world().showSection(util.select().position(treaterPlate), Direction.EAST);
        scene.world().setKineticSpeed(treaterRig, 32);
        plate(scene, treaterPlate, ColdLevel.NONE, fluid("liquid_nitrogen", 2000));
        scene.idle(15);
        input(scene, treater, 0, ours("case_hardened_gear", 1));
        tank(scene, util.grid().at(1, 2, 4), fluid("liquid_nitrogen", 8000));
        setInputFluid(scene, treater, fluid("liquid_nitrogen", 1000));
        machineState(scene, treater, State.NEEDS_HEAT);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(treater, Direction.WEST))
            .text("The Cryogenic Treater needs a Cold Plate at Cryogenic or colder beside it. Without the cold it stops just short of done and shows Needs Cold in the goggles.");
        scene.idle(140);

        plate(scene, treaterPlate, ColdLevel.CRYOGENIC, fluid("liquid_nitrogen", 2000));
        machineState(scene, treater, State.RUNNING);
        scene.effects().indicateSuccess(treater);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(treater))
            .text("A Case-Hardened Gear or Bearing Race (300 ticks) or a Carbon Steel Saw Blade or Heavy Coil Spring (360 ticks) with 50 mB of Liquid Nitrogen becomes its Cryo-Treated version. Liquid Helium, 25 mB, halves the time.");
        scene.idle(160);

        scene.world().showSection(millRig, Direction.DOWN);
        scene.world().showSection(util.select().position(millPlate), Direction.WEST);
        scene.world().setKineticSpeed(millRig, 32);
        plate(scene, millPlate, ColdLevel.CRYOGENIC, fluid("liquid_nitrogen", 2000));
        scene.idle(15);
        input(scene, mill, 0, new ItemStack(Items.BLUE_ICE, 1));
        output(scene, mill, 0, ours("rime_dust", 3));
        machineState(scene, mill, State.RUNNING);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(mill))
            .text("The Cryo Shatter Mill, also beside a Cryogenic plate, shatters Blue Ice into 3 Rime Dust (200 ticks), Packed Ice into 2 (160 ticks) and a Bone into 4 Bone Meal (120 ticks). It only takes these; it never touches ores or metal.");
        scene.idle(160);
        scene.markAsFinished();
    }

    public static void worksB(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cryosteel/cryo_works_b", "The Cryo Works: Winding and Freeze Drying");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos winder = util.grid().at(1, 2, 2);
        BlockPos dryer = util.grid().at(4, 2, 2);
        BlockPos dryerPlate = util.grid().at(3, 2, 2);
        Selection winderRig = util.select().fromTo(1, 0, 2, 1, 2, 2);
        Selection dryerRig = util.select().fromTo(4, 0, 2, 4, 2, 2);
        Selection pumpRig = util.select().fromTo(5, 0, 2, 5, 2, 2);

        scene.idle(5);
        scene.world().showSection(winderRig, Direction.DOWN);
        scene.world().setKineticSpeed(winderRig, 32);
        scene.idle(15);
        input(scene, winder, 0, ours("cryosteel_wire", 4));
        input(scene, winder, 1, ours("cryo_treated_bearing_race", 1));
        input(scene, winder, 2, ours("cryo_insulation_panel", 1));
        setInputFluid(scene, winder, fluid("liquid_helium", 500));
        machineState(scene, winder, State.RUNNING);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(winder))
            .text("The Superconductor Winder needs no cold of its own: 4 Cryosteel Wires, a Cryo-Treated Bearing Race, a Cryo Insulation Panel and 100 mB of Liquid Helium are wound into a Superconducting Coil in 400 ticks.");
        scene.idle(160);

        scene.world().showSection(dryerRig, Direction.DOWN);
        scene.world().showSection(util.select().position(dryerPlate), Direction.EAST);
        plate(scene, dryerPlate, ColdLevel.FROZEN, fluid("liquid_nitrogen", 2000));
        scene.world().setKineticSpeed(dryerRig, 32);
        scene.idle(15);
        input(scene, dryer, 0, new ItemStack(Items.KELP, 4));
        machineState(scene, dryer, State.NEEDS_HEAT);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(dryer))
            .text("The Freeze Dryer needs two things: a Cold Plate at Frozen or colder beside it, and a running Vacuum Pump. With the cold but no vacuum it still waits.");
        scene.idle(150);

        scene.world().showSection(pumpRig, Direction.DOWN);
        scene.world().setKineticSpeed(pumpRig, 32);
        scene.idle(10);
        machineState(scene, dryer, State.RUNNING);
        output(scene, dryer, 0, new ItemStack(Items.DRIED_KELP, 4));
        scene.effects().indicateSuccess(dryer);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(5, 2, 2)))
            .text("With the pump turning it dries a Wet Sponge into a Sponge (200 ticks), 4 Kelp into 4 Dried Kelp (160 ticks) and 2 Slime Balls into a Cryo Insulation Panel (300 ticks).");
        scene.idle(160);
        scene.markAsFinished();
    }

    // ---- Casing, decor and Frost Glass ---------------------------------------------------------------------------

    public static void decor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cryosteel/decor", "Cryosteel Casing, Decor and Frost Glass");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos topShaft = util.grid().at(1, 2, 1);
        Selection drive = util.select().fromTo(1, 0, 1, 1, 2, 1);
        Selection casing = util.select().position(3, 1, 1);
        Selection door = util.select().fromTo(5, 1, 1, 5, 2, 1);
        Selection plain = util.select().fromTo(0, 1, 3, 2, 1, 3);
        Selection walk = util.select().fromTo(3, 1, 3, 4, 1, 3);
        Selection rest = util.select().fromTo(5, 1, 3, 6, 1, 3);
        Selection glass = util.select().fromTo(7, 1, 3, 8, 1, 3);

        scene.idle(5);
        scene.world().showSection(drive, Direction.DOWN);
        scene.world().setKineticSpeed(drive, 16);
        scene.idle(15);
        scene.world().showSection(casing, Direction.DOWN);
        scene.overlay().showControls(util.vector().blockSurface(topShaft, Direction.WEST), Pointing.RIGHT, 40).rightClick()
            .withItem(new ItemStack(CryosteelDecor.CRYOSTEEL_CASING.get()));
        scene.idle(10);
        scene.world().replaceBlocks(util.select().position(topShaft),
            CryosteelDecor.CRYOSTEEL_ENCASED_SHAFT.get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Y), true);
        scene.world().setKineticSpeed(drive, 16);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(topShaft))
            .text("A Cryosteel Casing is an Andesite Casing with a Cryosteel Sheet. Apply it to a Shaft, Cogwheel or Large Cogwheel to encase it, as with any casing. The shaft keeps turning, and neighbouring casings join up.");
        scene.idle(140);

        scene.world().showSection(plain, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(walk, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(rest, Direction.DOWN);
        scene.world().showSection(door, Direction.DOWN);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(util.grid().at(2, 1, 3)))
            .text("The same pale ice-blue metal makes Plating (with slab, stairs and wall), Grating, Catwalks and their stairs, Bars, a Door and a Lamp. All of them are broken fastest with a pickaxe.");
        scene.idle(150);

        scene.world().showSection(glass, Direction.DOWN);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().topOf(util.grid().at(7, 1, 3)))
            .text("Frost Glass is plain glass with a Rime Dust: 4 Glass around one make 4 blocks, and 6 of them make 16 panes. There is no metal in it.");
        scene.idle(140);
        scene.markAsFinished();
    }
}

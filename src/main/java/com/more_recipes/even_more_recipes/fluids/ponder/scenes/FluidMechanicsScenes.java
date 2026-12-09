package com.more_recipes.even_more_recipes.fluids.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.addTank;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.block;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.dust;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.fillLevel;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.mb;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.puff;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.setTank;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.stack;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.towerState;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlock;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlockEntity;
import com.more_recipes.even_more_recipes.fluids.ponder.FluidPonderTags;
import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.simibubi.create.AllBlocks;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Fluid Expansion mechanics scenes: corrosion and the Pipe Patch, viscosity and the Pipe Heater, the Cold Plate and the
 * cryogenic Distillation Column. Structures: {@code tools/ponder/fluids_a.py}
 * ({@code assets/createevenmorerecipes/ponder/fluids/<name>.nbt}); text: inline literals numbered by
 * {@code tools/gen_ponder_lang.py}. Numbers come from {@code FluidDecay}, {@code FluidViscosity}, {@code HeatedPipe},
 * {@code ColdPlateBlockEntity} and the {@code distilling} recipes (guide: fluid-expansion.md, "Mechanics").
 * Ponder runs no server logic, so the stages, the flow and the cold level are all set by hand.
 */
public final class FluidMechanicsScenes {

    private FluidMechanicsScenes() {}

    private static final ResourceLocation FLUIDS = FluidPonderTags.FLUIDS;

    /** Called from {@code FluidPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("pipe_patch"), id("corroded_pipe"), id("corroded_tank_plate"))
            .addStoryBoard("fluids/corrosion", FluidMechanicsScenes::corrosion, FLUIDS);
        helper.forComponents(id("pipe_heater"))
            .addStoryBoard("fluids/viscosity", FluidMechanicsScenes::viscosity, FLUIDS);
        helper.forComponents(id("cold_plate"))
            .addStoryBoard("fluids/cold", FluidMechanicsScenes::cold, FLUIDS);
    }

    private static BlockState copperPipe() {
        return AllBlocks.FLUID_PIPE.get().defaultBlockState().setValue(PipeBlock.EAST, true).setValue(PipeBlock.WEST, true);
    }

    // ---- Corrosion ----------------------------------------------------------------------------------------------

    public static void corrosion(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/corrosion", "Corrosion and the Pipe Patch");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos copperPos = util.grid().at(2, 1, 2);
        BlockPos acidTankA = util.grid().at(0, 1, 2);
        BlockPos acidTankB = util.grid().at(0, 1, 6);
        BlockPos steelPos = util.grid().at(2, 1, 6);
        Selection rowA = util.select().fromTo(0, 1, 2, 4, 1, 2);
        Selection rowB = util.select().fromTo(0, 1, 6, 4, 1, 6);
        Vec3 copperTop = util.vector().topOf(copperPos);

        scene.idle(5);
        scene.world().showSection(rowA, Direction.DOWN);
        scene.idle(10);
        setTank(scene, acidTankA, mb(ExpansionFluids.SULFURIC_ACID, 4000));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(acidTankA))
            .text("Acids, Lye, Chlorine and other corrosive fluids eat the metal around them. Create's copper pipes, tanks, pumps and valves are not safe, nor are Iron, Bronze and their Compressed versions. Mild ones such as Brine are slow; strong ones such as Sulfuric Acid never rest.");
        scene.idle(140);

        dust(scene, copperTop, Blocks.RAW_COPPER_BLOCK, .6f, 40);
        scene.effects().indicateRedstone(copperPos);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.SLOW)
            .pointAt(copperTop)
            .text("Stage 1, Rusting: the block sheds rust and hisses. Nothing breaks yet. A watched block is checked on random ticks, about once a minute each.");
        scene.idle(120);

        dust(scene, copperTop, Blocks.YELLOW_CONCRETE, .9f, 50);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(copperTop)
            .text("Stage 2, Leaking: it drips. Every pipe network through a leaking block flows at half speed, and a leaking tank loses fluid, spilling a source block when it has a thousand mB to spare. A gas leaks a tenth at a time.");
        scene.idle(140);

        scene.overlay().showControls(copperTop, Pointing.DOWN, 40).rightClick().withItem(stack("pipe_patch", 1));
        scene.idle(15);
        scene.effects().indicateSuccess(copperPos);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(copperTop)
            .text("A Pipe Patch (Rubber and a Galvanized Iron Sheet, four from one craft) used on a rusting or leaking block resets it. On a healthy block it just says there is no corrosion.");
        scene.idle(130);

        dust(scene, copperTop, Blocks.YELLOW_CONCRETE, .9f, 30);
        scene.idle(30);
        scene.world().destroyBlock(copperPos);
        puff(scene, copperTop, ParticleTypes.POOF, .8f, 6);
        scene.world().createItemEntity(util.vector().centerOf(copperPos), util.vector().of(0, .1f, 0), stack("corroded_pipe", 1));
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().centerOf(copperPos))
            .text("Left alone, stage 3: it bursts. The block breaks and drops a Corroded Pipe (a tank block drops a Corroded Tank Plate, and only that one block of a big tank goes). Both salvage into a few Iron Nuggets, less than the pipe cost.");
        scene.idle(140);

        scene.world().modifyEntities(net.minecraft.world.entity.item.ItemEntity.class, net.minecraft.world.entity.Entity::discard);
        scene.world().setBlock(copperPos, copperPipe(), false);
        scene.world().showSection(rowB, Direction.DOWN);
        scene.idle(10);
        setTank(scene, acidTankB, mb(ExpansionFluids.SULFURIC_ACID, 4000));
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(steelPos))
            .text("Corrosion-resistant metals shrug it off: Galvanized Iron, Cast Iron, Steel and Blazesteel (with their Compressed versions), PVC and the Hose. The same acid runs through Steel pipes for ever.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Viscosity and the Pipe Heater --------------------------------------------------------------------------

    public static void viscosity(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/viscosity", "Thick Fluids and the Pipe Heater");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos waterSrc = util.grid().at(0, 1, 2);
        BlockPos waterDst = util.grid().at(8, 1, 2);
        BlockPos oilSrc = util.grid().at(0, 1, 6);
        BlockPos oilDst = util.grid().at(8, 1, 6);
        BlockPos heaterPos = util.grid().at(4, 1, 6);
        Selection lineW = util.select().fromTo(0, 1, 2, 8, 1, 2);
        Selection lineB = util.select().fromTo(0, 1, 6, 8, 1, 6);
        FluidStack water = new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 1);

        scene.idle(5);
        scene.world().showSection(lineW, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(lineB, Direction.DOWN);
        setTank(scene, waterSrc, new FluidStack(water.getFluid(), 8000));
        setTank(scene, oilSrc, mb(ExpansionFluids.BITUMEN, 8000));
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(oilSrc))
            .text("Thick fluids crawl through pipes. Crude Oil, Latex, Drilling Mud, Pine Resin and Maple Syrup move at half speed, Tar and Molten Glass at a quarter, and Bitumen at an eighth. Water, here, is the reference.");
        for (int i = 0; i < 25; i++) {
            addTank(scene, waterDst, new FluidStack(water.getFluid(), 160));
            if (i % 8 == 7)
                addTank(scene, oilDst, mb(ExpansionFluids.BITUMEN, 160));
            scene.idle(5);
        }
        scene.idle(10);

        scene.overlay().showControls(util.vector().topOf(heaterPos), Pointing.DOWN, 40).rightClick().withItem(new ItemStack(Items.COAL));
        scene.idle(10);
        scene.world().modifyBlock(heaterPos, state -> state.setValue(
            com.more_recipes.even_more_recipes.fluids.mechanics.heater.PipeHeaterBlock.LIT, true), false);
        scene.effects().indicateSuccess(heaterPos);
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(heaterPos))
            .text("A Pipe Heater (Cast Iron) sits in the line like a pipe and warms the fluid while it burns fuel: any furnace fuel item, or a fluid fuel from its 1,000 mB tank. A Coal lasts 400 ticks. It joins Cast Iron pipes only.");
        scene.idle(150);

        setTank(scene, oilDst, FluidStack.EMPTY);
        for (int i = 0; i < 20; i++) {
            addTank(scene, oilDst, mb(ExpansionFluids.BITUMEN, 160));
            scene.idle(3);
        }
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(oilDst))
            .text("Each lit heater covers 32 blocks of the network. A line fully covered flows at normal speed; a longer one is only partly sped up, in proportion to how much of it is warmed.");
        scene.idle(150);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(waterDst))
            .text("The effects stack with leaks: a rusting pipe that has reached the leaking stage halves the speed of everything on its network, heated or not.");
        scene.idle(130);
        scene.markAsFinished();
    }

    // ---- Cold Plate and the cryogenic column --------------------------------------------------------------------

    private static void plate(CreateSceneBuilder scene, BlockPos pos, ColdLevel level, FluidStack fluid) {
        scene.world().modifyBlock(pos, state -> state.setValue(ColdPlateBlock.COLD, level), false);
        scene.world().modifyBlockEntity(pos, ColdPlateBlockEntity.class, be -> be.input.setFluid(fluid.copy()));
    }

    public static void cold(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/cold", "Cold Plates and Cryogenic Distillation");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(.5f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos platePos = util.grid().at(2, 1, 3);
        BlockPos feedTank = util.grid().at(2, 1, 5);
        BlockPos polyPos = util.grid().at(2, 1, 2);
        BlockPos elecPos = util.grid().at(3, 1, 3);
        BlockPos colPlate = util.grid().at(8, 1, 2);
        BlockPos basePos = util.grid().at(8, 2, 2);
        BlockPos colTank = util.grid().at(8, 1, 4);
        BlockPos nitroTank = util.grid().at(10, 1, 2);
        BlockPos oxygenTank = util.grid().at(6, 1, 2);
        Selection plateRig = util.select().fromTo(2, 1, 3, 2, 1, 5);
        Selection polymerizer = util.select().fromTo(2, 1, 2, 2, 3, 2);
        Selection electrolyzer = util.select().fromTo(3, 1, 3, 3, 3, 3);
        Selection columnBase = util.select().fromTo(8, 1, 2, 8, 2, 2);
        Selection segments = util.select().fromTo(8, 3, 2, 8, 8, 2);
        Selection feed = util.select().fromTo(8, 1, 3, 8, 2, 4);
        Selection nitroOut = util.select().fromTo(9, 3, 2, 10, 3, 2).add(util.select().fromTo(10, 1, 2, 10, 2, 2));
        Selection oxygenOut = util.select().fromTo(6, 8, 2, 7, 8, 2).add(util.select().fromTo(6, 1, 2, 6, 7, 2));
        Selection machineKinetics = util.select().fromTo(2, 1, 2, 2, 3, 2).add(util.select().fromTo(3, 1, 3, 3, 3, 3));

        scene.idle(5);
        scene.world().showSection(plateRig, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(platePos))
            .text("The Steel Cold Plate is a source of cold, as a Blaze Burner is of heat. It has a 4,000 mB tank that only takes a coolant, and machines read the best plate on any of their six sides.");
        scene.idle(130);

        setTank(scene, feedTank, new FluidStack(IndustryFluids.COOLANT.source().get(), 4000));
        plate(scene, platePos, ColdLevel.CHILLED, new FluidStack(IndustryFluids.COOLANT.source().get(), 2000));
        scene.world().showSection(polymerizer, Direction.DOWN);
        scene.world().showSection(electrolyzer, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().blockSurface(platePos, Direction.NORTH))
            .text("Coolant makes it Chilled, Chilled Brine makes it Frozen and Liquid Nitrogen makes it Cryogenic. It uses 10 mB per 20 ticks, only while a neighbour asks for cold, and gives back Spent Coolant, Brine or Nitrogen gas.");
        scene.idle(140);

        scene.world().setKineticSpeed(machineKinetics, 64);
        scene.effects().indicateSuccess(elecPos);
        scene.effects().indicateSuccess(polyPos);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(elecPos, Direction.EAST))
            .text("Cold is a bonus here: an Electrolyzer beside a Chilled or better plate runs 1.5 times as fast, a Polymerizer 1.25 times (the Compressed ones too). Recipes of the Cryo Chiller and the Distillation Column can demand it instead.");
        scene.idle(140);
        scene.world().setKineticSpeed(machineKinetics, 0);

        scene.world().showSection(columnBase, Direction.DOWN);
        scene.idle(10);
        plate(scene, colPlate, ColdLevel.FROZEN, mb(ExpansionFluids.CHILLED_BRINE, 2000));
        scene.world().showSection(feed, Direction.NORTH);
        setTank(scene, colTank, mb(ExpansionFluids.LIQUID_AIR, 4000));
        scene.idle(10);
        scene.world().showSection(segments, Direction.DOWN);
        towerState(scene, columnBase, 6, true);
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().blockSurface(colPlate, Direction.NORTH))
            .text("A Distillation Column reads cold from below and its four sides. On a Frozen plate (Chilled Brine, itself chilled from Brine) it can split Liquid Air, which a Cryo Chiller makes from Compressed Air on a Frozen plate.");
        scene.idle(150);

        scene.world().showSection(nitroOut, Direction.WEST);
        scene.world().showSection(oxygenOut, Direction.EAST);
        fillLevel(scene, util.grid().at(8, 3, 2), mb(ExpansionFluids.LIQUID_NITROGEN, 700));
        fillLevel(scene, util.grid().at(8, 6, 2), mb(ExpansionFluids.ARGON, 10));
        fillLevel(scene, util.grid().at(8, 8, 2), mb(ExpansionFluids.LIQUID_OXYGEN, 200));
        setTank(scene, nitroTank, mb(ExpansionFluids.LIQUID_NITROGEN, 700));
        setTank(scene, oxygenTank, mb(ExpansionFluids.LIQUID_OXYGEN, 200));
        scene.idle(10);
        scene.overlay().showText(150)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(util.grid().at(8, 8, 2)))
            .text("Per 1,000 mB of Liquid Air: Liquid Nitrogen 700 (level 1), Argon 10 (level 4) and Liquid Oxygen 200 (level 6). It is the only source of Liquid Oxygen, so the tower needs 6 levels. Coal Gas on a Cryogenic plate gives Fuel Gas and Crude Hydrogen.");
        scene.idle(160);

        plate(scene, colPlate, ColdLevel.CRYOGENIC, mb(ExpansionFluids.LIQUID_NITROGEN, 2000));
        scene.effects().indicateSuccess(colPlate);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.BLUE)
            .pointAt(util.vector().blockSurface(colPlate, Direction.EAST))
            .text("Pour that Liquid Nitrogen back into a Cold Plate and it is Cryogenic, the coldest level. It boils off as four times as much Nitrogen gas.");
        scene.idle(130);
        scene.markAsFinished();
    }
}

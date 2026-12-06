package com.more_recipes.even_more_recipes.industry.ponder.scenes;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.blazesteel.Blazesteel;
import com.more_recipes.even_more_recipes.canister.Canisters;
import com.more_recipes.even_more_recipes.industry.Industry;
import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.industry.chiller.Chillers;
import com.more_recipes.even_more_recipes.industry.crucible.CrucibleBlockEntity;
import com.more_recipes.even_more_recipes.industry.crucible.Crucibles;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationColumnBlockEntity;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlock;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlockEntity;
import com.more_recipes.even_more_recipes.industry.distillation.compressed.CompressedDistillation;
import com.more_recipes.even_more_recipes.industry.distillation.condenser.DistillationCondenserBlockEntity;
import com.more_recipes.even_more_recipes.industry.distillation.valve.DrawOffValveBlockEntity;
import com.more_recipes.even_more_recipes.industry.flare.FlareStackBlock;
import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.more_recipes.even_more_recipes.network.NetworkTier;
import com.more_recipes.even_more_recipes.ore_processing.Alloys;
import com.more_recipes.even_more_recipes.ore_processing.Refinery;
import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvens;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingBehaviour.Mode;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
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
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * The Industry update's Ponder scenes. Structures: {@code tools/gen_ponder_structures.py}; text: inline literals
 * (numbered by {@code tools/gen_ponder_lang.py}). Ponder runs no server logic, so heat states, fluids and machine
 * flags are set by hand.
 */
public class IndustryScenes {

    private static ItemStack canister(FluidStack fluid) {
        ItemStack stack = new ItemStack(Canisters.STEEL.get());
        stack.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(fluid));
        return stack;
    }

    private static void fill(CreateSceneBuilder scene, BlockPos tank, FluidStack fluid) {
        scene.world().modifyBlockEntity(tank, FluidTankBlockEntity.class,
            be -> be.getTankInventory().fill(fluid, FluidAction.EXECUTE));
    }

    // ---- (a) Steel Crucible ---------------------------------------------------------------------------------------

    public static void steelCrucible(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("steel_crucible", "Smelting Steel in the Steel Crucible");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos tankPos = util.grid().at(0, 1, 2);
        BlockPos exchangerPos = util.grid().at(2, 1, 2);
        BlockPos cruciblePos = util.grid().at(2, 2, 2);
        BlockPos basinPos = util.grid().at(4, 1, 2);
        BlockPos pressPos = util.grid().at(4, 3, 2);
        Selection feed = util.select().fromTo(0, 1, 2, 1, 1, 2);
        Selection exchanger = util.select().position(exchangerPos);
        Selection crucible = util.select().position(cruciblePos);
        Selection drain = util.select().fromTo(3, 1, 2, 3, 2, 2);
        Selection basin = util.select().position(basinPos);
        Selection pressRig = util.select().fromTo(4, 3, 2, 6, 3, 2);
        Selection pedestal = util.select().fromTo(6, 1, 2, 6, 2, 2);

        scene.idle(5);
        scene.world().showSection(exchanger, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(feed, Direction.EAST);
        fill(scene, tankPos, new FluidStack(Blazesteel.MOLTEN_BLAZE.source().get(), 4000));
        scene.idle(10);
        scene.world().modifyBlock(exchangerPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.SEETHING), false);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(exchangerPos))
            .text("The Heat Exchanger burns piped fuel instead of blaze cakes. Lava or Fuel Oil makes it Heated; Molten Blaze or Fuel Gas makes it Superheated. It only burns while something above needs the heat.");
        scene.idle(120);

        scene.world().showSection(crucible, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(cruciblePos))
            .text("The Steel Crucible is an open vessel heated from below. It needs no power: its recipes only ask for the heat under it.");
        scene.idle(100);

        scene.overlay().showControls(util.vector().topOf(cruciblePos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.IRON_INGOT));
        scene.idle(35);
        scene.overlay().showControls(util.vector().topOf(cruciblePos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(CokeOvens.COKE.get()));
        scene.idle(35);
        scene.overlay().showControls(util.vector().topOf(cruciblePos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.CALCITE));
        scene.idle(10);
        scene.world().modifyBlockEntityNBT(crucible, CrucibleBlockEntity.class, nbt -> {
            nbt.putBoolean("Active", true);
            nbt.putBoolean("Running", true);
        });
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(cruciblePos))
            .text("Iron, Coke and a flux (limestone or calcite) melt into 90 mB of Molten Steel and a piece of Slag. Superheated heat is required.");
        scene.idle(130);

        scene.world().modifyBlockEntity(cruciblePos, CrucibleBlockEntity.class, be -> {
            be.outputA.fill(new FluidStack(Alloys.MOLTEN_STEEL.source().get(), 90), FluidAction.EXECUTE);
            be.fluidLevel.startWithValue(.35f);
        });
        scene.world().showSection(drain, Direction.WEST);
        scene.world().showSection(basin, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(3, 2, 2)))
            .text("Pipes drain the output tanks. Fluids never come out of the item side.");
        scene.idle(100);

        scene.world().showSection(pedestal, Direction.DOWN);
        scene.world().showSection(pressRig, Direction.DOWN);
        scene.world().setKineticSpeed(pressRig, 32);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(basinPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Refinery.INGOT_MOLD.get()));
        scene.idle(35);
        scene.world().modifyBlockEntity(pressPos, MechanicalPressBlockEntity.class,
            be -> be.getPressingBehaviour().start(Mode.BASIN));
        scene.idle(30);
        scene.overlay().showControls(util.vector().topOf(basinPos), Pointing.DOWN, 50)
            .withItem(new ItemStack(CreateEvenMoreRecipes.STEEL_INGOT.get()));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(basinPos))
            .text("A mold and the molten metal in a Basin under a Mechanical Press cast a Steel Ingot. The mold stays in the Basin for the next one.");
        scene.idle(120);

        scene.world().setBlock(cruciblePos, Crucibles.COMPRESSED_CRUCIBLE.get().defaultBlockState(), true);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(cruciblePos))
            .text("The Compressed Steel Crucible works twice as fast, up to 16 runs a cycle, with 8 input slots and 32,000 mB tanks.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- (b) Distillation Column ----------------------------------------------------------------------------------

    /** Puts fluid into the output tank of the tower level at {@code pos} (any segment kind). */
    private static void fillLevel(CreateSceneBuilder scene, BlockPos pos, FluidStack fluid) {
        scene.world().modifyBlockEntity(pos, DistillationSegmentBlockEntity.class,
            be -> be.outputTank().fill(fluid, FluidAction.EXECUTE));
    }

    private static void emptyLevel(CreateSceneBuilder scene, BlockPos pos) {
        scene.world().modifyBlockEntity(pos, DistillationSegmentBlockEntity.class,
            be -> be.outputTank().drain(Integer.MAX_VALUE, FluidAction.EXECUTE));
    }

    /** Swaps what a pipe tank holds. */
    private static void swapTank(CreateSceneBuilder scene, BlockPos tank, FluidStack fluid) {
        scene.world().modifyBlockEntity(tank, FluidTankBlockEntity.class, be -> {
            be.getTankInventory().drain(Integer.MAX_VALUE, FluidAction.EXECUTE);
            be.getTankInventory().fill(fluid, FluidAction.EXECUTE);
        });
    }

    /** The base's saved state in a scene. This clears its input tank, so fill that afterwards. */
    private static void towerState(CreateSceneBuilder scene, Selection base, int levels, float levelBonus) {
        scene.world().modifyBlockEntityNBT(base, DistillationColumnBlockEntity.class, nbt -> {
            nbt.putInt("Levels", levels);
            nbt.putFloat("LevelBonus", levelBonus);
            nbt.putBoolean("Running", true);
        });
    }

    public static void distillationColumn(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("distillation_column", "Fractional Distillation with the Distillation Column");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.55f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(2, 1, 2);
        BlockPos basePos = util.grid().at(2, 2, 2);
        BlockPos inTank = util.grid().at(2, 1, 4);
        BlockPos tarTank = util.grid().at(4, 1, 2);
        BlockPos oilTank = util.grid().at(0, 1, 2);
        BlockPos flarePos = util.grid().at(2, 1, 0);
        // Tower level k sits at y = k + 2.
        BlockPos level1 = util.grid().at(2, 3, 2);
        BlockPos level2 = util.grid().at(2, 4, 2);
        BlockPos level3 = util.grid().at(2, 5, 2);
        BlockPos level5 = util.grid().at(2, 7, 2);
        BlockPos level6 = util.grid().at(2, 8, 2);
        BlockPos level8 = util.grid().at(2, 10, 2);
        Selection burner = util.select().position(burnerPos);
        Selection base = util.select().position(basePos);
        Selection feed = util.select().fromTo(2, 1, 3, 2, 2, 3).add(util.select().position(inTank));
        Selection lowLevels = util.select().fromTo(2, 3, 2, 2, 6, 2);
        Selection highLevels = util.select().fromTo(2, 7, 2, 2, 10, 2);
        Selection out1 = util.select().fromTo(3, 3, 2, 4, 3, 2).add(util.select().fromTo(4, 1, 2, 4, 2, 2));
        Selection out2 = util.select().fromTo(0, 1, 2, 1, 5, 2);
        Selection out3 = util.select().fromTo(2, 1, 0, 2, 10, 1);

        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.world().showSection(base, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(basePos))
            .text("The Distillation Column's base reads the heat of the block below it. Most recipes want a lit Blaze Burner or better. Fluid comes in by pipe.");
        scene.idle(110);

        scene.world().showSection(feed, Direction.NORTH);
        fill(scene, inTank, new FluidStack(WorkshopFluids.CREOSOTE.source().get(), 4000));
        scene.idle(15);
        scene.world().showSection(lowLevels, Direction.DOWN);
        towerState(scene, base, 4, 0);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(level2))
            .text("Distillation Segments stacked on the base are its levels, up to 8. Each holds 4,000 mB that only pipes can drain. Every recipe names the level each of its fractions condenses at.");
        scene.idle(120);

        fillLevel(scene, level1, new FluidStack(IndustryFluids.TAR.source().get(), 1000));
        fillLevel(scene, level2, new FluidStack(IndustryFluids.FUEL_OIL.source().get(), 800));
        fillLevel(scene, level3, new FluidStack(KineticTier.GEAR_OIL.source().get(), 800));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(util.grid().at(2, 6, 2)))
            .text("A short tower loses fractions. With 4 levels, Creosote still gives Tar (level 1), Fuel Oil (2) and Gear Oil (3), and Paraffin Wax half the time (4 levels needed). Kerosene (5), Naphtha (6) and Fuel Gas (8) have no level to condense in and are lost.");
        scene.idle(140);

        scene.world().showSection(highLevels, Direction.DOWN);
        scene.idle(10);
        towerState(scene, base, 8, 0);
        fillLevel(scene, level5, new FluidStack(IndustryFluids.KEROSENE.source().get(), 480));
        fillLevel(scene, level6, new FluidStack(IndustryFluids.NAPHTHA.source().get(), 480));
        fillLevel(scene, level8, new FluidStack(IndustryFluids.FUEL_GAS.source().get(), 240));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(level8))
            .text("A full tower of 8 levels catches the lot. Per 1,000 mB of Creosote: Tar 250 (level 1), Fuel Oil 200 (2), Gear Oil 200 (3), Kerosene 120 (5), Naphtha 120 (6) and Fuel Gas 60 (8), plus Paraffin Wax half the time.");
        scene.idle(140);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(level8))
            .text("Reflux: every level above the highest one a recipe uses speeds it up by 15%%, up to 60%%. Creosote uses all 8, but Water into Distilled Water only needs level 1, so a tall tower distils it up to 60%% faster.");
        scene.idle(130);

        scene.world().showSection(out1, Direction.WEST);
        fill(scene, tarTank, new FluidStack(IndustryFluids.TAR.source().get(), 1200));
        scene.idle(10);
        scene.world().showSection(out2, Direction.EAST);
        fill(scene, oilTank, new FluidStack(KineticTier.GEAR_OIL.source().get(), 900));
        scene.idle(10);
        scene.overlay().showText(90)
            .placeNearTarget()
            .pointAt(util.vector().centerOf(util.grid().at(4, 3, 2)))
            .text("Pipe each level away to its own use. A run stalls when any output is full, so something has to take it.");
        scene.idle(100);

        scene.world().showSection(out3, Direction.SOUTH);
        scene.idle(15);
        scene.world().modifyBlock(flarePos, state -> state.setValue(FlareStackBlock.LIT, true), false);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(flarePos))
            .text("A Flare Stack burns away 50 mB a tick of whatever fuel is piped in (Creosote, Plant Oil, Biogas, Naphtha, Ethanol, Tar, Fuel Oil, Kerosene, Fuel Gas or Glycerin), so surplus never stalls the column. Here it takes the Fuel Gas of level 8. A redstone signal switches it off.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- (b2) Condensers, Draw-off Valves, cracking ----------------------------------------------------------------

    public static void distillationAdvanced(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("distillation_advanced", "Condensers, Draw-off Valves and Cracking");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.5f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos exchangerPos = util.grid().at(3, 1, 2);
        BlockPos basePos = util.grid().at(3, 2, 2);
        BlockPos valvePos = util.grid().at(3, 3, 2);
        BlockPos condenserPos = util.grid().at(3, 4, 2);
        BlockPos level2 = condenserPos;
        BlockPos level5 = util.grid().at(3, 7, 2);
        BlockPos level8 = util.grid().at(3, 10, 2);
        BlockPos fuelTank = util.grid().at(0, 1, 2);
        BlockPos creosoteTank = util.grid().at(3, 1, 4);
        BlockPos outTank = util.grid().at(4, 3, 2);
        BlockPos coolantTank = util.grid().at(3, 4, 0);
        Selection exchanger = util.select().position(exchangerPos);
        Selection fuelFeed = util.select().fromTo(0, 1, 2, 2, 1, 2);
        Selection base = util.select().position(basePos);
        Selection feed = util.select().fromTo(3, 1, 3, 3, 2, 3).add(util.select().position(creosoteTank));
        Selection tower = util.select().fromTo(3, 3, 2, 3, 10, 2);
        Selection coolant = util.select().fromTo(3, 1, 0, 3, 4, 1);
        Selection valveOut = util.select().fromTo(4, 1, 2, 4, 3, 2);

        scene.idle(5);
        scene.world().showSection(exchanger, Direction.DOWN);
        scene.world().showSection(fuelFeed, Direction.EAST);
        fill(scene, fuelTank, new FluidStack(IndustryFluids.FUEL_OIL.source().get(), 4000));
        scene.idle(10);
        scene.world().modifyBlock(exchangerPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.KINDLED), false);
        scene.world().showSection(base, Direction.DOWN);
        scene.world().showSection(feed, Direction.NORTH);
        fill(scene, creosoteTank, new FluidStack(WorkshopFluids.CREOSOTE.source().get(), 4000));
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(exchangerPos))
            .text("This column stands on a Heat Exchanger burning Fuel Oil, which gives Heated. The exchanger only burns while the column above is working.");
        scene.idle(120);

        scene.world().showSection(tower, Direction.DOWN);
        scene.idle(10);
        towerState(scene, base, 8, 0);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(valvePos))
            .text("Two new kinds of level count in a tower like any Distillation Segment: the Draw-off Valve Segment (level 1 here) and the Condenser Segment (level 2).");
        scene.idle(120);

        scene.world().showSection(coolant, Direction.SOUTH);
        fill(scene, coolantTank, new FluidStack(IndustryFluids.COOLANT.source().get(), 4000));
        scene.idle(15);
        scene.world().modifyBlockEntity(condenserPos, DistillationCondenserBlockEntity.class,
            be -> be.coolantTank().fill(new FluidStack(IndustryFluids.COOLANT.source().get(), 1000), FluidAction.EXECUTE));
        towerState(scene, base, 8, .25f);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().topOf(condenserPos))
            .text("A Condenser Segment is a level with its own 1,000 mB Coolant tank. While it holds Coolant, the whole tower runs 25%% faster, using 5 mB per run. Level bonuses cap at +50%%, so two Condensers are all that count.");
        scene.idle(140);

        fillLevel(scene, valvePos, new FluidStack(IndustryFluids.TAR.source().get(), 3000));
        scene.world().showSection(valveOut, Direction.WEST);
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(valvePos, Direction.EAST))
            .text("A Draw-off Valve Segment is a level with a valve on its front. In Push mode, the default, it moves its fraction straight into the tank or machine in front of it, up to 100 mB a tick.");
        scene.idle(40);
        emptyLevel(scene, valvePos);
        fill(scene, outTank, new FluidStack(IndustryFluids.TAR.source().get(), 3000));
        scene.idle(80);

        scene.overlay().showScrollInput(util.vector().blockSurface(valvePos, Direction.EAST), Direction.EAST, 50);
        scene.idle(30);
        scene.world().modifyBlockEntity(valvePos, DrawOffValveBlockEntity.class,
            be -> be.getBehaviour(ScrollValueBehaviour.TYPE).setValue(1));
        fillLevel(scene, valvePos, new FluidStack(IndustryFluids.TAR.source().get(), 2000));
        scene.idle(25);
        emptyLevel(scene, valvePos);
        scene.world().modifyBlockEntity(basePos, DistillationColumnBlockEntity.class,
            be -> be.input.fill(new FluidStack(IndustryFluids.TAR.source().get(), 2000), FluidAction.EXECUTE));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(basePos))
            .text("Scroll the valve to change its mode. Reflux sends the fraction back into the base's input tank, 100 mB a tick: Tar can go round again to be cracked.");
        scene.idle(130);

        scene.world().modifyBlockEntity(valvePos, DrawOffValveBlockEntity.class,
            be -> be.getBehaviour(ScrollValueBehaviour.TYPE).setValue(2));
        fillLevel(scene, valvePos, new FluidStack(IndustryFluids.TAR.source().get(), 1000));
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(valvePos, Direction.EAST))
            .text("Vent destroys up to 50 mB a tick, with a little smoke, like a Flare Stack: a level nobody wants never stalls the tower. A redstone signal pauses the valve in every mode.");
        scene.idle(60);
        emptyLevel(scene, valvePos);
        scene.idle(60);

        swapTank(scene, fuelTank, new FluidStack(IndustryFluids.FUEL_GAS.source().get(), 4000));
        scene.world().modifyBlock(exchangerPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.SEETHING), false);
        fillLevel(scene, level2, new FluidStack(IndustryFluids.FUEL_OIL.source().get(), 800));
        fillLevel(scene, level5, new FluidStack(IndustryFluids.KEROSENE.source().get(), 400));
        fillLevel(scene, level8, new FluidStack(IndustryFluids.FUEL_GAS.source().get(), 400));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(exchangerPos))
            .text("Cracking needs Superheated heat. A Heat Exchanger burning Fuel Gas gives it, 30 mB per 60 ticks of work, and only while the column above is working. Tar cracks into Fuel Oil, Kerosene and Fuel Gas.");
        scene.idle(140);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(level8))
            .text("Fuel Oil (Superheated) cracks into Kerosene, Naphtha and Fuel Gas, and Naphtha (Ultra heat) into Tar and Fuel Gas. Fuel Gas comes out at level 8, so a cracking tower needs all 8 levels.");
        scene.idle(130);

        scene.world().setBlock(basePos, CompressedDistillation.COLUMN.get().defaultBlockState(), true);
        scene.world().setBlocks(util.select().fromTo(3, 5, 2, 3, 9, 2),
            CompressedDistillation.SEGMENT.get().defaultBlockState().setValue(DistillationSegmentBlock.SHAPE, DistillationSegmentBlock.Shape.MIDDLE), true);
        scene.world().setBlock(level8,
            CompressedDistillation.SEGMENT.get().defaultBlockState().setValue(DistillationSegmentBlock.SHAPE, DistillationSegmentBlock.Shape.TOP), true);
        scene.idle(10);
        towerState(scene, base, 8, .25f);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(basePos))
            .text("The Compressed Distillation Column works twice as fast, up to 16 runs a cycle, with 32,000 mB tanks. Only Compressed Segments (plus Condensers and Valves) count as its levels.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- (c) Hardened Steel -----------------------------------------------------------------------------------------

    public static void hardenedSteel(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("hardened_steel", "Quenching Hardened Steel");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos burnerPos = util.grid().at(6, 1, 2);
        BlockPos chillerPos = util.grid().at(1, 1, 2);
        Selection fan = util.select().fromTo(7, 1, 2, 8, 1, 2);
        Selection burner = util.select().position(burnerPos);
        Selection chiller = util.select().fromTo(1, 0, 2, 1, 1, 2);
        Vec3 itemVec = util.vector().centerOf(util.grid().at(4, 1, 2));

        scene.idle(5);
        scene.world().showSection(fan, Direction.WEST);
        scene.world().setKineticSpeed(fan, -64);
        scene.idle(10);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(20);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(burnerPos))
            .text("An Encased Fan blowing through an Ultra-heated Extreme Blaze Burner is a Bulk Fluxing setup. Only Ultra heat will do: a plain Blaze Burner is not hot enough.");
        scene.idle(120);

        ElementLink<EntityElement> sheet = scene.world().createItemEntity(util.vector().centerOf(util.grid().at(5, 3, 2)),
            util.vector().of(0, .1, 0), new ItemStack(CreateEvenMoreRecipes.STEEL_SHEET.get()));
        scene.idle(15);
        scene.world().modifyEntity(sheet, e -> e.setDeltaMovement(-.2f, 0, 0));
        scene.overlay().showControls(itemVec, Pointing.DOWN, 30).withItem(new ItemStack(CreateEvenMoreRecipes.STEEL_SHEET.get()));
        scene.idle(45);
        scene.world().modifyEntities(ItemEntity.class, ie -> ie.setItem(new ItemStack(Chillers.RED_HOT_STEEL_SHEET.get())));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(itemVec)
            .text("A Steel Sheet in that air flow comes out as a Red-hot Steel Sheet. It can't be smelted or cast: it has to be quenched. Bulk Freezing would only cool it back into plain steel.");
        scene.idle(120);
        scene.world().modifyEntities(ItemEntity.class, ie -> ie.discard());

        scene.world().showSection(chiller, Direction.DOWN);
        scene.world().setKineticSpeed(chiller, 16);
        scene.idle(20);
        scene.overlay().showControls(util.vector().topOf(chillerPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Chillers.RED_HOT_STEEL_SHEET.get()));
        scene.idle(35);
        scene.overlay().showControls(util.vector().topOf(chillerPos), Pointing.DOWN, 40).rightClick()
            .withItem(canister(new FluidStack(IndustryFluids.COOLANT.source().get(), 1000)));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().topOf(chillerPos))
            .text("The Cryo Chiller quenches the sheet in 100 mB of Coolant. Pipe the Coolant in or fill it from a Fluid Canister.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(chillerPos), Pointing.DOWN, 60)
            .withItem(new ItemStack(Industry.HARDENED_STEEL_SHEET.get()));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(chillerPos))
            .text("The result is a Hardened Steel Sheet. The Pressure Forge turns it into Hardened Steel Gears, which the top mechanisms need.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- (d) Salvager and Enchantment Extractor ---------------------------------------------------------------------

    public static void salvager(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("salvager_extractor", "Salvaging Gear and Extracting Enchantments");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos extractorPos = util.grid().at(1, 1, 2);
        BlockPos salvagerPos = util.grid().at(5, 1, 2);
        Selection extractor = util.select().fromTo(1, 0, 2, 1, 1, 2);
        Selection salvager = util.select().fromTo(5, 0, 2, 5, 1, 2);

        HolderLookup.Provider lookup = scene.world().getHolderLookupProvider();
        var enchantments = lookup.lookupOrThrow(Registries.ENCHANTMENT);
        ItemStack pickaxe = new ItemStack(Items.IRON_PICKAXE);
        pickaxe.enchant(enchantments.getOrThrow(Enchantments.EFFICIENCY), 4);
        ItemStack book = EnchantedBookItem.createForEnchantment(
            new EnchantmentInstance(enchantments.getOrThrow(Enchantments.EFFICIENCY), 4));

        scene.idle(5);
        scene.world().showSection(extractor, Direction.DOWN);
        scene.world().setKineticSpeed(extractor, 64);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(extractorPos), Pointing.DOWN, 30).rightClick().withItem(pickaxe);
        scene.idle(35);
        scene.overlay().showControls(util.vector().topOf(extractorPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.BOOK));
        scene.idle(35);
        scene.overlay().showControls(util.vector().topOf(extractorPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.LAPIS_LAZULI));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(extractorPos))
            .text("The Enchantment Extractor moves every enchantment of an item onto an Enchanted Book. Each enchantment takes one Book and one Lapis Lazuli. Curses stay on the item.");
        scene.idle(130);
        scene.overlay().showControls(util.vector().topOf(extractorPos), Pointing.DOWN, 50).withItem(book);
        scene.overlay().showText(90)
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(extractorPos))
            .text("The levels are kept. The pickaxe comes back bare, ready to be taken apart.");
        scene.idle(100);

        scene.world().showSection(salvager, Direction.DOWN);
        scene.world().setKineticSpeed(salvager, 32);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(salvagerPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Items.IRON_PICKAXE));
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(salvagerPos))
            .text("The Salvager breaks tools, armor and other equipment into raw materials: an iron pickaxe gives 20 iron nuggets and sticks. Enchantments are destroyed, so extract them first.");
        scene.idle(130);
        scene.overlay().showControls(util.vector().topOf(salvagerPos), Pointing.DOWN, 50)
            .withItem(new ItemStack(Items.IRON_NUGGET, 10));
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(salvagerPos))
            .text("A worn item returns less: every result scales with the durability left. The Compressed Salvager takes 9 items at once and salvages every slot each cycle.");
        scene.idle(120);
        scene.markAsFinished();
    }

    // ---- (e) Pressure Forge and Mechanism Fabricator ---------------------------------------------------------------

    public static void pressureForge(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("pressure_forge", "Forging Parts and Fabricating Mechanisms");
        scene.configureBasePlate(0, 0, 8);
        scene.scaleSceneView(.75f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos forgePos = util.grid().at(2, 2, 2);
        BlockPos fabricatorPos = util.grid().at(5, 1, 2);
        BlockPos tankPos = util.grid().at(7, 1, 2);
        Selection burner = util.select().position(2, 1, 2);
        Selection forge = util.select().position(forgePos);
        Selection drive = util.select().fromTo(2, 3, 2, 2, 4, 2);
        Selection fabricator = util.select().fromTo(5, 0, 2, 5, 1, 2);
        Selection feed = util.select().fromTo(6, 1, 2, 7, 1, 2);

        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(forge, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(drive, Direction.DOWN);
        scene.world().setKineticSpeed(drive.add(forge), 64);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(forgePos))
            .text("The Pressure Forge is turned from above and only works on an Ultra-heated Extreme Blaze Burner directly below it. Without Ultra heat it just waits.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(forgePos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Industry.HARDENED_STEEL_SHEET.get(), 2));
        scene.idle(35);
        scene.overlay().showControls(util.vector().topOf(forgePos), Pointing.DOWN, 50)
            .withItem(new ItemStack(Industry.HARDENED_STEEL_GEAR.get()));
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(forgePos))
            .text("Two Hardened Steel Sheets forge into a Hardened Steel Gear. A Steel Gear and one sheet also work.");
        scene.idle(110);
        scene.overlay().showControls(util.vector().topOf(forgePos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Blazesteel.INGOT.get()));
        scene.idle(35);
        scene.overlay().showControls(util.vector().topOf(forgePos), Pointing.DOWN, 50)
            .withItem(new ItemStack(Industry.BLAZESTEEL_ROD.get(), 2));
        scene.overlay().showText(100)
            .placeNearTarget()
            .pointAt(util.vector().topOf(forgePos))
            .text("A Blazesteel Ingot forges into two Blazesteel Rods.");
        scene.idle(110);

        scene.world().showSection(fabricator, Direction.DOWN);
        scene.world().setKineticSpeed(fabricator, 64);
        scene.world().showSection(feed, Direction.WEST);
        fill(scene, tankPos, new FluidStack(Blazesteel.MOLTEN_BLAZE.source().get(), 2000));
        scene.idle(20);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(fabricatorPos))
            .text("The Mechanism Fabricator builds a mechanism in one step from about half the parts of its sequenced assembly. It still needs the lower mechanism as a base.");
        scene.idle(120);
        scene.overlay().showControls(util.vector().topOf(fabricatorPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(CreateEvenMoreRecipes.PARALLEL_MECHANISM.get()));
        scene.idle(35);
        scene.overlay().showControls(util.vector().topOf(fabricatorPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Industry.HARDENED_STEEL_GEAR.get()));
        scene.idle(35);
        scene.overlay().showControls(util.vector().topOf(fabricatorPos), Pointing.DOWN, 30).rightClick()
            .withItem(new ItemStack(Industry.BLAZESTEEL_ROD.get()));
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().topOf(fabricatorPos))
            .text("The top tiers also take a Hardened Steel Gear and a Blazesteel Rod, plus Molten Blaze piped in. Here a Parallel Mechanism becomes a Network Mechanism.");
        scene.idle(120);
        scene.overlay().showControls(util.vector().topOf(fabricatorPos), Pointing.DOWN, 60)
            .withItem(new ItemStack(NetworkTier.NETWORK_MECHANISM.get()));
        scene.idle(70);
        scene.markAsFinished();
    }
}

package com.more_recipes.even_more_recipes.redstone.ponder.scenes;

import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.HeatSceneKit.retortData;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.HeatSceneKit.retortSlots;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.HeatSceneKit.retortTank;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.HeatSceneKit.setTank;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.HeatSceneKit.stillState;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.HeatSceneKit.stove;
import static com.more_recipes.even_more_recipes.redstone.ponder.scenes.HeatSceneKit.stillTanks;

import com.more_recipes.even_more_recipes.foundry.pyrometer.PyrometerBlock;
import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.more_recipes.even_more_recipes.redstone.ponder.RedstonePonderTags;
import com.more_recipes.even_more_recipes.redstone.still.MercuryStillBlock;
import com.more_recipes.even_more_recipes.workshop.coke_oven.CokeOvens;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Redstone Synthesis heat scenes: Cinnabar Retort, Mercury Still and the tiers of both. Structures:
 * {@code tools/ponder/redstone_heat.py} ({@code assets/createevenmorerecipes/ponder/redstone/<name>.nbt}); text: inline
 * literals numbered by {@code tools/gen_ponder_lang.py}. Numbers come from {@code CinnabarRetortBlockEntity} (600 / 950 /
 * 1150, x1.5 above 1100, 1600 ticks a Coke), {@code MercuryStillBlockEntity} (x1.5 Superheated) and the
 * {@code retorting} / {@code quicksilver_refining} recipes. Scenes are registered on every tier id; ids of tiers that
 * do not exist are harmless.
 */
public final class HeatScenes {

    private HeatScenes() {}

    private static final ResourceLocation TAG = RedstonePonderTags.REDSTONE_SYNTHESIS;

    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("cinnabar_retort"), id("compressed_cinnabar_retort"), id("parallel_cinnabar_retort"),
                id("routed_cinnabar_retort"), id("purified_cinnabar"))
            .addStoryBoard("redstone/cinnabar_retort", HeatScenes::cinnabarRetort, TAG);
        helper.forComponents(id("mercury_still"), id("compressed_mercury_still"), id("parallel_mercury_still"),
                id("routed_mercury_still"), id("refined_quicksilver"))
            .addStoryBoard("redstone/mercury_still", HeatScenes::mercuryStill, TAG);
        helper.forComponents(id("cinnabar_retort"), id("compressed_cinnabar_retort"), id("parallel_cinnabar_retort"),
                id("routed_cinnabar_retort"), id("mercury_still"), id("compressed_mercury_still"),
                id("parallel_mercury_still"), id("routed_mercury_still"))
            .addStoryBoard("redstone/heat_tiers", HeatScenes::heatTiers, TAG);
    }

    private static ItemStack coke(int count) {
        return new ItemStack(CokeOvens.COKE.get(), count);
    }

    private static ItemStack cinnabar(int count) {
        return RedstoneSynthesis.PURIFIED_CINNABAR.toStack(count);
    }

    private static FluidStack quicksilver(int amount) {
        return new FluidStack(RedstoneSynthesis.QUICKSILVER.source().get(), amount);
    }

    private static FluidStack refined(int amount) {
        return new FluidStack(RedstoneSynthesis.REFINED_QUICKSILVER.source().get(), amount);
    }

    private static FluidStack spent(int amount) {
        return new FluidStack(RedstoneSynthesis.SPENT_QUICKSILVER.source().get(), amount);
    }

    // ---- Cinnabar Retort -----------------------------------------------------------------------------------------

    public static void cinnabarRetort(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("redstone/cinnabar_retort", "Roasting Cinnabar");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos retortPos = util.grid().at(4, 1, 4);
        BlockPos stovePos = util.grid().at(5, 1, 4);
        BlockPos pyrometerPos = util.grid().at(4, 2, 4);
        BlockPos leverPos = util.grid().at(4, 1, 5);
        Selection retort = util.select().position(retortPos);
        Selection bellowsRig = util.select().fromTo(2, 1, 4, 3, 1, 4);
        Selection stove = util.select().position(stovePos);
        Selection stoveRig = util.select().fromTo(6, 1, 4, 7, 1, 4);
        Selection pyrometer = util.select().position(pyrometerPos);
        Selection lever = util.select().position(leverPos);

        scene.idle(5);
        scene.world().showSection(retort, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(retortPos, Direction.NORTH))
            .text("The Cinnabar Retort roasts Purified Cinnabar into Quicksilver and Sulfur. It needs 800°C and a Coke for fuel, and it runs on no stress at all.");
        scene.idle(130);

        scene.overlay().showControls(util.vector().topOf(retortPos), Pointing.DOWN, 40).rightClick()
            .withItem(cinnabar(5));
        scene.idle(15);
        retortSlots(scene, retortPos, cinnabar(5), ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY);
        scene.idle(5);
        scene.overlay().showControls(util.vector().topOf(retortPos), Pointing.DOWN, 40).rightClick()
            .withItem(coke(8));
        scene.idle(15);
        retortSlots(scene, retortPos, cinnabar(5), coke(8), ItemStack.EMPTY, ItemStack.EMPTY);
        scene.world().modifyBlock(retortPos, state -> state.setValue(BlockStateProperties.LIT, true), false);
        retortData(scene, retortPos, 600, 600, 1600, 0, 200, 800, false, false);
        scene.world().showSection(pyrometer, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(retortPos, Direction.NORTH))
            .text("Five Purified Cinnabar go in the input slots and a Coke in the fuel slot, by hand, hopper, funnel or Mechanical Arm. One Coke burns for 1600 ticks. With no air the retort only reaches 600°C: too cold, because 800°C is needed.");
        scene.idle(140);

        scene.overlay().showText(120)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pyrometerPos, Direction.NORTH))
            .text("A Pyrometer on any side reads the temperature, here still in the Warm band. It works on the retort just as it does on a Blast Furnace.");
        scene.idle(130);

        scene.world().showSection(bellowsRig, Direction.EAST);
        scene.idle(10);
        scene.world().setKineticSpeed(bellowsRig, 256);
        scene.effects().rotationSpeedIndicator(util.grid().at(2, 1, 4));
        scene.idle(10);
        retortData(scene, retortPos, 950, 950, 1500, 40, 200, 800, true, false);
        scene.world().modifyBlock(pyrometerPos, state -> state.setValue(PyrometerBlock.BAND, 2), false);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(util.grid().at(3, 1, 4), Direction.NORTH))
            .text("A Bellows blowing into a side brings it to 950°C, Hot. Now it is hot enough, and the 200 tick roast begins.");
        scene.idle(140);

        scene.world().showSection(stove, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(stoveRig, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(stoveRig, 256);
        stove(scene, stovePos, true);
        retortData(scene, retortPos, 1150, 1150, 1400, 90, 200, 800, true, true);
        scene.world().modifyBlock(pyrometerPos, state -> state.setValue(PyrometerBlock.BAND, 3), false);
        scene.effects().indicateSuccess(retortPos);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(stovePos, Direction.NORTH))
            .text("A Hot Blast Stove blowing into the retort pushes it to 1150°C, Blasting. Above 1100°C the roast runs 1.5 times as fast: 133 ticks instead of 200.");
        scene.idle(150);

        retortSlots(scene, retortPos, ItemStack.EMPTY, coke(7), RedstoneSynthesis.SULFUR.toStack(), ItemStack.EMPTY);
        retortTank(scene, retortPos, quicksilver(1000));
        retortData(scene, retortPos, 1150, 1150, 1300, 0, 0, 0, true, true);
        scene.effects().indicateSuccess(retortPos);
        scene.idle(10);
        scene.overlay().showControls(util.vector().blockSurface(retortPos, Direction.NORTH), Pointing.DOWN, 50)
            .withItem(RedstoneSynthesis.SULFUR.toStack());
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(retortPos, Direction.NORTH))
            .text("The five Cinnabar give 1000 mB of Quicksilver in the retort's 4,000 mB tank, which any pipe drains from every side, and a Sulfur in the output slots below. Take it with an empty hand, a funnel or a Mechanical Arm.");
        scene.idle(140);

        scene.world().showSection(lever, Direction.SOUTH);
        scene.idle(10);
        scene.world().modifyBlock(leverPos, state -> state.setValue(BlockStateProperties.POWERED, true), false);
        scene.effects().indicateRedstone(leverPos);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(leverPos, Direction.SOUTH))
            .text("A redstone signal stops the retort from lighting a new Coke. A Coke already burning finishes, so a signal never wastes fuel. An idle retort with nothing to roast never lights one either.");
        scene.idle(140);
        scene.markAsFinished();
    }

    // ---- Mercury Still -------------------------------------------------------------------------------------------

    public static void mercuryStill(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("redstone/mercury_still", "Refining Quicksilver");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos stillPos = util.grid().at(5, 2, 3);
        BlockPos burnerPos = util.grid().at(5, 1, 3);
        BlockPos inTankPos = util.grid().at(1, 2, 3);
        BlockPos outTankPos = util.grid().at(7, 2, 3);
        Selection burner = util.select().position(burnerPos);
        Selection still = util.select().position(stillPos);
        Selection inRig = util.select().fromTo(1, 1, 3, 4, 2, 3);
        Selection outRig = util.select().fromTo(6, 1, 3, 7, 2, 3);

        scene.idle(5);
        scene.world().showSection(burner, Direction.DOWN);
        scene.idle(6);
        scene.world().showSection(still, Direction.DOWN);
        scene.idle(12);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(stillPos, Direction.NORTH))
            .text("The Mercury Still refines Quicksilver. It needs a Blaze Burner under it and no stress. A Kindled burner or better is Heated, which is all its recipes ask for.");
        scene.idle(140);

        scene.world().showSection(inRig, Direction.EAST);
        scene.idle(10);
        setTank(scene, inTankPos, quicksilver(2000));
        stillTanks(scene, stillPos, quicksilver(1000), FluidStack.EMPTY);
        stillState(scene, stillPos, true, HeatLevel.KINDLED, 100, 200);
        scene.world().modifyBlock(stillPos, state -> state.setValue(MercuryStillBlock.DISTILLING, true), false);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(stillPos, Direction.WEST))
            .text("Pipe Quicksilver in, for example from a Cinnabar Retort. 1000 mB take 200 ticks on a Kindled burner and become 1000 mB of Refined Quicksilver. The Still holds 2,000 mB in and 2,000 mB out.");
        scene.idle(140);

        scene.world().showSection(outRig, Direction.WEST);
        scene.idle(10);
        stillTanks(scene, stillPos, FluidStack.EMPTY, refined(1000));
        stillState(scene, stillPos, false, HeatLevel.KINDLED, 0, 0);
        scene.world().modifyBlock(stillPos, state -> state.setValue(MercuryStillBlock.DISTILLING, false), false);
        setTank(scene, inTankPos, quicksilver(1000));
        setTank(scene, outTankPos, refined(1000));
        scene.effects().indicateSuccess(stillPos);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(stillPos, Direction.EAST))
            .text("Pipes only fill the input tank and only drain the output tank, so the Refined Quicksilver flows out by itself. If the output is full, the Still waits with its progress kept. A comparator reads the output tank.");
        scene.idle(140);

        scene.world().modifyBlock(burnerPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.SEETHING), false);
        stillTanks(scene, stillPos, quicksilver(1000), FluidStack.EMPTY);
        stillState(scene, stillPos, true, HeatLevel.SEETHING, 60, 200);
        scene.world().modifyBlock(stillPos, state -> state.setValue(MercuryStillBlock.DISTILLING, true), false);
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("On a Seething, Superheated burner the Still runs 1.5 times as fast: about 133 ticks instead of 200. The result is the same.");
        scene.idle(140);

        stillTanks(scene, stillPos, FluidStack.EMPTY, refined(1000));
        stillState(scene, stillPos, false, HeatLevel.SEETHING, 0, 0);
        scene.world().modifyBlock(stillPos, state -> state.setValue(MercuryStillBlock.DISTILLING, false), false);
        setTank(scene, inTankPos, spent(1000));
        scene.idle(10);
        stillTanks(scene, stillPos, spent(1000), FluidStack.EMPTY);
        stillState(scene, stillPos, true, HeatLevel.SEETHING, 30, 300);
        scene.world().modifyBlock(stillPos, state -> state.setValue(MercuryStillBlock.DISTILLING, true), false);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(stillPos, Direction.WEST))
            .text("Spent Quicksilver, left behind by the Stabilizing Bath, can be refined again. 1000 mB give only 900 mB of Refined Quicksilver and take 300 ticks, so every trip through the bath wears the Quicksilver down a little.");
        scene.idle(150);
        scene.markAsFinished();
    }

    // ---- Tiers ---------------------------------------------------------------------------------------------------

    public static void heatTiers(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("redstone/heat_tiers", "Retort and Still Tiers");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos retortPos = util.grid().at(2, 1, 3);
        BlockPos burnerPos = util.grid().at(6, 1, 3);
        BlockPos stillPos = util.grid().at(6, 2, 3);
        Selection retort = util.select().position(retortPos);
        Selection still = util.select().fromTo(6, 1, 3, 6, 2, 3);

        scene.idle(5);
        scene.world().showSection(retort, Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(still, Direction.DOWN);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(retortPos, Direction.NORTH))
            .text("The Retort and the Still come in the same tiers as Create's machines: Compressed, Parallel and Routed. They keep their rules: same temperatures, same recipes, same Coke and the same burner.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(retortPos, Direction.NORTH))
            .text("A Compressed machine is twice as fast and runs up to 4 recipes in one cycle, as long as the ingredients, the output slots and the tank have room for all of them.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(stillPos, Direction.NORTH))
            .text("Parallel machines work three in a row: the master takes the heat or the Coke, and the others share its temperature or its burner. Feed the master and the rest follow it. A Routed Retort sends packages down each lane's route; a Routed Still lets you wrench one face of each still as its only drain side.");
        scene.idle(140);
        scene.markAsFinished();
    }
}

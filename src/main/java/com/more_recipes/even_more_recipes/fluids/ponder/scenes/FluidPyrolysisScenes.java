package com.more_recipes.even_more_recipes.fluids.ponder.scenes;

import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.mb;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.setTank;
import static com.more_recipes.even_more_recipes.fluids.ponder.scenes.FluidSceneKit.stack;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;
import com.more_recipes.even_more_recipes.fluids.ponder.FluidPonderTags;
import com.more_recipes.even_more_recipes.fluids.pyrolysis.PyrolysisRetortBlockEntity;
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
import net.minecraft.world.item.Items;

/**
 * The Cast Iron Pyrolysis Retort. Structure: {@code tools/ponder/fluids_a.py} ({@code ponder/fluids/pyrolysis_retort.nbt});
 * numbers from {@code PyrolysisRetortBlockEntity} and the {@code pyrolysis} recipes. The Retort has no renderer, so its
 * items and tanks cannot be seen: the scene sets them by hand and shows the outputs in the piped tanks.
 */
public final class FluidPyrolysisScenes {

    private FluidPyrolysisScenes() {}

    private static final ResourceLocation FLUIDS = FluidPonderTags.FLUIDS;

    /** Called from {@code FluidPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("pyrolysis_retort"), id("compressed_pyrolysis_retort"))
            .addStoryBoard("fluids/pyrolysis_retort", FluidPyrolysisScenes::pyrolysisRetort, FLUIDS);
    }

    public static void pyrolysisRetort(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fluids/pyrolysis_retort", "Dry Distillation in the Pyrolysis Retort");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos retortPos = util.grid().at(3, 1, 2);
        BlockPos burnerPos = util.grid().at(3, 0, 2);
        BlockPos liquidTank = util.grid().at(5, 1, 2);
        BlockPos gasTank = util.grid().at(3, 1, 0);
        Selection retort = util.select().position(retortPos);
        Selection liquidOut = util.select().fromTo(4, 1, 2, 5, 1, 2);
        Selection gasOut = util.select().fromTo(3, 1, 0, 3, 1, 1);

        scene.idle(5);
        scene.world().showSection(retort, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(retortPos))
            .text("The Pyrolysis Retort heats things without air, a closed oven. It reads the heat of the block below, has 4 input slots, 9 output slots, a 4,000 mB tank for the liquid and a separate 4,000 mB tank for the gas, both drain only.");
        scene.idle(150);

        scene.overlay().showControls(util.vector().topOf(retortPos), Pointing.DOWN, 40).rightClick().withItem(new ItemStack(Items.OAK_LOG, 8));
        scene.world().modifyBlockEntity(retortPos, PyrolysisRetortBlockEntity.class, be -> be.inputInv.setStackInSlot(0, new ItemStack(Items.OAK_LOG, 8)));
        scene.idle(20);
        scene.world().showSection(liquidOut, Direction.WEST);
        scene.world().showSection(gasOut, Direction.SOUTH);
        scene.world().modifyBlockEntity(retortPos, PyrolysisRetortBlockEntity.class, be -> be.inputInv.setStackInSlot(0, new ItemStack(Items.OAK_LOG, 7)));
        setTank(scene, liquidTank, mb(ExpansionFluids.PYROLIGNEOUS_ACID, 250));
        setTank(scene, gasTank, mb(ExpansionFluids.WOOD_GAS, 250));
        scene.effects().indicateSuccess(retortPos);
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.OUTPUT)
            .pointAt(util.vector().topOf(liquidTank))
            .text("A log on a lit Blaze Burner (Heated) takes 200 ticks to become a Charcoal, 250 mB of Pyroligneous Acid and 250 mB of Wood Gas. The gas goes to its own pipe: keep it in a pressure-rated tank.");
        scene.idle(150);

        scene.world().modifyBlock(burnerPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.SEETHING), false);
        scene.world().modifyBlockEntity(retortPos, PyrolysisRetortBlockEntity.class, be -> be.inputInv.setStackInSlot(0, new ItemStack(Items.COAL, 4)));
        setTank(scene, liquidTank, mb(ExpansionFluids.COAL_TAR, 200));
        setTank(scene, gasTank, mb(ExpansionFluids.COAL_GAS, 300));
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().blockSurface(burnerPos, Direction.NORTH))
            .text("Coal needs Superheated heat, a Blaze Burner fed Blaze Cake: 200 ticks for a Coke, 200 mB of Coal Tar and 300 mB of Coal Gas. With less heat the Retort says it needs more and waits.");
        scene.idle(150);

        scene.world().modifyBlock(burnerPos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.KINDLED), false);
        scene.world().modifyBlockEntity(retortPos, PyrolysisRetortBlockEntity.class, be -> be.inputInv.setStackInSlot(0, stack("oil_shale", 4)));
        setTank(scene, liquidTank, mb(ExpansionFluids.SHALE_OIL, 250));
        setTank(scene, gasTank, net.neoforged.neoforge.fluids.FluidStack.EMPTY);
        scene.idle(10);
        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(retortPos))
            .text("Oil Shale (Heated, 200 ticks) gives Shale Ash and 250 mB of Shale Oil, a renewable oil. Two Bark Mulch give Biochar and 150 mB of Wood Gas in 160 ticks. Every run needs room for all its outputs, or it waits.");
        scene.idle(150);

        scene.overlay().showText(140)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(retortPos))
            .text("The liquids are raw feed for the Distillation Column. The Compressed Retort works twice as fast, runs 16 recipes at a time, and has 18 output slots and 32,000 mB tanks.");
        scene.idle(150);
        scene.markAsFinished();
    }
}

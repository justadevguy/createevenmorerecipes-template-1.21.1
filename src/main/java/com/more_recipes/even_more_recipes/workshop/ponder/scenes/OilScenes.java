package com.more_recipes.even_more_recipes.workshop.ponder.scenes;

import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity.State;
import com.more_recipes.even_more_recipes.workshop.oil_press.OilPresses;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Workshop scenes, group A (oil and fuel): Seed Oil Press, liquid Blaze Burner fuel, Bellows, Coke Oven, Treated Wood.
 * Structures: {@code tools/ponder/workshop_oil.py}. Text: inline literals, numbered by {@code tools/gen_ponder_lang.py}.
 * The Seed Oil Press scene is the reference for the other Workshop scenes (layout, pacing, how state is set by hand).
 */
public class OilScenes {

    // ---- Seed Oil Press -------------------------------------------------------------------------------------------

    public static void seedOilPress(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("seed_oil_press", "Pressing Plant Oil with the Seed Oil Press");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos pressPos = util.grid().at(1, 1, 2);
        BlockPos tankPos = util.grid().at(3, 1, 2);
        Selection motor = util.select().position(1, 0, 2);
        Selection press = util.select().position(pressPos);
        Selection pipe = util.select().position(2, 1, 2);
        Selection tank = util.select().position(tankPos);
        Selection kinetics = motor.copy().add(press);

        scene.idle(10);
        scene.world().showSection(press, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kinetics, 32);
        scene.overlay().showText(80)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("The Seed Oil Press squeezes seeds into Plant Oil. It is powered by a shaft from below.");
        scene.idle(90);

        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.WHEAT_SEEDS));
        scene.idle(10);
        WorkshopSceneKit.input(scene, pressPos, 0, new ItemStack(Items.WHEAT_SEEDS, 32));
        WorkshopSceneKit.machineState(scene, pressPos, State.RUNNING);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("Click it with seeds, drop them on top, or feed it with belts, funnels and arms. Each seed gives 50 mB of Plant Oil.");
        scene.idle(110);

        scene.world().showSection(pipe, Direction.WEST);
        scene.idle(5);
        scene.world().showSection(tank, Direction.DOWN);
        scene.idle(10);
        WorkshopSceneKit.tank(scene, tankPos, new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 1000));
        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().centerOf(2, 1, 2))
            .text("The oil collects in a 4,000 mB tank inside. Pipes drain it from any side but the bottom.");
        scene.idle(60);
        WorkshopSceneKit.tank(scene, tankPos, new FluidStack(WorkshopFluids.PLANT_OIL.source().get(), 1000));
        scene.idle(40);

        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.SUNFLOWER));
        scene.idle(10);
        WorkshopSceneKit.input(scene, pressPos, 0, new ItemStack(Items.SUNFLOWER, 8));
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("Sunflowers give 250 mB, and kelp 25 mB. Byproducts such as Green Dye wait in the output buffer.");
        scene.idle(80);
        WorkshopSceneKit.output(scene, pressPos, 0, new ItemStack(Items.GREEN_DYE, 3));
        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.LEFT, 40)
            .rightClick();
        scene.idle(10);
        scene.overlay().showControls(util.vector().blockSurface(pressPos, Direction.WEST), Pointing.RIGHT, 30)
            .withItem(new ItemStack(Items.GREEN_DYE));
        scene.overlay().showText(80)
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(pressPos, Direction.WEST))
            .text("Click with an empty hand to take them out, or pull them with funnels and arms.");
        scene.idle(90);

        scene.overlay().showText(90)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(pressPos))
            .text("Recipe times are counted at 16 RPM: faster shafts press faster. It needs 4 stress units per RPM.");
        scene.idle(100);

        scene.world().setBlock(pressPos, OilPresses.COMPRESSED_PRESS.block().get().defaultBlockState(), true);
        scene.world().setKineticSpeed(kinetics, 32);
        WorkshopSceneKit.machineState(scene, pressPos, State.RUNNING);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("The Compressed Seed Oil Press works twice as fast and up to 16 seeds per cycle, with a 32,000 mB tank and 18 output slots. It needs 8x the stress.");
        scene.idle(130);
        scene.markAsFinished();
    }
}

package com.more_recipes.even_more_recipes.fabrication.ponder.scenes;

import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressSceneKit.die;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressSceneKit.put;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressSceneKit.stroke;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressSceneKit.supply;
import static com.more_recipes.even_more_recipes.fabrication.ponder.scenes.PressSceneKit.worn;
import static com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder.id;

import java.util.List;

import com.more_recipes.even_more_recipes.fabrication.ponder.FabricationPonderTags;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingPresses;
import com.more_recipes.even_more_recipes.fabrication.stamping.StampingTiers;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fabrication scene for the Parallel and Routed Stamping Presses: three lanes over three Depots, one stroke for all of
 * them, the shared die, supply slot and filter, and the Routed tier's packages stamped inside the box. Structure
 * {@code fabrication_parallel_stamping_press} (written by {@code tools/ponder/fabrication_press.py}); the helpers are
 * the package-private {@link PressSceneKit}'s. Text: inline literals numbered by {@code tools/gen_ponder_lang.py}.
 * <p>
 * Nothing processes in Ponder, so the strokes and the results are scripted (as in {@link PressScenes}); the Routed
 * press replaces the Parallel one in the same spot, like the Trip Hammer tiers scene.
 */
public class ParallelPressScenes {

    /** Called from {@code FabricationPonderScenes.register}. */
    public static void register(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(id("parallel_stamping_press"), id("routed_stamping_press"))
            .addStoryBoard("fabrication_parallel_stamping_press", ParallelPressScenes::parallelPress,
                FabricationPonderTags.FABRICATION);
    }

    public static void parallelPress(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fabrication/parallel_stamping_press", "Parallel and Routed Stamping Presses");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos masterPos = util.grid().at(3, 3, 2);
        BlockPos laneLeft = util.grid().at(2, 1, 2);
        BlockPos laneMiddle = util.grid().at(3, 1, 2);
        BlockPos laneRight = util.grid().at(4, 1, 2);
        Selection depots = util.select().fromTo(2, 1, 2, 4, 1, 2);
        Selection support = util.select().fromTo(3, 1, 3, 3, 3, 3);
        Selection row = util.select().fromTo(2, 3, 2, 4, 3, 2);
        Selection kinetics = util.select().position(3, 3, 3).add(util.select().position(masterPos));
        scene.world().setKineticSpeed(kinetics, 0);
        die(scene, masterPos, new ItemStack(StampingPresses.FRAME_DIE.get()));

        scene.idle(10);
        scene.world().showSection(depots, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(support, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(row, Direction.DOWN);
        scene.world().setKineticSpeed(kinetics, 64);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(masterPos))
            .text("The Parallel Stamping Press is three Stamping Presses in a row across its shaft, each lane over its own belt or Depot. It needs a free block on each side for its lane parts and 24 stress units per RPM.");
        scene.idle(130);

        // One stroke, three lanes.
        put(scene, laneLeft, new ItemStack(Items.IRON_INGOT, 3));
        put(scene, laneMiddle, new ItemStack(Items.IRON_INGOT, 3));
        put(scene, laneRight, new ItemStack(Items.IRON_INGOT, 3));
        scene.idle(15);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(laneMiddle))
            .text("One shared stroke stamps every lane that has work, and each lane keeps its own strike count. With the Frame Die, each lane turns 3 Iron Ingots into 11 Iron Bars.");
        scene.idle(10);
        stroke(scene, masterPos);
        scene.idle(18);
        put(scene, laneLeft, new ItemStack(Items.IRON_BARS, 11));
        put(scene, laneMiddle, new ItemStack(Items.IRON_BARS, 11));
        put(scene, laneRight, new ItemStack(Items.IRON_BARS, 11));
        scene.effects().indicateSuccess(laneLeft);
        scene.effects().indicateSuccess(laneMiddle);
        scene.effects().indicateSuccess(laneRight);
        scene.idle(90);

        // Shared die and wear.
        scene.overlay().showControls(util.vector().topOf(masterPos), Pointing.DOWN, 60)
            .withItem(new ItemStack(StampingPresses.FRAME_DIE.get()));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(masterPos))
            .text("The die, the supply slot and the filter are shared by all three lanes and live on the middle press. Fit and take out dies there; the side faces belong to the lane parts, so click the top face to swap the supply slot.");
        scene.idle(130);
        scene.overlay().showControls(util.vector().topOf(masterPos), Pointing.DOWN, 60)
            .withItem(worn(StampingPresses.FRAME_DIE.get(), 3));
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(masterPos))
            .text("Every lane's run wears the die by 1 use, so the stroke above cost 3 of its 256 uses. Three lanes get through a die three times as fast.");
        scene.idle(120);

        // One supply slot, one stick per lane run.
        put(scene, laneLeft, ItemStack.EMPTY);
        put(scene, laneMiddle, ItemStack.EMPTY);
        put(scene, laneRight, ItemStack.EMPTY);
        die(scene, masterPos, new ItemStack(StampingPresses.RAIL_DIE.get()));
        supply(scene, masterPos, new ItemStack(Items.STICK, 8));
        scene.idle(10);
        put(scene, laneLeft, new ItemStack(Items.IRON_INGOT, 3));
        put(scene, laneMiddle, new ItemStack(Items.IRON_INGOT, 3));
        put(scene, laneRight, new ItemStack(Items.IRON_INGOT, 3));
        scene.overlay().showControls(util.vector().topOf(masterPos), Pointing.DOWN, 40).rightClick()
            .withItem(new ItemStack(Items.STICK, 8));
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(masterPos))
            .text("With the Rail Die, each lane's run takes its own Stick from the one shared supply slot: three runs use 3 Sticks and make 33 Rails.");
        scene.idle(20);
        stroke(scene, masterPos);
        scene.idle(18);
        put(scene, laneLeft, new ItemStack(Items.RAIL, 11));
        put(scene, laneMiddle, new ItemStack(Items.RAIL, 11));
        put(scene, laneRight, new ItemStack(Items.RAIL, 11));
        supply(scene, masterPos, new ItemStack(Items.STICK, 5));
        scene.effects().indicateSuccess(laneLeft);
        scene.effects().indicateSuccess(laneMiddle);
        scene.effects().indicateSuccess(laneRight);
        scene.idle(110);

        // The Routed tier.
        put(scene, laneLeft, ItemStack.EMPTY);
        put(scene, laneMiddle, ItemStack.EMPTY);
        put(scene, laneRight, ItemStack.EMPTY);
        BlockState routed = StampingTiers.ROUTED_STAMPING_PRESS.get().defaultBlockState()
            .setValue(HorizontalKineticBlock.HORIZONTAL_FACING, Direction.NORTH);
        scene.world().setBlock(masterPos, routed, true);
        scene.world().setKineticSpeed(kinetics, 64);
        die(scene, masterPos, new ItemStack(StampingPresses.FRAME_DIE.get()));
        scene.idle(15);
        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(2, 3, 2), Direction.WEST), Pointing.LEFT, 50).rightClick()
            .withItem(AllItems.WRENCH.asStack());
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().blockSurface(util.grid().at(2, 3, 2), Direction.WEST))
            .text("The Routed Stamping Press gives each lane a route. A wrench click on a side part sets that lane's route; the middle press sets the middle lane's. It needs 36 stress units per RPM.");
        scene.idle(130);

        ItemStack ingotsBox = PackageItem.containing(List.of(new ItemStack(Items.IRON_INGOT, 6)));
        PackageItem.addAddress(ingotsBox, "press");
        put(scene, laneLeft, ingotsBox);
        scene.idle(15);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(laneLeft))
            .text("A package the route accepts is stamped inside the box: 6 Iron Ingots make two runs of 3, wearing the die twice, and the package comes out holding 22 Iron Bars, sent on to the lane's output address. Lanes with no route treat packages like any other item.");
        scene.idle(10);
        stroke(scene, masterPos);
        scene.idle(18);
        ItemStack barsBox = PackageItem.containing(List.of(new ItemStack(Items.IRON_BARS, 22)));
        PackageItem.addAddress(barsBox, "done");
        put(scene, laneLeft, barsBox);
        scene.effects().indicateSuccess(laneLeft);
        scene.idle(120);
        scene.markAsFinished();
    }
}

package com.more_recipes.even_more_recipes.workshop.ponder.scenes;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Ponder scenes of the Supercompressed tier (Supercompressed plan, chat 4). One scene, shown on every Supercompressed
 * machine: the tier ladder, with a Compressed and a Supercompressed Millstone side by side. The text is qualitative (the
 * exact numbers are in each machine's tooltip and JEI page), so nothing hand-copied can drift. Structure:
 * {@code tools/ponder/supercompressed.py}.
 */
public class TierScenes {

    private static ItemStack stack(String path) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, path)));
    }

    public static void supercompressedTier(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("supercompressed_tier", "Supercompressed Machines");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos compressedPos = util.grid().at(1, 1, 3);
        BlockPos superPos = util.grid().at(5, 1, 3);
        Selection compressed = util.select().position(compressedPos);
        Selection upgraded = util.select().position(superPos);
        Selection kineticsLeft = util.select().position(1, 0, 3).add(compressed);
        Selection kineticsRight = util.select().position(5, 0, 3).add(upgraded);

        scene.idle(10);
        scene.world().showSection(compressed, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kineticsLeft, 32);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(compressedPos))
            .text("Most Compressed machines have a third tier above them: the Supercompressed machine. It is not a new machine but an upgrade of the Compressed one, and it works in the same place and with the same recipes.");
        scene.idle(120);

        scene.world().showSection(upgraded, Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(kineticsRight, 32);
        scene.effects().rotationSpeedIndicator(superPos);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.FAST)
            .pointAt(util.vector().topOf(superPos))
            .text("At the same shaft speed the Supercompressed machine works faster, and it asks for more stress in return.");
        scene.idle(120);

        scene.overlay().showControls(util.vector().topOf(superPos), Pointing.DOWN, 80)
            .withItem(stack("supercompressed_millstone"));
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(superPos))
            .text("To upgrade a machine, craft the Compressed machine with four Sheet Blocks around it and the same mechanism the Compressed recipe uses. Machines of the Bronze line take Titanium Sheet Blocks, machines of the Steel line take Blazesteel Sheet Blocks.");
        scene.idle(140);

        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(superPos))
            .text("Against the Compressed machine it works faster, holds more fluid, has more slots and takes bigger batches wherever the machine has those. Ranges, odds and recipes stay the same. Its tooltip and its JEI page give the exact numbers.");
        scene.idle(140);

        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(superPos))
            .text("Lubrication helps it as it helps the others, but it costs more oil: a Supercompressed machine takes the most oil of any tier.");
        scene.idle(120);

        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(compressedPos))
            .text("The Coke Oven and Blast Furnace upgrade at the controller only. The finished Compressed multiblock stays as it is: swap its controller for the Supercompressed one and nothing else has to be rebuilt.");
        scene.idle(130);
    }
}

package com.more_recipes.even_more_recipes.industry2.ponder.scenes;

import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.industry.distillation.DistillationColumnBlockEntity;
import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;

import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * Industry II's Ponder scenes. Structures: {@code tools/ponder/industry2.py}; text: inline literals (numbered by
 * {@code tools/gen_ponder_lang.py}). Ponder runs no server logic, so heat states and fluids are set by hand.
 */
public class Industry2Scenes {

    private static void fill(CreateSceneBuilder scene, BlockPos tank, FluidStack fluid) {
        scene.world().modifyBlockEntity(tank, FluidTankBlockEntity.class,
            be -> be.getTankInventory().fill(fluid, FluidAction.EXECUTE));
    }

    private static void heat(CreateSceneBuilder scene, BlockPos pos, HeatLevel level) {
        scene.world().modifyBlock(pos, state -> state.setValue(BlazeBurnerBlock.HEAT_LEVEL, level), false);
    }

    public static void columnLevels(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("column_levels", "Special Column Levels");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.5f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos exchangerPos = util.grid().at(3, 1, 2);
        BlockPos basePos = util.grid().at(3, 2, 2);
        BlockPos sideDraw = util.grid().at(3, 3, 2);
        BlockPos pumpAround = util.grid().at(3, 4, 2);
        BlockPos packedBed = util.grid().at(3, 5, 2);
        BlockPos reboiler = util.grid().at(3, 6, 2);
        BlockPos controller = util.grid().at(3, 7, 2);
        Selection exchanger = util.select().fromTo(0, 1, 2, 3, 1, 2);
        Selection feed = util.select().fromTo(3, 1, 3, 3, 1, 4).add(util.select().position(basePos));
        Selection levelsLow = util.select().fromTo(3, 3, 2, 3, 4, 2);
        Selection levelsMid = util.select().fromTo(3, 5, 2, 3, 6, 2);
        Selection levelsTop = util.select().fromTo(3, 7, 2, 3, 9, 2);
        Selection redstone = util.select().position(4, 7, 2);

        scene.idle(5);
        scene.world().showSection(exchanger, Direction.DOWN);
        fill(scene, util.grid().at(0, 1, 2), new FluidStack(IndustryFluids.FUEL_OIL.source().get(), 4000));
        heat(scene, exchangerPos, HeatLevel.KINDLED);
        scene.world().showSection(feed, Direction.NORTH);
        fill(scene, util.grid().at(3, 1, 4), new FluidStack(WorkshopFluids.CREOSOTE.source().get(), 4000));
        scene.idle(15);
        scene.overlay().showText(100)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(basePos))
            .text("Besides plain Segments, a Distillation Column takes special levels. They count as levels like any Segment, and each adds one trick.");
        scene.idle(110);

        scene.world().showSection(levelsLow, Direction.DOWN);
        scene.world().modifyBlockEntityNBT(util.select().position(basePos), DistillationColumnBlockEntity.class, nbt -> {
            nbt.putInt("Levels", 9);
            nbt.putBoolean("Running", true);
        });
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(sideDraw))
            .text("The Side-Draw Tray holds 16,000 mB of its fraction, so a slow consumer never stalls the tower, and speeds the tower up by 10%%.");
        scene.idle(120);
        scene.overlay().showText(110)
            .placeNearTarget()
            .pointAt(util.vector().topOf(pumpAround))
            .text("The Pump-Around Segment counts as 2 extra reflux levels on a short tower, up to the usual cap of 4.");
        scene.idle(120);

        scene.world().showSection(levelsMid, Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(packedBed))
            .text("The Packed Bed Segment adds 35%% speed with no Coolant. A tower counts at most +50%% from its levels.");
        scene.idle(120);
        heat(scene, exchangerPos, HeatLevel.KINDLED);
        scene.overlay().showText(120)
            .placeNearTarget()
            .colored(PonderPalette.MEDIUM)
            .pointAt(util.vector().topOf(reboiler))
            .text("The Reboiler lets a column over Heated fuel run Superheated recipes too, at 0.6x speed. Over Superheated fuel it changes nothing.");
        scene.idle(130);

        scene.world().showSection(levelsTop, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(redstone, Direction.WEST);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(controller))
            .text("The Column Controller pauses the whole tower while it gets a redstone signal. A paused column uses no fuel and loses nothing.");
        scene.idle(130);
        scene.markAsFinished();
    }

    public static void heatPipes(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("heat_pipes", "Carrying Heat with Pipes and Manifolds");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(.65f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos exchangerPos = util.grid().at(3, 1, 2);
        BlockPos pipeTop = util.grid().at(3, 4, 2);
        BlockPos eastManifold = util.grid().at(4, 4, 2);
        BlockPos westManifold = util.grid().at(2, 4, 2);
        Selection exchanger = util.select().fromTo(0, 1, 2, 3, 1, 2);
        Selection stack = util.select().fromTo(3, 2, 2, 3, 4, 2);
        Selection east = util.select().fromTo(4, 4, 2, 4, 5, 2);
        Selection west = util.select().fromTo(2, 4, 2, 2, 5, 2);

        scene.idle(5);
        scene.world().showSection(exchanger, Direction.DOWN);
        fill(scene, util.grid().at(0, 1, 2), new FluidStack(IndustryFluids.FUEL_OIL.source().get(), 4000));
        scene.idle(15);
        scene.world().showSection(stack, Direction.DOWN);
        scene.idle(10);
        for (int y = 1; y <= 4; y++)
            heat(scene, util.grid().at(3, y, 2), HeatLevel.KINDLED);
        scene.overlay().showText(110)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pipeTop))
            .text("A Heat Pipe copies the heat of the block below it, so a machine on top of a stack of up to 32 pipes is heated like one on the exchanger.");
        scene.idle(120);

        scene.world().showSection(east, Direction.WEST);
        scene.idle(5);
        scene.world().showSection(west, Direction.EAST);
        heat(scene, eastManifold, HeatLevel.KINDLED);
        heat(scene, westManifold, HeatLevel.KINDLED);
        scene.idle(10);
        scene.overlay().showText(120)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(eastManifold))
            .text("A Heat Manifold takes heat from the block behind it and gives it to the machine on top. Place it facing away from the pipe to branch the heat sideways.");
        scene.idle(130);
        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.GREEN)
            .pointAt(util.vector().topOf(exchangerPos))
            .text("The exchanger follows the pipes to the machine that needs heat, and burns fuel only while that machine works.");
        scene.idle(120);
        scene.markAsFinished();
    }

    public static void enchantmentPress(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("enchantment_press", "Raising Enchantments with the Enchantment Press");
        scene.configureBasePlate(0, 0, 5);
        scene.scaleSceneView(.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);

        BlockPos pressPos = util.grid().at(2, 1, 2);
        Selection press = util.select().fromTo(2, 0, 2, 2, 1, 2);
        HolderLookup.Provider lookup = scene.world().getHolderLookupProvider();
        var enchantments = lookup.lookupOrThrow(Registries.ENCHANTMENT);
        var book3 = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantments.getOrThrow(Enchantments.SHARPNESS), 3));
        var book4 = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchantments.getOrThrow(Enchantments.SHARPNESS), 4));

        scene.idle(5);
        scene.world().showSection(press, Direction.DOWN);
        scene.world().setKineticSpeed(press, 64);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 30).rightClick().withItem(book3);
        scene.idle(35);
        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 30).rightClick().withItem(book3);
        scene.idle(35);
        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 30).rightClick()
            .withItem(new net.minecraft.world.item.ItemStack(Items.LAPIS_LAZULI, 3));
        scene.idle(10);
        scene.overlay().showText(130)
            .attachKeyFrame()
            .placeNearTarget()
            .pointAt(util.vector().topOf(pressPos))
            .text("The Enchantment Press joins two Enchanted Books with the same enchantment at the same level, plus 3 Lapis Lazuli, into one book a level higher.");
        scene.idle(140);
        scene.overlay().showControls(util.vector().topOf(pressPos), Pointing.DOWN, 50).withItem(book4);
        scene.overlay().showText(110)
            .placeNearTarget()
            .colored(PonderPalette.RED)
            .pointAt(util.vector().topOf(pressPos))
            .text("It never goes above the enchantment's maximum level, and the result holds only that one enchantment. A run takes 150 ticks at 64 RPM.");
        scene.idle(120);
        scene.markAsFinished();
    }
}

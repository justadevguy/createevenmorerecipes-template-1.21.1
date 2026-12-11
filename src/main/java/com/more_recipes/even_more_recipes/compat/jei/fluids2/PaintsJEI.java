package com.more_recipes.even_more_recipes.compat.jei.fluids2;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import com.more_recipes.even_more_recipes.fluids2.painter.PaintedDecor;
import com.more_recipes.even_more_recipes.fluids2.painter.Paints;

import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * JEI of Fluid Expansion II stage X3, Line 3 Paints and Finishes: info pages of the Spray Painter and the painted decor
 * (the paint families are data, not a recipe type, so there is no category). Hooked from {@code FluidExpansion2JEI}; it also
 * calls {@link GasesJEI} so the stage keeps one hook line.
 */
@ParametersAreNonnullByDefault
public final class PaintsJEI {

    private PaintsJEI() {}

    public static void register(IRecipeRegistration registration) {
        registration.addItemStackInfo(Paints.PAINTER_ITEM.toStack(),
            Component.translatable("createevenmorerecipes.info.fluids2.spray_painter"));
        List<ItemStack> painted = new ArrayList<>();
        for (var entry : PaintedDecor.BLOCKS.entrySet()) {
            DeferredBlock<? extends Block> block = entry.getValue();
            if (entry.getKey().startsWith("white_") && !entry.getKey().endsWith("_slab") && !entry.getKey().endsWith("_stairs"))
                painted.add(block.get().asItem().getDefaultInstance());
        }
        registration.addItemStackInfo(painted, Component.translatable("createevenmorerecipes.info.fluids2.painted_blocks"));
        GasesJEI.register(registration); // Line 9 Noble Gases, same stage hook
    }
}

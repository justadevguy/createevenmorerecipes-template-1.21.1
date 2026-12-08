package com.more_recipes.even_more_recipes.fluids.coil;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.kettle.CopperKettleBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Fluid Expansion B12: the Condensing Coil, an upgrade block placed directly on top of a Pot Still (also the
 * Compressed one), a Copper Kettle or a Mercury Still (any tier). The hosts read it through the static hooks below:
 * Pot Still and Mercury Still run {@value #SPEED_FACTOR}x faster, the Pot Still also makes +10% Distilled Water,
 * and the Kettle uses 25% less water.
 */
public final class CondensingCoils {

    public static final DeferredBlock<CondensingCoilBlock> COIL = CreateEvenMoreRecipes.BLOCKS.registerBlock("condensing_coil",
        CondensingCoilBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.5f, 6f)
            .sound(SoundType.COPPER).noOcclusion());
    public static final DeferredItem<BlockItem> COIL_ITEM = CreateEvenMoreRecipes.ITEMS.registerSimpleBlockItem(COIL);

    /** Pot Still and Mercury Still speed with a coil. */
    public static final float SPEED_FACTOR = 1.25f;
    /** Extra Distilled Water a coiled Pot Still makes. */
    public static final float WATER_BONUS = 1.10f;

    private CondensingCoils() {}

    public static void init() {}

    public static void commonSetup() {}

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {}

    public static List<ItemStack> tabItems() {
        return List.of(COIL_ITEM.toStack());
    }

    /** True if a Condensing Coil sits directly on top of the block at {@code host}. */
    public static boolean has(BlockGetter level, BlockPos host) {
        return level != null && level.getBlockState(host.above()).is(COIL.get());
    }

    /** Hook for Pot Still and Mercury Still: their progress per tick is multiplied by this (1 without a coil). */
    public static float speed(Level level, BlockPos host) {
        return has(level, host) ? SPEED_FACTOR : 1f;
    }

    /** Hook for the Pot Still: its fluid results, with Distilled Water raised by 10% when coiled (a new list; the recipe's is untouched). */
    public static List<FluidStack> boostResults(Level level, BlockPos host, List<FluidStack> results) {
        if (!has(level, host))
            return results;
        List<FluidStack> boosted = new ArrayList<>(results.size());
        for (FluidStack stack : results) {
            if (CopperKettleBlockEntity.isDistilledWater(stack)) {
                FluidStack more = stack.copy();
                more.setAmount(Math.round(stack.getAmount() * WATER_BONUS));
                boosted.add(more);
            } else
                boosted.add(stack);
        }
        return boosted;
    }

    /** Hook for the Copper Kettle: mB of water to use this tick; 25% less on average with a coil (a 3-of-4 ticks pattern of 4, then 3). */
    public static int kettleWaterUse(Level level, BlockPos host, int base) {
        if (!has(level, host))
            return base;
        long phase = level.getGameTime() & 3L;
        // Average = base * 0.75: three ticks of ceil(0.75 base), one of what is left of the four-tick budget.
        int high = (base * 3 + 3) / 4;
        int budget = base * 3;
        int low = budget - high * 3;
        return phase == 3 ? Math.max(0, low) : high;
    }

    /** Hook for the host's goggles: a line saying a coil is fitted and what it does (nothing when there is none). */
    public static void addGoggleLine(List<Component> tooltip, Level level, BlockPos host, String effectKey) {
        if (has(level, host))
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.condensing_coil.fitted",
                Component.translatable("createevenmorerecipes.condensing_coil.effect." + effectKey))).withStyle(ChatFormatting.AQUA));
    }
}

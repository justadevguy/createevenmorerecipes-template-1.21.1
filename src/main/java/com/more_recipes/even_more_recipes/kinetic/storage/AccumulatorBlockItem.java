package com.more_recipes.even_more_recipes.kinetic.storage;

import java.util.List;
import java.util.Locale;

import com.more_recipes.even_more_recipes.kinetic.KineticTier;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * The accumulator and spring items: a broken one keeps its charge in the {@code stored_stress} component (copied by
 * the loot table, put back by vanilla when it is placed). The charge shows as a bar and a tooltip line, so a charged
 * accumulator is a battery you can carry.
 */
public class AccumulatorBlockItem extends BlockItem {

    private final AccumulatorKind kind;

    public AccumulatorBlockItem(FlywheelAccumulatorBlock block, Properties properties) {
        super(block, properties);
        this.kind = block.kind();
    }

    private long stored(ItemStack stack) {
        StoredStress charge = stack.get(KineticTier.STORED_STRESS.get());
        return charge == null ? 0 : Mth.clamp(charge.stored(), 0, kind.capacity);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stored(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13f * stored(stack) / kind.capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0x5FD35F;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        long stored = stored(stack);
        if (stored <= 0)
            return;
        tooltip.add(Component.translatable("createevenmorerecipes.accumulator.item_charge",
            String.format(Locale.ROOT, "%.0f%%", 100.0 * stored / kind.capacity),
            String.format(Locale.ROOT, "%,.0f", AccumulatorKind.suMinutes(stored))).withStyle(ChatFormatting.GREEN));
    }
}

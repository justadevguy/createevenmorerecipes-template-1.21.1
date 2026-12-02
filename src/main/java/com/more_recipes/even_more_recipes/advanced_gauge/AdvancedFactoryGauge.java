package com.more_recipes.even_more_recipes.advanced_gauge;

import java.util.EnumSet;
import java.util.Set;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;

/**
 * Advanced Factory Gauge: Create's factory gauge panel with a flag ({@link AdvancedPanel}), so it stays on Create's
 * gauge block and keeps working everywhere Create expects a gauge. Helpers shared by the gauge mixins (the mixin
 * package can't hold helper classes).
 */
public final class AdvancedFactoryGauge {

    /** Link range in blocks (Create: 16). */
    public static final int RANGE = 48;
    /** Gauge inputs (Create: 9). */
    public static final int MAX_INPUTS = 18;
    /** Ticks between requests (Create: the factoryGaugeTimer server config, default 100). */
    public static final int REQUEST_INTERVAL = 20;

    public static boolean isAdvanced(@Nullable FactoryPanelBehaviour panel) {
        return panel instanceof AdvancedPanel advanced && advanced.createevenmorerecipes$isAdvanced();
    }

    public static boolean isAdvancedItem(ItemStack stack) {
        return stack.is(CreateEvenMoreRecipes.ADVANCED_FACTORY_GAUGE.get());
    }

    /** Create's "is this a factory gauge item" check ({@code AllBlocks.FACTORY_GAUGE.isIn}), also accepting ours. */
    public static boolean isGaugeItem(Object entry, ItemStack stack, boolean original) {
        return original || entry == AllBlocks.FACTORY_GAUGE && isAdvancedItem(stack);
    }

    /** The item a removed panel gives back. */
    public static ItemStack itemFor(@Nullable FactoryPanelBehaviour panel, ItemStack createGauge) {
        return isAdvanced(panel) ? new ItemStack(CreateEvenMoreRecipes.ADVANCED_FACTORY_GAUGE.get(), createGauge.getCount()) : createGauge;
    }

    /**
     * Runs one of Create's panel-placing methods, then marks the panels it added as advanced (or not) to match the
     * item used. Create adds panels in three places (new block, clicking an existing gauge, placing into a free slot
     * of one), none of which pass the item to the panel.
     */
    public static <T> T placing(BlockGetter level, BlockPos pos, ItemStack stack, Supplier<T> original) {
        boolean advanced = isAdvancedItem(stack);
        Set<PanelSlot> before = activeSlots(level, pos);
        T result = original.get();
        if (level.getBlockEntity(pos) instanceof FactoryPanelBlockEntity be)
            for (PanelSlot slot : PanelSlot.values()) {
                FactoryPanelBehaviour panel = be.panels.get(slot);
                if (panel != null && panel.isActive() && !before.contains(slot) && panel instanceof AdvancedPanel ap)
                    ap.createevenmorerecipes$setAdvanced(advanced);
            }
        return result;
    }

    private static Set<PanelSlot> activeSlots(BlockGetter level, BlockPos pos) {
        Set<PanelSlot> slots = EnumSet.noneOf(PanelSlot.class);
        if (level.getBlockEntity(pos) instanceof FactoryPanelBlockEntity be)
            be.panels.forEach((slot, panel) -> {
                if (panel.isActive())
                    slots.add(slot);
            });
        return slots;
    }

    /** Active panels of a gauge block: [normal, advanced]. */
    public static int[] countPanels(FactoryPanelBlockEntity be) {
        int[] counts = new int[2];
        for (FactoryPanelBehaviour panel : be.panels.values())
            if (panel.isActive())
                counts[isAdvanced(panel) ? 1 : 0]++;
        return counts;
    }

    private AdvancedFactoryGauge() {}
}

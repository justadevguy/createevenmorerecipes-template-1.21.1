package com.more_recipes.even_more_recipes.advanced_gauge;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelConnection;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;

import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraft.world.level.BlockGetter;

/**
 * Factory gauge tiers (Advanced, Parallel, Compressed Parallel): Create's factory gauge panel with a tier
 * ({@link TieredPanel}), so it stays on Create's gauge block and keeps working everywhere Create expects a gauge.
 * Helpers shared by the gauge mixins (the mixin package can't hold helper classes).
 */
public final class AdvancedFactoryGauge {

    public static GaugeTier tier(@Nullable FactoryPanelBehaviour panel) {
        return panel instanceof TieredPanel tiered ? tiered.createevenmorerecipes$getTier() : GaugeTier.NORMAL;
    }

    /** Placed from any of our gauge items. */
    public static boolean isAdvanced(@Nullable FactoryPanelBehaviour panel) {
        return !tier(panel).isNormal();
    }

    /** The tier a gauge item places; NORMAL for anything that isn't one of ours. */
    public static GaugeTier tierOf(ItemStack stack) {
        for (GaugeTier tier : GaugeTier.values())
            if (!tier.isNormal() && stack.is(tier.item()))
                return tier;
        return GaugeTier.NORMAL;
    }

    public static boolean isTieredItem(ItemStack stack) {
        return !tierOf(stack).isNormal();
    }

    /** Create's "is this a factory gauge item" check ({@code AllBlocks.FACTORY_GAUGE.isIn}), also accepting ours. */
    public static boolean isGaugeItem(Object entry, ItemStack stack, boolean original) {
        return original || entry == AllBlocks.FACTORY_GAUGE && isTieredItem(stack);
    }

    /** The item a removed panel gives back. */
    public static ItemStack itemFor(@Nullable FactoryPanelBehaviour panel, ItemStack createGauge) {
        Item item = tier(panel).item();
        return item == null ? createGauge : new ItemStack(item, createGauge.getCount());
    }

    // --- Limits: Create's value for normal panels, the tier's otherwise. ---

    public static int maxInputs(@Nullable FactoryPanelBehaviour panel, int original) {
        GaugeTier tier = tier(panel);
        return tier.isNormal() ? original : tier.maxInputs;
    }

    /** Link range between two panels: the longer tier range (so a far-reaching output gauge can pull from normal ones). */
    public static double range(@Nullable FactoryPanelBehaviour a, @Nullable FactoryPanelBehaviour b, double original) {
        GaugeTier ta = tier(a);
        GaugeTier tb = tier(b);
        if (ta.isNormal() && tb.isNormal())
            return original;
        return Math.max(ta.isNormal() ? original : ta.range, tb.isNormal() ? original : tb.range);
    }

    public static int requestInterval(@Nullable FactoryPanelBehaviour panel, int original) {
        GaugeTier tier = tier(panel);
        return tier.isNormal() ? original : Math.min(original, tier.requestInterval);
    }

    public static int restockStacks(@Nullable FactoryPanelBehaviour panel, int original) {
        GaugeTier tier = tier(panel);
        return tier.isNormal() ? original : tier.restockStacks;
    }

    // --- Batch requests (Parallel tiers) ---

    /**
     * How many recipe crafts a gauge's next request asks for. Enough to cover what is missing (target minus stock
     * minus what is already promised), capped by the tier, and by what the networks hold for each input (a partial
     * batch). At least 1: when even one craft isn't covered, Create's own check fails the request as usual. Inputs
     * are grouped per network and item, as Create does when it builds the request.
     */
    public static int craftsFor(FactoryPanelBehaviour panel, int inStorage, int promised) {
        int max = tier(panel).maxCrafts;
        if (max <= 1)
            return 1;

        ItemStack filter = panel.getFilter();
        int demand = panel.getAmount() * (panel.upTo ? 1 : filter.getMaxStackSize());
        int missing = demand - inStorage - promised;
        int crafts = Mth.clamp(Mth.positiveCeilDiv(Math.max(missing, 1), Math.max(panel.recipeOutput, 1)), 1, max);

        Map<UUID, Object2IntOpenCustomHashMap<ItemStack>> perCraft = new HashMap<>();
        for (FactoryPanelConnection connection : panel.targetedBy.values()) {
            FactoryPanelBehaviour source = FactoryPanelBehaviour.at(panel.getWorld(), connection);
            if (source == null)
                return 1;
            ItemStack item = source.getFilter();
            if (item.isEmpty())
                return 1;
            perCraft.computeIfAbsent(source.network, $ -> new Object2IntOpenCustomHashMap<>(ItemStackLinkedSet.TYPE_AND_TAG))
                .addTo(item, connection.amount);
        }

        for (Map.Entry<UUID, Object2IntOpenCustomHashMap<ItemStack>> entry : perCraft.entrySet()) {
            InventorySummary summary = LogisticsManager.getSummaryOfNetwork(entry.getKey(), true);
            for (Object2IntOpenCustomHashMap.Entry<ItemStack> input : entry.getValue().object2IntEntrySet()) {
                if (input.getIntValue() <= 0)
                    return 1;
                crafts = Math.min(crafts, summary.getCountOf(input.getKey()) / input.getIntValue());
            }
        }
        return Math.max(crafts, 1);
    }

    // --- Placing and breaking ---

    /**
     * Runs one of Create's panel-placing methods, then gives the panels it added the tier of the item used. Create
     * adds panels in three places (new block, clicking an existing gauge, placing into a free slot of one), none of
     * which pass the item to the panel.
     */
    public static <T> T placing(BlockGetter level, BlockPos pos, ItemStack stack, Supplier<T> original) {
        GaugeTier tier = tierOf(stack);
        Set<PanelSlot> before = activeSlots(level, pos);
        T result = original.get();
        if (level.getBlockEntity(pos) instanceof FactoryPanelBlockEntity be)
            for (PanelSlot slot : PanelSlot.values()) {
                FactoryPanelBehaviour panel = be.panels.get(slot);
                if (panel != null && panel.isActive() && !before.contains(slot) && panel instanceof TieredPanel tiered)
                    tiered.createevenmorerecipes$setTier(tier);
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

    /** Active panels of a gauge block, indexed by {@link GaugeTier#ordinal()}. */
    public static int[] countPanels(FactoryPanelBlockEntity be) {
        int[] counts = new int[GaugeTier.values().length];
        for (FactoryPanelBehaviour panel : be.panels.values())
            if (panel.isActive())
                counts[tier(panel).ordinal()]++;
        return counts;
    }

    /**
     * The tier of the one gauge a broken block's loot table drops: the lowest tier among its panels. The block
     * entity pops the rest (FactoryPanelBlockEntityMixin), and TieredGaugeLootModifier swaps the loot table's
     * Create gauge for this tier's item.
     */
    @Nullable
    public static GaugeTier lootTier(int[] counts) {
        for (GaugeTier tier : GaugeTier.values())
            if (counts[tier.ordinal()] > 0)
                return tier;
        return null;
    }

    private AdvancedFactoryGauge() {}
}

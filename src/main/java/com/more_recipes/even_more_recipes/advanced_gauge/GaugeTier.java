package com.more_recipes.even_more_recipes.advanced_gauge;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.casing_expansion.CasingExpansion;

import net.minecraft.world.item.Item;

/**
 * Factory gauge tiers. NORMAL is Create's own gauge: its limits are Create's, and every mixin leaves Create's value
 * alone for it (so Create's configs still apply). The others are panels placed from our gauge items.
 */
public enum GaugeTier {

    NORMAL(null, 9, 16, 0, 1, 9, null),
    ADVANCED("Advanced", 18, 48, 20, 1, 9, CreateEvenMoreRecipes.ADVANCED_FACTORY_GAUGE),
    CAST_IRON("CastIron", 18, 32, 40, 2, 18, CasingExpansion.CAST_IRON_FACTORY_GAUGE),
    PARALLEL("Parallel", 27, 96, 10, 3, 27, CreateEvenMoreRecipes.PARALLEL_FACTORY_GAUGE),
    STEEL("Steel", 27, 128, 12, 6, 36, CasingExpansion.STEEL_FACTORY_GAUGE),
    COMPRESSED_PARALLEL("CompressedParallel", 27, 192, 10, 9, 27, CreateEvenMoreRecipes.COMPRESSED_PARALLEL_FACTORY_GAUGE),
    TITANIUM("Titanium", 27, 256, 6, 16, 54, CasingExpansion.TITANIUM_FACTORY_GAUGE);

    /** Boolean key in the panel's NBT (Advanced kept its original key, so older saves still load). */
    @Nullable
    public final String nbtKey;
    /** Gauge inputs (Create: 9). */
    public final int maxInputs;
    /** Link range in blocks (Create: 16). */
    public final int range;
    /** Ticks between requests (Create: the factoryGaugeTimer server config, default 100). */
    public final int requestInterval;
    /** Most recipe crafts one request asks for (Create: 1). */
    public final int maxCrafts;
    /** Most stacks one restocker order asks for (Create: 9). */
    public final int restockStacks;
    @Nullable
    private final Supplier<? extends Item> item;

    GaugeTier(@Nullable String nbtKey, int maxInputs, int range, int requestInterval, int maxCrafts, int restockStacks,
              @Nullable Supplier<? extends Item> item) {
        this.nbtKey = nbtKey;
        this.maxInputs = maxInputs;
        this.range = range;
        this.requestInterval = requestInterval;
        this.maxCrafts = maxCrafts;
        this.restockStacks = restockStacks;
        this.item = item;
    }

    public boolean isNormal() {
        return this == NORMAL;
    }

    /** Our gauge item for this tier; null for NORMAL (Create's). */
    @Nullable
    public Item item() {
        return item == null ? null : item.get();
    }

    /** The highest tier's range, for checks that don't know which gauge is involved. */
    public static int maxRange() {
        return TITANIUM.range;
    }
}

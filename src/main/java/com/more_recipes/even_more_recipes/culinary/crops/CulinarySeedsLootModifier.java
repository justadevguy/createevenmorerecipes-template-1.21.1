package com.more_recipes.even_more_recipes.culinary.crops;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Breaking grass or a fern (by hand or with a tool, never with shears) has a small chance to drop one random Culinary seed or
 * cutting: the way to find the first seed of each crop (farmers and the Wandering Trader sell them too). Applied to the grass
 * loot tables by {@code data/createevenmorerecipes/loot_modifiers/culinary_seeds.json}.
 */
public class CulinarySeedsLootModifier extends LootModifier {

    public static final MapCodec<CulinarySeedsLootModifier> CODEC = RecordCodecBuilder.mapCodec(
        instance -> codecStart(instance).and(Codec.floatRange(0f, 1f).fieldOf("chance").forGetter(m -> m.chance))
            .apply(instance, CulinarySeedsLootModifier::new));

    private final float chance;

    public CulinarySeedsLootModifier(LootItemCondition[] conditions, float chance) {
        super(conditions);
        this.chance = chance;
    }

    /** Every seed and cutting that can drop. */
    public static List<Item> wildSeeds() {
        List<Item> seeds = new ArrayList<>(CulinaryCrops.seeds());
        seeds.add(Perennials.TEA_CUTTINGS.get());
        seeds.add(Perennials.GRAPE_CUTTINGS.get());
        seeds.add(Perennials.CARDAMOM_CUTTINGS.get());
        seeds.addAll(com.more_recipes.even_more_recipes.frontier2.fibre.FibreCrops.seeds()); // Frontier + Workshop expansion: Flax, Hemp
        return seeds;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);
        if (tool != null && tool.getItem() instanceof ShearsItem)
            return loot;
        if (context.getRandom().nextFloat() < chance) {
            List<Item> seeds = wildSeeds();
            loot.add(new ItemStack(seeds.get(context.getRandom().nextInt(seeds.size()))));
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
